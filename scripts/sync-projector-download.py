#!/usr/bin/env python3
"""Keep the fixed Downloader APK identical to the catalogue release."""
import argparse
import hashlib
import json
import pathlib
import shutil

def sync(root, fix=False):
    apps = json.loads((root / "apps.json").read_text())
    matches = [a for a in apps if a.get("packageName") == "com.projectorguy.app"]
    if len(matches) != 1:
        raise ValueError("Expected one Projector Guy catalogue entry")
    app = matches[0]
    filename = app["file"]
    if pathlib.Path(filename).name != filename or not filename.startswith("ProjectorGuyApp-"):
        raise ValueError("Expected a versioned Projector Guy APK filename")
    source = root / "apks" / filename
    expected = app.get("sha256", "")
    if len(expected) != 64 or hashlib.sha256(source.read_bytes()).hexdigest() != expected:
        raise ValueError("Versioned APK does not match catalogue SHA256")
    target = root / "apks" / "ProjectorGuyApp.apk"
    if not target.exists() or hashlib.sha256(target.read_bytes()).hexdigest() != expected:
        if not fix:
            raise ValueError("Downloader APK is stale; run with --fix")
        shutil.copyfile(source, target)
        print("Updated Downloader APK to " + filename)
    else:
        print("Downloader APK matches " + filename)

if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--fix", action="store_true")
    parser.add_argument("--root", type=pathlib.Path, default=pathlib.Path("."))
    args = parser.parse_args()
    sync(args.root, args.fix)
