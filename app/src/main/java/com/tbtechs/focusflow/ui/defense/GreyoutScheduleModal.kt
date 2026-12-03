package com.tbtechs.focusflow.ui.defense

import com.tbtechs.focusflow.R
import androidx.compose.ui.res.stringResource
import android.content.Context
import android.net.VpnService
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
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.VpnKey
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import com.tbtechs.focusflow.ui.stats.statsLocale
import java.time.DayOfWeek
import java.time.format.TextStyle
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.tbtechs.focusflow.data.model.RecurringBlockSchedule
import com.tbtechs.focusflow.data.repository.InstalledAppInfo
import com.tbtechs.focusflow.data.repository.InstalledAppsRepository
import com.tbtechs.focusflow.ui.common.InstalledAppsLoadState
import com.tbtechs.focusflow.ui.common.rememberInstalledApps
import com.tbtechs.focusflow.ui.common.resolve
import com.tbtechs.focusflow.ui.launcher.AppIcon
import com.tbtechs.focusflow.data.repository.VpnRepository
import com.tbtechs.focusflow.ui.alwayson.VpnConsentModal
import com.tbtechs.focusflow.ui.alwayson.VpnConsentPolicy
import com.tbtechs.focusflow.ui.alwayson.rememberVpnConsentRequester
import com.tbtechs.focusflow.ui.theme.BrandPrimary
import com.tbtechs.focusflow.ui.theme.DarkBackground
import com.tbtechs.focusflow.ui.theme.DarkBorder
import com.tbtechs.focusflow.ui.theme.DarkCard
import com.tbtechs.focusflow.ui.theme.DarkSurfaceVariant
import com.tbtechs.focusflow.ui.theme.DarkTextMuted
import com.tbtechs.focusflow.ui.theme.DarkTextPrimary
import com.tbtechs.focusflow.ui.theme.DarkTextSecondary
import com.tbtechs.focusflow.ui.theme.LocalFocusFlowDimensions
import com.tbtechs.focusflow.ui.theme.scaledSp
import com.tbtechs.focusflow.ui.common.FocusFlowSwitch
import kotlinx.coroutines.launch

