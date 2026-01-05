#pragma once
#include <vector>

namespace ms {

// Parallel merge sort (std::thread): fork-one-side + join
// threshold: bu boyutun altındaki aralıklarda paralel çalıştırma
// maxDepth : derinlik limiti (thread patlamasını engeller)
void mergesort_threaded(std::vector<int>& a, int threshold, int maxDepth);

} // namespace ms
