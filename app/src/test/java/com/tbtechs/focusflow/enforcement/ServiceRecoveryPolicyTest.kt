package com.tbtechs.focusflow.enforcement

import com.tbtechs.focusflow.enforcement.ServiceRecoveryPolicy.Restore
import com.tbtechs.focusflow.enforcement.ServiceRecoveryPolicy.StartHistory
import com.tbtechs.focusflow.enforcement.ServiceRecoveryPolicy.StoredSession
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Boot, the accessibility reconnect and the service's own restart can each be first to run after a
 * reboot or a kill, so all of them must judge the stored session the same way.
 */
class ServiceRecoveryPolicyTest {
    private val now = 1_000_000_000L

    private fun restore(
        focusActive: Boolean = false,
        breakUntilMs: Long = 0L,
        endMs: Long = 0L,
        durationMs: Long = 0L,
        lastWrittenMs: Long = 0L,
    ) = ServiceRecoveryPolicy.restore(
        StoredSession(focusActive, breakUntilMs, endMs, durationMs, lastWrittenMs),
        now,
    )

    @Test
    fun runningSessionIsRestored() {
        assertEquals(Restore.ACTIVE, restore(focusActive = true, endMs = now + 600_000))
    }

    @Test
    fun finishedSessionIsNotRestored() {
        assertEquals(Restore.NONE, restore(focusActive = true, endMs = now - 1))
    }

    @Test
    fun unexpiredBreakIsRestoredAsBreak() {
        assertEquals(Restore.BREAK, restore(breakUntilMs = now + 60_000, endMs = now + 600_000))
    }

    @Test
    fun breakThatEndedWhilePhoneWasOffResumesTheSession() {
        assertEquals(
            Restore.RESUME_AFTER_BREAK,
            restore(breakUntilMs = now - 1, endMs = now + 600_000),
        )
    }

    @Test
    fun breakMarkerLeftBehindByAFinishedSessionIsIgnored() {
        assertEquals(Restore.NONE, restore(breakUntilMs = now - 1, endMs = 0L))
    }

    @Test
    fun sessionBootStillHandlesIsNotSilentlyDropped() {
        assertEquals(
            Restore.ACTIVE,
            restore(
                focusActive = true,
                endMs = now - 1,
                durationMs = 600_000,
                lastWrittenMs = now - 300_000,
            ),
        )
    }

    @Test
    fun sessionOlderThanItsDurationIsNotRestored() {
        assertEquals(
            Restore.NONE,
            restore(
                focusActive = true,
                endMs = now - 1,
                durationMs = 60_000,
                lastWrittenMs = now - 3_600_000,
            ),
        )
    }

    @Test
    fun activeFlagWithoutAnEndTimeIsNotRestored() {
        assertEquals(Restore.NONE, restore(focusActive = true, endMs = 0L))
    }

    @Test
    fun consentedUserKeepsTheServiceAlive() {
        assertTrue(ServiceRecoveryPolicy.shouldKeepAlive(consented = true, restore = Restore.NONE))
    }

    @Test
    fun idleServiceIsNotStartedWithoutConsent() {
        assertFalse(ServiceRecoveryPolicy.shouldKeepAlive(consented = false, restore = Restore.NONE))
    }

    @Test
    fun liveSessionKeepsTheServiceAliveWithoutTheConsentFlag() {
        listOf(Restore.ACTIVE, Restore.BREAK, Restore.RESUME_AFTER_BREAK).forEach {
            assertTrue(it.name, ServiceRecoveryPolicy.shouldKeepAlive(consented = false, restore = it))
        }
    }

    private fun mayAttempt(
        nowElapsedMs: Long,
        unconfirmed: Int = 0,
        refused: Int = 0,
        bootCount: Int = 7,
    ) = ServiceRecoveryPolicy.mayAttemptStart(
        nowElapsedMs,
        bootCount,
        StartHistory(bootCount = 7, lastAttemptElapsedMs = 100_000, unconfirmed = unconfirmed, refused = refused),
    )

    @Test
    fun firstStartAttemptIsAllowed() {
        assertTrue(ServiceRecoveryPolicy.mayAttemptStart(5_000, bootCount = 7, history = null))
    }

    @Test
    fun retryRightAfterARefusalIsHeldBack() {
        assertFalse(mayAttempt(nowElapsedMs = 110_000, refused = 1))
    }

    @Test
    fun retryAfterTheQuietPeriodIsAllowed() {
        assertTrue(mayAttempt(nowElapsedMs = 160_000, refused = 1))
    }

    @Test
    fun repeatedRefusalsWaitLonger() {
        assertFalse(mayAttempt(nowElapsedMs = 100_000 + 5 * 60_000, refused = 4))
        assertTrue(mayAttempt(nowElapsedMs = 100_000 + 8 * 60_000, refused = 4))
    }

    @Test
    fun theWaitStopsGrowingAtThirtyMinutes() {
        assertTrue(mayAttempt(nowElapsedMs = 100_000 + 30 * 60_000, refused = 40))
    }

    /** The service shares its process with the accessibility service, so a crashing start must not loop. */
    @Test
    fun startsThatKeepDyingStopBeingRetried() {
        assertFalse(mayAttempt(nowElapsedMs = 100_000 + 24 * 3_600_000, unconfirmed = 3))
    }

    @Test
    fun aRebootAllowsAFreshAttempt() {
        assertTrue(mayAttempt(nowElapsedMs = 20_000, unconfirmed = 3, bootCount = 8))
    }
}
