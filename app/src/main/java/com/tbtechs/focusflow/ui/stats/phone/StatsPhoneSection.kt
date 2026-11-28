package com.tbtechs.focusflow.ui.stats.phone

import androidx.compose.ui.res.stringResource
import com.tbtechs.focusflow.R
import android.app.Activity
import com.tbtechs.focusflow.ui.theme.scaledSp
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tbtechs.focusflow.analytics.phone.PhoneReport
import com.tbtechs.focusflow.analytics.phone.PhoneText
import com.tbtechs.focusflow.ui.stats.StatsBlue
import com.tbtechs.focusflow.ui.stats.StatsCard
import com.tbtechs.focusflow.ui.stats.StatsGreen
import com.tbtechs.focusflow.ui.theme.SunAmber

/**
 * What the Stats screen shows about phone habits: one compact card (three numbers and one chart), plus the
 * nudge invitation while nudges are off. Everything else lives in Extra · Habits.
 */
@Composable
internal fun PhoneStatsSection(
    phoneViewModel: PhoneStatsViewModel,
    window: String,
    onOpenHabits: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val state by phoneViewModel.report.collectAsState()
    Column(modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        when (val s = state) {
            PhoneReportUiState.PermissionNeeded -> Unit // the "Usage access" card already explains this
            is PhoneReportUiState.Ready -> PhoneHabitsCard(s.report, window, onOpenHabits)
            else -> PhoneStateMessage(s, {})
        }
        NudgeCard(promoOnly = true)
    }
}

@Composable
private fun PhoneHabitsCard(report: PhoneReport, window: String, onOpenHabits: () -> Unit) {
    val screen = report.screenTime
    val single = isSingleDay(window)
    val f = rememberPhoneFmt()
    val hero = screenTimeHero(f, screen, window)
    val unlocks = unlocksHero(f, report.behaviour, window)
    val context = LocalContext.current
    val habitsDescription = stringResource(R.string.stats_phone_habits_screen_time, hero.value)

    StatsCard {
        Column(
            Modifier.padding(16.dp).semantics { contentDescription = habitsDescription },
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(R.string.stats_phone_habits), modifier = Modifier.weight(1f), fontSize = 16.scaledSp, fontWeight = FontWeight.ExtraBold)
                val shareTitle = stringResource(R.string.stats_share_summary_title)
                TextButton(onClick = { shareText(context, shareSummaryText(f, report, window), shareTitle) }) { Text(stringResource(R.string.stats_share)) }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PhoneHabitTile(hero.value, stringResource(if (single) R.string.stats_tile_screen_on else R.string.stats_tile_screen_on_day), StatsBlue, Modifier.weight(1f))
                if (unlocks != null) {
                    PhoneHabitTile(unlocks.value, shortUnlockLabel(unlocks, single), StatsGreen, Modifier.weight(1f))
                }
                screen.peakHour?.let {
                    PhoneHabitTile(f.hour(it), stringResource(R.string.stats_tile_busiest_hour), SunAmber, Modifier.weight(1f))
                }
            }
            if (single) {
                HourBars(
                    values = screen.screenOnByHourAvgMs.map { it.toFloat() },
                    contentDescription = stringResource(R.string.stats_bar_chart_of_screen_on),
                    highlightIndex = screen.peakHour,
                    height = 56.dp,
                )
            } else if (screen.days.size >= 2) {
                val shown = screen.days.takeLast(30)
                DayBars(
                    points = toDayBarPoints(shown, screen.highest?.date, f.locale),
                    contentDescription = stringResource(R.string.stats_bar_chart_of_screen_time, shown.size),
                    height = 56.dp,
                )
            }
            TextButton(onClick = onOpenHabits, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.stats_see_your_habits)) }
        }
    }
}

/** Unlocks or wake-ups, per day or in total → a label short enough for a third of the card. */
@Composable
private fun shortUnlockLabel(hero: HeroText, single: Boolean): String = stringResource(
    when {
        hero.wakes -> if (single) R.string.stats_tile_wakeups else R.string.stats_tile_wakeups_day
        else -> if (single) R.string.stats_tile_unlocks else R.string.stats_tile_unlocks_day
    },
)

/** Opens the system share sheet with a plain-text summary. Nothing is sent until the person picks an app. */
private fun shareText(context: Context, text: String, title: String) {
    val send = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, text)
    }
    val chooser = Intent.createChooser(send, title)
    if (context !is Activity) chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    try {
        context.startActivity(chooser)
    } catch (_: ActivityNotFoundException) {
        // No app can take plain text; nothing to do.
    }
}
