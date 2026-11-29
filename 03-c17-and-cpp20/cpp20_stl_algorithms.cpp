// SuperCode IDE — Modern C++20 STL & std::span Demo
// Compile offline: clang++ -std=c++20 -O2 cpp20_stl_algorithms.cpp -o stl_demo
// Docs: https://supercode-ide.github.io/cpp-ide.html

#include <algorithm>
#include <iostream>
#include <numeric>
#include <span>
#include <string>
#include <vector>

struct BenchmarkResult {
    std::string engine;
    double elapsedMs;
};

double averageMs(std::span<const BenchmarkResult> items) {
    if (items.empty()) return 0.0;
    double sum = std::accumulate(
        items.begin(), items.end(), 0.0,
        [](double acc, const BenchmarkResult &r) { return acc + r.elapsedMs; }
    );
    return sum / static_cast<double>(items.size());
}

int main() {
    std::vector<BenchmarkResult> results = {
        {"WASM AST Parser", 1.8},
        {"Native SQLite 3.54", 0.9},
        {"Lua 5.4 VM", 0.4},
        {"GB Paged Reader", 2.1},
    };

    std::sort(results.begin(), results.end(), [](const auto &a, const auto &b) {
        return a.elapsedMs < b.elapsedMs;
    });

    std::cout << "=== SuperCode C++20 Benchmark Ranking ===\n";
    for (const auto &[engine, ms] : results) {
        std::cout << "  " << engine << " -> " << ms << " ms\n";
    }
    std::cout << "Average latency: " << averageMs(results) << " ms\n";
    return 0;
}
