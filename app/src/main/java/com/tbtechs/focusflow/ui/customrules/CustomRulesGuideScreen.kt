package com.tbtechs.focusflow.ui.customrules

import com.tbtechs.focusflow.R
import androidx.compose.ui.res.stringResource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.tbtechs.focusflow.enforcement.customrules.CustomScreenRules
import com.tbtechs.focusflow.ui.home.FocusFlowInternalHeader
import com.tbtechs.focusflow.ui.support.GuideArticleSection
import com.tbtechs.focusflow.ui.support.GuideCallout
import com.tbtechs.focusflow.ui.support.GuideCodeBlock
import com.tbtechs.focusflow.ui.support.GuideFacts
import com.tbtechs.focusflow.ui.theme.DarkBackground
import com.tbtechs.focusflow.ui.theme.DarkTextPrimary
import com.tbtechs.focusflow.ui.theme.DarkTextSecondary
import com.tbtechs.focusflow.ui.theme.scaledSp

/**
 * Screen rules guide (beta), laid out like the FocusFlow file guide: how to do it yourself, and a
 * prompt to copy for an AI assistant that writes importable rules from an exported scan.
 */
@Composable
fun CustomRulesGuideScreen(onBack: () -> Unit) {
    val clipboard = LocalClipboardManager.current
    var copied by remember { mutableStateOf(false) }
    val prompt = remember {
        customRulesAgentPrompt(
            RulesGuideLimits(
                maxRules = CustomScreenRules.MAX_RULES,
                maxMatchers = CustomScreenRules.MAX_MATCHERS,
                maxFieldLength = CustomScreenRules.MAX_FIELD_LEN,
                maxImportChars = CustomScreenRules.MAX_IMPORT_CHARS,
                blockedPackages = CustomScreenRules.forbiddenPackages,
            ),
        )
    }

    Scaffold(
        containerColor = DarkBackground,
        contentWindowInsets = RuleScreenInsets,
        topBar = {
            FocusFlowInternalHeader(
                title = stringResource(R.string.crg_title),
                subtitle = stringResource(R.string.crc_beta),
                onBack = onBack,
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .ruleScreenBody(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            GuideCallout(stringResource(R.string.crc_beta), stringResource(R.string.crg_beta_note), highlighted = true)

            RuleCard {
                Text(
                    text = stringResource(R.string.crg_ai_t),
                    fontSize = 15.scaledSp,
                    color = DarkTextPrimary,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = stringResource(R.string.crg_ai_d),
                    fontSize = 12.scaledSp,
                    lineHeight = 18.scaledSp,
                    color = DarkTextSecondary,
                    modifier = Modifier.padding(top = 4.dp),
                )
                RuleButton(
                    text = stringResource(if (copied) R.string.crg_copied else R.string.crg_copy),
                    modifier = Modifier.padding(top = 8.dp),
                    onClick = {
                        clipboard.setText(AnnotatedString(prompt))
                        copied = true
                    },
                )
            }

            GuideArticleSection(stringResource(R.string.crg_s1)) {
                GuideFacts(rulesGuideStepsYou())
                Text(
                    stringResource(R.string.crg_good),
                    color = DarkTextSecondary,
                    fontSize = 13.scaledSp,
                )
                GuideFacts(rulesGuideGoodElements())
            }

            GuideArticleSection(stringResource(R.string.crg_s2)) {
                Text(
                    stringResource(R.string.crg_s2_intro),
                    color = DarkTextSecondary,
                    fontSize = 14.scaledSp,
                    lineHeight = 21.scaledSp,
                )
                GuideFacts(rulesGuideStepsAgent())
                GuideCallout(stringResource(R.string.crg_optional), stringResource(R.string.crg_agent_note))
                Text(
                    stringResource(R.string.crg_example_intro),
                    color = DarkTextSecondary,
                    fontSize = 13.scaledSp,
                )
                GuideCodeBlock(RULES_AGENT_EXAMPLE)
            }
        }
    }
}

@Composable
private fun item(@androidx.annotation.StringRes title: Int, @androidx.annotation.StringRes body: Int) =
    com.tbtechs.focusflow.ui.support.FocusFlowGuideItem(stringResource(title), stringResource(body))

@Composable
private fun rulesGuideStepsYou() = listOf(
    item(R.string.crg_y1_t, R.string.crg_y1_b),
    item(R.string.crg_y2_t, R.string.crg_y2_b),
    item(R.string.crg_y3_t, R.string.crg_y3_b),
)

@Composable
private fun rulesGuideGoodElements() = listOf(
    item(R.string.crg_g1_t, R.string.crg_g1_b),
    item(R.string.crg_g2_t, R.string.crg_g2_b),
    item(R.string.crg_g3_t, R.string.crg_g3_b),
    item(R.string.crg_g4_t, R.string.crg_g4_b),
    item(R.string.crg_g5_t, R.string.crg_g5_b),
)

@Composable
private fun rulesGuideStepsAgent() = listOf(
    item(R.string.crg_a1_t, R.string.crg_a1_b),
    item(R.string.crg_a2_t, R.string.crg_a2_b),
    item(R.string.crg_a3_t, R.string.crg_a3_b),
    item(R.string.crg_a4_t, R.string.crg_a4_b),
    item(R.string.crg_a5_t, R.string.crg_a5_b),
)
