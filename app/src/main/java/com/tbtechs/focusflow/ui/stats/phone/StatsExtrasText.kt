package com.tbtechs.focusflow.ui.stats.phone

import com.tbtechs.focusflow.analytics.ANALYTICS_ALL_TIME
import com.tbtechs.focusflow.analytics.ANALYTICS_THREE_MONTHS
import com.tbtechs.focusflow.analytics.ANALYTICS_TODAY
import com.tbtechs.focusflow.analytics.ANALYTICS_WEEK
import com.tbtechs.focusflow.analytics.ANALYTICS_YESTERDAY
import com.tbtechs.focusflow.analytics.phone.DayCoverage
import com.tbtechs.focusflow.analytics.phone.DayPoint
import com.tbtechs.focusflow.analytics.phone.PhonePeriod
import com.tbtechs.focusflow.analytics.phone.PhoneReport
import com.tbtechs.focusflow.R
import java.time.DayOfWeek
import java.time.format.TextStyle
import java.util.Locale
import kotlin.math.roundToInt

/** Pure helpers for three small extras on the Stats screen: weekday pattern, part-of-day split, share summary. */

// ---------------------------------------------------------------------------------------------- weekday pattern

/** Fewest complete days before the weekday chart is worth showing (about two of each weekday). */
internal const val WEEKDAY_CHART_MIN_COMPLETE_DAYS = 14

/** Fewest complete days of one weekday before its bar is drawn at full strength. */
internal const val WEEKDAY_MIN_SAMPLES = 2

internal data class WeekdayAverage(val day: DayOfWeek, val avgMs: Long?, val days: Int)

/** Average screen time for each weekday, Monday first, from COMPLETE days only. */
internal fun weekdayAverages(days: List<DayPoint>): List<WeekdayAverage> {
    val complete = days.filter { it.coverage == DayCoverage.COMPLETE }
    return DayOfWeek.entries.map { dow ->
        val mine = complete.filter { it.date.dayOfWeek == dow }
        WeekdayAverage(dow, if (mine.isEmpty()) null else mine.sumOf { it.screenOnMs } / mine.size, mine.size)
    }
}

internal fun showWeekdayChart(days: List<DayPoint>): Boolean =
    days.count { it.coverage == DayCoverage.COMPLETE } >= WEEKDAY_CHART_MIN_COMPLETE_DAYS

/** The weekday with the highest average (the earliest in the week on a tie), or `null` when nothing is measured. */
internal fun highestWeekday(avgs: List<WeekdayAverage>): WeekdayAverage? =
    avgs.filter { it.avgMs != null }.maxWithOrNull(compareBy<WeekdayAverage> { it.avgMs }.thenByDescending { it.day.value })

internal fun weekdayBarPoints(f: PhoneFmt, avgs: List<WeekdayAverage>): List<DayBarPoint> {
    val top = highestWeekday(avgs)?.day
    return avgs.map { a ->
        DayBarPoint(
            label = a.day.getDisplayName(TextStyle.NARROW, f.locale),
            value = (a.avgMs ?: 0L).toFloat(),
            dimmed = a.avgMs == null || a.days < WEEKDAY_MIN_SAMPLES,
            highlighted = a.day == top,
        )
    }
}

internal fun weekdayCaption(f: PhoneFmt, avgs: List<WeekdayAverage>): String? {
    val top = highestWeekday(avgs) ?: return null
    val name = top.day.getDisplayName(TextStyle.FULL, f.locale)
    return f.text(R.string.ph_highest_on, name, f.duration(top.avgMs ?: 0L))
}

// ---------------------------------------------------------------------------------------------- part of the day

/** The name of a part of the day; the enum's own English label is only a code. */
internal fun periodName(f: PhoneFmt, p: PhonePeriod): String = f.text(
    when (p) {
        PhonePeriod.MORNING -> R.string.stats_period_morning
        PhonePeriod.AFTERNOON -> R.string.stats_period_afternoon
        PhonePeriod.EVENING -> R.string.stats_period_evening
        PhonePeriod.LATE_NIGHT -> R.string.stats_period_late_night
    },
)

private fun periodHours(f: PhoneFmt, p: PhonePeriod): String = f.text(
    when (p) {
        PhonePeriod.MORNING -> R.string.ph_period_morning_hours
        PhonePeriod.AFTERNOON -> R.string.ph_period_afternoon_hours
        PhonePeriod.EVENING -> R.string.ph_period_evening_hours
        PhonePeriod.LATE_NIGHT -> R.string.ph_period_late_night_hours
    },
)

/** Screen-on time split across morning / afternoon / evening / late night; empty when there is no screen time. */
internal fun partOfDayRows(f: PhoneFmt, hourlyMs: List<Long>, window: String): List<TopAppRow> {
    val perPeriod = LongArray(PhonePeriod.entries.size)
    hourlyMs.forEachIndexed { hour, ms -> if (hour in 0..23) perPeriod[PhonePeriod.of(hour).ordinal] += ms.coerceAtLeast(0L) }
    val total = perPeriod.sum()
    if (total <= 0L) return emptyList()
    return PhonePeriod.entries.map { p ->
        val ms = perPeriod[p.ordinal]
        val share = ms * 100.0 / total
        TopAppRow(
            title = periodName(f, p) + " · " + periodHours(f, p),
            subtitle = if (isSingleDay(window)) f.duration(ms) else f.text(R.string.ph_a_day, f.duration(ms)),
            fraction = (share / 100.0).toFloat().coerceIn(0f, 1f),
            trailing = f.percent(share.roundToInt()),
        )
    }
}

// ---------------------------------------------------------------------------------------------- share summary

internal fun windowPhrase(f: PhoneFmt, window: String): String = when (window) {
    ANALYTICS_TODAY -> f.text(R.string.ph_window_today)
    ANALYTICS_YESTERDAY -> f.text(R.string.ph_window_yesterday)
    ANALYTICS_WEEK -> f.text(R.string.ph_window_week)
    ANALYTICS_THREE_MONTHS -> f.text(R.string.ph_window_three_months)
    ANALYTICS_ALL_TIME -> f.text(R.string.ph_window_all_time)
    else -> ""
}

/** A short plain-text summary the person can send to someone. Only lines with real data are included. */
internal fun shareSummaryText(f: PhoneFmt, report: PhoneReport, window: String): String {
    val start = f.weekdayDate(report.range.start)
    val end = f.weekdayDate(report.range.end)
    val range = if (report.range.start == report.range.end) start else "$start – $end"
    val phrase = windowPhrase(f, window)
    val lines = mutableListOf<String>()
    lines += if (phrase.isEmpty()) f.text(R.string.ph_share_header, range) else f.text(R.string.ph_share_header_window, phrase, range)

    val hero = screenTimeHero(f, report.screenTime, window)
    if (hero.value != "—") lines += f.text(R.string.ph_share_screen, hero.value, hero.caption)

    unlocksHero(f, report.behaviour, window)?.let { lines += f.text(R.string.ph_share_phone, it.value, it.caption) }

    val top = report.apps.apps.filter { it.totalMs > 0L }.take(3)
    if (top.isNotEmpty()) lines += f.text(R.string.ph_share_most_used, top.joinToString(", ") { "${it.appName} (${f.duration(it.totalMs)})" })

    busiestCaption(f, report.screenTime.peakHour, window)?.let { lines += it }
    lines += f.text(R.string.ph_share_footer)
    return lines.joinToString("\n")
}
