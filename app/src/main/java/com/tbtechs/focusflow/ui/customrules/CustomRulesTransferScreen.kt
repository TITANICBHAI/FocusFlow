package com.tbtechs.focusflow.ui.customrules

import com.tbtechs.focusflow.R
import androidx.compose.ui.res.stringResource
import android.content.Intent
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.tbtechs.focusflow.enforcement.customrules.ImportResult
import com.tbtechs.focusflow.ui.home.FocusFlowInternalHeader
import com.tbtechs.focusflow.ui.theme.DarkBackground
import com.tbtechs.focusflow.ui.theme.DarkTextMuted
import com.tbtechs.focusflow.ui.theme.DarkTextPrimary
import com.tbtechs.focusflow.ui.theme.DarkTextSecondary
import com.tbtechs.focusflow.ui.theme.scaledSp

/** Export the rules as text and import rules from text, all on one screen. */
@Composable
fun CustomRulesTransferScreen(
    viewModel: CustomRulesViewModel,
    onBack: () -> Unit,
    onOpenRules: () -> Unit = {},
) {
    val rules by viewModel.rules.collectAsState()
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val exportText = remember(rules) { viewModel.exportJson() }

    // A very long paste is not kept across a screen rotation or app switch: the saved state of a
    // screen is small, and losing a huge paste is better than crashing when the app is backgrounded.
    var importText by rememberSaveable(stateSaver = ImportTextSaver) { mutableStateOf("") }
    var imported by remember { mutableStateOf(false) }
    var preview by remember { mutableStateOf<ImportResult?>(null) }
    var message by remember { mutableStateOf<String?>(null) }
    var copied by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = DarkBackground,
        contentWindowInsets = RuleScreenInsets,
        topBar = {
            FocusFlowInternalHeader(
                title = stringResource(R.string.crx_title),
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

            // ── Export ──
            RuleCard {
                Text(
                    text = stringResource(R.string.crx_export_h),
                    fontSize = 11.scaledSp,
                    fontWeight = FontWeight.Bold,
                    color = DarkTextMuted,
                )
                Spacer(modifier = Modifier.height(8.dp))
                if (rules.isEmpty()) {
                    Text(
                        text = stringResource(R.string.crx_none_export),
                        fontSize = 13.scaledSp,
                        color = DarkTextSecondary,
                    )
                } else {
                    Text(
                        text = stringResource(if (rules.size == 1) R.string.crx_export_note_one else R.string.crx_export_note_many, rules.size),
                        fontSize = 12.scaledSp,
                        lineHeight = 18.scaledSp,
                        color = DarkTextSecondary,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    RuleTextField(
                        value = exportText,
                        label = stringResource(R.string.crx_rules_json),
                        singleLine = false,
                        minLines = 4,
                        maxLines = 8,
                        readOnly = true,
                        onValueChange = {},
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    RuleButton(
                        text = stringResource(if (copied) R.string.crx_copied else R.string.crx_copy),
                        filled = false,
                        onClick = {
                            clipboard.setText(AnnotatedString(exportText))
                            copied = true
                        },
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    RuleButton(
                        text = stringResource(R.string.crx_share),
                        filled = false,
                        onClick = {
                            val send = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, exportText)
                            }
                            context.startActivity(Intent.createChooser(send, context.getString(R.string.crx_share_chooser)))
                        },
                    )
                }
            }

            // ── Import ──
            RuleCard {
                Text(
                    text = stringResource(R.string.crx_import_h),
                    fontSize = 11.scaledSp,
                    fontWeight = FontWeight.Bold,
                    color = DarkTextMuted,
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.crx_import_warn),
                    fontSize = 12.scaledSp,
                    lineHeight = 18.scaledSp,
                    color = DarkTextSecondary,
                )
                Spacer(modifier = Modifier.height(8.dp))
                RuleTextField(
                    value = importText,
                    label = stringResource(R.string.crx_paste_label),
                    singleLine = false,
                    minLines = 4,
                    maxLines = 8,
                    onValueChange = {
                        importText = it
                        preview = null
                        message = null
                        imported = false
                    },
                )
                Spacer(modifier = Modifier.height(8.dp))
                RuleButton(
                    text = stringResource(R.string.crx_paste_clip),
                    filled = false,
                    onClick = {
                        val pasted = clipboard.getText()?.text.orEmpty()
                        if (pasted.isBlank()) {
                            message = context.getString(R.string.crx_clip_empty)
                        } else {
                            importText = pasted
                            message = null
                            imported = false
                            // Show what would happen straight away, so pasting is one tap.
                            preview = viewModel.previewImport(pasted)
                        }
                    },
                )
                Spacer(modifier = Modifier.height(8.dp))
                RuleButton(
                    text = stringResource(R.string.crx_preview),
                    filled = false,
                    enabled = importText.isNotBlank(),
                    onClick = {
                        message = null
                        preview = viewModel.previewImport(importText)
                    },
                )

                val result = preview
                if (result != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    if (result.accepted.isNotEmpty()) {
                        Text(
                            text = stringResource(R.string.crx_can_import),
                            fontSize = 13.scaledSp,
                            fontWeight = FontWeight.SemiBold,
                            color = DarkTextPrimary,
                        )
                        result.accepted.forEach { r ->
                            Text(
                                text = "• ${r.name} (${r.packageName})",
                                fontSize = 12.scaledSp,
                                color = DarkTextSecondary,
                            )
                        }
                    }
                    if (result.duplicates.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = stringResource(R.string.crx_already_skipped),
                            fontSize = 13.scaledSp,
                            fontWeight = FontWeight.SemiBold,
                            color = DarkTextPrimary,
                        )
                        result.duplicates.forEach { reason ->
                            Text(
                                text = "• $reason",
                                fontSize = 12.scaledSp,
                                color = DarkTextSecondary,
                            )
                        }
                    }
                    if (result.rejected.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = stringResource(R.string.crx_cant_import),
                            fontSize = 13.scaledSp,
                            fontWeight = FontWeight.SemiBold,
                            color = RuleDanger,
                        )
                        result.rejected.forEach { reason ->
                            Text(
                                text = "• $reason",
                                fontSize = 12.scaledSp,
                                color = DarkTextSecondary,
                            )
                        }
                    }
                    if (result.accepted.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        RuleButton(
                            text = stringResource(if (result.accepted.size == 1) R.string.crx_import_n_one else R.string.crx_import_n_many, result.accepted.size),
                            onClick = {
                                val done = viewModel.import(importText)
                                val n = done.accepted.size
                                val skipped = done.duplicates.size
                                val skippedNote = if (skipped > 0) " " + context.getString(R.string.crx_skipped_note, skipped) else ""
                                message = if (n == 0) {
                                    context.getString(if (skipped > 0) R.string.crx_nothing_new else R.string.crx_nothing_imported)
                                } else {
                                    context.getString(if (n == 1) R.string.crx_imported_one else R.string.crx_imported_many, n, skippedNote)
                                }
                                preview = null
                                importText = ""
                                imported = n > 0
                            },
                        )
                    }
                }
                message?.let {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = it, fontSize = 13.scaledSp, color = DarkTextPrimary)
                }
                if (imported) {
                    Spacer(modifier = Modifier.height(8.dp))
                    RuleButton(text = stringResource(R.string.crx_open_rules), onClick = onOpenRules)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

private val ImportTextSaver = androidx.compose.runtime.saveable.Saver<String, String>(
    save = { if (it.length <= 50_000) it else "" },
    restore = { it },
)
