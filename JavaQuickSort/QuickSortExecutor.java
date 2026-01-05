package JavaQuickSort;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

public final class QuickSortExecutor {

    private QuickSortExecutor() {}

    /**
     * Fixed thread pool üzerinde bloklamayan (non-blocking) paralel quicksort.
     *
     * @param a        sıralanacak dizi
     * @param threshold bu boyutun altındaki aralıklar sequential çözümlenir
     * @param maxDepth bu derinliğin üstünde sequential çözümlenir (task patlamasını sınırlar)
     * @param pool     fixed thread pool
     */
    public static void sort(int[] a, int threshold, int maxDepth, ExecutorService pool) {
        if (a == null || a.length < 2) return;

        AtomicInteger pending = new AtomicInteger(1);
        CountDownLatch done = new CountDownLatch(1);

        pool.execute(new RangeTask(a, 0, a.length - 1, 0, threshold, maxDepth, pool, pending, done));

        try {
            done.await();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Interrupted while waiting", e);
        }
    }

    private static final class RangeTask implements Runnable {
        private final int[] a;
        private int lo, hi;
        private int depth;
        private final int threshold;
        private final int maxDepth;
        private final ExecutorService pool;
        private final AtomicInteger pending;
        private final CountDownLatch done;

        RangeTask(int[] a, int lo, int hi, int depth,
                  int threshold, int maxDepth,
                  ExecutorService pool, AtomicInteger pending, CountDownLatch done) {
            this.a = a;
            this.lo = lo;
            this.hi = hi;
            this.depth = depth;
            this.threshold = threshold;
            this.maxDepth = maxDepth;
            this.pool = pool;
            this.pending = pending;
            this.done = done;
        }

        @Override
        public void run() {
            try {
                processRange();
            } finally {
                if (pending.decrementAndGet() == 0) {
                    done.countDown();
                }
            }
        }

        private void processRange() {
            while (lo < hi) {
                int size = hi - lo + 1;

                // Eşik veya derinlik limitinde sequential fallback
                if (size <= threshold || depth >= maxDepth) {
                    QuickSortSequential.quickSort(a, lo, hi);
                    return;
                }

                int p = QuickSortSequential.partitionHoare(a, lo, hi);

                int leftLo = lo, leftHi = p;
                int rightLo = p + 1, rightHi = hi;

                int leftSize = leftHi - leftLo + 1;
                int rightSize = rightHi - rightLo + 1;

                // "One side submit" + diğer tarafı bu task üzerinde devam et:
                // Genelde küçük tarafı submit edip büyük tarafta devam etmek daha iyi olur.
                if (leftSize < rightSize) {
                    if (leftSize > 1) {
                        pending.incrementAndGet();
                        pool.execute(new RangeTask(a, leftLo, leftHi, depth + 1, threshold, maxDepth, pool, pending, done));
                    }
                    lo = rightLo;
                    hi = rightHi;
                } else {
                    if (rightSize > 1) {
                        pending.incrementAndGet();
                        pool.execute(new RangeTask(a, rightLo, rightHi, depth + 1, threshold, maxDepth, pool, pending, done));
                    }
                    lo = leftLo;
                    hi = leftHi;
                }

                depth++;
            }
        }
    }
}
