"""
SuperCode 1-Tap Offline Python APK Starter
Run offline on Android or export as a standalone signed Android APK (Python 3.11 + 16KB aligned).
"""
import math
import time

def render_banner():
    print("=" * 44)
    print("  SUPERCODE PYTHON OFFLINE APK STARTER")
    print("  CPython 3.11 · Zero PC · 100% Offline")
    print("=" * 44)

def fibonacci_bench(n: int = 32):
    t0 = time.perf_counter()
    a, b = 0, 1
    for _ in range(n):
        a, b = b, a + b
    dt_ms = (time.perf_counter() - t0) * 1000.0
    print(f"[OK] Fib({n}) = {a:,} ({dt_ms:.3f} ms)")

def ascii_wave(frames: int = 8):
    print("
[LIVE WAVEFORM]")
    for i in range(frames):
        cols = int((math.sin(i * 0.7) + 1.0) * 14) + 2
        print(f"  t={i:02d} | " + "#" * cols)

if __name__ == "__main__":
    render_banner()
    fibonacci_bench(50)
    ascii_wave()
    print("
Ready! Tap Export APK in SuperCode IDE to ship this Python app.")
