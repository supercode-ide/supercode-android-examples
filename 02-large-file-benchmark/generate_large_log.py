#!/usr/bin/env python3
"""
SuperCode IDE — Large File Benchmark Generator (10 MB / 100 MB / 500 MB / 1 GB)
Generates a realistic structured server log with seeded ERROR & TRACE_ID markers
for benchmarking disk-backed pagination and streaming regex replace on Android.
Docs: https://supercode-ide.github.io/large-file-editor.html
"""
import os
import sys
import time

DEFAULT_SIZE_MB = 50  # Pass e.g. `100`, `500`, or `1024` as argv[1] for a 1 GB benchmark
OUT_FILE = "benchmark_server.log"


def generate_log(target_mb: int, out_path: str) -> None:
    target_bytes = target_mb * 1024 * 1024
    written = 0
    line_no = 0
    t0 = time.perf_counter()

    normal_tpl = "2026-11-29T08:{:02d}:{:02d}.{:03d}Z [INFO ] worker-{:02d} request_id=REQ-{:08d} status=200 latency_ms={:02d} path=/api/v2/compile\n"
    error_tpl  = "2026-11-29T08:{:02d}:{:02d}.{:03d}Z [ERROR] worker-{:02d} TRACE_ID=SC-ERR-{:06d} status=503 retryable=true upstream=edge-node-04\n"

    with open(out_path, "w", encoding="utf-8", buffering=1024 * 1024) as f:
        chunk = []
        chunk_bytes = 0
        while written < target_bytes:
            line_no += 1
            if line_no % 5000 == 0:
                line = error_tpl.format((line_no // 60000) % 60, (line_no // 1000) % 60, line_no % 1000, line_no % 16, line_no // 5000)
            else:
                line = normal_tpl.format((line_no // 60000) % 60, (line_no // 1000) % 60, line_no % 1000, line_no % 16, line_no, (line_no * 7) % 95)
            chunk.append(line)
            chunk_bytes += len(line)
            if chunk_bytes >= 512 * 1024:
                buf = "".join(chunk)
                f.write(buf)
                written += len(buf)
                chunk.clear()
                chunk_bytes = 0
        if chunk:
            buf = "".join(chunk)
            f.write(buf)
            written += len(buf)

    elapsed = time.perf_counter() - t0
    print(f"Generated {os.path.abspath(out_path)}")
    print(f"Size: {written / (1024 * 1024):.2f} MB | Lines: {line_no:,d} | Seeded [ERROR] rows: {line_no // 5000:,d} | Time: {elapsed:.2f}s")
    print("Tip: Open this file in SuperCode IDE and regex-search `TRACE_ID=SC-ERR-\\d+` to benchmark streaming search.")


if __name__ == "__main__":
    mb = int(sys.argv[1]) if len(sys.argv) > 1 else DEFAULT_SIZE_MB
    generate_log(max(1, mb), OUT_FILE)
