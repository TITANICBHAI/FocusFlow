package com.tbtechs.focusflow.notifications.status

import android.content.Context
import com.tbtechs.focusflow.R
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale

/**
 * Words and time format used by the ongoing status card.
 *
 * [StatusCardMapper] stays free of Android resources so it can be unit tested; the service passes
 * [ResourceStatusCardStrings] and tests use the English default.
 */
interface StatusCardStrings {
    fun idleChecking(): String
    fun idleNeedsAttention(): String
    fun idleOk(): String
    fun ends(endLabel: String): String
    fun next(name: String): String
    fun breakTitle(taskName: String): String
    fun breakText(): String
    fun breakSubText(): String
    fun endTime(time: ZonedDateTime, locale: Locale): String
}

object EnglishStatusCardStrings : StatusCardStrings {
    override fun idleChecking() = "Checking protection status — tap to open"
    override fun idleNeedsAttention() = "Needs attention — tap to fix"
    override fun idleOk() = "Monitoring active — tap to open"
    override fun ends(endLabel: String) = "ends $endLabel"
    override fun next(name: String) = "Next: $name"
    override fun breakTitle(taskName: String) = "☕ Break · $taskName"
    override fun breakText() = "Apps temporarily unlocked"
    override fun breakSubText() = "Back to work when the break ends"

    override fun endTime(time: ZonedDateTime, locale: Locale): String {
        val hour = time.hour
        val hour12 = if (hour % 12 == 0) 12 else hour % 12
        val amPm = if (hour < 12) "AM" else "PM"
        return String.format(locale, "%d:%02d %s", hour12, time.minute, amPm)
    }
}

/** Reads the words from string resources; pass a context that follows the in-app language. */
class ResourceStatusCardStrings(private val context: Context) : StatusCardStrings {
    override fun idleChecking() = context.getString(R.string.nt_sc_checking)
    override fun idleNeedsAttention() = context.getString(R.string.nt_sc_attention)
    override fun idleOk() = context.getString(R.string.nt_sc_ok)
    override fun ends(endLabel: String) = context.getString(R.string.nt_sc_ends, endLabel)
    override fun next(name: String) = context.getString(R.string.nt_sc_next, name)
    override fun breakTitle(taskName: String) = context.getString(R.string.nt_sc_break_title, taskName)
    override fun breakText() = context.getString(R.string.nt_sc_break_text)
    override fun breakSubText() = context.getString(R.string.nt_sc_break_sub)

    override fun endTime(time: ZonedDateTime, locale: Locale): String {
        val shown = context.resources.configuration.locales[0] ?: locale
        return DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT).withLocale(shown).format(time)
    }
}
