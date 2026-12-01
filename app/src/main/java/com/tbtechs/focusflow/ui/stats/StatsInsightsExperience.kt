package com.tbtechs.focusflow.ui.stats

import androidx.compose.ui.res.stringResource
import com.tbtechs.focusflow.R
import androidx.compose.foundation.background
import com.tbtechs.focusflow.ui.theme.scaledSp
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import com.tbtechs.focusflow.ui.focus.ActiveStatusIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.tbtechs.focusflow.analytics.ANALYTICS_THREE_MONTHS
import com.tbtechs.focusflow.analytics.ANALYTICS_ALL_TIME
import com.tbtechs.focusflow.analytics.ANALYTICS_TODAY
import com.tbtechs.focusflow.analytics.ANALYTICS_WEEK
import com.tbtechs.focusflow.analytics.ANALYTICS_YESTERDAY
import com.tbtechs.focusflow.analytics.AnalyticsWindow
import com.tbtechs.focusflow.data.repository.SettingsRepository
import com.tbtechs.focusflow.di.AppModule
import com.tbtechs.focusflow.ui.theme.DarkBackground
import com.tbtechs.focusflow.ui.theme.DarkTextPrimary
import com.tbtechs.focusflow.ui.theme.DarkTextSecondary
import kotlinx.coroutines.launch

