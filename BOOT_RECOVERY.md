# Boot recovery and the foreground service (Android 10-16)

Read this before changing `BootReceiver`, `ForegroundTaskService`, the `<service>` entries or the
`RECEIVE_BOOT_COMPLETED` receiver in `AndroidManifest.xml`.

Last updated 2026-12-06. Nothing here has been run on a device. The 2026-12-06 changes have not
been built as an APK either: only the pure-Kotlin policy tests and the manifest test were run, so
run CI before relying on them. See "Device acceptance test" at the end.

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

## Other start triggers (added 2026-12-06)

The boot broadcast is no longer the only way back. All of these go through
`ForegroundServiceKeeper.ensureRunning`, which needs background-service consent or a live session,
and logs a refusal instead of throwing.

| Trigger | When |
| --- | --- |
| Accessibility service connected | The system binds it on its own after a reboot or a kill. |
| Accessibility watchdog | Once a minute while the foreground service is down. |
| `LauncherActivity.onResume` | Users who use FocusFlow as their home app. |
| `ServiceKeepAliveReceiver` | Inexact alarm about every 15 minutes; does not wake a sleeping phone. |

Whether Android 12+ allows these background starts depends on an exemption. The battery-optimisation
exemption is documented. An exemption through the accessibility binding is an inference from AOSP
bind flags. Neither has been tested on a device.

**Crash-loop guard.** The foreground service shares its process with the accessibility service, so
a start that crashes must not be retried forever. The keeper records each attempt on disk first.
Failed attempts wait 1, 2, 4... minutes (30 at most); after three attempts that never reached the
foreground, background triggers stop until a reboot or a successful start. The boot receiver, app
open and the system's sticky restart are not limited by this.

**One rule for stored sessions.** `ServiceRecoveryPolicy.restore` is used by the boot receiver, the
service and the keeper. A reboot during a Pomodoro break restores the break; a break that ran out
while the phone was off resumes the session. Before this, a reboot during a break deleted the
session's blocking.

**Force-stop** cannot be survived: Android cancels the alarms and receivers until the user opens
the app.

## The status card can be swiped away on Android 14+ (added 2026-12-06)

The card ("Monitoring active - tap to open", or the session / break card) is the foreground
service's notification. Every mode builds it with `setOngoing(true)` through `StatusCardRenderer`.

| Android | Can the user swipe it away? | What FocusFlow does |
| --- | --- | --- |
| 10-12 (API 29-32) | No. It stays until the service stops. | Nothing; unchanged. |
| 13 (API 33) | No, because it is ongoing. The Task Manager "Stop" button still stops the whole app. | Nothing; unchanged. |
| 14, 15, 16 (API 34-36) | Yes while the phone is unlocked. Still not while locked or on "Clear all". | Puts the card back (below). |

**Why.** Android 14 changed `setOngoing(true)` so users can dismiss such notifications. The only
exemptions are media, call-style, enterprise device-policy and default-search-selector
notifications. FocusFlow is none of these, and pretending to be one would misrepresent the app, so
a truly non-dismissable card is not available. The service itself keeps running after a swipe
(inferred from the docs, see "Unverified"); only the card disappears.

**What was added.** Two triggers, both gated to Android 14+ so older versions run exactly as before:

1. **Delete intent (immediate).** On 14+ the card carries `setDeleteIntent`, pointing at
   `CardDismissedReceiver`. The receiver does nothing unless the service is in the foreground (so a
   late swipe event cannot restart a service that has stopped), then asks the service to re-post.
   The service re-posts with `startForeground()` on the same ID, the supported way to show a
   foreground service's notification again, rather than a plain `notify()`.
2. **Check once a minute (backstop).** `ForegroundTaskService.cardWatchRunnable` asks the system
   whether the card is still posted and re-posts it if not. This is what covers idle mode, which
   otherwise only refreshes when the app opens. Break mode already re-posts every second and focus
   mode every 30 seconds.

`CardRepostPolicy` (pure, unit-tested) decides each time. It re-posts only on Android 14+, only when
the service is in the foreground, notifications are allowed, and the card is missing. It also caps
re-posts at 6 per minute, so a card removed by something other than the user (an odd OEM, a
notification setting) cannot turn into a loop; the once-a-minute check restores it afterwards.

**Not changed:** the fallback card (used only if the real card cannot be built) has no delete
intent, and the Task Manager "Stop" button on Android 13+ cannot be blocked by any app.

**Verified:** the policy rules (`CardRepostPolicyTest`), the receiver being declared and not
exported (`ForegroundServiceManifestTest`), and the Android 14 behaviour change, its exemptions and
the Android 13 Task Manager, from the sources below.

**Unverified (needs the device test):**
- that the delete intent actually fires when an ongoing foreground card is swiped. One third-party
  write-up reports using it for this, but it is not in the Android documentation;
- that calling `startForeground()` again with the same ID brings back a card the user dismissed;
- that the service keeps running after a swipe;
- that Android 15 and 16 behave like 14 here (nothing found saying otherwise).

If the delete intent does not fire, the once-a-minute check still restores the card; the cost is up
to a minute without it. If posting again does not bring the card back, this workaround does
nothing, and nothing else breaks. The log keeps only the first three re-posts per service run and
then every 25th, so a card that keeps vanishing cannot push boot diagnostics out of the 500-line log.

