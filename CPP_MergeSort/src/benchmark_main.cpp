#include "benchmark_utils.hpp"
#include "mergesort_sequential.hpp"
#include "mergesort_threaded.hpp"
#include "mergesort_async.hpp"

#include <algorithm>
#include <iostream>
#include <thread>
#include <vector>

int main() {
    unsigned hw = std::max(1u, std::thread::hardware_concurrency());

    std::cout << "C++ MergeSort Benchmark\n";
    std::cout << "Hardware concurrency: " << hw << "\n\n";

    const int WARMUP = 3;
    const int MEASURE = 5;

    // Boyutlar (Java ile aynı)
    const std::vector<std::size_t> sizes = {10'000, 100'000, 1'000'000, 10'000'000};

    // Paralel parametreler (başlangıç değerleri)
    const int maxDepth = bench::default_max_depth(hw); // ~log2(hw)
    const int threshold = 200'000;                     // sweep yapmak isterseniz değiştirebiliriz

    std::cout << "Default maxDepth  : " << maxDepth << "\n";
    std::cout << "Default threshold : " << threshold << "\n";

    for (std::size_t n : sizes) {
        std::cout << "\n==================================================\n";
        std::cout << "N = " << n << "\n";

        auto base = bench::make_random_vec(n, 12345);

        // Baseline (isteğe bağlı ama faydalı)
        bench::run_case("A) std::sort (baseline)",
                        base, WARMUP, MEASURE,
                        [&](std::vector<int>& a) { std::sort(a.begin(), a.end()); });

        bench::run_case("1) Sequential Recursive MergeSort",
                        base, WARMUP, MEASURE,
                        [&](std::vector<int>& a) { ms::mergesort_sequential(a); });

        bench::run_case("2) Parallel MergeSort (std::thread, fork-one-side + join)",
                        base, WARMUP, MEASURE,
                        [&](std::vector<int>& a) { ms::mergesort_threaded(a, threshold, maxDepth); });

        bench::run_case("3) Parallel MergeSort (Fork/Join-style via std::async)",
                        base, WARMUP, MEASURE,
                        [&](std::vector<int>& a) { ms::mergesort_async_forkjoin(a, threshold, maxDepth); });
    }

    return 0;
}
