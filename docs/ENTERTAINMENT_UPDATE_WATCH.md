# Local Entertainment update watch

Runs on Karl's Mac. Reads LinkDrop's normal public web catalogue with an isolated headless Chrome profile. Tracks only apps already listed in `apps.json` under Entertainment; it never automatically adds unrelated apps.

`python3 scripts/entertainment_update_watch.py scan`

Stages at most two downloads per run. APK identity, increasing Android version code, certificate continuity, minimum SDK and ARMv7 compatibility are checked against the existing catalogue APK. Changed certificates, split packages, larger minimum SDKs, unavailable metadata or oversized files are held. APKs remain outside Git until tested.

Every new batch must ask Karl for the current test-unit IP. There is **no remembered/default IP**.

`python3 scripts/entertainment_update_watch.py test --device CURRENT_IP`

Tests only that explicitly named LAN unit. Uses in-place installation, never uninstall/data clearing. Records two foreground checks, app-owned UI, error-screen checks and a private screenshot. A splash screen or uninspectable UI is not an automatic pass. Accounts, paid subscriptions and playback are not certified by a launch test. A failed candidate stays held and is not published. Failed updated apps are not automatically downgraded because newer app data may be incompatible with old versions.

`python3 scripts/entertainment_update_watch.py publish`

Only passing, byte-identical candidates are published. Rechecks current catalogue identity/signing, uses immutable versioned APK filenames, writes hashes and minimal validation records, stages only known updater/release paths, and performs an ordinary non-force push to main. Existing Git hooks remain active. Downloads from the pushed commit are hashed again. Raw device screenshots, UI text, IPs, download tokens and account data stay in the private Mac state directory and are not committed.

State: `~/ProjectorGuyApp/work/entertainment-update-watch/`. Dependencies: local Chrome, Android SDK build tools 35.0.0/platform-tools, JDK 17 and official Git LFS in the state's `tools/bin`. Never log credential-bearing Git remote URLs. Existing dirty working trees are not used; run from the attached dedicated worktree.

The projector itself already quietly compares installed packages with the Projector Guy catalogue through its existing update job. This Mac workflow keeps that catalogue current after validation; it does not scrape LinkDrop from every customer's projector or silently install untested APKs.

If an app’s actual first-run terms explicitly prohibit redistribution without written permission, hold publication until Karl confirms that permission. Record the confirmation in private local state; never infer it from an install request. This does not prevent personal device updating or publication of other passing apps.
