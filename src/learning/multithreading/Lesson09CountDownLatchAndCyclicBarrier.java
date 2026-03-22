package learning.multithreading;

import java.util.concurrent.BrokenBarrierException;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.CyclicBarrier;

/**
 * Lesson 09: CountDownLatch and CyclicBarrier
 *
 * CountDownLatch:
 * - One-time gate
 * - Threads call countDown() until counter reaches zero
 * - Waiting thread calls await()
 *
 * CyclicBarrier:
 * - Reusable synchronization point
 * - Group of threads wait for each other at barrier
 *
 * Rule of thumb:
 * - Use CountDownLatch when one/many threads wait for completion of events once.
 * - Use CyclicBarrier when a fixed group must repeatedly meet at phase boundaries.
 */
public class Lesson09CountDownLatchAndCyclicBarrier {

    /*
     * Detailed learning path for this lesson:
     * 1) Read the main() method first to understand demo order.
     * 2) Then read each helper/demo method in the same order it is called.
     * 3) Run once for baseline behavior, then rerun to notice scheduling differences.
     * 4) Change sleep timings or loop counts and predict output before rerunning.
     * 5) Focus on safety/correctness guarantees, not exact print ordering.
     */

    public static void main(String[] args) {
        System.out.println("=== Lesson 09: CountDownLatch and CyclicBarrier ===");

        countDownLatchDemo();
        System.out.println();
        cyclicBarrierDemo();

        System.out.println("Lesson 09 complete.");
    }

    /**
     * CountDownLatch demo: main thread waits until all workers complete setup.
     *
     * How CountDownLatch works:
     * - Initialized with a count (number of events to wait for).
     * - Each worker calls countDown() when it finishes its part.
     * - The waiting thread calls await(), which blocks until count reaches zero.
     * - CountDownLatch is ONE-TIME only — once the count hits zero, it cannot be reset.
     */
    private static void countDownLatchDemo() {
        int workers = 3;

        // Latch count = 3: we need 3 countDown() calls before await() unblocks.
        CountDownLatch latch = new CountDownLatch(workers);

        for (int i = 1; i <= workers; i++) {
            int id = i;
            new Thread(() -> {
                try {
                    System.out.println("Latch worker " + id + " doing setup...");
                    Thread.sleep(140L * id); // Different durations to stagger completion.
                    System.out.println("Latch worker " + id + " completed setup.");
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    // countDown() in finally: guarantees the count decrements even if
                    // the worker throws an exception, preventing the main thread from
                    // waiting forever.
                    latch.countDown();
                }
            }, "Latch-Worker-" + i).start();
        }

        try {
            System.out.println("Main waiting on CountDownLatch...");
            // await() blocks until the internal count reaches zero.
            // Variant: await(timeout, unit) lets you specify a maximum wait time.
            latch.await();
            System.out.println("All workers finished. Main can continue.");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    /**
     * CyclicBarrier demo: a group of threads synchronize at phase boundaries.
     *
     * How CyclicBarrier works:
     * - Created with a "party" count (number of threads that must call await()).
     * - When all parties reach await(), the barrier trips, an optional barrier
     *   action runs, and all threads are released to continue.
     * - "Cyclic" because the barrier automatically resets after tripping,
     *   so the same group can synchronize again at the next phase.
     *
     * Difference from CountDownLatch:
     * - Latch is one-shot; Barrier is reusable.
     * - Latch waits for EVENTS; Barrier waits for THREADS to arrive.
     */
    private static void cyclicBarrierDemo() {
        int parties = 3;

        // Optional barrier action runs once every time all parties arrive.
        CyclicBarrier barrier = new CyclicBarrier(parties, () ->
                System.out.println("Barrier reached by all parties. Next phase starts."));

        for (int i = 1; i <= parties; i++) {
            int id = i;
            new Thread(() -> {
                try {
                    // --- Phase 1 ---
                    System.out.println("Barrier worker " + id + " phase 1 work...");
                    Thread.sleep(120L * id);

                    // await() blocks until all 3 parties call it.
                    // Then the barrier action prints and everyone proceeds.
                    barrier.await();

                    // --- Phase 2 ---
                    System.out.println("Barrier worker " + id + " phase 2 work...");
                    Thread.sleep(100L * id);

                    // Reuse: the same barrier object synchronizes the second phase.
                    barrier.await();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } catch (BrokenBarrierException e) {
                    // Thrown if any party is interrupted while others are waiting.
                    // The barrier becomes "broken" and all waiting threads are released.
                    System.out.println("Barrier broken: " + e.getMessage());
                }
            }, "Barrier-Worker-" + i).start();
        }

        // Give workers enough time to finish both phases before the lesson exits.
        try {
            Thread.sleep(1200);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
