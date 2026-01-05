#pragma once
#include <cstddef>

namespace ms {

constexpr int INSERTION_CUTOFF = 32;

// a[lo:mid) ve a[mid:hi) sıralı kabul edilir; tmp buffer kullanarak merge eder
void merge_ranges(int* a, int* tmp, int lo, int mid, int hi);

} // namespace ms
