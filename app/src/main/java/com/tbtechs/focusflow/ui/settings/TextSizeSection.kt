package com.tbtechs.focusflow.ui.settings

import androidx.compose.ui.res.stringResource
import com.tbtechs.focusflow.R
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.clickable
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.KeyboardArrowUp
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.tbtechs.focusflow.data.model.AppSettings
import com.tbtechs.focusflow.ui.navigation.DefenseIcons
import com.tbtechs.focusflow.ui.navigation.FocusTabIcons
import com.tbtechs.focusflow.ui.navigation.RouteTextScaleContext
import com.tbtechs.focusflow.ui.navigation.Routes
import com.tbtechs.focusflow.ui.theme.BrandPrimary
import com.tbtechs.focusflow.ui.theme.DarkBorder
import com.tbtechs.focusflow.ui.theme.DarkTextPrimary
import com.tbtechs.focusflow.ui.theme.DarkTextSecondary
import com.tbtechs.focusflow.ui.theme.scaledSp
import kotlin.math.roundToInt

private const val MIN_TEXT_SCALE_PERCENT = 80
private const val MAX_TEXT_SCALE_PERCENT = 150
private const val TEXT_SCALE_SLIDER_STEPS = MAX_TEXT_SCALE_PERCENT - MIN_TEXT_SCALE_PERCENT - 1

private data class TabTextScale(
    val title: String,
    val route: String,
    val icon: ImageVector,
    val scale: Float?,
    val screens: List<TextSizeTarget>,
    val update: (Float?) -> Unit,
)

internal data class TextSizeTarget(
    val tabRoute: String,
    val tabTitle: String,
    val title: String,
    val screenId: String,
    val description: String,
) {
    val scaleKey: String
        get() = RouteTextScaleContext.screenScaleKey(tabRoute, screenId)
}

