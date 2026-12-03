package com.tbtechs.focusflow.ui.customrules

import com.tbtechs.focusflow.R
import androidx.compose.ui.res.stringResource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.tbtechs.focusflow.enforcement.customrules.CustomScreenRules
import com.tbtechs.focusflow.ui.home.FocusFlowInternalHeader
import com.tbtechs.focusflow.ui.theme.DarkBackground
import com.tbtechs.focusflow.ui.theme.DarkTextMuted
import com.tbtechs.focusflow.ui.theme.DarkTextPrimary
import com.tbtechs.focusflow.ui.theme.DarkTextSecondary
import com.tbtechs.focusflow.ui.theme.scaledSp

/**
 * Custom Screen Rules home. Holds the actions (my rules, add, import / export, guide); the rules
 * and their on/off switches live on [CustomRulesListScreen]. Reached from Settings and Defense.
 */
@Composable
fun CustomRulesScreen(
    viewModel: CustomRulesViewModel,
    onBack: () -> Unit,
    onOpenRules: () -> Unit,
    onOpenCapture: () -> Unit,
    onOpenEdit: () -> Unit,
    onOpenTransfer: () -> Unit,
    onOpenGuide: () -> Unit = {},
) {
    val rules by viewModel.rules.collectAsState()
    val atLimit = rules.size >= CustomScreenRules.MAX_RULES

    Scaffold(
        containerColor = DarkBackground,
        contentWindowInsets = RuleScreenInsets,
        topBar = {
            FocusFlowInternalHeader(
                title = stringResource(R.string.cr_title),
                onBack = onBack,
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .ruleScreenBody(padding)
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Spacer(modifier = Modifier.height(2.dp))

            RuleCard {
                Text(
                    text = stringResource(R.string.cr_hero_t),
                    fontSize = 15.scaledSp,
                    fontWeight = FontWeight.Bold,
                    color = DarkTextPrimary,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.cr_hero_b),
                    fontSize = 12.scaledSp,
                    lineHeight = 18.scaledSp,
                    color = DarkTextSecondary,
                )
            }

            RuleButton(
                text = stringResource(R.string.cr_my_rules_n, rules.size),
                onClick = onOpenRules,
            )
            RuleButton(
                text = stringResource(R.string.cr_add_screen),
                filled = false,
                enabled = !atLimit,
                onClick = {
                    viewModel.startDraft(null)
                    viewModel.clearCapture()
                    onOpenCapture()
                },
            )
            RuleButton(
                text = stringResource(R.string.cr_add_manual),
                filled = false,
                enabled = !atLimit,
                onClick = {
                    viewModel.startDraft(null)
                    onOpenEdit()
                },
            )
            RuleButton(
                text = stringResource(R.string.cr_import_export),
                filled = false,
                onClick = onOpenTransfer,
            )
            RuleButton(
                text = stringResource(R.string.cr_guide_btn),
                filled = false,
                onClick = onOpenGuide,
            )
            if (atLimit) {
                Text(
                    text = stringResource(R.string.cr_limit_msg, CustomScreenRules.MAX_RULES),
                    fontSize = 12.scaledSp,
                    color = DarkTextMuted,
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
