package JavaQuickSort;
public class QuickSortTwoThreadsCapped {

    // Sistem property ile değiştirilebilir:
    // -Dtw.depth=4 -Dtw.threshold=50000
    private static final int MAX_DEPTH = Integer.getInteger("tw.depth", 4);
    private static final int THRESHOLD = Integer.getInteger("tw.threshold", 50_000);

    public static void sort(int[] a) {
        if (a == null || a.length < 2) return;
        quickSort(a, 0, a.length - 1, 0);
    }

    private static void quickSort(int[] a, int lo, int hi, int depth) {
        if (lo >= hi) return;

        int size = hi - lo + 1;
        if (depth >= MAX_DEPTH || size <= THRESHOLD) {
            QuickSortSequential.quickSort(a, lo, hi);
            return;
        }

        int p = QuickSortSequential.partitionHoare(a, lo, hi);

        Thread left = new Thread(() -> quickSort(a, lo, p, depth + 1));
        Thread right = new Thread(() -> quickSort(a, p + 1, hi, depth + 1));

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
