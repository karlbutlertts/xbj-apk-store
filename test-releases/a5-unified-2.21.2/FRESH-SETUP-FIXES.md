# Consolidated A5 test package: 2.21.8 / 117

Test branch only. Customer release and catalogue are unchanged.

## Included
- Active app icon, subtle pulse, live byte progress and fractional overall progress during setup; completion tick.
- Keep setup awake while app/optimisation/helper processing is active.
- Plain-language app preparation text instead of package IDs.
- Permission cards: active tick, missing pulse, explicit grant instructions and automatic recheck on return.
- New/stock Home visual previews before choosing; missing bundled guide installs after choosing.
- Real guide screenshot fades to navy behind guide setup; streamlined Home completion.
- Entertainment end card button returns to the selected Home.
- Starter artwork and installed-app shortcuts for empty Home; replaced by genuine supported-app viewing history.
- Back saves favourites; Cancel remains explicit discard.
- Immediate on-Home streaming cleanup; keep guide/launcher/system helpers. Downloader exit cleanup excludes Android install/permission windows.
- Separate visible Home selection shortcut on stock app tray.
- Apps, updates & tools entry and compatible library UPDATE badges.
- Retire an older Home Activity if the OEM creates another instance in a separate task.
- Prior low-storage continuation and Home preview viewport fixes retained.

## Limits / next checks
Full fresh setup and reboot of 2.21.8 still need a new-unit run. Physical remote Home latency needs customer confirmation. Factory keystone completion notice size remains unchanged: Android rejected the removable overlay because it lacks the factory signing/overlay permission. GitHub APK download delivery remains slower than the independent connection test; clearer progress does not change hosting speed. Continue watching depends on app-provided metadata; starter artwork is illustrative and not fabricated viewing history. Apps may reopen more slowly after cleanup.

No signing keys, device account files or hybrid/auth.json are included in source snapshots.

## Follow-up: 2.21.10 / code119
Only missing permissions are offered; Android access is rechecked before opening settings and after return. Notification-listener grants are checked through NotificationManager with a bounded propagation wait. The redundant post-selection Home confirmation is removed. Starter cards now use distinct service-specific artwork (credits included), with genuine viewing history replacing them. Previous fixes retained.
