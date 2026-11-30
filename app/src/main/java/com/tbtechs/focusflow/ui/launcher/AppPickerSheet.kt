package com.tbtechs.focusflow.ui.launcher

import androidx.annotation.StringRes
import com.tbtechs.focusflow.R
import androidx.compose.ui.res.stringResource
import android.graphics.drawable.Drawable
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.BookmarkAdd
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.graphics.drawable.toBitmap
import com.tbtechs.focusflow.data.model.AllowedAppPreset
import com.tbtechs.focusflow.data.model.BLOCK_ALL_SENTINEL
import com.tbtechs.focusflow.data.repository.InstalledAppInfo
import com.tbtechs.focusflow.data.repository.InstalledAppsRepository
import com.tbtechs.focusflow.data.repository.missingInstalledAppInfo
import com.tbtechs.focusflow.ui.common.rememberInstalledApps
import com.tbtechs.focusflow.ui.theme.BrandPrimary
import com.tbtechs.focusflow.ui.theme.DarkBackground
import com.tbtechs.focusflow.ui.theme.DarkBorder
import com.tbtechs.focusflow.ui.theme.DarkCard
import com.tbtechs.focusflow.ui.theme.DarkSurfaceVariant
import com.tbtechs.focusflow.ui.theme.DarkTextMuted
import com.tbtechs.focusflow.ui.theme.DarkTextPrimary
import com.tbtechs.focusflow.ui.theme.DarkTextSecondary
import com.tbtechs.focusflow.ui.theme.scaledSp

private data class SensitiveApp(
    @StringRes val reason: Int,
    val category: String,
)

private val sensitiveApps = mapOf(
    "com.android.phone" to SensitiveApp(R.string.aps_r_phone, "System"),
    "com.google.android.dialer" to SensitiveApp(R.string.aps_r_dialer, "System"),
    "com.samsung.android.dialer" to SensitiveApp(R.string.aps_r_dialer, "System"),
    "com.android.server.telecom" to SensitiveApp(R.string.aps_r_emergency, "System"),
    "com.google.android.apps.messaging" to SensitiveApp(R.string.aps_r_sms, "Communication"),
    "com.samsung.android.messaging" to SensitiveApp(R.string.aps_r_sms, "Communication"),
    "com.android.mms" to SensitiveApp(R.string.aps_r_sms, "Communication"),
    "com.whatsapp" to SensitiveApp(R.string.aps_r_msg, "Communication"),
    "com.whatsapp.w4b" to SensitiveApp(R.string.aps_r_msg_biz, "Communication"),
    "com.android.settings" to SensitiveApp(R.string.aps_r_settings, "System"),
    "com.google.android.calculator" to SensitiveApp(R.string.aps_r_calc, "Utility"),
    "com.google.android.calendar" to SensitiveApp(R.string.aps_r_cal, "Productivity"),
    "com.google.android.deskclock" to SensitiveApp(R.string.aps_r_clock, "Utility"),
    "com.sec.android.app.clockpackage" to SensitiveApp(R.string.aps_r_clock, "Utility"),
)

