package com.tbtechs.focusflow.ui.settings

import android.app.Activity
import android.app.LocaleManager
import android.content.Context
import android.content.ContextWrapper
import android.os.Build
import android.os.LocaleList
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.tbtechs.focusflow.R
import com.tbtechs.focusflow.ui.theme.BrandPrimary
import com.tbtechs.focusflow.ui.theme.DarkCard
import com.tbtechs.focusflow.ui.theme.DarkTextPrimary
import com.tbtechs.focusflow.ui.theme.DarkTextSecondary
import java.util.Locale

/**
 * In-app language choice.
 *
 * Android 13+ stores the choice with the platform [LocaleManager], so it stays in sync with
 * Settings - Apps - FocusFlow - Language. Android 10-12 have no per-app language support, so the
 * choice is stored here and applied by [wrap] when [com.tbtechs.focusflow.MainActivity] attaches
 * its base context. Only the main app window follows it on those versions.
 */
object AppLanguage {
    /** Language code to its name written in that language. An empty code means "system default". */
    val options: List<Pair<String, String>> = listOf(
        "en" to "English",
        "de" to "Deutsch",
        "es" to "Español",
        "fr" to "Français",
        "ja" to "日本語",
        "ko" to "한국어",
        "zh" to "简体中文",
    )

    private const val PREFS = "focusflow_language"
    private const val KEY = "tag"

    /** The chosen language code, or "" for the system default. */
    fun current(context: Context): String {
        val tag = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.getSystemService(LocaleManager::class.java)
                ?.applicationLocales
                ?.takeIf { !it.isEmpty }
                ?.get(0)
                ?.language
                .orEmpty()
        } else {
            context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY, "").orEmpty()
        }
        return tag.takeIf { code -> options.any { it.first == code } }.orEmpty()
    }

    /** Applies [code] ("" = system default). The activity is recreated so every screen reloads. */
    fun apply(activity: Activity, code: String) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            activity.getSystemService(LocaleManager::class.java)?.applicationLocales =
                if (code.isEmpty()) LocaleList.getEmptyLocaleList() else LocaleList.forLanguageTags(code)
        } else {
            activity.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(KEY, code).apply()
            activity.recreate()
        }
    }

    /** For Android 10-12: returns a context using the stored language. Does nothing on 13+. */
    fun wrap(base: Context): Context {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) return base
        val code = base.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY, "").orEmpty()
        if (code.isEmpty()) return base
        Locale.setDefault(Locale.forLanguageTag(code))
        return localized(base)
    }

    /**
     * A context whose resources follow the in-app language, for text shown outside the main window
     * (notifications, toasts, services). Android 13+ already applies the choice to every context, so
     * this only does work on Android 10-12. It leaves the process default locale alone.
     */
    fun localized(base: Context): Context {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) return base
        val code = base.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY, "").orEmpty()
        if (code.isEmpty()) return base
        val config = android.content.res.Configuration(base.resources.configuration)
        config.setLocale(Locale.forLanguageTag(code))
        return base.createConfigurationContext(config)
    }

    internal fun Context.findActivity(): Activity? {
        var c: Context? = this
        while (c is ContextWrapper) {
            if (c is Activity) return c
            c = c.baseContext
        }
        return null
    }
}

@Composable
fun LanguagePickerDialog(onDismiss: () -> Unit) {
    val context = LocalContext.current
    val selected = AppLanguage.current(context)
    val choices = listOf("" to stringResource(R.string.lang_system_default)) + AppLanguage.options
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DarkCard,
        titleContentColor = DarkTextPrimary,
        textContentColor = DarkTextSecondary,
        title = { Text(stringResource(R.string.settings_language)) },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                choices.forEach { (code, label) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onDismiss()
                                if (code != selected) {
                                    with(AppLanguage) { context.findActivity() }?.let { AppLanguage.apply(it, code) }
                                }
                            }
                            .padding(vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(
                            selected = code == selected,
                            onClick = null,
                            colors = RadioButtonDefaults.colors(selectedColor = BrandPrimary),
                            modifier = Modifier.padding(end = 12.dp, top = 10.dp, bottom = 10.dp),
                        )
                        Text(label, color = DarkTextPrimary)
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.def_cancel), color = DarkTextSecondary)
            }
        },
    )
}
