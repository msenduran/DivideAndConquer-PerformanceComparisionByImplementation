package JavaQuickSort;
public class QuickSortSequential {

    public static void sort(int[] a) {
        if (a == null || a.length < 2) return;
        quickSort(a, 0, a.length - 1);
    }

    // Stack-safe (küçük taraf recursive, büyük taraf loop)
    static void quickSort(int[] a, int lo, int hi) {
        while (lo < hi) {
            int p = partitionHoare(a, lo, hi);

            if (p - lo < hi - (p + 1)) {
                quickSort(a, lo, p);
                lo = p + 1;
            } else {
                quickSort(a, p + 1, hi);
                hi = p;
            }
        }
    }

    static int partitionHoare(int[] a, int lo, int hi) {
        int pivot = a[(lo + hi) >>> 1];
        int i = lo - 1;
        int j = hi + 1;
        while (true) {
            do { i++; } while (a[i] < pivot);
            do { j--; } while (a[j] > pivot);
            if (i >= j) return j;
            swap(a, i, j);
        }
    }

    static void swap(int[] a, int i, int j) {
        int t = a[i]; a[i] = a[j]; a[j] = t;
    }
}
