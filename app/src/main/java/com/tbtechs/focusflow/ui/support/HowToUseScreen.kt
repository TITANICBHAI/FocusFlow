package com.tbtechs.focusflow.ui.support

import com.tbtechs.focusflow.R

import androidx.compose.ui.res.stringResource

import androidx.annotation.StringRes

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.KeyboardArrowUp
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.VpnKey
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tbtechs.focusflow.ui.theme.BrandPrimary
import com.tbtechs.focusflow.ui.theme.DarkBackground
import com.tbtechs.focusflow.ui.theme.DarkBorder
import com.tbtechs.focusflow.ui.theme.DarkCard
import com.tbtechs.focusflow.ui.theme.DarkTextMuted
import com.tbtechs.focusflow.ui.theme.DarkTextPrimary
import com.tbtechs.focusflow.ui.theme.DarkTextSecondary
import com.tbtechs.focusflow.ui.theme.LocalFocusFlowDimensions
import com.tbtechs.focusflow.ui.theme.scaledSp

data class GuideStep(
    @StringRes val heading: Int,
    @StringRes val body: Int,
    val destination: String? = null,
    @StringRes val destinationLabel: Int? = null,
)

data class GuideSection(
    @StringRes val title: Int,
    val icon: ImageVector,
    val iconBg: Color,
    val iconTint: Color,
    val steps: List<GuideStep>,
)

