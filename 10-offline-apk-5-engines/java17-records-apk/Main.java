import java.util.List;

/**
 * SuperCode 1-Tap Offline Java 17 APK Starter
 * Compiles via offline ECJ + D8 DEX -> Signed Standalone Android APK!
 */
public class Main {
    record EngineSpec(String name, String runtime, boolean offlineApk) {}

    public static void main(String[] args) {
        var specs = List.of(
            new EngineSpec("Python", "CPython 3.11 + Pyodide 3.12", true),
            new EngineSpec("Kotlin", "kotlinc 2.2 + Coroutines", true),
            new EngineSpec("C / C++", "Clang ARM64 NDK + WASI", true),
            new EngineSpec("Java", "Java 17 ECJ + D8 DEX", true),
            new EngineSpec("Web", "HTML5 + WebGL2 + HTTPS WebView", true)
        );
        System.out.println("=== SUPERCODE JAVA 17 OFFLINE APK STARTER ===");
        for (var s : specs) {
            System.out.printf("  %-8s | %-30s | APK=%s%n", s.name(), s.runtime(), s.offlineApk());
        }
    }
}
