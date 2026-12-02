#!/usr/bin/env python3
"""Fail when the release SBOM contains a dependency license outside the allowlist."""

from __future__ import annotations

import json
import sys
from pathlib import Path

ALLOWED = {
    "0bsd",
    "apache-2.0",
    "bsd-2-clause",
    "bsd-3-clause",
    "cc0-1.0",
    "isc",
    "mit",
    "mpl-2.0",
    "unlicense",
}


def normalize(value: str) -> str:
    return " ".join(value.lower().replace("_", "-").split())


def license_ids(component: dict) -> list[str]:
    found: list[str] = []
    for entry in component.get("licenses", []):
        if not isinstance(entry, dict):
            continue
        expression = entry.get("expression")
        if expression:
            found.append(expression)
        license_obj = entry.get("license")
        if isinstance(license_obj, dict):
            for key in ("id", "name"):
                value = license_obj.get(key)
                if value:
                    found.append(value)
    return found


def is_allowed(value: str) -> bool:
    normalized = normalize(value)
    if normalized in ALLOWED:
        return True
    # SPDX expressions such as "Apache-2.0 OR MIT".
    parts = [part.strip() for part in normalized.replace("(", "").replace(")", "").split(" or ")]
    return all(part in ALLOWED for part in parts if part)


def main() -> int:
    if len(sys.argv) != 2:
        print("usage: check-sbom-licenses.py <bom.json>", file=sys.stderr)
        return 2

    path = Path(sys.argv[1])
    if not path.is_file():
        print(f"SBOM not found: {path}", file=sys.stderr)
        return 2

    document = json.loads(path.read_text(encoding="utf-8"))
    components = document.get("components", [])
    if not components:
        print("SBOM contains no components", file=sys.stderr)
        return 1

    violations: list[str] = []
    checked = 0
    for component in components:
        name = component.get("name", "<unknown>")
        version = component.get("version", "<unknown>")
        ids = license_ids(component)
        if not ids:
            violations.append(f"{name}@{version}: missing license")
            continue
        checked += 1
        if not all(is_allowed(value) for value in ids):
            violations.append(f"{name}@{version}: {', '.join(ids)}")

    print(f"Checked {checked}/{len(components)} components in {path}")
    if violations:
        print("Disallowed or missing licenses:", file=sys.stderr)
        for violation in violations:
            print(f"  - {violation}", file=sys.stderr)
        return 1

    print("All release dependency licenses are allowlisted.")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
