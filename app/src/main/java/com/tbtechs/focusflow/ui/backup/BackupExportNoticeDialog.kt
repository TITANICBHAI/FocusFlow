package com.tbtechs.focusflow.ui.backup

import com.tbtechs.focusflow.R
import androidx.compose.ui.res.stringResource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.tbtechs.focusflow.ui.theme.BrandPrimary
import com.tbtechs.focusflow.ui.theme.DarkCard
import com.tbtechs.focusflow.ui.theme.DarkTextPrimary
import com.tbtechs.focusflow.ui.theme.DarkTextSecondary
import com.tbtechs.focusflow.ui.theme.scaledSp

@Composable
internal fun BackupExportNoticeDialog(
    state: ExportState,
    onDismiss: () -> Unit,
    onReset: () -> Unit,
    onExportWithoutImages: (String) -> Unit,
) {
    AlertDialog(
        onDismissRequest = {
            onDismiss()
            onReset()
        },
        containerColor = DarkCard,
        titleContentColor = DarkTextPrimary,
        textContentColor = DarkTextSecondary,
        title = {
            Text(
                when (state) {
                    is ExportState.Success -> stringResource(R.string.be_title_ok)
                    is ExportState.TooLarge -> stringResource(R.string.be_title_big)
                    else -> stringResource(R.string.be_title_fail)
                },
                fontWeight = FontWeight.Bold,
            )
        },
        text = {
            when (state) {
                is ExportState.Success ->
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(stringResource(R.string.be_saved, exportContainerLabel(state.containerDescription)))
                        state.warnings.forEach { warning ->
                            Text(
                                text = warning,
                                color = DarkTextSecondary,
                                fontSize = 13.scaledSp,
                                lineHeight = 19.scaledSp,
                            )
                        }
                    }
                is ExportState.Error ->
                    Text(
                        text = state.message,
                        modifier = Modifier
                            .heightIn(max = 180.dp)
                            .verticalScroll(rememberScrollState()),
                    )
                is ExportState.TooLarge ->
                    Text(stringResource(R.string.be_big_msg))
                else -> Unit
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (state is ExportState.TooLarge) {
                        onDismiss()
                        onExportWithoutImages(state.uri)
                    } else {
                        onDismiss()
                        onReset()
                    }
                },
            ) {
                Text(
                    stringResource(if (state is ExportState.TooLarge) R.string.be_noimg_btn else R.string.def_ok),
                    color = BrandPrimary,
                )
            }
        },
        dismissButton = if (state is ExportState.TooLarge) {
            {
                TextButton(
                    onClick = {
                        onDismiss()
                        onReset()
                    },
                ) { Text(stringResource(R.string.def_cancel), color = DarkTextSecondary) }
            }
        } else {
            null
        },
    )
}

/** The view-model reports the container as a fixed English descriptor; map the known ones to translated text. */
@Composable
private fun exportContainerLabel(description: String): String = when (description) {
    "JSON backup" -> stringResource(R.string.be_c_json)
    "JSON file (no images)" -> stringResource(R.string.be_c_json_noimg)
    "ZIP bundle (includes images)" -> stringResource(R.string.be_c_zip)
    else -> description
}
