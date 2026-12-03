package com.tbtechs.focusflow.ui.defense

import com.tbtechs.focusflow.R
import androidx.compose.ui.res.stringResource
import androidx.compose.foundation.background
import com.tbtechs.focusflow.ui.stats.statsDuration
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Block
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.tbtechs.focusflow.data.model.DailyAllowanceEntry
import com.tbtechs.focusflow.data.model.StandaloneBlockAndAllowanceConfig
import com.tbtechs.focusflow.domain.FocusPinManager
import com.tbtechs.focusflow.ui.SettingsViewModel
import com.tbtechs.focusflow.ui.home.FocusFlowInternalHeader
import com.tbtechs.focusflow.ui.home.FocusFlowPrimaryButton
import com.tbtechs.focusflow.ui.home.FocusFlowSecondaryButton
import com.tbtechs.focusflow.ui.theme.BrandPrimary
import com.tbtechs.focusflow.ui.theme.DarkBackground
import com.tbtechs.focusflow.ui.theme.DarkBorder
import com.tbtechs.focusflow.ui.theme.DarkCard
import com.tbtechs.focusflow.ui.theme.DarkSurfaceVariant
import com.tbtechs.focusflow.ui.theme.DarkTextMuted
import com.tbtechs.focusflow.ui.theme.DarkTextPrimary
import com.tbtechs.focusflow.ui.theme.DarkTextSecondary
import com.tbtechs.focusflow.ui.theme.scaledSp
import com.tbtechs.focusflow.ui.settings.dailyAllowanceEntriesFromJson
import kotlinx.coroutines.delay
import java.text.DateFormat

