package com.tbtechs.focusflow.enforcement.receivers

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.SystemClock
import com.tbtechs.focusflow.enforcement.ForegroundServiceKeeper

/**
 * Periodically restarts the foreground service if the system killed it and did not bring it back.
 *
 * The alarm is inexact (no exact-alarm permission) and does not wake a sleeping phone: blocking only
 * matters once the phone is in use. On Android 12+ the start succeeds when the user has turned
 * battery optimisation off for the app; otherwise it is refused and logged.
 */
class ServiceKeepAliveReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != ACTION_KEEP_ALIVE) return
        // Re-arms the alarm too, or cancels it when the service is no longer wanted.
        ForegroundServiceKeeper.ensureRunning(context, "keep_alive_alarm")
    }

    companion object {
        private const val ACTION_KEEP_ALIVE = "com.tbtechs.focusflow.SERVICE_KEEP_ALIVE"
        private const val REQUEST_CODE = 8802
        private const val INTERVAL_MS = 15 * 60_000L

        fun schedule(context: Context) {
            runCatching {
                val alarms = context.getSystemService(AlarmManager::class.java) ?: return
                alarms.setAndAllowWhileIdle(
                    AlarmManager.ELAPSED_REALTIME,
                    SystemClock.elapsedRealtime() + INTERVAL_MS,
                    pendingIntent(context),
                )
            }
        }

        fun cancel(context: Context) {
            runCatching {
                context.getSystemService(AlarmManager::class.java)?.cancel(pendingIntent(context))
            }
        }

        private fun pendingIntent(context: Context): PendingIntent =
            PendingIntent.getBroadcast(
                context,
                REQUEST_CODE,
                Intent(context, ServiceKeepAliveReceiver::class.java).setAction(ACTION_KEEP_ALIVE),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
    }
}
