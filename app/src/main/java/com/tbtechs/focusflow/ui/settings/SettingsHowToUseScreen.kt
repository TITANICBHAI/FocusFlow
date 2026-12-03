package com.tbtechs.focusflow.ui.settings

import com.tbtechs.focusflow.R

import androidx.compose.ui.res.stringResource

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.VpnKey
import androidx.compose.ui.graphics.Color
import com.tbtechs.focusflow.ui.navigation.Routes
import com.tbtechs.focusflow.ui.support.GuideSection
import com.tbtechs.focusflow.ui.support.GuideStep
import com.tbtechs.focusflow.ui.support.HowToUseScreen

@androidx.compose.runtime.Composable
internal fun SettingsHowToUseScreen(
    onBack: () -> Unit,
    onOpenRoute: (String) -> Unit,
) {
    HowToUseScreen(
        isOnboarding = false,
        onBack = onBack,
        onGetStarted = {},
        additionalSections = GUARDED_ADJUSTMENT_GUIDE + TASK_PLAN_GUIDE,
        additionalNote = stringResource(R.string.gs_note),
        onOpenRoute = onOpenRoute,
    )
}

private val GUARDED_ADJUSTMENT_GUIDE = listOf(
    GuideSection(
        title = R.string.gs_s1_t,
        icon = Icons.Outlined.VpnKey,
        iconBg = Color(0xFF2E1065),
        iconTint = Color(0xFFC084FC),
        steps = listOf(
            GuideStep(
                heading = R.string.gs_s1_1_h,
                body = R.string.gs_s1_1_b,
                destination = Routes.FOCUS,
                destinationLabel = R.string.gs_go_1,
            ),
            GuideStep(
                heading = R.string.gs_s1_2_h,
                body = R.string.gs_s1_2_b,
                destination = Routes.DEFENSE,
                destinationLabel = R.string.gs_go_2,
            ),
            GuideStep(
                heading = R.string.gs_s1_3_h,
                body = R.string.gs_s1_3_b,
                destination = Routes.ACTIVE,
                destinationLabel = R.string.gs_go_3,
            ),
            GuideStep(
                heading = R.string.gs_s1_4_h,
                body = R.string.gs_s1_4_b,
                destination = Routes.SETTINGS,
                destinationLabel = R.string.gs_go_4,
            ),
            GuideStep(
                heading = R.string.gs_s1_5_h,
                body = R.string.gs_s1_5_b,
                destination = Routes.HOME,
                destinationLabel = R.string.gs_go_5,
            ),
        ),
    ),
    GuideSection(
        title = R.string.gs_s2_t,
        icon = Icons.Outlined.Apps,
        iconBg = Color(0xFF1E1B4B),
        iconTint = Color(0xFF818CF8),
        steps = listOf(
            GuideStep(
                heading = R.string.gs_s2_1_h,
                body = R.string.gs_s2_1_b,
                destination = Routes.ALWAYS_ON,
                destinationLabel = R.string.gs_go_6,
            ),
            GuideStep(
                heading = R.string.gs_s2_2_h,
                body = R.string.gs_s2_2_b,
                destination = Routes.KEYWORD_BLOCKER,
                destinationLabel = R.string.gs_go_7,
            ),
            GuideStep(
                heading = R.string.gs_s2_3_h,
                body = R.string.gs_s2_3_b,
                destination = Routes.VPN_BLOCK_LIST,
                destinationLabel = R.string.gs_go_8,
            ),
        ),
    ),
    GuideSection(
        title = R.string.gs_s3_t,
        icon = Icons.Outlined.CalendarMonth,
        iconBg = Color(0xFF451A03),
        iconTint = Color(0xFFFBBF24),
        steps = listOf(
            GuideStep(
                heading = R.string.gs_s3_1_h,
                body = R.string.gs_s3_1_b,
                destination = Routes.DEFENSE,
                destinationLabel = R.string.gs_go_9,
            ),
            GuideStep(
                heading = R.string.gs_s3_2_h,
                body = R.string.gs_s3_2_b,
                destination = Routes.DEFENSE,
                destinationLabel = R.string.gs_go_10,
            ),
            GuideStep(
                heading = R.string.gs_s3_3_h,
                body = R.string.gs_s3_3_b,
                destination = Routes.BLOCK_DEFENSE,
                destinationLabel = R.string.gs_go_11,
            ),
            GuideStep(
                heading = R.string.gs_s3_4_h,
                body = R.string.gs_s3_4_b,
                destination = Routes.ACTIVE,
                destinationLabel = R.string.gs_go_3,
            ),
        ),
    ),
    GuideSection(
        title = R.string.gs_s4_t,
        icon = Icons.Outlined.Security,
        iconBg = Color(0xFF042F2E),
        iconTint = Color(0xFF2DD4BF),
        steps = listOf(
            GuideStep(
                heading = R.string.gs_s4_1_h,
                body = R.string.gs_s4_1_b,
                destination = Routes.DEFENSE,
                destinationLabel = R.string.gs_go_2,
            ),
            GuideStep(
                heading = R.string.gs_s4_2_h,
                body = R.string.gs_s4_2_b,
                destination = Routes.PERMISSIONS,
                destinationLabel = R.string.gs_go_12,
            ),
            GuideStep(
                heading = R.string.gs_s4_3_h,
                body = R.string.gs_s4_3_b,
                destination = Routes.HOME_LAUNCHER_SETUP,
                destinationLabel = R.string.gs_go_13,
            ),
            GuideStep(
                heading = R.string.gs_s4_4_h,
                body = R.string.gs_s4_4_b,
                destination = Routes.PASSWORD_PROTECTION,
                destinationLabel = R.string.gs_go_14,
            ),
        ),
    ),
    GuideSection(
        title = R.string.gs_s5_t,
        icon = Icons.Outlined.Security,
        iconBg = Color(0xFF450A0A),
        iconTint = Color(0xFFF87171),
        steps = listOf(
            GuideStep(
                heading = R.string.gs_s5_1_h,
                body = R.string.gs_s5_1_b,
            ),
        ),
    ),
)

private val TASK_PLAN_GUIDE = listOf(
    GuideSection(
        title = R.string.gs_s6_t,
        icon = Icons.Outlined.CalendarMonth,
        iconBg = Color(0xFF082F49),
        iconTint = Color(0xFF38BDF8),
        steps = listOf(
            GuideStep(
                heading = R.string.gs_s6_1_h,
                body = R.string.gs_s6_1_b,
            ),
            GuideStep(
                heading = R.string.gs_s6_2_h,
                body = R.string.gs_s6_2_b,
            ),
            GuideStep(
                heading = R.string.gs_s6_3_h,
                body = R.string.gs_s6_3_b,
            ),
        ),
    ),
)