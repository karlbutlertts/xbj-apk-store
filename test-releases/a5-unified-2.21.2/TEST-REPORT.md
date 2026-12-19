# Projector Guy OS unified customer test — 19 December 2026

## Package

One APK, `com.projectorguy.app`, version 2.22.6-unified-test (160). Same release signing identity as the A5 app. Both models installed the exact hash-verified Git download successfully. Test channel only; stable production catalogue was not changed.

## Confirmed in this audit

- Existing launcher APKs, settings and history backed up privately before replacement. Streaming apps and their logins were not removed.
- One APK selects the A5 or supported Android 14 black 360 profile. Black 360 shown correctly during setup.
- Fresh package uninstall/reinstall tested on both models with the earlier combined candidate. Current final build installed in place successfully on both.
- Native sign-in succeeded on 360. A5 automated code entry dropped digits; its existing activation alone was restored from backup to continue setup. A5 fresh native login remains an acceptance check.
- On-device ADB connection approved on both models. 360 required a reboot to clear a stale ignored approval; genuine Always allow / Allow prompt accepted through the device UI. No Mac permission grants were used to make these fresh setup helpers pass.
- Both setup flows reached Home choice with improvements saved and helpers connected. A5 includes phone-remote introduction; 360 does not.
- App setup detected installed streaming apps instead of downloading duplicates. These tests selected zero new streaming-app downloads, so this is not a fresh download-batch timing result.
- All 75 unit tests, release build/lint gate, setup JavaScript syntax and manifest checks passed.
- Home, Apps and app options captured in both themes on both models. Final 360 Quick controls now opens Image zoom, auto-keystone settings, four-corner adjustment, picture modes, Wi-Fi and Bluetooth; A5 opens its own autofocus controls.
- App and favourite order persistence code included; directional move menu and Android uninstall confirmation flow included. Touch drag-to-reorder is not implemented.
- Artwork disk writes persist in app files across reboot and use atomic writes. Low-resolution/unavailable artwork uses a full-region branded service fallback. Ambiguous TV-series searches require series metadata; title-only matching cannot guarantee a correct show.
- Projector Guy library, tools and updates are integrated into the native hub.
- A5 phone-remote permission enabled via its own consent UI; pairing page loaded, local pairing succeeded, accessibility readiness true, one directional command returned OK in 0.158 seconds. Session then disconnected and stopped. This is not an iPhone ergonomics test.

## Bugs fixed during this run

- 360 foreground helper service lacked the base FOREGROUND_SERVICE permission and crashed repeatedly.
- 360 Quick controls link still opened the A5 menu.
- Returning from Android settings could leave 360 helper repair paused.
- Interrupted setup could stay on a processing screen.
- First-run web teaser/blank activation replaced by native activation and projector confirmation.
- Optional app compilation could hold up setup; now time-bounded and can finish later.
- A5/360 setup shared model wording and phone-remote theme mismatches.
- Failed artwork provider stopped alternate lookup; simultaneous artwork downloads could conflict.
- Film titles could pick an unrelated same-name TV series; now use a service fallback when identification is uncertain.
- First reboot lost A5 selection/picture/translation helpers and left the 360 on stock Home despite its saved default. Startup restore and stock-Home redirection added; final reboot result recorded below.

## Timings

Earlier fresh combined candidate: A5 APK install 12.34 seconds; 360 9.86 seconds, plus initial-screen capture approximately 9–10 seconds. The previous code159 hash-verified package installed in place in 11.26 seconds on A5 and 15.61 seconds on 360. Code160 also installed successfully, but was not separately timed. These are ADB delivery/install measurements, not customer Wi-Fi downloads. The setup walkthrough included debugging and deliberate pauses, so no defensible complete customer setup time was measured.

## Remaining customer release gates

- Final-build clean setup from first launch on a brand-new unit of each model, especially A5 native code entry.
- Physical remote and touchscreen smoothness; screenshots/ADB input do not prove how the hardware feels.
- iPhone combined-pad ergonomics, edge taps, centre toggle, double-tap selection and actual focus indication across streaming apps.
- Full streaming playback/login/return-to-episode tests and artwork capture across every app. Fire Stick playback metadata is not available to the local A5 watcher.
- Confirm physical autofocus/keystone, sound and image output. Menu routing alone does not verify the projected result.
- End-to-end fresh app-download/install batch; 360 launcher-to-uninstall completion and move-order persistence through reboot. A5 opened Android’s uninstall prompt and a temporary test app was removed with remote Left/OK; touch automation did not confirm it.
- 360 approval behaviour on other firmware variants; unsupported firmware must not be advertised as verified.

## Final reboot result

A5: new Home was foreground after reboot; playback watcher, ITVX selection, picture shortcut, English factory menus and update service were all bound.

360: watcher and selected helpers were bound after reboot, and Android resolved Home to our launcher. Nevertheless the factory launcher stayed in front. Pressing Home opened ours. Automatic boot into the new launcher is still a release blocker for 360.

## Release verdict

Ready for controlled testing, not yet signed off as a finished customer release. No claim of universal artwork, fully silent setup, universal helpers, or measured performance improvement.

Screenshots are retained in the local customer-release audit gallery.
