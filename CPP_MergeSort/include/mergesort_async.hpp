#pragma once
#include <vector>

namespace ms {

// Parallel merge sort (Fork/Join-style): std::async + future.get()
// threshold / maxDepth aynı amaçla kullanılır.
void mergesort_async_forkjoin(std::vector<int>& a, int threshold, int maxDepth);

} // namespace ms
