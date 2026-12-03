package com.tbtechs.focusflow.ui.stats.phone

import androidx.compose.ui.res.stringResource
import com.tbtechs.focusflow.R
import androidx.compose.foundation.clickable
import com.tbtechs.focusflow.ui.theme.scaledSp
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tbtechs.focusflow.analytics.phone.PhoneReport
import com.tbtechs.focusflow.analytics.phone.insights.InsightKind
import com.tbtechs.focusflow.analytics.phone.insights.PhoneInsight
import com.tbtechs.focusflow.analytics.phone.insights.PhoneInsightsResult
import com.tbtechs.focusflow.ui.stats.StatsBlue
import com.tbtechs.focusflow.ui.stats.StatsCard
import com.tbtechs.focusflow.ui.stats.StatsGreen
import com.tbtechs.focusflow.ui.stats.StatsRed
import com.tbtechs.focusflow.ui.theme.DarkTextMuted
import com.tbtechs.focusflow.ui.theme.SunAmber

private const val INSIGHTS_PREVIEW = 3

/**
 * Extra · Habits: the nudge switch, what FocusFlow noticed, then one visual card each for phone use,
 * time of day, distraction and focus. Numbers first, no explanations — those live in Settings.
 */
@Composable
internal fun ExtraHabitsTab(
    report: PhoneReport,
    window: String,
    insightsState: PhoneInsightsUiState,
    onBlockApp: (String?) -> Unit,
    modifier: Modifier = Modifier,
) {
    ExtraTabList(modifier) {
        item { NudgeCard() }
        item { NoticedCard(insightsState) }
        item { PhoneUseCard(report, window) }
        item { TimeOfDayCard(report, window) }
        item { DistractionCard(report, window, onBlockApp) }
        if (report.focus.sessions > 0 || report.focus.blockedAttempts > 0) {
            item { FocusCard(report) }
        }
    }
}

