package com.tbtechs.focusflow.notifications

import android.content.Context
import com.tbtechs.focusflow.R
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale

/**
 * Words used by the task-reminder planner. The planner stays free of Android resources so it can be
 * unit tested; production callers pass [ResourceReminderStrings] and tests use the English default.
 */
interface ReminderStrings {
    fun duration(minutes: Int): String
    fun liveStart(endLabel: String): String
    fun preStart10(endLabel: String, duration: String): String
    fun preStart5(endLabel: String): String
    fun preStart1(endLabel: String): String
    fun atStart(duration: String, endLabel: String): String
    fun mid15(): String
    fun mid30(): String
    fun almostDoneTitle(taskTitle: String): String
    fun almostDoneText(): String
}

object EnglishReminderStrings : ReminderStrings {
    override fun duration(minutes: Int): String {
        val hours = minutes / 60
        val remainder = minutes % 60
        return when {
            hours > 0 && remainder > 0 -> "${hours}h ${remainder}m"
            hours > 0 -> "${hours}h"
            else -> "${minutes}m"
        }
    }

    override fun liveStart(endLabel: String) = "Task in progress · ends at $endLabel"
    override fun preStart10(endLabel: String, duration: String) =
        "Starting in 10 min · ends at $endLabel · $duration total"
    override fun preStart5(endLabel: String) = "Starting in 5 min · ends at $endLabel"
    override fun preStart1(endLabel: String) = "Starting in 1 min — get ready! Ends at $endLabel"
    override fun atStart(duration: String, endLabel: String) =
        "$duration session · ends at $endLabel — tap to open"
    override fun mid15() = "15 minutes in — how's it going?"
    override fun mid30() = "Half hour in — keep going!"
    override fun almostDoneTitle(taskTitle: String) = "⏳ $taskTitle — 1 minute left"
    override fun almostDoneText() = "Start wrapping up!"
}

class ResourceReminderStrings(private val context: Context) : ReminderStrings {
    override fun duration(minutes: Int): String {
        val hours = minutes / 60
        val remainder = minutes % 60
        return when {
            hours > 0 && remainder > 0 -> context.getString(R.string.nt_dur_hm, hours, remainder)
            hours > 0 -> context.getString(R.string.nt_dur_h, hours)
            else -> context.getString(R.string.nt_dur_m, minutes)
        }
    }

    override fun liveStart(endLabel: String) = context.getString(R.string.nt_rm_live, endLabel)
    override fun preStart10(endLabel: String, duration: String) =
        context.getString(R.string.nt_rm_pre10, endLabel, duration)
    override fun preStart5(endLabel: String) = context.getString(R.string.nt_rm_pre5, endLabel)
    override fun preStart1(endLabel: String) = context.getString(R.string.nt_rm_pre1, endLabel)
    override fun atStart(duration: String, endLabel: String) =
        context.getString(R.string.nt_rm_start, duration, endLabel)
    override fun mid15() = context.getString(R.string.nt_rm_mid15)
    override fun mid30() = context.getString(R.string.nt_rm_mid30)
    override fun almostDoneTitle(taskTitle: String) = context.getString(R.string.nt_rm_almost_title, taskTitle)
    override fun almostDoneText() = context.getString(R.string.nt_rm_almost_text)
}

/** Words used by the habit and phone-habit nudge planners (same approach as [ReminderStrings]). */
interface NudgeStrings {
    fun hourText(hour: Int): String
    fun windDownTitle(): String
    fun lateNightFinding(appName: String): String
    fun hardestHourTitle(): String
    fun hardestHourText(appName: String, hour: String): String
    fun aBlockedApp(): String
    fun heavyUseTitle(appName: String): String
    fun heavyUseText(appName: String, hour: String, limitMinutes: Int?): String
    fun entryAppTitle(appName: String): String
    fun entryAppText(appName: String, hour: String): String
    fun phoneLateNight(): String
    fun surgeTitle(appName: String): String
    fun surgeText(hour: String): String
    fun habitTitle(appName: String): String
    fun habitText(hour: String): String
}

object EnglishNudgeStrings : NudgeStrings {
    override fun hourText(hour: Int): String {
        val twelve = if (hour % 12 == 0) 12 else hour % 12
        return "$twelve ${if (hour < 12) "am" else "pm"}"
    }

    override fun windDownTitle() = "Wind down tonight"
    override fun lateNightFinding(appName: String) =
        "$appName has kept you up late recently. Block it before bed?"
    override fun hardestHourTitle() = "Your hardest hour is coming"
    override fun hardestHourText(appName: String, hour: String) =
        "You often try to open $appName around $hour. Start a block now?"
    override fun aBlockedApp() = "a blocked app"
    override fun heavyUseTitle(appName: String) = "$appName time"
    override fun heavyUseText(appName: String, hour: String, limitMinutes: Int?) =
        "You usually open $appName around $hour. " +
            (limitMinutes?.let { "Keep it to about $it min today?" } ?: "Set a limit for today?")
    override fun entryAppTitle(appName: String) = "Before you reach for $appName"
    override fun entryAppText(appName: String, hour: String) =
        "Around $hour you usually open $appName first. Start a short block now?"
    override fun phoneLateNight() = "Late-night screen time is creeping up. Put the phone down a little earlier?"
    override fun surgeTitle(appName: String) = "$appName is taking more of your day"
    override fun surgeText(hour: String) = "You use it most around $hour. Start a short block first?"
    override fun habitTitle(appName: String) = "Your $appName hour is coming"
    override fun habitText(hour: String) = "You usually open it around $hour. Take a break first?"
}

class ResourceNudgeStrings(private val context: Context) : NudgeStrings {
    override fun hourText(hour: Int): String {
        val locale = context.resources.configuration.locales[0] ?: Locale.getDefault()
        return DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT).withLocale(locale)
            .format(LocalTime.of(hour.coerceIn(0, 23), 0))
    }

    override fun windDownTitle() = context.getString(R.string.nt_nd_wind_title)
    override fun lateNightFinding(appName: String) = context.getString(R.string.nt_nd_late_text, appName)
    override fun hardestHourTitle() = context.getString(R.string.nt_nd_hard_title)
    override fun hardestHourText(appName: String, hour: String) =
        context.getString(R.string.nt_nd_hard_text, appName, hour)
    override fun aBlockedApp() = context.getString(R.string.nt_nd_blocked_app)
    override fun heavyUseTitle(appName: String) = context.getString(R.string.nt_nd_heavy_title, appName)
    override fun heavyUseText(appName: String, hour: String, limitMinutes: Int?) =
        if (limitMinutes != null) {
            context.getString(R.string.nt_nd_heavy_limit, appName, hour, limitMinutes)
        } else {
            context.getString(R.string.nt_nd_heavy_nolimit, appName, hour)
        }
    override fun entryAppTitle(appName: String) = context.getString(R.string.nt_nd_entry_title, appName)
    override fun entryAppText(appName: String, hour: String) =
        context.getString(R.string.nt_nd_entry_text, appName, hour)
    override fun phoneLateNight() = context.getString(R.string.nt_nd_phone_late)
    override fun surgeTitle(appName: String) = context.getString(R.string.nt_nd_surge_title, appName)
    override fun surgeText(hour: String) = context.getString(R.string.nt_nd_surge_text, hour)
    override fun habitTitle(appName: String) = context.getString(R.string.nt_nd_habit_title, appName)
    override fun habitText(hour: String) = context.getString(R.string.nt_nd_habit_text, hour)
}
