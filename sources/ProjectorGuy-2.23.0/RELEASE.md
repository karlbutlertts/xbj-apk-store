# Projector Guy OS 2.23.0 — production release

One signed APK, com.projectorguy.app, version code 175. Explicitly authorised for main publication on 19 December 2026.

Stable download: https://raw.githubusercontent.com/karlbutlertts/xbj-apk-store/main/apks/ProjectorGuyApp.apk

- Same package and release signing certificate as public 2.15.20; updates install in place. Do not uninstall first.
- Production version has no private-test marker. Its updater reads main/apps.json. The private download will be promoted to these same APK bytes so test installations can move to the stable channel.
- Supported A5 Pro and XBJ 360 profiles share the APK and visual design; controls and helpers remain model-specific. Other detected models retain the existing web app rather than receiving unsupported projector controls.
- Guided setup, Home/theme choice, integrated library/tools, Continue Watching support and optional A5 phone control are included. Customer permissions/one-time local projector approval remain part of setup.
- The existing web app's release card now says Update now and calls AndroidBridge.checkForUpdates, with native download/browser fallback. It is once per release, still appears to users who dismissed the old teaser, and is hidden on installed version175 or later. Old coming-soon announcement disabled; the real version increase drives update notices.
- Existing public 2.15.20 schedules network checks around six hours; Android may delay them. Home alerts need their permissions/helper and appear on Home. New version checks while the selected Home is visible, including the original Home when its observation helper is enabled. Notifications do not install updates silently.

## Validation and limits

100 unit tests, manifest validation, release signature check, public web upgrade CTA, web activation migration and supported setup-restart checks passed. Both fixed and versioned APK paths are synchronised to the catalogue SHA256.

Prior on-device setup/reboot evidence: A5 through build172, 360 through build168. The latest clock review, repeat-notification and original-Home observation changes have not had another physical projector test; both units remain switched off. Full streaming-app/helper/touch acceptance and factory-reset first install remain open. Physical iPhone Home Screen installation has not been automated. No Netflix DRM, certification or picture-quality fix is claimed.

This directory retains a source snapshot of custom Java, tests and setup UI. Signing keys, local device keys, personal data and private backups are excluded. Embedded runtime assets remain in the distributed APK.
