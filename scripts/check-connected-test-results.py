#!/usr/bin/env python3
"""Fail unless Android connected-test results contain real, passing tests."""

from __future__ import annotations

import sys
import xml.etree.ElementTree as ET
from pathlib import Path


def main() -> int:
    if len(sys.argv) != 2:
        print("usage: check-connected-test-results.py <results-dir>", file=sys.stderr)
        return 2

    root = Path(sys.argv[1])
    if not root.is_dir():
        print(f"connected-test results directory not found: {root}", file=sys.stderr)
        return 2

    files = sorted(root.rglob("TEST-*.xml"))
    if not files:
        print(f"no TEST-*.xml files found under {root}", file=sys.stderr)
        return 1

    total = failures = errors = skipped = 0
    for path in files:
        try:
            tree = ET.parse(path)
        except ET.ParseError as exc:
            print(f"cannot parse {path}: {exc}", file=sys.stderr)
            return 1
        suite = tree.getroot()
        total += int(suite.attrib.get("tests", "0"))
        failures += int(suite.attrib.get("failures", "0"))
        errors += int(suite.attrib.get("errors", "0"))
        skipped += int(suite.attrib.get("skipped", "0"))
        print(
            f"{path}: tests={suite.attrib.get('tests', '0')} "
            f"failures={suite.attrib.get('failures', '0')} "
            f"errors={suite.attrib.get('errors', '0')} "
            f"skipped={suite.attrib.get('skipped', '0')}",
        )

    print(f"Total: tests={total} failures={failures} errors={errors} skipped={skipped}")
    if total == 0:
        print("connected tests did not execute any test case", file=sys.stderr)
        return 1
    if failures or errors:
        print("connected tests reported failures or errors", file=sys.stderr)
        return 1
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
