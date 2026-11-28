package com.tbtechs.focusflow.ui.defense

import com.tbtechs.focusflow.R
import androidx.compose.ui.res.stringResource
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.DeleteForever
import androidx.compose.material.icons.outlined.FormatListBulleted
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.TextFields
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import com.tbtechs.focusflow.ui.focus.ActiveStatusIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.tbtechs.focusflow.data.model.AppSettings
import com.tbtechs.focusflow.data.repository.VpnRepository
import com.tbtechs.focusflow.domain.PinReuseTracker
import com.tbtechs.focusflow.ui.SettingsViewModel
import com.tbtechs.focusflow.ui.alwayson.VpnConsentModal
import com.tbtechs.focusflow.ui.alwayson.rememberVpnConsentRequester
import com.tbtechs.focusflow.ui.common.PinRotationModal
import com.tbtechs.focusflow.ui.common.PinType
import com.tbtechs.focusflow.ui.navigation.DefenseIcons
import com.tbtechs.focusflow.ui.settings.DailyAllowanceModal
import com.tbtechs.focusflow.ui.settings.dailyAllowanceEntriesFromJson
import com.tbtechs.focusflow.ui.common.FocusFlowSwitch
import com.tbtechs.focusflow.ui.common.InAppNotice
import com.tbtechs.focusflow.ui.common.InAppNoticeStrip
import com.tbtechs.focusflow.ui.common.InAppNoticeTone
import com.tbtechs.focusflow.ui.theme.BrandPrimary
import com.tbtechs.focusflow.ui.theme.DarkBackground
import com.tbtechs.focusflow.ui.theme.DarkBorder
import com.tbtechs.focusflow.ui.theme.DarkCard
import com.tbtechs.focusflow.ui.theme.DarkTextMuted
import com.tbtechs.focusflow.ui.theme.DarkTextPrimary
import com.tbtechs.focusflow.ui.theme.DarkTextSecondary
import com.tbtechs.focusflow.ui.theme.LocalFocusFlowDimensions
import com.tbtechs.focusflow.ui.theme.scaledSp
import kotlinx.coroutines.launch

