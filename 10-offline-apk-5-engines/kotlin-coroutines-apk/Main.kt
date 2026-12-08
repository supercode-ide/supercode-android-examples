/**
 * SuperCode 1-Tap Offline Kotlin 2.2 APK Starter
 * Compiles locally with kotlinc 2.2 + D8 DEX -> Signed Standalone Android APK!
 */
fun main() {
    println("===========================================")
    println("  SUPERCODE KOTLIN 2.2 OFFLINE APK STARTER ")
    println("===========================================")
    val languages = listOf("Python 3.11", "Kotlin 2.2", "C++20 NDK", "Java 17", "HTML5 WebGL2")
    languages.forEachIndexed { idx, name ->
        println("  [${idx + 1}/5] Offline APK Engine Ready -> $name")
    }
    val primes = (2..100).filter { n -> (2 until n).none { n % it == 0 } }
    println("
Primes <= 100 (${primes.size} found): ${primes.joinToString(", ")}")
}
