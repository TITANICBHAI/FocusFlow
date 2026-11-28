package com.tbtechs.focusflow.ui.stats.phone

import android.content.res.Resources
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.tbtechs.focusflow.R
import com.tbtechs.focusflow.ui.stats.statsLocale
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

/** Where wording comes from: Android string resources in the app, the English file in unit tests. */
internal interface TextSource {
    fun text(@StringRes id: Int, vararg args: Any): String
}

internal class ResourcesText(private val resources: Resources) : TextSource {
    override fun text(@StringRes id: Int, vararg args: Any): String = resources.getString(id, *args)
}

/**
 * Turns numbers, times and counts into text in the current language, for the phone cards.
 * The text builders in this package take one, so they stay plain functions that unit tests can call.
 */
internal class PhoneFmt(private val source: TextSource, val locale: Locale) {
    fun text(@StringRes id: Int, vararg args: Any): String = source.text(id, *args)

    /** <60 s -> "45s"; <1 h -> "37m" (rounded to the nearest minute); else "4h 12m", or "4h" when the minutes are 0. */
    fun duration(ms: Long): String {
        val safe = ms.coerceAtLeast(0L)
        if (safe < 60_000L) return text(R.string.stats_dur_s, (safe / 1_000L).toInt())
        val totalMinutes = ((safe + 30_000L) / 60_000L).toInt()
        if (totalMinutes < 60) return text(R.string.stats_dur_m, totalMinutes)
        val hours = totalMinutes / 60
        val minutes = totalMinutes % 60
        return if (minutes == 0) text(R.string.stats_dur_h, hours) else text(R.string.stats_dur_hm, hours, minutes)
    }

    /** "35%". */
    fun percent(value: Int): String = text(R.string.ph_percent, value)

    /** "+35%", "−12%" (U+2212), "0%". */
    fun signedPercent(value: Int): String = when {
        value > 0 -> "+" + percent(value)
        value < 0 -> "−" + percent(-value)
        else -> percent(0)
    }

    /** "Sat, Oct 18". */
    fun weekdayDate(date: LocalDate): String =
        date.format(DateTimeFormatter.ofPattern(text(R.string.home_date_pattern_short), locale))

    /** 0 -> "12 AM", 9 -> "9 AM", 21 -> "9 PM" in English; "21 Uhr" in German. */
    fun hour(hour: Int): String =
        LocalTime.of(Math.floorMod(hour, 24), 0).format(DateTimeFormatter.ofPattern(text(R.string.ph_hour_clock_pattern), locale))

    /** 495 -> "8:15 AM" in English; "08:15" in German. */
    fun clock(minuteOfDay: Int): String {
        val m = Math.floorMod(minuteOfDay, 24 * 60)
        return LocalTime.of(m / 60, m % 60).format(DateTimeFormatter.ofPattern(text(R.string.ph_time_clock_pattern), locale))
    }

    /** "1 unlock" / "63 unlocks": [one] is used for exactly 1, [many] otherwise. */
    fun count(n: Int, @StringRes one: Int, @StringRes many: Int): String = text(if (n == 1) one else many, n)

    fun days(n: Int): String = count(n, R.string.ph_n_days_one, R.string.ph_n_days_many)

    /** One decimal place with the dot or comma the language uses: 2.5 or 2,5. */
    fun decimal(value: Double): String = String.format(locale, "%.1f", value)
}

@Composable
internal fun rememberPhoneFmt(): PhoneFmt {
    val context = LocalContext.current
    val locale = statsLocale()
    return remember(context, locale) { PhoneFmt(ResourcesText(context.resources), locale) }
}

// Thin composable wrappers for the many places that only need one number turned into text.
@Composable internal fun phoneDuration(ms: Long): String = rememberPhoneFmt().duration(ms)
@Composable internal fun phonePercent(value: Int): String = rememberPhoneFmt().percent(value)
@Composable internal fun phoneHour(hour: Int): String = rememberPhoneFmt().hour(hour)
@Composable internal fun phoneClock(minuteOfDay: Int): String = rememberPhoneFmt().clock(minuteOfDay)
