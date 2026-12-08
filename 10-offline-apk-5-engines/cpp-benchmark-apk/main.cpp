#include <chrono>
#include <cmath>
#include <iostream>
#include <vector>

/**
 * SuperCode 1-Tap Offline C++20 APK Starter
 * Compiles natively to ARM64 NDK libapp.so (16KB page aligned) or WASI standalone APK!
 */
int main() {
    using namespace std::chrono;
    auto t0 = steady_clock::now();
    constexpr int N = 200000;
    std::vector<bool> is_prime(N + 1, true);
    is_prime[0] = is_prime[1] = false;
    for (int i = 2; i * i <= N; ++i) {
        if (is_prime[i]) {
            for (int j = i * i; j <= N; j += i) is_prime[j] = false;
        }
    }
    int count = 0;
    for (int i = 2; i <= N; ++i) if (is_prime[i]) ++count;
    auto ms = duration_cast<milliseconds>(steady_clock::now() - t0).count();
    std::cout << "==========================================\n";
    std::cout << "  SUPERCODE C++20 OFFLINE APK STARTER\n";
    std::cout << "==========================================\n";
    std::cout << "Primes up to " << N << ": " << count << " (computed in " << ms << " ms)\n";
    return 0;
}
