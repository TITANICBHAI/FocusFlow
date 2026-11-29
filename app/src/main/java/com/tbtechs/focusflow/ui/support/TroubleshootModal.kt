package com.tbtechs.focusflow.ui.support

import androidx.annotation.StringRes
import com.tbtechs.focusflow.R
import androidx.compose.ui.res.stringResource
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Accessibility
import androidx.compose.material.icons.outlined.Alarm
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.BatteryChargingFull
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.tbtechs.focusflow.ui.permissions.PermissionId

private data class TroubleshootBrand(
    val id: String,
    val label: String,
)

private val brands = listOf(
    TroubleshootBrand("samsung", "Samsung"),
    TroubleshootBrand("xiaomi", "Xiaomi / MIUI"),
    TroubleshootBrand("oneplus", "OnePlus"),
    TroubleshootBrand("realme", "Realme / Oppo"),
    TroubleshootBrand("stock", "Stock Android"),
)

private val tips: Map<String, Map<PermissionId, List<Int>>> = mapOf(
    "samsung" to mapOf(
        PermissionId.ACCESSIBILITY to listOf(
            R.string.ts_00,
            R.string.ts_01,
            R.string.ts_02,
            R.string.ts_03,
            R.string.ts_04,
        ),
        PermissionId.USAGE to listOf(
            R.string.ts_05,
            R.string.ts_06,
            R.string.ts_02,
            R.string.ts_07,
        ),
        PermissionId.BATTERY to listOf(
            R.string.ts_08,
            R.string.ts_09,
            R.string.ts_10,
            R.string.ts_11,
        ),
        PermissionId.NOTIFICATIONS to listOf(
            R.string.ts_12,
            R.string.ts_13,
            R.string.ts_14,
        ),
        PermissionId.DEVICE_ADMIN to listOf(
            R.string.ts_15,
            R.string.ts_16,
            R.string.ts_17,
        ),
        PermissionId.OVERLAY to listOf(
            R.string.ts_18,
            R.string.ts_02,
            R.string.ts_19,
        ),
    ),
    "xiaomi" to mapOf(
        PermissionId.ACCESSIBILITY to listOf(
            R.string.ts_20,
            R.string.ts_21,
            R.string.ts_22,
            R.string.ts_23,
        ),
        PermissionId.USAGE to listOf(
            R.string.ts_24,
            R.string.ts_25,
            R.string.ts_02,
            R.string.ts_26,
        ),
        PermissionId.BATTERY to listOf(
            R.string.ts_27,
            R.string.ts_28,
            R.string.ts_29,
            R.string.ts_30,
        ),
        PermissionId.NOTIFICATIONS to listOf(
            R.string.ts_31,
            R.string.ts_32,
        ),
        PermissionId.DEVICE_ADMIN to listOf(
            R.string.ts_33,
            R.string.ts_34,
        ),
        PermissionId.OVERLAY to listOf(
            R.string.ts_35,
            R.string.ts_36,
            R.string.ts_37,
        ),
    ),
    "oneplus" to mapOf(
        PermissionId.ACCESSIBILITY to listOf(
            R.string.ts_20,
            R.string.ts_38,
            R.string.ts_39,
        ),
        PermissionId.USAGE to listOf(
            R.string.ts_40,
            R.string.ts_41,
        ),
        PermissionId.BATTERY to listOf(
            R.string.ts_42,
            R.string.ts_43,
            R.string.ts_44,
        ),
        PermissionId.NOTIFICATIONS to listOf(
            R.string.ts_45,
            R.string.ts_46,
        ),
        PermissionId.DEVICE_ADMIN to listOf(
            R.string.ts_47,
            R.string.ts_48,
        ),
        PermissionId.OVERLAY to listOf(
            R.string.ts_49,
            R.string.ts_50,
            R.string.ts_51,
        ),
    ),
    "realme" to mapOf(
        PermissionId.ACCESSIBILITY to listOf(
            R.string.ts_52,
            R.string.ts_53,
            R.string.ts_54,
        ),
        PermissionId.USAGE to listOf(
            R.string.ts_55,
            R.string.ts_56,
            R.string.ts_53,
        ),
        PermissionId.BATTERY to listOf(
            R.string.ts_57,
            R.string.ts_58,
            R.string.ts_59,
        ),
        PermissionId.NOTIFICATIONS to listOf(
            R.string.ts_60,
            R.string.ts_61,
            R.string.ts_62,
        ),
        PermissionId.DEVICE_ADMIN to listOf(
            R.string.ts_47,
            R.string.ts_63,
        ),
        PermissionId.OVERLAY to listOf(
            R.string.ts_49,
            R.string.ts_64,
        ),
    ),
    "stock" to mapOf(
        PermissionId.ACCESSIBILITY to listOf(
            R.string.ts_00,
            R.string.ts_01,
            R.string.ts_02,
            R.string.ts_65,
        ),
        PermissionId.USAGE to listOf(
            R.string.ts_66,
            R.string.ts_67,
            R.string.ts_68,
        ),
        PermissionId.BATTERY to listOf(
            R.string.ts_69,
            R.string.ts_70,
            R.string.ts_71,
        ),
        PermissionId.NOTIFICATIONS to listOf(
            R.string.ts_72,
            R.string.ts_73,
            R.string.ts_74,
        ),
        PermissionId.DEVICE_ADMIN to listOf(
            R.string.ts_75,
            R.string.ts_76,
            R.string.ts_77,
        ),
        PermissionId.OVERLAY to listOf(
            R.string.ts_78,
            R.string.ts_21,
        ),
    ),
)

