package com.tbtechs.focusflow.enforcement

/**
 * Pure rules shared by everything that can bring [ForegroundTaskService] back: the boot receiver,
 * the accessibility reconnect, the keep-alive alarm and the service's own restart. Any of them can
 * be first to run after a reboot or a kill, so they must all judge the stored session the same way.
 */
internal object ServiceRecoveryPolicy {
    /** Wait after one failed background start; it doubles with each further failure. */
    private const val FIRST_QUIET_MS = 60_000L
    private const val MAX_QUIET_MS = 30 * 60_000L

    /** Starts that never reached the foreground before background triggers give up until reboot. */
    private const val MAX_UNCONFIRMED = 3

    /** Slack allowed by the duration check, matching the original boot receiver. */
    private const val DURATION_SLACK_MS = 60_000L

    enum class Restore {
        ACTIVE,
        BREAK,
        /** A break ran out while the process was dead; the session continues. */
        RESUME_AFTER_BREAK,
        NONE,
    }

    data class StoredSession(
        val focusActive: Boolean,
        val breakUntilMs: Long,
        val endMs: Long,
        val durationMs: Long,
        val lastWrittenMs: Long,
    )

    fun restore(session: StoredSession, nowMs: Long): Restore = with(session) {
        if (breakUntilMs > nowMs) return Restore.BREAK
        if (focusActive) {
            // Same duration check the boot receiver has always used. It does not extend a
            // session: the service sees that the end time has passed and runs its normal
            // task-end handling instead of silently dropping the session.
            val withinDuration = durationMs > 0L && lastWrittenMs > 0L &&
                nowMs - lastWrittenMs < durationMs + DURATION_SLACK_MS
            return if (endMs > 0L && (endMs > nowMs || withinDuration)) Restore.ACTIVE else Restore.NONE
        }
        // A break stores focus_active=false. Its marker is the only sign the session is still on.
        if (breakUntilMs > 0L && endMs > nowMs) Restore.RESUME_AFTER_BREAK else Restore.NONE
    }

    /** The idle service needs the user's background-service consent; a live session does not. */
    fun shouldKeepAlive(consented: Boolean, restore: Restore): Boolean =
        consented || restore != Restore.NONE

    /**
     * Background start attempts since the service last ran properly. [unconfirmed] attempts never
     * reached the foreground (the process may have crashed); [refused] ones threw a catchable error.
     */
    data class StartHistory(
        val bootCount: Int,
        val lastAttemptElapsedMs: Long,
        val unconfirmed: Int,
        val refused: Int,
    )

    fun mayAttemptStart(nowElapsedMs: Long, bootCount: Int, history: StartHistory?): Boolean {
        if (history == null || history.bootCount != bootCount) return true
        if (history.unconfirmed >= MAX_UNCONFIRMED) return false
        val doublings = (history.unconfirmed + history.refused - 1).coerceIn(0, 10)
        val quiet = (FIRST_QUIET_MS shl doublings).coerceAtMost(MAX_QUIET_MS)
        return nowElapsedMs - history.lastAttemptElapsedMs >= quiet
    }
}
