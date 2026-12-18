#!/usr/bin/env python3
"""Verify the patch bundle and its generated metadata."""
import json
from pathlib import Path
from zipfile import ZipFile

root = Path(__file__).resolve().parents[2]
config = json.loads((root / "config.json").read_text())
bundles = list((root / "patches/build/libs").glob("*.mpp"))
assert len(bundles) == 1 and bundles[0].stat().st_size > 0, "Expected one nonempty MPP"

patches = json.loads((root / "patches-list.json").read_text())["patches"]
expected = {"Bypass Google Play Install Check", "Custom Minecraft Package", "Premium"}
assert len(patches) == len(expected) and {p["name"] for p in patches} == expected, "Unexpected patch list"
for patch in patches:
    assert patch["default"], f"Patch not enabled by default: {patch['name']}"
    packages = patch["compatiblePackages"]
    assert packages and all(p["packageName"] == "io.mrarm.mctoolbox" for p in packages), patch["name"]

# The selected value must actually be present in compiled patch code.
package_bytes = config["mcpackage"].encode("ascii")
with ZipFile(bundles[0]) as archive:
    assert any(
        package_bytes in archive.read(entry)
        for entry in archive.infolist()
        if entry.filename.endswith((".dex", ".class"))
    ), "Configured package missing from compiled bundle"

print(f"Validated {bundles[0].name} with all three Toolbox patches")
