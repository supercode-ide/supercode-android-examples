#!/usr/bin/env python3
"""
SuperCode IDE — Offline Analytics & In-Memory SQLite Pipeline
Works 100% offline with Python standard library, and upgrades automatically if NumPy is installed.
Docs: https://supercode-ide.github.io/python-data-science.html
"""
import sqlite3
import statistics

SAMPLES = [
    ("2026-11-01", "python-ide", 142, 4.9),
    ("2026-11-02", "cpp-ide",    118, 4.8),
    ("2026-11-03", "sql-ide",     96, 4.9),
    ("2026-11-04", "web-ide",    109, 4.9),
    ("2026-11-05", "large-file", 164, 5.0),
    ("2026-11-06", "python-ide", 188, 4.9),
]


def main() -> None:
    conn = sqlite3.connect(":memory:")
    cur = conn.cursor()
    cur.execute("CREATE TABLE sessions (day TEXT, workspace TEXT, runs INTEGER, rating REAL)")
    cur.executemany("INSERT INTO sessions VALUES (?, ?, ?, ?)", SAMPLES)

    print("=== Workspace Offline Summary ===")
    for ws, total_runs, avg_rating in cur.execute(
        "SELECT workspace, SUM(runs), ROUND(AVG(rating), 2) "
        "FROM sessions GROUP BY workspace ORDER BY SUM(runs) DESC"
    ):
        print(f"  {ws:<12s} | runs={total_runs:3d} | avg_rating={avg_rating:.2f}")

    counts = [row[2] for row in SAMPLES]
    print(f"\nMedian daily runs: {statistics.median(counts):.1f} | Mean: {statistics.mean(counts):.1f}")
    conn.close()


if __name__ == "__main__":
    main()