/** The superseding Stats experience; do not substitute UsageInsights or WeeklyReport. */
@Composable
fun StatsInsightsExperience(
    statsViewModel: StatsViewModel = viewModel(factory = StatsViewModel.Factory),
    onOpenUsageAccessSettings: () -> Unit = {},
    onOpenActiveBlocks: () -> Unit = {},
    onOpenQuickBlock: (String?) -> Unit = {},
    dayRatingFocusRequestNonce: Int = 0,
    onDayRatingFocusHandled: (Int) -> Unit = {},
    screenTitle: String = stringResource(R.string.tab_stats),
    onOpenArchived: (() -> Unit)? = null,
    embedded: Boolean = false,
) {
    val snapshot by statsViewModel.analyticsSnapshot.collectAsState()
    val insights by statsViewModel.insightCards.collectAsState()
    val weeklyStandout by statsViewModel.weeklyStandout.collectAsState()
    val lifetime by statsViewModel.lifetimeStats.collectAsState()
    val state by statsViewModel.loadState.collectAsState()
    val window by statsViewModel.activeWindow.collectAsState()
    val selectedDate by statsViewModel.selectedRatingDate.collectAsState()
    val currentRating by statsViewModel.currentRating.collectAsState()
    val ratableDates by statsViewModel.ratableDates.collectAsState()
    val suggestedChips by statsViewModel.suggestedChips.collectAsState()
    val activeFindings by statsViewModel.activeFindings.collectAsState()
    val pendingQuestion by statsViewModel.pendingQuestion.collectAsState()
    val needsColdStart by statsViewModel.needsColdStart.collectAsState()
    val reflexApp by statsViewModel.reflexApp.collectAsState()
    val appContext = androidx.compose.ui.platform.LocalContext.current
    val settingsRepository = remember { AppModule.settingsRepository }
    val reflectionPromptsEnabled = settingsRepository.getBoolean(
        SettingsRepository.REFLECTION_PROMPTS_ENABLED_KEY,
        defaultValue = true,
    )
    val scope = rememberCoroutineScope()
    var localNoticeDismissed by remember {
        mutableStateOf(settingsRepository.getString("local_analytics_notice_dismissed") == "true")
    }

    if (
        reflectionPromptsEnabled &&
        needsColdStart &&
        (window == ANALYTICS_TODAY || window == ANALYTICS_YESTERDAY)
    ) {
        ColdStartSheet(
            onComplete = { answers ->
                statsViewModel.saveColdStartAnswers(withResolvedReflexApp(appContext, answers))
            },
        )
    }

    Column(modifier = androidx.compose.ui.Modifier.fillMaxSize()) {
        if (!embedded) {
            Row(
                modifier = androidx.compose.ui.Modifier
                    .fillMaxWidth()
                    .background(DarkBackground)
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
            ) {
                onOpenArchived?.let { onReport ->
                    IconButton(onClick = onReport) {
                        Icon(
                            imageVector = Icons.Outlined.ArrowBack,
                            contentDescription = stringResource(R.string.stats_back_to_report),
                            tint = DarkTextPrimary,
                        )
                    }
                }
                Column(modifier = androidx.compose.ui.Modifier.weight(1f)) {
                    Text(
                        stringResource(R.string.stx_activity),
                        fontSize = 10.scaledSp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        letterSpacing = 1.2.scaledSp,
                    )
                    Text(screenTitle, fontSize = 28.scaledSp, fontWeight = FontWeight.Bold, color = DarkTextPrimary)
                    Text(windowSubtitle(window), fontSize = 13.scaledSp, color = DarkTextSecondary)
                }
                ActiveStatusIndicator(
                    onOpenActiveBlocks = onOpenActiveBlocks,
                )
            }
            AnalyticsWindowTabs(
                activeWindow = window,
                includeThreeMonths = false,
                onSelect = statsViewModel::setWindow,
            )
        }
        if (window == ANALYTICS_THREE_MONTHS && !localNoticeDismissed) {
            LocalOnlyNotice(onDismiss = {
                scope.launch {
                    settingsRepository.putString("local_analytics_notice_dismissed", "true")
                    localNoticeDismissed = true
                }
            })
        }
        when (state) {
            StatsLoadState.Loading -> LoadingStats()
            StatsLoadState.PermissionNeeded -> PermissionGate(onOpenUsageAccessSettings)
            StatsLoadState.Unavailable -> UnavailableGate()
            is StatsLoadState.Error -> ErrorStats(onRetry = statsViewModel::reload)
            StatsLoadState.Ready -> snapshot?.let { loaded ->
                LazyColumn(
                    modifier = androidx.compose.ui.Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                ) {
                    item {
                        Column(
                            modifier = androidx.compose.ui.Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            if (
                                reflectionPromptsEnabled &&
                                (window == ANALYTICS_TODAY || window == ANALYTICS_YESTERDAY)
                            ) {
                                RatingBarOnce(
                                    selectedDate = selectedDate,
                                    currentRating = currentRating,
                                    ratableDates = ratableDates,
                                    suggestedChips = suggestedChips,
                                    statsViewModel = statsViewModel,
                                    focusRequestNonce = dayRatingFocusRequestNonce,
                                    onFocusRequestHandled = onDayRatingFocusHandled,
                                )
                            }
                            if (window == ANALYTICS_WEEK) {
                                weeklyStandout?.let { InsightCardView(it) }
                            }
                            DataHealthNotice(loaded)
                            // Phone usage alone is enough to show Stats: nothing here may
                            // depend on the person having tasks or focus sessions.
                            val hasPhoneUsage = loaded.phoneUsage?.apps?.isNotEmpty() == true
                            val isEmpty = loaded.tasks.total == 0 &&
                                loaded.sessions.total == 0 &&
                                loaded.blocking.totalAttempts == 0 &&
                                !hasPhoneUsage
                            if (isEmpty) {
                                EmptyStatsState(window)
                            } else {
                                if (loaded.tasks.total > 0 || loaded.sessions.total > 0) {
                                    FocusTimeHero(loaded)
                                }
                                if (!embedded) PhoneTimeCard(loaded, onOpenQuickBlock)
                                insights
                                    .filter {
                                        it.id != weeklyStandout?.id &&
                                            (window == ANALYTICS_WEEK || it.id != "WEEKLY_SHOWED_UP")
                                    }
                                    .forEach { InsightCardView(it) }
                                when (window) {
                                    ANALYTICS_TODAY -> {
                                        TaskSummary(loaded)
                                        TaskResultList(
                                            loaded,
                                            title = stringResource(R.string.stats_today_s_tasks),
                                            emptyMessage = stringResource(R.string.stats_exp_no_tasks_today),
                                        )
                                    }
                                    ANALYTICS_ALL_TIME -> {
                                        AllTimeStats(
                                            snapshot = loaded,
                                            lifetime = lifetime,
                                        )
                                        ProductivityHeatmap(loaded)
                                        TrendChart(loaded)
                                    }
                                    ANALYTICS_WEEK -> {
                                        ProductivityHeatmap(loaded)
                                        TaskSummary(loaded)
                                    }
                                    ANALYTICS_YESTERDAY -> {
                                        TaskResultList(loaded)
                                    }
                                    ANALYTICS_THREE_MONTHS -> {
                                        TrendChart(loaded)
                                    }
                                }
                                TemptationStats(loaded, onOpenQuickBlock)
                            }
                            reflexApp?.let { app ->
                                ReflexAppCard(
                                    app = app,
                                    onBlock = onOpenQuickBlock,
                                    onDismiss = statsViewModel::dismissReflexCard,
                                )
                            }
                            StatsReadinessSection()
                            FindingsSection(
                                activeFindings = activeFindings,
                                pendingQuestion = pendingQuestion,
                                dayCount = statsViewModel.dataHealthDayCount,
                                ratingCount = statsViewModel.totalRatingCount,
                                onMarkSeen = statsViewModel::markFindingSeen,
                                onIntentional = statsViewModel::acknowledgeFindingIntentional,
                                onAware = statsViewModel::acknowledgeFindingAware,
                                onAnswerQuestion = statsViewModel::answerClarifyingQuestion,
                                onBlockApp = onOpenQuickBlock,
                                onSetLimit = { packageName, minutes ->
                                    statsViewModel.setDailyLimit(packageName, minutes)
                                    android.widget.Toast.makeText(
                                        appContext,
                                        appContext.getString(R.string.stats_exp_limit_set, minutes),
                                        android.widget.Toast.LENGTH_SHORT,
                                    ).show()
                                },
                            )
                        }
                    }
                }
            } ?: LoadingStats()
        }
    }
}