@Composable
fun TroubleshootModal(
    visible: Boolean,
    permissionId: PermissionId,
    onClose: () -> Unit,
) {
    if (!visible) return

    var selectedBrand by remember { mutableStateOf("stock") }
    val permission = permissionInfo(permissionId)
    val selectedTips = tips[selectedBrand]?.get(permissionId).orEmpty().ifEmpty {
        listOf(R.string.ts_f1, R.string.ts_f2, R.string.ts_f3)
    }

    Dialog(
        onDismissRequest = onClose,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .padding(vertical = 24.dp),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp,
        ) {
            Column(
                modifier = Modifier.padding(bottom = 20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(permission.icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Text(
                        stringResource(R.string.ts_title, stringResource(permission.label)),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 10.dp),
                    )
                    IconButton(onClick = onClose) {
                        Icon(Icons.Outlined.Close, contentDescription = stringResource(R.string.ef_close))
                    }
                }
                Text(
                    stringResource(R.string.ts_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 20.dp),
                )
                LazyRow(
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(brands) { brand ->
                        FilterChip(
                            selected = selectedBrand == brand.id,
                            onClick = { selectedBrand = brand.id },
                            shape = RoundedCornerShape(12.dp),
                            label = { Text(brand.label) },
                        )
                    }
                }
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .weight(1f, fill = false),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(selectedTips) { tip ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.Top,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .background(
                                        MaterialTheme.colorScheme.primary,
                                        CircleShape,
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    "${selectedTips.indexOf(tip) + 1}",
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    style = MaterialTheme.typography.labelMedium,
                                )
                            }
                            Text(stringResource(tip), style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 4.dp)
                                .background(
                                    MaterialTheme.colorScheme.secondaryContainer,
                                    RoundedCornerShape(16.dp),
                                )
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.Top,
                        ) {
                            Icon(Icons.Outlined.Info, contentDescription = null)
                            Text(
                                stringResource(R.string.ts_note),
                                style = MaterialTheme.typography.bodySmall,
                            )
                        }
                    }
                }
                Button(
                    onClick = onClose,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .defaultMinSize(minHeight = 46.dp),
                ) {
                    Text(stringResource(R.string.ts_got_it), fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold)
                }
            }
        }
    }
}

private data class PermissionInfo(
    @StringRes val label: Int,
    val icon: ImageVector,
)

private fun permissionInfo(id: PermissionId): PermissionInfo = when (id) {
    PermissionId.ACCESSIBILITY -> PermissionInfo(R.string.perm_acc_title, Icons.Outlined.Accessibility)
    PermissionId.USAGE -> PermissionInfo(R.string.perm_use_title, Icons.Outlined.Analytics)
    PermissionId.BATTERY -> PermissionInfo(R.string.perm_bat_title, Icons.Outlined.BatteryChargingFull)
    PermissionId.NOTIFICATIONS -> PermissionInfo(R.string.perm_not_title, Icons.Outlined.Notifications)
    PermissionId.DEVICE_ADMIN -> PermissionInfo(R.string.perm_adm_title, Icons.Outlined.Security)
    PermissionId.OVERLAY -> PermissionInfo(R.string.perm_ovl_title, Icons.Outlined.Layers)
    PermissionId.MEDIA -> PermissionInfo(R.string.ts_media, Icons.Outlined.Layers)
    PermissionId.VPN -> PermissionInfo(R.string.ts_vpn, Icons.Outlined.Security)
    PermissionId.EXACT_ALARMS -> PermissionInfo(R.string.perm_alm_title, Icons.Outlined.Alarm)
    PermissionId.FULL_SCREEN_INTENT -> PermissionInfo(R.string.perm_fsi_title, Icons.Outlined.Alarm)
    PermissionId.LAUNCHER -> PermissionInfo(R.string.perm_lau_title, Icons.Outlined.Layers)
}