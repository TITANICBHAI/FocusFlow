---
name: Boot recovery and foreground service
description: Android 12-15 rules for restarting ForegroundTaskService after boot; what was changed and why, and what is still unverified on a device.
---

Android 15 refuses `dataSync` (and camera, mediaPlayback, phoneCall, mediaProjection, microphone) foreground services from a boot receiver, and Android 12+ refuses any background foreground-service start without an exemption. The documented broadcast exemptions are `BOOT_COMPLETED`, `LOCKED_BOOT_COMPLETED` and `MY_PACKAGE_REPLACED`; `USER_UNLOCKED` and the OEM quick-boot action are not listed.

**Why:** a refused start used to crash the app at boot. The fix keeps only the `specialUse` type, catches the refusal in `BootReceiver`, logs it, and shows a "tap to resume" notification (`ServiceResumeNotifier`) when an exempt broadcast was refused. `BootRecoveryPolicy` decides which triggers are loud.

**How to apply:** before touching `BootReceiver`, `ForegroundTaskService` or the manifest `<service>` entries, read `BOOT_RECOVERY.md` at the repo root. Keep the try/catch, never add `dataSync`, keep notification taps opening `MainActivity` directly. Device acceptance (reboot on Android 15, 12-14 and 10-11) is still owner-run and not done; CI only proves it compiles and the unit tests pass.
