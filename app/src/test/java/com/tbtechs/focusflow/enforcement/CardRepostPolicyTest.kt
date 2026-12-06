package com.tbtechs.focusflow.enforcement

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Android 14+ lets the user swipe the foreground-service card away even though it is ongoing.
 * The service keeps running; the card should come back. These rules decide when to bring it back,
 * and make sure that below Android 14, where the card cannot be swiped, nothing changes at all.
 */
class CardRepostPolicyTest {
    private val android13 = 33
    private val android14 = 34
    private val android16 = 36

    private fun CardRepostPolicy.decide(
        sdkInt: Int = android14,
        serviceInForeground: Boolean = true,
        notificationsAllowed: Boolean = true,
        cardVisible: Boolean = false,
        nowElapsedMs: Long = 1_000_000L,
    ) = shouldRepost(sdkInt, serviceInForeground, notificationsAllowed, cardVisible, nowElapsedMs)

    @Test
    fun dismissedCardIsRepostedOnAndroid14() {
        assertTrue(CardRepostPolicy().decide(sdkInt = android14))
    }

    @Test
    fun dismissedCardIsRepostedOnAndroid16() {
        assertTrue(CardRepostPolicy().decide(sdkInt = android16))
    }

    @Test
    fun nothingHappensBelowAndroid14EvenIfTheCardIsMissing() {
        assertFalse(CardRepostPolicy().decide(sdkInt = android13))
        assertFalse(CardRepostPolicy().decide(sdkInt = 29))
    }

    @Test
    fun visibleCardIsLeftAlone() {
        assertFalse(CardRepostPolicy().decide(cardVisible = true))
    }

    @Test
    fun nothingIsPostedWhenTheServiceIsNotInTheForeground() {
        assertFalse(CardRepostPolicy().decide(serviceInForeground = false))
    }

    @Test
    fun nothingIsPostedWhenTheUserTurnedNotificationsOff() {
        assertFalse(CardRepostPolicy().decide(notificationsAllowed = false))
    }

    @Test
    fun repostsAreCappedWithinTheWindow() {
        val policy = CardRepostPolicy(maxPerWindow = 3, windowMs = 60_000L)
        assertTrue(policy.decide(nowElapsedMs = 1_000L))
        assertTrue(policy.decide(nowElapsedMs = 2_000L))
        assertTrue(policy.decide(nowElapsedMs = 3_000L))
        assertFalse(policy.decide(nowElapsedMs = 4_000L))
    }

    @Test
    fun budgetComesBackOnceOldRepostsLeaveTheWindow() {
        val policy = CardRepostPolicy(maxPerWindow = 2, windowMs = 60_000L)
        assertTrue(policy.decide(nowElapsedMs = 1_000L))
        assertTrue(policy.decide(nowElapsedMs = 2_000L))
        assertFalse(policy.decide(nowElapsedMs = 30_000L))
        // The first repost is exactly one window old, so it no longer counts.
        assertTrue(policy.decide(nowElapsedMs = 61_000L))
    }

    @Test
    fun skippedChecksDoNotUseUpTheBudget() {
        val policy = CardRepostPolicy(maxPerWindow = 1, windowMs = 60_000L)
        repeat(10) { assertFalse(policy.decide(cardVisible = true, nowElapsedMs = 1_000L + it)) }
        repeat(10) { assertFalse(policy.decide(sdkInt = android13, nowElapsedMs = 2_000L + it)) }
        assertTrue(policy.decide(nowElapsedMs = 3_000L))
    }

    @Test
    fun defaultLimitStopsARunawayLoop() {
        val policy = CardRepostPolicy()
        val allowed = (0 until 100).count { policy.decide(nowElapsedMs = 1_000L + it * 100L) }
        assertTrue("a loop must not repost every 100 ms, got $allowed", allowed in 1..10)
    }
}
