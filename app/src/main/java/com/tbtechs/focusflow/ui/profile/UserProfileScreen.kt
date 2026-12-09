package com.tbtechs.focusflow.ui.profile

import com.tbtechs.focusflow.R
import androidx.compose.ui.res.stringResource
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Bedtime
import androidx.compose.material.icons.outlined.Block
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.HourglassEmpty
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.TrendingUp
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material.icons.outlined.WorkOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tbtechs.focusflow.data.repository.FocusSessionRepository
import com.tbtechs.focusflow.data.repository.SettingsRepository
import com.tbtechs.focusflow.enforcement.DayRatingNotificationScheduler
import com.tbtechs.focusflow.ui.SettingsViewModel
import com.tbtechs.focusflow.ui.theme.DarkBackground
import com.tbtechs.focusflow.ui.theme.DarkBorder
import com.tbtechs.focusflow.ui.theme.DarkCard
import com.tbtechs.focusflow.ui.theme.DarkSurfaceVariant
import com.tbtechs.focusflow.ui.theme.DarkTextMuted
import com.tbtechs.focusflow.ui.theme.DarkTextPrimary
import com.tbtechs.focusflow.ui.theme.DarkTextSecondary
import com.tbtechs.focusflow.ui.theme.LocalFocusFlowDimensions
import com.tbtechs.focusflow.ui.theme.scaledSp
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject

private val ProfileAccent = Color(0xFF7777FF)
private val ProfileAccentButton = Color(0xFF6366F1)

