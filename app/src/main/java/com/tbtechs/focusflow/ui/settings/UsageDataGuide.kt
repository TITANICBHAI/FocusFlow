package com.tbtechs.focusflow.ui.settings

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import com.tbtechs.focusflow.R
import com.tbtechs.focusflow.analytics.phone.PhoneBuckets
import com.tbtechs.focusflow.analytics.phone.PhoneThresholds
import com.tbtechs.focusflow.notifications.NudgeSchedule
import com.tbtechs.focusflow.notifications.PhoneNudgePlanner

/**
 * The one place that explains how phone-usage numbers are worked out. The Stats and Extra screens stay
 * free of "how this is calculated" text and point here instead. Pure data: every number below is read
 * from the same constants the calculations use, so this page cannot drift from the code.
 */
internal data class UsageGuideEntry(val question: String, val answer: String)

internal data class UsageGuideSection(val title: String, val entries: List<UsageGuideEntry>)

internal const val USAGE_GUIDE_TITLE = "How usage data is calculated"
internal const val USAGE_GUIDE_SUBTITLE = "Where the numbers on Stats and Extra come from"

private fun seconds(ms: Long) = "${ms / 1000} seconds"
private fun minutes(ms: Long) = "${ms / 60_000} minutes"
private fun hours(ms: Long) = "${ms / 3_600_000} hours"

