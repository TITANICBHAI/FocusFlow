package com.tbtechs.focusflow.ui.backup

import com.tbtechs.focusflow.R
import androidx.compose.ui.res.stringResource
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.Block
import androidx.compose.material.icons.outlined.CloudDownload
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.outlined.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tbtechs.focusflow.data.backup.BackupEnvelope
import com.tbtechs.focusflow.data.images.SubtaskImageStore
import com.tbtechs.focusflow.data.model.SubtaskPhotoSlots
import com.tbtechs.focusflow.ui.theme.BrandPrimary
import com.tbtechs.focusflow.ui.theme.DarkBackground
import com.tbtechs.focusflow.ui.theme.DarkBorder
import com.tbtechs.focusflow.ui.theme.DarkCard
import com.tbtechs.focusflow.ui.theme.DarkSurfaceVariant
import com.tbtechs.focusflow.ui.theme.DarkTextMuted
import com.tbtechs.focusflow.ui.theme.DarkTextPrimary
import com.tbtechs.focusflow.ui.theme.DarkTextSecondary
import com.tbtechs.focusflow.ui.theme.WarningBorder
import com.tbtechs.focusflow.ui.theme.WarningIcon
import com.tbtechs.focusflow.ui.theme.WarningSurface
import com.tbtechs.focusflow.ui.theme.scaledSp

