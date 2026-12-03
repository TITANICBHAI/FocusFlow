package com.tbtechs.focusflow.ui.launcher

import com.tbtechs.focusflow.R
import androidx.compose.ui.res.stringResource
import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.HelpOutline
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Nightlight
import androidx.compose.material.icons.outlined.OpenInNew
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tbtechs.focusflow.data.model.AppSettings
import com.tbtechs.focusflow.data.repository.SettingsRepository
import com.tbtechs.focusflow.enforcement.AppBlockerAccessibilityService
import com.tbtechs.focusflow.ui.theme.BrandPrimary
import com.tbtechs.focusflow.ui.theme.DarkBackground
import com.tbtechs.focusflow.ui.theme.DarkBorder
import com.tbtechs.focusflow.ui.theme.DarkCard
import com.tbtechs.focusflow.ui.theme.DarkSurfaceVariant
import com.tbtechs.focusflow.ui.theme.DarkTextMuted
import com.tbtechs.focusflow.ui.theme.DarkTextPrimary
import com.tbtechs.focusflow.ui.theme.DarkTextSecondary
import com.tbtechs.focusflow.ui.theme.StatusReady
import com.tbtechs.focusflow.ui.theme.StatusReadyText
import com.tbtechs.focusflow.ui.theme.StatusNotSetUp
import com.tbtechs.focusflow.ui.theme.StatusNotSetUpText
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuickBlockSheet(
    visible: Boolean,
    packageName: String,
    appName: String,
    settings: AppSettings,
    settingsRepository: SettingsRepository,
    onClose: () -> Unit,
    onOpenActive: () -> Unit,
    onOpenAlwaysOn: () -> Unit,
    onSettingsChanged: suspend () -> Unit = {},
) {
    if (!visible) return
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var customExpiry by remember { mutableStateOf<Long?>(null) }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var protectedWarning by remember { mutableStateOf(false) }
    val inAlwaysOnList = packageName in settings.alwaysBlockPackages
    // Listed apps are only enforced while the Always-On master toggle is on.
    val isAlwaysOn = inAlwaysOnList && settings.alwaysBlockEnabled
    val listedButToggleOff = inAlwaysOnList && !settings.alwaysBlockEnabled
    val isTemporarilyBlocked = settings.standaloneBlockActive &&
        packageName in settings.standaloneBlockPackages &&
        settings.standaloneBlockUntilMs > System.currentTimeMillis()

    fun applyTemporary(durationMs: Long) {
        if (isProtectedSystemApp(context, packageName)) {
            protectedWarning = true
            return
        }
        scope.launch {
            loading = true
            error = null
            try {
                val nowMs = System.currentTimeMillis()
                val requested = nowMs + durationMs.coerceAtLeast(1L)
                // The temporary block has ONE shared expiry. Keep other already-blocked
                // apps for their full time (never shorten), and drop stale expired ones.
                val live = settings.standaloneBlockActive && settings.standaloneBlockUntilMs > nowMs
                val until = if (live) maxOf(requested, settings.standaloneBlockUntilMs) else requested
                val pkgs = if (live) settings.standaloneBlockPackages + packageName else listOf(packageName)
                settingsRepository.setStandaloneBlock(
                    active = true,
                    packages = pkgs.distinct(),
                    untilMs = until,
                )
                runCatching { onSettingsChanged() }
                onClose()
            } catch (exception: Exception) {
                error = exception.message ?: context.getString(R.string.qb_err_start)
            } finally {
                loading = false
            }
        }
    }

    fun applyUntil(untilMs: Long) {
        applyTemporary(untilMs - System.currentTimeMillis())
    }

    ModalBottomSheet(
        onDismissRequest = onClose,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        containerColor = DarkBackground,
        dragHandle = {
            Box(
                modifier = Modifier
                    .width(42.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(DarkTextMuted),
            )
        },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(BrandPrimary.copy(alpha = 0.10f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        Icons.Outlined.Security,
                        contentDescription = null,
                        tint = BrandPrimary,
                        modifier = Modifier.size(24.dp),
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        stringResource(R.string.qb_title, appName),
                        maxLines = 1,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = DarkTextPrimary,
                    )
                    Text(
                        when {
                            isAlwaysOn && isTemporarilyBlocked ->
                                stringResource(R.string.qb_sub_both)
                            isAlwaysOn -> stringResource(R.string.qb_sub_always)
                            isTemporarilyBlocked ->
                                stringResource(R.string.qb_sub_until, formatExpiry(settings.standaloneBlockUntilMs))
                             else -> stringResource(R.string.qb_sub_choose)
                        },
                        fontSize = 12.sp,
                        lineHeight = 17.sp,
                        color = DarkTextSecondary,
                    )
                }
                IconButton(onClick = onClose) {
                    Icon(Icons.Outlined.Close, contentDescription = stringResource(R.string.ef_close), tint = DarkTextMuted)
                }
            }

            Text(
                stringResource(R.string.qb_temp_header),
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 0.8.sp,
                color = DarkTextSecondary,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                QuickBlockAction(
                    icon = Icons.Outlined.AccessTime,
                    label = stringResource(R.string.qb_1h),
                    onClick = { applyTemporary(60 * 60 * 1000L) },
                    enabled = !loading,
                    modifier = Modifier.weight(1f),
                )
                QuickBlockAction(
                    icon = Icons.Outlined.WbSunny,
                    label = stringResource(R.string.qb_tonight),
                    onClick = {
                        val now = LocalDateTime.now()
                        var tonight = LocalDateTime.of(now.toLocalDate(), LocalTime.of(20, 0))
                        // Already past 8 PM: block until midnight instead of a 1 ms no-op.
                        if (!tonight.isAfter(now)) tonight = now.toLocalDate().plusDays(1).atStartOfDay()
                        applyUntil(tonight.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli())
                    },
                    enabled = !loading,
                    modifier = Modifier.weight(1f),
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                QuickBlockAction(
                    icon = Icons.Outlined.Nightlight,
                    label = stringResource(R.string.qb_tomorrow),
                    onClick = {
                        val now = LocalDateTime.now()
                        val morning = profileWakeTime(settingsRepository)
                        // Before the morning cutoff (e.g. 1 AM) "morning" means today, not ~30 h away.
                        val day = if (now.toLocalTime().isBefore(morning)) now.toLocalDate()
                        else now.toLocalDate().plusDays(1)
                        val wakeUp = LocalDateTime.of(day, morning)
                        applyUntil(wakeUp.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli())
                    },
                    enabled = !loading,
                    modifier = Modifier.weight(1f),
                )
                QuickBlockAction(
                    icon = Icons.Outlined.CalendarMonth,
                    label = stringResource(if (customExpiry == null) R.string.qb_choose_time else R.string.qb_time_selected),
                    onClick = {
                        showCustomDateTimePicker(context) { until ->
                            if (until <= System.currentTimeMillis()) {
                                error = context.getString(R.string.qb_err_future)
                            } else {
                                customExpiry = until
                                applyUntil(until)
                            }
                        }
                    },
                    enabled = !loading,
                    modifier = Modifier.weight(1f),
                )
            }

            Text(
                stringResource(R.string.qb_always_header),
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 0.8.sp,
                color = DarkTextSecondary,
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                        if (isAlwaysOn) DarkSurfaceVariant
                        else StatusNotSetUp.copy(alpha = 0.10f),
                    )
                    .border(
                        1.dp,
                        if (isAlwaysOn) DarkBorder else StatusNotSetUp.copy(alpha = 0.35f),
                        RoundedCornerShape(10.dp),
                    )
                    .padding(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    if (isAlwaysOn) Icons.Outlined.CheckCircle else Icons.Outlined.Lock,
                    contentDescription = null,
                    tint = if (isAlwaysOn) StatusReady else StatusNotSetUp,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        when {
                            isAlwaysOn -> stringResource(R.string.qb_already)
                            listedButToggleOff -> stringResource(R.string.qb_listed_off)
                            else -> stringResource(R.string.qb_block_always)
                        },
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (isAlwaysOn) StatusReadyText else DarkTextPrimary,
                    )
                    Text(
                        if (listedButToggleOff) stringResource(R.string.qb_turn_on_hint)
                        else stringResource(R.string.qb_keep_hint),
                        fontSize = 11.sp,
                        lineHeight = 16.sp,
                        color = DarkTextSecondary,
                    )
                }
                if (!isAlwaysOn) {
                    TextButton(
                        onClick = {
                            if (isProtectedSystemApp(context, packageName)) {
                                protectedWarning = true
                            } else {
                                scope.launch {
                                    // Turns the master toggle on and keeps every app already
                                    // in the list (even ones kept while the toggle was off).
                                    settingsRepository.setAlwaysBlockActive(
                                        active = true,
                                        packages = (settings.alwaysBlockPackages + packageName).distinct(),
                                    )
                                    runCatching { onSettingsChanged() }
                                    onClose()
                                    onOpenAlwaysOn()
                                }
                            }
                        },
                        shape = RoundedCornerShape(14.dp),
                    ) {
                        Text(stringResource(if (listedButToggleOff) R.string.qb_turn_on else R.string.qb_block), color = StatusNotSetUpText, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(DarkSurfaceVariant)
                    .border(1.dp, DarkBorder, RoundedCornerShape(10.dp))
                    .padding(10.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            Icons.Outlined.HelpOutline,
                            contentDescription = null,
                            tint = BrandPrimary,
                            modifier = Modifier.size(19.dp),
                        )
                        Text(
                            stringResource(R.string.qb_remove_later),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = DarkTextPrimary,
                        )
                    }
                    Text(
                        when {
                             isTemporarilyBlocked && isAlwaysOn ->
                                stringResource(R.string.qb_rm_both)
                            isTemporarilyBlocked ->
                                stringResource(R.string.qb_rm_timed)
                            isAlwaysOn ->
                                stringResource(R.string.qb_rm_always)
                            else ->
                                stringResource(R.string.qb_rm_else)
                        },
                        fontSize = 12.sp,
                        lineHeight = 17.sp,
                        color = DarkTextSecondary,
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        if (isTemporarilyBlocked) {
                            TextButton(
                                onClick = {
                                    onClose()
                                    onOpenActive()
                                },
                                shape = RoundedCornerShape(8.dp),
                            ) {
                                Icon(
                                    Icons.Outlined.OpenInNew,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(stringResource(R.string.qb_open_active), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                        if (isAlwaysOn) {
                            TextButton(
                                onClick = {
                                    onClose()
                                    onOpenAlwaysOn()
                                },
                                shape = RoundedCornerShape(8.dp),
                            ) {
                                Icon(
                                    Icons.Outlined.OpenInNew,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(stringResource(R.string.qb_open_always), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            error?.let {
                Text(it, color = Color(0xFFF87171), fontSize = 13.sp)
            }

            if (loading) {
                Text(
                    stringResource(R.string.qb_updating),
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    fontSize = 12.sp,
                    color = BrandPrimary,
                )
            }
            Text(
                 stringResource(R.string.qb_footer),
                modifier = Modifier.fillMaxWidth(),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                fontSize = 11.sp,
                lineHeight = 17.sp,
                color = DarkTextSecondary,
            )
            Spacer(Modifier.height(8.dp))
        }
    }

    if (protectedWarning) ProtectedSystemAppDialog(onDismiss = { protectedWarning = false })
}

@Composable
private fun QuickBlockAction(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit,
    enabled: Boolean,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .height(54.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(DarkSurfaceVariant)
            .border(
                width = 1.dp,
                color = DarkBorder.copy(alpha = if (enabled) 1f else 0.5f),
                shape = RoundedCornerShape(10.dp),
            )
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 10.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(icon, contentDescription = null, tint = BrandPrimary, modifier = Modifier.size(20.dp))
            Text(
                label,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = DarkTextPrimary,
            )
        }
    }
}

@Composable
private fun ProtectedSystemAppDialog(onDismiss: () -> Unit) {
    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(24.dp),
        containerColor = DarkCard,
        titleContentColor = DarkTextPrimary,
        textContentColor = DarkTextSecondary,
        title = { Text(stringResource(R.string.qb_protected_title), fontWeight = FontWeight.Bold) },
        text = { Text(stringResource(R.string.qb_protected_msg)) },
        confirmButton = {
            androidx.compose.material3.Button(
                onClick = onDismiss,
                colors = androidx.compose.material3.ButtonDefaults.buttonColors(containerColor = BrandPrimary),
                shape = RoundedCornerShape(14.dp),
            ) {
                Text(stringResource(R.string.def_ok))
            }
        },
    )
}

/** Fallback "Tomorrow morning" time when no wake-up time is set in the profile. */
private val DEFAULT_MORNING: LocalTime = LocalTime.of(7, 0)

/** Wake-up time from Settings > Profile ("WHEN DO YOU USUALLY WAKE UP?"), else 7:00. */
private fun profileWakeTime(settingsRepository: SettingsRepository): LocalTime =
    runCatching {
        val json = settingsRepository.getString("user_profile") ?: return@runCatching null
        val raw = org.json.JSONObject(json).optString("wakeUpTime")
        if (raw.isBlank()) null else LocalTime.parse(raw)
    }.getOrNull() ?: DEFAULT_MORNING

private fun formatExpiry(untilMs: Long): String =
    java.text.DateFormat.getTimeInstance(java.text.DateFormat.SHORT).format(untilMs)

/**
 * Only truly critical packages are protected (launchers, dialer/telecom,
 * system UI, installer, own app) — the same list the enforcement service
 * ignores. Preinstalled-but-ordinary apps (YouTube, Chrome, Calendar, OEM
 * browsers, etc.) carry FLAG_SYSTEM on many OEM ROMs and MUST stay blockable.
 */
private fun isProtectedSystemApp(context: Context, packageName: String): Boolean =
    packageName.equals(context.packageName, ignoreCase = true) ||
        packageName.equals("android", ignoreCase = true) ||
        packageName.equals("com.android.systemui", ignoreCase = true) ||
        packageName.equals("com.google.android.gms", ignoreCase = true) ||
        packageName.equals("com.google.android.gsf", ignoreCase = true) ||
        packageName.contains("packageinstaller", ignoreCase = true) ||
        packageName.contains("permissioncontroller", ignoreCase = true) ||
        packageName.contains("launcher", ignoreCase = true) ||
        AppBlockerAccessibilityService.NEVER_BLOCK.any { it.equals(packageName, ignoreCase = true) }

private fun showCustomDateTimePicker(context: Context, onSelected: (Long) -> Unit) {
    val now = LocalDateTime.now()
    val dialog = DatePickerDialog(
        context,
        { _, year, month, day ->
            TimePickerDialog(
                context,
                { _, hour, minute ->
                    val selected = LocalDateTime.of(
                        LocalDate.of(year, month + 1, day),
                        LocalTime.of(hour, minute),
                    )
                    onSelected(selected.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli())
                },
                now.hour,
                now.minute,
                false,
            ).show()
        },
        now.year,
        now.monthValue - 1,
        now.dayOfMonth,
    )
    // Past days are greyed out and cannot be selected.
    dialog.datePicker.minDate = System.currentTimeMillis() - 1000L
    dialog.show()
}
