package com.tbtechs.focusflow.ui.permissions

import com.tbtechs.focusflow.R
import androidx.compose.ui.res.stringResource
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.OpenInNew
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tbtechs.focusflow.data.repository.UsageStatsRepository
import com.tbtechs.focusflow.ui.home.FocusFlowInternalCard
import com.tbtechs.focusflow.ui.home.FocusFlowPrimaryButton
import com.tbtechs.focusflow.ui.home.FocusFlowSecondaryButton
import com.tbtechs.focusflow.ui.theme.scaledSp
import kotlinx.coroutines.launch

@Composable
fun RestrictedSettingsBanner(forceVisible: Boolean? = null) {
    val context = LocalContext.current
    val owner = LocalLifecycleOwner.current
    var restricted by remember { mutableStateOf(false) }
    var installer by remember { mutableStateOf<String?>(null) }
    var expanded by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    fun refresh() {
        scope.launch {
            val repository = UsageStatsRepository(context)
            restricted = repository.isRestrictedSettingsBlocked()
            installer = repository.getInstallerPackage()
        }
    }
    LaunchedEffect(Unit) {
        refresh()
    }
    DisposableEffect(owner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) refresh()
        }
        owner.lifecycle.addObserver(observer)
        onDispose { owner.lifecycle.removeObserver(observer) }
    }
    if (!(forceVisible ?: restricted)) return
    FocusFlowInternalCard(
        modifier = Modifier.fillMaxWidth(),
        radius = 16.dp,
        contentPadding = 12.dp,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row {
                androidx.compose.foundation.layout.Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(androidx.compose.foundation.shape.CircleShape)
                        .background(com.tbtechs.focusflow.ui.home.RefBlue.copy(alpha = 0.15f)),
                    contentAlignment = androidx.compose.ui.Alignment.Center,
                ) {
                    Icon(Icons.Outlined.Lock, contentDescription = null, modifier = Modifier.size(20.dp))
                }
                Column(modifier = Modifier.padding(start = 12.dp).weight(1f)) {
                    Text(stringResource(R.string.rs_title), fontSize = 15.scaledSp, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
                    Text(stringResource(R.string.rs_sub), fontSize = 11.scaledSp)
                }
            }
            Text(
                stringResource(R.string.rs_explain) +
                    (installerLabel(installer)?.let { " $it" } ?: ""),
                fontSize = 11.scaledSp,
                lineHeight = 17.scaledSp,
            )
            Text(stringResource(R.string.rs_quickfix), fontSize = 13.scaledSp, fontWeight = FontWeight.SemiBold)
            Text(
                stringResource(R.string.rs_steps),
                fontSize = 11.scaledSp,
                lineHeight = 17.scaledSp,
            )
            FocusFlowPrimaryButton(
                text = stringResource(R.string.rs_open_info),
                icon = Icons.Outlined.OpenInNew,
                onClick = {
                    scope.launch {
                        UsageStatsRepository(context).openAppInfoSettings()
                    }
                },
            )
            FocusFlowSecondaryButton(
                text = stringResource(if (expanded) R.string.rs_hide else R.string.rs_why),
                icon = if (expanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                onClick = { expanded = !expanded },
            )
            if (expanded) {
                Text(stringResource(R.string.rs_h1), fontSize = 13.scaledSp, fontWeight = FontWeight.SemiBold)
                Text(
                    stringResource(R.string.rs_p1),
                )
                Text(stringResource(R.string.rs_h2), fontSize = 13.scaledSp, fontWeight = FontWeight.SemiBold)
                Text(
                    stringResource(R.string.rs_p2),
                )
                Text(stringResource(R.string.rs_h3), fontSize = 13.scaledSp, fontWeight = FontWeight.SemiBold)
                Text(
                    stringResource(R.string.rs_p3),
                )
            }
        }
    }
}

@Composable
private fun installerLabel(packageName: String?): String? {
    val store = when (packageName) {
        "com.sec.android.app.samsungapps" -> "Samsung Galaxy Store"
        "com.heytap.market", "com.oppo.market" -> "Oppo App Market"
        "com.xiaomi.market" -> "Xiaomi GetApps"
        "com.bbk.appstore" -> "Vivo App Store"
        "com.huawei.appmarket" -> "Huawei AppGallery"
        "cm.aptoide.pt", "com.aptoide.uploader" -> "Aptoide"
        "com.uptodown.installer", "com.uptodown" -> "Uptodown"
        "org.fdroid.fdroid" -> "F-Droid"
        else -> null
    }
    return when (packageName) {
        null -> stringResource(R.string.rs_inst_unknown)
        "com.android.vending", "com.google.android.feedback" -> null
        "com.android.packageinstaller",
        "com.google.android.packageinstaller",
        "com.samsung.android.packageinstaller" -> stringResource(R.string.rs_inst_apk)
        else -> stringResource(R.string.rs_inst_via, store ?: packageName)
    }
}
