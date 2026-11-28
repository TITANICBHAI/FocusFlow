package com.tbtechs.focusflow.ui.stats.phone

import com.tbtechs.focusflow.R
import com.tbtechs.focusflow.analytics.ANALYTICS_TODAY
import com.tbtechs.focusflow.analytics.ANALYTICS_YESTERDAY
import com.tbtechs.focusflow.analytics.phone.AppsSection
import com.tbtechs.focusflow.analytics.phone.AverageBasis
import com.tbtechs.focusflow.analytics.phone.PhoneBehaviourSection
import com.tbtechs.focusflow.analytics.phone.PhoneCoverage
import com.tbtechs.focusflow.analytics.phone.ScreenTimeSection
import kotlin.math.roundToInt

/** Wording for the phone cards on the Stats screen. Pure; every number and phrase goes through [PhoneFmt]. */
internal data class HeroText(val value: String, val caption: String, val wakes: Boolean = false)

internal fun isSingleDay(window: String): Boolean = window == ANALYTICS_TODAY || window == ANALYTICS_YESTERDAY

private const val NO_VALUE = "—"

internal fun screenTimeHero(f: PhoneFmt, s: ScreenTimeSection, window: String): HeroText {
    if (isSingleDay(window)) {
        return HeroText(
            f.duration(s.totalScreenOnMs),
            f.text(if (window == ANALYTICS_TODAY) R.string.ph_hero_screen_on_today else R.string.ph_hero_screen_on_yesterday),
        )
    }
    val avg = s.avgScreenOnPerDayMs
    return when {
        avg == null || s.averageBasis == AverageBasis.NONE -> HeroText(NO_VALUE, f.text(R.string.ph_hero_not_enough_days))
        s.averageBasis == AverageBasis.COMPLETE_DAYS ->
            HeroText(f.duration(avg), f.text(R.string.ph_hero_day_average, f.days(s.averageDays)))
        else -> HeroText(f.duration(avg), f.text(R.string.ph_hero_so_far_today))
    }
}

/** `null` means "no activity to show". */
internal fun unlocksHero(f: PhoneFmt, b: PhoneBehaviourSection, window: String): HeroText? {
    val single = isSingleDay(window)
    if (b.unlockSignalAvailable) {
        return if (single) {
            HeroText(b.unlocks.toString(), f.text(R.string.ph_hero_unlocks))
        } else {
            HeroText(b.unlocksPerDay?.roundToInt()?.toString() ?: NO_VALUE, f.text(R.string.ph_hero_unlocks_day))
        }
    }
    return if (single) {
        if (b.wakes >= 5) HeroText(b.wakes.toString(), f.text(R.string.ph_hero_wakeups), wakes = true) else null
    } else {
        val perDay = b.wakesPerDay ?: 0.0
        if (perDay >= 1.0) HeroText(perDay.roundToInt().toString(), f.text(R.string.ph_hero_wakeups_day), wakes = true) else null
    }
}

internal fun coverageNote(f: PhoneFmt, c: PhoneCoverage, window: String): String? {
    if (isSingleDay(window)) return null
    val n = c.partialDays + c.missingDays
    if (n == 0) return null
    return f.text(R.string.ph_coverage_note, f.days(n))
}

/** "In apps: …" under the hero, or `null` when there is nothing to say. */
internal fun inAppsText(f: PhoneFmt, s: ScreenTimeSection, window: String): String? =
    if (isSingleDay(window)) {
        s.totalAppMs.takeIf { it > 0L }?.let { f.text(R.string.ph_in_apps, f.duration(it)) }
    } else {
        s.avgAppPerDayMs?.takeIf { it > 0L }?.let { f.text(R.string.ph_in_apps_day, f.duration(it)) }
    }

internal fun weekdayWeekendNote(f: PhoneFmt, s: ScreenTimeSection): String? {
    val weekday = s.weekday ?: return null
    val weekend = s.weekend ?: return null
    return f.text(R.string.ph_weekday_weekend, f.duration(weekday.avgMs), f.duration(weekend.avgMs), weekday.days, weekend.days)
}

internal fun wakeUpsStat(f: PhoneFmt, b: PhoneBehaviourSection, window: String): String =
    if (isSingleDay(window)) b.wakes.toString() else b.wakesPerDay?.let { f.text(R.string.ph_per_day, it.roundToInt()) } ?: NO_VALUE

internal fun gapStat(f: PhoneFmt, b: PhoneBehaviourSection): String = b.avgGapBetweenUnlocksMs?.let { f.duration(it) } ?: NO_VALUE

internal fun quickChecksStat(f: PhoneFmt, b: PhoneBehaviourSection): String = b.quickCheckSharePercent?.let { f.percent(it) } ?: NO_VALUE

/** Caption under the by-day chart; `null` when 7 days or fewer are shown. */
internal fun byDayCaption(f: PhoneFmt, dayCount: Int): String? =
    if (dayCount > 7) f.text(R.string.ph_last_days, minOf(dayCount, 30)) else null

internal fun busiestCaption(f: PhoneFmt, peakHour: Int?, window: String): String? =
    peakHour?.let {
        f.text(if (isSingleDay(window)) R.string.ph_busiest_around else R.string.ph_busiest_around_avg, f.hour(it))
    }

internal fun appsFootnote(f: PhoneFmt, apps: AppsSection): String = f.text(R.string.ph_apps_footnote, f.duration(apps.totalMs))

internal data class TopAppRow(val title: String, val subtitle: String?, val fraction: Float, val trailing: String)

internal fun topAppRows(f: PhoneFmt, apps: AppsSection, limit: Int = 6): List<TopAppRow> {
    val rows = apps.apps.take(limit).map { app ->
        TopAppRow(
            title = app.appName,
            subtitle = f.duration(app.totalMs) + " · " + f.count(app.opens, R.string.ph_n_opens_one, R.string.ph_n_opens_many),
            fraction = (app.sharePercent / 100.0).toFloat().coerceIn(0f, 1f),
            trailing = f.percent(app.sharePercent.roundToInt()),
        )
    }
    // Everything not listed above: the listed-but-cut apps plus the time in apps beyond the 30 the section keeps.
    var omitted = apps.apps.drop(limit).sumOf { it.sharePercent }
    if (apps.totalMs > 0L) omitted += apps.othersMs * 100.0 / apps.totalMs
    if (omitted < 0.5) return rows
    return rows + TopAppRow(f.text(R.string.ph_other_apps), null, (omitted / 100.0).toFloat().coerceIn(0f, 1f), f.percent(omitted.roundToInt()))
}
