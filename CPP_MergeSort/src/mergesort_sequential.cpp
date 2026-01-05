#include "mergesort_sequential.hpp"
#include "mergesort_common.hpp"
#include <iostream>

namespace ms {

static void sort_impl(int* a, int* tmp, int lo, int hi) { // [lo, hi)
    int n = hi - lo;
    if (n <= 1) return;
    
    int mid = lo + n / 2;
    sort_impl(a, tmp, lo, mid);
    sort_impl(a, tmp, mid, hi);
    merge_ranges(a, tmp, lo, mid, hi);
}

void mergesort_sequential(std::vector<int>& a) {
    if (a.size() < 2) return;
    std::vector<int> tmp(a.size());
    sort_impl(a.data(), tmp.data(), 0, static_cast<int>(a.size()));
}

} // namespace ms