internal fun usageDataGuide(): List<UsageGuideSection> = listOf(
    UsageGuideSection(
        "Where the data comes from",
        listOf(
            UsageGuideEntry(
                "What is it based on?",
                "Android's own usage records, which FocusFlow can read once you allow Usage Access. " +
                    "Everything is worked out on this phone. Nothing is uploaded.",
            ),
            UsageGuideEntry(
                "How far back does it go?",
                "The first time, FocusFlow reads up to ${PhoneThresholds.BACKFILL_DAYS} days of history, as much as Android still keeps. " +
                    "After that each finished day is saved as a small daily summary, kept for up to ${PhoneThresholds.DAY_ROW_RETENTION_DAYS} days.",
            ),
            UsageGuideEntry(
                "Why is today different from other days?",
                "Today is read live and keeps changing until midnight. Days follow your phone's own clock and time zone.",
            ),
            UsageGuideEntry(
                "What are complete and partial days?",
                "A complete day has all of its records. A partial day is one FocusFlow could not record completely. It is shown " +
                    "but left out of averages and insights so it cannot pull them down.",
            ),
        ),
    ),
    UsageGuideSection(
        "Screen time",
        listOf(
            UsageGuideEntry(
                "What is screen time?",
                "The time the screen was on, from Android's screen on and off events, split across the hours it covered.",
            ),
            UsageGuideEntry(
                "What is Observed Device Time?",
                "The time apps were open in the foreground. FocusFlow's own home screen is left out so it does not count as phone use.",
            ),
            UsageGuideEntry(
                "How are daily averages made?",
                "From complete days only, so one half-recorded day cannot skew them.",
            ),
        ),
    ),
    UsageGuideSection(
        "Unlocks, wake-ups and sessions",
        listOf(
            UsageGuideEntry(
                "What counts as an unlock?",
                "The phone being unlocked. A wake-up is the screen turning on at all, so it also counts a " +
                    "glance at a notification.",
            ),
            UsageGuideEntry(
                "What if my phone has no screen lock?",
                "Android then reports no unlocks, so wake-ups are shown instead and sessions run from screen-on to screen-off.",
            ),
            UsageGuideEntry(
                "What is a session and a quick check?",
                "A session runs from unlock to screen-off. A quick check is a session shorter than ${seconds(PhoneThresholds.QUICK_CHECK_MAX_MS)}. " +
                    "Session lengths are grouped as ${PhoneBuckets.LABELS.joinToString(", ")}.",
            ),
            UsageGuideEntry(
                "What is the first app after unlocking?",
                "The first app opened within ${seconds(PhoneThresholds.FIRST_APP_AFTER_MS)} of an unlock.",
            ),
            UsageGuideEntry(
                "How is the gap between unlocks measured?",
                "From one unlock to the next. Gaps longer than ${hours(PhoneThresholds.UNLOCK_GAP_CAP_MS)} (overnight, say) are not counted.",
            ),
        ),
    ),
    UsageGuideSection(
        "Time of day",
        listOf(
            UsageGuideEntry(
                "What are the parts of the day?",
                "Morning is 5 AM to noon, afternoon noon to 5 PM, evening 5 to 10 PM, and late night 10 PM to 5 AM. " +
                    "The busiest hour is the clock hour with the most screen time or unlocks.",
            ),
        ),
    ),
    UsageGuideSection(
        "Distraction and apps",
        listOf(
            UsageGuideEntry(
                "Which apps count as distracting?",
                "Apps in the Social media, Entertainment and Games categories, plus any app you tried to open while it was blocked. " +
                    "Categories come from a built-in list; apps it does not know are shown as Other.",
            ),
            UsageGuideEntry(
                "What is a reflex app?",
                "An app you open at least ${PhoneThresholds.REFLEX_MIN_OPENS_PER_DAY.toInt()} times on the days you use it, mostly " +
                    "for short visits, across at least ${PhoneThresholds.REFLEX_MIN_ACTIVE_DAYS} days.",
            ),
            UsageGuideEntry(
                "What is a rising app?",
                "An app whose daily average is at least ${PhoneThresholds.RISING_MIN_RATIO}× the previous period and " +
                    "${minutes(PhoneThresholds.RISING_MIN_DELTA_MS)} more, from a starting point of at least ${minutes(PhoneThresholds.RISING_MIN_PREVIOUS_MS)}.",
            ),
        ),
    ),
    UsageGuideSection(
        "Focus and blocked attempts",
        listOf(
            UsageGuideEntry(
                "What does held mean?",
                "A focus session you finished without any overrides.",
            ),
            UsageGuideEntry(
                "What is a blocked attempt?",
                "A time you tried to open an app that FocusFlow was blocking. Attempts per focus hour is attempts divided by hours of focus.",
            ),
        ),
    ),
    UsageGuideSection(
        "Patterns and records",
        listOf(
            UsageGuideEntry(
                "How are patterns found?",
                "From up to 90 days of complete days, compared with earlier weeks. A change is only reported when it is big enough to matter " +
                    "and there are enough days behind it; each pattern says how sure it is.",
            ),
            UsageGuideEntry(
                "Are these advice?",
                "No. They are observations about your own habits, not advice or a diagnosis.",
            ),
        ),
    ),
    UsageGuideSection(
        "Nudges",
        listOf(
            UsageGuideEntry(
                "What are nudges?",
                "Optional notifications, off by default. FocusFlow sends one a little before the time your own data says things " +
                    "usually slip: ${PhoneNudgePlanner.LEAD_MINUTES} minutes before the hour a distracting app is used most, or before bedtime when late-night use is rising.",
            ),
            UsageGuideEntry(
                "How many will I get?",
                "At most ${NudgeSchedule.MAX_NUDGES} a day, never closer than ${NudgeSchedule.MIN_GAP_MINUTES} minutes apart. " +
                    "They are planned again every day from your latest data, so they stop when the pattern does.",
            ),
            UsageGuideEntry(
                "Can I turn them off?",
                "Yes, any time, from the nudge switch on the Habits tab in Extra.",
            ),
        ),
    ),
)

/**
 * The same guide as [usageDataGuide], in the language the app is showing. The English version above stays the
 * source of truth for the tests; this one reads every number from the same constants.
 */
