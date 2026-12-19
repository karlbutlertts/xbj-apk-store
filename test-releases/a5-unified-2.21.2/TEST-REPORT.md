# Combined A5 / 360 test — 19 December 2026

Private test build 174 (2.22.20-unified-test). Prior on-device evidence below was collected on builds through 172. Production APK has not been replaced.

## Latest requested changes

- Theme choice uses complete, real light/dark launcher Home screenshots, not miniature reconstructed UI. Confirmed on the A5 display. Setup itself stays dark.
- A5 phone cards explain Safari → Share → Add to Home Screen; Android → browser menu → Add to Home screen. QR popup and phone browser help repeat the steps. Open the saved shortcut on the same Wi-Fi when the projector is on; the phone does not launch itself. Address changes require a new QR scan. First use of a separate Home Screen web-app context may require pairing once.
- A5 access code works: the first diagnostic field contained 10 digits after a 12-digit automated injection. Slow entry was privately compared to the supplied code, matched all 12 digits and signed in successfully. Validation rules were not weakened. Added masked-by-default Show code and an explicit incomplete-code message.
- Screenshots are downloadable PNGs and a ZIP through HTTPS. No HTML/XML, live pairing codes, bearer tokens or private backups are included in that download.

## Confirmed on A5

- Native sign-in and A5 identification.
- Installed Netflix, Prime Video, NOW TV, Disney+, YouTube and live-TV apps detected and retained; this run did not replace them.
- Optimisation and selected helper integration completed.
- Phone setup cards, automatic QR after enable, clear Home Screen instructions and ready paired control service.
- Authenticated phone D-pad commands accepted.
- Stop phone remote stays off when Home opens; re-enabling keeps the same pairing.
- Full screenshot theme card, dark Home selection, included guide installation and completion to the selected Home.
- Original boot-only service start was late. Build172 also starts the opted-in phone service when Home resumes, while respecting Stop and permission guards.

## Confirmed on 360 earlier this audit

- Fresh installation, native sign-in, correct Black Edition identification and completed customer setup.
- Device-local approval prompt, installed-app detection, optimisation, selected helper integration, theme choice and selected Home.
- Branded picture-mode API fixed. Vivid read back correctly; Standard restored. No independent wall-image visual assessment was made.
- Included guide installed through Android approval; real listings replaced initial illustrative rows after refresh.
- Guide shortcut fixed to open the installed guide directly.
- Reboot returned to Projector Guy OS without a Home press; selected helpers and playback listener remained enabled.

## Automated and packaging checks

- Release APK built, 84 unit tests pass, zero failures. Manifest checks pass.
- Five browser gesture tests pass: centre select, double-tap mode switch, edge direction during Swipe mode, horizontal swipe and vertical swipe.
- Release certificate matches the existing signing key. The hosted APK download is hash-checked after publication.

## Remaining acceptance / limitations

- This is not a complete physical test of every streaming app, every vendor control or every light/dark submenu. Those checks remain open; do not call it a finished customer release.
- Actual iPhone Add to Home Screen interaction has not been performed by automation. Native service startup, pairing persistence and browser gesture logic are tested separately.
- Android still labels the included guide Projector Guy TV Guide; launcher UI says Telly Grid TV Guide.
- Setup durations include pauses for inspection and screenshots; installation alone took 9.4s on A5 and 10.9s on 360 during the initial fresh install. These are not full setup timings.
- Test units were fresh app installations, not factory-reset firmware for this run. USB debugging was already enabled.

## Latest A5 reboot result

Passed: selected Home and saved phone pairing were ready at the post-reboot check.

## Build173 date/time setup

- Both profiles show live projector date, time, time-zone ID/name, automatic-time and automatic-time-zone state.
- Opens the original Android/projector Date & time screen. For the UK, explains Europe/London; elsewhere the customer chooses the local zone. No timezone is silently inferred or overwritten.
- On return, readback refreshes and confirmation resets. The next step requires the customer to confirm and the review snapshot to save successfully.
- Clock settings remain reachable from the welcome screen during a failed/pending online scan and from native code entry.
- Live clock refresh changes text only, preserving remote focus.
- Release build, original signing certificate, 84 unit tests and manifest checks pass. Fourteen browser UX checks pass across A5 and 360.
- Projectors remain off. The native settings route/readback and saved review still need physical device acceptance. A system automatic-time flag is not proof of correct network synchronisation; the customer explicitly reviews the displayed values.

## Build174 customer feedback / update notification hardening

- An anonymised pilot report describes improved responsiveness, low Netflix picture quality and repeated bottom-right update notices. The notification itself and installed version/model are not yet supplied; its exact source is not confirmed. Netflix quality has not been diagnosed or changed.
- Confirmed code gaps: queued offers were not rechecked against installed/already-shown versions at replay time; last-batch identity alone was insufficient.
- Recheck eligibility at queue, delivery and display; ignore installed/equal/older, already-shown or removed packages; deduplicate duplicate catalogue versions.
- Record shown versions monotonically and durably; migrate legacy own-app notification state; clear the displayed pending payload. Click destinations use the actual displayed payload, not a subsequently cleared/replaced queue.
- Keep offers on Home after its two-second settle delay and retain the existing check cooldown. Titles identify the affected app instead of calling every update a Projector Guy update.
- 96 unit tests pass (12 new regressions), build and manifest checks pass. Native notification display/lifecycle remains untested because both projectors remain off. Production APK is unchanged.
