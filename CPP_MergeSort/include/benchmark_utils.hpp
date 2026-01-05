#pragma once
#include <algorithm>
#include <chrono>
#include <cstdint>
#include <iostream>
#include <random>
#include <string>
#include <vector>

namespace bench {

using Clock = std::chrono::steady_clock;

inline double ns_to_ms(std::int64_t ns) {
    return static_cast<double>(ns) / 1'000'000.0;
}

inline bool is_sorted_vec(const std::vector<int>& v) {
    return std::is_sorted(v.begin(), v.end());
}

inline std::vector<int> make_random_vec(std::size_t n, std::uint64_t seed) {
    std::mt19937 rng(static_cast<std::uint32_t>(seed));
    std::uniform_int_distribution<int> dist(
        std::numeric_limits<int>::min(),
        std::numeric_limits<int>::max()
    );
    std::vector<int> v(n);
    for (std::size_t i = 0; i < n; ++i) v[i] = dist(rng);
    return v;
}

// hw=16 -> depth=4 gibi: 2^depth ~ hw
inline int default_max_depth(unsigned hw) {
    if (hw < 1) hw = 1;
    int d = 0;
    while ((1u << d) < hw) ++d;
    return d;
}

template <typename SorterFn>
inline void run_case(const std::string& title,
                     const std::vector<int>& base,
                     int warmup, int measure,
                     SorterFn sorter) {
    std::cout << "\n" << title << "\n";
    std::vector<int> work(base.size());

    // Warm-up
    for (int i = 0; i < warmup; ++i) {
        work = base;
        sorter(work);
        if (!is_sorted_vec(work)) {
            std::cout << "  Warm-up: NOT SORTED (bug)\n";
            return;
        }
    }

    std::vector<std::int64_t> times;
    times.reserve(measure);

    for (int i = 0; i < measure; ++i) {
        work = base;

        auto start = Clock::now();
        sorter(work);
        auto end = Clock::now();

        if (!is_sorted_vec(work)) {
            std::cout << "  Run " << (i + 1) << ": NOT SORTED (bug)\n";
            return;
        }

        auto ns = std::chrono::duration_cast<std::chrono::nanoseconds>(end - start).count();
        times.push_back(ns);

        std::cout << "  Run " << (i + 1) << ": " << ns
                  << " ns  (" << ns_to_ms(ns) << " ms)\n";
    }

    std::sort(times.begin(), times.end());
    auto best = times.front();
    auto median = times[times.size() / 2];

    std::cout << "  BEST  : " << best
              << " ns  (" << ns_to_ms(best) << " ms)\n";
    std::cout << "  MEDIAN: " << median
              << " ns  (" << ns_to_ms(median) << " ms)\n";
}

} // namespace bench
