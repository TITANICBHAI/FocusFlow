package com.tbtechs.focusflow.ui.keyword

import com.tbtechs.focusflow.R
import androidx.compose.ui.res.stringResource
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AddCircle
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.TextFields
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.annotation.StringRes
import androidx.compose.ui.platform.LocalContext
import com.tbtechs.focusflow.ui.SettingsViewModel
import com.tbtechs.focusflow.ui.defense.BlockedWordsModal
import com.tbtechs.focusflow.ui.home.FocusFlowInternalHeader
import com.tbtechs.focusflow.ui.theme.BrandPrimary
import com.tbtechs.focusflow.ui.theme.DarkBackground
import com.tbtechs.focusflow.ui.theme.DarkBorder
import com.tbtechs.focusflow.ui.theme.DarkCard
import com.tbtechs.focusflow.ui.theme.DarkSurfaceVariant
import com.tbtechs.focusflow.ui.theme.DarkTextMuted
import com.tbtechs.focusflow.ui.theme.DarkTextPrimary
import com.tbtechs.focusflow.ui.theme.DarkTextSecondary
import com.tbtechs.focusflow.ui.theme.scaledSp

private data class KeywordPreset(
    @StringRes val labelRes: Int,
    @StringRes val descriptionRes: Int,
    val words: List<String>,
)

/** A preset the user tapped, with its text already resolved for the confirmation dialog. */
private data class PendingPreset(
    val label: String,
    val description: String,
    val words: List<String>,
)

