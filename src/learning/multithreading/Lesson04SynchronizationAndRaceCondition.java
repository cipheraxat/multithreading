package learning.multithreading;

/**
 * Lesson 04: Synchronization and Race Condition
 *
 * Goals:
 * 1) See how race conditions break correctness
 * 2) Fix shared-state updates using synchronized
 */
public class Lesson04SynchronizationAndRaceCondition {

    /*
     * Detailed learning path for this lesson:
     * 1) Read the main() method first to understand demo order.
     * 2) Then read each helper/demo method in the same order it is called.
     * 3) Run once for baseline behavior, then rerun to notice scheduling differences.
     * 4) Change sleep timings or loop counts and predict output before rerunning.
     * 5) Focus on safety/correctness guarantees, not exact print ordering.
     */

    /**
     * Shared mutable counter with safe and unsafe variants.
     *
     * value++ looks like one operation in source code, but the JVM
     * executes it as: read → add → write. Two threads can interleave
     * these sub-steps, causing a “lost update” (classic race condition).
     */
    static class Counter {
        private int value = 0;

        // NOT thread-safe: concurrent calls can read the same old value,
        // both add 1, and both write back the same result — losing one increment.
        void incrementUnsafe() {
            value++;
        }

        // Thread-safe: ‘synchronized’ on an instance method acquires this object’s
        // intrinsic monitor lock. Only one thread at a time can execute ANY
        // synchronized method on the same Counter instance.
        synchronized void incrementSafe() {
            value++;
        }

        int getValue() {
            return value;
        }
    }

    public static void main(String[] args) {
        System.out.println("=== Lesson 04: Synchronization and Race Condition ===");

        runUnsafeExample();
        System.out.println();
        runSafeExample();

        System.out.println("Lesson 04 complete.");
    }

    /**
     * Demonstrates the race condition: unsynchronized concurrent increments.
     * Run this multiple times — the final value will almost always be different
     * and less than expected, proving data corruption.
     */
    private static void runUnsafeExample() {
        Counter counter = new Counter();
        int incrementsPerThread = 100_000; // High count to trigger visible interleaving.

        Thread t1 = new Thread(() -> {
            for (int i = 0; i < incrementsPerThread; i++) {
                counter.incrementUnsafe();
            }
        }, "Unsafe-Inc-1");

        Thread t2 = new Thread(() -> {
            for (int i = 0; i < incrementsPerThread; i++) {
                counter.incrementUnsafe();
            }
        }, "Unsafe-Inc-2");

        t1.start();
        t2.start();
        joinBoth(t1, t2);

        int expected = incrementsPerThread * 2;
        System.out.println("Unsafe counter result: " + counter.getValue());
        System.out.println("Expected result:      " + expected);
        // The mismatch you see here IS the race condition.
        // The exact wrong value changes each run because thread scheduling is nondeterministic.
        System.out.println("Mismatch shows race condition (value may vary run to run).");
    }

    /**
     * Demonstrates the fix: synchronized increments guarantee the correct total.
     * No matter how many times you run this, safe counter always equals expected.
     */
    private static void runSafeExample() {
        Counter counter = new Counter();
        int incrementsPerThread = 100_000;

        Thread t1 = new Thread(() -> {
            for (int i = 0; i < incrementsPerThread; i++) {
                counter.incrementSafe();
            }
        }, "Safe-Inc-1");

        Thread t2 = new Thread(() -> {
            for (int i = 0; i < incrementsPerThread; i++) {
                counter.incrementSafe();
            }
        }, "Safe-Inc-2");

        t1.start();
        t2.start();
        joinBoth(t1, t2);

        int expected = incrementsPerThread * 2;
        System.out.println("Safe counter result:  " + counter.getValue());
        System.out.println("Expected result:      " + expected);
        System.out.println("Result is consistent because synchronized prevents unsafe interleaving.");
    }

    private static void joinBoth(Thread t1, Thread t2) {
        try {
            t1.join();
            t2.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("Main interrupted while waiting in Lesson 04.");
        }
    }
}
