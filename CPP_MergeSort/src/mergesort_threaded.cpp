#include "mergesort_threaded.hpp"
#include "mergesort_common.hpp"
#include <thread>
#include <vector>

namespace ms {

static void sort_impl(int* a, int* tmp, int lo, int hi,
                      int threshold, int maxDepth, int depth) {
    int n = hi - lo;
    if (n <= 1) return;

    int mid = lo + n / 2;

    if (n >= threshold && depth < maxDepth) {
        std::thread left([=] {
            sort_impl(a, tmp, lo, mid, threshold, maxDepth, depth + 1);
        });

        sort_impl(a, tmp, mid, hi, threshold, maxDepth, depth + 1);
        left.join();
    } else {
        sort_impl(a, tmp, lo, mid, threshold, maxDepth, depth + 1);
        sort_impl(a, tmp, mid, hi, threshold, maxDepth, depth + 1);
    }

    merge_ranges(a, tmp, lo, mid, hi);
}

void mergesort_threaded(std::vector<int>& a, int threshold, int maxDepth) {
    if (a.size() < 2) return;
    std::vector<int> tmp(a.size());
    sort_impl(a.data(), tmp.data(), 0, static_cast<int>(a.size()),
              threshold, maxDepth, 0);
}

} // namespace ms
