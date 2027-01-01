"""Check the current Android distribution against the working tree before publishing."""
import json
from pathlib import Path
from zipfile import ZipFile

root = Path(__file__).resolve().parents[1]
build = root / "android/app/build"
outputs = build / "outputs"
metadata = json.loads((outputs / "apk/release/output-metadata.json").read_text())
apk, = metadata["elements"]
source = outputs / "source" / f"OnePods-{apk['versionName']}-source.zip"

with ZipFile(source) as archive:
    if not archive.getinfo("android/gradlew").external_attr >> 16 & 0o100:
        raise SystemExit("Gradle wrapper is not executable")
    for path in ["LICENSE", "NOTICE.md", "android/gradlew", "android/gradle/wrapper/gradle-wrapper.jar",
                 "android/app/build.gradle.kts", "android/version.properties", "tools/media.py",
                 "docs/dependencies.json"]:
        if archive.read(path) != (root / path).read_bytes():
            raise SystemExit(f"Source archive mismatch: {path}")
    for path in (root / "android/app/src").rglob("*"):
        if path.is_file() and path.name != ".DS_Store":
            if archive.read(path.relative_to(root).as_posix()) != path.read_bytes():
                raise SystemExit(f"Missing or stale source: {path}")
    for binary, prefix in [(outputs / "apk/release" / apk["outputFile"], ""),
                           (outputs / "bundle/release/app-release.aab", "base/")]:
        with ZipFile(binary) as package:
            for name in ["LICENSE", "NOTICE.md", "Inter-OFL.txt"]:
                path = "assets/licenses/" + name
                source_path = name if name != "Inter-OFL.txt" else "android/app/src/main/" + path
                if package.read(prefix + path) != archive.read(source_path):
                    raise SystemExit(f"{binary.name} has stale notices: {name}")

inventory = json.loads((build / "generated/aboutLibraries/release/res/raw/aboutlibraries.json").read_text())
if inventory != json.loads((root / "docs/dependencies.json").read_text()):
    raise SystemExit("Review release dependency changes and update docs/dependencies.json")
for library in inventory["libraries"]:
    licenses = library.get("licenses", [])
    if not licenses or any(not inventory["licenses"][key].get("content") for key in licenses):
        raise SystemExit(f"Missing license text for {library['uniqueId']}")
print(f"Verified packaged notices, {len(inventory['libraries'])} dependency records and {source.name}")
