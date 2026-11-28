package com.tbtechs.focusflow.ui.stats.phone

import com.tbtechs.focusflow.R
import com.tbtechs.focusflow.analytics.phone.FocusBlockingSection
import com.tbtechs.focusflow.analytics.phone.PhoneText
import com.tbtechs.focusflow.analytics.phone.TrendDirection
import kotlin.math.roundToInt

/** Pure wording and chart data for the Extra · Focus tab. */
internal const val FOCUS_WEEK_BARS = 8

/** Held sessions as a share of ended sessions (held + interrupted), rounded; `null` when there are none. */
internal fun heldRatePercent(f: FocusBlockingSection): Int? {
    val ended = f.heldSessions + f.interruptedSessions
    if (ended <= 0) return null
    return (f.heldSessions * 100.0 / ended).roundToInt()
}

internal fun focusDurationLabels(f: PhoneFmt): List<String> = listOf(
    R.string.ph_focus_range_1, R.string.ph_focus_range_2, R.string.ph_focus_range_3, R.string.ph_focus_range_4, R.string.ph_focus_range_5,
).map { f.text(it) }

internal fun blockedAppRows(fmt: PhoneFmt, f: FocusBlockingSection): List<TopAppRow> = f.blockedApps.map { app ->
    TopAppRow(
        title = app.appName,
        subtitle = fmt.count(app.attempts, R.string.ph_n_attempts_one, R.string.ph_n_attempts_many),
        fraction = (app.sharePercent / 100.0).toFloat().coerceIn(0f, 1f),
        trailing = fmt.percent(app.sharePercent.roundToInt()),
    )
}

/** Eight weekly bars of blocked attempts, oldest first: "−7w" … "−1w", "Now". Missing older weeks are empty and dimmed. */
internal fun weekBarPoints(fmt: PhoneFmt, f: FocusBlockingSection): List<DayBarPoint> {
    val weeks = f.weeks.takeLast(FOCUS_WEEK_BARS)
    val padding = FOCUS_WEEK_BARS - weeks.size
    return (0 until FOCUS_WEEK_BARS).map { i ->
        val week = if (i < padding) null else weeks[i - padding]
        DayBarPoint(
            label = if (i == FOCUS_WEEK_BARS - 1) fmt.text(R.string.ph_now) else fmt.text(R.string.ph_weeks_ago, FOCUS_WEEK_BARS - 1 - i),
            value = (week?.attempts ?: 0).toFloat(),
            dimmed = week == null,
            highlighted = i == FOCUS_WEEK_BARS - 1,
        )
    }
}

internal fun focusTrendText(fmt: PhoneFmt, f: FocusBlockingSection): String {
    val trend = f.trend ?: return fmt.text(R.string.ph_focus_trend_none)
    val before = fmt.decimal(trend.attemptsPerFocusHourBefore)
    val now = fmt.decimal(trend.attemptsPerFocusHourNow)
    val change = fmt.signedPercent(trend.changePercent)
    return when (trend.direction) {
        TrendDirection.DOWN -> fmt.text(R.string.ph_focus_trend_down, before, now, change)
        TrendDirection.UP -> fmt.text(R.string.ph_focus_trend_up, before, now, change)
        TrendDirection.FLAT -> fmt.text(R.string.ph_focus_trend_flat, before, now)
    }
}

internal fun focusSummaryLine(fmt: PhoneFmt, f: FocusBlockingSection): String =
    fmt.text(R.string.ph_focus_summary, fmt.count(f.sessions, R.string.ph_n_sessions_one, R.string.ph_n_sessions_many), fmt.duration(f.focusMs))