@Composable
internal fun TextSizeSection(
    settings: AppSettings,
    onUpdate: (AppSettings) -> Unit,
    selectedScreen: TextSizeTarget?,
    onSelectScreen: (TextSizeTarget) -> Unit,
) {
    val generalPercent = scaleToPercent(settings.generalTextScale)
    var expandedTab by remember { mutableStateOf<String?>(null) }
    val tabScales = listOf(
        TabTextScale(
            title = stringResource(R.string.tab_focus),
            route = Routes.FOCUS,
            icon = FocusTabIcons.Active,
            scale = settings.focusTextScale,
            screens = listOf(
                TextSizeTarget(Routes.FOCUS, stringResource(R.string.tab_focus), stringResource(R.string.ts_t_active), Routes.ACTIVE, stringResource(R.string.ts_d_focus_active)),
                TextSizeTarget(Routes.FOCUS, stringResource(R.string.tab_focus), stringResource(R.string.perm_title), Routes.PERMISSIONS, stringResource(R.string.ts_d_focus_perm)),
                TextSizeTarget(Routes.FOCUS, stringResource(R.string.tab_focus), stringResource(R.string.ts_t_standalone), RouteTextScaleContext.FOCUS_STANDALONE_SETUP_SCREEN, stringResource(R.string.ts_d_standalone)),
                TextSizeTarget(Routes.FOCUS, stringResource(R.string.tab_focus), stringResource(R.string.ts_t_standalone_on), RouteTextScaleContext.FOCUS_STANDALONE_PANEL_SCREEN, stringResource(R.string.ts_d_standalone_on)),
                TextSizeTarget(Routes.FOCUS, stringResource(R.string.tab_focus), stringResource(R.string.ts_t_extension), RouteTextScaleContext.FOCUS_EXTENSION_SCREEN, stringResource(R.string.ts_d_extension)),
            ),
        ) { value ->
            onUpdate(settings.copy(focusTextScale = value))
        },
        TabTextScale(
            title = stringResource(R.string.tab_schedule),
            route = Routes.HOME,
            icon = Icons.Outlined.CalendarMonth,
            scale = settings.homeTextScale,
            screens = listOf(
                TextSizeTarget(
                    Routes.HOME,
                    stringResource(R.string.tab_schedule),
                    stringResource(R.string.ts_t_taskcards),
                    RouteTextScaleContext.HOME_TASK_LIST_SCREEN,
                    stringResource(R.string.ts_d_taskcards),
                ),
                TextSizeTarget(Routes.HOME, stringResource(R.string.tab_schedule), stringResource(R.string.ts_t_quickadd), RouteTextScaleContext.HOME_QUICK_ADD_SCREEN, stringResource(R.string.ts_d_quickadd)),
                TextSizeTarget(Routes.HOME, stringResource(R.string.tab_schedule), stringResource(R.string.ts_t_taskdetails), RouteTextScaleContext.HOME_TASK_DETAILS_SCREEN, stringResource(R.string.ts_d_taskdetails)),
                TextSizeTarget(Routes.HOME, stringResource(R.string.tab_schedule), stringResource(R.string.ts_t_subtask), RouteTextScaleContext.HOME_SUBTASK_DETAILS_SCREEN, stringResource(R.string.ts_d_subtask)),
                TextSizeTarget(Routes.HOME, stringResource(R.string.tab_schedule), stringResource(R.string.ts_t_edit), RouteTextScaleContext.HOME_EDIT_TASK_SCREEN, stringResource(R.string.ts_d_edit)),
            ),
        ) { value ->
            onUpdate(settings.copy(homeTextScale = value))
        },
        TabTextScale(
            title = stringResource(R.string.tab_defense),
            route = Routes.DEFENSE,
            icon = DefenseIcons.ActiveFilled,
            scale = settings.defenseTextScale,
            screens = listOf(
                TextSizeTarget(Routes.DEFENSE, stringResource(R.string.tab_defense), stringResource(R.string.ts_t_alwayson), Routes.ALWAYS_ON, stringResource(R.string.ts_d_alwayson)),
                TextSizeTarget(Routes.DEFENSE, stringResource(R.string.tab_defense), stringResource(R.string.ts_t_blockdef), Routes.BLOCK_DEFENSE, stringResource(R.string.ts_d_blockdef)),
                TextSizeTarget(Routes.DEFENSE, stringResource(R.string.tab_defense), stringResource(R.string.ts_t_launcher), Routes.HOME_LAUNCHER_SETUP, stringResource(R.string.ts_d_launcher)),
                TextSizeTarget(Routes.DEFENSE, stringResource(R.string.tab_defense), stringResource(R.string.ts_t_wallpaper), RouteTextScaleContext.DEFENSE_LAUNCHER_WALLPAPER_SCREEN, stringResource(R.string.ts_d_wallpaper)),
                TextSizeTarget(Routes.DEFENSE, stringResource(R.string.tab_defense), stringResource(R.string.ts_t_toolspicker), RouteTextScaleContext.DEFENSE_FOCUS_TOOLS_PICKER_SCREEN, stringResource(R.string.ts_d_toolspicker)),
                TextSizeTarget(Routes.DEFENSE, stringResource(R.string.tab_defense), stringResource(R.string.ts_t_hiddenpicker), RouteTextScaleContext.DEFENSE_HIDDEN_APPS_PICKER_SCREEN, stringResource(R.string.ts_d_hiddenpicker)),
                TextSizeTarget(Routes.DEFENSE, stringResource(R.string.tab_defense), stringResource(R.string.ts_t_keyword), Routes.KEYWORD_BLOCKER, stringResource(R.string.ts_d_keyword)),
                TextSizeTarget(Routes.DEFENSE, stringResource(R.string.tab_defense), stringResource(R.string.pp_title), Routes.PASSWORD_PROTECTION, stringResource(R.string.ts_d_password)),
                TextSizeTarget(Routes.DEFENSE, stringResource(R.string.tab_defense), stringResource(R.string.vpn_title), Routes.VPN_BLOCK_LIST, stringResource(R.string.ts_d_vpn)),
                TextSizeTarget(Routes.DEFENSE, stringResource(R.string.tab_defense), stringResource(R.string.ts_t_active), Routes.ACTIVE, stringResource(R.string.ts_d_def_active)),
                TextSizeTarget(Routes.DEFENSE, stringResource(R.string.tab_defense), stringResource(R.string.perm_title), Routes.PERMISSIONS, stringResource(R.string.ts_d_def_perm)),
            ),
        ) { value ->
            onUpdate(settings.copy(defenseTextScale = value))
        },
        TabTextScale(
            title = stringResource(R.string.tab_stats),
            route = Routes.STATS,
            icon = Icons.Outlined.BarChart,
            scale = settings.statsTextScale,
            screens = listOf(
                TextSizeTarget(Routes.STATS, stringResource(R.string.tab_stats), stringResource(R.string.ts_t_reports), Routes.REPORTS, stringResource(R.string.ts_d_reports)),
                TextSizeTarget(Routes.STATS, stringResource(R.string.tab_stats), stringResource(R.string.ts_t_report), Routes.REPORT, stringResource(R.string.ts_d_report)),
                TextSizeTarget(Routes.STATS, stringResource(R.string.tab_stats), stringResource(R.string.ts_t_x_overview), RouteTextScaleContext.STATS_EXTRAS_OVERVIEW_SCREEN, stringResource(R.string.ts_d_x_overview)),
                TextSizeTarget(Routes.STATS, stringResource(R.string.tab_stats), stringResource(R.string.ts_t_x_apps), RouteTextScaleContext.STATS_EXTRAS_APPS_SCREEN, stringResource(R.string.ts_d_x_apps)),
                TextSizeTarget(Routes.STATS, stringResource(R.string.tab_stats), stringResource(R.string.ts_t_x_habits), RouteTextScaleContext.STATS_EXTRAS_HABITS_SCREEN, stringResource(R.string.ts_d_x_habits)),
            ),
        ) { value ->
            onUpdate(settings.copy(statsTextScale = value))
        },
        TabTextScale(
            title = stringResource(R.string.tab_settings),
            route = Routes.SETTINGS,
            icon = Icons.Outlined.Settings,
            scale = settings.settingsTextScale,
            screens = listOf(
                TextSizeTarget(Routes.SETTINGS, stringResource(R.string.tab_settings), stringResource(R.string.settings_how_to_use), Routes.SETTINGS_HOW_TO_USE, stringResource(R.string.ts_d_howto)),
                TextSizeTarget(Routes.SETTINGS, stringResource(R.string.tab_settings), stringResource(R.string.prof_title_edit), Routes.USER_PROFILE, stringResource(R.string.ts_d_profile)),
                TextSizeTarget(Routes.SETTINGS, stringResource(R.string.tab_settings), stringResource(R.string.cl_heading), Routes.CHANGELOG, stringResource(R.string.ts_d_changelog)),
                TextSizeTarget(Routes.SETTINGS, stringResource(R.string.tab_settings), stringResource(R.string.ts_t_privacy), Routes.PRIVACY_POLICY, stringResource(R.string.ts_d_privacy)),
                TextSizeTarget(Routes.SETTINGS, stringResource(R.string.tab_settings), stringResource(R.string.ts_t_terms), Routes.TERMS_OF_SERVICE, stringResource(R.string.ts_d_terms)),
                TextSizeTarget(Routes.SETTINGS, stringResource(R.string.tab_settings), stringResource(R.string.perm_title), Routes.PERMISSIONS, stringResource(R.string.ts_d_set_perm)),
                TextSizeTarget(Routes.SETTINGS, stringResource(R.string.tab_settings), stringResource(R.string.act_sr_custom), Routes.CUSTOM_RULES, stringResource(R.string.ts_d_cr)),
                TextSizeTarget(Routes.SETTINGS, stringResource(R.string.tab_settings), stringResource(R.string.act_sr_custom) + " · " + stringResource(R.string.ts_s_list), Routes.CUSTOM_RULES_LIST, stringResource(R.string.ts_d_cr_list)),
                TextSizeTarget(Routes.SETTINGS, stringResource(R.string.tab_settings), stringResource(R.string.act_sr_custom) + " · " + stringResource(R.string.ts_s_edit), Routes.CUSTOM_RULE_EDIT, stringResource(R.string.ts_d_cr_edit)),
                TextSizeTarget(Routes.SETTINGS, stringResource(R.string.tab_settings), stringResource(R.string.act_sr_custom) + " · " + stringResource(R.string.ts_s_capture), Routes.CUSTOM_RULE_CAPTURE, stringResource(R.string.ts_d_cr_capture)),
                TextSizeTarget(Routes.SETTINGS, stringResource(R.string.tab_settings), stringResource(R.string.act_sr_custom) + " · " + stringResource(R.string.ts_s_pick), Routes.CUSTOM_RULE_PICK, stringResource(R.string.ts_d_cr_pick)),
                TextSizeTarget(Routes.SETTINGS, stringResource(R.string.tab_settings), stringResource(R.string.act_sr_custom) + " · " + stringResource(R.string.ts_s_transfer), Routes.CUSTOM_RULES_TRANSFER, stringResource(R.string.ts_d_cr_transfer)),
                TextSizeTarget(Routes.SETTINGS, stringResource(R.string.tab_settings), stringResource(R.string.act_sr_custom) + " · " + stringResource(R.string.ts_s_guide), Routes.CUSTOM_RULES_GUIDE, stringResource(R.string.ts_d_cr_guide)),
                TextSizeTarget(Routes.SETTINGS, stringResource(R.string.tab_settings), stringResource(R.string.ts_t_usage), Routes.SETTINGS_USAGE_DATA, stringResource(R.string.ts_d_usage)),
                TextSizeTarget(Routes.SETTINGS, stringResource(R.string.tab_settings), stringResource(R.string.ts_t_fileguide), Routes.FOCUSFLOW_FILE_GUIDE, stringResource(R.string.ts_d_fileguide)),
                TextSizeTarget(Routes.SETTINGS, stringResource(R.string.tab_settings), stringResource(R.string.settings_text_size_2), Routes.TEXT_SIZE_SETTINGS, stringResource(R.string.ts_d_textsize)),
            ),
        ) { value ->
            onUpdate(settings.copy(settingsTextScale = value))
        },
    )

    Column(modifier = Modifier.fillMaxWidth()) {
        if (selectedScreen != null) {
            val tab = tabScales.first { it.route == selectedScreen.tabRoute }
            val screenScale = settings.screenTextScales[selectedScreen.scaleKey]
            val inheritedScale = tab.scale ?: settings.generalTextScale
            val updatedScales = settings.screenTextScales.toMutableMap()
            SettingsSliderRow(
                title = stringResource(R.string.settings_text_size_2),
                description = screenScale?.let { stringResource(R.string.settings_custom_size_pct, scaleToPercent(it)) }
                    ?: stringResource(R.string.settings_matches_target_pct, tab.title, scaleToPercent(inheritedScale)),
                valuePercent = scaleToPercent(screenScale ?: inheritedScale),
                onValueChange = { percent ->
                    updatedScales[selectedScreen.scaleKey] = percentToScale(percent)
                    onUpdate(settings.copy(screenTextScales = updatedScales))
                },
                onValueChangeFinished = {},
                onReset = if (screenScale == null) null else {
                    {
                        updatedScales.remove(selectedScreen.scaleKey)
                        onUpdate(settings.copy(screenTextScales = updatedScales))
                    }
                },
                resetLabel = stringResource(R.string.settings_use_target, tab.title),
            )
        } else {
            SettingsSliderRow(
                title = stringResource(R.string.settings_general),
                description = stringResource(R.string.settings_default_size_for_tabs_without),
                valuePercent = generalPercent,
                onValueChange = { percent ->
                    onUpdate(settings.copy(generalTextScale = percentToScale(percent)))
                },
                onValueChangeFinished = {},
            )
            HorizontalDivider(color = DarkBorder, thickness = 1.dp)
            Text(
                text = stringResource(R.string.settings_tab_sizes),
                fontSize = 11.scaledSp,
                fontWeight = FontWeight.SemiBold,
                color = DarkTextSecondary,
                modifier = Modifier.padding(start = 12.dp, top = 12.dp, bottom = 4.dp),
            )
            tabScales.forEachIndexed { index, tab ->
                val expanded = expandedTab == tab.title
                val customPercent = tab.scale?.let(::scaleToPercent)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { expandedTab = if (expanded) null else tab.title }
                        .padding(horizontal = 12.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = tab.icon,
                        contentDescription = null,
                        tint = DarkTextSecondary,
                        modifier = Modifier.size(22.dp),
                    )
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = tab.title,
                            fontSize = 15.scaledSp,
                            fontWeight = FontWeight.SemiBold,
                            color = DarkTextPrimary,
                        )
                        Text(
                            text = customPercent?.let { stringResource(R.string.settings_custom_size_pct, it) }
                                ?: stringResource(R.string.settings_matches_target_pct, stringResource(R.string.settings_general), generalPercent),
                            fontSize = 12.scaledSp,
                            color = DarkTextSecondary,
                        )
                    }
                    Icon(
                        imageVector = if (expanded) {
                            Icons.Outlined.KeyboardArrowUp
                        } else {
                            Icons.Outlined.KeyboardArrowDown
                        },
                        contentDescription = stringResource(if (expanded) R.string.settings_collapse_target else R.string.settings_expand_target, tab.title),
                        tint = DarkTextSecondary,
                        modifier = Modifier.size(24.dp),
                    )
                }
                if (expanded) {
                SettingsSliderRow(
                    title = stringResource(R.string.settings_text_size_3, tab.title),
                    description = stringResource(if (tab.scale == null) R.string.settings_matches_general else R.string.settings_custom_size),
                    valuePercent = customPercent ?: generalPercent,
                    onValueChange = { percent -> tab.update(percentToScale(percent)) },
                    onValueChangeFinished = {},
                    onReset = if (tab.scale == null) null else {
                        { tab.update(null) }
                    },
                )
                    tab.screens.forEach { screen ->
                        TextSizeScreenRow(
                            target = screen,
                            scale = settings.screenTextScales[screen.scaleKey],
                            inheritedScale = tab.scale ?: settings.generalTextScale,
                            onClick = { onSelectScreen(screen) },
                        )
                    }
                }
                if (index != tabScales.lastIndex) {
                    HorizontalDivider(color = DarkBorder, thickness = 1.dp)
                }
            }
        }
    }
}

