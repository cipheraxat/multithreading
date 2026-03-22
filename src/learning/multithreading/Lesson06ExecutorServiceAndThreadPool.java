package learning.multithreading;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * Lesson 06: ExecutorService and Thread Pools
 *
 * Goals:
 * 1) Use ExecutorService instead of manually creating many Thread objects
 * 2) Reuse worker threads efficiently
 * 3) Shutdown pool gracefully
 */
public class Lesson06ExecutorServiceAndThreadPool {

    /*
     * Detailed learning path for this lesson:
     * 1) Read the main() method first to understand demo order.
     * 2) Then read each helper/demo method in the same order it is called.
     * 3) Run once for baseline behavior, then rerun to notice scheduling differences.
     * 4) Change sleep timings or loop counts and predict output before rerunning.
     * 5) Focus on safety/correctness guarantees, not exact print ordering.
     */

    public static void main(String[] args) {
        System.out.println("=== Lesson 06: ExecutorService and Thread Pools ===");

        // --- Creating a Fixed Thread Pool ---
        // newFixedThreadPool(3) creates a pool with exactly 3 worker threads.
        // When you submit more than 3 tasks, the extras wait in an internal queue
        // until a worker finishes a task and becomes available.
        // This gives controlled concurrency: you never exceed 3 simultaneous tasks.
        ExecutorService pool = Executors.newFixedThreadPool(3);

        // Submit 8 tasks. Only 3 will run at once; the other 5 queue up.
        for (int taskId = 1; taskId <= 8; taskId++) {
            int id = taskId; // effectively final copy so the lambda can capture it.
            pool.submit(() -> {
                // Inside the task body, Thread.currentThread() returns the pool worker
                // thread that is executing this Runnable, not the main thread.
                String name = Thread.currentThread().getName();
                System.out.println("Task " + id + " started on " + name);
                try {
                    Thread.sleep(180); // Simulate blocking work (e.g., I/O).
                } catch (InterruptedException e) {
                    // If the pool is forcefully shut down (shutdownNow()),
                    // running tasks are interrupted. Restore the flag and exit.
                    Thread.currentThread().interrupt();
                    System.out.println("Task " + id + " interrupted on " + name);
                    return;
                }
                System.out.println("Task " + id + " completed on " + name);
            });
        }

        // --- Graceful Shutdown Pattern ---
        // Step 1: stop accepting new tasks. Already-submitted tasks stay in the queue.
        pool.shutdown();

        try {
            // Step 2: block main until all queued tasks finish, or timeout (5 s).
            boolean finished = pool.awaitTermination(5, TimeUnit.SECONDS);
            if (!finished) {
                // Step 3: if tasks are still running after timeout, interrupt them.
                System.out.println("Pool did not terminate in time. Forcing shutdown...");
                pool.shutdownNow();
            }
        } catch (InterruptedException e) {
            // If main is interrupted while waiting, force-shutdown the pool immediately.
            Thread.currentThread().interrupt();
            System.out.println("Main interrupted while waiting for pool termination.");
            pool.shutdownNow();
        }

        System.out.println("Lesson 06 complete.");
    }
}
