package com.tbtechs.focusflow.notifications

import com.tbtechs.focusflow.R
import android.app.NotificationChannel
import com.tbtechs.focusflow.ui.settings.AppLanguage
import android.app.NotificationManager
import android.content.Context
import android.graphics.Color

/**
 * Channels formerly created by notificationService.ts.
 *
 * Foreground-service and task-alarm channels remain owned by their existing
 * native components. These channels also include app-owned scheduled reminders
 * and the ongoing status card for a scheduled task.
 */
object NotificationChannels {
    const val TASK_REMINDERS = "task-reminders"
    const val LIVE_TASK_STATUS = "live-task-status"
    const val MORNING_DIGEST = "morning-digest"
    const val WEEKLY_REPORT = "weekly-report"
    const val ACHIEVEMENTS = "achievements"
    const val INSIGHTS = "insights"
    const val RESISTANCE = "resistance"
    const val DAY_RATING = "day-rating"
    const val HABIT_NUDGES = "habit-nudges"

    const val TASK_REMINDERS_NAME = "Task Reminders"
    const val LIVE_TASK_STATUS_NAME = "Live Task Status"
    const val MORNING_DIGEST_NAME = "Morning Digest"
    const val WEEKLY_REPORT_NAME = "Weekly Report"
    const val ACHIEVEMENTS_NAME = "Achievements"
    const val INSIGHTS_NAME = "Insights"
    const val RESISTANCE_NAME = "Resistance"

    fun createAll(context: Context) {
        val words = AppLanguage.localized(context.applicationContext)
        val channels = listOf(
            NotificationChannel(
                TASK_REMINDERS,
                words.getString(R.string.nt_ch_reminders_name),
                NotificationManager.IMPORTANCE_HIGH,
            ).apply {
                description = words.getString(R.string.nt_ch_reminders_desc)
                enableVibration(true)
                vibrationPattern = longArrayOf(0L, 250L, 250L, 250L)
                enableLights(true)
                lightColor = Color.parseColor("#6366f1")
                setSound(
                    android.media.RingtoneManager.getDefaultUri(
                        android.media.RingtoneManager.TYPE_NOTIFICATION,
                    ),
                    android.media.AudioAttributes.Builder()
                        .setUsage(android.media.AudioAttributes.USAGE_NOTIFICATION)
                        .setContentType(android.media.AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build(),
                )
            },
            NotificationChannel(
                LIVE_TASK_STATUS,
                words.getString(R.string.nt_ch_live_name),
                NotificationManager.IMPORTANCE_LOW,
            ).apply {
                description = words.getString(R.string.nt_ch_live_desc)
                setShowBadge(false)
                setSound(null, null)
                enableVibration(false)
            },
            NotificationChannel(
                MORNING_DIGEST,
                words.getString(R.string.nt_ch_morning_name),
                NotificationManager.IMPORTANCE_DEFAULT,
            ).apply {
                description = words.getString(R.string.nt_ch_morning_desc)
                enableVibration(true)
                vibrationPattern = longArrayOf(0L, 200L)
                enableLights(true)
                lightColor = Color.parseColor("#f59e0b")
                setSound(
                    android.media.RingtoneManager.getDefaultUri(
                        android.media.RingtoneManager.TYPE_NOTIFICATION,
                    ),
                    android.media.AudioAttributes.Builder()
                        .setUsage(android.media.AudioAttributes.USAGE_NOTIFICATION)
                        .setContentType(android.media.AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build(),
                )
            },
            NotificationChannel(
                WEEKLY_REPORT,
                words.getString(R.string.nt_ch_weekly_name),
                NotificationManager.IMPORTANCE_DEFAULT,
            ).apply {
                description = words.getString(R.string.nt_ch_weekly_desc)
                enableVibration(true)
                vibrationPattern = longArrayOf(0L, 200L)
                enableLights(true)
                lightColor = Color.parseColor("#6366f1")
                setSound(
                    android.media.RingtoneManager.getDefaultUri(
                        android.media.RingtoneManager.TYPE_NOTIFICATION,
                    ),
                    android.media.AudioAttributes.Builder()
                        .setUsage(android.media.AudioAttributes.USAGE_NOTIFICATION)
                        .setContentType(android.media.AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build(),
                )
            },
            NotificationChannel(
                ACHIEVEMENTS,
                words.getString(R.string.nt_ch_ach_name),
                NotificationManager.IMPORTANCE_DEFAULT,
            ).apply {
                description = words.getString(R.string.nt_ch_ach_desc)
                setShowBadge(true)
                enableVibration(true)
            },
            NotificationChannel(
                INSIGHTS,
                words.getString(R.string.nt_ch_insights_name),
                NotificationManager.IMPORTANCE_LOW,
            ).apply {
                description = words.getString(R.string.nt_ch_insights_desc)
                setShowBadge(false)
                enableVibration(false)
                setSound(null, null)
            },
            NotificationChannel(
                RESISTANCE,
                words.getString(R.string.nt_ch_resist_name),
                NotificationManager.IMPORTANCE_DEFAULT,
            ).apply {
                description = words.getString(R.string.nt_ch_resist_desc)
                setShowBadge(true)
                enableVibration(true)
            },
            NotificationChannel(
                DAY_RATING,
                words.getString(R.string.nt_ch_rating_name),
                NotificationManager.IMPORTANCE_LOW,
            ).apply {
                description = words.getString(R.string.nt_ch_rating_desc)
                setSound(null, null)
                enableVibration(false)
                setShowBadge(false)
            },
            NotificationChannel(
                HABIT_NUDGES,
                words.getString(R.string.nt_ch_habit_name),
                NotificationManager.IMPORTANCE_DEFAULT,
            ).apply {
                description = words.getString(R.string.nt_ch_habit_desc)
                setShowBadge(false)
            },
        )

        val manager = context.applicationContext.getSystemService(
            Context.NOTIFICATION_SERVICE,
        ) as? NotificationManager ?: return
        manager.createNotificationChannels(channels)
    }
}