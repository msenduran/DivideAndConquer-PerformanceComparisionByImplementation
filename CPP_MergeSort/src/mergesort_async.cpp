#include "mergesort_async.hpp"
#include "mergesort_common.hpp"
#include <future>
#include <vector>

namespace ms {

static void sort_impl(int* a, int* tmp, int lo, int hi,
                      int threshold, int maxDepth, int depth) {
    int n = hi - lo;
    if (n <= 1) return;

    int mid = lo + n / 2;

    if (n >= threshold && depth < maxDepth) {
        auto fut = std::async(std::launch::async, [=] {
            sort_impl(a, tmp, lo, mid, threshold, maxDepth, depth + 1);
        });

        sort_impl(a, tmp, mid, hi, threshold, maxDepth, depth + 1);
        fut.get();
    } else {
        sort_impl(a, tmp, lo, mid, threshold, maxDepth, depth + 1);
        sort_impl(a, tmp, mid, hi, threshold, maxDepth, depth + 1);
    }

    merge_ranges(a, tmp, lo, mid, hi);
}

void mergesort_async_forkjoin(std::vector<int>& a, int threshold, int maxDepth) {
    if (a.size() < 2) return;
    std::vector<int> tmp(a.size());
    sort_impl(a.data(), tmp.data(), 0, static_cast<int>(a.size()),
              threshold, maxDepth, 0);
}

} // namespace ms
