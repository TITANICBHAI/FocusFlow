package com.tbtechs.focusflow.enforcement.receivers

import com.tbtechs.focusflow.enforcement.ServiceRecoveryPolicy
import com.tbtechs.focusflow.enforcement.ForegroundServiceKeeper
import com.tbtechs.focusflow.data.repository.SetupPersistenceManager
import android.os.SystemClock
import com.tbtechs.focusflow.enforcement.AppBlockerAccessibilityService
import com.tbtechs.focusflow.enforcement.ForegroundTaskService
import com.tbtechs.focusflow.enforcement.NetworkBlockerVpnService
import com.tbtechs.focusflow.enforcement.ServiceResumeNotifier
import com.tbtechs.focusflow.enforcement.DayRatingNotificationScheduler
import com.tbtechs.focusflow.enforcement.VpnPolicyBoundaryScheduler
import com.tbtechs.focusflow.enforcement.VpnPolicyCoordinator
import com.tbtechs.focusflow.data.repository.StartupLogger

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.os.UserManager

/**
 * BootReceiver
 *
 * Listens for BOOT_COMPLETED and QUICKBOOT_POWERON (some OEMs) broadcasts.
 *
 * Android 12-15 foreground-service start rules, the resume notification and the open device tests
 * are written up in BOOT_RECOVERY.md at the repo root. Read it before changing the start logic.
 *
 * Behaviour:
 *   1. If a focus session was active when the phone shut down → restart service in ACTIVE mode
 *      (restores countdown notification and app blocking).
 *   2. If no focus session was active → start service in IDLE mode so the persistent
 *      notification is always present and the process is kept alive by Android.
 *
 * SharedPreferences keys:
 *   "focus_active"          Boolean — true if a task focus was running at shutdown
 *   "task_name"             String  — last task name
 *   "task_start_ms"         Long    — original task start epoch ms
 *   "task_end_ms"           Long    — last task end epoch ms
 *   "next_task_name"        String? — next task name (may be null)
 *   "standalone_block_active" Boolean — standalone (no-task) blocking active
 */
