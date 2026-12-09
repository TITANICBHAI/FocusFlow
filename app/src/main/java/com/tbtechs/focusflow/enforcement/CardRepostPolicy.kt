package com.tbtechs.focusflow.enforcement

/**
 * When to put the foreground-service status card back after the user swipes it away.
 *
 * Android 14 (API 34) made `setOngoing(true)` foreground notifications dismissable while the phone
 * is unlocked. Below Android 14 the card cannot be swiped, so none of this applies there and the
 * behaviour stays exactly as it was.
 *
 * Pure Kotlin so the rules run in plain JVM tests. The service gathers the inputs (SDK level,
 * whether the card is currently posted, whether notifications are allowed) and acts on the answer.
 *
 * Keep one instance for the life of the service: it remembers recent reposts to cap them.
 *
 * @param maxPerWindow most reposts allowed inside [windowMs]. A card that is dismissed by something
 *   other than the user (an odd OEM, a notification setting) must not turn into a repost loop.
 */
class CardRepostPolicy(
    private val maxPerWindow: Int = DEFAULT_MAX_PER_WINDOW,
    private val windowMs: Long = DEFAULT_WINDOW_MS,
) {
    private val recent = ArrayDeque<Long>()

    /**
     * True when the card should be posted again now. A true answer counts against the cap; a false
     * answer never does, so checks that find nothing to do cannot use up the budget.
     *
     * @param nowElapsedMs monotonic time (SystemClock.elapsedRealtime), so clock changes are harmless.
     */
    fun shouldRepost(
        sdkInt: Int,
        serviceInForeground: Boolean,
        notificationsAllowed: Boolean,
        cardVisible: Boolean,
        nowElapsedMs: Long,
    ): Boolean {
        if (!dismissalPossible(sdkInt)) return false
        if (!serviceInForeground) return false
        if (!notificationsAllowed) return false
        if (cardVisible) return false

        while (recent.isNotEmpty() && nowElapsedMs - recent.first() >= windowMs) recent.removeFirst()
        if (recent.size >= maxPerWindow) return false

        recent.addLast(nowElapsedMs)
        return true
    }

    companion object {
        /** First Android version where an ongoing foreground notification can be swiped away. */
        const val FIRST_SDK_WITH_DISMISSIBLE_ONGOING = 34

        const val DEFAULT_MAX_PER_WINDOW = 6
        const val DEFAULT_WINDOW_MS = 60_000L

        fun dismissalPossible(sdkInt: Int): Boolean = sdkInt >= FIRST_SDK_WITH_DISMISSIBLE_ONGOING
    }
}
