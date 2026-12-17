<p align="center">
  <img src="assets/supercode_banner_v3.png" alt="SuperCode IDE — Offline Code Editor, 120 FPS 3D Stage & 5-Engine APK Builder for Android" width="100%" />
</p>

# SuperCode Android Examples — 5-Engine Offline APK, 120 FPS 3D Stages & Full-Stack Mobile IDE Templates

[![Google Play](https://img.shields.io/badge/Google%20Play-4.5%E2%98%85%2B%20SuperCode%20IDE-22C55E?style=for-the-badge&logo=google-play&logoColor=white)](https://play.google.com/store/apps/details?id=com.phoenixglobal.supercodeeditor)
[![Watch 1080p60 Demo](https://img.shields.io/badge/YouTube-1080p60%203D%20%26%20APK%20Demo-FF0000?style=for-the-badge&logo=youtube&logoColor=white)](https://www.youtube.com/watch?v=oGt1NW4SQKQ)
[![Official Website](https://img.shields.io/badge/Official%20Docs-32%20Languages-38BDF8?style=for-the-badge)](https://supercodeide.app/)
[![License: MIT](https://img.shields.io/badge/Templates%20License-MIT-F59E0B?style=for-the-badge)](LICENSE)

> **Build, run 120 FPS 3D graphics, and export real signed Android APKs 100% offline on ANY Android 8.0+ phone — no PC, no root, no 1 GB desktop bloat.**
>
> Featuring **9 real 5-Language 120 FPS 3D Stage demos**, **5-Engine 1-Tap Offline APK starters** (Python 3.11, Kotlin 2.2, C++20 NDK, Java 17, HTML5/WebGL2), **1 GB large-file benchmarks**, and **BYOK AI Coding Copilot** workflows for **[Code Editor: SuperCode IDE](https://play.google.com/store/apps/details?id=com.phoenixglobal.supercodeeditor)**.

<p align="center">
  <img src="assets/supercode_3d_apk_demo.gif" alt="SuperCode IDE 5-Language 120 FPS 3D Stage & 5-Engine Offline APK Demo" width="640" />
</p>

---

## Why Developers & Students Use SuperCode IDE on Android

| Capability | **SuperCode IDE (Native Android)** | Heavy Desktop-Port / WebView IDEs |
| :--- | :--- | :--- |
| **Base Install Size & Startup** | **~50 MB native IDE · ~127 ms cold start** | 200+ MB download (~1 GB unpacked), slow cold boot |
| **Device Compatibility** | **Android 8.0+ · 64-bit & 32-bit** (runs smoothly on budget phones) | Often Android 13+ & 64-bit ARM only |
| **1-Tap Offline APK Export** | **5 Engines (Python · Kotlin · C++ NDK · Java 17 · HTML5)** | Not supported |
| **Native 120 FPS 3D / GPU Graphics** | **5-Language GPU 3D Stage (9 built-in demos)** | Terminal-only / no native GPU stage |
| **Private BYOK & Local Offline AI** | **On-Device Offline AI + Direct BYOK (Gemini · DeepSeek · OpenAI · Claude · OpenRouter · Local Ollama) + Red-Green Diff** | Varies / extension setup required |
| **1 GB+ Large Log / CSV Files** | **120Hz Disk Pagination (42 MB flat heap · 34 encodings)** | WebView OOM freezes on >30 MB files |
| **Native UI Languages** | **32 Languages** (incl. Hindi, Indonesian, Arabic, Vietnamese, Bengali, Portuguese, Russian, Japanese, Korean) | Typically 10–13 languages |

---

## Included Runnable Templates & Benchmarks (Clone & Run Offline!)

| Folder | Stack | What You Can Build & Run Offline |
| :--- | :--- | :--- |
| [**`09-3d-stage-5-languages/`**](09-3d-stage-5-languages/) | **Python · Kotlin · C++ · Java · WebGL2** | **9 real 120 FPS GPU 3D Stage demos** (4D Tesseract, Raymarchers, OpenGL ES 3.0, Coroutine Galaxy, Synthwave WebGL2) — all exportable to APK! |
| [**`10-offline-apk-5-engines/`**](10-offline-apk-5-engines/) | **5-Engine APK Hub** | **5 starter apps** ready for 1-Tap Offline Signed APK Export (touch HTML5 arcade game, Python 3.11, Kotlin 2.2, C++20 NDK, Java 17) |
| [**`11-python-turtle-and-shaders/`**](11-python-turtle-and-shaders/) | **Python Fractal & GLSL ES 300** | 50,000-segment Dragon Curve & Koch Snowflake (`turtle`) + 34-line interactive GLSL ES 300 Raymarch Plasma shader |
| [**`12-native-android-ui-apk/`**](12-native-android-ui-apk/) | **Java 17 Native Android UI** | Complete zero-dependency Material-style Scientific Calculator (`ScientificCalcActivity.java`) exporting to a `~45 KB` signed APK |
| [`01-python-offline/`](01-python-offline/) | **Python 3.11 / 3.12** | Offline environment check, `.whl` PIP pack verification, pure-Python & NumPy/Pandas analytics |
| [`02-large-file-benchmark/`](02-large-file-benchmark/) | **GB Large Files** | Generates 10 MB – 1 GB structured logs with seeded regex targets to test 120Hz disk pagination |
| [`03-c17-and-cpp20/`](03-c17-and-cpp20/) | **GNU C17 & C++20** | Lock-free ring buffer (`c17_pointer_ringbuffer.c`) & modern C++20 STL (`cpp20_stl_algorithms.cpp`) |
| [`04-java17-records-sqlite/`](04-java17-records-sqlite/) | **Java 17** | `record`, `sealed interface`, pattern matching, and multi-class compilation |
| [`05-web-php82-sqlite/`](05-web-php82-sqlite/) | **PHP 8.2 + PDO SQLite** | Zero-setup local dynamic PHP 8.2 + SQLite web app on mobile localhost HTTP server |
| [`06-sqlite354-analytics/`](06-sqlite354-analytics/) | **SQLite 3.54.1** | Window functions (`RANK()`, running totals), `FTS5` full-text search & JSON aggregation |
| [`07-lua54-and-shell/`](07-lua54-and-shell/) | **Lua 5.4 & Shell** | Metatables OOP + `<close>` guards + non-root Android `awk`/`sed`/`grep` pipeline |
| [`08-javascript-es2024/`](08-javascript-es2024/) | **JavaScript ES2024** | Offline async pipelines, `Map` analytics, and JSON formatting |

---

## Quick Start in 30 Seconds (Works in Airplane Mode)

1. Install **[Code Editor: SuperCode IDE on Google Play](https://play.google.com/store/apps/details?id=com.phoenixglobal.supercodeeditor)** (`~50 MB` · `v1.56.02` · Android 8.0+, Chromebook & Samsung DeX).
2. Clone this repo directly inside SuperCode's built-in **Visual Git Client**:
   ```text
   https://github.com/supercode-ide/supercode-android-examples.git
   ```
3. Open any file under `09-3d-stage-5-languages/` or `10-offline-apk-5-engines/`, tap **Run** to see 120 FPS native output, or tap **Menu → Export APK** to build & install your own standalone Android app right on your phone!
4. Optional: Tap **AI** on the toolbar to connect your free **Google Gemini API key** (or DeepSeek, OpenAI, Claude, OpenRouter, or local Ollama) with hardware-encrypted BYOK storage!

---

## Official Guides & Community Links (32 Languages)

- **Official Website & Complete User Guide (32 Languages)**: https://supercodeide.app/ · https://supercodeide.app/guide/
- **120 FPS Native 3D Stage & OpenGL ES 3.0 IDE**: https://supercodeide.app/3d-stage-android-ide.html
- **5-Engine Offline APK Builder (Python / Kotlin / Java / C++ / HTML5)**: https://supercodeide.app/build-apk-on-phone-offline.html
- **Private BYOK & On-Device Local AI Coding Assistant**: https://supercodeide.app/ai-code-editor-android-byok.html
- **Smart Code Editor (Offline WASM AST + 70+ Languages)**: https://supercodeide.app/code-editor.html
- **Python Offline IDE & `.whl` Guide**: https://supercodeide.app/python-ide.html · https://supercodeide.app/articles/android-offline-python-312-whl-guide.html
- **Kotlin 2.2, C++20 & Java 17 Offline Compilers**: https://supercodeide.app/kotlin-coding-app-compiler-android.html · https://supercodeide.app/cpp-ide.html · https://supercodeide.app/java-ide.html
- **Code on Chromebook (No Linux) & Samsung DeX**: https://supercodeide.app/code-on-chromebook-without-linux.html · https://supercodeide.app/samsung-dex-tablet-ide.html
- **GB Large File Editor Whitepaper**: https://supercodeide.app/articles/open-1gb-log-files-android-without-oom.html
- **Visual Git Client & SFTP/FTPS Remote Workspace**: https://supercodeide.app/git-client.html · https://supercodeide.app/sftp-client.html
- **YouTube Official 1080p60 Demo**: https://www.youtube.com/watch?v=oGt1NW4SQKQ
- **XDA Developers Thread**: https://xdaforums.com/t/app-8-0-supercode-ide-offline-python-3-12-c-c-20-java-17-php-8-2-sqlite-ide-1gb-file-editor-visual-git.4811603/
- **Localized Docs**: [中文](https://supercodeide.app/zh/) · [हिन्दी](https://supercodeide.app/hi/) · [Bahasa Indonesia](https://supercodeide.app/id/) · [Português](https://supercodeide.app/pt/) · [Español](https://supercodeide.app/es/) · [Русский](https://supercodeide.app/ru/) · [日本語](https://supercodeide.app/ja/) · [한국어](https://supercodeide.app/ko/) · [العربية](https://supercodeide.app/ar/) · [Tiếng Việt](https://supercodeide.app/vi/)

## License

MIT License — see [LICENSE](LICENSE). All template source files in this repository are free to learn from, remix, and export into your own Android APKs.