/**
 * Profile questionnaire, journey stats, and profile management screen.
 * Matches design specification 9a_(1) through 9a_(5).
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun UserProfileScreen(
    settingsRepository: SettingsRepository,
    isEditMode: Boolean = true,
    onBack: () -> Unit,
    onFinished: () -> Unit,
    focusSessionRepository: FocusSessionRepository? = null,
    settingsViewModel: SettingsViewModel? = null,
) {
    val dimensions = LocalFocusFlowDimensions.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var editing by remember(isEditMode) { mutableStateOf(!isEditMode) }
    var name by remember { mutableStateOf("") }
    var occupation by remember { mutableStateOf("") }
    var dailyGoalHours by remember { mutableStateOf(4) }
    var wakeUpTime by remember { mutableStateOf("") }
    var focusGoals by remember { mutableStateOf(setOf<String>()) }
    var sleepTime by remember { mutableStateOf("") }
    var chronotype by remember { mutableStateOf("") }
    var focusLength by remember { mutableStateOf<Int?>(null) }
    var breakStyle by remember { mutableStateOf("") }
    var distractionTriggers by remember { mutableStateOf(setOf<String>()) }
    var motivationStyle by remember { mutableStateOf(setOf<String>()) }
    var weeklyReviewDay by remember { mutableStateOf("") }
    var weekUsageReportStartDay by remember { mutableStateOf("mon") }
    var saving by remember { mutableStateOf(false) }
    var usageVisible by remember { mutableStateOf(false) }
    var stats by remember { mutableStateOf<ProfileStats?>(null) }
    var showSavedToast by remember { mutableStateOf(false) }

    LaunchedEffect(settingsRepository) {
        runCatching { settingsRepository.getString(PROFILE_KEY) }
            .getOrNull()
            ?.let { json ->
                runCatching {
                    val profile = JSONObject(json)
                    name = profile.optString("name")
                    occupation = profile.optString("occupation")
                    dailyGoalHours = profile.optInt("dailyGoalHours", 4).coerceIn(1, 16)
                    wakeUpTime = profile.optString("wakeUpTime")
                    focusGoals = profile.optJSONArray("focusGoals").toStringSet()
                    sleepTime = profile.optString("sleepTime")
                    chronotype = profile.optString("chronotype")
                    focusLength = profile.optIntOrNull("focusSessionLength")
                    breakStyle = profile.optString("breakStyle")
                    distractionTriggers = profile.optJSONArray("distractionTriggers").toStringSet()
                    motivationStyle = profile.optJSONArray("motivationStyle").toStringSet()
                    weeklyReviewDay = profile.optString("weeklyReviewDay")
                    weekUsageReportStartDay = profile.optString(
                        "weekUsageReportStartDay",
                        "mon",
                    )
                }
            }
    }

    LaunchedEffect(focusSessionRepository, isEditMode) {
        if (!isEditMode || focusSessionRepository == null) return@LaunchedEffect
        stats = runCatching {
            val lifetime = focusSessionRepository.getLifetimeStats()
            ProfileStats(
                todayMinutes = focusSessionRepository.getTodayFocusMinutes(),
                streakDays = lifetime.currentStreakDays,
                bestStreakDays = focusSessionRepository.getBestStreakDays(),
                allTimeMinutes = lifetime.totalFocusMinutes.toInt(),
                sessions = lifetime.totalSessions,
            )
        }.getOrNull()
    }

    fun save() {
        if (saving) return
        scope.launch {
            saving = true
            val profile = JSONObject().apply {
                put("name", name.trim().takeIf(String::isNotBlank) ?: JSONObject.NULL)
                put("occupation", occupation.takeIf(String::isNotBlank) ?: JSONObject.NULL)
                put("dailyGoalHours", dailyGoalHours)
                put("wakeUpTime", wakeUpTime.takeIf(String::isNotBlank) ?: JSONObject.NULL)
                put("focusGoals", JSONArray(focusGoals.toList()))
                put("sleepTime", sleepTime.takeIf(String::isNotBlank) ?: JSONObject.NULL)
                put("chronotype", chronotype.takeIf(String::isNotBlank) ?: JSONObject.NULL)
                put("focusSessionLength", focusLength ?: JSONObject.NULL)
                put("breakStyle", breakStyle.takeIf(String::isNotBlank) ?: JSONObject.NULL)
                put("distractionTriggers", JSONArray(distractionTriggers.toList()))
                put("motivationStyle", JSONArray(motivationStyle.toList()))
                put("weeklyReviewDay", weeklyReviewDay.takeIf(String::isNotBlank) ?: JSONObject.NULL)
                put("weekUsageReportStartDay", weekUsageReportStartDay)
            }
            runCatching {
                settingsRepository.putString(PROFILE_KEY, profile.toString())
                // Editing the profile must not skip onboarding, which is where
                // background-service consent is given.
                if (!isEditMode) settingsRepository.putString("onboarding_complete", "true")
                DayRatingNotificationScheduler.ensureScheduled(context)
            }
            focusLength?.let { duration ->
                settingsViewModel?.updateSettings(
                    settingsViewModel.settings.value.copy(
                        defaultDurationMinutes = duration,
                        pomodoroWorkMinutes = duration,
                    ),
                )
            }
            breakStyle
                .takeIf(String::isNotBlank)
                ?.let { style -> breakMinutes(style) }
                ?.let { breakMinutes ->
                    settingsViewModel?.updateSettings(
                        settingsViewModel.settings.value.copy(
                            pomodoroBreakMinutes = breakMinutes,
                        ),
                    )
                }
            saving = false
            editing = false
            showSavedToast = true
            if (!isEditMode) {
                onFinished()
            }
        }
    }

    fun skip() {
        if (isEditMode) {
            onBack()
            return
        }
        scope.launch {
            settingsRepository.putString("onboarding_complete", "true")
            onFinished()
        }
    }

    Scaffold(
        containerColor = DarkBackground,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        if (isEditMode) stringResource(R.string.prof_title_edit) else stringResource(R.string.prof_title_setup),
                        fontSize = 18.scaledSp,
                        fontWeight = FontWeight.Bold,
                        color = DarkTextPrimary,
                    )
                },
                navigationIcon = {
                    if (isEditMode) {
                        IconButton(onClick = onBack) {
                            Icon(
                                Icons.AutoMirrored.Outlined.ArrowBack,
                                contentDescription = stringResource(R.string.perm_back),
                                tint = DarkTextPrimary,
                            )
                        }
                    }
                },
                actions = {
                    if (isEditMode) {
                        if (!editing) {
                            TextButton(onClick = { editing = true }) {
                                Icon(
                                    Icons.Outlined.Edit,
                                    contentDescription = null,
                                     tint = ProfileAccent,
                                    modifier = Modifier.size(16.dp),
                                )
                                Spacer(Modifier.width(4.dp))
                                 Text(stringResource(R.string.home_edit), color = ProfileAccent, fontWeight = FontWeight.SemiBold)
                            }
                        } else {
                            TextButton(onClick = ::save, enabled = !saving) {
                                Text(
                                    if (saving) stringResource(R.string.stats_saving) else stringResource(R.string.photo_mgmt_done),
                                     color = ProfileAccent,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    } else {
                        TextButton(onClick = ::skip) {
                            Text(stringResource(R.string.htu_skip), color = DarkTextSecondary)
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = DarkBackground,
                ),
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = dimensions.screenPadding)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(dimensions.sectionSpacing),
        ) {
            Spacer(Modifier.height(2.dp))

            // 1. Profile Avatar & User Header Card (9a_(1))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(DarkCard)
                    .border(1.dp, DarkBorder, RoundedCornerShape(16.dp))
                    .padding(20.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(ProfileAccent.copy(alpha = 0.16f))
                            .border(2.dp, ProfileAccent.copy(alpha = 0.42f), CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            Icons.Outlined.Person,
                            contentDescription = null,
                            tint = ProfileAccent,
                            modifier = Modifier.size(36.dp),
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = name.ifBlank { stringResource(R.string.prof_default_name) },
                            fontSize = 20.scaledSp,
                            fontWeight = FontWeight.Bold,
                            color = DarkTextPrimary,
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = if (occupation.isNotBlank()) {
                                labelFor(OCCUPATION_LABELS, occupation)
                            } else {
                                stringResource(R.string.prof_setup_prompt)
                            },
                            fontSize = 13.scaledSp,
                            color = DarkTextSecondary,
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = stringResource(if (focusGoals.size == 1) R.string.prof_goal_line_one else R.string.prof_goal_line_many, dailyGoalHours, focusGoals.size),
                            fontSize = 12.scaledSp,
                            color = ProfileAccent,
                            fontWeight = FontWeight.Medium,
                        )
                    }
                }
            }

            // 2. Journey Statistics Card (9a_(1))
            val currentStats = stats ?: ProfileStats(
                todayMinutes = 0,
                streakDays = 0,
                bestStreakDays = 0,
                allTimeMinutes = 0,
                sessions = 0,
            )
            ProfileJourneyCard(
                stats = currentStats,
                name = name,
                goalHours = dailyGoalHours,
            )

            // 3. Name & Occupation (9a_(1))
            ProfileFieldCard(
                title = stringResource(R.string.prof_q_name_t),
                subtitle = stringResource(R.string.prof_q_name_s),
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it.take(40) },
                    enabled = editing,
                    placeholder = { Text(stringResource(R.string.prof_name_ph), color = DarkTextMuted) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ProfileAccent,
                        unfocusedBorderColor = DarkBorder,
                        disabledBorderColor = DarkBorder.copy(alpha = 0.5f),
                        focusedTextColor = DarkTextPrimary,
                        unfocusedTextColor = DarkTextPrimary,
                        disabledTextColor = DarkTextSecondary,
                        focusedContainerColor = DarkSurfaceVariant,
                        unfocusedContainerColor = DarkSurfaceVariant,
                        disabledContainerColor = DarkSurfaceVariant.copy(alpha = 0.5f),
                    ),
                )
            }

            ProfileFieldCard(
                title = stringResource(R.string.prof_q_occ_t),
                subtitle = stringResource(R.string.prof_q_occ_s),
            ) {
                FlowChoiceChips(
                    choices = OCCUPATION_LABELS.resolved(),
                    selected = setOf(occupation),
                    enabled = editing,
                    multiSelect = false,
                ) { occupation = if (occupation == it) "" else it }
            }

            // 4. Daily Goal (9a_(1))
            ProfileFieldCard(
                title = stringResource(R.string.prof_q_goal_t),
                subtitle = stringResource(R.string.prof_q_goal_s),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        stringResource(if (dailyGoalHours == 1) R.string.prof_hpd_one else R.string.prof_hpd_many, dailyGoalHours),
                        fontSize = 16.scaledSp,
                        fontWeight = FontWeight.Bold,
                        color = ProfileAccent,
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        OutlinedButton(
                            onClick = { dailyGoalHours = (dailyGoalHours - 1).coerceAtLeast(1) },
                            enabled = editing && dailyGoalHours > 1,
                            shape = RoundedCornerShape(8.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, DarkBorder),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = DarkTextPrimary),
                        ) {
                            Text("−", fontSize = 18.scaledSp, fontWeight = FontWeight.Bold)
                        }

                        Text(
                            "$dailyGoalHours",
                            fontSize = 16.scaledSp,
                            fontWeight = FontWeight.Bold,
                            color = DarkTextPrimary,
                            modifier = Modifier.padding(horizontal = 4.dp),
                        )

                        OutlinedButton(
                            onClick = { dailyGoalHours = (dailyGoalHours + 1).coerceAtMost(16) },
                            enabled = editing && dailyGoalHours < 16,
                            shape = RoundedCornerShape(8.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, DarkBorder),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = DarkTextPrimary),
                        ) {
                            Text("+", fontSize = 18.scaledSp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // 5. Wake-up time & Focus goals (9a_(2))
            ProfileFieldCard(
                title = stringResource(R.string.prof_q_wake_t),
                subtitle = stringResource(R.string.prof_q_wake_s),
            ) {
                FlowChoiceChips(
                    choices = WAKE_TIMES.resolved(),
                    selected = setOf(wakeUpTime),
                    enabled = editing,
                    multiSelect = false,
                ) { wakeUpTime = if (wakeUpTime == it) "" else it }
            }

            ProfileFieldCard(
                title = stringResource(R.string.prof_q_goals_t),
                subtitle = stringResource(R.string.prof_q_goals_s),
            ) {
                FlowChoiceChips(
                    choices = FOCUS_GOALS.resolved(),
                    selected = focusGoals,
                    enabled = editing,
                    multiSelect = true,
                ) { focusGoals = focusGoals.toggle(it) }
            }

            // 6. Sleep time & Chronotype (9a_(2))
            ProfileFieldCard(
                title = stringResource(R.string.prof_q_sleep_t),
                subtitle = stringResource(R.string.prof_q_sleep_s),
            ) {
                FlowChoiceChips(
                    choices = SLEEP_TIMES.resolved(),
                    selected = setOf(sleepTime),
                    enabled = editing,
                    multiSelect = false,
                ) { sleepTime = if (sleepTime == it) "" else it }
            }

            ProfileFieldCard(
                title = stringResource(R.string.prof_q_chrono_t),
                subtitle = stringResource(R.string.prof_q_chrono_s),
            ) {
                FlowChoiceChips(
                    choices = CHRONOTYPES.resolved(),
                    selected = setOf(chronotype),
                    enabled = editing,
                    multiSelect = false,
                ) { chronotype = if (chronotype == it) "" else it }
            }

            // 7. Ideal focus block & Break style (9a_(3))
            ProfileFieldCard(
                title = stringResource(R.string.prof_q_block_t),
                subtitle = stringResource(R.string.prof_q_block_s),
            ) {
                FlowChoiceChips(
                    choices = FOCUS_LENGTHS.map { it.toString() to stringResource(R.string.prof_fmt_m, it) },
                    selected = setOf(focusLength?.toString() ?: ""),
                    enabled = editing,
                    multiSelect = false,
                ) { focusLength = if (focusLength?.toString() == it) null else it.toIntOrNull() }
            }

            ProfileFieldCard(
                title = stringResource(R.string.prof_q_break_t),
                subtitle = stringResource(R.string.prof_q_break_s),
            ) {
                FlowChoiceChips(
                    choices = BREAK_STYLES.resolved(),
                    selected = setOf(breakStyle),
                    enabled = editing,
                    multiSelect = false,
                ) { breakStyle = if (breakStyle == it) "" else it }
            }

            // 8. Distraction triggers & Motivation style (9a_(3), 9a_(4))
            ProfileFieldCard(
                title = stringResource(R.string.prof_q_trig_t),
                subtitle = stringResource(R.string.prof_q_trig_s),
            ) {
                FlowChoiceChips(
                    choices = DISTRACTION_TRIGGERS.resolved(),
                    selected = distractionTriggers,
                    enabled = editing,
                    multiSelect = true,
                ) { distractionTriggers = distractionTriggers.toggle(it) }
            }

            ProfileFieldCard(
                title = stringResource(R.string.prof_q_motiv_t),
                subtitle = stringResource(R.string.prof_q_motiv_s),
            ) {
                FlowChoiceChips(
                    choices = MOTIVATION_STYLES.resolved(),
                    selected = motivationStyle,
                    enabled = editing,
                    multiSelect = true,
                ) { motivationStyle = motivationStyle.toggle(it) }
            }

            // 9. Weekly review day (9a_(4))
            ProfileFieldCard(
                title = stringResource(R.string.prof_q_review_t),
                subtitle = stringResource(R.string.prof_q_review_s),
            ) {
                FlowChoiceChips(
                    choices = REVIEW_DAYS.resolved(),
                    selected = setOf(weeklyReviewDay),
                    enabled = editing,
                    multiSelect = false,
                ) { weeklyReviewDay = if (weeklyReviewDay == it) "" else it }
            }

            ProfileFieldCard(
                title = stringResource(R.string.prof_q_week_t),
                subtitle = stringResource(R.string.prof_q_week_s),
            ) {
                FlowChoiceChips(
                    choices = USAGE_WEEK_START_DAYS.resolved(),
                    selected = setOf(weekUsageReportStartDay),
                    enabled = editing,
                    multiSelect = false,
                ) { weekUsageReportStartDay = it }
            }

            // 10. Information sheet button (9a_(4) / 9a(5))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { usageVisible = true }
                    .padding(horizontal = 4.dp, vertical = 8.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(ProfileAccent.copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            Icons.Outlined.Info,
                            contentDescription = null,
                            tint = ProfileAccent,
                            modifier = Modifier.size(20.dp),
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            stringResource(R.string.prof_how_used),
                            fontSize = 14.5.scaledSp,
                            fontWeight = FontWeight.SemiBold,
                            color = DarkTextPrimary,
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            stringResource(R.string.prof_how_sub),
                            fontSize = 12.scaledSp,
                            color = DarkTextSecondary,
                        )
                    }

                    Text(stringResource(R.string.prof_view), fontSize = 13.scaledSp, color = ProfileAccent, fontWeight = FontWeight.Bold)
                }
            }

            // 11. Save Action / Edit Actions (9a_(4))
            if (editing) {
                Button(
                    onClick = ::save,
                    enabled = !saving,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ProfileAccentButton),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                ) {
                    Text(
                        if (saving) stringResource(R.string.stats_saving) else if (isEditMode) stringResource(R.string.prof_save_changes) else stringResource(R.string.prof_save_continue),
                        fontSize = 15.scaledSp,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }

            if (!isEditMode) {
                TextButton(
                    onClick = ::skip,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        stringResource(R.string.prof_skip_later),
                        color = DarkTextSecondary,
                        fontSize = 13.scaledSp,
                    )
                }
            }

            Spacer(Modifier.height(40.dp))
        }
    }

    // 12. "How your profile is used" Bottom Sheet (9a(5))
    if (usageVisible) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { usageVisible = false },
            sheetState = sheetState,
            containerColor = DarkSurfaceVariant,
            tonalElevation = 0.dp,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            dragHandle = null,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .imePadding()
                    .navigationBarsPadding()
                    .padding(top = 14.dp),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Icon(
                            Icons.Outlined.AutoAwesome,
                            contentDescription = null,
                            tint = ProfileAccent,
                            modifier = Modifier.size(22.dp),
                        )
                        Text(
                            stringResource(R.string.prof_how_used),
                            fontSize = 18.scaledSp,
                            fontWeight = FontWeight.Bold,
                            color = DarkTextPrimary,
                        )
                    }

                    IconButton(onClick = { usageVisible = false }) {
                        Icon(Icons.Outlined.Close, contentDescription = stringResource(R.string.ef_close), tint = DarkTextSecondary)
                    }
                }

                HorizontalDivider(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp),
                    color = DarkBorder.copy(alpha = 0.9f),
                    thickness = 1.dp,
                )

            ProfileUsageItem(
                icon = Icons.Outlined.AccessTime,
                label = stringResource(R.string.prof_u_goal_l),
                value = stringResource(R.string.prof_fmt_h, dailyGoalHours),
                detail = stringResource(R.string.prof_u_goal_d),
            )
            ProfileUsageItem(
                icon = Icons.Outlined.WbSunny,
                label = stringResource(R.string.prof_u_wake_l),
                value = labelFor(WAKE_TIMES, wakeUpTime).ifBlank { stringResource(R.string.prof_not_set) },
                detail = stringResource(R.string.prof_u_wake_d),
            )
            ProfileUsageItem(
                icon = Icons.Outlined.WorkOutline,
                label = stringResource(R.string.prof_u_occ_l),
                value = labelFor(OCCUPATION_LABELS, occupation).ifBlank { stringResource(R.string.prof_not_set) },
                detail = stringResource(R.string.prof_u_occ_d),
            )
            ProfileUsageItem(
                icon = Icons.Outlined.Flag,
                label = stringResource(R.string.prof_u_goals_l),
                value = if (focusGoals.isEmpty()) stringResource(R.string.prof_none) else stringResource(if (focusGoals.size == 1) R.string.prof_n_sel_one else R.string.prof_n_sel_many, focusGoals.size),
                detail = stringResource(R.string.prof_u_goals_d),
            )
            ProfileUsageItem(
                icon = Icons.Outlined.Person,
                label = stringResource(R.string.prof_u_name_l),
                value = name.ifBlank { stringResource(R.string.prof_not_set) },
                detail = stringResource(R.string.prof_u_name_d),
            )
            ProfileUsageItem(
                icon = Icons.Outlined.Bedtime,
                label = stringResource(R.string.prof_u_sleep_l),
                value = labelFor(SLEEP_TIMES, sleepTime).ifBlank { stringResource(R.string.prof_not_set) },
                detail = stringResource(R.string.prof_u_sleep_d),
            )
            ProfileUsageItem(
                icon = Icons.Outlined.WbSunny,
                label = stringResource(R.string.prof_u_chrono_l),
                value = labelFor(CHRONOTYPES, chronotype).ifBlank { stringResource(R.string.prof_not_set) },
                detail = stringResource(R.string.prof_u_chrono_d),
            )
            ProfileUsageItem(
                icon = Icons.Outlined.HourglassEmpty,
                label = stringResource(R.string.prof_u_block_l),
                value = focusLength?.let { stringResource(R.string.prof_fmt_m, it) } ?: stringResource(R.string.prof_not_set),
                detail = stringResource(R.string.prof_u_block_d),
            )
            ProfileUsageItem(
                icon = Icons.Outlined.Info,
                label = stringResource(R.string.prof_u_break_l),
                value = labelFor(BREAK_STYLES, breakStyle).ifBlank { stringResource(R.string.prof_not_set) },
                detail = stringResource(R.string.prof_u_break_d),
            )
            ProfileUsageItem(
                icon = Icons.Outlined.Block,
                label = stringResource(R.string.prof_u_trig_l),
                value = if (distractionTriggers.isEmpty()) stringResource(R.string.prof_none) else stringResource(if (distractionTriggers.size == 1) R.string.prof_n_sel_one else R.string.prof_n_sel_many, distractionTriggers.size),
                detail = stringResource(R.string.prof_u_trig_d),
            )
            ProfileUsageItem(
                icon = Icons.Outlined.EmojiEvents,
                label = stringResource(R.string.prof_u_motiv_l),
                value = if (motivationStyle.isEmpty()) stringResource(R.string.prof_none) else stringResource(if (motivationStyle.size == 1) R.string.prof_n_sel_one else R.string.prof_n_sel_many, motivationStyle.size),
                detail = stringResource(R.string.prof_u_motiv_d),
            )
            ProfileUsageItem(
                icon = Icons.Outlined.CalendarToday,
                label = stringResource(R.string.prof_u_review_l),
                value = labelFor(REVIEW_DAYS, weeklyReviewDay).ifBlank { stringResource(R.string.prof_not_set) },
                detail = stringResource(R.string.prof_u_review_d),
            )
            ProfileUsageItem(
                icon = Icons.Outlined.CalendarToday,
                label = stringResource(R.string.prof_u_week_l),
                value = labelFor(USAGE_WEEK_START_DAYS, weekUsageReportStartDay),
                detail = stringResource(R.string.prof_u_week_d),
            )

            Spacer(Modifier.height(18.dp))
        }
    }
}

}

@Composable
private fun ProfileJourneyCard(
    stats: ProfileStats,
    name: String,
    goalHours: Int,
) {
    val goalMinutes = (goalHours * 60).coerceAtLeast(1)
    val progressPercent = (stats.todayMinutes * 100 / goalMinutes).coerceIn(0, 100)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(DarkCard)
            .border(1.dp, DarkBorder, RoundedCornerShape(16.dp))
            .padding(18.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        Icons.Outlined.TrendingUp,
                        contentDescription = null,
                        tint = ProfileAccent,
                        modifier = Modifier.size(20.dp),
                    )
                    Text(
                        text = if (name.isBlank()) stringResource(R.string.prof_journey_default) else stringResource(R.string.prof_journey_name, name),
                        fontSize = 15.scaledSp,
                        fontWeight = FontWeight.Bold,
                        color = DarkTextPrimary,
                    )
                }

                Text(
                    text = stringResource(R.string.prof_today_of_goal, stringResource(R.string.prof_fmt_m, stats.todayMinutes), stringResource(R.string.prof_fmt_h, goalHours)),
                    fontSize = 12.5.scaledSp,
                    fontWeight = FontWeight.SemiBold,
                    color = ProfileAccent,
                )
            }

            // Stat columns in a row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                JourneyStatItem(label = stringResource(R.string.prof_cur_streak), value = stringResource(R.string.prof_days_short, stats.streakDays))
                JourneyStatItem(label = stringResource(R.string.prof_best_streak), value = stringResource(R.string.prof_days_short, stats.bestStreakDays))
                JourneyStatItem(label = stringResource(R.string.prof_total_time), value = formatMinutes(stats.allTimeMinutes))
                JourneyStatItem(label = stringResource(R.string.stats_tile_sessions), value = "${stats.sessions}")
            }

            // Progress Bar
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        stringResource(R.string.prof_goal_progress),
                        fontSize = 12.scaledSp,
                        color = DarkTextSecondary,
                    )
                    Text(
                        "$progressPercent%",
                        fontSize = 12.scaledSp,
                        fontWeight = FontWeight.Bold,
                        color = if (progressPercent >= 100) Color(0xFF34D399) else ProfileAccent,
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(DarkSurfaceVariant),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(fraction = (progressPercent / 100f).coerceIn(0f, 1f))
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(if (progressPercent >= 100) Color(0xFF34D399) else ProfileAccent),
                    )
                }
            }
        }
    }
}

@Composable
private fun JourneyStatItem(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            fontSize = 16.scaledSp,
            fontWeight = FontWeight.Bold,
            color = DarkTextPrimary,
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = label,
            fontSize = 11.scaledSp,
            color = DarkTextMuted,
        )
    }
}

@Composable
private fun ProfileFieldCard(
    title: String,
    subtitle: String? = null,
    content: @Composable () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = title,
                fontSize = 12.scaledSp,
                fontWeight = FontWeight.Bold,
                color = ProfileAccent,
                letterSpacing = 0.5.scaledSp,
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    fontSize = 12.scaledSp,
                    color = DarkTextSecondary,
                    lineHeight = 16.scaledSp,
                )
            }
        }
        content()
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FlowChoiceChips(
    choices: List<Pair<String, String>>,
    selected: Set<String>,
    enabled: Boolean,
    multiSelect: Boolean,
    onSelected: (String) -> Unit,
) {
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        choices.forEach { (id, label) ->
            val isSelected = id in selected
            val chipBg = if (isSelected) ProfileAccent.copy(alpha = 0.16f) else DarkSurfaceVariant
            val chipBorder = if (isSelected) ProfileAccent else DarkBorder
            val chipText = if (isSelected) ProfileAccent else DarkTextSecondary

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(chipBg)
                    .border(1.dp, chipBorder, RoundedCornerShape(8.dp))
                    .clickable(enabled = enabled) { onSelected(id) }
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                contentAlignment = Alignment.Center,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    if (isSelected) {
                        Icon(
                            Icons.Outlined.Check,
                            contentDescription = null,
                            tint = ProfileAccent,
                            modifier = Modifier.size(14.dp),
                        )
                    }
                    Text(
                        text = label,
                        fontSize = 13.scaledSp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = if (isSelected) Color.White else chipText,
                    )
                }
            }
        }
    }
}

@Composable
private fun ProfileUsageItem(
    icon: ImageVector,
    label: String,
    value: String,
    detail: String,
) {
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(9.dp))
                    .background(ProfileAccent.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    icon,
                    contentDescription = null,
                    tint = ProfileAccent,
                    modifier = Modifier.size(20.dp),
                )
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 10.dp),
                verticalArrangement = Arrangement.spacedBy(1.dp),
            ) {
                Text(
                    label,
                    fontSize = 16.scaledSp,
                    fontWeight = FontWeight.SemiBold,
                    color = DarkTextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    detail,
                    fontSize = 13.5.scaledSp,
                    color = DarkTextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Text(
                value,
                modifier = Modifier.padding(start = 8.dp),
                fontSize = 14.scaledSp,
                fontWeight = FontWeight.Bold,
                color = ProfileAccent,
                maxLines = 1,
            )
        }
        HorizontalDivider(
            modifier = Modifier.padding(start = 16.dp),
            color = DarkBorder.copy(alpha = 0.85f),
            thickness = 1.dp,
        )
    }
}

private data class ProfileStats(
    val todayMinutes: Int,
    val streakDays: Int,
    val bestStreakDays: Int,
    val allTimeMinutes: Int,
    val sessions: Int,
)

@Composable
private fun labelFor(options: List<Pair<String, Int>>, value: String): String =
    options.firstOrNull { it.first == value }?.let { stringResource(it.second) } ?: value

@Composable
private fun List<Pair<String, Int>>.resolved(): List<Pair<String, String>> =
    map { it.first to stringResource(it.second) }

private fun breakMinutes(value: String): Int? =
    when (value) {
        "short_frequent" -> 5
        "balanced" -> 10
        "long_infrequent" -> 15
        "no_break" -> 0
        else -> null
    }

@Composable
private fun formatMinutes(minutes: Int): String {
    if (minutes < 60) return stringResource(R.string.prof_fmt_m, minutes)
    val hours = minutes / 60
    val remainder = minutes % 60
    return if (remainder == 0) stringResource(R.string.prof_fmt_h, hours) else stringResource(R.string.prof_fmt_hm, hours, remainder)
}

private fun Set<String>.toggle(value: String): Set<String> =
    if (value in this) this - value else this + value

private fun JSONArray?.toStringSet(): Set<String> =
    if (this == null) emptySet()
    else (0 until length()).mapNotNull { optString(it).takeIf(String::isNotBlank) }.toSet()

private fun JSONObject.optIntOrNull(key: String): Int? =
    if (!has(key) || isNull(key)) null else optInt(key).takeIf { it > 0 }

private const val PROFILE_KEY = "user_profile"

private val OCCUPATION_LABELS = listOf(
    "student" to R.string.prof_occ_student,
    "professional" to R.string.prof_occ_professional,
    "freelancer" to R.string.prof_occ_freelancer,
    "creator" to R.string.prof_occ_creator,
    "other" to R.string.prof_occ_other,
)

private val WAKE_TIMES = listOf(
    "05:00" to R.string.prof_wake_5, "06:00" to R.string.prof_wake_6, "07:00" to R.string.prof_wake_7, "08:00" to R.string.prof_wake_8,
    "09:00" to R.string.prof_wake_9, "10:00" to R.string.prof_wake_10, "11:00" to R.string.prof_wake_11,
)

private val FOCUS_GOALS = listOf(
    "deep_work" to R.string.prof_goal_deep_work, "study" to R.string.prof_goal_study, "no_social" to R.string.prof_goal_no_social,
    "reading" to R.string.prof_goal_reading, "exercise" to R.string.prof_goal_exercise, "creative" to R.string.prof_goal_creative,
    "coding" to R.string.prof_goal_coding, "writing" to R.string.prof_goal_writing,
)

private val SLEEP_TIMES = listOf(
    "21:00" to R.string.prof_sleep_21, "22:00" to R.string.prof_sleep_22, "23:00" to R.string.prof_sleep_23, "00:00" to R.string.prof_sleep_0,
    "01:00" to R.string.prof_sleep_1, "02:00" to R.string.prof_sleep_2,
)

private val CHRONOTYPES = listOf(
    "morning" to R.string.prof_ch_morning, "midday" to R.string.prof_ch_midday,
    "afternoon" to R.string.prof_ch_afternoon, "evening" to R.string.prof_ch_evening,
    "night" to R.string.prof_ch_night, "flexible" to R.string.prof_ch_flexible,
)

private val FOCUS_LENGTHS = listOf(15, 25, 45, 60, 90)

private val BREAK_STYLES = listOf(
    "short_frequent" to R.string.prof_br_short,
    "balanced" to R.string.prof_br_balanced,
    "long_infrequent" to R.string.prof_br_long,
    "no_break" to R.string.prof_br_none,
)

private val DISTRACTION_TRIGGERS = listOf(
    "social" to R.string.prof_tr_social, "video" to R.string.prof_tr_video, "news" to R.string.prof_tr_news,
    "games" to R.string.prof_tr_games, "shopping" to R.string.prof_tr_shopping, "messaging" to R.string.prof_tr_messaging,
)

private val MOTIVATION_STYLES = listOf(
    "streaks" to R.string.prof_mo_streaks, "stats" to R.string.prof_mo_stats,
    "milestones" to R.string.prof_mo_milestones, "quotes" to R.string.prof_mo_quotes,
)

private val REVIEW_DAYS = listOf(
    "sun" to R.string.prof_d_sun, "mon" to R.string.prof_d_mon, "tue" to R.string.prof_d_tue, "wed" to R.string.prof_d_wed,
    "thu" to R.string.prof_d_thu, "fri" to R.string.prof_d_fri, "sat" to R.string.prof_d_sat,
)

private val USAGE_WEEK_START_DAYS = listOf(
    "sun" to R.string.prof_df_sun, "mon" to R.string.prof_df_mon, "tue" to R.string.prof_df_tue, "wed" to R.string.prof_df_wed,
    "thu" to R.string.prof_df_thu, "fri" to R.string.prof_df_fri, "sat" to R.string.prof_df_sat,
)
