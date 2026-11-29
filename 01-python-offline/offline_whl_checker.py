#!/usr/bin/env python3
"""
SuperCode IDE — Offline Python Runtime & Local .whl Readiness Checker
Run directly offline on Android (zero internet, zero root).
Docs: https://supercode-ide.github.io/python-pip-manager.html
"""
import importlib.util
import platform
import sqlite3
import sys

CORE_CANDIDATES = [
    "numpy",
    "pandas",
    "matplotlib",
    "scipy",
    "sklearn",
    "cv2",
    "PIL",
    "requests",
    "bs4",
    "sympy",
]


def main() -> None:
    print("=== SuperCode Offline Python Runtime Audit ===")
    print(f"Python Version : {sys.version.split()[0]}")
    print(f"Platform       : {platform.system()} ({platform.machine()})")
    print(f"SQLite Engine  : {sqlite3.sqlite_version}")
    print("\nInstalled Scientific / Utility Packages:")
    for pkg in CORE_CANDIDATES:
        status = "INSTALLED" if importlib.util.find_spec(pkg) is not None else "available via offline .whl / PIP"
        print(f"  - {pkg:<12s}: {status}")


if __name__ == "__main__":
    main()
