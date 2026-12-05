# SuperCode Android Examples — Offline Mobile IDE Templates & Benchmarks

[![Google Play](https://img.shields.io/badge/Google%20Play-4.9%E2%98%85%20SuperCode%20IDE-F5C451?style=for-the-badge&logo=google-play&logoColor=black)](https://play.google.com/store/apps/details?id=com.phoenixglobal.supercodeeditor)
[![Official Website](https://img.shields.io/badge/Official%20Docs-32%20Languages%20%C2%B7%2061%20Guides-38BDF8?style=for-the-badge)](https://supercodeide.app/)
[![Product Hunt](https://img.shields.io/badge/Product%20Hunt-SuperCode%20IDE-DA552F?style=for-the-badge&logo=producthunt&logoColor=white)](https://www.producthunt.com/products/supercode-ide)
[![License: MIT](https://img.shields.io/badge/License-MIT-22C55E?style=for-the-badge)](LICENSE)

> **100% runnable, zero-root, offline-first code examples & large-file benchmarks** crafted for Android developers, computer science students, and mobile DevOps engineers using **[Code Editor: SuperCode IDE](https://supercodeide.app/)**.
>
> **中文简介**：精选一套可在安卓手机**完全离线、免 Root 直接编译运行**的多语言工程示例与 1GB 级大文件压测脚本，覆盖 Python（含离线 `.whl` 检查）、C17、C++20、Java 17、JavaScript ES2024、PHP 8.2 + PDO SQLite、SQLite 3.54（FTS5 / 窗口函数）、Lua 5.4 与 Linux Shell，配套 [SuperCode IDE 中文官方文档](https://supercodeide.app/zh/) 与 [工程深度专题](https://supercodeide.app/zh/articles/)。

---

## Included Runnable Examples & Matching Guides

| Folder | Language / Stack | What It Demonstrates | Official Deep-Dive Guide |
| :--- | :--- | :--- | :--- |
| [`01-python-offline/`](01-python-offline/) | **Python 3.11 / 3.12** | Offline environment check, `.whl` readiness, pure-Python + optional NumPy/Pandas analytics | [Python IDE & Offline PIP/.whl Guide](https://supercodeide.app/python-ide.html) · [PIP Manager](https://supercodeide.app/python-pip-manager.html) |
| [`02-large-file-benchmark/`](02-large-file-benchmark/) | **GB Large Files** | Generates customizable 10 MB – 1 GB structured log files with seeded regex patterns to benchmark 120Hz disk pagination | [GB Large File Editor Guide](https://supercodeide.app/large-file-editor.html) · [1GB Paging Whitepaper](https://supercodeide.app/articles/open-1gb-log-files-android-without-oom.html) |
| [`03-c17-and-cpp20/`](03-c17-and-cpp20/) | **GNU C17 & C++20** | Lock-free ring buffer & pointer lab (`c17_pointer_ringbuffer.c`) + modern C++20 `std::span` / STL algorithms (`cpp20_stl_algorithms.cpp`) | [C17 Compiler](https://supercodeide.app/c-compiler.html) · [C++20 Compiler](https://supercodeide.app/cpp-ide.html) |
| [`04-java17-records-sqlite/`](04-java17-records-sqlite/) | **Java 17** | `record`, `sealed interface`, pattern matching, and multi-class workflow | [Java 17 IDE for Android](https://supercodeide.app/java-ide.html) |
| [`05-web-php82-sqlite/`](05-web-php82-sqlite/) | **PHP 8.2 + PDO SQLite** | Zero-setup local dynamic PHP 8.2 + SQLite task board running on mobile localhost HTTP server | [Web, PHP & WASM Studio](https://supercodeide.app/web-ide.html) · [PHP PDO SQLite Guide](https://supercodeide.app/php-server-pdo-sqlite-android.html) |
| [`06-sqlite354-analytics/`](06-sqlite354-analytics/) | **SQLite 3.54.1** | Window functions (`RANK()`, running totals), `FTS5` full-text search, and JSON aggregation | [SQL & SQLite Studio](https://supercodeide.app/sql-ide.html) · [SQL Analytics](https://supercodeide.app/sql-window-functions-fts5-json.html) |
| [`07-lua54-and-shell/`](07-lua54-and-shell/) | **Lua 5.4 & Shell** | Metatables OOP + `<close>` resource guards + non-root Android `awk`/`sed`/`grep` log pipeline | [Lua 5.4 IDE](https://supercodeide.app/lua-ide.html) · [Linux Shell & Kotlin](https://supercodeide.app/shell-ide.html) |
| [`08-javascript-es2024/`](08-javascript-es2024/) | **JavaScript ES2024** | Offline async pipelines, `Map` analytics, and JSON formatting | [JavaScript & Node Offline IDE](https://supercodeide.app/javascript-ide.html) |

---

## Quick Start on Android (No Root, Works in Airplane Mode)

1. Install **[Code Editor: SuperCode IDE on Google Play](https://play.google.com/store/apps/details?id=com.phoenixglobal.supercodeeditor)** (Android 8.0+).
2. Clone this repository directly inside SuperCode's built-in **[Visual Git Client](https://supercodeide.app/git-client.html)**:
   ```text
   https://github.com/supercode-ide/supercode-android-examples.git
   ```
3. Open any file (`.py`, `.c`, `.cpp`, `.java`, `.php`, `.sql`, `.lua`, `.sh`, `.js`) and tap **Run** — zero cloud login required.

---

## Full Documentation, Whitepapers & DevOps Guides (32 Languages)

- **Smart Code Editor (Offline WASM AST + 70+ Languages)**: https://supercodeide.app/code-editor.html
- **Engineering Articles & Benchmarks Hub**: https://supercodeide.app/articles/
- **Visual Git Client (Time Machine Diffs & Conflict Resolver)**: https://supercodeide.app/git-client.html
- **SFTP / FTPS (TLS 1.3) / FTP Remote Workspace**: https://supercodeide.app/sftp-client.html
- **AI Search / LLM Corpus (`llms.txt` & `llms-full.txt`)**: https://supercodeide.app/llms.txt · https://supercodeide.app/llms-full.txt
- **XDA Developers Community Thread**: https://xdaforums.com/t/app-8-0-supercode-ide-offline-python-3-12-c-c-20-java-17-php-8-2-sqlite-ide-1gb-file-editor-visual-git.4811603/
- **简体中文文档**: https://supercodeide.app/zh/ · **Русский**: https://supercodeide.app/ru/ · **Español**: https://supercodeide.app/es/ · **Português**: https://supercodeide.app/pt/ · **日本語**: https://supercodeide.app/ja/

---

## Phoenix Global Studios Ecosystem

- **[Code Editor: SuperCode IDE](https://supercodeide.app/)** — Offline Android Code Editor & Full-Stack Mobile IDE ([Google Play](https://play.google.com/store/apps/details?id=com.phoenixglobal.supercodeeditor) · [YouTube Demo](https://www.youtube.com/watch?v=C4AcQIV2sk4))
- **[FM Radio: HiFi Radio AM FM](https://hifiradio.app/)** — Live Bilingual Radio Captions & 32-Band HiFi DSP Audio Studio ([Google Play](https://play.google.com/store/apps/details?id=com.hifiradio.fmradio))

## License

MIT License — see [LICENSE](LICENSE).
