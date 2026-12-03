# Boot recovery and the foreground service (Android 10-15)

Read this before changing `BootReceiver`, `ForegroundTaskService`, the `<service>` entries or the
`RECEIVE_BOOT_COMPLETED` receiver in `AndroidManifest.xml`.

Last updated 2026-12-03 on branch `test`. Nothing here has been run on a device: the changes are
checked by CI (build plus unit tests) only. See "Device acceptance test" at the end.

## What problem this solves

After a reboot, FocusFlow restarts `ForegroundTaskService`, the ongoing status notification that
also keeps the blocker process alive. Two things went wrong on newer Android:

1. **Android 15 refuses some foreground-service types from a boot receiver.** The service used to be
   declared `dataSync`. A `BOOT_COMPLETED` receiver cannot launch `dataSync`, `camera`,
   `mediaPlayback`, `phoneCall`, `mediaProjection` or `microphone` services when the app targets
   Android 15; the platform throws `ForegroundServiceStartNotAllowedException`. `dataSync` is also
   stopped after six hours per 24 hours.
2. **Android 12+ refuses a background foreground-service start unless an exemption applies.**
   The documented broadcast exemptions are `BOOT_COMPLETED`, `LOCKED_BOOT_COMPLETED` and
   `MY_PACKAGE_REPLACED`. The page does not list `USER_UNLOCKED` or the OEM
   `QUICKBOOT_POWERON` action. An uncaught refusal crashed the app at boot.

Official sources (read on 2026-12-02):

- https://developer.android.com/develop/background-work/services/fgs/restrictions-bg-start
- https://developer.android.com/about/versions/15/behavior-changes-15
- https://developer.android.com/develop/background-work/services/fgs/service-types
- https://developer.android.com/privacy-and-security/direct-boot

The docs do not state when `BOOT_COMPLETED` arrives relative to unlock, and do not mention
`specialUse` in the boot restrictions. Both points are inferences, not documented facts.

## What the code does now

| Piece | File | Behaviour |
| --- | --- | --- |
| Service type | `AndroidManifest.xml` | `ForegroundTaskService` and `NetworkBlockerVpnService` declare only `specialUse`. No `dataSync`, and no `FOREGROUND_SERVICE_DATA_SYNC` permission. |
| Special-use subtype text | `AndroidManifest.xml` | A full sentence per service, because Play reviewers read it. |
| Refusal is caught | `enforcement/receivers/BootReceiver.kt` (`startService`) | Any exception from `startForegroundService` is caught and written to the in-app diagnostics log (`StartupLogger`). The app never crashes at boot. |
| Which triggers matter | `enforcement/receivers/BootRecoveryPolicy.kt` | `isExemptTrigger` is true for `BOOT_COMPLETED`, `LOCKED_BOOT_COMPLETED`, `MY_PACKAGE_REPLACED`. |
| Quiet vs loud refusal | `BootRecoveryPolicy.shouldPromptOnRefusal` | After an exempt trigger a refusal is an error and shows the resume notification. After `USER_UNLOCKED` or quick-boot the start is a best-effort extra try: logged at info level, nothing shown, because `BOOT_COMPLETED` normally follows. |
| Resume notification | `enforcement/ServiceResumeNotifier.kt` | "FocusFlow protection is paused. Tap to turn it back on." Channel `focusflow_resume_prompt`, id 1007. Needs notification permission on Android 13+. Tap opens `MainActivity` directly (a notification tap is a documented exemption; do not route it through a receiver, Android 12+ blocks that). |
| Clearing the prompt | `ForegroundTaskService.onStartCommand` | Cancels the notification as soon as the service is running again. |
| App-open recovery | `MainActivity.onStart` | Calls `ensureRunning()` when onboarding and background-service consent are done. This is the fallback that the notification tap relies on. |
| Other boot work | `BootReceiver.onReceive` | Task alarm reconcile, day-rating alarm, habit nudges, VPN watchdog and policy boundary are all armed before any service start, so a refused start loses only the notification and keep-alive. |

Why the non-exempt triggers still try to start the service: some devices may never deliver
`BOOT_COMPLETED` (OEM boot managers), so dropping the attempt could lose recovery entirely. The
attempt is harmless because the refusal is caught.

## Rules to keep

- Never declare `dataSync` (or any other type on the Android 15 boot-restricted list) on a service
  that a boot receiver starts. `ForegroundServiceManifestTest` pins this.
- Never let a `startForegroundService` call in a receiver throw. Keep the try/catch.
- Do not retry the start from the receiver after a refusal; the platform refuses again.
- Notification buttons and taps must open `MainActivity` directly, not through a receiver
  (see commit `42df5ce`).
- `specialUse` needs the `PROPERTY_SPECIAL_USE_FGS_SUBTYPE` property. The text must stay a real
  explanation (the test requires at least 60 characters).
- The restriction page only describes apps targeting Android 12+, so Android 10-11 behaviour is not
  confirmed from the docs. Treat 10-11 as unverified.

## Not done, and why

- **Play Console declaration (manual).** Apps targeting Android 14+ must declare their foreground
  service types under Policy > App content. This is outside the repo; the owner has to do it before
  a Play release.
- **Retry through an exact alarm or when the accessibility service reconnects.** Both depend on
  exemptions that can fail (exact-alarm permission revoked, no visible overlay window), so they are
  less dependable than the notification.
- **Making blocking independent of the foreground service.** The accessibility service lifecycle is
  managed by the system, so blocking may continue without it, but the docs do not promise a restart
  after reboot and some devices drop it. Needs an audit of what depends on the service first.

## History

- `42df5ce` Fix Android 14/15 foreground-service and notification-action compatibility
  (drop `dataSync`, catch refused boot start, manifest test).
- `7abc572` Log a refused boot service start to diagnostics.
- 2026-12-03 Narrow loud handling to exempt triggers, add the resume notification and clear it when
  the service runs, expand the special-use subtype text.

## Device acceptance test (owner-run, not yet done)

1. Android 15 phone, onboarding done, background-service consent on, notification permission
   granted. Reboot. Expect the status notification to return after unlock and no resume prompt.
2. Start a focus session, reboot. Expect the session card and blocking to come back.
3. Repeat on one Android 12-14 phone and one Android 10-11 phone.
4. To see the prompt: this needs a phone where the start is refused. If none refuses, the prompt
   path is covered only by code review and `BootRecoveryPolicyTest`.
5. Check Settings > Diagnostics for `BootReceiver` lines after each reboot.
