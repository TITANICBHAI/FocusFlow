package com.tbtechs.focusflow.ui.active

import com.tbtechs.focusflow.R
import androidx.compose.ui.res.stringResource
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.AllInclusive
import androidx.compose.material.icons.outlined.Block
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.Key
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.StopCircle
import androidx.compose.material.icons.outlined.TextFields
import androidx.compose.material.icons.outlined.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.tbtechs.focusflow.data.model.AppSettings
import com.tbtechs.focusflow.data.model.StandaloneBlockConfig
import com.tbtechs.focusflow.data.model.Task
import com.tbtechs.focusflow.data.repository.AllowanceUsage
import com.tbtechs.focusflow.data.repository.InstalledAppInfo
import com.tbtechs.focusflow.data.repository.InstalledAppsRepository
import com.tbtechs.focusflow.data.repository.NetworkBlockSettings
import com.tbtechs.focusflow.data.repository.NetworkBlockStatus
import com.tbtechs.focusflow.data.repository.VpnRepository
import com.tbtechs.focusflow.domain.FocusPinManager
import com.tbtechs.focusflow.ui.FocusSessionViewModel
import com.tbtechs.focusflow.ui.SettingsViewModel
import com.tbtechs.focusflow.ui.TaskViewModel
import com.tbtechs.focusflow.ui.focus.ActiveStatusIndicator
import com.tbtechs.focusflow.ui.home.FocusFlowInternalHeader
import com.tbtechs.focusflow.ui.common.rememberInstalledApps
import com.tbtechs.focusflow.ui.common.resolve
import com.tbtechs.focusflow.ui.launcher.AppIcon
import com.tbtechs.focusflow.ui.navigation.FocusTabIcons
import com.tbtechs.focusflow.ui.theme.BrandPrimary
import com.tbtechs.focusflow.ui.theme.DarkBackground
import com.tbtechs.focusflow.ui.theme.DarkBorder
import com.tbtechs.focusflow.ui.theme.DarkCard
import com.tbtechs.focusflow.ui.theme.DarkSurfaceVariant
import com.tbtechs.focusflow.ui.theme.DarkTextMuted
import com.tbtechs.focusflow.ui.theme.DarkTextPrimary
import com.tbtechs.focusflow.ui.theme.DarkTextSecondary
import com.tbtechs.focusflow.ui.theme.scaledSp
import kotlinx.coroutines.delay
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

