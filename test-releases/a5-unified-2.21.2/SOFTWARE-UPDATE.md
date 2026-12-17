# Projector Guy software updates

Private A5 test build 2.21.19, code 128. Home settings > Software update.

Test builds use this branch metadata; customer builds use the existing main app catalogue. No firmware updates or production catalogue changes. Downloads require a newer version and SHA-256 from the channel. The shared installer verifies package, version, Android compatibility and signing compatibility; self-update can never uninstall the app to change keys.

53 unit tests passed. Signing certificate unchanged. Device UI acceptance recorded separately; do not equate a build with completed OTA installation.

## Device acceptance

Grey A5 updated from code127 to128 through the native page: real download, verified staging and Android update confirmation. Installed version128 read back; favourites and completed-setup preference hashes unchanged. Exact commit APK download hash matches.

First-time permission caveat: this firmware only showed NLFactoryMenu on the unknown-source page. Projector Guy REQUEST_INSTALL_PACKAGES was explicitly enabled by ADB for this test. The customer first-permission flow remains unresolved and must not be claimed automatic. Automatic return after self-update was not verified; the updated page was reopened for readback. No customer/main release published.
