package com.tbtechs.focusflow.ui.permissions

import android.Manifest
import android.app.AppOpsManager
import android.app.NotificationManager
import android.app.admin.DevicePolicyManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.VpnService
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import androidx.annotation.StringRes
import androidx.core.app.NotificationManagerCompat
import com.tbtechs.focusflow.R
import com.tbtechs.focusflow.di.AppModule
import com.tbtechs.focusflow.data.repository.LauncherController
import com.tbtechs.focusflow.data.repository.UsageStatsRepository

enum class PermissionId {
    ACCESSIBILITY, USAGE, BATTERY, NOTIFICATIONS, DEVICE_ADMIN, OVERLAY, MEDIA, VPN, EXACT_ALARMS,
    FULL_SCREEN_INTENT, LAUNCHER,
}

enum class PermissionStatus { GRANTED, DENIED, UNKNOWN }

data class PermissionDefinition(
    val id: PermissionId,
    @StringRes val title: Int,
    @StringRes val description: Int,
    @StringRes val whyNeeded: Int,
    val brokenWithout: List<Int>,
    val optional: Boolean,
    @StringRes val actionLabel: Int,
)

private fun def(
    id: PermissionId,
    title: Int,
    description: Int,
    whyNeeded: Int,
    brokenWithout: List<Int>,
    optional: Boolean,
    actionLabel: Int,
) = PermissionDefinition(id, title, description, whyNeeded, brokenWithout, optional, actionLabel)

val permissionDefinitions = listOf(
    // Core protection paths are first. Overlay is required for the block screen
    // to appear above the app the user is trying to open.
    def(PermissionId.ACCESSIBILITY, R.string.perm_acc_title, R.string.perm_acc_desc, R.string.perm_acc_why, listOf(R.string.perm_acc_b1, R.string.perm_acc_b2, R.string.perm_acc_b3), false, R.string.perm_acc_action),
    def(PermissionId.USAGE, R.string.perm_use_title, R.string.perm_use_desc, R.string.perm_use_why, listOf(R.string.perm_use_b1, R.string.perm_use_b2, R.string.perm_use_b3), false, R.string.perm_use_action),
    def(PermissionId.OVERLAY, R.string.perm_ovl_title, R.string.perm_ovl_desc, R.string.perm_ovl_why, listOf(R.string.perm_ovl_b1, R.string.perm_ovl_b2), false, R.string.perm_ovl_action),

    // Helpful but optional protections. Keep Notifications immediately before
    // Device Admin so the everyday service requirement is easy to find.
    def(PermissionId.BATTERY, R.string.perm_bat_title, R.string.perm_bat_desc, R.string.perm_bat_why, listOf(R.string.perm_bat_b1, R.string.perm_bat_b2), true, R.string.perm_bat_action),
    def(PermissionId.EXACT_ALARMS, R.string.perm_alm_title, R.string.perm_alm_desc, R.string.perm_alm_why, listOf(R.string.perm_alm_b1), true, R.string.perm_alm_action),
    def(PermissionId.NOTIFICATIONS, R.string.perm_not_title, R.string.perm_not_desc, R.string.perm_not_why, listOf(R.string.perm_not_b1, R.string.perm_not_b2, R.string.perm_not_b3), true, R.string.perm_not_action),
    def(PermissionId.FULL_SCREEN_INTENT, R.string.perm_fsi_title, R.string.perm_fsi_desc, R.string.perm_fsi_why, listOf(R.string.perm_fsi_b1), true, R.string.perm_fsi_action),
    def(PermissionId.DEVICE_ADMIN, R.string.perm_adm_title, R.string.perm_adm_desc, R.string.perm_adm_why, listOf(R.string.perm_adm_b1), true, R.string.perm_adm_action),
    def(PermissionId.LAUNCHER, R.string.perm_lau_title, R.string.perm_lau_desc, R.string.perm_lau_why, listOf(R.string.perm_lau_b1, R.string.perm_lau_b2), true, R.string.perm_lau_action),
)

suspend fun checkPermission(context: Context, id: PermissionId): PermissionStatus = try {
    when (id) {
        PermissionId.ACCESSIBILITY -> if (UsageStatsRepository(context).hasAccessibilityPermission()) PermissionStatus.GRANTED else PermissionStatus.DENIED
        PermissionId.USAGE -> if (UsageStatsRepository(context).hasPermission()) PermissionStatus.GRANTED else PermissionStatus.DENIED
        PermissionId.BATTERY -> if (
            (context.getSystemService(Context.POWER_SERVICE) as PowerManager)
                .isIgnoringBatteryOptimizations(context.packageName)
        ) PermissionStatus.GRANTED else PermissionStatus.DENIED
        PermissionId.NOTIFICATIONS -> if (NotificationManagerCompat.from(context).areNotificationsEnabled()) PermissionStatus.GRANTED else PermissionStatus.DENIED
        PermissionId.OVERLAY -> if (LauncherController(context).hasOverlayPermission()) PermissionStatus.GRANTED else PermissionStatus.DENIED
        PermissionId.MEDIA -> {
            val permission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) Manifest.permission.READ_MEDIA_IMAGES else Manifest.permission.READ_EXTERNAL_STORAGE
            if (context.checkSelfPermission(permission) == PackageManager.PERMISSION_GRANTED) PermissionStatus.GRANTED else PermissionStatus.DENIED
        }
        PermissionId.VPN -> if (VpnService.prepare(context) == null) PermissionStatus.GRANTED else PermissionStatus.DENIED
        PermissionId.EXACT_ALARMS -> if (AppModule.alarmRepository.canScheduleExactAlarms()) PermissionStatus.GRANTED else PermissionStatus.DENIED
        PermissionId.FULL_SCREEN_INTENT -> if (AppModule.alarmRepository.canUseFullScreenIntent()) PermissionStatus.GRANTED else PermissionStatus.DENIED
        PermissionId.DEVICE_ADMIN -> {
            val manager = context.getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager
            val receiver = android.content.ComponentName(context, com.tbtechs.focusflow.enforcement.receivers.FocusDayDeviceAdminReceiver::class.java)
            if (manager.isAdminActive(receiver)) PermissionStatus.GRANTED else PermissionStatus.DENIED
        }
        PermissionId.LAUNCHER -> {
            val home = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
            val resolved = context.packageManager.resolveActivity(home, 0)
            if (resolved?.activityInfo?.packageName == context.packageName) PermissionStatus.GRANTED else PermissionStatus.DENIED
        }
    }
} catch (_: Exception) {
    PermissionStatus.UNKNOWN
}

suspend fun openPermissionSettings(context: Context, id: PermissionId) {
    when (id) {
        PermissionId.ACCESSIBILITY -> UsageStatsRepository(context).openAccessibilitySettings()
        PermissionId.USAGE -> UsageStatsRepository(context).openUsageAccessSettings()
        PermissionId.BATTERY -> UsageStatsRepository(context).openBatteryOptimizationSettings()
        PermissionId.DEVICE_ADMIN -> UsageStatsRepository(context).openDeviceAdminSettings()
        PermissionId.OVERLAY -> LauncherController(context).requestOverlayPermission()
        PermissionId.LAUNCHER -> context.startActivity(Intent(Settings.ACTION_HOME_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        PermissionId.NOTIFICATIONS -> context.startActivity(Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
            putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        })
        PermissionId.EXACT_ALARMS -> AppModule.alarmRepository.requestExactAlarmPermission()
        PermissionId.FULL_SCREEN_INTENT -> AppModule.alarmRepository.requestFullScreenIntentPermission()
        PermissionId.MEDIA, PermissionId.VPN -> Unit
    }
}