@Composable
internal fun localizedUsageDataGuide(): List<UsageGuideSection> {
    val locale = LocalConfiguration.current.locales[0]
    val ratio = String.format(locale, "%.1f", PhoneThresholds.RISING_MIN_RATIO)
    val buckets = listOf(
        stringResource(R.string.ph_bucket_1),
        stringResource(R.string.ph_bucket_2),
        stringResource(R.string.ph_bucket_3),
        stringResource(R.string.ph_bucket_4),
        stringResource(R.string.ph_bucket_5),
    ).joinToString(", ")
    return listOf(
        UsageGuideSection(
            stringResource(R.string.ud_s1),
            listOf(
                UsageGuideEntry(stringResource(R.string.ud_1_q), stringResource(R.string.ud_1_a)),
                UsageGuideEntry(
                    stringResource(R.string.ud_2_q),
                    stringResource(R.string.ud_2_a, PhoneThresholds.BACKFILL_DAYS, PhoneThresholds.DAY_ROW_RETENTION_DAYS),
                ),
                UsageGuideEntry(stringResource(R.string.ud_3_q), stringResource(R.string.ud_3_a)),
                UsageGuideEntry(stringResource(R.string.ud_4_q), stringResource(R.string.ud_4_a)),
            ),
        ),
        UsageGuideSection(
            stringResource(R.string.ud_s2),
            listOf(
                UsageGuideEntry(stringResource(R.string.ud_5_q), stringResource(R.string.ud_5_a)),
                UsageGuideEntry(stringResource(R.string.ud_6_q), stringResource(R.string.ud_6_a)),
                UsageGuideEntry(stringResource(R.string.ud_7_q), stringResource(R.string.ud_7_a)),
            ),
        ),
        UsageGuideSection(
            stringResource(R.string.ud_s3),
            listOf(
                UsageGuideEntry(stringResource(R.string.ud_8_q), stringResource(R.string.ud_8_a)),
                UsageGuideEntry(stringResource(R.string.ud_9_q), stringResource(R.string.ud_9_a)),
                UsageGuideEntry(
                    stringResource(R.string.ud_10_q),
                    stringResource(R.string.ud_10_a, PhoneThresholds.QUICK_CHECK_MAX_MS / 1000, buckets),
                ),
                UsageGuideEntry(
                    stringResource(R.string.ud_11_q),
                    stringResource(R.string.ud_11_a, PhoneThresholds.FIRST_APP_AFTER_MS / 1000),
                ),
                UsageGuideEntry(
                    stringResource(R.string.ud_12_q),
                    stringResource(R.string.ud_12_a, PhoneThresholds.UNLOCK_GAP_CAP_MS / 3_600_000),
                ),
            ),
        ),
        UsageGuideSection(
            stringResource(R.string.ud_s4),
            listOf(UsageGuideEntry(stringResource(R.string.ud_13_q), stringResource(R.string.ud_13_a))),
        ),
        UsageGuideSection(
            stringResource(R.string.ud_s5),
            listOf(
                UsageGuideEntry(
                    stringResource(R.string.ud_14_q),
                    stringResource(
                        R.string.ud_14_a,
                        stringResource(R.string.stats_cat_social),
                        stringResource(R.string.stats_cat_entertainment),
                        stringResource(R.string.stats_cat_games),
                        stringResource(R.string.stats_cat_other),
                    ),
                ),
                UsageGuideEntry(
                    stringResource(R.string.ud_15_q),
                    stringResource(
                        R.string.ud_15_a,
                        PhoneThresholds.REFLEX_MIN_OPENS_PER_DAY.toInt(),
                        PhoneThresholds.REFLEX_MIN_ACTIVE_DAYS,
                    ),
                ),
                UsageGuideEntry(
                    stringResource(R.string.ud_16_q),
                    stringResource(
                        R.string.ud_16_a,
                        ratio,
                        PhoneThresholds.RISING_MIN_DELTA_MS / 60_000,
                        PhoneThresholds.RISING_MIN_PREVIOUS_MS / 60_000,
                    ),
                ),
            ),
        ),
        UsageGuideSection(
            stringResource(R.string.ud_s6),
            listOf(
                UsageGuideEntry(stringResource(R.string.ud_17_q), stringResource(R.string.ud_17_a)),
                UsageGuideEntry(stringResource(R.string.ud_18_q), stringResource(R.string.ud_18_a)),
            ),
        ),
        UsageGuideSection(
            stringResource(R.string.ud_s7),
            listOf(
                UsageGuideEntry(stringResource(R.string.ud_19_q), stringResource(R.string.ud_19_a)),
                UsageGuideEntry(stringResource(R.string.ud_20_q), stringResource(R.string.ud_20_a)),
            ),
        ),
        UsageGuideSection(
            stringResource(R.string.ud_s8),
            listOf(
                UsageGuideEntry(
                    stringResource(R.string.ud_21_q),
                    stringResource(R.string.ud_21_a, PhoneNudgePlanner.LEAD_MINUTES),
                ),
                UsageGuideEntry(
                    stringResource(R.string.ud_22_q),
                    stringResource(R.string.ud_22_a, NudgeSchedule.MAX_NUDGES, NudgeSchedule.MIN_GAP_MINUTES),
                ),
                UsageGuideEntry(stringResource(R.string.ud_23_q), stringResource(R.string.ud_23_a)),
            ),
        ),
    )
}