Sources: <https://developer.android.com/about/versions/14/behavior-changes-all> (section on
non-dismissible notifications), <https://developer.android.com/about/versions/13/changes/fgs-manager>,
<https://developer.android.com/guide/components/foreground-services> (user can dismiss the
notification), and AOSP `NotificationManagerService.canBeNonDismissible` for the exemption list.

## Reading the diagnostics log

| Line | Meaning |
| --- | --- |
| `Received ...BOOT_COMPLETED Ns after boot` | When the broadcast reached the app. |
| `Connected Ns after boot` (Accessibility) | When the system bound the accessibility service. |
| `In foreground Ns after boot; notifications allowed=...` | The service is up. `false` or importance `0` means it runs but the card is hidden. |
| `startForeground failed: ...` | The start itself failed; the exception is named. |
| `Start requested by ... was refused` | Android refused a background start. |
| `no background-service consent stored` | The service is not wanted: onboarding was never finished. |
| `Status card was gone (...); posted it again` | Android 14+: the user swiped the card away and it was restored. `dismissed by user` is the delete intent, `periodic check` the once-a-minute backstop. |
| `Could not check the status card` | Android 14+: asking the system which notifications are posted failed. Logged once; the card then stays dismissed. |
| `Could not ask the service to restore its card` | The delete-intent receiver could not reach the service. The once-a-minute check still restores the card. |
| `ProcessExit` lines (Android 11+) | Why earlier processes ended. |
| `Crash` lines | Uncaught exception, written before the process died. |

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
- Keep the card re-post gated to Android 14+ and capped (`CardRepostPolicy`). Do not remove the cap:
  it is what stops a card dismissed by something other than the user from looping.
- `CardDismissedReceiver` must stay `exported="false"` and must not start the service when it is not
  already in the foreground. `ForegroundServiceManifestTest` pins the declaration.
- Do not make the card look like a media or call notification to avoid dismissal.

## Not done, and why

- **Play Console declaration (manual).** Apps targeting Android 14+ must declare their foreground
  service types under Policy > App content. This is outside the repo; the owner has to do it before
  a Play release.
- **Repairing installs that have `onboarding_complete` but no consent.** Editing the profile no
  longer creates this state, but existing ones are only logged. Sending them back through
  onboarding is a product decision.
- **Asking for notification permission more firmly on Android 13+.** Onboarding still treats it as
  optional, so the service can run with no visible card.
- **`onInterrupt` in the accessibility service** removes its watchdog and usage tracking and only a
  reconnect restores them. Needs a device test before changing.
- **The moved-clock duration check** does not actually protect a session: the service's tick ends
  it as soon as the wall-clock end time has passed.
- **A card that cannot be swiped on Android 14+.** Not available to this app (see the section above).
  The workaround brings the card back after a swipe; it does not prevent the swipe, and for the
  moment it is gone the card is not there. The Task Manager "Stop" button (Android 13+) cannot be
  blocked at all, and it stops the whole app, accessibility service included.
- **Making blocking independent of the foreground service.** The accessibility service lifecycle is
  managed by the system, so blocking may continue without it, but the docs do not promise a restart
  after reboot and some devices drop it. Needs an audit of what depends on the service first.

## History

- `42df5ce` Fix Android 14/15 foreground-service and notification-action compatibility
  (drop `dataSync`, catch refused boot start, manifest test).
- `7abc572` Log a refused boot service start to diagnostics.
- 2026-12-03 Narrow loud handling to exempt triggers, add the resume notification and clear it when
  the service runs, expand the special-use subtype text.
- 2026-12-06 Put the status card back after a swipe on Android 14+ (delete intent plus a
  once-a-minute check, capped). On branch `test`; not device-tested.

## Device acceptance test (owner-run, not yet done)

1. Android 15 phone, onboarding done, background-service consent on, notification permission
   granted. Reboot. Expect the status notification to return after unlock and no resume prompt.
2. Start a focus session, reboot. Expect the session card and blocking to come back.
3. Repeat on one Android 12-14 phone and one Android 10-11 phone.
4. To see the prompt: this needs a phone where the start is refused. If none refuses, the prompt
   path is covered only by code review and `BootRecoveryPolicyTest`.
5. Check Settings > Diagnostics for the lines in the table above after each reboot.
6. Start a session, start a break, reboot during the break. Expect the break, then blocking.
7. Leave the phone for several hours with a block on. Try a blocked app first, then read the log.
8. Android 14, 15 and 16 phones, phone unlocked, idle card showing: swipe the card away. Expect it
   back within a second or two (delete intent) or at most a minute (backstop), and a
   `Status card was gone` line in the log saying which. Run
   `adb shell dumpsys notification --noredact | grep -A3 com.tbtechs.focusflow` to confirm it is
   posted, and `adb shell dumpsys activity services com.tbtechs.focusflow` to confirm the service
   never stopped. If the line says `periodic check` every time, the delete intent is not firing.
9. Same phones: swipe during a break and during a focus session, and swipe five times quickly.
   Expect the card back each time, and no endless loop (the cap holds it at 6 per minute).
10. Lock the phone and try to clear the card from the lock screen; expect it to stay.
11. One Android 13 phone and one Android 10-12 phone: the card cannot be swiped, and no `Status card
    was gone` lines appear.