/**
 * Block schedules modal and editor.
 *
 * Implements screenshots 3e_8 and 3e_9.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GreyoutScheduleModal(
    visible: Boolean,
    windows: List<RecurringBlockSchedule>,
    standaloneActive: Boolean,
    requireDefensePin: ((String, String, () -> Unit) -> Unit)? = null,
    vpnRepository: VpnRepository? = null,
    onNetworkProtectionRequired: () -> Unit = {},
    onSave: (List<RecurringBlockSchedule>) -> Unit,
    onClose: () -> Unit,
) {
    if (!visible) return
    val dimensions = LocalFocusFlowDimensions.current
    val context = LocalContext.current
    var localWindows by remember(visible, windows) { mutableStateOf(windows) }
    var editing by remember { mutableStateOf<ScheduleDraft?>(null) }
    var confirmDelete by remember { mutableStateOf<Int?>(null) }
    var pinPrompt by remember { mutableStateOf<PendingScheduleAction?>(null) }
    val installedAppsState = rememberInstalledApps(
        remember(context) { InstalledAppsRepository(context) },
    )
    val apps = installedAppsState.apps
    val appInfoByPackage = remember(
        installedAppsState.apps,
        installedAppsState.loading,
        installedAppsState.error,
        localWindows,
    ) {
        val resolved = installedAppsState.apps.associateBy { it.packageName }.toMutableMap()
        localWindows.flatMap { it.packages }.distinct().forEach { packageName ->
            installedAppsState.resolve(packageName)?.let { resolved[packageName] = it }
        }
        resolved
    }
    Dialog(
        onDismissRequest = onClose,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false,
        ),
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = DarkBackground,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .imePadding()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(dimensions.sectionSpacing),
            ) {
                // Header matching 3e_8
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    TextButton(onClick = onClose) {
                        Text(stringResource(R.string.def_cancel), color = DarkTextSecondary, fontSize = 14.scaledSp)
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            Icons.Outlined.CalendarMonth,
                            contentDescription = null,
                            tint = BrandPrimary,
                            modifier = Modifier.size(20.dp),
                        )
                        Text(
                            text = stringResource(R.string.sch_title),
                            fontSize = 17.scaledSp,
                            fontWeight = FontWeight.Bold,
                            color = DarkTextPrimary,
                        )
                    }
                    TextButton(onClick = { onSave(localWindows); onClose() }) {
                        Text(
                            text = stringResource(R.string.kw_save),
                            color = BrandPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.scaledSp,
                        )
                    }
                }

                // Info Card
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(DarkSurfaceVariant)
                        .border(1.dp, DarkBorder, RoundedCornerShape(16.dp))
                        .padding(14.dp),
                ) {
                    Text(
                        text = stringResource(R.string.sch_intro),
                        fontSize = 12.scaledSp,
                        lineHeight = 16.scaledSp,
                        color = DarkTextSecondary,
                    )
                }

                if (localWindows.isEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .padding(vertical = 28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                                .background(DarkSurfaceVariant),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                Icons.Outlined.CalendarMonth,
                                contentDescription = null,
                                tint = DarkTextMuted,
                                modifier = Modifier.size(28.dp),
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = stringResource(R.string.sch_empty_title),
                            fontSize = 15.scaledSp,
                            fontWeight = FontWeight.SemiBold,
                            color = DarkTextPrimary,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = stringResource(R.string.sch_empty_body),
                            fontSize = 12.scaledSp,
                            color = DarkTextMuted,
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        itemsIndexed(localWindows) { index, schedule ->
                            ScheduleCard(
                                schedule = schedule,
                                appInfoByPackage = appInfoByPackage,
                                loading = installedAppsState.loading,
                                onEdit = {
                                    val action = { editing = ScheduleDraft.from(schedule, index) }
                                    if (requireDefensePin != null) {
                                        requireDefensePin(context.getString(R.string.sch_edit_pin_title), context.getString(R.string.sch_edit_pin_desc), action)
                                    } else action()
                                },
                                onDelete = {
                                    if (standaloneActive) {
                                        pinPrompt = PendingScheduleAction(context.getString(R.string.sch_cant_delete))
                                    } else {
                                        val action = { confirmDelete = index }
                                        if (requireDefensePin != null) {
                                            requireDefensePin(context.getString(R.string.sch_delete_pin_title), context.getString(R.string.sch_delete_pin_desc), action)
                                        } else action()
                                    }
                                },
                            )
                        }
                    }
                }

                // Add Batch / Window button
                OutlinedButton(
                    onClick = { editing = ScheduleDraft.empty() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp),
                    shape = RoundedCornerShape(14.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, BrandPrimary),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = BrandPrimary),
                ) {
                    Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.sch_add_window), fontSize = 14.scaledSp, fontWeight = FontWeight.SemiBold)
                }

                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }

    editing?.let { draft ->
        ScheduleEditor(
            context = context,
            draft = draft,
            catalogState = installedAppsState,
            requireDefensePin = requireDefensePin,
            vpnRepository = vpnRepository,
            onNetworkProtectionRequired = onNetworkProtectionRequired,
            onBack = { editing = null },
            onCommit = { committed ->
                localWindows = if (committed.index == null) {
                    localWindows + committed.toSchedule()
                } else {
                    localWindows.mapIndexed { index, old ->
                        if (index == committed.index) committed.toSchedule() else old
                    }
                }
                editing = null
            },
        )
    }

    confirmDelete?.let { index ->
        AlertDialog(
            onDismissRequest = { confirmDelete = null },
            shape = RoundedCornerShape(24.dp),
            containerColor = DarkCard,
            titleContentColor = DarkTextPrimary,
            textContentColor = DarkTextSecondary,
            title = { Text(stringResource(R.string.sch_remove_title), fontWeight = FontWeight.Bold) },
            text = { Text(stringResource(R.string.sch_remove_body), fontSize = 13.scaledSp, lineHeight = 18.scaledSp) },
            confirmButton = {
                Button(
                    onClick = {
                        localWindows = localWindows.filterIndexed { itemIndex, _ -> itemIndex != index }
                        confirmDelete = null
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444)),
                    modifier = Modifier.defaultMinSize(minHeight = 44.dp),
                ) {
                    Text(stringResource(R.string.def_remove), color = Color.White, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { confirmDelete = null },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.defaultMinSize(minHeight = 44.dp),
                ) {
                    Text(stringResource(R.string.def_cancel), color = DarkTextSecondary)
                }
            },
        )
    }

    pinPrompt?.let {
        AlertDialog(
            onDismissRequest = { pinPrompt = null },
            shape = RoundedCornerShape(24.dp),
            containerColor = DarkCard,
            titleContentColor = DarkTextPrimary,
            textContentColor = DarkTextSecondary,
            title = { Text(stringResource(R.string.sch_block_active_title), fontWeight = FontWeight.Bold) },
            text = { Text(it.message, fontSize = 13.scaledSp, lineHeight = 18.scaledSp) },
            confirmButton = {
                Button(
                    onClick = { pinPrompt = null },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BrandPrimary),
                    modifier = Modifier.defaultMinSize(minHeight = 44.dp),
                ) {
                    Text(stringResource(R.string.def_ok), color = Color.White, fontWeight = FontWeight.SemiBold)
                }
            },
        )
    }
}

@Composable
private fun ScheduleCard(
    schedule: RecurringBlockSchedule,
    appInfoByPackage: Map<String, InstalledAppInfo>,
    loading: Boolean,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(DarkCard)
            .border(1.dp, DarkBorder, RoundedCornerShape(16.dp))
            .padding(14.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            val firstPackage = schedule.packages.firstOrNull()
            val firstApp = firstPackage?.let(appInfoByPackage::get)
            if (firstPackage != null) {
                AppIcon(firstApp?.icon, size = 30.dp)
            }
            Column(modifier = Modifier.weight(1f)) {
                val appLabel = when {
                    firstPackage == null -> stringResource(R.string.sch_no_app)
                    firstApp != null -> firstApp.appName
                    loading -> stringResource(R.string.sch_loading_app)
                    else -> stringResource(R.string.sch_app_unavailable)
                }
                Text(
                    text = if (schedule.packages.size > 1) stringResource(R.string.sch_app_plus_more, appLabel, schedule.packages.size - 1) else appLabel,
                    fontSize = 15.scaledSp,
                    fontWeight = FontWeight.SemiBold,
                    color = DarkTextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (firstPackage != null && (firstApp == null || !firstApp.isInstalled)) {
                    Text(
                        text = firstPackage,
                        fontSize = 10.scaledSp,
                        color = DarkTextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        Icons.Outlined.AccessTime,
                        contentDescription = null,
                        tint = BrandPrimary,
                        modifier = Modifier.size(14.dp),
                    )
                    Text(
                        text = "${schedule.startHour.toString().padStart(2, '0')}:${schedule.startMinute.toString().padStart(2, '0')} – " +
                            "${schedule.endHour.toString().padStart(2, '0')}:${schedule.endMinute.toString().padStart(2, '0')}",
                        fontSize = 13.scaledSp,
                        fontWeight = FontWeight.Bold,
                        color = DarkTextPrimary,
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = schedule.daysOfWeek.toScheduleDayLabel(),
                        fontSize = 12.scaledSp,
                        color = DarkTextSecondary,
                    )
                    if (schedule.vpnEnabled) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color(0xFF064E3B))
                                .padding(horizontal = 6.dp, vertical = 2.dp),
                        ) {
                            Text("VPN", color = Color(0xFF34D399), fontSize = 10.scaledSp, fontWeight = FontWeight.Bold)
                        }
                    }
                    if (!schedule.enabled) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(DarkSurfaceVariant)
                                .padding(horizontal = 6.dp, vertical = 2.dp),
                        ) {
                            Text(stringResource(R.string.sch_badge_disabled), color = DarkTextMuted, fontSize = 10.scaledSp)
                        }
                    }
                }
            }

            IconButton(onClick = onEdit) {
                Icon(Icons.Outlined.Edit, contentDescription = stringResource(R.string.sch_edit_cd), tint = DarkTextSecondary, modifier = Modifier.size(18.dp))
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Outlined.Delete, contentDescription = stringResource(R.string.sch_delete_cd), tint = Color(0xFFEF4444), modifier = Modifier.size(18.dp))
            }
        }
    }
}

private data class PendingScheduleAction(val message: String)

private data class ScheduleDraft(
    val index: Int?,
    val packages: List<String>,
    val appNames: List<String>,
    val query: String,
    val startHour: Int,
    val startMinute: Int,
    val endHour: Int,
    val endMinute: Int,
    val days: List<Int>,
    val enabled: Boolean,
    val vpnEnabled: Boolean,
    val originalDurationMinutes: Int?,
    val id: String = "",
) {
    companion object {
        fun empty() = ScheduleDraft(
            null,
            emptyList(),
            emptyList(),
            "",
            9,
            0,
            18,
            0,
            listOf(1, 2, 3, 4, 5),
            true,
            false,
            null,
        )
        fun from(schedule: RecurringBlockSchedule, index: Int) = ScheduleDraft(
            index,
            schedule.packages,
            schedule.packages,
            "",
            schedule.startHour,
            schedule.startMinute,
            schedule.endHour,
            schedule.endMinute,
            schedule.daysOfWeek,
            schedule.enabled,
            schedule.vpnEnabled,
            schedule.durationMinutes(),
            schedule.id,
        )
    }

    fun toSchedule() = RecurringBlockSchedule(
        id = id.ifBlank { "schedule-${System.currentTimeMillis()}" },
        packages = packages,
        startHour = startHour.coerceIn(0, 23),
        startMinute = startMinute.coerceIn(0, 59),
        endHour = endHour.coerceIn(0, 23),
        endMinute = endMinute.coerceIn(0, 59),
        daysOfWeek = days.sorted(),
        enabled = enabled,
        vpnEnabled = vpnEnabled,
        vpnPackages = if (vpnEnabled) packages else emptyList(),
    )

    fun durationMinutes(): Int {
        val start = startHour.coerceIn(0, 23) * 60 + startMinute.coerceIn(0, 59)
        val end = endHour.coerceIn(0, 23) * 60 + endMinute.coerceIn(0, 59)
        return if (end > start) end - start else 24 * 60 - start + end
    }
}

/**
 * Full-fidelity schedule editor matching screenshot 3e_9.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun ScheduleEditor(
    context: Context,
    draft: ScheduleDraft,
    catalogState: InstalledAppsLoadState,
    requireDefensePin: ((String, String, () -> Unit) -> Unit)?,
    vpnRepository: VpnRepository?,
    onNetworkProtectionRequired: () -> Unit,
    onBack: () -> Unit,
    onCommit: (ScheduleDraft) -> Unit,
) {
    val dimensions = LocalFocusFlowDimensions.current
    var current by remember(draft) { mutableStateOf(draft) }
    val apps = catalogState.apps
    var search by remember { mutableStateOf("") }
    var validationError by remember(draft) { mutableStateOf<String?>(null) }
    var vpnConsentVisible by remember { mutableStateOf(false) }
    val scope = androidx.compose.runtime.rememberCoroutineScope()
    LaunchedEffect(catalogState.apps, catalogState.loading, catalogState.error) {
        if (!catalogState.loading) {
            current = current.copy(
                appNames = current.packages.map { packageName ->
                    catalogState.resolve(packageName)?.appName
                        ?: context.getString(R.string.sch_app_unavailable)
                },
            )
        }
    }
    val results = apps.filter {
        search.isNotBlank() &&
            (it.appName.contains(search, true) || it.packageName.contains(search, true)) &&
            it.packageName !in current.packages
    }.take(6)

    Dialog(
        onDismissRequest = onBack,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false,
        ),
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = DarkBackground,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .imePadding()
                    .padding(horizontal = dimensions.modalPadding, vertical = 16.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(dimensions.sectionSpacing),
            ) {
                // Header matching 3e_9
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    TextButton(onClick = onBack) {
                        Icon(Icons.Outlined.ArrowBack, contentDescription = null, tint = DarkTextSecondary, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(stringResource(R.string.sch_back), color = DarkTextSecondary)
                    }
                    Text(
                        text = stringResource(if (current.index == null) R.string.sch_add_window else R.string.sch_edit_title),
                        fontSize = 17.scaledSp,
                        fontWeight = FontWeight.Bold,
                        color = DarkTextPrimary,
                    )
                    Spacer(modifier = Modifier.width(48.dp))
                }

            // Target Apps section
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    stringResource(R.string.sch_target_apps),
                    fontSize = 12.scaledSp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.scaledSp,
                    color = DarkTextSecondary,
                )

                // Search Box
                OutlinedTextField(
                    value = search,
                    onValueChange = { search = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text(stringResource(R.string.sch_search_apps), color = DarkTextMuted, fontSize = 13.scaledSp) },
                    leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null, tint = DarkTextSecondary, modifier = Modifier.size(18.dp)) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = DarkSurfaceVariant,
                        unfocusedContainerColor = DarkSurfaceVariant,
                        focusedBorderColor = BrandPrimary,
                        unfocusedBorderColor = DarkBorder,
                        focusedTextColor = DarkTextPrimary,
                        unfocusedTextColor = DarkTextPrimary,
                    ),
                )

                // Search Results
                if (results.isNotEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(DarkSurfaceVariant)
                            .border(1.dp, DarkBorder, RoundedCornerShape(14.dp)),
                    ) {
                        results.forEach { app ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        current = current.copy(
                                            packages = current.packages + app.packageName,
                                            appNames = current.appNames + app.appName,
                                        )
                                        search = ""
                                    }
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                AppIcon(app.icon, size = 28.dp)
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(app.appName, fontSize = 13.scaledSp, fontWeight = FontWeight.SemiBold, color = DarkTextPrimary)
                                    Text(app.packageName, fontSize = 11.scaledSp, color = DarkTextSecondary)
                                }
                                Icon(Icons.Outlined.Add, contentDescription = null, tint = BrandPrimary, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }

                // Selected Apps Chips
                if (current.packages.isNotEmpty()) {
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        current.packages.forEachIndexed { index, pkg ->
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(DarkSurfaceVariant)
                                    .border(1.dp, DarkBorder, RoundedCornerShape(12.dp))
                                    .clickable {
                                        val remove = {
                                            current = current.copy(
                                                packages = current.packages.filterIndexed { packageIndex, _ -> packageIndex != index },
                                                appNames = current.appNames.filterIndexed { packageIndex, _ -> packageIndex != index },
                                            )
                                        }
                                        if (requireDefensePin != null) {
                                            requireDefensePin(
                                                context.getString(R.string.sch_remove_app_pin_title),
                                                context.getString(R.string.sch_remove_app_pin_desc),
                                                remove,
                                            )
                                        } else {
                                            remove()
                                        }
                                    }
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    val appInfo = catalogState.resolve(pkg)
                                    AppIcon(appInfo?.icon, size = 18.dp)
                                    Text(
                                        text = current.appNames.getOrNull(index)
                                            ?.takeIf { it != pkg }
                                            ?: appInfo?.appName
                                            ?: if (catalogState.loading) {
                                                stringResource(R.string.sch_loading_app)
                                            } else {
                                                stringResource(R.string.sch_app_unavailable)
                                            },
                                        fontSize = 12.scaledSp,
                                        color = DarkTextPrimary,
                                    )
                                    if (appInfo == null || !appInfo.isInstalled) {
                                        Text(
                                            pkg,
                                            fontSize = 9.scaledSp,
                                            color = DarkTextSecondary,
                                        )
                                    }
                                    Icon(
                                        Icons.Outlined.Clear,
                                        contentDescription = stringResource(R.string.def_remove),
                                        tint = DarkTextSecondary,
                                        modifier = Modifier.size(14.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Time Settings
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    stringResource(R.string.sch_time_window),
                    fontSize = 12.scaledSp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.scaledSp,
                    color = DarkTextSecondary,
                )
                TimeStepperRow(
                    label = stringResource(R.string.sch_start_time),
                    hour = current.startHour,
                    minute = current.startMinute,
                    onHourChange = { current = current.copy(startHour = it) },
                    onMinuteChange = { current = current.copy(startMinute = it) },
                )
                TimeStepperRow(
                    label = stringResource(R.string.sch_end_time),
                    hour = current.endHour,
                    minute = current.endMinute,
                    onHourChange = { current = current.copy(endHour = it) },
                    onMinuteChange = { current = current.copy(endMinute = it) },
                )
            }

            // Active Days
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    stringResource(R.string.sch_active_days),
                    fontSize = 12.scaledSp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.scaledSp,
                    color = DarkTextSecondary,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    val dayLocale = statsLocale()
                    val dayNames = remember(dayLocale) {
                        (0..6).map { DayOfWeek.of(if (it == 0) 7 else it).getDisplayName(TextStyle.NARROW, dayLocale) }
                    }
                    dayNames.forEachIndexed { index, day ->
                        val isSelected = index in current.days
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isSelected) BrandPrimary else DarkSurfaceVariant)
                                .border(1.dp, if (isSelected) BrandPrimary else DarkBorder, RoundedCornerShape(12.dp))
                                .clickable {
                                    current = current.copy(
                                        days = if (isSelected) current.days - index else current.days + index,
                                    )
                                },
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = day,
                                fontSize = 14.scaledSp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) Color.White else DarkTextSecondary,
                            )
                        }
                    }
                }
            }

            // Toggles
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(DarkSurfaceVariant)
                    .border(1.dp, DarkBorder, RoundedCornerShape(16.dp))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(stringResource(R.string.sch_enabled), fontSize = 14.scaledSp, fontWeight = FontWeight.SemiBold, color = DarkTextPrimary)
                        Text(stringResource(R.string.sch_enabled_desc), fontSize = 12.scaledSp, color = DarkTextSecondary)
                    }
                    FocusFlowSwitch(
                        checked = current.enabled,
                        onCheckedChange = { enabled ->
                            if (current.enabled != enabled && requireDefensePin != null) {
                                requireDefensePin(
                                    context.getString(R.string.sch_enabled_pin_title),
                                    context.getString(R.string.sch_enabled_pin_desc),
                                ) {
                                    current = current.copy(enabled = enabled)
                                }
                            } else {
                                current = current.copy(enabled = enabled)
                            }
                        },
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Outlined.VpnKey, contentDescription = null, tint = BrandPrimary, modifier = Modifier.size(16.dp))
                            Text(stringResource(R.string.sch_vpn_title), fontSize = 14.scaledSp, fontWeight = FontWeight.SemiBold, color = DarkTextPrimary)
                        }
                        Text(stringResource(R.string.sch_vpn_desc), fontSize = 12.scaledSp, color = DarkTextSecondary)
                    }
                    FocusFlowSwitch(
                        checked = current.vpnEnabled,
                        onCheckedChange = { enabled ->
                            if (!enabled) {
                                val disable = {
                                    current = current.copy(vpnEnabled = false)
                                }
                                if (requireDefensePin != null) {
                                    requireDefensePin(
                                        context.getString(R.string.def_vpn_pin_title),
                                        context.getString(R.string.sch_vpn_pin_desc),
                                        disable,
                                    )
                                } else {
                                    disable()
                                }
                            } else {
                                scope.launch {
                                    val permissionGranted = VpnConsentPolicy.permissionGranted(
                                        repositoryPermission = vpnRepository?.isVpnPermissionGranted(),
                                        platformPermissionCheck = {
                                            VpnService.prepare(context) == null
                                        },
                                    )
                                    if (!permissionGranted) {
                                        vpnConsentVisible = true
                                    } else {
                                        current = current.copy(vpnEnabled = true)
                                        onNetworkProtectionRequired()
                                    }
                                }
                            }
                        },
                    )
                }
            }

            // Summary Preview
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(DarkSurfaceVariant.copy(alpha = 0.5f))
                    .border(1.dp, DarkBorder, RoundedCornerShape(14.dp))
                    .padding(12.dp),
            ) {
                Text(
                    text = stringResource(
                        if (current.packages.size == 1) R.string.sch_summary_one else R.string.sch_summary_many,
                        current.packages.size,
                        clock24(current.startHour, current.startMinute),
                        clock24(current.endHour, current.endMinute),
                        current.days.toScheduleDayLabel(),
                    ),
                    fontSize = 12.scaledSp,
                    color = DarkTextSecondary,
                )
            }

            validationError?.let {
                Text(it, color = Color(0xFFEF4444), fontSize = 12.scaledSp)
            }

            // Commit Button
            Button(
                onClick = {
                    if (current.packages.isEmpty()) {
                        validationError = context.getString(R.string.sch_err_no_app)
                    } else if (current.days.isEmpty()) {
                        validationError = context.getString(R.string.sch_err_no_day)
                    } else {
                        validationError = null
                        val commit = { onCommit(current) }
                        val originalDurationMinutes = current.originalDurationMinutes
                        if (
                            originalDurationMinutes != null &&
                            current.durationMinutes() < originalDurationMinutes &&
                            requireDefensePin != null
                        ) {
                            requireDefensePin(
                                context.getString(R.string.sch_shorten_pin_title),
                                context.getString(R.string.sch_shorten_pin_desc),
                                commit,
                            )
                        } else {
                            commit()
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 50.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = BrandPrimary),
            ) {
                Text(
                    text = stringResource(if (current.index == null) R.string.sch_commit_add else R.string.sch_commit_update),
                    fontSize = 15.scaledSp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                )
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

    val requestVpnConsent = rememberVpnConsentRequester(vpnRepository) { outcome ->
        if (outcome.isGranted) {
            current = current.copy(vpnEnabled = true)
            onNetworkProtectionRequired()
        } else {
            validationError = context.getString(R.string.sch_vpn_denied)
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

}

@Composable
private fun TimeStepperRow(
    label: String,
    hour: Int,
    minute: Int,
    onHourChange: (Int) -> Unit,
    onMinuteChange: (Int) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(DarkSurfaceVariant)
            .border(1.dp, DarkBorder, RoundedCornerShape(14.dp))
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, modifier = Modifier.weight(1f), fontSize = 13.scaledSp, color = DarkTextPrimary)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            // Hours
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(DarkCard)
                    .clickable { onHourChange((hour + 23) % 24) },
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Outlined.Remove, contentDescription = null, tint = DarkTextPrimary, modifier = Modifier.size(14.dp))
            }
            Text(
                text = hour.toString().padStart(2, '0'),
                fontSize = 15.scaledSp,
                fontWeight = FontWeight.Bold,
                color = DarkTextPrimary,
            )
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(DarkCard)
                    .clickable { onHourChange((hour + 1) % 24) },
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Outlined.Add, contentDescription = null, tint = DarkTextPrimary, modifier = Modifier.size(14.dp))
            }

            Text(":", fontSize = 15.scaledSp, fontWeight = FontWeight.Bold, color = DarkTextSecondary)

            // Minutes
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(DarkCard)
                    .clickable { onMinuteChange((minute + 55) % 60) },
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Outlined.Remove, contentDescription = null, tint = DarkTextPrimary, modifier = Modifier.size(14.dp))
            }
            Text(
                text = minute.toString().padStart(2, '0'),
                fontSize = 15.scaledSp,
                fontWeight = FontWeight.Bold,
                color = DarkTextPrimary,
            )
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(DarkCard)
                    .clickable { onMinuteChange((minute + 5) % 60) },
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Outlined.Add, contentDescription = null, tint = DarkTextPrimary, modifier = Modifier.size(14.dp))
            }
        }
    }
}

private fun RecurringBlockSchedule.durationMinutes(): Int {
    val start = startHour.coerceIn(0, 23) * 60 + startMinute.coerceIn(0, 59)
    val end = endHour.coerceIn(0, 23) * 60 + endMinute.coerceIn(0, 59)
    return if (end > start) end - start else 24 * 60 - start + end
}

private fun clock24(hour: Int, minute: Int): String =
    "${hour.toString().padStart(2, '0')}:${minute.toString().padStart(2, '0')}"

/** Day numbers are 0 = Sunday … 6 = Saturday, as stored. */
@Composable
private fun List<Int>.toScheduleDayLabel(): String {
    if (size == 7) return stringResource(R.string.sch_every_day)
    if (this == listOf(1, 2, 3, 4, 5)) return stringResource(R.string.sch_weekdays)
    if (this == listOf(0, 6)) return stringResource(R.string.sch_weekends)
    val locale = statsLocale()
    val names = (0..6).map { DayOfWeek.of(if (it == 0) 7 else it).getDisplayName(TextStyle.SHORT, locale) }
    return sorted().mapNotNull { names.getOrNull(it) }.joinToString(", ").ifBlank { stringResource(R.string.sch_no_days) }
}
