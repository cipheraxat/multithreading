package learning.multithreading;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * Lesson 08: Executor Framework and Thread Pooling
 *
 * Why Executor framework:
 * - Reuses worker threads (better than creating many short-lived threads)
 * - Separates "task submission" from "thread management"
 * - Gives clean shutdown APIs
 *
 * Mental model:
 * You submit tasks to a queue; pool threads pick tasks and execute them.
 * The same worker thread can execute many tasks over time.
 */
public class Lesson08ExecutorFrameworkAndThreadPooling {

    /*
     * Detailed learning path for this lesson:
     * 1) Read the main() method first to understand demo order.
     * 2) Then read each helper/demo method in the same order it is called.
     * 3) Run once for baseline behavior, then rerun to notice scheduling differences.
     * 4) Change sleep timings or loop counts and predict output before rerunning.
     * 5) Focus on safety/correctness guarantees, not exact print ordering.
     */

    public static void main(String[] args) {
        System.out.println("=== Lesson 08: Executor Framework ===");

        // --- Why use Executor instead of new Thread()? ---
        // Creating a Thread per task is expensive (OS-level resource allocation).
        // A thread pool pre-creates a fixed set of worker threads and reuses them.
        // Tasks wait in a queue until a worker is free, then the worker executes the task.
        //
        // newFixedThreadPool(3): at most 3 tasks run concurrently.
        // Remaining submitted tasks sit in an unbounded LinkedBlockingQueue.
        ExecutorService pool = Executors.newFixedThreadPool(3);

        // Submit 9 tasks. Workers pick tasks from the queue in FIFO order.
        // You’ll see the same thread name appear for multiple tasks (thread reuse).
        for (int i = 1; i <= 9; i++) {
            int taskId = i; // effectively final copy for lambda capture.
            pool.submit(() -> {
                // The pool worker thread that picks up this task.
                String threadName = Thread.currentThread().getName();
                System.out.println("Task " + taskId + " started on " + threadName);
                try {
                    Thread.sleep(150); // Simulate blocking work.
                } catch (InterruptedException e) {
                    // shutdownNow() interrupts running tasks; handle gracefully.
                    Thread.currentThread().interrupt();
                    System.out.println("Task " + taskId + " interrupted.");
                    return;
                }
                System.out.println("Task " + taskId + " finished on " + threadName);
            });
        }

        // --- Graceful shutdown pattern (3 steps) ---
        // Step 1: shutdown() – reject new submissions, let queued tasks finish.
        pool.shutdown();

        try {
            // Step 2: awaitTermination() – block until all tasks finish or timeout.
            boolean finished = pool.awaitTermination(5, TimeUnit.SECONDS);
            if (!finished) {
                // Step 3: shutdownNow() – interrupt all running tasks and drain the queue.
                // Returns a List<Runnable> of tasks that never started (not captured here).
                pool.shutdownNow();
            }
        } catch (InterruptedException e) {
            // If the MAIN thread is interrupted while waiting, force-shutdown immediately.
            Thread.currentThread().interrupt();
            pool.shutdownNow();
        }

        System.out.println("Lesson 08 complete.");
    }
}
