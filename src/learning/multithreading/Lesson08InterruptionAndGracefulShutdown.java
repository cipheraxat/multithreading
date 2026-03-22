package learning.multithreading;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * Lesson 08: Interruption and Graceful Shutdown
 *
 * Goals:
 * 1) Understand interruption as a cooperative cancellation signal
 * 2) Write loops that respond to interrupt requests
 * 3) Shut down thread pools safely
 */
public class Lesson08InterruptionAndGracefulShutdown {

    /*
     * Detailed learning path for this lesson:
     * 1) Read the main() method first to understand demo order.
     * 2) Then read each helper/demo method in the same order it is called.
     * 3) Run once for baseline behavior, then rerun to notice scheduling differences.
     * 4) Change sleep timings or loop counts and predict output before rerunning.
     * 5) Focus on safety/correctness guarantees, not exact print ordering.
     */

    public static void main(String[] args) {
        System.out.println("=== Lesson 08: Interruption and Graceful Shutdown ===");

        interruptionWithSingleThread();
        System.out.println();
        gracefulExecutorShutdown();

        System.out.println("Lesson 08 complete.");
    }

    /**
     * Demonstrates cooperative interruption with a single thread.
     *
     * Interruption contract in Java:
     * - Calling thread.interrupt() sets a boolean flag on the target thread.
     * - It does NOT forcefully stop the thread (unlike the deprecated Thread.stop()).
     * - The target thread must CHECK the flag (isInterrupted()) or respond to
     *   InterruptedException thrown by blocking methods like sleep(), wait(), join().
     * - sleep() CLEARS the interrupt flag when it throws InterruptedException,
     *   so you must re-set it with Thread.currentThread().interrupt().
     */
    private static void interruptionWithSingleThread() {
        Thread worker = new Thread(() -> {
            int tick = 0;

            // The loop continues as long as the interrupt flag is NOT set.
            // This is the "polling" pattern for cooperative cancellation.
            while (!Thread.currentThread().isInterrupted()) {
                tick++;
                System.out.println("Worker tick " + tick);

                try {
                    Thread.sleep(200);
                } catch (InterruptedException e) {
                    // sleep() cleared the interrupt flag when throwing.
                    // Restore it so the while-loop condition sees it on the next check.
                    Thread.currentThread().interrupt();
                }
            }

            // Once we exit the loop, we can do cleanup before the thread terminates.
            System.out.println("Worker noticed interrupt and is exiting cleanly.");
        }, "Interruptible-Worker");

        worker.start();

        try {
            Thread.sleep(750); // Let the worker run for ~3-4 ticks.
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        // Signal the worker to stop.
        System.out.println("Main requests worker interruption...");
        worker.interrupt();

        try {
            worker.join(); // Wait for the worker to finish its cleanup and terminate.
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    /**
     * Demonstrates graceful shutdown of an ExecutorService.
     *
     * The recommended pattern is:
     * 1) pool.shutdown()        – stop accepting new tasks; existing tasks keep running.
     * 2) pool.awaitTermination() – give tasks a deadline to finish.
     * 3) pool.shutdownNow()     – if deadline passes, interrupt all running tasks.
     *
     * Tasks MUST cooperate by checking isInterrupted() or catching InterruptedException.
     */
    private static void gracefulExecutorShutdown() {
        ExecutorService pool = Executors.newFixedThreadPool(2);

        for (int i = 1; i <= 4; i++) {
            int id = i;
            pool.submit(() -> {
                try {
                    for (int step = 1; step <= 6; step++) {
                        // Check interrupt flag before each unit of work.
                        // This catches shutdownNow() even between blocking calls.
                        if (Thread.currentThread().isInterrupted()) {
                            System.out.println("Task " + id + " detected interrupt flag, stopping.");
                            return;
                        }

                        System.out.println("Task " + id + " step " + step);
                        Thread.sleep(120);
                    }
                    System.out.println("Task " + id + " completed normally.");
                } catch (InterruptedException e) {
                    // Interrupted during sleep — restore flag and exit.
                    Thread.currentThread().interrupt();
                    System.out.println("Task " + id + " interrupted during sleep.");
                }
            });
        }

        // --- Graceful shutdown sequence ---
        pool.shutdown(); // Step 1: reject new tasks.

        try {
            // Step 2: wait up to 1 second for tasks to finish.
            if (!pool.awaitTermination(1, TimeUnit.SECONDS)) {
                // Step 3: timeout exceeded — force interruption of running tasks.
                System.out.println("Timeout reached -> forcing shutdownNow()");
                pool.shutdownNow();
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            pool.shutdownNow();
        }
    }
}
