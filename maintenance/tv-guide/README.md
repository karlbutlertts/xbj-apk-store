# TV Guide maintenance

Keep upstream TellyGrid source and Projector Guy changes separate. `upstream.json` identifies the exact published source base and upstream release already checked. `projector-guy.patch` contains the current Projector Guy layer against that base; the complete released source is linked in the manifest.

Check official releases, including alpha tags, upstream main changes, and the update endpoint used by the upstream in-app updater. Compare versions within their own package track: upstream version codes are not Projector Guy guide version codes.

Apply upstream changes in an isolated candidate and reapply the Projector Guy layer deliberately. Preserve package `com.projectorguy.guide`, existing signing identity, installed-data compatibility, guide integration, broadcaster routing, memory limits and asynchronous discovery. Keep upstream licence notices. Increment the Projector Guy guide version code independently.

Run build and unit checks, then validate applicable devices and broadcaster launches before publishing. If devices are unavailable, keep a prepared candidate and report that testing is pending. Do not call untested playback verified. Retain source and patch artefacts with every release.

Publish the APK and its exact checksum/version to the existing customer catalogue together, using a fresh branch head and a leased ref update. Verify the usual public catalogue and APK bytes. Customer installation remains an Android-confirmed update. Keep the main app's bundled guide aligned in its next separately tested release.
