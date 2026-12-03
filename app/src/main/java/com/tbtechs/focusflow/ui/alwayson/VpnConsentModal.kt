package com.tbtechs.focusflow.ui.alwayson

import com.tbtechs.focusflow.R
import androidx.compose.ui.res.stringResource
import android.net.VpnService
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.tbtechs.focusflow.data.repository.VpnRepository
import com.tbtechs.focusflow.ui.home.FocusFlowModalCard
import com.tbtechs.focusflow.ui.home.FocusFlowPrimaryButton
import com.tbtechs.focusflow.ui.home.FocusFlowSecondaryButton
import com.tbtechs.focusflow.ui.home.RefBlue
import com.tbtechs.focusflow.ui.home.RefCard
import com.tbtechs.focusflow.ui.home.RefMuted
import com.tbtechs.focusflow.ui.home.RefSecondary
import com.tbtechs.focusflow.ui.home.RefText
import com.tbtechs.focusflow.ui.theme.scaledSp

internal enum class VpnConsentOutcome(val isGranted: Boolean) {
    GRANTED(true),
    NOT_GRANTED(false),
}

internal object VpnConsentPolicy {
    fun permissionGranted(
        repositoryPermission: Boolean?,
        platformPermissionCheck: () -> Boolean,
    ): Boolean {
        if (repositoryPermission != null) return repositoryPermission
        return runCatching { platformPermissionCheck() }.getOrDefault(false)
    }

    fun afterResult(permissionGranted: Boolean): VpnConsentOutcome =
        if (permissionGranted) VpnConsentOutcome.GRANTED else VpnConsentOutcome.NOT_GRANTED
}

/**
 * Starts Android's VPN consent flow and reports success only after checking the
 * actual VpnService permission state, rather than trusting the activity result.
 */
@Composable
internal fun rememberVpnConsentRequester(
    vpnRepository: VpnRepository?,
    onConsentResult: (VpnConsentOutcome) -> Unit,
): () -> Unit {
    val context = LocalContext.current
    val currentRepository by rememberUpdatedState(vpnRepository)
    val currentOnConsentResult by rememberUpdatedState(onConsentResult)
    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult(),
    ) {
        val permissionGranted = VpnConsentPolicy.permissionGranted(repositoryPermission = null) {
            VpnService.prepare(context) == null
        }
        currentOnConsentResult(VpnConsentPolicy.afterResult(permissionGranted))
    }

    return {
        val intentResult = runCatching {
            currentRepository?.consentIntentOrNull()
                ?: VpnService.prepare(context)
        }
        val consentIntent = intentResult.getOrNull()
        when {
            intentResult.isFailure -> {
                currentOnConsentResult(VpnConsentOutcome.NOT_GRANTED)
            }
            consentIntent == null -> {
                val permissionGranted = VpnConsentPolicy.permissionGranted(repositoryPermission = null) {
                    VpnService.prepare(context) == null
                }
                currentOnConsentResult(VpnConsentPolicy.afterResult(permissionGranted))
            }
            else -> {
                runCatching { launcher.launch(consentIntent) }
                    .onFailure { currentOnConsentResult(VpnConsentOutcome.NOT_GRANTED) }
            }
        }
    }
}

/**
 * Plain-language explanation shown immediately before Android's VPN consent
 * dialog. The native system dialog remains the authority for granting consent.
 */
@Composable
fun VpnConsentModal(
    visible: Boolean,
    onConfirm: () -> Unit,
    onCancel: () -> Unit,
) {
    if (!visible) return

    Dialog(
        onDismissRequest = onCancel,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        FocusFlowModalCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            radius = 24.dp,
            contentPadding = 24.dp,
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(RefBlue.copy(alpha = 0.14f))
                    .align(Alignment.CenterHorizontally),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Outlined.Shield, contentDescription = null, tint = RefBlue, modifier = Modifier.size(32.dp))
            }
            Text(
                stringResource(R.string.vc_title),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp),
                color = RefText,
                fontSize = 18.scaledSp,
                fontWeight = FontWeight.Bold,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            )
            Text(
                stringResource(R.string.vc_intro),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp),
                color = RefSecondary,
                fontSize = 13.scaledSp,
                lineHeight = 20.scaledSp,
            )
            Column(
                modifier = Modifier.padding(top = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                ConsentFact(
                    icon = Icons.Outlined.Lock,
                    text = stringResource(R.string.vc_fact1),
                )
                ConsentFact(
                    icon = Icons.Outlined.CheckCircle,
                    text = stringResource(R.string.vc_fact2),
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(RefCard)
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    Icon(Icons.Outlined.Info, contentDescription = null, tint = RefMuted, modifier = Modifier.size(18.dp))
                    Text(
                        stringResource(R.string.vc_note),
                        color = RefSecondary,
                        fontSize = 13.scaledSp,
                        lineHeight = 20.scaledSp,
                    )
                }
            }
            FocusFlowPrimaryButton(
                text = stringResource(R.string.vc_ok),
                onClick = onConfirm,
                modifier = Modifier.padding(top = 16.dp),
            )
            FocusFlowSecondaryButton(
                text = stringResource(R.string.def_cancel),
                onClick = onCancel,
                modifier = Modifier.padding(top = 8.dp),
            )
        }
    }
}

@Composable
private fun ConsentFact(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    text: String,
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Icon(
            icon,
            contentDescription = null,
            tint = RefBlue,
        )
        Text(text, color = RefSecondary, fontSize = 13.scaledSp, lineHeight = 20.scaledSp)
    }
}