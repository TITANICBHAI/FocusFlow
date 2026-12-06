package com.tbtechs.focusflow.enforcement

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.os.SystemClock
import android.os.UserManager
import android.provider.Settings
import android.util.Log
import com.tbtechs.focusflow.data.repository.SetupPersistenceManager
import com.tbtechs.focusflow.data.repository.StartupLogger
import com.tbtechs.focusflow.enforcement.receivers.ServiceKeepAliveReceiver

/**
 * Brings [ForegroundTaskService] back from places other than the boot broadcast: the accessibility
 * reconnect, the launcher and the keep-alive alarm. A refused start is logged, never thrown.
 *
 * It cannot undo a force-stop: Android cancels the app's alarms and receivers until the user opens it.
 */
object ForegroundServiceKeeper {
    private const val TAG = "ServiceKeeper"

    // On disk, not in memory: a start that crashes the process must still count.
    private const val HISTORY_PREFS = "focusflow_service_start"
    private const val KEY_BOOT_COUNT = "boot_count"
    private const val KEY_LAST_ATTEMPT = "last_attempt_elapsed_ms"
    private const val KEY_UNCONFIRMED = "unconfirmed"
    private const val KEY_REFUSED = "refused"

    @Volatile
    private var loggedMissingConsent = false

    /** The service reached the foreground and stayed up: forget earlier failures. */
    fun noteHealthyStart(context: Context) {
        context.getSharedPreferences(HISTORY_PREFS, Context.MODE_PRIVATE).edit().clear().apply()
    }

    private fun history(prefs: SharedPreferences): ServiceRecoveryPolicy.StartHistory? {
        if (!prefs.contains(KEY_LAST_ATTEMPT)) return null
        return ServiceRecoveryPolicy.StartHistory(
            bootCount = prefs.getInt(KEY_BOOT_COUNT, 0),
            lastAttemptElapsedMs = prefs.getLong(KEY_LAST_ATTEMPT, 0L),
            unconfirmed = prefs.getInt(KEY_UNCONFIRMED, 0),
            refused = prefs.getInt(KEY_REFUSED, 0),
        )
    }

    internal fun storedSession(prefs: SharedPreferences) = ServiceRecoveryPolicy.StoredSession(
        focusActive = prefs.getBoolean("focus_active", false),
        breakUntilMs = prefs.getLong("focus_break_until_ms", 0L),
        endMs = prefs.getLong("task_end_ms", 0L),
        durationMs = prefs.getLong("task_duration_ms", 0L),
        lastWrittenMs = prefs.getLong("task_last_written_ms", 0L),
    )

    fun ensureRunning(context: Context, source: String) {
        try {
            val app = context.applicationContext
            if (app.getSystemService(UserManager::class.java)?.isUserUnlocked != true) return

            val prefs = app.getSharedPreferences(
                AppBlockerAccessibilityService.PREFS_NAME,
                Context.MODE_PRIVATE,
            )
            val restore = ServiceRecoveryPolicy.restore(storedSession(prefs), System.currentTimeMillis())
            val consented = SetupPersistenceManager(app).isUserConsentedBackgroundService()
            if (!ServiceRecoveryPolicy.shouldKeepAlive(consented, restore)) {
                ServiceKeepAliveReceiver.cancel(app)
                if (!loggedMissingConsent) {
                    loggedMissingConsent = true
                    StartupLogger.warn(TAG, "Service not wanted by $source: no background-service consent stored")
                }
                return
            }
            ServiceKeepAliveReceiver.schedule(app)
            if (ForegroundTaskService.isInForeground) return

            val now = SystemClock.elapsedRealtime()
            val bootCount = Settings.Global.getInt(app.contentResolver, Settings.Global.BOOT_COUNT, 0)
            val attempts = app.getSharedPreferences(HISTORY_PREFS, Context.MODE_PRIVATE)
            val history = history(attempts)
            if (!ServiceRecoveryPolicy.mayAttemptStart(now, bootCount, history)) return
            val earlier = history?.takeIf { it.bootCount == bootCount }
            val unconfirmed = earlier?.unconfirmed ?: 0
            val refused = earlier?.refused ?: 0
            // Counted as unconfirmed before the call, with commit(), in case it takes the process down.
            attempts.edit()
                .putInt(KEY_BOOT_COUNT, bootCount)
                .putLong(KEY_LAST_ATTEMPT, now)
                .putInt(KEY_UNCONFIRMED, unconfirmed + 1)
                .putInt(KEY_REFUSED, refused)
                .commit()
            try {
                app.startForegroundService(
                    Intent(app, ForegroundTaskService::class.java)
                        .setAction(ForegroundTaskService.ACTION_ENSURE_RUNNING),
                )
                StartupLogger.warn(TAG, "Start requested by $source, ${now / 1000}s after boot")
            } catch (e: Exception) {
                // A catchable refusal is harmless, so it only lengthens the wait.
                attempts.edit()
                    .putInt(KEY_UNCONFIRMED, unconfirmed)
                    .putInt(KEY_REFUSED, refused + 1)
                    .apply()
                StartupLogger.warn(
                    TAG,
                    "Start requested by $source was refused: ${e.javaClass.simpleName}: ${e.message}",
                )
            }
        } catch (e: Exception) {
            Log.w(TAG, "Could not check the foreground service from $source", e)
        }
    }
}