private val keywordPresets = listOf(
    KeywordPreset(
        R.string.kwb_p1,
        R.string.kwb_p1_d,
        listOf("breaking", "shocking", "must see", "gone wrong", "you wont believe", "controversy", "drama", "reaction"),
    ),
    KeywordPreset(
        R.string.kwb_p2,
        R.string.kwb_p2_d,
        listOf("cancelled", "feud", "expose", "beef", "callout", "roasted", "clapback", "tea"),
    ),
    KeywordPreset(
        R.string.kwb_p3,
        R.string.kwb_p3_d,
        listOf("short", "reel", "tiktok", "fyp", "viral", "trending", "compilation", "pov"),
    ),
    KeywordPreset(
        R.string.kwb_p4,
        R.string.kwb_p4_d,
        listOf("flash sale", "deal of the day", "limited time", "lightning deal", "cart", "buy now", "discount"),
    ),
    KeywordPreset(
        R.string.kwb_p5,
        R.string.kwb_p5_d,
        listOf("bet", "odds", "spin", "jackpot", "casino", "parlay", "wager", "free spins"),
    ),
    KeywordPreset(
        R.string.kwb_p6,
        R.string.kwb_p6_d,
        listOf("nsfw", "porn", "xxx", "onlyfans", "adult", "nude"),
    ),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KeywordBlockerScreen(
    settingsViewModel: SettingsViewModel = viewModel(factory = SettingsViewModel.Factory),
    onBack: () -> Unit = {},
) {
    val context = LocalContext.current
    val settings by settingsViewModel.settings.collectAsState()
    val words = settings.blockedWords
    val active = words.isNotEmpty()
    val locked = settings.standaloneBlockActive &&
        settings.standaloneBlockPackages.isNotEmpty() &&
        settings.standaloneBlockUntilMs > System.currentTimeMillis()
    var modalVisible by remember { mutableStateOf(false) }
    var confirmClear by remember { mutableStateOf(false) }
    var pinPrompt by remember { mutableStateOf(false) }
    var pin by remember { mutableStateOf("") }
    var pendingPreset by remember { mutableStateOf<PendingPreset?>(null) }

    fun clearWords() {
        if (settings.pinProtectionEnabled) {
            pinPrompt = true
        } else {
            settingsViewModel.setBlockedWords(emptyList())
        }
    }

    Scaffold(
        containerColor = DarkBackground,
        topBar = {
            FocusFlowInternalHeader(
                title = stringResource(R.string.kwb_title),
                onBack = onBack,
            )
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Spacer(modifier = Modifier.height(2.dp))
            }

            // Top Header Card matching 3e_6
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(DarkCard)
                        .border(1.dp, DarkBorder, RoundedCornerShape(16.dp))
                        .padding(12.dp),
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalAlignment = Alignment.Top,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(BrandPrimary.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                Icons.Outlined.TextFields,
                                contentDescription = null,
                                tint = BrandPrimary,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.kwb_head),
                                fontSize = 15.scaledSp,
                                fontWeight = FontWeight.Bold,
                                color = DarkTextPrimary,
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = stringResource(R.string.kwb_head_body),
                                fontSize = 11.scaledSp,
                                lineHeight = 18.scaledSp,
                                color = DarkTextSecondary,
                            )
                        }
                    }
                }
            }

            // Status Card
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(DarkCard)
                        .border(1.dp, DarkBorder, RoundedCornerShape(16.dp))
                        .padding(12.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                    .size(12.dp)
                                        .clip(CircleShape)
                                        .background(if (active) Color(0xFF10B981) else DarkTextMuted),
                                )
                                Text(
                                    text = stringResource(if (active) R.string.pp_active else R.string.kwb_inactive),
                                    fontSize = 15.scaledSp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (active) Color(0xFF34D399) else DarkTextSecondary,
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if (active) {
                                    stringResource(
                                        if (words.size == 1) R.string.kwb_n_one else R.string.kwb_n_many,
                                        words.size,
                                    )
                                } else {
                                    stringResource(R.string.kwb_empty)
                                },
                                fontSize = 11.scaledSp,
                                color = DarkTextSecondary,
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(DarkSurfaceVariant),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                Icons.Outlined.TextFields,
                                contentDescription = null,
                                tint = DarkTextSecondary,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }
            }

            // Action Button
            item {
                Button(
                    onClick = { modalVisible = true },
                    modifier = Modifier
                        .fillMaxWidth()
                    .height(46.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BrandPrimary),
                ) {
                    Icon(
                        if (active) Icons.Outlined.TextFields else Icons.Outlined.AddCircle,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                        tint = Color.White,
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(if (active) R.string.kwb_manage else R.string.kwb_add),
                        fontSize = 15.scaledSp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White,
                    )
                }
            }

            if (active && !locked) {
                item {
                    TextButton(
                        onClick = { confirmClear = true },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = stringResource(R.string.kwb_clear_link),
                            color = Color(0xFFEF4444),
                            fontSize = 13.scaledSp,
                        )
                    }
                }
            }

            if (locked) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFF451A03))
                            .border(1.dp, Color(0xFFF59E0B).copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                            .padding(10.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(Icons.Outlined.Lock, contentDescription = null, tint = Color(0xFFF59E0B), modifier = Modifier.size(16.dp))
                            Text(
                                stringResource(R.string.kwb_locked),
                                color = Color(0xFFFBBF24),
                                 fontSize = 11.scaledSp,
                            )
                        }
                    }
                }
            }

            // QUICK PRESETS Section Header
            item {
                Column(modifier = Modifier.padding(top = 8.dp)) {
                    Text(
                        text = stringResource(R.string.kwb_presets),
                    fontSize = 11.scaledSp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.scaledSp,
                        color = DarkTextSecondary,
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = stringResource(R.string.kwb_presets_hint),
                        fontSize = 12.scaledSp,
                        color = DarkTextMuted,
                    )
                }
            }

            // Preset Cards matching 3e_6
            items(keywordPresets) { preset ->
                val existing = words.map(String::lowercase).toSet()
                val additions = preset.words.filterNot { it.lowercase() in existing }
                val allAdded = additions.isEmpty()

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(DarkCard)
                        .border(1.dp, DarkBorder, RoundedCornerShape(16.dp))
                        .clickable {
                            val presetLabel = context.getString(preset.labelRes)
                            if (allAdded) {
                                pendingPreset = PendingPreset(
                                    label = presetLabel,
                                    description = context.getString(R.string.kwb_pre_every),
                                    words = emptyList(),
                                )
                            } else {
                                val sample = additions.take(5).joinToString(", ") +
                                    if (additions.size > 5) "…" else ""
                                pendingPreset = PendingPreset(
                                    label = presetLabel,
                                    description = context.getString(
                                        if (additions.size == 1) R.string.kwb_pre_adds_one else R.string.kwb_pre_adds_many,
                                        additions.size,
                                        sample,
                                    ),
                                    words = additions,
                                )
                            }
                        }
                        .padding(12.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(preset.labelRes),
                                fontSize = 15.scaledSp,
                                fontWeight = FontWeight.SemiBold,
                                color = DarkTextPrimary,
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = stringResource(preset.descriptionRes),
                                fontSize = 11.scaledSp,
                                lineHeight = 17.scaledSp,
                                color = DarkTextSecondary,
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = if (allAdded) {
                                    stringResource(R.string.kwb_all_added)
                                } else {
                                    stringResource(
                                        if (additions.size == 1) R.string.kwb_plus_one else R.string.kwb_plus_many,
                                        additions.size,
                                    )
                                },
                                fontSize = 11.scaledSp,
                                fontWeight = FontWeight.Medium,
                                color = if (allAdded) Color(0xFF10B981) else BrandPrimary,
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(if (allAdded) Color(0xFF064E3B) else BrandPrimary.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                if (allAdded) Icons.Outlined.Check else Icons.Outlined.Add,
                                contentDescription = null,
                                tint = if (allAdded) Color(0xFF34D399) else BrandPrimary,
                                 modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    Icon(
                        Icons.Outlined.Info,
                        contentDescription = null,
                        tint = DarkTextMuted,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = stringResource(R.string.kwb_foot),
                        fontSize = 12.scaledSp,
                        lineHeight = 16.scaledSp,
                        color = DarkTextMuted,
                    )
                }
            }

            item {
                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }

    BlockedWordsModal(
        visible = modalVisible,
        words = words,
        locked = locked,
        requireDefensePin = settings.pinProtectionEnabled,
        verifyPin = settingsViewModel::verifyPin,
        onSave = settingsViewModel::setBlockedWords,
        onClose = { modalVisible = false },
    )

    if (confirmClear) {
        AlertDialog(
            onDismissRequest = { confirmClear = false },
            containerColor = DarkCard,
            titleContentColor = DarkTextPrimary,
            textContentColor = DarkTextSecondary,
            title = { Text(stringResource(R.string.kwb_clear_title)) },
            text = { Text(stringResource(if (words.size == 1) R.string.kwb_clear_msg_one else R.string.kwb_clear_msg_many, words.size)) },
            confirmButton = {
                Button(
                    onClick = {
                        confirmClear = false
                        clearWords()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444)),
                ) {
                    Text(stringResource(R.string.kw_clear_all), color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmClear = false }) {
                    Text(stringResource(R.string.def_cancel), color = DarkTextSecondary)
                }
            },
        )
    }

    if (pinPrompt) {
        AlertDialog(
            onDismissRequest = { pinPrompt = false },
            containerColor = DarkCard,
            titleContentColor = DarkTextPrimary,
            textContentColor = DarkTextSecondary,
            title = { Text(stringResource(R.string.kw_pin_title)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(stringResource(R.string.kwb_pin_msg), fontSize = 13.scaledSp)
                    OutlinedTextField(
                        value = pin,
                        onValueChange = { pin = it },
                        label = { Text(stringResource(R.string.sb_pwd_label)) },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = DarkSurfaceVariant,
                            unfocusedContainerColor = DarkSurfaceVariant,
                            focusedBorderColor = BrandPrimary,
                            unfocusedBorderColor = DarkBorder,
                            focusedTextColor = DarkTextPrimary,
                            unfocusedTextColor = DarkTextPrimary,
                        ),
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (settingsViewModel.verifyPin(pin)) {
                            settingsViewModel.setBlockedWords(emptyList())
                            pinPrompt = false
                            pin = ""
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444)),
                ) {
                    Text(stringResource(R.string.settings_clear), color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { pinPrompt = false }) {
                    Text(stringResource(R.string.def_cancel), color = DarkTextSecondary)
                }
            },
        )
    }

    pendingPreset?.let { preset ->
        AlertDialog(
            onDismissRequest = { pendingPreset = null },
            containerColor = DarkCard,
            titleContentColor = DarkTextPrimary,
            textContentColor = DarkTextSecondary,
            title = {
                Text(
                    if (preset.words.isEmpty()) stringResource(R.string.kwb_pre_already, preset.label)
                    else stringResource(R.string.kwb_pre_add_q, preset.label),
                )
            },
            text = { Text(preset.description, fontSize = 13.scaledSp) },
            confirmButton = {
                if (preset.words.isNotEmpty()) {
                    Button(
                        onClick = {
                            settingsViewModel.setBlockedWords(words + preset.words)
                            pendingPreset = null
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = BrandPrimary),
                    ) {
                        Text(stringResource(R.string.sb_add), color = Color.White)
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingPreset = null }) {
                    Text(stringResource(if (preset.words.isEmpty()) R.string.home_close else R.string.def_cancel), color = DarkTextSecondary)
                }
            },
        )
    }
}