@Composable
private fun NoticedCard(state: PhoneInsightsUiState) {
    var showAll by remember { mutableStateOf(false) }
    var openId by remember { mutableStateOf<String?>(null) }
    ExtraCard(stringResource(R.string.stats_what_we_noticed)) {
        val result = (state as? PhoneInsightsUiState.Loaded)?.result
        when (result) {
            null -> PhoneMutedNote(stringResource(R.string.stats_looking_at_your_habits))
            is PhoneInsightsResult.Building -> PhoneMutedNote(buildingMessage(rememberPhoneFmt(), result.completeDays))
            is PhoneInsightsResult.Failed -> PhoneMutedNote(stringResource(R.string.ph_insights_failed))
            PhoneInsightsResult.PermissionNeeded -> PhoneMutedNote(stringResource(R.string.stats_allow_usage_access_to_see))
            is PhoneInsightsResult.Ready -> {
                val items = result.insights.filter { it.kind != InsightKind.DATA_NOTE }
                if (items.isEmpty()) {
                    PhoneMutedNote(stringResource(R.string.ph_insights_empty))
                } else {
                    val shown = if (showAll) items else items.take(INSIGHTS_PREVIEW)
                    shown.forEach { insight ->
                        InsightLine(insight, expanded = openId == insight.id) {
                            openId = if (openId == insight.id) null else insight.id
                        }
                    }
                    if (items.size > INSIGHTS_PREVIEW) {
                        TextButton(onClick = { showAll = !showAll }) {
                            Text(if (showAll) stringResource(R.string.stats_show_less) else stringResource(R.string.stats_show_all_n, items.size))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun InsightLine(insight: PhoneInsight, expanded: Boolean, onToggle: () -> Unit) {
    val accent = when (insight.direction) {
        com.tbtechs.focusflow.analytics.phone.TrendDirection.UP -> StatsRed
        com.tbtechs.focusflow.analytics.phone.TrendDirection.DOWN -> StatsGreen
        else -> StatsBlue
    }
    Row(
        Modifier
            .fillMaxWidth()
            .clickable(onClickLabel = stringResource(if (expanded) R.string.settings_collapse else R.string.settings_expand), role = Role.Button, onClick = onToggle)
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(directionGlyph(insight.direction).ifEmpty { "●" }, color = accent, fontSize = 14.scaledSp)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(insight.title, fontSize = 15.scaledSp, fontWeight = FontWeight.SemiBold)
            if (expanded) Text(insight.message, fontSize = 13.scaledSp, color = DarkTextMuted)
        }
    }
}

@Composable
private fun PhoneUseCard(report: PhoneReport, window: String) {
    val b = report.behaviour
    val single = isSingleDay(window)
    val f = rememberPhoneFmt()
    val unlockHero = unlocksHero(f, b, window)
    ExtraCard(stringResource(R.string.stats_phone_use)) {
        if (b.daysWithData <= 0 && b.unlocks <= 0 && b.wakes <= 0) {
            PhoneMutedNote(stringResource(R.string.stats_no_phone_activity_yet))
            return@ExtraCard
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (unlockHero != null) {
                PhoneHabitTile(unlockHero.value, stringResource(if (b.unlockSignalAvailable) R.string.stats_unlocks else R.string.stats_wakeups), StatsBlue, Modifier.weight(1f))
            }
            b.quickCheckSharePercent?.let {
                PhoneHabitTile(phonePercent(it), stringResource(R.string.stats_quick_checks), SunAmber, Modifier.weight(1f))
            }
            if (b.longestSessionMs > 0L) {
                PhoneHabitTile(phoneDuration(b.longestSessionMs), stringResource(R.string.stats_longest_session), StatsGreen, Modifier.weight(1f))
            }
        }
        val byHour = if (b.unlockSignalAvailable) b.unlocksByHour else b.wakesByHour
        HourBars(
            values = byHour.map { it.toFloat() },
            contentDescription = stringResource(if (b.unlockSignalAvailable) R.string.stats_bar_chart_unlocks else R.string.stats_bar_chart_wakeups),
            highlightIndex = busiestHour(byHour),
            height = 64.dp,
        )
        val firstApps = topFirstAppRows(rememberPhoneFmt(), report)
        if (firstApps.isNotEmpty()) {
            PhoneSectionTitle(stringResource(R.string.stats_first_app_you_open), Modifier.padding(top = 4.dp))
            firstApps.forEach { ShareRow(it.title, it.subtitle, it.fraction, it.trailing) }
        }
        if (!single && b.avgGapBetweenUnlocksMs != null) {
            PhoneMutedNote(stringResource(R.string.stats_about_between_unlocks, phoneDuration(b.avgGapBetweenUnlocksMs)))
        }
    }
}

private fun topFirstAppRows(f: PhoneFmt, report: PhoneReport): List<TopAppRow> =
    report.behaviour.firstApps.take(3).map { row ->
        TopAppRow(
            title = row.appName,
            subtitle = null,
            fraction = (row.shareOfUnlocksPercent / 100.0).toFloat().coerceIn(0f, 1f),
            trailing = f.percent(Math.round(row.shareOfUnlocksPercent).toInt()),
        )
    }

@Composable
private fun TimeOfDayCard(report: PhoneReport, window: String) {
    val f = rememberPhoneFmt()
    val rows = partOfDayRows(f, report.screenTime.screenOnByHourAvgMs, window)
    val days = report.screenTime.days
    val weekday = showWeekdayChart(days)
    if (rows.isEmpty() && !weekday) return
    ExtraCard(stringResource(R.string.stats_time_of_day)) {
        rows.forEach { ShareRow(it.title, it.subtitle, it.fraction, it.trailing) }
        if (weekday) {
            val avgs = weekdayAverages(days)
            PhoneSectionTitle(stringResource(R.string.stats_by_weekday), Modifier.padding(top = 4.dp))
            DayBars(points = weekdayBarPoints(f, avgs), contentDescription = stringResource(R.string.stats_average_screen_time_for_each), height = 72.dp)
            weekdayCaption(f, avgs)?.let { PhoneMutedNote(it) }
        }
    }
}

@Composable
private fun DistractionCard(report: PhoneReport, window: String, onBlockApp: (String?) -> Unit) {
    val f = rememberPhoneFmt()
    val d = report.distraction
    if (d.distractionMs <= 0L && d.apps.isEmpty()) return
    ExtraCard(stringResource(R.string.stats_distraction)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            PhoneHabitTile(phoneDuration(d.distractionMs), stringResource(R.string.stats_in_distracting_apps), StatsRed, Modifier.weight(1f))
            d.sharePercent?.let { PhoneHabitTile(phonePercent(it), stringResource(R.string.stats_of_your_app_time), SunAmber, Modifier.weight(1f)) }
            d.peakHour?.let { PhoneHabitTile(phoneHour(it), stringResource(R.string.stats_peak_hour), StatsBlue, Modifier.weight(1f)) }
        }
        distractionChangeText(f, d)?.let { PhoneMutedNote(it) }
        d.apps.take(3).forEach { app ->
            ShareRow(
                title = app.appName,
                subtitle = phoneDuration(app.totalMs),
                fraction = (app.sharePercent / 100.0).toFloat().coerceIn(0f, 1f),
                trailing = phonePercent(Math.round(app.sharePercent).toInt()),
            )
        }
        HourBars(
            values = d.byHourMs.map { it.toFloat() },
            contentDescription = stringResource(R.string.stats_bar_chart_of_time_in),
            highlightIndex = d.peakHour,
            height = 56.dp,
        )
        if (d.reflexApps.isNotEmpty()) {
            PhoneSectionTitle(stringResource(R.string.stats_opened_on_reflex), Modifier.padding(top = 4.dp))
            d.reflexApps.take(3).forEach { app ->
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    PhoneListRow(app.appName, reflexSubtitle(f, app), Modifier.weight(1f))
                    TextButton(onClick = { onBlockApp(app.packageName) }) { Text(stringResource(R.string.stats_block)) }
                }
            }
        }
    }
}

@Composable
private fun FocusCard(report: PhoneReport) {
    val fmt = rememberPhoneFmt()
    val f = report.focus
    ExtraCard(stringResource(R.string.stats_focus)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            PhoneHabitTile(phoneDuration(f.focusMs), stringResource(R.string.stats_focus_time), StatsGreen, Modifier.weight(1f))
            heldRatePercent(f)?.let { PhoneHabitTile(phonePercent(it), stringResource(R.string.stats_sessions_held), StatsBlue, Modifier.weight(1f)) }
            PhoneHabitTile(f.blockedAttempts.toString(), stringResource(R.string.stats_blocked_attempts), SunAmber, Modifier.weight(1f))
        }
        if (f.blockedByHour.any { it > 0 }) {
            HourBars(
                values = f.blockedByHour.map { it.toFloat() },
                contentDescription = stringResource(R.string.stats_bar_chart_of_blocked_attempts),
                highlightIndex = f.blockedPeakHour,
                height = 56.dp,
            )
        }
        blockedAppRows(fmt, f).take(3).forEach { ShareRow(it.title, it.subtitle, it.fraction, it.trailing) }
    }
}