class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        // Handle all relevant boot/restart broadcasts:
        //   BOOT_COMPLETED          — normal boot (user-encrypted storage available)
        //   QUICKBOOT_POWERON       — some OEM fast-boot variants (Huawei, HTC)
        //   ACTION_MY_PACKAGE_REPLACED — app was updated; restart service with fresh binary
        //   ACTION_USER_UNLOCKED    — Android 7+ direct-boot: user unlocked device after boot
        //                            Required on devices with file-based encryption (most modern phones)
        //                            where BOOT_COMPLETED fires before user data is decrypted.
        if (action != Intent.ACTION_BOOT_COMPLETED &&
            action != "android.intent.action.QUICKBOOT_POWERON" &&
            action != Intent.ACTION_MY_PACKAGE_REPLACED &&
            action != Intent.ACTION_USER_UNLOCKED) return

        // The receiver is direct-boot aware, but Room and normal SharedPreferences
        // are credential-encrypted. Wait for USER_UNLOCKED before touching them.
        if (!isUserUnlocked(context)) return
        StartupLogger.warn(TAG, "Received $action ${SystemClock.elapsedRealtime() / 1000}s after boot")
        runCatching { TaskAlarmReconcileWorker.enqueue(context, "boot_or_unlock") }

        val prefs: SharedPreferences = context.getSharedPreferences(
            AppBlockerAccessibilityService.PREFS_NAME, Context.MODE_PRIVATE
        )

        // Boot recovery only restores the enforcement preferences and service.
        // Room orphan-session repair belongs to AppBootViewModel and the
        // FocusSessionRepository flow once the user's database is available.
        val focusActive   = prefs.getBoolean("focus_active", false)
        val endTimeMs     = prefs.getLong("task_end_ms", 0L)
        val startTimeMs   = prefs.getLong("task_start_ms", 0L)
        val standaloneActive = prefs.getBoolean("standalone_block_active", false)
        val standaloneUntilMs = prefs.getLong("standalone_block_until_ms", 0L)
        val persistentVpn = NetworkBlockerVpnService.hasPersistentVpnConfiguration(prefs)
        val netBlockEnabled = prefs.getBoolean("net_block_enabled", false)
        val selfHeal = prefs.getBoolean("net_block_self_heal", false)

        val now = System.currentTimeMillis()

        // Shared with the other triggers: includes the break and moved-clock cases.
        val restore = ServiceRecoveryPolicy.restore(ForegroundServiceKeeper.storedSession(prefs), now)
        val standaloneValid = standaloneActive && (standaloneUntilMs == 0L || standaloneUntilMs > now)

        if (persistentVpn && netBlockEnabled && selfHeal) {
            // Boot kills the process-local VPN state and cancels its alarm.
            // Rearm recovery for always-on-only configurations as well as focus.
            runCatching { VpnWatchdogReceiver.schedule(context) }
        }

        // Clear an expired timed standalone block, but preserve an indefinite
        // standalone block (until=0) across reboot.
        if (standaloneActive && standaloneUntilMs > 0L && standaloneUntilMs <= now) {
            prefs.edit().putBoolean("standalone_block_active", false).apply()
            runCatching { VpnPolicyCoordinator.requestSync(context) }
        }
        runCatching { VpnPolicyBoundaryScheduler.scheduleNextBoundary(context) }

        // Receiver-delivered recovery must not wait for the watchdog interval.
        // BOOT_COMPLETED may arrive before file-based-encryption data is
        // unlocked, so defer the durable reconciliation until USER_UNLOCKED
        // when Android reports the user is still locked.
        if (persistentVpn && netBlockEnabled && isUserUnlocked(context)) {
            runCatching { NetworkBlockerVpnService.requestRecoverySync(context) }
        }

        // Always recreate the alarm: AlarmManager alarms are cleared by reboot,
        // but the scheduler's persisted metadata survives.
        runCatching { DayRatingNotificationScheduler.ensureScheduled(context) }
        runCatching { com.tbtechs.focusflow.notifications.HabitNudgeScheduler.rescheduleAsync(context) }

        val consented = SetupPersistenceManager(context).isUserConsentedBackgroundService()
        if (ServiceRecoveryPolicy.shouldKeepAlive(consented, restore)) {
            ServiceKeepAliveReceiver.schedule(context)
        }

        if (restore == ServiceRecoveryPolicy.Restore.BREAK) {
            // The service restores the break itself; an active or idle start would end it.
            val breakIntent = Intent(context, ForegroundTaskService::class.java).apply {
                this.action = ForegroundTaskService.ACTION_ENSURE_RUNNING
            }
            startService(context, breakIntent, action)
            if (netBlockEnabled && selfHeal) {
                runCatching { VpnWatchdogReceiver.schedule(context) }
            }
        } else if (restore != ServiceRecoveryPolicy.Restore.NONE && endTimeMs > 0L) {
            if (restore == ServiceRecoveryPolicy.Restore.RESUME_AFTER_BREAK) {
                prefs.edit()
                    .putBoolean("focus_active", true)
                    .remove("focus_break_until_ms")
                    .apply()
                runCatching { VpnPolicyCoordinator.requestSync(context) }
            }
            // ── Restart in ACTIVE focus mode ──────────────────────────────────
            val taskId   = prefs.getString("task_id", "") ?: ""
            val taskName = prefs.getString("task_name", "Focus Task") ?: "Focus Task"
            val nextName = prefs.getString("next_task_name", null)

            val serviceIntent = Intent(context, ForegroundTaskService::class.java).apply {
                putExtra(ForegroundTaskService.EXTRA_TASK_ID,   taskId)
                putExtra(ForegroundTaskService.EXTRA_TASK_NAME, taskName)
                // Preserve the original session start so the recovered card's progress
                // reflects time already spent focusing before the reboot.
                putExtra(ForegroundTaskService.EXTRA_START_MS, startTimeMs)
                putExtra(ForegroundTaskService.EXTRA_END_MS, endTimeMs)
                nextName?.let { putExtra(ForegroundTaskService.EXTRA_NEXT_NAME, it) }
            }
            startService(context, serviceIntent, action)

            // Rearm the VPN watchdog alarm — it was cancelled when the process
            // was killed. If network blocking was active it will restart the VPN
            // within one watchdog interval without the user noticing.
            if (netBlockEnabled && selfHeal) {
                runCatching { VpnWatchdogReceiver.schedule(context) }
            }
        } else {
            // ── Clear any stale focus flag, then start IDLE to keep process alive ──
            if (focusActive && !standaloneValid) {
                prefs.edit().putBoolean("focus_active", false).apply()
            }
            // Huawei AppGallery rule 2.19: only auto-start the idle foreground
            // service if the user has explicitly authorised background operation.
            if (!consented) {
                StartupLogger.warn(TAG, "Idle service not started: no background-service consent stored")
                return
            }
            val idleIntent = Intent(context, ForegroundTaskService::class.java).apply {
                this.action = ForegroundTaskService.ACTION_SET_IDLE
            }
            startService(context, idleIntent, action)
        }
    }

    // Android 12+ can refuse a foreground-service start from a receiver. The documented exemptions
    // are BOOT_COMPLETED, LOCKED_BOOT_COMPLETED and MY_PACKAGE_REPLACED; USER_UNLOCKED and the OEM
    // quick-boot action are not on that list. An uncaught throw here would crash the app at boot,
    // so a refusal is caught and written to the in-app diagnostics log.
    //
    // After an exempt trigger a refusal is a real problem: the user gets a "tap to resume"
    // notification, because tapping a notification is itself an exemption and MainActivity.onStart()
    // then calls ensureRunning(). After a non-exempt trigger the start is a best-effort extra try
    // and the exempt broadcast normally follows, so it is logged quietly and nothing is shown.
    // The service is not retried from here because the platform would refuse again. The alarms, VPN
    // recovery and watchdog above are already armed.
    private fun startService(context: Context, intent: Intent, action: String) {
        try {
            context.startForegroundService(intent)
        } catch (e: Exception) {
            if (BootRecoveryPolicy.shouldPromptOnRefusal(action)) {
                StartupLogger.error(
                    TAG,
                    "Boot recovery could not start ForegroundTaskService after $action (${e.javaClass.simpleName})",
                    e,
                )
                runCatching { ServiceResumeNotifier.postStartRefused(context) }
            } else {
                StartupLogger.info(
                    TAG,
                    "Boot start after $action was refused as expected (${e.javaClass.simpleName}); waiting for BOOT_COMPLETED",
                )
            }
        }
    }

    private companion object {
        const val TAG = "BootReceiver"
    }

    private fun isUserUnlocked(context: Context): Boolean {
        return context.getSystemService(UserManager::class.java)?.isUserUnlocked == true
    }
}
