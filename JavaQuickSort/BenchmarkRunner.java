package JavaQuickSort;
import java.util.Arrays;
import java.util.Random;
import java.util.concurrent.ForkJoinPool;

public class BenchmarkRunner {

    // İsterseniz buraya 10_000_000 da ekleyin
    private static final int[] SIZES = {10_000, 100_000, 1_000_000, 10_000_000};

    private static final int WARMUP = 3;
    private static final int MEASURE = 5;

    // ForkJoin threshold taraması (N büyüdükçe büyük değerler daha anlamlı)
    private static final int[] FJ_THRESHOLDS = {1_000,10_000, 30_000, 100_000, 300_000, 1_000_000};

    // Naif two-thread sürümü büyük N'de pratikte anlamsız olabilir; isterseniz sadece 10k'da true bırakın.
    private static final boolean RUN_NAIVE_TWO_THREADS_ONLY_10K = true;

    public static void main(String[] args) {
        System.out.println("Java version: " + System.getProperty("java.version"));
        System.out.println("Available processors: " + Runtime.getRuntime().availableProcessors());
        System.out.println();

        // Dedicated ForkJoinPool (commonPool yerine)
        int parallelism = Math.min(Runtime.getRuntime().availableProcessors(), 16);
        ForkJoinPool fjPool = new ForkJoinPool(parallelism);
        System.out.println("ForkJoin dedicated pool parallelism: " + fjPool.getParallelism());
        System.out.println();

        // ForkJoin "ısındırma" (küçük bir iş koştur)
        int[] warm = generateBaseArray(50_000, 123);
        int[] warmWork = new int[warm.length];
        System.arraycopy(warm, 0, warmWork, 0, warm.length);
        QuickSortForkJoin.sort(warmWork, 30_000, fjPool);

        for (int n : SIZES) {
            int[] base = generateBaseArray(n, 12345);

            // Allocation gürültüsünü azaltmak için her algoritmaya ayrı work buffer
            int[] work = new int[n];

            System.out.println("==================================================");
            System.out.println("N = " + n);

            runCase("A) Arrays.sort (baseline)",
                    base, work,
                    Arrays::sort);

            runCase("B) Arrays.parallelSort (baseline, commonPool)",
                    base, work,
                    Arrays::parallelSort);

            runCase("1) Sequential QuickSort",
                    base, work,
                    QuickSortSequential::sort);

            if (!RUN_NAIVE_TWO_THREADS_ONLY_10K || n == 10_000) {
                runCase("2) Naive Two-Threads-Per-Call QuickSort (çok riskli)",
                        base, work,
                        QuickSortTwoThreadsNaive::sort);
            } else {
                System.out.println();
                System.out.println("2) Naive Two-Threads-Per-Call QuickSort (skip)  -> büyük N'de thread patlaması beklenir.");
            }

            runCase("3) Two-Threads (Capped) QuickSort (Thread tabanlı kontrollü)",
                    base, work,
                    QuickSortTwoThreadsCapped::sort);

            // ForkJoin threshold sweep
            System.out.println();
            System.out.println("4) ForkJoin QuickSort (dedicated pool) - threshold sweep");
            for (int th : FJ_THRESHOLDS) {
                if (th >= n) continue; // threshold diziden büyükse anlamsız
                runCase("   - threshold=" + th,
                        base, work,
                        arr -> QuickSortForkJoin.sort(arr, th, fjPool));
            }

            System.out.println();
        }

        fjPool.shutdown();
    }

    @FunctionalInterface
    interface Sorter {
        void sort(int[] a);
    }

    private static int[] generateBaseArray(int n, long seed) {
        Random rnd = new Random(seed);
        int[] a = new int[n];
        for (int i = 0; i < n; i++) {
            a[i] = rnd.nextInt();
        }
        return a;
    }

    private static void runCase(String title, int[] base, int[] work, Sorter sorter) {
        System.out.println();
        System.out.println(title);

        // Warm-up
        for (int i = 0; i < WARMUP; i++) {
            System.arraycopy(base, 0, work, 0, base.length);
            try {
                sorter.sort(work);
                if (!isSorted(work)) {
                    System.out.println("  Warm-up: NOT SORTED (bug)");
                    return;
                }
            } catch (Throwable t) {
                System.out.println("  Warm-up: FAILED -> " + t.getClass().getSimpleName() + " : " + safeMsg(t));
                return;
            }
        }

        long[] times = new long[MEASURE];

        for (int i = 0; i < MEASURE; i++) {
            System.arraycopy(base, 0, work, 0, base.length);

            long start = System.nanoTime();
            try {
                sorter.sort(work);
            } catch (OutOfMemoryError oom) {
                System.out.println("  Run " + (i + 1) + ": FAILED -> OutOfMemoryError");
                return;
            } catch (Throwable t) {
                System.out.println("  Run " + (i + 1) + ": FAILED -> " + t.getClass().getSimpleName() + " : " + safeMsg(t));
                return;
            }
            long end = System.nanoTime();

            if (!isSorted(work)) {
                System.out.println("  Run " + (i + 1) + ": NOT SORTED (bug)");
                return;
            }

            times[i] = end - start;
            System.out.println("  Run " + (i + 1) + ": " + times[i] + " ns  (" + toMs(times[i]) + " ms)");
        }

        Arrays.sort(times);
        long best = times[0];
        long median = times[times.length / 2];

        System.out.println("  BEST  : " + best + " ns  (" + toMs(best) + " ms)");
        System.out.println("  MEDIAN: " + median + " ns  (" + toMs(median) + " ms)");
    }

    private static boolean isSorted(int[] a) {
        for (int i = 1; i < a.length; i++) {
            if (a[i - 1] > a[i]) return false;
        }
        return true;
    }

    private static String toMs(long nanos) {
        return String.format("%.3f", nanos / 1_000_000.0);
    }

    private static String safeMsg(Throwable t) {
        String m = t.getMessage();
        return (m == null) ? "" : m;
    }
}