/**
 * The Defense destination.
 *
 * Implements the React design system with matching cards, icons, color tokens,
 * and guarded toggle security checks.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DefenseScreen(
    settingsViewModel: SettingsViewModel = viewModel(factory = SettingsViewModel.Factory),
    isFocusActive: Boolean = false,
    vpnRepository: VpnRepository? = null,
    onOpenAlwaysOn: () -> Unit = {},
    onOpenKeywordBlocker: () -> Unit = {},
    onOpenVpnBlockList: () -> Unit = {},
    onOpenPasswordProtection: () -> Unit = {},
    onOpenPermissions: () -> Unit = {},
    onOpenLauncher: () -> Unit = {},
    onOpenActiveBlocks: () -> Unit = {},
) {
    val dimensions = LocalFocusFlowDimensions.current
    val settings by settingsViewModel.settings.collectAsState()
    val allowanceUsage by settingsViewModel.allowanceUsage.collectAsState()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var allowanceVisible by remember { mutableStateOf(false) }
    var schedulesVisible by remember { mutableStateOf(false) }
    var nuclearVisible by remember { mutableStateOf(false) }
    var pinPrompt by remember { mutableStateOf<PinAction?>(null) }
    var notice by remember { mutableStateOf<InAppNotice?>(null) }
    var noticeId by remember { mutableStateOf(0) }
    var vpnConsentVisible by remember { mutableStateOf(false) }
    var alwaysOnPinRotationVisible by remember { mutableStateOf(false) }

    fun showNotice(message: String) {
        noticeId += 1
        notice = InAppNotice(
            id = noticeId,
            message = message,
            tone = InAppNoticeTone.WARNING,
        )
    }

    val standaloneActive = settings.standaloneBlockActive &&
        settings.standaloneBlockPackages.isNotEmpty() &&
        settings.standaloneBlockUntilMs > System.currentTimeMillis()
    val blockActive = isFocusActive || standaloneActive
    val allowanceEntries = dailyAllowanceEntriesFromJson(settings.dailyAllowanceConfigJson)

    fun update(next: AppSettings) = settingsViewModel.updateSettings(next)

    fun protectedToggle(
        @StringRes labelRes: Int,
        enabled: Boolean,
        change: () -> Unit,
    ) {
        val label = context.getString(labelRes)
        if (enabled) {
            change()
        } else if (blockActive) {
            showNotice(context.getString(R.string.def_cant_off_running, label))
        } else if (settings.pinProtectionEnabled) {
            pinPrompt = PinAction(
                context.getString(R.string.def_disable_title, label),
                context.getString(R.string.def_disable_desc, label),
                change,
                settingsViewModel::verifyPin,
            )
        } else {
            change()
        }
    }

    fun requireFocusPin(title: String, description: String, action: () -> Unit) {
        if (settingsViewModel.isFocusPinSet()) {
            pinPrompt = PinAction(title, description, action, settingsViewModel::verifyFocusPin)
        } else {
            action()
        }
    }

    Scaffold(
        containerColor = DarkBackground,
        contentWindowInsets = androidx.compose.foundation.layout.WindowInsets(0.dp),
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(BrandPrimary.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                DefenseIcons.ActiveFilled,
                                contentDescription = null,
                                tint = BrandPrimary,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                        Column {
                            Text(
                                text = stringResource(R.string.def_title),
                                 fontSize = 22.scaledSp,
                                fontWeight = FontWeight.Bold,
                                color = DarkTextPrimary,
                            )
                            Text(
                                text = stringResource(R.string.def_subtitle),
                                fontSize = 13.scaledSp,
                                color = DarkTextSecondary,
                            )
                        }
                    }
                },
                actions = {
                    ActiveStatusIndicator(
                        settings = settings,
                        onOpenActiveBlocks = onOpenActiveBlocks,
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = DarkCard),
            )
        },
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = dimensions.screenPadding)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(dimensions.sectionSpacing),
            ) {
                Spacer(modifier = Modifier.height(4.dp))

                // Section: ALWAYS-ON BLOCKING
                DefenseSection(stringResource(R.string.def_sec_always_on)) {
                    SettingSwitch(
                        label = stringResource(R.string.def_always_on_label),
                        description = if (settings.alwaysBlockEnabled) {
                            stringResource(if (settings.alwaysBlockPackages.size == 1) R.string.def_n_apps_blocked_one else R.string.def_n_apps_blocked_many, settings.alwaysBlockPackages.size)
                        } else {
                            stringResource(R.string.def_always_on_idle)
                        },
                        checked = settings.alwaysBlockEnabled,
                        onChange = { enabled ->
                            if (enabled) update(settings.copy(alwaysBlockEnabled = true))
                            else protectedToggle(R.string.def_always_on_label, false) {
                                update(settings.copy(alwaysBlockEnabled = false))
                                // Rotating the password only makes sense when one exists. Without
                                // it, turning this off used to push a "set a password" prompt on you.
                                if (settings.pinProtectionEnabled) alwaysOnPinRotationVisible = true
                            }
                        },
                    )
                    HorizontalDivider(color = DarkBorder)
                    SettingButton(
                        label = stringResource(R.string.def_manage_always_on),
                        description = if (settings.alwaysBlockPackages.isEmpty()) stringResource(R.string.def_choose_stay_blocked)
                        else stringResource(if (settings.alwaysBlockPackages.size == 1) R.string.def_n_apps_selected_one else R.string.def_n_apps_selected_many, settings.alwaysBlockPackages.size),
                        icon = Icons.Outlined.Apps,
                        onClick = onOpenAlwaysOn,
                    )
                    HorizontalDivider(color = DarkBorder)
                    SettingButton(
                        label = stringResource(R.string.settings_daily_allowance),
                        description = if (allowanceEntries.isEmpty()) {
                            stringResource(R.string.def_allowance_idle)
                        } else {
                            stringResource(if (allowanceEntries.size == 1) R.string.def_n_apps_configured_one else R.string.def_n_apps_configured_many, allowanceEntries.size)
                        },
                        icon = Icons.Outlined.LightMode,
                        onClick = { allowanceVisible = true },
                    )
                }

                // Section: DEFENSE TOOLS
                DefenseSection(stringResource(R.string.def_sec_tools)) {
                    SettingButton(
                        label = stringResource(R.string.def_keyword_label),
                        description = stringResource(R.string.def_keyword_desc),
                        icon = Icons.Outlined.TextFields,
                        onClick = onOpenKeywordBlocker,
                    )
                    HorizontalDivider(color = DarkBorder)
                    SettingButton(
                        label = stringResource(R.string.def_scheduled_label),
                        description = stringResource(R.string.def_scheduled_desc),
                        icon = Icons.Outlined.Schedule,
                        onClick = {
                            if (settings.pinProtectionEnabled) {
                                pinPrompt = PinAction(
                                    context.getString(R.string.def_scheduled_pin_title),
                                    context.getString(R.string.def_scheduled_pin_desc),
                                    { schedulesVisible = true },
                                    settingsViewModel::verifyPin,
                                )
                            } else {
                                schedulesVisible = true
                            }
                        },
                    )
                    HorizontalDivider(color = DarkBorder)
                    SettingButton(
                        label = stringResource(R.string.def_vpn_list_label),
                        description = stringResource(R.string.def_vpn_list_desc),
                        icon = Icons.Outlined.FormatListBulleted,
                        onClick = onOpenVpnBlockList,
                    )
                    HorizontalDivider(color = DarkBorder)
                    SettingButton(
                        label = stringResource(R.string.def_pin_label),
                        description = if (settings.pinProtectionEnabled) {
                            stringResource(R.string.def_pin_on)
                        } else {
                            stringResource(R.string.def_pin_off)
                        },
                        icon = Icons.Outlined.Lock,
                        onClick = onOpenPasswordProtection,
                    )
                }

                // Section: SYSTEM GUARD
                DefenseSection(stringResource(R.string.def_sec_system)) {
                    SettingSwitch(
                        label = stringResource(R.string.def_sysguard_label),
                        description = stringResource(R.string.def_sysguard_desc),
                        checked = settings.systemGuardEnabled,
                        onChange = { enabled ->
                            if (enabled) update(settings.copy(systemGuardEnabled = true))
                            else protectedToggle(R.string.def_sysguard_name, false) {
                                update(settings.copy(systemGuardEnabled = false))
                            }
                        },
                    )
                    HorizontalDivider(color = DarkBorder)
                    SettingSwitch(
                        label = stringResource(R.string.def_shorts_label),
                        description = stringResource(R.string.def_shorts_desc),
                        checked = settings.blockYoutubeShortsEnabled,
                        onChange = { enabled ->
                            if (enabled) update(settings.copy(blockYoutubeShortsEnabled = true))
                            else protectedToggle(R.string.def_shorts_label, false) {
                                update(settings.copy(blockYoutubeShortsEnabled = false))
                            }
                        },
                    )
                    HorizontalDivider(color = DarkBorder)
                    SettingSwitch(
                        label = stringResource(R.string.def_reels_label),
                        description = stringResource(R.string.def_reels_desc),
                        checked = settings.blockInstagramReelsEnabled,
                        onChange = { enabled ->
                            if (enabled) update(settings.copy(blockInstagramReelsEnabled = true))
                            else protectedToggle(R.string.def_reels_label, false) {
                                update(settings.copy(blockInstagramReelsEnabled = false))
                            }
                        },
                    )
                }

                // Section: AVERSION DETERRENTS
                DefenseSection(stringResource(R.string.def_sec_aversion)) {
                    SettingSwitch(
                        label = stringResource(R.string.def_dimmer_label),
                        description = stringResource(R.string.def_dimmer_desc),
                        checked = settings.aversionDimmerEnabled,
                        onChange = { enabled ->
                            protectedToggle(R.string.def_dimmer_label, enabled) {
                                update(settings.copy(aversionDimmerEnabled = enabled))
                            }
                        },
                    )
                    HorizontalDivider(color = DarkBorder)
                    SettingSwitch(
                        label = stringResource(R.string.def_vibrate_label),
                        description = stringResource(R.string.def_vibrate_desc),
                        checked = settings.aversionVibrateEnabled,
                        onChange = { enabled ->
                            protectedToggle(R.string.def_vibrate_label, enabled) {
                                update(settings.copy(aversionVibrateEnabled = enabled))
                            }
                        },
                    )
                    HorizontalDivider(color = DarkBorder)
                    SettingSwitch(
                        label = stringResource(R.string.def_sound_label),
                        description = stringResource(R.string.def_sound_desc),
                        checked = settings.aversionSoundEnabled,
                        onChange = { enabled ->
                            protectedToggle(R.string.def_sound_label, enabled) {
                                update(settings.copy(aversionSoundEnabled = enabled))
                            }
                        },
                    )
                }

                // Section: FOCUS SESSION BEHAVIOUR
                DefenseSection(stringResource(R.string.def_sec_focus)) {
                    SettingSwitch(
                        label = stringResource(R.string.def_keepfocus_label),
                        description = if (settings.keepFocusActiveUntilTaskEnd) {
                            stringResource(R.string.def_keepfocus_on)
                        } else {
                            stringResource(R.string.def_keepfocus_off)
                        },
                        checked = settings.keepFocusActiveUntilTaskEnd,
                        onChange = { enabled ->
                            if (enabled) {
                                update(settings.copy(keepFocusActiveUntilTaskEnd = true))
                            } else {
                                requireFocusPin(
                                    context.getString(R.string.def_keepfocus_pin_title),
                                    context.getString(R.string.def_keepfocus_pin_desc),
                                ) {
                                    update(settings.copy(keepFocusActiveUntilTaskEnd = false))
                                }
                            }
                        },
                    )
                    HorizontalDivider(color = DarkBorder)
                    SettingSwitch(
                        label = stringResource(R.string.def_resched_label),
                        description = if (settings.autoRescheduleEnabled) {
                            stringResource(R.string.def_resched_on)
                        } else {
                            stringResource(R.string.def_resched_off)
                        },
                        checked = settings.autoRescheduleEnabled,
                        onChange = { enabled -> update(settings.copy(autoRescheduleEnabled = enabled)) },
                    )
                }

                // Section: ALWAYS-ON BEHAVIOR
                DefenseSection(stringResource(R.string.def_sec_always_behavior)) {
                    SettingSwitch(
                        label = stringResource(R.string.def_autocopy_label),
                        description = stringResource(R.string.def_autocopy_desc),
                        checked = settings.autoCopyToAlwaysOn,
                        onChange = { enabled -> update(settings.copy(autoCopyToAlwaysOn = enabled)) },
                    )
                }

                // Section: NETWORK PROTECTION
                DefenseSection(stringResource(R.string.def_sec_network)) {
                    SettingSwitch(
                        label = stringResource(R.string.def_vpn_label),
                        description = stringResource(R.string.def_vpn_desc),
                        checked = settings.networkBlockEnabled,
                        onChange = { enabled ->
                            if (!enabled && blockActive) {
                                showNotice(context.getString(R.string.def_vpn_cant_off))
                            } else if (enabled) {
                                vpnConsentVisible = true
                            } else if (settings.pinProtectionEnabled) {
                                pinPrompt = PinAction(
                                    context.getString(R.string.def_vpn_pin_title),
                                    context.getString(R.string.def_vpn_pin_desc),
                                    { update(settings.copy(networkBlockEnabled = false)) },
                                    settingsViewModel::verifyPin,
                                )
                            } else {
                                update(settings.copy(networkBlockEnabled = false))
                            }
                        },
                    )
                    HorizontalDivider(color = DarkBorder)
                    SettingSwitch(
                        label = stringResource(R.string.def_vpnheal_label),
                        description = stringResource(R.string.def_vpnheal_desc),
                        checked = settings.vpnSelfHealEnabled,
                        onChange = { enabled ->
                            if (enabled && !settings.networkBlockEnabled) {
                                showNotice(context.getString(R.string.def_vpn_enable_first))
                            } else {
                                protectedToggle(R.string.def_vpnheal_label, enabled) {
                                    update(settings.copy(vpnSelfHealEnabled = enabled))
                                }
                            }
                        },
                    )
                    HorizontalDivider(color = DarkBorder)
                    SettingSwitch(
                        label = stringResource(R.string.def_vpnmirror_label),
                        description = stringResource(R.string.def_vpnmirror_desc),
                        checked = settings.focusMirrorVpnEnabled,
                        onChange = { enabled ->
                            if (enabled && !settings.networkBlockEnabled) {
                                showNotice(context.getString(R.string.def_vpn_enable_first))
                            } else {
                                update(settings.copy(focusMirrorVpnEnabled = enabled))
                            }
                        },
                    )
                }

                // Section: HOME LAUNCHER
                DefenseSection(stringResource(R.string.def_sec_launcher)) {
                    SettingSwitch(
                        label = stringResource(R.string.def_lock_label),
                        description = stringResource(R.string.def_lock_desc),
                        checked = settings.launcherLockDuringStandalone,
                        onChange = { enabled ->
                            if (!enabled && standaloneActive) {
                                showNotice(context.getString(R.string.def_lock_cant_off))
                            } else {
                                update(settings.copy(launcherLockDuringStandalone = enabled))
                            }
                        },
                    )
                    HorizontalDivider(color = DarkBorder)
                    SettingSwitch(
                        label = stringResource(R.string.def_uninstall_label),
                        description = stringResource(R.string.def_uninstall_desc),
                        checked = settings.launcherBlockUninstall,
                        onChange = { enabled ->
                            if (!enabled && blockActive) {
                                showNotice(context.getString(R.string.def_uninstall_cant_off))
                            } else {
                                update(settings.copy(launcherBlockUninstall = enabled))
                            }
                        },
                    )
                    HorizontalDivider(color = DarkBorder)
                    SettingButton(
                        label = stringResource(R.string.def_config_launcher_label),
                        description = stringResource(R.string.def_config_launcher_desc),
                        icon = Icons.Outlined.Home,
                        onClick = onOpenLauncher,
                    )
                }

                // Section: NUCLEAR MODE
                DefenseSection(stringResource(R.string.def_sec_nuclear)) {
                    SettingButton(
                        label = stringResource(R.string.def_nuke_label),
                        description = stringResource(R.string.def_nuke_desc),
                        icon = Icons.Outlined.DeleteForever,
                        onClick = { nuclearVisible = true },
                    )
                }

                Spacer(modifier = Modifier.height(100.dp))
            }

            InAppNoticeStrip(
                notice = notice,
                onDismiss = { notice = null },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = 24.dp, vertical = 24.dp),
            )
        }
    }

    if (allowanceVisible) {
        DailyAllowanceModal(
            visible = true,
            selectedEntries = dailyAllowanceEntriesFromJson(settings.dailyAllowanceConfigJson),
            locked = standaloneActive,
            requireDefensePin = settings.pinProtectionEnabled,
            onSave = { entries ->
                settingsViewModel.setDailyAllowanceEntries(entries)
                allowanceVisible = false
            },
            onVerifyDefensePin = settingsViewModel::verifyPin,
            onClose = { allowanceVisible = false },
            usageByPackage = allowanceUsage,
        )
    }

    val requestVpnConsent = rememberVpnConsentRequester(vpnRepository) { outcome ->
        if (outcome.isGranted) {
            scope.launch {
                update(settings.copy(networkBlockEnabled = true))
            }
        } else {
            showNotice(context.getString(R.string.def_vpn_denied))
        }
    }

    VpnConsentModal(
        visible = vpnConsentVisible,
        onCancel = { vpnConsentVisible = false },
        onConfirm = {
            vpnConsentVisible = false
            requestVpnConsent()
        },
    )

    PinRotationModal(
        visible = alwaysOnPinRotationVisible,
        pinType = PinType.DEFENSE,
        reuseKey = PinReuseTracker.ReuseTrackerKey.ALWAYSON,
        actionLabel = stringResource(R.string.def_rot_action),
        actionDescription = stringResource(R.string.def_rot_desc),
        reuseInfo = settingsViewModel.alwaysOnPinReuseInfo(),
        onKeepSame = settingsViewModel::keepAlwaysOnPin,
        onSaveNew = { newPin ->
            settingsViewModel.setPin(newPin)
            true
        },
        onComplete = { alwaysOnPinRotationVisible = false },
        onCancel = { alwaysOnPinRotationVisible = false },
    )

    if (schedulesVisible) {
        GreyoutScheduleModal(
            visible = true,
            windows = settings.recurringBlockSchedules,
            standaloneActive = blockActive,
            requireDefensePin = { title, description, action ->
                if (settings.pinProtectionEnabled) {
                    pinPrompt = PinAction(title, description, action, settingsViewModel::verifyPin)
                } else {
                    action()
                }
            },
            vpnRepository = vpnRepository,
            onNetworkProtectionRequired = {
                update(
                    settings.copy(
                        networkBlockEnabled = true,
                        vpnSelfHealEnabled = true,
                    ),
                )
            },
            onSave = { schedules ->
                settingsViewModel.setRecurringBlockSchedules(schedules)
                schedulesVisible = false
            },
            onClose = { schedulesVisible = false },
        )
    }

    if (nuclearVisible) {
        NuclearModeModal(
            visible = true,
            blockedPackages = (settings.standaloneBlockPackages + settings.alwaysBlockPackages).distinct(),
            onClose = { nuclearVisible = false },
        )
    }

    pinPrompt?.let { action ->
        PinPrompt(action = action, onClose = { pinPrompt = null })
    }
}

internal data class PinAction(
    val title: String,
    val description: String,
    val action: () -> Unit,
    val verify: (String) -> Boolean,
)

@Composable
internal fun PinPrompt(action: PinAction, onClose: () -> Unit) {
    var pin by remember { mutableStateOf("") }
    var invalid by remember { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = onClose,
        containerColor = DarkCard,
        titleContentColor = DarkTextPrimary,
        textContentColor = DarkTextSecondary,
        title = { Text(action.title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(action.description, fontSize = 13.scaledSp, color = DarkTextSecondary)
                OutlinedTextField(
                    value = pin,
                    onValueChange = { pin = it; invalid = false },
                    label = { Text(stringResource(R.string.def_pin_field)) },
                    isError = invalid,
                    modifier = Modifier.fillMaxWidth(),
                )
                if (invalid) Text(stringResource(R.string.def_pin_incorrect), color = MaterialTheme.colorScheme.error, fontSize = 12.scaledSp)
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (action.verify(pin)) {
                        onClose()
                        action.action()
                    } else {
                        invalid = true
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = BrandPrimary),
            ) { Text(stringResource(R.string.def_confirm), color = Color.White) }
        },
        dismissButton = {
            TextButton(onClick = onClose) { Text(stringResource(R.string.def_cancel), color = DarkTextSecondary) }
        },
    )
}

@Composable
private fun DefenseSection(title: String, content: @Composable () -> Unit) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
        Text(
            text = title,
            fontSize = 11.scaledSp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.8.scaledSp,
            color = DarkTextMuted,
            modifier = Modifier.padding(start = 2.dp),
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(DarkCard)
                .border(1.dp, DarkBorder, RoundedCornerShape(10.dp)),
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                content()
            }
        }
    }
}

@Composable
private fun SettingSwitch(
    label: String,
    description: String,
    checked: Boolean,
    onChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                fontSize = 15.scaledSp,
                fontWeight = FontWeight.Bold,
                color = DarkTextPrimary,
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = description,
                fontSize = 13.scaledSp,
                lineHeight = 18.scaledSp,
                color = DarkTextSecondary,
            )
        }
        FocusFlowSwitch(
            checked = checked,
            onCheckedChange = onChange,
        )
    }
}

@Composable
private fun SettingButton(
    label: String,
    description: String,
    onClick: () -> Unit,
    icon: ImageVector = Icons.Outlined.Shield,
    enabled: Boolean = true,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = BrandPrimary,
            modifier = Modifier.size(20.dp),
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                fontSize = 15.scaledSp,
                fontWeight = FontWeight.Bold,
                color = DarkTextPrimary,
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = description,
                fontSize = 13.scaledSp,
                lineHeight = 18.scaledSp,
                color = DarkTextSecondary,
            )
        }
        Icon(
            imageVector = Icons.Outlined.KeyboardArrowRight,
            contentDescription = stringResource(R.string.def_open),
            tint = DarkTextMuted,
                modifier = Modifier.size(16.dp),
        )
    }
}