@Composable
private fun AnalyticsWindowTabs(
    activeWindow: AnalyticsWindow,
    includeThreeMonths: Boolean,
    onSelect: (AnalyticsWindow) -> Unit,
) {
    val windows = listOfNotNull(
        ANALYTICS_TODAY to stringResource(R.string.stats_window_today),
        ANALYTICS_YESTERDAY to stringResource(R.string.stats_window_yesterday),
        ANALYTICS_WEEK to stringResource(R.string.stats_window_week),
        (ANALYTICS_THREE_MONTHS to stringResource(R.string.stats_window_three_months)).takeIf { includeThreeMonths },
        ANALYTICS_ALL_TIME to stringResource(R.string.stats_window_all_time),
    )
    StatsFlatTabs(
        labels = windows.map { it.second },
        selectedIndex = windows.indexOfFirst { it.first == activeWindow }.coerceAtLeast(0),
        onSelect = { onSelect(windows[it].first) },
    )
}

@Composable
private fun LoadingStats() = Column(modifier = androidx.compose.ui.Modifier.fillMaxSize()) {
    CircularProgressIndicator()
    Text(stringResource(R.string.stats_reading_your_local_history), color = MaterialTheme.colorScheme.onSurfaceVariant)
}

@Composable
private fun ErrorStats(onRetry: () -> Unit) = Column(modifier = androidx.compose.ui.Modifier.fillMaxSize()) {
    Text(stringResource(R.string.stats_stats_unavailable), style = MaterialTheme.typography.headlineSmall)
    Text(stringResource(R.string.stats_focusflow_could_not_read_this))
    androidx.compose.material3.Button(onClick = onRetry) { Text(stringResource(R.string.stats_try_again)) }
}

@Composable
private fun windowSubtitle(window: AnalyticsWindow): String = stringResource(
    when (window) {
        ANALYTICS_YESTERDAY -> R.string.stats_exp_sub_yesterday
        ANALYTICS_TODAY -> R.string.stats_exp_sub_today
        ANALYTICS_ALL_TIME -> R.string.stats_exp_sub_all_time
        ANALYTICS_THREE_MONTHS -> R.string.stats_exp_sub_three_months
        else -> R.string.stats_exp_sub_week
    },
)


/**
 * The "how was it?" card. It scrolls with the page and goes away once the day has a rating (after a
 * short moment so the save is visible). A pending notification focus request is always handed back.
 */
@Composable
private fun RatingBarOnce(
    selectedDate: String,
    currentRating: com.tbtechs.focusflow.data.local.entity.DayRatingEntity?,
    ratableDates: List<com.tbtechs.focusflow.data.repository.DayRatingRepository.RatableDateEntry>,
    suggestedChips: List<SuggestedChip>,
    statsViewModel: StatsViewModel,
    focusRequestNonce: Int,
    onFocusRequestHandled: (Int) -> Unit,
) {
    var sawUnrated by remember(selectedDate) { mutableStateOf(false) }
    var done by remember(selectedDate) { mutableStateOf(false) }
    LaunchedEffect(currentRating, selectedDate) {
        if (currentRating == null) {
            sawUnrated = true
        } else {
            if (sawUnrated) kotlinx.coroutines.delay(1_200)
            done = true
        }
    }
    LaunchedEffect(done, focusRequestNonce) {
        if (done && focusRequestNonce > 0) onFocusRequestHandled(focusRequestNonce)
    }
    if (done) return
    DayRatingBar(
        selectedDate = selectedDate,
        currentRating = currentRating,
        ratableDates = ratableDates,
        suggestedChips = suggestedChips,
        onSelectDate = statsViewModel::selectRatingDate,
        onLoadChips = statsViewModel::loadChipsForDate,
        requestFocusNonce = focusRequestNonce,
        onFocusRequestHandled = onFocusRequestHandled,
        onSubmit = statsViewModel::submitRating,
    )
}
