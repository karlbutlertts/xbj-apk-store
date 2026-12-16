# Projector Guy 2.15.20 / 67

Small update from customer release 2.15.19/66. Adds an HTTPS announcement feed, bounded payloads, opt-in enabled Home-only display, expiry/min-version/model checks and once-per-installation delivery. Existing app manifest/permissions unchanged; signing certificate matches existing customer release. No test launcher included.

16 customer-source unit tests pass. Same announcement classes built into A5 test version 2.21.12/121 and tested on grey A5 .170: live announcement displayed and seen ID persisted. Full customer APK built and signature verified; not installed over the higher-version test APK. Existing customers receive the standard version-update alert; custom announcements require 2.15.20+. Android scheduling may delay delivery.