/**
 * Aggregated Active status screen (Screens 5a and 5b).
 * Provides a live overview of all 8 protection layers.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ActiveScreen(
    taskViewModel: TaskViewModel = viewModel(factory = TaskViewModel.Factory),
    settingsViewModel: SettingsViewModel = viewModel(factory = SettingsViewModel.Factory),
    focusSessionViewModel: FocusSessionViewModel = viewModel(factory = FocusSessionViewModel.Factory),
    vpnRepository: VpnRepository? = null,
    onBack: () -> Unit = {},
    onOpenFocus: () -> Unit = {},
    onOpenAlwaysOn: () -> Unit = {},
    onOpenDefense: () -> Unit = {},
    onOpenKeywordBlocker: () -> Unit = {},
    onOpenVpnBlockList: () -> Unit = {},
    customRules: List<com.tbtechs.focusflow.enforcement.customrules.CustomScreenRule> = emptyList(),
    onOpenScreenRules: () -> Unit = {},
) {
    val context = LocalContext.current
    val installedAppsRepository = remember { InstalledAppsRepository(context) }
    val resolvedVpnRepo = remember(vpnRepository) {
        vpnRepository ?: VpnRepository(context, com.tbtechs.focusflow.di.AppModule.restoreGate)
    }
    val focusPinManager = remember { FocusPinManager(context) }

    val tasks by taskViewModel.tasks.collectAsState()
    val settings by settingsViewModel.settings.collectAsState()
    val session by focusSessionViewModel.focusSession.collectAsState()
    val allowanceSnapshot by settingsViewModel.allowanceSnapshot.collectAsState()
    val todayFocusMinutes by focusSessionViewModel.todayFocusMinutes.collectAsState()
    val todayOverrideCount by focusSessionViewModel.todayOverrideCount.collectAsState()

    val installedAppsState = rememberInstalledApps(installedAppsRepository)
    var vpnSettings by remember { mutableStateOf<NetworkBlockSettings?>(null) }
    var vpnStatus by remember { mutableStateOf<NetworkBlockStatus?>(null) }
    var initialVpnLoadComplete by remember { mutableStateOf(false) }
    var expanded by remember { mutableStateOf("") }
    var stopFocusConfirmation by remember { mutableStateOf(false) }
    var clearStandaloneConfirmation by remember { mutableStateOf(false) }
    var defensePinGate by remember { mutableStateOf(false) }
    var focusPinRequired by remember { mutableStateOf(false) }
    var defensePin by remember { mutableStateOf("") }
    var focusPin by remember { mutableStateOf("") }

    LaunchedEffect(resolvedVpnRepo) {
        while (true) {
            val loadedState = withContext(Dispatchers.IO) {
                runCatching { resolvedVpnRepo.getNetworkBlockSettings() }.getOrNull() to
                    runCatching { resolvedVpnRepo.getNetworkBlockStatus() }.getOrNull()
            }
            vpnSettings = loadedState.first
            vpnStatus = loadedState.second
            initialVpnLoadComplete = true
            delay(5_000)
        }
    }

    if (installedAppsState.loading || !initialVpnLoadComplete) {
        ActiveLoadingScreen(
            onBack = onBack,
            loadedAppCount = installedAppsState.apps.size,
        )
        return
    }

    val focusTask = session?.taskId?.let { taskId ->
        tasks.firstOrNull { it.id == taskId }
    }

    val standaloneActive = settings.standaloneBlockActive &&
        settings.standaloneBlockPackages.isNotEmpty() &&
        settings.standaloneBlockUntilMs > System.currentTimeMillis()
    val alwaysOnActive = settings.alwaysBlockEnabled && settings.alwaysBlockPackages.isNotEmpty()
    val allowancePackages = settings.dailyAllowancePackages()

    val vpnPackages = (vpnSettings?.packages ?: emptyList()) + (vpnSettings?.standalonePackages ?: emptyList())
    val appInfoByPackage = remember(
        installedAppsState.apps,
        installedAppsState.loading,
        installedAppsState.error,
        settings.alwaysBlockPackages,
        vpnPackages,
        allowancePackages,
    ) {
        (settings.alwaysBlockPackages + vpnPackages + allowancePackages)
            .distinct()
            .mapNotNull { packageName ->
                installedAppsState.resolve(packageName)?.let { packageName to it }
            }
            .toMap()
    }
    val vpnConfigured = vpnPackages.isNotEmpty() || settings.networkBlockEnabled
    val vpnRunning = vpnStatus?.running == true
    val vpnNeedsAttention = vpnStatus != null && (
        vpnStatus?.failedPackages?.isNotEmpty() == true ||
            vpnStatus?.invalidPackages?.isNotEmpty() == true ||
            vpnStatus?.state in setOf(
                "permission_missing",
                "another_vpn_active",
                "package_registration_failed",
                "startup_failed",
            )
        )

    val activeSchedules = settings.recurringBlockSchedules.filter { it.isActiveNow() }
    val screenRules = ScreenRuleLayers.from(settings, customRules)

    val nothingActive = session?.isActive != true &&
        !standaloneActive &&
        !alwaysOnActive &&
        allowancePackages.isEmpty() &&
        settings.blockedWords.isEmpty() &&
        !vpnRunning &&
        !screenRules.isActive &&
        activeSchedules.isEmpty()

    Scaffold(
        containerColor = DarkBackground,
        topBar = {
            FocusFlowInternalHeader(
                title = stringResource(R.string.act_title),
                subtitle = stringResource(R.string.act_subtitle),
                onBack = onBack,
                trailing = {
                    ActiveStatusIndicator(
                        focusSession = session,
                        settings = settings,
                        vpnStatus = vpnStatus,
                        onOpenActiveBlocks = {},
                    )
                },
            )
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Top Status Summary Banner
            item {
                ActiveSummaryBanner(nothingActive = nothingActive)
            }

            // 1. Focus Session Card
            item {
                ActiveSectionCard(
                    title = stringResource(R.string.act_fs_title),
                    status = if (session?.isActive == true) stringResource(R.string.act_active) else stringResource(R.string.act_not_active),
                    statusColor = if (session?.isActive == true) Color(0xFF10B981) else DarkTextMuted,
                    icon = FocusTabIcons.Active,
                ) {
                    if (session?.isActive == true) {
                        Text(
                            stringResource(R.string.act_task_fmt, focusTask?.title ?: stringResource(R.string.act_task_in_progress)),
                            fontSize = 14.scaledSp,
                            color = DarkTextPrimary,
                            fontWeight = FontWeight.Medium,
                        )
                        focusTask?.let {
                            Text(
                                stringResource(R.string.act_ends_at, it.endTime.formatActiveTime()),
                                fontSize = 13.scaledSp,
                                color = DarkTextSecondary,
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        Button(
                            onClick = { stopFocusConfirmation = true },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444)),
                            shape = RoundedCornerShape(8.dp),
                        ) {
                            Icon(Icons.Outlined.StopCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(stringResource(R.string.fs_stop_focus))
                        }
                    } else {
                        Text(
                            stringResource(R.string.act_no_session),
                            fontSize = 13.scaledSp,
                            color = DarkTextSecondary,
                        )
                    }
                }
            }

            // 2. Standalone Block Card
            item {
                ActiveSectionCard(
                    title = stringResource(R.string.sbs_title),
                    status = if (standaloneActive) stringResource(R.string.act_active) else stringResource(R.string.act_not_active),
                    statusColor = if (standaloneActive) Color(0xFFEF4444) else DarkTextMuted,
                    icon = Icons.Outlined.Block,
                ) {
                    KeyValueRow(
                        label = stringResource(R.string.act_apps),
                        value = if (settings.standaloneBlockPackages.isEmpty()) stringResource(R.string.act_none_selected)
                        else countText(R.string.act_n_blocked_one, R.string.act_n_blocked_many, settings.standaloneBlockPackages.size),
                    )
                    KeyValueRow(
                        label = stringResource(R.string.act_until),
                        value = if (settings.standaloneBlockUntilMs > System.currentTimeMillis()) {
                            settings.standaloneBlockUntilMs.formatActiveDateTime()
                        } else {
                            stringResource(R.string.act_no_timer)
                        },
                    )
                    Spacer(Modifier.height(4.dp))
                    when {
                        standaloneActive -> {
                            Button(
                                onClick = onOpenFocus,
                                colors = ButtonDefaults.buttonColors(containerColor = BrandPrimary),
                                shape = RoundedCornerShape(8.dp),
                            ) {
                                Text(stringResource(R.string.act_add_time))
                            }
                        }
                        settings.standaloneBlockPackages.isNotEmpty() -> {
                            OutlinedButton(
                                onClick = {
                                    if (settings.pinProtectionEnabled) {
                                        defensePinGate = true
                                    } else {
                                        clearStandaloneConfirmation = true
                                    }
                                },
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFEF4444)),
                                border = ButtonDefaults.outlinedButtonBorder.copy(
                                    brush = SolidColor(Color(0xFFEF4444).copy(alpha = 0.5f)),
                                ),
                            ) {
                                Text(stringResource(R.string.act_clear_saved))
                            }
                        }
                    }
                }
            }

            // 3. Always-On Apps Card
            item {
                ActiveSectionCard(
                    title = stringResource(R.string.act_ao_title),
                    status = if (alwaysOnActive) stringResource(R.string.act_active) else stringResource(R.string.act_not_active),
                    statusColor = if (alwaysOnActive) Color(0xFF10B981) else DarkTextMuted,
                    icon = Icons.Outlined.AllInclusive,
                    expandable = settings.alwaysBlockPackages.isNotEmpty(),
                    expanded = expanded == "always",
                    onToggle = { expanded = if (expanded == "always") "" else "always" },
                ) {
                    KeyValueRow(
                        label = stringResource(R.string.act_apps),
                        value = if (settings.alwaysBlockPackages.isEmpty()) stringResource(R.string.act_ao_none)
                        else countText(R.string.act_ao_n_one, R.string.act_ao_n_many, settings.alwaysBlockPackages.size),
                    )
                    if (expanded == "always") {
                        PackageList(
                            packages = settings.alwaysBlockPackages,
                            appInfoByPackage = appInfoByPackage,
                            loading = installedAppsState.loading,
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    ManageButton(
                        icon = Icons.Outlined.Settings,
                        label = stringResource(R.string.act_ao_manage),
                        onClick = onOpenAlwaysOn,
                    )
                }
            }

            // 4. Daily Allowance Card
            item {
                ActiveSectionCard(
                    title = stringResource(R.string.settings_daily_allowance),
                    status = if (allowancePackages.isEmpty()) stringResource(R.string.act_not_configured)
                    else countText(R.string.act_da_n_one, R.string.act_da_n_many, allowancePackages.size),
                    statusColor = if (allowancePackages.isNotEmpty()) BrandPrimary else DarkTextMuted,
                    icon = Icons.Outlined.AccessTime,
                    expandable = allowancePackages.isNotEmpty(),
                    expanded = expanded == "allowance",
                    onToggle = { expanded = if (expanded == "allowance") "" else "allowance" },
                ) {
                    if (allowancePackages.isEmpty()) {
                        Text(
                            stringResource(R.string.act_da_none),
                            fontSize = 13.scaledSp,
                            color = DarkTextSecondary,
                        )
                    } else if (expanded == "allowance") {
                        allowancePackages.forEach { pkg ->
                            AllowanceRow(
                                packageName = pkg,
                                appInfo = appInfoByPackage[pkg],
                                loading = installedAppsState.loading,
                                usage = allowanceSnapshot.usageByPackage[pkg],
                                isActiveSession = allowanceSnapshot.activeSessionPackage == pkg,
                            )
                        }
                    } else {
                        Text(
                            countText(R.string.act_da_tracked_one, R.string.act_da_tracked_many, allowancePackages.size),
                            fontSize = 13.scaledSp,
                            color = DarkTextSecondary,
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    ManageButton(
                        icon = Icons.Outlined.Settings,
                        label = stringResource(R.string.act_da_manage),
                        onClick = onOpenDefense,
                    )
                }
            }

            // 5. Keyword Blocker Card (Screenshot 5b)
            item {
                ActiveSectionCard(
                    title = stringResource(R.string.def_keyword_label),
                    status = if (settings.blockedWords.isEmpty()) stringResource(R.string.act_not_active) else stringResource(R.string.act_active),
                    statusColor = if (settings.blockedWords.isNotEmpty()) Color(0xFF10B981) else DarkTextMuted,
                    icon = Icons.Outlined.TextFields,
                    expandable = settings.blockedWords.isNotEmpty(),
                    expanded = expanded == "keywords",
                    onToggle = { expanded = if (expanded == "keywords") "" else "keywords" },
                ) {
                    KeyValueRow(
                        label = stringResource(R.string.act_kw_label),
                        value = if (settings.blockedWords.isEmpty()) stringResource(R.string.act_kw_none)
                        else stringResource(R.string.act_kw_active, settings.blockedWords.size),
                    )
                    if (expanded == "keywords" && settings.blockedWords.isNotEmpty()) {
                        Text(
                            settings.blockedWords.joinToString(", "),
                            fontSize = 13.scaledSp,
                            color = DarkTextPrimary,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(DarkSurfaceVariant)
                                .padding(10.dp),
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    ManageButton(
                        icon = Icons.Outlined.Edit,
                        label = stringResource(R.string.act_kw_manage),
                        onClick = onOpenKeywordBlocker,
                    )
                }
            }

            // 6. VPN Blocking Card
            item {
                ActiveSectionCard(
                    title = stringResource(R.string.act_vpn_title),
                    status = vpnStatusTitle(vpnStatus, vpnConfigured),
                    statusColor = if (vpnNeedsAttention) Color(0xFFEF4444)
                    else if (vpnRunning) Color(0xFF10B981) else DarkTextMuted,
                    icon = Icons.Outlined.Shield,
                    warning = vpnNeedsAttention,
                    expandable = vpnPackages.isNotEmpty(),
                    expanded = expanded == "vpn",
                    onToggle = { expanded = if (expanded == "vpn") "" else "vpn" },
                ) {
                    KeyValueRow(
                        label = stringResource(R.string.act_status),
                        value = vpnStatusTitle(vpnStatus, vpnConfigured),
                    )
                    val desired = vpnPackages.size
                    val applied = if (vpnRunning) desired else 0
                    KeyValueRow(
                        label = stringResource(R.string.act_policy_sync),
                        value = stringResource(R.string.act_desired_applied, desired, applied),
                    )
                    if (vpnStatus?.failedPackages?.isNotEmpty() == true) {
                        Text(
                            countText(R.string.act_vpn_failed_one, R.string.act_vpn_failed_many, vpnStatus?.failedPackages?.size ?: 0),
                            color = Color(0xFFF87171),
                            fontSize = 12.5.scaledSp,
                        )
                    }
                    if (vpnStatus?.invalidPackages?.isNotEmpty() == true) {
                        Text(
                            countText(R.string.act_vpn_invalid_one, R.string.act_vpn_invalid_many, vpnStatus?.invalidPackages?.size ?: 0),
                            color = Color(0xFFF87171),
                            fontSize = 12.5.scaledSp,
                        )
                    }
                    if (expanded == "vpn" && vpnPackages.isNotEmpty()) {
                        PackageList(
                            packages = vpnPackages,
                            appInfoByPackage = appInfoByPackage,
                            loading = installedAppsState.loading,
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    ManageButton(
                        icon = Icons.Outlined.Settings,
                        label = stringResource(R.string.act_vpn_manage),
                        onClick = onOpenVpnBlockList,
                    )
                }
            }

            // 7. Screen rules Card (custom rules + Shorts / Reels / install / system controls)
            item {
                ActiveSectionCard(
                    title = stringResource(R.string.act_sr_title),
                    status = if (screenRules.isActive) stringResource(R.string.act_sr_n_active, screenRules.activeCount) else stringResource(R.string.act_sr_none_active),
                    statusColor = if (screenRules.isActive) Color(0xFF10B981) else DarkTextMuted,
                    icon = Icons.Outlined.Layers,
                    expandable = true,
                    expanded = expanded == "screenRules",
                    onToggle = { expanded = if (expanded == "screenRules") "" else "screenRules" },
                ) {
                    KeyValueRow(
                        label = stringResource(R.string.act_sr_custom),
                        value = if (screenRules.customTotal == 0) stringResource(R.string.act_sr_none_created)
                        else stringResource(R.string.act_sr_n_of_m_on, screenRules.customEnabled, screenRules.customTotal),
                    )
                    KeyValueRow(label = stringResource(R.string.act_shorts), value = if (screenRules.shorts) stringResource(R.string.act_blocked) else stringResource(R.string.act_off))
                    KeyValueRow(label = stringResource(R.string.act_reels), value = if (screenRules.reels) stringResource(R.string.act_blocked) else stringResource(R.string.act_off))
                    KeyValueRow(label = stringResource(R.string.act_install_prot), value = if (screenRules.installProtection) stringResource(R.string.act_on) else stringResource(R.string.act_off))
                    KeyValueRow(label = stringResource(R.string.act_sys_controls), value = if (screenRules.systemControls) stringResource(R.string.act_on) else stringResource(R.string.act_off))
                    if (expanded == "screenRules") {
                        customRules.filter { it.enabled }.forEach { rule ->
                            Text(
                                "${rule.name} · ${rule.packageName}",
                                fontSize = 13.scaledSp,
                                color = DarkTextPrimary,
                                modifier = Modifier.padding(vertical = 2.dp),
                            )
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    ManageButton(
                        icon = Icons.Outlined.Settings,
                        label = stringResource(R.string.act_manage),
                        onClick = onOpenScreenRules,
                    )
                }
            }

            // 8. Scheduled Blocks Card
            item {
                ActiveSectionCard(
                    title = stringResource(R.string.def_scheduled_label),
                    status = when {
                        settings.recurringBlockSchedules.isEmpty() -> stringResource(R.string.act_not_configured)
                        activeSchedules.isNotEmpty() -> stringResource(R.string.act_sched_n_active, activeSchedules.size, settings.recurringBlockSchedules.size)
                        else -> stringResource(R.string.act_sched_n_inactive, settings.recurringBlockSchedules.size)
                    },
                    statusColor = if (activeSchedules.isNotEmpty()) Color(0xFF10B981) else DarkTextMuted,
                    icon = Icons.Outlined.Layers,
                    expandable = settings.recurringBlockSchedules.isNotEmpty(),
                    expanded = expanded == "schedules",
                    onToggle = { expanded = if (expanded == "schedules") "" else "schedules" },
                ) {
                    if (settings.recurringBlockSchedules.isEmpty()) {
                        Text(
                            stringResource(R.string.act_sched_none),
                            fontSize = 13.scaledSp,
                            color = DarkTextSecondary,
                        )
                    } else if (expanded == "schedules") {
                        settings.recurringBlockSchedules.forEach { schedule ->
                            Text(
                                stringResource(if (schedule.packages.size == 1) R.string.act_sched_row_one else R.string.act_sched_row_many, schedule.packages.size, schedule.startHour, schedule.endHour),
                                fontSize = 13.scaledSp,
                                color = DarkTextPrimary,
                                modifier = Modifier.padding(vertical = 2.dp),
                            )
                        }
                    } else {
                        Text(
                            countText(R.string.act_sched_count_one, R.string.act_sched_count_many, settings.recurringBlockSchedules.size),
                            fontSize = 13.scaledSp,
                            color = DarkTextSecondary,
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    ManageButton(
                        icon = Icons.Outlined.Settings,
                        label = stringResource(R.string.act_sched_manage),
                        onClick = onOpenDefense,
                    )
                }
            }

            // 9. TODAY Summary Section (Screenshot 5b footer)
            item {
                ActiveTodayFooter(
                    tasks = tasks,
                    todayFocusMinutes = todayFocusMinutes,
                    todayOverrideCount = todayOverrideCount,
                )
            }
        }
    }

    if (defensePinGate) {
        ActivePinGateDialog(
            title = stringResource(R.string.kw_pin_title),
            value = defensePin,
            onValueChange = { defensePin = it },
            onDismiss = {
                defensePin = ""
                defensePinGate = false
            },
            onVerified = {
                if (settingsViewModel.verifyPin(defensePin)) {
                    defensePin = ""
                    defensePinGate = false
                    clearStandaloneConfirmation = true
                }
            },
        )
    }

    if (clearStandaloneConfirmation) {
        AlertDialog(
            onDismissRequest = { clearStandaloneConfirmation = false },
            containerColor = DarkCard,
            titleContentColor = DarkTextPrimary,
            textContentColor = DarkTextSecondary,
            title = { Text(stringResource(R.string.act_clear_title), fontWeight = FontWeight.Bold) },
            text = { Text(countText(R.string.act_clear_msg_one, R.string.act_clear_msg_many, settings.standaloneBlockPackages.size)) },
            confirmButton = {
                Button(
                    onClick = {
                        settingsViewModel.setStandaloneBlock(
                            StandaloneBlockConfig(false, emptyList(), 0L),
                        )
                        clearStandaloneConfirmation = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444)),
                    shape = RoundedCornerShape(8.dp),
                ) { Text(stringResource(R.string.settings_clear)) }
            },
            dismissButton = {
                TextButton(onClick = { clearStandaloneConfirmation = false }) {
                    Text(stringResource(R.string.def_cancel), color = DarkTextSecondary)
                }
            },
        )
    }

    if (stopFocusConfirmation) {
        AlertDialog(
            onDismissRequest = { stopFocusConfirmation = false },
            containerColor = DarkCard,
            titleContentColor = DarkTextPrimary,
            textContentColor = DarkTextSecondary,
            title = { Text(stringResource(R.string.act_stop_title), fontWeight = FontWeight.Bold) },
            text = { Text(stringResource(R.string.act_stop_msg)) },
            confirmButton = {
                Button(
                    onClick = {
                        stopFocusConfirmation = false
                        if (settingsViewModel.isFocusPinSet()) {
                            focusPinRequired = true
                        } else {
                            focusSessionViewModel.stopFocusMode()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444)),
                    shape = RoundedCornerShape(8.dp),
                ) { Text(stringResource(R.string.photo_dl_stop)) }
            },
            dismissButton = {
                TextButton(onClick = { stopFocusConfirmation = false }) {
                    Text(stringResource(R.string.def_cancel), color = DarkTextSecondary)
                }
            },
        )
    }

    if (focusPinRequired) {
        ActivePinGateDialog(
            title = stringResource(R.string.act_pin_focus),
            value = focusPin,
            onValueChange = { focusPin = it },
            onDismiss = {
                focusPin = ""
                focusPinRequired = false
            },
            onVerified = {
                if (focusPinManager.verifyPin(focusPin)) {
                    focusSessionViewModel.stopFocusMode(focusPinManager.hash(focusPin))
                    focusPin = ""
                    focusPinRequired = false
                }
            },
        )
    }
}

@Composable
private fun ActiveLoadingScreen(
    onBack: () -> Unit,
    loadedAppCount: Int,
) {
    Scaffold(
        containerColor = DarkBackground,
        topBar = {
            FocusFlowInternalHeader(
                title = stringResource(R.string.act_title),
                subtitle = stringResource(R.string.act_subtitle),
                onBack = onBack,
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            CircularProgressIndicator(color = BrandPrimary)
            Text(
                text = stringResource(R.string.act_loading),
                modifier = Modifier.padding(top = 16.dp),
                color = DarkTextPrimary,
                fontSize = 16.scaledSp,
                fontWeight = FontWeight.SemiBold,
            )
            if (loadedAppCount > 0) {
                Text(
                    text = countText(R.string.act_checking_one, R.string.act_checking_many, loadedAppCount),
                    modifier = Modifier.padding(top = 6.dp),
                    color = DarkTextSecondary,
                    fontSize = 13.scaledSp,
                )
            }
        }
    }
}

@Composable
private fun ActiveSummaryBanner(nothingActive: Boolean) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(
                if (nothingActive) DarkCard
                else BrandPrimary.copy(alpha = 0.12f),
            )
            .border(
                1.dp,
                if (nothingActive) DarkBorder else BrandPrimary.copy(alpha = 0.35f),
                RoundedCornerShape(10.dp),
            )
            .padding(12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                        if (nothingActive) DarkSurfaceVariant
                        else BrandPrimary.copy(alpha = 0.2f),
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = if (nothingActive) Icons.Outlined.CheckCircle else Icons.Outlined.Key,
                    contentDescription = null,
                    tint = if (nothingActive) Color(0xFF10B981) else BrandPrimary,
                    modifier = Modifier.size(22.dp),
                )
            }
                    Spacer(Modifier.width(10.dp))
            Column {
                Text(
                    if (nothingActive) stringResource(R.string.act_nothing) else stringResource(R.string.act_protect_on),
                    fontSize = 15.scaledSp,
                    fontWeight = FontWeight.Bold,
                    color = DarkTextPrimary,
                )
                Text(
                    if (nothingActive) stringResource(R.string.act_hint_idle)
                    else stringResource(R.string.act_hint_active),
                    fontSize = 11.scaledSp,
                    color = DarkTextSecondary,
                )
            }
        }
    }
}

@Composable
private fun ActiveSectionCard(
    title: String,
    status: String,
    statusColor: Color,
    icon: ImageVector,
    warning: Boolean = false,
    expandable: Boolean = false,
    expanded: Boolean = false,
    onToggle: () -> Unit = {},
    content: @Composable () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(DarkCard)
            .border(
                1.dp,
                if (warning) Color(0xFFEF4444).copy(alpha = 0.45f) else DarkBorder,
                RoundedCornerShape(10.dp),
            )
            .then(if (expandable) Modifier.clickable(onClick = onToggle) else Modifier)
            .padding(12.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(DarkSurfaceVariant),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = BrandPrimary,
                        modifier = Modifier.size(17.dp),
                    )
                }
                Spacer(Modifier.width(12.dp))
                Text(
                    title,
                    fontSize = 15.scaledSp,
                    fontWeight = FontWeight.Bold,
                    color = DarkTextPrimary,
                    modifier = Modifier.weight(1f),
                )
                if (warning) {
                    Icon(
                        Icons.Outlined.Warning,
                        contentDescription = stringResource(R.string.act_attention_cd),
                        tint = Color(0xFFEF4444),
                        modifier = Modifier.size(16.dp).padding(end = 4.dp),
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(statusColor.copy(alpha = 0.15f))
                        .padding(horizontal = 6.dp, vertical = 2.dp),
                ) {
                    Text(
                        status,
                        fontSize = 11.scaledSp,
                        fontWeight = FontWeight.SemiBold,
                        color = statusColor,
                    )
                }
                if (expandable) {
                    Spacer(Modifier.width(4.dp))
                    Icon(
                        imageVector = if (expanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                        contentDescription = null,
                        tint = DarkTextMuted,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
            content()
        }
    }
}

@Composable
private fun KeyValueRow(label: String, value: String) {
    Row(
         modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, fontSize = 11.scaledSp, color = DarkTextSecondary)
        Text(value, fontSize = 11.scaledSp, fontWeight = FontWeight.Medium, color = DarkTextPrimary)
    }
}

@Composable
private fun ManageButton(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
) {
    OutlinedButton(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().heightIn(min = 32.dp),
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
        shape = RoundedCornerShape(6.dp),
        colors = ButtonDefaults.outlinedButtonColors(
            contentColor = BrandPrimary,
        ),
        border = ButtonDefaults.outlinedButtonBorder.copy(
            brush = SolidColor(BrandPrimary.copy(alpha = 0.35f)),
        ),
    ) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp), tint = BrandPrimary)
        Spacer(Modifier.width(8.dp))
        Text(label, fontSize = 11.scaledSp, fontWeight = FontWeight.Medium, color = BrandPrimary)
    }
}

@Composable
private fun PackageList(
    packages: List<String>,
    appInfoByPackage: Map<String, InstalledAppInfo>,
    loading: Boolean,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(6.dp))
            .background(DarkSurfaceVariant)
            .padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        packages.forEach { pkg ->
            val appInfo = appInfoByPackage[pkg]
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                AppIcon(appInfo?.icon, size = 22.dp)
                Column {
                    Text(
                        appInfo?.appName ?: if (loading) stringResource(R.string.act_app_loading) else stringResource(R.string.act_app_unavail),
                        fontSize = 11.scaledSp,
                        color = DarkTextPrimary,
                    )
                    if (appInfo == null || appInfo.isInstalled.not()) {
                        Text(pkg, fontSize = 9.scaledSp, color = DarkTextMuted)
                    }
                }
            }
        }
    }
}

@Composable
private fun AllowanceRow(
    packageName: String,
    appInfo: InstalledAppInfo?,
    loading: Boolean,
    usage: AllowanceUsage?,
    isActiveSession: Boolean,
) {
    val usageLabel = when (usage?.mode) {
        "count" -> stringResource(if (usage.count == 1) R.string.act_use_count_one else R.string.act_use_count_many, usage.count)
        "interval" -> stringResource(R.string.act_use_interval, usage.usedMs / 60_000L)
        "time_budget" -> stringResource(R.string.act_use_budget, usage.usedMs / 60_000L)
        else -> stringResource(R.string.act_use_none)
    }
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        AppIcon(appInfo?.icon, size = 22.dp)
        Column(modifier = Modifier.weight(1f)) {
            Text(
                appInfo?.appName ?: if (loading) stringResource(R.string.act_app_loading) else stringResource(R.string.act_app_unavail),
                fontSize = 11.scaledSp,
                fontWeight = FontWeight.Medium,
                color = DarkTextPrimary,
            )
            if (appInfo == null || appInfo.isInstalled.not()) {
                Text(packageName, fontSize = 9.scaledSp, color = DarkTextMuted)
            }
        }
        Text(
            if (isActiveSession) stringResource(R.string.act_in_use, usageLabel) else usageLabel,
            fontSize = 11.scaledSp,
            color = if (isActiveSession) Color(0xFF10B981) else DarkTextSecondary,
        )
    }
}

@Composable
private fun ActiveTodayFooter(
    tasks: List<Task>,
    todayFocusMinutes: Int,
    todayOverrideCount: Int,
) {
    val today = LocalDate.now()
    val todayTasks = tasks.count {
        runCatching {
            Instant.parse(it.startTime).atZone(ZoneId.systemDefault()).toLocalDate() == today
        }.getOrDefault(false)
    }
    val completedCount = tasks.count {
        it.status == "completed" && runCatching {
            Instant.parse(it.startTime).atZone(ZoneId.systemDefault()).toLocalDate() == today
        }.getOrDefault(false)
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(DarkCard)
            .border(1.dp, DarkBorder, RoundedCornerShape(14.dp))
            .padding(12.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                stringResource(R.string.act_today),
                fontSize = 11.5.scaledSp,
                fontWeight = FontWeight.Bold,
                color = DarkTextMuted,
                letterSpacing = 0.8.scaledSp,
            )
            Text(
                stringResource(R.string.act_today_summary, completedCount, todayTasks, todayFocusMinutes, todayOverrideCount),
                fontSize = 14.scaledSp,
                fontWeight = FontWeight.Medium,
                color = DarkTextPrimary,
            )
        }
    }
}

@Composable
private fun ActivePinGateDialog(
    title: String,
    value: String,
    onValueChange: (String) -> Unit,
    onDismiss: () -> Unit,
    onVerified: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DarkCard,
        titleContentColor = DarkTextPrimary,
        textContentColor = DarkTextSecondary,
        title = { Text(title, fontWeight = FontWeight.Bold) },
        text = {
            OutlinedTextField(
                value = value,
                onValueChange = onValueChange,
                label = { Text(stringResource(R.string.sb_pwd_label), color = DarkTextMuted) },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = DarkTextPrimary,
                    unfocusedTextColor = DarkTextPrimary,
                    focusedBorderColor = BrandPrimary,
                    unfocusedBorderColor = DarkBorder,
                ),
            )
        },
        confirmButton = {
            Button(
                onClick = onVerified,
                colors = ButtonDefaults.buttonColors(containerColor = BrandPrimary),
                shape = RoundedCornerShape(8.dp),
            ) { Text(stringResource(R.string.ls_continue)) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.def_cancel), color = DarkTextSecondary)
            }
        },
    )
}

private fun AppSettings.dailyAllowancePackages(): List<String> = runCatching {
    val entries = JSONArray(dailyAllowanceConfigJson ?: "[]")
    (0 until entries.length()).mapNotNull {
        entries.optJSONObject(it)?.let { entry -> entry.optString("package").ifBlank { entry.optString("packageName") } }?.takeIf(String::isNotBlank)
    }
}.getOrDefault(emptyList())

private fun com.tbtechs.focusflow.data.model.RecurringBlockSchedule.isActiveNow(): Boolean {
    if (!enabled) return false
    val now = java.time.ZonedDateTime.now()
    val minute = now.hour * 60 + now.minute
    val start = startHour * 60
    val end = endHour * 60
    val day = now.dayOfWeek.value % 7
    return day in daysOfWeek && if (start <= end) {
        minute in start until end
    } else {
        minute >= start || minute < end
    }
}

@androidx.compose.runtime.Composable
private fun countText(@androidx.annotation.StringRes one: Int, @androidx.annotation.StringRes many: Int, n: Int): String =
    stringResource(if (n == 1) one else many, n)

@androidx.compose.runtime.Composable
private fun vpnStatusTitle(status: NetworkBlockStatus?, configured: Boolean): String {
    if (
        status != null &&
        status.invalidPackages.isNotEmpty() &&
        status.state !in setOf(
            "permission_missing",
            "another_vpn_active",
            "package_registration_failed",
            "startup_failed",
        )
    ) {
        return stringResource(R.string.act_vpn_some_unavail)
    }
    return when (status?.state) {
        "starting" -> stringResource(R.string.act_vpn_starting)
        "running" -> if (status.running) stringResource(R.string.act_vpn_running) else stringResource(R.string.act_vpn_recovery)
        "permission_missing" -> stringResource(R.string.act_vpn_perm)
        "another_vpn_active" -> stringResource(R.string.act_vpn_other)
        "package_registration_failed" -> stringResource(R.string.act_vpn_reg)
        "startup_failed" -> stringResource(R.string.act_vpn_failed)
        "disabled" -> stringResource(R.string.act_vpn_disabled)
        "stopped" -> if (configured) stringResource(R.string.act_vpn_cfg_stopped) else stringResource(R.string.act_vpn_none_cfg)
        else -> if (configured) stringResource(R.string.act_vpn_unknown) else stringResource(R.string.act_vpn_none_cfg)
    }
}

private fun String.formatActiveTime(): String = runCatching {
    val instant = Instant.parse(this)
    val formatter = DateTimeFormatter.ofPattern("h:mm a").withZone(ZoneId.systemDefault())
    formatter.format(instant)
}.getOrDefault(this)

private fun Long.formatActiveDateTime(): String = runCatching {
    val instant = Instant.ofEpochMilli(this)
    val formatter = DateTimeFormatter.ofPattern("h:mm a").withZone(ZoneId.systemDefault())
    formatter.format(instant)
}.getOrDefault(this.toString())
