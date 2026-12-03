package com.tbtechs.focusflow.ui.permissions

import com.tbtechs.focusflow.R
import androidx.compose.ui.res.stringResource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.OpenInNew
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.tbtechs.focusflow.data.repository.UsageStatsRepository
import com.tbtechs.focusflow.ui.home.FocusFlowModalCard
import com.tbtechs.focusflow.ui.home.FocusFlowPrimaryButton
import com.tbtechs.focusflow.ui.home.FocusFlowSecondaryButton
import com.tbtechs.focusflow.ui.home.RefRed
import com.tbtechs.focusflow.ui.home.RefSecondary
import com.tbtechs.focusflow.ui.home.RefText
import com.tbtechs.focusflow.ui.theme.scaledSp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private enum class RecoveryStage { QUESTION, GREYED_ENTRY, APP_INFO, FALLBACK, ENABLE, CHECKING, SKIPPED }

@Composable
fun AccessibilityRestrictedRecovery(
    accessibilityAttempted: Boolean,
    onDismiss: () -> Unit = {},
) {
    val context = LocalContext.current
    val owner = LocalLifecycleOwner.current
    var leftAfterAttempt by remember { mutableStateOf(false) }
    var returned by remember { mutableStateOf(false) }
    var stage by remember { mutableStateOf(RecoveryStage.QUESTION) }
    var greyedReturned by remember { mutableStateOf(false) }
    var fallbackReturned by remember { mutableStateOf(false) }
    var fallbackExpanded by remember { mutableStateOf(false) }
    var restricted by remember { mutableStateOf(false) }
    var completed by remember { mutableStateOf(false) }
    var dismissed by remember { mutableStateOf(false) }
    val scope = androidx.compose.runtime.rememberCoroutineScope()
    val currentStage by rememberUpdatedState(stage)
    val currentDismissed by rememberUpdatedState(dismissed)

    DisposableEffect(owner, accessibilityAttempted) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_STOP -> if (accessibilityAttempted) leftAfterAttempt = true
                Lifecycle.Event.ON_RESUME -> if (leftAfterAttempt) {
                    leftAfterAttempt = false
                    scope.launch {
                        val repository = UsageStatsRepository(context)
                        val stageAtReturn = currentStage
                        val (granted, stillRestricted) = withContext(Dispatchers.IO) {
                            val enabled = repository.hasAccessibilityPermission()
                            enabled to if (!enabled && stageAtReturn == RecoveryStage.CHECKING) {
                                repository.isRestrictedSettingsBlocked()
                            } else {
                                false
                            }
                        }
                        if (currentDismissed) return@launch
                        if (granted) {
                            completed = true
                        } else {
                            returned = true
                            when (stageAtReturn) {
                                RecoveryStage.CHECKING -> {
                                    restricted = stillRestricted
                                    stage = if (stillRestricted) RecoveryStage.APP_INFO else RecoveryStage.ENABLE
                                }
                                RecoveryStage.GREYED_ENTRY -> greyedReturned = true
                                RecoveryStage.FALLBACK -> {
                                    fallbackReturned = true
                                    stage = RecoveryStage.APP_INFO
                                }
                                else -> Unit
                            }
                        }
                    }
                }
                else -> Unit
            }
        }
        owner.lifecycle.addObserver(observer)
        onDispose { owner.lifecycle.removeObserver(observer) }
    }

    if (!accessibilityAttempted || !returned || completed || stage == RecoveryStage.SKIPPED) return

    fun openAccessibility(pendingStage: RecoveryStage) {
        stage = if (pendingStage == RecoveryStage.ENABLE) RecoveryStage.CHECKING else pendingStage
        scope.launch { UsageStatsRepository(context).openAccessibilitySettings() }
    }
    fun openAppInfo() {
        stage = RecoveryStage.APP_INFO
        scope.launch { UsageStatsRepository(context).openAppInfoSettings() }
    }
    fun dismissRecovery() {
        dismissed = true
        completed = true
        stage = RecoveryStage.SKIPPED
        onDismiss()
    }

    Dialog(
        onDismissRequest = ::dismissRecovery,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        FocusFlowModalCard(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            radius = 16.dp,
            contentPadding = 16.dp,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                    Icon(Icons.Outlined.Lock, contentDescription = null, tint = RefText, modifier = Modifier.size(22.dp))
                    Text(stringResource(R.string.ar_title), modifier = Modifier.padding(start = 8.dp), color = RefText, fontSize = 18.scaledSp)
                }
                Icon(
                    Icons.Outlined.Close,
                    contentDescription = stringResource(R.string.perm_dismiss),
                    tint = RefSecondary,
                    modifier = Modifier
                        .size(40.dp)
                        .clickable(onClick = ::dismissRecovery)
                        .padding(8.dp),
                )
            }
            Column(
                modifier = Modifier.padding(top = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    stringResource(R.string.ar_intro),
                    color = RefSecondary,
                    fontSize = 13.scaledSp,
                    lineHeight = 17.scaledSp,
                )
                when (stage) {
                    RecoveryStage.QUESTION -> {
                        Text(stringResource(R.string.ar_q), color = RefText, fontSize = 13.scaledSp)
                        FocusFlowPrimaryButton(text = stringResource(R.string.ar_yes), onClick = { stage = RecoveryStage.APP_INFO })
                        FocusFlowSecondaryButton(text = stringResource(R.string.ar_no), onClick = { stage = RecoveryStage.GREYED_ENTRY })
                        FocusFlowSecondaryButton(text = stringResource(R.string.ar_skip), onClick = ::dismissRecovery)
                    }
                    RecoveryStage.GREYED_ENTRY -> {
                        Text(stringResource(R.string.ar_greyed_help), color = RefSecondary, fontSize = 13.scaledSp, lineHeight = 17.scaledSp)
                        if (!greyedReturned) {
                            FocusFlowPrimaryButton(text = stringResource(R.string.perm_acc_action), icon = Icons.Outlined.OpenInNew, onClick = { openAccessibility(RecoveryStage.GREYED_ENTRY) })
                        } else {
                            Text(stringResource(R.string.ar_welcome), color = RefText, fontSize = 13.scaledSp)
                            FocusFlowPrimaryButton(text = stringResource(R.string.ar_done_continue), onClick = { stage = RecoveryStage.APP_INFO })
                            FocusFlowSecondaryButton(text = stringResource(R.string.ar_open_again), onClick = { openAccessibility(RecoveryStage.GREYED_ENTRY) })
                        }
                    }
                    RecoveryStage.APP_INFO -> {
                        Text(stringResource(R.string.ar_appinfo_help), color = RefSecondary, fontSize = 13.scaledSp, lineHeight = 17.scaledSp)
                        if (restricted) Text(stringResource(R.string.ar_still_blocked), color = RefRed, fontSize = 11.scaledSp)
                        FocusFlowPrimaryButton(text = stringResource(R.string.ar_open_appinfo), icon = Icons.Outlined.OpenInNew, onClick = ::openAppInfo)
                        Text(stringResource(R.string.ar_appinfo_steps), color = RefSecondary, fontSize = 11.scaledSp, lineHeight = 17.scaledSp)
                        if (!fallbackExpanded) {
                            FocusFlowSecondaryButton(text = stringResource(R.string.ar_didnt_tap), onClick = { fallbackExpanded = true })
                        } else {
                            Text(stringResource(R.string.ar_fallback_help), color = RefSecondary, fontSize = 11.scaledSp, lineHeight = 17.scaledSp)
                            if (!fallbackReturned) {
                                FocusFlowPrimaryButton(text = stringResource(R.string.perm_acc_action), icon = Icons.Outlined.OpenInNew, onClick = {
                                    fallbackReturned = false
                                    openAccessibility(RecoveryStage.FALLBACK)
                                })
                            } else {
                                FocusFlowSecondaryButton(text = stringResource(R.string.ar_tapped_check), icon = Icons.Outlined.CheckCircle, onClick = {
                                    fallbackReturned = false
                                    stage = RecoveryStage.CHECKING
                                    scope.launch {
                                        restricted = UsageStatsRepository(context).isRestrictedSettingsBlocked()
                                        stage = if (restricted) RecoveryStage.APP_INFO else RecoveryStage.ENABLE
                                    }
                                })
                            }
                        }
                        FocusFlowSecondaryButton(text = stringResource(R.string.ar_done_check), onClick = {
                            stage = RecoveryStage.CHECKING
                            scope.launch {
                                restricted = UsageStatsRepository(context).isRestrictedSettingsBlocked()
                                stage = if (restricted) RecoveryStage.APP_INFO else RecoveryStage.ENABLE
                            }
                        })
                    }
                    RecoveryStage.CHECKING -> {
                        CircularProgressIndicator(color = RefText, modifier = Modifier.size(22.dp))
                        Text(stringResource(R.string.ar_checking), color = RefSecondary, fontSize = 13.scaledSp)
                    }
                    RecoveryStage.ENABLE -> {
                        Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                            Icon(Icons.Outlined.CheckCircle, contentDescription = null, tint = androidx.compose.ui.graphics.Color(0xFF34D399), modifier = Modifier.size(22.dp))
                            Text(stringResource(R.string.ar_ready), modifier = Modifier.padding(start = 8.dp), color = RefText, fontSize = 13.scaledSp)
                        }
                        Text(stringResource(R.string.ar_last_step), color = RefSecondary, fontSize = 13.scaledSp)
                        FocusFlowPrimaryButton(text = stringResource(R.string.perm_acc_action), icon = Icons.Outlined.OpenInNew, onClick = { openAccessibility(RecoveryStage.ENABLE) })
                        Text(stringResource(R.string.ar_stays_open), color = RefSecondary, fontSize = 11.scaledSp)
                    }
                    RecoveryStage.FALLBACK, RecoveryStage.SKIPPED -> Unit
                }
            }
        }
    }
}
