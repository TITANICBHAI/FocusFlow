package com.tbtechs.focusflow.enforcement.receivers

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Android 12+ only lets a receiver start a foreground service for the broadcasts the platform
 * documents as exempt: BOOT_COMPLETED, LOCKED_BOOT_COMPLETED and MY_PACKAGE_REPLACED. USER_UNLOCKED
 * and the OEM quick-boot action are not on that list, so a refusal there is expected, not a fault.
 */
class BootRecoveryPolicyTest {
    @Test
    fun bootCompletedIsAnExemptTrigger() {
        assertTrue(BootRecoveryPolicy.isExemptTrigger("android.intent.action.BOOT_COMPLETED"))
    }

    @Test
    fun packageReplacedIsAnExemptTrigger() {
        assertTrue(BootRecoveryPolicy.isExemptTrigger("android.intent.action.MY_PACKAGE_REPLACED"))
    }

    @Test
    fun userUnlockedIsNotAnExemptTrigger() {
        assertFalse(BootRecoveryPolicy.isExemptTrigger("android.intent.action.USER_UNLOCKED"))
    }

    @Test
    fun oemQuickBootIsNotAnExemptTrigger() {
        assertFalse(BootRecoveryPolicy.isExemptTrigger("android.intent.action.QUICKBOOT_POWERON"))
    }

    @Test
    fun missingActionIsNotAnExemptTrigger() {
        assertFalse(BootRecoveryPolicy.isExemptTrigger(null))
    }

    @Test
    fun onlyExemptTriggersRaiseTheResumePrompt() {
        assertTrue(BootRecoveryPolicy.shouldPromptOnRefusal("android.intent.action.BOOT_COMPLETED"))
        assertFalse(BootRecoveryPolicy.shouldPromptOnRefusal("android.intent.action.USER_UNLOCKED"))
    }
}