private val ImportDangerRed = Color(0xFFEF4444)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ImportConfirmScreen(
    importState: ImportState,
    pendingEnvelope: BackupEnvelope?,
    onConfirm: (replaceTasks: Boolean, enrichExistingTasks: Boolean) -> Unit,
    onCancelImport: () -> Unit,
    onResetImport: () -> Unit,
    onDone: () -> Unit,
    onCancel: () -> Unit,
) {
    val isRestoring = importState == ImportState.Restoring
    val inProgressLabel = stringResource(R.string.ib_progress)
    val canCancel = !isRestoring
    var replaceTasks by remember(pendingEnvelope) { mutableStateOf(false) }
    val enrichmentCandidates =
        (importState as? ImportState.PendingConfirm)?.subtaskEnrichmentCandidates ?: 0
    var enrichExistingSubtasks by remember(pendingEnvelope, enrichmentCandidates) {
        mutableStateOf(enrichmentCandidates > 0)
    }
    val shouldShowError = importState is ImportState.Error
    val shouldShowSuccess = importState is ImportState.Success

    fun cancelAndReturn() {
        if (canCancel) {
            onCancelImport()
            onCancel()
        }
    }

    BackHandler(
        enabled = canCancel && !shouldShowError && !shouldShowSuccess,
        onBack = ::cancelAndReturn,
    )

    Scaffold(
        containerColor = DarkBackground,
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.ib_title),
                        color = DarkTextPrimary,
                        fontSize = 18.scaledSp,
                        fontWeight = FontWeight.Bold,
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = ::cancelAndReturn,
                        enabled = canCancel,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Close,
                            contentDescription = stringResource(R.string.ib_cancel_cd),
                            tint = if (canCancel) DarkTextPrimary else DarkTextMuted,
                        )
                    }
                },
                actions = { Spacer(Modifier.size(48.dp)) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = DarkBackground),
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            pendingEnvelope?.let { envelope ->
                ImportHeroCard()
                ImportSectionLabel(stringResource(R.string.ib_contains))
                BackupSummaryCard(envelope = envelope)
                (importState as? ImportState.PendingConfirm)
                    ?.takeIf { it.isBundle }
                    ?.let { bundle ->
                        Text(
                            text = stringResource(
                                if (bundle.bundleImageCount == 1) R.string.ib_bundle_one else R.string.ib_bundle_many,
                                bundle.bundleImageCount,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 4.dp),
                            color = DarkTextSecondary,
                            fontSize = 13.scaledSp,
                            textAlign = TextAlign.Center,
                        )
                    }
                Text(
                    text = stringResource(
                        R.string.ib_exported,
                        envelope.exportedAtHuman.ifBlank { stringResource(R.string.ib_unknown) },
                        envelope.appVersion?.takeIf(String::isNotBlank) ?: stringResource(R.string.ib_unknown),
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp),
                    color = DarkTextMuted,
                    fontSize = 12.scaledSp,
                    lineHeight = 17.scaledSp,
                    textAlign = TextAlign.Center,
                )
                val previewWarnings =
                    (importState as? ImportState.PendingConfirm)?.warnings.orEmpty()
                if (previewWarnings.isNotEmpty()) {
                    ImportWarningCard(
                        warnings = previewWarnings,
                        backgroundColor = WarningSurface,
                        borderColor = WarningBorder,
                        iconColor = WarningIcon,
                    )
                }

                ImportSectionLabel(stringResource(R.string.ib_behavior))
                ImportBehaviorCard(
                    replaceTasks = replaceTasks,
                    enabled = importState is ImportState.PendingConfirm,
                    onReplaceTasksChange = { replaceTasks = it },
                )
                if (enrichmentCandidates > 0 && !replaceTasks) {
                    EnrichExistingSubtasksCard(
                        count = enrichmentCandidates,
                        checked = enrichExistingSubtasks,
                        enabled = importState is ImportState.PendingConfirm,
                        onCheckedChange = { enrichExistingSubtasks = it },
                    )
                }
                if (replaceTasks) {
                    DestructiveImportWarning()
                }
            }
            if (pendingEnvelope == null && importState != ImportState.Reading) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.CloudDownload,
                        contentDescription = null,
                        tint = DarkTextMuted,
                        modifier = Modifier.size(34.dp),
                    )
                    Text(
                        text = when (importState) {
                            ImportState.Reading -> stringResource(R.string.ib_reading)
                            ImportState.Restoring -> stringResource(R.string.ib_restoring_msg)
                            else -> stringResource(R.string.ib_none)
                        },
                        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                        color = DarkTextSecondary,
                        fontSize = 14.scaledSp,
                        textAlign = TextAlign.Center,
                    )
                }
            }

            if (importState == ImportState.Reading) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .semantics { liveRegion = LiveRegionMode.Polite },
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier
                            .size(22.dp)
                            .semantics { stateDescription = inProgressLabel },
                        color = BrandPrimary,
                        strokeWidth = 2.dp,
                    )
                    Text(
                        text = stringResource(R.string.ib_reading),
                        color = DarkTextSecondary,
                        fontSize = 14.scaledSp,
                    )
                }
            }

            if (importState !is ImportState.Success && importState !is ImportState.Error) {
                Button(
                    onClick = {
                        onConfirm(
                            replaceTasks,
                            enrichExistingSubtasks && !replaceTasks,
                        )
                    },
                    enabled = importState is ImportState.PendingConfirm && pendingEnvelope != null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (replaceTasks) ImportDangerRed else BrandPrimary,
                        contentColor = Color.White,
                        disabledContainerColor = DarkSurfaceVariant,
                        disabledContentColor = DarkTextMuted,
                    ),
                    shape = RoundedCornerShape(10.dp),
                ) {
                    if (isRestoring) {
                        CircularProgressIndicator(
                            modifier = Modifier
                                .size(19.dp)
                                .semantics { stateDescription = inProgressLabel },
                            color = DarkTextPrimary,
                            strokeWidth = 2.dp,
                        )
                        Spacer(Modifier.size(10.dp))
                    }
                    Text(
                        text = when {
                            isRestoring -> stringResource(R.string.ib_restoring)
                            replaceTasks -> stringResource(R.string.ib_replace_btn)
                            else -> stringResource(R.string.ib_merge_btn)
                        },
                        fontWeight = FontWeight.Bold,
                    )
                }
                if (canCancel) {
                    OutlinedButton(
                        onClick = ::cancelAndReturn,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, DarkBorder),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = DarkTextPrimary,
                        ),
                    ) {
                        Text(stringResource(R.string.def_cancel), fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }

    (importState as? ImportState.Error)?.let { error ->
        AlertDialog(
            onDismissRequest = onResetImport,
            containerColor = DarkCard,
            titleContentColor = DarkTextPrimary,
            textContentColor = DarkTextSecondary,
            title = { Text(stringResource(R.string.ib_err_title), fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    text = error.message,
                    modifier = Modifier
                        .heightIn(max = 180.dp)
                        .verticalScroll(rememberScrollState()),
                )
            },
            confirmButton = {
                TextButton(onClick = onResetImport) {
                    Text(stringResource(R.string.def_ok), color = BrandPrimary)
                }
            },
        )
    }

    (importState as? ImportState.Success)?.let { success ->
        AlertDialog(
            onDismissRequest = {
                onResetImport()
                onDone()
            },
            containerColor = DarkCard,
            titleContentColor = DarkTextPrimary,
            textContentColor = DarkTextSecondary,
            title = { Text(stringResource(R.string.ib_done_title), fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(stringResource(R.string.ib_done_tasks, success.tasksImported))
                    Text(stringResource(R.string.ib_done_skipped, success.tasksSkipped))
                    if (success.subtasksImported > 0) {
                        Text(stringResource(R.string.ib_done_subtasks, success.subtasksImported))
                    }
                    if (success.tasksEnriched > 0) {
                        Text(stringResource(R.string.ib_done_enriched, success.tasksEnriched))
                    }
                    if (success.imagesStored > 0) {
                        Text(stringResource(R.string.ib_done_images, success.imagesStored))
                    }
                    if (success.photosReused > 0) {
                        Text(stringResource(R.string.ib_done_reused, success.photosReused))
                    }
                    if (success.warnings.isNotEmpty()) {
                        Text(
                            text = if (success.warnings.size == 1) {
                                stringResource(R.string.ib_notes_one)
                            } else {
                                stringResource(R.string.ib_notes_many, success.warnings.size)
                            },
                            color = DarkTextSecondary,
                            fontSize = 13.scaledSp,
                            fontWeight = FontWeight.SemiBold,
                        )
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 220.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            itemsIndexed(
                                items = success.warnings,
                                key = { index, _ -> index },
                            ) { _, warning ->
                                Text(warning, color = DarkTextSecondary)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onResetImport()
                        onDone()
                    },
                ) {
                    Text(stringResource(R.string.photo_mgmt_done), color = BrandPrimary)
                }
            },
        )
    }
}

@Composable
private fun ImportHeroCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = DarkCard),
        border = BorderStroke(1.dp, DarkBorder.copy(alpha = 0.55f)),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Surface(
                shape = CircleShape,
                color = BrandPrimary.copy(alpha = 0.12f),
            ) {
                Icon(
                    imageVector = Icons.Outlined.CloudDownload,
                    contentDescription = null,
                    tint = BrandPrimary,
                    modifier = Modifier
                        .padding(14.dp)
                        .size(28.dp),
                )
            }
            Text(
                text = stringResource(R.string.ib_hero),
                color = DarkTextPrimary,
                fontSize = 22.scaledSp,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center,
            )
            Text(
                text = stringResource(R.string.ib_hero_body),
                color = DarkTextSecondary,
                fontSize = 13.scaledSp,
                lineHeight = 20.scaledSp,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun ImportSectionLabel(text: String) {
    Text(
        text = text,
        modifier = Modifier.padding(top = 4.dp),
        color = DarkTextSecondary,
        fontSize = 13.scaledSp,
        fontWeight = FontWeight.ExtraBold,
        letterSpacing = 0.6.sp,
    )
}

@Composable
private fun ImportWarningCard(
    warnings: List<String>,
    backgroundColor: Color,
    borderColor: Color,
    iconColor: Color,
) {
    var expanded by remember(warnings) {
        mutableStateOf(warnings.size <= COLLAPSED_WARNING_COUNT)
    }
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .semantics { liveRegion = LiveRegionMode.Polite },
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(containerColor = backgroundColor),
        border = BorderStroke(1.dp, borderColor),
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.Top,
        ) {
            Icon(
                imageVector = Icons.Outlined.Warning,
                contentDescription = null,
                tint = iconColor,
                modifier = Modifier.size(19.dp),
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                warnings.take(if (expanded) warnings.size else COLLAPSED_WARNING_COUNT).forEach { warning ->
                    Text(
                        text = warning,
                        color = DarkTextPrimary,
                        fontSize = 13.scaledSp,
                        lineHeight = 19.scaledSp,
                    )
                }
                if (warnings.size > COLLAPSED_WARNING_COUNT) {
                    TextButton(onClick = { expanded = !expanded }) {
                        Text(
                            if (expanded) stringResource(R.string.ib_fewer) else stringResource(R.string.ib_more, warnings.size - COLLAPSED_WARNING_COUNT),
                            color = BrandPrimary,
                            fontSize = 12.scaledSp,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EnrichExistingSubtasksCard(
    count: Int,
    checked: Boolean,
    enabled: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    val selectedLabel = stringResource(R.string.settings_selected)
    val notSelectedLabel = stringResource(R.string.ib_not_selected)
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(containerColor = DarkCard),
        border = BorderStroke(1.dp, DarkBorder.copy(alpha = 0.55f)),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .toggleable(
                    value = checked,
                    enabled = enabled,
                    role = Role.Checkbox,
                    onValueChange = onCheckedChange,
                )
                .semantics {
                    stateDescription = if (checked) selectedLabel else notSelectedLabel
                }
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Checkbox(
                checked = checked,
                onCheckedChange = null,
                enabled = enabled,
            )
            Text(
                text = stringResource(if (count == 1) R.string.ib_enrich_one else R.string.ib_enrich_many, count),
                modifier = Modifier.weight(1f),
                color = DarkTextPrimary,
                fontSize = 14.scaledSp,
                lineHeight = 19.scaledSp,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}

@Composable
private fun ImportBehaviorCard(
    replaceTasks: Boolean,
    enabled: Boolean,
    onReplaceTasksChange: (Boolean) -> Unit,
) {
    val replaceLabel = stringResource(R.string.ib_replace)
    val mergeLabel = stringResource(R.string.ib_merge)
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(containerColor = DarkCard),
        border = BorderStroke(1.dp, DarkBorder.copy(alpha = 0.55f)),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .toggleable(
                    value = replaceTasks,
                    enabled = enabled,
                    role = Role.Switch,
                    onValueChange = onReplaceTasksChange,
                )
                .semantics {
                    stateDescription = if (replaceTasks) {
                        replaceLabel
                    } else {
                        mergeLabel
                    }
                }
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = if (replaceTasks) {
                        replaceLabel
                    } else {
                        mergeLabel
                    },
                    color = DarkTextPrimary,
                    fontSize = 15.scaledSp,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = if (replaceTasks) {
                        stringResource(R.string.ib_replace_desc)
                    } else {
                        stringResource(R.string.ib_merge_desc)
                    },
                    color = DarkTextSecondary,
                    fontSize = 13.scaledSp,
                    lineHeight = 19.scaledSp,
                )
            }
            Switch(
                checked = replaceTasks,
                onCheckedChange = null,
                enabled = enabled,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = ImportDangerRed,
                    checkedTrackColor = ImportDangerRed.copy(alpha = 0.45f),
                    uncheckedThumbColor = DarkTextSecondary,
                    uncheckedTrackColor = DarkBorder,
                ),
            )
        }
    }
}

@Composable
private fun DestructiveImportWarning() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(
            containerColor = ImportDangerRed.copy(alpha = 0.10f),
        ),
        border = BorderStroke(1.dp, ImportDangerRed.copy(alpha = 0.45f)),
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Outlined.Warning,
                contentDescription = null,
                tint = ImportDangerRed,
                modifier = Modifier.size(19.dp),
            )
            Text(
                modifier = Modifier.weight(1f),
                text = stringResource(R.string.ib_danger),
                color = DarkTextPrimary,
                fontSize = 13.scaledSp,
                lineHeight = 19.scaledSp,
            )
        }
    }
}

