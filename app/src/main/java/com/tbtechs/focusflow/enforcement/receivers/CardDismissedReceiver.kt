package com.tbtechs.focusflow.enforcement.receivers

import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.tbtechs.focusflow.data.repository.StartupLogger
import com.tbtechs.focusflow.enforcement.ForegroundTaskService

/**
 * Receives the status card's delete intent, which Android 14+ sends when the user swipes the
 * foreground-service card away, and asks the running service to post it again.
 *
 * It goes through a receiver instead of starting the service directly so that a late swipe event
 * can never start a service that has already stopped: if the service is not in the foreground
 * there is nothing to restore and this does nothing.
 */
class CardDismissedReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != ForegroundTaskService.ACTION_CARD_DISMISSED) return
        if (!ForegroundTaskService.isInForeground) return
        try {
            context.startService(
                Intent(context, ForegroundTaskService::class.java)
                    .setAction(ForegroundTaskService.ACTION_CARD_DISMISSED),
            )
        } catch (error: Exception) {
            // The once-a-minute check in the service still restores the card.
            StartupLogger.error(
                "CardDismissedReceiver",
                "Could not ask the service to restore its card: ${error.javaClass.simpleName}: ${error.message}",
                error,
            )
        }
    }

    companion object {
        private const val REQUEST_CODE = 0

        fun pendingIntent(context: Context): PendingIntent =
            PendingIntent.getBroadcast(
                context,
                REQUEST_CODE,
                Intent(context, CardDismissedReceiver::class.java)
                    .setAction(ForegroundTaskService.ACTION_CARD_DISMISSED),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
    }
}