internal val GUIDE = listOf(
    GuideSection(
        R.string.gd_s1_t,
        Icons.Outlined.Layers,
        Color(0xFF1E1B4B),
        Color(0xFF818CF8),
        listOf(
            GuideStep(R.string.gd_s1_1_h, R.string.gd_s1_1_b),
            GuideStep(R.string.gd_s1_2_h, R.string.gd_s1_2_b),
            GuideStep(R.string.gd_s1_3_h, R.string.gd_s1_3_b),
            GuideStep(R.string.gd_s1_4_h, R.string.gd_s1_4_b),
            GuideStep(R.string.gd_s1_5_h, R.string.gd_s1_5_b),
            GuideStep(R.string.gd_s1_6_h, R.string.gd_s1_6_b),
        ),
    ),
    GuideSection(
        R.string.gd_s2_t,
        Icons.Outlined.Security,
        Color(0xFF450A0A),
        Color(0xFFF87171),
        listOf(
            GuideStep(R.string.gd_s2_1_h, R.string.gd_s2_1_b),
            GuideStep(R.string.gd_s2_2_h, R.string.gd_s2_2_b),
            GuideStep(R.string.gd_s2_3_h, R.string.gd_s2_3_b),
            GuideStep(R.string.gd_s2_4_h, R.string.gd_s2_4_b),
            GuideStep(R.string.gd_s2_5_h, R.string.gd_s2_5_b),
        ),
    ),
    GuideSection(
        R.string.gd_s3_t,
        Icons.Outlined.Lock,
        Color(0xFF451A03),
        Color(0xFFFBBF24),
        listOf(
            GuideStep(R.string.gd_s3_1_h, R.string.gd_s3_1_b),
            GuideStep(R.string.gd_s3_2_h, R.string.gd_s3_2_b),
            GuideStep(R.string.gd_s3_3_h, R.string.gd_s3_3_b),
            GuideStep(R.string.gd_s3_4_h, R.string.gd_s3_4_b),
        ),
    ),
    GuideSection(
        R.string.gd_s4_t,
        Icons.Outlined.VpnKey,
        Color(0xFF2E1065),
        Color(0xFFC084FC),
        listOf(
            GuideStep(R.string.gd_s4_1_h, R.string.gd_s4_1_b),
            GuideStep(R.string.gd_s4_2_h, R.string.gd_s4_2_b),
            GuideStep(R.string.gd_s4_3_h, R.string.gd_s4_3_b),
            GuideStep(R.string.gd_s4_4_h, R.string.gd_s4_4_b),
            GuideStep(R.string.gd_s4_5_h, R.string.gd_s4_5_b),
        ),
    ),
    GuideSection(
        R.string.gd_s5_t,
        Icons.Outlined.Tune,
        Color(0xFF042F2E),
        Color(0xFF2DD4BF),
        listOf(
            GuideStep(R.string.gd_s5_1_h, R.string.gd_s5_1_b),
            GuideStep(R.string.gd_s5_2_h, R.string.gd_s5_2_b),
            GuideStep(R.string.gd_s5_3_h, R.string.gd_s5_3_b),
            GuideStep(R.string.gd_s5_4_h, R.string.gd_s5_4_b),
            GuideStep(R.string.gd_s5_5_h, R.string.gd_s5_5_b),
        ),
    ),
    GuideSection(
        R.string.gd_s6_t,
        Icons.Outlined.Layers,
        Color(0xFF082F49),
        Color(0xFF38BDF8),
        listOf(
            GuideStep(
                R.string.gd_s6_1_h,
                R.string.gd_s6_1_b,
            ),
            GuideStep(
                R.string.gd_s6_2_h,
                R.string.gd_s6_2_b,
            ),
            GuideStep(
                R.string.gd_s6_3_h,
                R.string.gd_s6_3_b,
            ),
            GuideStep(
                R.string.gd_s6_4_h,
                R.string.gd_s6_4_b,
            ),
            GuideStep(
                R.string.gd_s6_5_h,
                R.string.gd_s6_5_b,
            ),
        ),
    ),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HowToUseScreen(
    isOnboarding: Boolean = false,
    onBack: () -> Unit,
    onGetStarted: () -> Unit,
    additionalSections: List<GuideSection> = emptyList(),
    additionalNote: String? = null,
    onOpenRoute: (String) -> Unit = {},
) {
    val dimensions = LocalFocusFlowDimensions.current
    var expanded by remember { mutableStateOf<Int?>(null) }
    val sections = remember(additionalSections) { GUIDE + additionalSections }
    if (isOnboarding) {
        BackHandler { onGetStarted() }
    }

    Scaffold(
        containerColor = DarkBackground,
        topBar = {
            TopAppBar(
                title = {},
                navigationIcon = {
                    if (!isOnboarding) {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = stringResource(R.string.perm_back), tint = DarkTextPrimary)
                        }
                    }
                },
                actions = {
                    if (isOnboarding) {
                        TextButton(onClick = onGetStarted) {
                            Text(
                                text = stringResource(R.string.htu_skip),
                                fontSize = 14.scaledSp,
                                fontWeight = FontWeight.SemiBold,
                                color = DarkTextSecondary,
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = DarkBackground),
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = dimensions.screenPadding)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(dimensions.sectionSpacing),
        ) {
            // Header Section matching 2.jpg
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = stringResource(if (isOnboarding) R.string.htu_welcome else R.string.htu_title),
                    fontSize = 24.scaledSp,
                    fontWeight = FontWeight.Bold,
                    color = DarkTextPrimary,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = stringResource(if (isOnboarding) R.string.htu_sub_onboarding else R.string.htu_sub),
                    fontSize = 14.scaledSp,
                    color = DarkTextSecondary,
                    textAlign = TextAlign.Center,
                )
            }

            if (!additionalNote.isNullOrBlank()) {
                Text(
                    text = additionalNote,
                    fontSize = 12.scaledSp,
                    lineHeight = 17.scaledSp,
                    color = DarkTextMuted,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            // 5 Accordion Cards matching 2.jpg
            sections.forEachIndexed { index, section ->
                val isOpen = expanded == index
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(DarkCard)
                        .border(1.dp, DarkBorder, RoundedCornerShape(16.dp))
                        .clickable { expanded = if (isOpen) null else index }
                        .padding(16.dp),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            // Icon Badge
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(section.iconBg),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = section.icon,
                                    contentDescription = null,
                                    tint = section.iconTint,
                                    modifier = Modifier.size(22.dp),
                                )
                            }

                            // Title
                            Text(
                                text = stringResource(section.title),
                                fontSize = 16.scaledSp,
                                fontWeight = FontWeight.Bold,
                                color = DarkTextPrimary,
                                modifier = Modifier.weight(1f),
                            )

                            // Chevron
                            Icon(
                                imageVector = if (isOpen) Icons.Outlined.KeyboardArrowUp else Icons.Outlined.KeyboardArrowDown,
                                contentDescription = stringResource(if (isOpen) R.string.htu_collapse else R.string.htu_expand),
                                tint = DarkTextMuted,
                                modifier = Modifier.size(22.dp),
                            )
                        }

                        if (isOpen) {
                            HorizontalDivider(color = DarkBorder)
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                section.steps.forEachIndexed { stepIndex, step ->
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        verticalAlignment = Alignment.Top,
                                    ) {
                                        Text(
                                            text = "${stepIndex + 1}.",
                                            fontSize = 14.scaledSp,
                                            fontWeight = FontWeight.Bold,
                                            color = BrandPrimary,
                                        )
                                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                            Text(
                                                text = stringResource(step.heading),
                                                fontSize = 14.scaledSp,
                                                fontWeight = FontWeight.Bold,
                                                color = DarkTextPrimary,
                                            )
                                            Text(
                                                text = stringResource(step.body),
                                                fontSize = 13.scaledSp,
                                                lineHeight = 18.scaledSp,
                                                color = DarkTextSecondary,
                                            )
                                            val destination = step.destination
                                            val destinationLabel = step.destinationLabel?.let { stringResource(it) }
                                            if (destination != null && destinationLabel != null) {
                                                TextButton(onClick = { onOpenRoute(destination) }) {
                                                    Text(
                                                        text = destinationLabel,
                                                        fontSize = 13.scaledSp,
                                                        fontWeight = FontWeight.SemiBold,
                                                        color = BrandPrimary,
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Bottom CTA Button matching 2.jpg
            if (isOnboarding) {
                Button(
                    onClick = onGetStarted,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BrandPrimary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.htu_start),
                            fontSize = 16.scaledSp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                        )
                        Icon(
                            Icons.AutoMirrored.Outlined.ArrowForward,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
