package com.tbtechs.focusflow.enforcement

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import com.tbtechs.focusflow.MainActivity
import com.tbtechs.focusflow.R
import com.tbtechs.focusflow.ui.settings.AppLanguage

/**
 * Tells the user when Android refused to restart the FocusFlow foreground service after a reboot.
 *
 * Tapping a notification is a documented exemption from the background-start rule, and the tap
 * opens MainActivity directly (no receiver in between), whose onStart() restarts the service.
 * [clear] runs once the service is up again.
 */
object ServiceResumeNotifier {
    private const val CHANNEL_ID = "focusflow_resume_prompt"
    private const val NOTIFICATION_ID = 1007

    fun postStartRefused(context: Context) {
        val appContext = context.applicationContext
        val manager = appContext.getSystemService(NotificationManager::class.java) ?: return
        if (
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            appContext.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) !=
                PackageManager.PERMISSION_GRANTED
        ) {
            return
        }
        if (!manager.areNotificationsEnabled()) return

        val words = AppLanguage.localized(appContext)
        if (manager.getNotificationChannel(CHANNEL_ID) == null) {
            manager.createNotificationChannel(
                NotificationChannel(
                    CHANNEL_ID,
                    words.getString(R.string.nt_ch_resume_name),
                    NotificationManager.IMPORTANCE_DEFAULT,
                ).apply {
                    description = words.getString(R.string.nt_ch_resume_desc)
                },
            )
        }

        val tap = PendingIntent.getActivity(
            appContext,
            NOTIFICATION_ID,
            Intent(appContext, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val notification = NotificationCompat.Builder(appContext, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(words.getString(R.string.nt_resume_title))
            .setContentText(words.getString(R.string.nt_resume_text))
            .setStyle(NotificationCompat.BigTextStyle().bigText(words.getString(R.string.nt_resume_big)))
            .setCategory(NotificationCompat.CATEGORY_STATUS)
            .setAutoCancel(true)
            .setContentIntent(tap)
            .build()
        manager.notify(NOTIFICATION_ID, notification)
    }

    fun clear(context: Context) {
        context.applicationContext.getSystemService(NotificationManager::class.java)?.cancel(NOTIFICATION_ID)
    }
}
