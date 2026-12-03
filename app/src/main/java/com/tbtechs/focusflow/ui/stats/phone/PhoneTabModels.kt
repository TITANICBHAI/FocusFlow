package com.tbtechs.focusflow.ui.stats.phone

import com.tbtechs.focusflow.R
import com.tbtechs.focusflow.analytics.phone.DistractionApp
import com.tbtechs.focusflow.analytics.phone.DistractionSection
import com.tbtechs.focusflow.analytics.phone.FirstAppRow
import com.tbtechs.focusflow.analytics.phone.PhoneBehaviourSection
import com.tbtechs.focusflow.analytics.phone.PhoneText
import com.tbtechs.focusflow.analytics.phone.ReflexApp
import com.tbtechs.focusflow.analytics.phone.RisingApp
import com.tbtechs.focusflow.analytics.phone.SessionBasis
import java.util.Locale
import kotlin.math.roundToInt

/** Pure wording for the Extra · Phone and Extra · Distraction tabs. */

/** Index of the largest value (earliest on ties), or `null` when nothing is above zero. */
internal fun busiestHour(byHour: List<Int>): Int? {
    var best = -1
    var bestValue = 0
    byHour.forEachIndexed { hour, v -> if (v > bestValue) { best = hour; bestValue = v } }
    return best.takeIf { it >= 0 }
}

internal fun unlockHourCaption(f: PhoneFmt, b: PhoneBehaviourSection, showWakes: Boolean): String {
    val total: Int
    val perDay: Double?
    val nounOne: Int
    val nounMany: Int
    val byHour: List<Int>
    if (showWakes) {
        total = b.wakes; perDay = b.wakesPerDay; nounOne = R.string.ph_n_wakeups_one; nounMany = R.string.ph_n_wakeups_many; byHour = b.wakesByHour
    } else {
        total = b.unlocks; perDay = b.unlocksPerDay; nounOne = R.string.ph_n_unlocks_one; nounMany = R.string.ph_n_unlocks_many; byHour = b.unlocksByHour
    }
    val perDayText = perDay?.roundToInt()?.toString() ?: "—"
    val count = f.count(total, nounOne, nounMany)
    val peak = busiestHour(byHour) ?: return f.text(R.string.ph_in_total_day, count, perDayText)
    return f.text(R.string.ph_in_total_day_peak, count, perDayText, f.hour(peak))
}

internal fun sessionHeadline(f: PhoneFmt, b: PhoneBehaviourSection): String {
    if (b.sessions <= 0) return f.text(R.string.ph_no_sessions)
    val share = b.quickCheckSharePercent ?: (b.quickChecks * 100.0 / b.sessions).roundToInt()
    return f.text(
        R.string.ph_quick_checks_headline,
        f.count(b.quickChecks, R.string.ph_n_quick_checks_one, R.string.ph_n_quick_checks_many),
        share,
        f.count(b.sessions, R.string.ph_n_sessions_one, R.string.ph_n_sessions_many),
    )
}

internal fun sessionBasisNote(f: PhoneFmt, b: PhoneBehaviourSection): String = when (b.sessionBasis) {
    SessionBasis.UNLOCK -> f.text(R.string.ph_basis_unlock)
    SessionBasis.SCREEN -> f.text(R.string.ph_basis_screen)
}

internal fun firstAppSubtitle(f: PhoneFmt, row: FirstAppRow): String =
    f.text(R.string.ph_first_app_sub, f.count(row.unlocks, R.string.ph_n_unlocks_one, R.string.ph_n_unlocks_many), f.decimal(row.perDay))

internal fun noAppRow(f: PhoneFmt, b: PhoneBehaviourSection): TopAppRow? {
    if (b.unlocksWithoutApp <= 0 || b.unlocks <= 0) return null
    val share = b.unlocksWithoutApp * 100.0 / b.unlocks
    return TopAppRow(
        title = f.text(R.string.ph_nothing_opened),
        subtitle = f.text(R.string.ph_nothing_opened_sub),
        fraction = (share / 100.0).toFloat().coerceIn(0f, 1f),
        trailing = f.percent(share.roundToInt()),
    )
}

internal fun distractionHeadline(f: PhoneFmt, d: DistractionSection): String {
    val duration = f.duration(d.distractionMs)
    return d.sharePercent?.let { f.text(R.string.ph_distraction_headline, duration, f.percent(it)) } ?: duration
}

internal fun distractionSubtitle(app: DistractionApp): String = app.reasons.joinToString(" · ")

internal fun reflexSubtitle(f: PhoneFmt, app: ReflexApp): String = f.text(
    R.string.ph_reflex_sub,
    f.count(app.opensPerActiveDay.roundToInt(), R.string.ph_n_opens_one, R.string.ph_n_opens_many),
    app.shortSessionSharePercent,
)

internal fun risingSubtitle(f: PhoneFmt, app: RisingApp): String =
    f.text(R.string.ph_rising_sub, f.duration(app.currentAvgMs), f.duration(app.previousAvgMs), f.signedPercent(app.changePercent))

internal fun distractionChangeText(f: PhoneFmt, d: DistractionSection): String? =
    d.changePercent?.let { f.text(R.string.ph_change_vs_previous, f.signedPercent(it)) }