/**
 * Redesigned Allowed During Focus App Picker matching Screenshot 10.
 * Reusable across Settings -> Manage Allowed Apps and Task Focus Mode setup.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppPickerSheet(
    visible: Boolean,
    title: String = stringResource(R.string.aps_title_default),
    initialSelected: List<String>,
    noneWhenEmpty: Boolean = false,
    presets: List<AllowedAppPreset> = emptyList(),
    installedAppsRepository: InstalledAppsRepository,
    onSave: (List<String>) -> Unit,
    onSavePreset: (AllowedAppPreset) -> Unit = {},
    onDeletePreset: (String) -> Unit = {},
    onClose: () -> Unit,
) {
    if (!visible) return

    var search by remember { mutableStateOf("") }
    var warning by remember { mutableStateOf<Pair<String, SensitiveApp>?>(null) }
    var deletePreset by remember { mutableStateOf<AllowedAppPreset?>(null) }
    var showPresetInput by remember { mutableStateOf(false) }
    var presetName by remember { mutableStateOf("") }
    val context = LocalContext.current
    var showSensitiveInfo by remember {
        mutableStateOf(
            !context.getSharedPreferences("focusflow_ui", android.content.Context.MODE_PRIVATE)
                .getBoolean("sensitive_picker_info_dismissed", false),
        )
    }
    val appsState = rememberInstalledApps(installedAppsRepository)
    val apps = appsState.apps
    val loading = appsState.loading
    val loadErrorText = stringResource(R.string.aps_load_error)
    val notInstalledLabel = stringResource(R.string.aps_not_installed)
    val detailsUnavailableLabel = stringResource(R.string.aps_details_unavailable)
    val loadError = appsState.error?.let { loadErrorText }

    val initialWasBlockAll = remember(initialSelected) {
        initialSelected.contains(BLOCK_ALL_SENTINEL)
    }

    var selected by remember(initialSelected) {
        mutableStateOf(
            if (initialWasBlockAll) emptySet()
            else initialSelected.filter { it != BLOCK_ALL_SENTINEL }.toSet(),
        )
    }
    var autoSelectAll by remember(initialSelected, initialWasBlockAll, noneWhenEmpty) {
        mutableStateOf(!initialWasBlockAll && !noneWhenEmpty && initialSelected.isEmpty())
    }

    LaunchedEffect(apps) {
        if (autoSelectAll && apps.isNotEmpty()) {
            selected = apps.mapTo(mutableSetOf()) { it.packageName }
        }
    }

    val missingSelectedApps = remember(selected, apps, loading, loadError, notInstalledLabel, detailsUnavailableLabel) {
        if (loading) {
            emptyList()
        } else {
            val installedPackages = apps.mapTo(mutableSetOf()) { it.packageName }
            selected.asSequence()
                .filterNot { it in installedPackages }
                .map { packageName ->
                    missingInstalledAppInfo(
                        packageName = packageName,
                        label = if (loadError == null) notInstalledLabel else detailsUnavailableLabel,
                    )
                }
                .toList()
        }
    }
    val displayedApps = remember(apps, missingSelectedApps) {
        (apps + missingSelectedApps).distinctBy { it.packageName }
    }
    val filteredApps = remember(displayedApps, search) {
        val query = search.trim().lowercase()
        displayedApps.filter { app ->
            val matchesSearch = query.isEmpty() ||
                app.appName.lowercase().contains(query) ||
                app.packageName.lowercase().contains(query)
            matchesSearch
        }
    }

    val selectedPackages = {
        when {
            (initialWasBlockAll || noneWhenEmpty) && selected.isEmpty() ->
                listOf(BLOCK_ALL_SENTINEL)
            !noneWhenEmpty && apps.isNotEmpty() && selected.size == apps.size -> emptyList()
            else -> selected.toList().sorted()
        }
    }

    val sensitiveSelectedCount = selected.count { it in sensitiveApps }
    val allAppsSelected = apps.isNotEmpty() && selected.size == apps.size
    val selectionSummary = when {
        allAppsSelected -> stringResource(R.string.aps_sum_all_allowed)
        selected.isEmpty() -> stringResource(R.string.aps_sum_all_blocked)
        selected.all { it in sensitiveApps } ->
            stringResource(R.string.aps_sum_blocked_sens, sensitiveSelectedCount)
        else ->
            stringResource(
                if (selected.size == 1) R.string.aps_sum_one else R.string.aps_sum_many,
                selected.size,
                apps.size - selected.size,
            )
    }
    val hasNonSensitiveSelection = selected.any { it !in sensitiveApps }

    Dialog(
        onDismissRequest = onClose,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false,
        ),
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            shape = RoundedCornerShape(0.dp),
            color = DarkBackground,
            tonalElevation = 0.dp,
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Full-height header matching the native-style reference.
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(DarkCard)
                        .statusBarsPadding()
                        .height(48.dp)
                        .padding(horizontal = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    TextButton(
                        onClick = onClose,
                        modifier = Modifier.width(68.dp),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp),
                    ) {
                        Text(stringResource(R.string.def_cancel), fontSize = 14.scaledSp, color = DarkTextSecondary)
                    }
                    Box(
                        modifier = Modifier.weight(1f),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            title,
                            fontSize = 16.scaledSp,
                            fontWeight = FontWeight.Bold,
                            color = DarkTextPrimary,
                            maxLines = 1,
                        )
                    }
                    TextButton(
                        onClick = {
                            onSave(selectedPackages())
                            onClose()
                        },
                        modifier = Modifier.width(68.dp),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp),
                    ) {
                        Text(stringResource(R.string.home_save), fontSize = 14.scaledSp, fontWeight = FontWeight.Bold, color = BrandPrimary)
                    }
                }

                androidx.compose.foundation.lazy.LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .imePadding()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 16.dp),
                ) {
                    item {
                        Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                        Text(
                            stringResource(R.string.aps_presets),
                            fontSize = 12.scaledSp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.8.scaledSp,
                            color = DarkTextMuted,
                        )
                        TextButton(
                            onClick = { showPresetInput = true },
                            enabled = !showPresetInput,
                            modifier = Modifier
                                .clip(RoundedCornerShape(18.dp))
                                .background(BrandPrimary.copy(alpha = 0.08f)),
                            contentPadding = androidx.compose.foundation.layout.PaddingValues(
                                horizontal = 10.dp,
                                vertical = 0.dp,
                            ),
                        ) {
                            Icon(
                                Icons.Outlined.BookmarkAdd,
                                contentDescription = null,
                                tint = BrandPrimary,
                                modifier = Modifier.size(14.dp),
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(stringResource(R.string.aps_save_current), fontSize = 11.scaledSp, color = BrandPrimary)
                        }
                        }
                    }

                        if (presets.isEmpty() && !showPresetInput) {
                            item {
                                Text(
                            stringResource(R.string.aps_no_presets),
                            fontSize = 12.scaledSp,
                            color = DarkTextMuted,
                            fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                                )
                            }
                        } else if (presets.isNotEmpty() && !showPresetInput) {
                            item {
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    items(presets, key = { it.id }) { preset ->
                                        Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(DarkCard)
                                        .border(1.dp, DarkBorder, RoundedCornerShape(16.dp))
                                        .combinedClickable(
                                            onClick = {
                                                autoSelectAll = false
                                                selected = when {
                                                    preset.packages.contains(BLOCK_ALL_SENTINEL) ->
                                                        apps.map { it.packageName }.filter { it in sensitiveApps }.toSet()
                                                    preset.packages.isEmpty() ->
                                                        apps.mapTo(mutableSetOf()) { it.packageName }
                                                    else ->
                                                        (preset.packages + apps.map { it.packageName }.filter { it in sensitiveApps })
                                                            .filter { packageName -> apps.any { it.packageName == packageName } }
                                                            .toSet()
                                                }
                                            },
                                            onLongClick = { deletePreset = preset },
                                        )
                                        .padding(horizontal = 10.dp, vertical = 6.dp),
                                        ) {
                                            Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                                    ) {
                                        Text(preset.name, fontSize = 11.scaledSp, color = DarkTextPrimary)
                                        Icon(
                                            Icons.Outlined.Delete,
                                            contentDescription = stringResource(R.string.aps_delete_preset_cd),
                                            tint = DarkTextMuted,
                                            modifier = Modifier
                                                .size(12.dp)
                                                .clickable { deletePreset = preset },
                                        )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        if (showPresetInput) {
                            item {
                                Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                            OutlinedTextField(
                                value = presetName,
                                onValueChange = { presetName = it.take(32) },
                                modifier = Modifier.weight(1f),
                                singleLine = true,
                                placeholder = { Text(stringResource(R.string.aps_preset_name), color = DarkTextMuted, fontSize = 11.scaledSp) },
                                shape = RoundedCornerShape(10.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = DarkCard,
                                    unfocusedContainerColor = DarkCard,
                                    focusedBorderColor = BrandPrimary,
                                    unfocusedBorderColor = DarkBorder,
                                    focusedTextColor = DarkTextPrimary,
                                    unfocusedTextColor = DarkTextPrimary,
                                ),
                            )
                            TextButton(
                                onClick = {
                                    val trimmed = presetName.trim()
                                    if (trimmed.isNotEmpty()) {
                                        onSavePreset(
                                            AllowedAppPreset(
                                                id = "${System.currentTimeMillis()}-$trimmed",
                                                name = trimmed,
                                                packages = selectedPackages(),
                                            ),
                                        )
                                        presetName = ""
                                        showPresetInput = false
                                    }
                                },
                                enabled = presetName.isNotBlank(),
                            ) {
                                Text(stringResource(R.string.home_save), color = BrandPrimary)
                            }
                            TextButton(
                                onClick = {
                                    presetName = ""
                                    showPresetInput = false
                                },
                            ) {
                                Text(stringResource(R.string.def_cancel), color = DarkTextSecondary)
                            }
                                }
                            }
                        }

                    item {
                        Text(
                        selectionSummary,
                        fontSize = 14.scaledSp,
                        fontWeight = FontWeight.Medium,
                        color = DarkTextSecondary,
                        )
                    }

                    item {
                        Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                        PickerAction(
                            label = stringResource(R.string.aps_select_all),
                            enabled = apps.isNotEmpty() && !allAppsSelected,
                            onClick = {
                                autoSelectAll = false
                                selected = apps.mapTo(mutableSetOf()) { it.packageName }
                            },
                        )
                        PickerAction(
                            label = stringResource(R.string.aps_deselect_all),
                            enabled = hasNonSensitiveSelection,
                            onClick = {
                                autoSelectAll = false
                                selected = apps
                                    .map { it.packageName }
                                    .filter { it in sensitiveApps }
                                    .toSet()
                            },
                        )
                        }
                    }

                    item {
                        OutlinedTextField(
                        value = search,
                        onValueChange = { search = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp),
                        singleLine = true,
                        leadingIcon = {
                            Icon(
                                Icons.Outlined.Search,
                                contentDescription = null,
                                tint = DarkTextMuted,
                                modifier = Modifier.size(18.dp),
                            )
                        },
                        placeholder = { Text(stringResource(R.string.aps_search_hint), color = DarkTextMuted, fontSize = 14.scaledSp) },
                        trailingIcon = {
                            if (search.isNotBlank()) {
                                IconButton(onClick = { search = "" }) {
                                    Icon(
                                        Icons.Outlined.Close,
                                        contentDescription = stringResource(R.string.aps_clear_search),
                                        tint = DarkTextSecondary,
                                        modifier = Modifier.size(16.dp),
                                    )
                                }
                            }
                        },
                        shape = RoundedCornerShape(22.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = DarkCard,
                            unfocusedContainerColor = DarkCard,
                            focusedBorderColor = BrandPrimary,
                            unfocusedBorderColor = Color.Transparent,
                            focusedTextColor = DarkTextPrimary,
                            unfocusedTextColor = DarkTextPrimary,
                        ),
                        )
                    }

                    if (showSensitiveInfo) {
                        item {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(DarkSurfaceVariant.copy(alpha = 0.55f))
                                    .border(1.dp, DarkBorder, RoundedCornerShape(10.dp))
                                    .padding(start = 10.dp, top = 6.dp, bottom = 6.dp, end = 2.dp),
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(
                                    Icons.Outlined.Apps,
                                    contentDescription = null,
                                    tint = DarkTextMuted,
                                    modifier = Modifier.size(14.dp),
                                )
                                Text(
                                    stringResource(R.string.aps_info),
                                    modifier = Modifier.weight(1f),
                                    fontSize = 10.scaledSp,
                                    lineHeight = 14.scaledSp,
                                    color = DarkTextMuted,
                                )
                                IconButton(
                                    onClick = {
                                        showSensitiveInfo = false
                                        context.getSharedPreferences("focusflow_ui", android.content.Context.MODE_PRIVATE)
                                            .edit()
                                            .putBoolean("sensitive_picker_info_dismissed", true)
                                            .apply()
                                    },
                                    modifier = Modifier.size(22.dp),
                                ) {
                                    Icon(
                                        Icons.Outlined.Close,
                                        contentDescription = stringResource(R.string.aps_dismiss_info),
                                        tint = DarkTextMuted,
                                        modifier = Modifier.size(14.dp),
                                    )
                                }
                            }
                        }
                    }

                    when {
                        loading && apps.isEmpty() -> item {
                            Box(
                                Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 24.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                CircularProgressIndicator(color = BrandPrimary, modifier = Modifier.size(26.dp))
                            }
                        }
                        loadError != null -> item {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(18.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Text(loadError.orEmpty(), fontSize = 12.scaledSp, color = DarkTextSecondary)
                            }
                        }
                        filteredApps.isEmpty() && !loading -> item {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Icon(Icons.Outlined.Apps, contentDescription = null, tint = DarkTextMuted, modifier = Modifier.size(28.dp))
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(stringResource(R.string.aps_no_match), fontSize = 13.scaledSp, color = DarkTextSecondary)
                            }
                        }
                        else -> items(filteredApps, key = { it.packageName }) { app ->
                            AppPickerRow(
                                app = app,
                                checked = selected.contains(app.packageName),
                                onToggle = { clickedApp ->
                                    val sensitive = sensitiveApps[clickedApp.packageName]
                                    if (selected.contains(clickedApp.packageName) && sensitive != null) {
                                        warning = clickedApp.packageName to sensitive
                                    } else {
                                        autoSelectAll = false
                                        selected = selected.toggle(clickedApp.packageName)
                                    }
                                },
                            )
                        }
                    }
                    if (loading && apps.isNotEmpty()) {
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                CircularProgressIndicator(color = BrandPrimary, modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                                Spacer(Modifier.width(6.dp))
                                Text(stringResource(R.string.settings_loading_more_apps), fontSize = 10.scaledSp, color = DarkTextMuted)
                            }
                        }
                    }
                }
            }
        }
    }

    warning?.let { (packageName, sensitive) ->
        AlertDialog(
            onDismissRequest = { warning = null },
            shape = RoundedCornerShape(24.dp),
            containerColor = DarkCard,
            titleContentColor = DarkTextPrimary,
            textContentColor = DarkTextSecondary,
            title = { Text(stringResource(R.string.aps_block_title, stringResource(sensitive.reason))) },
            text = {
                Text(
                    stringResource(R.string.aps_block_msg),
                    fontSize = 13.scaledSp,
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        autoSelectAll = false
                        selected = selected - packageName
                        warning = null
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.defaultMinSize(minHeight = 44.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444)),
                ) {
                    Text(stringResource(R.string.aps_block_anyway), color = Color.White)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { warning = null },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.defaultMinSize(minHeight = 44.dp),
                ) {
                    Text(stringResource(R.string.aps_keep_allowed), color = DarkTextSecondary)
                }
            },
        )
    }

    deletePreset?.let { preset ->
        AlertDialog(
            onDismissRequest = { deletePreset = null },
            shape = RoundedCornerShape(24.dp),
            containerColor = DarkCard,
            titleContentColor = DarkTextPrimary,
            textContentColor = DarkTextSecondary,
            title = { Text(stringResource(R.string.aps_delete_preset_title)) },
            text = { Text(stringResource(R.string.aps_delete_preset_msg, preset.name), fontSize = 13.scaledSp) },
            confirmButton = {
                Button(
                    onClick = {
                        onDeletePreset(preset.id)
                        deletePreset = null
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.defaultMinSize(minHeight = 44.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444)),
                ) {
                    Text(stringResource(R.string.home_delete), color = Color.White)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { deletePreset = null },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.defaultMinSize(minHeight = 44.dp),
                ) {
                    Text(stringResource(R.string.def_cancel), color = DarkTextSecondary)
                }
            },
        )
    }
}

@Composable
private fun PickerAction(
    label: String,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(11.dp))
            .background(if (enabled) BrandPrimary.copy(alpha = 0.08f) else Color.Transparent)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 9.dp, vertical = 6.dp),
    ) {
        Text(
            label,
            fontSize = 13.scaledSp,
            fontWeight = FontWeight.SemiBold,
            color = if (enabled) BrandPrimary else DarkTextMuted,
        )
    }
}

@Composable
private fun AppPickerRow(
    app: InstalledAppInfo,
    checked: Boolean,
    onToggle: (InstalledAppInfo) -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(DarkCard)
            .clickable { onToggle(app) }
            .padding(horizontal = 12.dp, vertical = 6.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            AppIcon(app.icon, size = 38.dp)

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        app.appName,
                        fontSize = 14.scaledSp,
                        fontWeight = FontWeight.Bold,
                        color = DarkTextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    sensitiveApps[app.packageName]?.let {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(5.dp))
                                .background(Color(0xFFEDE9FE))
                                .padding(horizontal = 4.dp, vertical = 1.dp),
                        ) {
                            Text(
                                stringResource(R.string.aps_sensitive),
                                fontSize = 8.scaledSp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF6D5BD0),
                            )
                        }
                    }
                }
                Text(
                    app.packageName,
                    fontSize = 11.scaledSp,
                    color = DarkTextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Box(
                modifier = Modifier
                    .size(21.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(if (checked) BrandPrimary else Color.Transparent)
                    .border(
                        1.dp,
                        if (checked) BrandPrimary else DarkBorder,
                        RoundedCornerShape(6.dp),
                    ),
                contentAlignment = Alignment.Center,
            ) {
                if (checked) {
                    Icon(
                        Icons.Outlined.Check,
                        contentDescription = stringResource(R.string.aps_allowed),
                        tint = Color.White,
                        modifier = Modifier.size(11.dp),
                    )
                }
            }
        }
    }
}

@Composable
internal fun AppIcon(drawable: Drawable?, size: Dp = 36.dp) {
    val bitmap = remember(drawable) {
        runCatching { drawable?.toBitmap()?.asImageBitmap() }.getOrNull()
    }
    if (bitmap != null) {
        Image(
            bitmap = bitmap,
            contentDescription = null,
            modifier = Modifier.size(size),
            contentScale = ContentScale.Fit,
        )
    } else {
        Box(
            modifier = Modifier
                .size(size)
                .clip(RoundedCornerShape(8.dp))
                .background(DarkSurfaceVariant),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                Icons.Outlined.Apps,
                contentDescription = null,
                tint = DarkTextSecondary,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

private fun Set<String>.toggle(value: String): Set<String> =
    if (value in this) this - value else this + value
