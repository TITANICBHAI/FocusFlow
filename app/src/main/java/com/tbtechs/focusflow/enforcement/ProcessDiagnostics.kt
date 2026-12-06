package com.tbtechs.focusflow.enforcement

import android.app.ActivityManager
import android.app.ApplicationExitInfo
import android.content.Context
import android.os.Build
import com.tbtechs.focusflow.data.repository.StartupLogger
import java.time.Instant

/** Records in the in-app log why the process died, so "Android killed it" can be checked. */
object ProcessDiagnostics {
    private const val PREFS_NAME = "focusflow_diagnostics"
    private const val KEY_LAST_EXIT_MS = "last_logged_exit_ms"
    private const val MAX_TRACE_CHARS = 2_000

    fun installCrashRecorder() {
        val previous = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, error ->
            runCatching {
                StartupLogger.fatal(
                    "Crash",
                    "Thread ${thread.name}: ${error.stackTraceToString().take(MAX_TRACE_CHARS)}",
                )
            }
            previous?.uncaughtException(thread, error)
        }
    }

    /** Android 11+ keeps the reason for recent process deaths. Each one is logged once. */
    fun recordPreviousExits(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) return
        val manager = context.getSystemService(ActivityManager::class.java) ?: return
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val lastLogged = prefs.getLong(KEY_LAST_EXIT_MS, 0L)
        val exits = manager.getHistoricalProcessExitReasons(context.packageName, 0, 10)
            .filter { it.processName == context.packageName && it.timestamp > lastLogged }
            .sortedBy { it.timestamp }
        exits.forEach { exit ->
            StartupLogger.warn(
                "ProcessExit",
                "Process ended ${Instant.ofEpochMilli(exit.timestamp)}: " +
                    "${reasonName(exit.reason)}, importance=${exit.importance}, " +
                    (exit.description ?: "no description"),
            )
        }
        exits.lastOrNull()?.let { prefs.edit().putLong(KEY_LAST_EXIT_MS, it.timestamp).apply() }
    }

    private fun reasonName(reason: Int): String = when (reason) {
        ApplicationExitInfo.REASON_EXIT_SELF -> "exit_self"
        ApplicationExitInfo.REASON_SIGNALED -> "signaled"
        ApplicationExitInfo.REASON_LOW_MEMORY -> "low_memory"
        ApplicationExitInfo.REASON_CRASH -> "crash"
        ApplicationExitInfo.REASON_CRASH_NATIVE -> "native_crash"
        ApplicationExitInfo.REASON_ANR -> "anr"
        ApplicationExitInfo.REASON_INITIALIZATION_FAILURE -> "initialization_failure"
        ApplicationExitInfo.REASON_PERMISSION_CHANGE -> "permission_change"
        ApplicationExitInfo.REASON_EXCESSIVE_RESOURCE_USAGE -> "excessive_resource_usage"
        ApplicationExitInfo.REASON_USER_REQUESTED -> "user_requested_or_force_stop"
        ApplicationExitInfo.REASON_USER_STOPPED -> "user_stopped"
        ApplicationExitInfo.REASON_DEPENDENCY_DIED -> "dependency_died"
        ApplicationExitInfo.REASON_OTHER -> "other"
        else -> "reason_$reason"
    }
}
