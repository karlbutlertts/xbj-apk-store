# Unified A5 review build — 16 December 2026

Private candidate: Projector Guy 2.21.2-a5-test, versionCode 111, package com.projectorguy.app. Test-only branch. Not in the customer catalogue; white A5 in-place testing is being recorded separately.

## Customer route

Keep the existing Downloader route for initial installation. Open Projector Guy, activate, choose A5 Pro, approve the device-local connection, select streaming apps and live TV apps, review improvements and Home helpers, run the jobs, choose new or original Home, then see the optional Entertainment reminder. A saved Home choice marks setup complete before that reminder; Home or reopening does not repeat completed setup.

The app, launcher, native Projector Guy hub, app library, verified single-APK installer, playback-history service, ITVX shade, picture shortcut and update-alert integration are in one APK. The signed TV Guide APK is included as an asset and installed on the projector during Home setup. Third-party apps still download from the library when selected; they are not all embedded in the main APK.

## Gaps addressed

- Activation is checked before entering the native A5 setup. An unfinished started setup resumes; the old update-time heuristic no longer falsely marks a never-activated installation complete.
- Setup completion requires a saved new/original Home choice and verified factory Boot app preference. Cancelling Home selection returns to the ready screen.
- App downloads check package, version, minimum Android, signing consistency and a catalogue SHA-256 where provided. Signing changes keep the installed copy during unattended setup; manual library replacement still requires explicit approval.
- Continue watching, optional online show-artwork lookup, ITVX shade and Home-only update alerts are offered in the setup journey. Their settings and services use this installation's package and its own local ADB key, not a Mac or another projector's IP.
- The remote picture shortcut only handles Menu; it does not take D-pad navigation away from Netflix or ITVX. Unsupported firmware produces an actionable message rather than success.
- First launch no longer opens broad all-files permission settings. Native install, playback access and default-Home fallback screens explain Android's next step before opening it.
- The launcher’s primary Projector Guy action and its own favourite open the included native hub. Normal library entries and locked Entertainment are kept separate.
- Personal Fire Stick favourites appear only when the optional Fire TV shortcut package is installed. A fresh customer unit is not given Karl's demo-only shortcuts.
- Home→Apps focuses the first tile for touch and remote entry. Back from Apps returns Home; Back on Home does not close the launcher. The status label removed at Karl's request stays removed.

## Verification completed

- Release APK builds; 36 unit checks pass, including activation/setup routing and completion gates, installer compatibility, catalogue and artwork rules.
- Offline browser flow check passes for the actual setup asset with a fixture bridge: connection explanation → app choices → six improvements → three Home options, with HD artwork automatic → job-status stages → explicit Home handoff. This is UI validation, not Android/device or playback verification.
- APK and included TV guide signatures verify against the same Projector Guy signing certificate. The guide asset size/hash is checked by the installer.
- The 22-screen review gallery passes its navigation check.
- Setup screenshots are local renders of the actual HTML assets with example statuses. The native hub and permission screens are layout previews. The populated Home example was captured from Karl's current A5, not a clean new unit.

## Still requires the new units

Do not call this customer-ready before testing both firmware variants. Obtain the CURRENT IP of the chosen white or grey test unit. Confirm whether it is genuinely fresh or already has Projector Guy; do not uninstall or clear an existing installation without Karl's instruction.

Test installation, real activation, projector selection, first local-ADB approval, app downloads/install outcomes, permission refusals and retries, available storage/compilation, touchscreen auto-hide, physical Menu, ITVX navigation/shade, new-Home selection, Home button, cold reboot, saved favourites, app drawer paging and restoring the original Home. Repeat on the other colour unit. No calibration, focus motor parameters or factory image settings are changed by this review work.

Continue watching depends on what each service shares. Artwork lookup can fail or be unavailable; keep existing artwork rather than promising every show will have HD artwork. Netflix keeps its existing native navigation; this build does not resolve Netflix TV certification or add a Netflix poster shade. ITVX shade still needs a smoothness check on each unit.

The native public library sends the remaining split-bundle entry through the existing installer library when necessary. Same-app single-APK installs use the shared verifier and signing-change confirmation. The included guide uses its bundle installer. These different installer paths need on-device checks.

## Source

Isolated working source: /tmp/pg-unified-a5-review, based on /tmp/pg-hybrid-test 2.20.14-a5-test. The source archive excludes signing keys, keystore.properties and hybrid/auth.json. Restore the existing private signing/auth configuration locally before rebuilding the archive; it is not a standalone source distribution with credentials.

This branch is for an explicitly requested test download. No public customer catalogue, Downloader code or customer notification is updated by this commit.

Final review edits: single-line performance/picture-mode/Continue watching descriptions; HD artwork is enabled automatically rather than offered as a setup toggle. The white A5 upgrade introduction uses a side-by-side layout to keep the preview clear of its footer.

## 2.21.4 test update

41 unit tests pass. Installed in place on white A5 .187; activation and favourites hashes unchanged. Optional compilation pauses below the 400 MiB reserve without blocking remaining setup. Home-choice WebView scales to the screen; actual-device screenshot verified. Home accessibility route handles the Home key only and matches the factory launcher package rather than an exact window class. Android Home tested; physical remote confirmation pending. Factory keystone notice remains unchanged: removable resource overlay rejected by factory signing/overlay policy. No firmware or calibration changes.

## Consolidated 2.21.8 / code117

See FRESH-SETUP-FIXES.md and validation.json for the final included changes and remaining checks. Installed on grey A5 .170, activation/favourites hashes unchanged. 47 unit tests pass; permission and progress browser fixtures pass. Actual Home/guide screenshots checked. One retained Home Activity measured. Full fresh setup/reboot of this final candidate still needs testing. Factory keystone notice remains unresolved.
