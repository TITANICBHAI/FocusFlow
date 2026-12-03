package com.tbtechs.focusflow.enforcement.receivers

import android.content.Intent

/**
 * Which broadcasts the platform lets start a foreground service from the background.
 *
 * Android 12+ refuses the start unless the app has an exemption. The documented broadcast
 * exemptions are BOOT_COMPLETED, LOCKED_BOOT_COMPLETED and MY_PACKAGE_REPLACED. USER_UNLOCKED and
 * the OEM quick-boot action are not listed, so a refusal there is expected.
 */
internal object BootRecoveryPolicy {
    /** True when the platform documents [action] as an exemption for starting the service. */
    fun isExemptTrigger(action: String?): Boolean =
        action == Intent.ACTION_BOOT_COMPLETED ||
            action == Intent.ACTION_LOCKED_BOOT_COMPLETED ||
            action == Intent.ACTION_MY_PACKAGE_REPLACED

    /**
     * A refusal after an exempt trigger is a real problem worth telling the user about. After any
     * other trigger the start is only a best-effort extra try, and the exempt broadcast normally
     * follows it, so it stays quiet.
     */
    fun shouldPromptOnRefusal(action: String?): Boolean = isExemptTrigger(action)
}
