package JavaQuickSort;
import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.RecursiveAction;

public class QuickSortForkJoin {

    public static void sort(int[] a, int threshold, ForkJoinPool pool) {
        if (a == null || a.length < 2) return;
        pool.invoke(new Task(a, 0, a.length - 1, threshold));
    }

    private static class Task extends RecursiveAction {
        private final int[] a;
        private final int lo, hi;
        private final int threshold;

        Task(int[] a, int lo, int hi, int threshold) {
            this.a = a;
            this.lo = lo;
            this.hi = hi;
            this.threshold = threshold;
        }

        @Override
        protected void compute() {
            int size = hi - lo + 1;
            if (size <= 1) return;

            if (size <= threshold) {
                QuickSortSequential.quickSort(a, lo, hi);
                return;
            }

            int p = QuickSortSequential.partitionHoare(a, lo, hi);

            Task left = new Task(a, lo, p, threshold);
            Task right = new Task(a, p + 1, hi, threshold);

            // Küçük tarafı fork, büyük tarafı current thread compute => overhead daha az
            int leftSize = p - lo + 1;
            int rightSize = hi - (p + 1) + 1;

            if (leftSize < rightSize) {
                left.fork();
                right.compute();
                left.join();
            } else {
                right.fork();
                left.compute();
                right.join();
            }
        }
    }
}
