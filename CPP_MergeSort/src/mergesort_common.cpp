#include <iostream>
#include "mergesort_common.hpp"

namespace ms {

void merge_ranges(int* a, int* tmp, int lo, int mid, int hi) {
    int i = lo, j = mid, k = lo;
    while (i < mid && j < hi) {
        tmp[k++] = (a[i] <= a[j]) ? a[i++] : a[j++];
    }
    while (i < mid) tmp[k++] = a[i++];
    while (j < hi)  tmp[k++] = a[j++];

    std::copy(tmp + lo, tmp + hi, a + lo);
}

} // namespace ms