@Composable
private fun TextSizeScreenRow(
    target: TextSizeTarget,
    scale: Float?,
    inheritedScale: Float,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(start = 24.dp, end = 12.dp, top = 10.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = target.title,
                fontSize = 14.scaledSp,
                fontWeight = FontWeight.Medium,
                color = DarkTextPrimary,
            )
            Text(
                text = scale?.let { stringResource(R.string.settings_custom_size_pct, scaleToPercent(it)) }
                    ?: stringResource(R.string.settings_matches_tab_pct, scaleToPercent(inheritedScale)),
                fontSize = 11.scaledSp,
                color = DarkTextSecondary,
            )
        }
        Icon(
            imageVector = Icons.Outlined.KeyboardArrowRight,
            contentDescription = stringResource(R.string.settings_customize, target.title),
            tint = DarkTextSecondary,
            modifier = Modifier.size(22.dp),
        )
    }
}

@Composable
private fun SettingsSliderRow(
    title: String,
    description: String,
    valuePercent: Int,
    onValueChange: (Int) -> Unit,
    onValueChangeFinished: () -> Unit,
    onReset: (() -> Unit)? = null,
    resetLabel: String = stringResource(R.string.settings_use_target, stringResource(R.string.settings_general)),
) {
    var sliderValue by remember(valuePercent) { mutableStateOf(valuePercent) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 9.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontSize = 15.scaledSp,
                    fontWeight = FontWeight.SemiBold,
                    color = DarkTextPrimary,
                )
                Text(
                    text = description,
                    fontSize = 13.scaledSp,
                    color = DarkTextSecondary,
                    lineHeight = 16.scaledSp,
                )
            }
            if (onReset != null) {
                TextButton(
                    onClick = onReset,
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                ) {
                    Text(resetLabel, fontSize = 12.scaledSp)
                }
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val sliderDescription = stringResource(R.string.settings_text_size_3, title)
            Slider(
                value = sliderValue.toFloat(),
                onValueChange = { newValue ->
                    sliderValue = newValue.roundToInt().coerceIn(
                        MIN_TEXT_SCALE_PERCENT,
                        MAX_TEXT_SCALE_PERCENT,
                    )
                },
                onValueChangeFinished = {
                    if (sliderValue != valuePercent) onValueChange(sliderValue)
                    onValueChangeFinished()
                },
                valueRange = MIN_TEXT_SCALE_PERCENT.toFloat()..MAX_TEXT_SCALE_PERCENT.toFloat(),
                steps = TEXT_SCALE_SLIDER_STEPS,
                colors = SliderDefaults.colors(
                    thumbColor = BrandPrimary,
                    activeTrackColor = BrandPrimary,
                ),
                modifier = Modifier
                    .weight(1f)
                    .semantics { contentDescription = sliderDescription },
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = "$sliderValue%",
                fontSize = 13.scaledSp,
                fontWeight = FontWeight.SemiBold,
                color = BrandPrimary,
                textAlign = TextAlign.End,
                modifier = Modifier.width(42.dp),
            )
        }
    }
}

private fun scaleToPercent(scale: Float): Int =
    (scale * 100f).roundToInt().coerceIn(MIN_TEXT_SCALE_PERCENT, MAX_TEXT_SCALE_PERCENT)

private fun percentToScale(percent: Int): Float =
    percent.coerceIn(MIN_TEXT_SCALE_PERCENT, MAX_TEXT_SCALE_PERCENT) / 100f