@Composable
fun StandaloneBlockSetupScreen(
    settingsViewModel: SettingsViewModel = viewModel(factory = SettingsViewModel.Factory),
    initialPackage: String? = null,
    onBack: () -> Unit = {},
) {
    val settings by settingsViewModel.settings.collectAsState()
    val context = LocalContext.current
    val focusPinManager = remember(context) { FocusPinManager(context) }
    var modalVisible by remember { mutableStateOf(false) }
    val initialBlockedPackages = remember(settings.standaloneBlockPackages, initialPackage) {
        if (initialPackage.isNullOrBlank() || initialPackage in settings.standaloneBlockPackages) {
            settings.standaloneBlockPackages
        } else {
            settings.standaloneBlockPackages + initialPackage
        }
    }
    LaunchedEffect(initialPackage) {
        if (!initialPackage.isNullOrBlank()) {
            modalVisible = true
        }
    }
    val active = settings.standaloneBlockActive &&
        settings.standaloneBlockUntilMs > System.currentTimeMillis() &&
        settings.standaloneBlockPackages.isNotEmpty()
    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }

    LaunchedEffect(active, settings.standaloneBlockUntilMs) {
        while (active) {
            nowMs = System.currentTimeMillis()
            delay(1_000L)
        }
    }
    val remainingMs = (settings.standaloneBlockUntilMs - nowMs).coerceAtLeast(0L)
    val remainingMinutes = (remainingMs / 60_000L).coerceAtLeast(0L)

    Scaffold(
        containerColor = DarkBackground,
        topBar = {
            FocusFlowInternalHeader(
                title = stringResource(R.string.sbs_title),
                onBack = onBack,
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Hero Status Card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(DarkCard)
                    .border(
                        1.dp,
                        if (active) Color(0xFFEF4444).copy(alpha = 0.45f) else DarkBorder,
                        RoundedCornerShape(16.dp),
                    )
                    .padding(12.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    if (active) Color(0xFFEF4444).copy(alpha = 0.15f)
                                    else BrandPrimary.copy(alpha = 0.15f),
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                if (active) Icons.Outlined.Lock else Icons.Outlined.Block,
                                contentDescription = null,
                                tint = if (active) Color(0xFFEF4444) else BrandPrimary,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(
                                            if (active) Color(0xFFEF4444).copy(alpha = 0.15f)
                                            else BrandPrimary.copy(alpha = 0.15f),
                                        )
                                        .padding(horizontal = 8.dp, vertical = 2.dp),
                                ) {
                                    Text(
                                        text = stringResource(if (active) R.string.sbs_badge_active else R.string.sbs_badge_idle),
                                        fontSize = 10.scaledSp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (active) Color(0xFFEF4444) else BrandPrimary,
                                        letterSpacing = 0.8.scaledSp,
                                    )
                                }
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = stringResource(if (active) R.string.sbs_headline_active else R.string.sbs_headline_idle),
                                fontSize = 15.scaledSp,
                                fontWeight = FontWeight.Bold,
                                color = DarkTextPrimary,
                            )
                        }
                    }

                    if (active) {
                        // Digital countdown timer display
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(DarkSurfaceVariant)
                                .padding(12.dp),
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    stringResource(R.string.sbs_time_remaining),
                                    fontSize = 11.scaledSp,
                                    fontWeight = FontWeight.Bold,
                                    color = DarkTextMuted,
                                    letterSpacing = 0.8.scaledSp,
                                )
                                Text(
                                    text = statsDuration(remainingMinutes.toInt()),
                                    fontSize = 28.scaledSp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFEF4444),
                                )
                                Text(
                                    text = stringResource(
                                        if (settings.standaloneBlockPackages.size == 1) R.string.sbs_apps_until_one else R.string.sbs_apps_until_many,
                                        settings.standaloneBlockPackages.size,
                                        DateFormat.getTimeInstance(DateFormat.SHORT).format(settings.standaloneBlockUntilMs),
                                    ),
                                    fontSize = 13.scaledSp,
                                    color = DarkTextSecondary,
                                )
                            }
                        }

                        // Quick extension chips
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                stringResource(R.string.sbs_quick_extend),
                                fontSize = 11.scaledSp,
                                fontWeight = FontWeight.Bold,
                                color = DarkTextMuted,
                                letterSpacing = 0.8.scaledSp,
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                listOf(30L, 60L, 120L).forEach { mins ->
                                    val label = if (mins >= 60) stringResource(R.string.sb_add_hr, (mins / 60).toInt()) else stringResource(R.string.sb_add_min, mins.toInt())
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(DarkSurfaceVariant)
                                            .border(1.dp, DarkBorder, RoundedCornerShape(8.dp))
                                            .clickable {
                                                settingsViewModel.setStandaloneBlockAndAllowance(
                                                    StandaloneBlockAndAllowanceConfig(
                                                        standaloneBlockActive = true,
                                                        standaloneBlockPackages = settings.standaloneBlockPackages,
                                                        standaloneBlockUntilMs = settings.standaloneBlockUntilMs + (mins * 60_000L),
                                                        allowanceEntries = dailyAllowanceEntriesFromJson(settings.dailyAllowanceConfigJson),
                                                        standaloneBlockVpnPackages = settings.standaloneBlockVpnPackages,
                                                        pinHash = null,
                                                    ),
                                                )
                                            }
                                .padding(vertical = 8.dp),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(
                                            text = label,
                                            fontSize = 13.scaledSp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = BrandPrimary,
                                        )
                                    }
                                }
                            }
                        }
                    } else {
                        Text(
                            text = stringResource(R.string.sbs_intro),
                            fontSize = 13.scaledSp,
                            color = DarkTextSecondary,
                            lineHeight = 18.scaledSp,
                        )

                        // Feature Highlights
                        Column(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(DarkSurfaceVariant.copy(alpha = 0.5f))
                                .padding(12.dp),
                        ) {
                            Text(stringResource(R.string.sbs_bullet_1), fontSize = 12.scaledSp, color = DarkTextSecondary)
                            Text(stringResource(R.string.sbs_bullet_2), fontSize = 12.scaledSp, color = DarkTextSecondary)
                            Text(stringResource(R.string.sbs_bullet_3), fontSize = 12.scaledSp, color = DarkTextSecondary)
                        }
                    }
                }
            }

            FocusFlowPrimaryButton(
                text = stringResource(if (active) R.string.sbs_manage else R.string.sbs_choose),
                onClick = { modalVisible = true },
                modifier = Modifier.fillMaxWidth(),
                icon = Icons.Outlined.Block,
            )
            FocusFlowSecondaryButton(
                text = stringResource(R.string.sbs_return),
                onClick = onBack,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }

    StandaloneBlockModal(
        visible = modalVisible,
        blockedPackages = initialBlockedPackages,
        blockUntilMs = settings.standaloneBlockUntilMs,
        locked = active,
        dailyAllowanceEntries = dailyAllowanceEntriesFromJson(settings.dailyAllowanceConfigJson),
        vpnPackages = settings.standaloneBlockVpnPackages,
        presets = settings.launcherPresets.map { BlockPresetUi(it.id, it.name, it.packages) },
        onSave = { packages, untilMs, allowances, vpnPackages, pin ->
            settingsViewModel.setStandaloneBlockAndAllowance(
                StandaloneBlockAndAllowanceConfig(
                    standaloneBlockActive = packages.isNotEmpty() && untilMs != null,
                    standaloneBlockPackages = packages,
                    standaloneBlockUntilMs = untilMs ?: 0L,
                    allowanceEntries = allowances,
                    standaloneBlockVpnPackages = vpnPackages,
                    pinHash = pin,
                ),
            )
            modalVisible = false
        },
        onClose = { modalVisible = false },
        hintDismissed = settings.standaloneBlockHintDismissed,
        onDismissHint = {
            settingsViewModel.updateSettings(settings.copy(standaloneBlockHintDismissed = true))
        },
        verifyPin = settingsViewModel::verifyFocusPin,
        sessionPinSet = settingsViewModel.isFocusPinSet(),
        hashPin = focusPinManager::hash,
    )
}
