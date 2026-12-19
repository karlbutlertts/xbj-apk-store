# Combined A5 / 360 setup test — 19 December 2026

Status: private test only. Production APK has not been replaced.

## Confirmed this run

- Both backed-up test units were uninstalled and freshly installed with signed combined build 166. Uninstall + install took 9.4 seconds on A5 and 10.9 seconds on 360. These are installation times, not the full customer setup time.
- 360 native username/code sign-in passed and detected Black Edition correctly.
- 360 setup progressed through date/time guidance, its own device-local approval prompt, app detection, default optimisation choices, helper integration, dark setup, light/dark Home choice and Home selection. No Mac permission grant was used for setup.
- Existing streaming apps were detected and kept. This run did not download replacements for those apps.
- 360 selected helpers and playback notification access were active after setup. This does not prove playback capture works in every streaming app.
- Light Home opened with favourites and the unit's existing shared viewing feed. Known shows used bundled HD art; The Grand Tour used its service-logo fallback.
- Quick controls and Home settings were captured in light and dark themes. Home key returned to Projector Guy OS.
- Included TV guide installed through the normal Android confirmation and launched. Its initial illustrative rows were replaced by real BBC listings after refresh.
- Build 167 fixed the 360 picture API mismatch. Vivid was selected and read back; Standard was restored. A visual change on the wall was not independently observed.
- Build 168 fixed the 360 guide shortcut reopening setup. It opened com.projectorguy.guide directly in the real-device retest.
- Latest release APK builds; 84 unit tests pass, zero failures/errors. Manifest validation passes. Signing certificate matches the existing release key.
- Five phone browser gesture checks pass: centre select, double-tap mode change, directional edge in Swipe mode, vertical swipe, horizontal swipe. These browser checks do not replace a fresh A5 phone pairing test.

## Fixes included

- Correct 360 picture enum-to-HIDL parameter mapping.
- Direct installed-guide launch on 360.
- Smaller theme preview cards and internal content so descriptions/favourites fit above the setup footer.
- Suppress the obsolete OS-coming teaser in the new combined launcher.
- Phone remote shares XBJ branding, light/dark colours and rounded controls; clearer direction zones and mode guidance.

## Open acceptance checks / findings

- A5 automated access-code entry remains rejected. One evidence-based retry also failed; manual entry has been requested. A5 fresh setup, phone service pairing, phone focus-helper behaviour and reboot remain unsigned-off this run.
- Full physical touchscreen/remote use and every vendor endpoint have not been exercised this run. Do not mark all menus or all apps passed.
- Theme-card layout fix is source-preview checked; full patched setup replay on a device remains to be checked.
- Android still labels the bundled guide Projector Guy TV Guide, while our UI says Telly Grid TV Guide.
- First guide launch requires a separate installation approval; initial illustrative EPG rows are visible while the live feed loads.
- 360 reboot result is stored separately when complete.
- Screenshots under setup-previews are rendered from source. Screenshots under screenshots are real device captures. Failed A5 code entries are masked. Private backups are excluded from publication.

## Publication

Publish only to the existing private test URL. Do not replace main/apks/ProjectorGuyApp.apk until the release gate passes.

360 reboot passed: completed boot and returned to com.projectorguy.cinema.MainActivity without a Home press; selected helpers and playback listener persisted.
