package JavaQuickSort;
public class QuickSortTwoThreadsNaive {

    public static void sort(int[] a) {
        if (a == null || a.length < 2) return;
        quickSort(a, 0, a.length - 1);
    }

    private static void quickSort(int[] a, int lo, int hi) {
        if (lo >= hi) return;

        int p = QuickSortSequential.partitionHoare(a, lo, hi);

        Thread left = new Thread(() -> quickSort(a, lo, p));
        Thread right = new Thread(() -> quickSort(a, p + 1, hi));

        left.start();
        right.start();

        try {
            left.join();
            right.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Interrupted", e);
        }
    }
}