@Composable
private fun BackupSummaryCard(envelope: BackupEnvelope) {
    val subtaskCount = envelope.tasks.sumOf { it.subtasks.size }
    val imageCount = SubtaskImageStore.referencedAssetIds(envelope.tasks).size
    val photoSlotCount = envelope.tasks.sumOf { SubtaskPhotoSlots.count(it.subtasks) }
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(containerColor = DarkCard),
        border = BorderStroke(1.dp, DarkBorder.copy(alpha = 0.55f)),
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp)) {
            if (subtaskCount > 0) {
                Text(
                    text = buildList {
                        add(countLabel(R.string.ib_sum_t_one, R.string.ib_sum_t_many, envelope.summary.taskCount))
                        add(countLabel(R.string.ib_sum_s_one, R.string.ib_sum_s_many, subtaskCount))
                        add(countLabel(R.string.ib_sum_i_one, R.string.ib_sum_i_many, imageCount))
                        if (photoSlotCount > 0) {
                            add(countLabel(R.string.ib_sum_p_one, R.string.ib_sum_p_many, photoSlotCount))
                        }
                    }.joinToString(" · "),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp),
                    color = DarkTextPrimary,
                    fontSize = 14.scaledSp,
                    fontWeight = FontWeight.Bold,
                )
                HorizontalDivider(color = DarkBorder.copy(alpha = 0.6f))
            }
            BackupSummaryRow(
                icon = Icons.Outlined.Description,
                label = stringResource(R.string.ib_l_tasks),
                value = envelope.summary.taskCount.toString(),
            )
            HorizontalDivider(color = DarkBorder.copy(alpha = 0.6f))
            BackupSummaryRow(
                icon = Icons.Outlined.Settings,
                label = stringResource(R.string.ib_l_settings),
                value = envelope.settings.size.toString(),
            )
            HorizontalDivider(color = DarkBorder.copy(alpha = 0.6f))
            BackupSummaryRow(
                icon = Icons.Outlined.Block,
                label = stringResource(R.string.ib_l_words),
                value = envelope.summary.blockedWordCount.toString(),
            )
            HorizontalDivider(color = DarkBorder.copy(alpha = 0.6f))
            BackupSummaryRow(
                icon = Icons.Outlined.AccessTime,
                label = stringResource(R.string.ib_l_sched),
                value = envelope.summary.greyoutWindowCount.toString(),
            )
            HorizontalDivider(color = DarkBorder.copy(alpha = 0.6f))
            BackupSummaryRow(
                icon = Icons.Outlined.Timer,
                label = stringResource(R.string.ib_l_allow),
                value = envelope.summary.dailyAllowanceCount.toString(),
            )
        }
    }
}

private const val COLLAPSED_WARNING_COUNT = 3

@Composable
private fun countLabel(@androidx.annotation.StringRes one: Int, @androidx.annotation.StringRes many: Int, count: Int): String =
    stringResource(if (count == 1) one else many, count)

@Composable
private fun BackupSummaryRow(
    icon: ImageVector,
    label: String,
    value: String,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .semantics(mergeDescendants = true) {},
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = BrandPrimary,
            modifier = Modifier.size(19.dp),
        )
        Text(
            text = label,
            modifier = Modifier.weight(1f),
            color = DarkTextPrimary,
            fontSize = 15.scaledSp,
            fontWeight = FontWeight.SemiBold,
        )
        Text(
            text = value,
            modifier = Modifier.padding(start = 8.dp),
            color = DarkTextPrimary,
            fontSize = 15.scaledSp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.End,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
