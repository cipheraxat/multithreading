package learning.multithreading;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * Lesson 07: Callable, Future, and Scheduled Tasks
 *
 * Goals:
 * 1) Use Callable when a task needs to return a result
 * 2) Use Future to get result or handle task failure
 * 3) Schedule repeated work with ScheduledExecutorService
 */
public class Lesson07_2CallableFutureAndScheduledTasks {

    /*
     * Detailed learning path for this lesson:
     * 1) Read the main() method first to understand demo order.
     * 2) Then read each helper/demo method in the same order it is called.
     * 3) Run once for baseline behavior, then rerun to notice scheduling differences.
     * 4) Change sleep timings or loop counts and predict output before rerunning.
     * 5) Focus on safety/correctness guarantees, not exact print ordering.
     */

    public static void main(String[] args) {
        System.out.println("=== Lesson 07: Callable, Future, Scheduled Tasks ===");

        runCallableFutureDemo();
        System.out.println();
        runScheduledTaskDemo();

        System.out.println("Lesson 07 complete.");
    }

    /**
     * Demonstrates Callable + Future.
     *
     * Callable vs Runnable:
     * - Runnable.run() returns void and cannot throw checked exceptions.
     * - Callable.call() returns a value and CAN throw checked exceptions.
     *
     * Future is a handle to the pending result:
     * - future.get() blocks until the result is ready (or task fails).
     * - future.isDone() checks completion without blocking.
     * - future.cancel(true) attempts to cancel the task.
     */
    private static void runCallableFutureDemo() {
        // Pool of 2 workers. 3 tasks are submitted, so the 3rd waits in queue.
        var pool = Executors.newFixedThreadPool(2);

        // Each Callable computes the square of a number (with a simulated delay).
        List<Callable<Integer>> tasks = new ArrayList<>();
        tasks.add(() -> slowSquare(4));
        tasks.add(() -> slowSquare(7));
        tasks.add(() -> slowSquare(10));

        // submit() returns a Future immediately, even though the task may not have started yet.
        List<Future<Integer>> futures = new ArrayList<>();
        for (Callable<Integer> task : tasks) {
            futures.add(pool.submit(task));
        }

        // Retrieve results in submission order.
        for (int i = 0; i < futures.size(); i++) {
            Future<Integer> future = futures.get(i);
            try {
                // get() blocks the calling thread until the Callable finishes and returns.
                // If the Callable threw an exception, get() wraps it in ExecutionException.
                int result = future.get();
                System.out.println("Callable result " + (i + 1) + ": " + result);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                System.out.println("Interrupted while waiting for Callable result.");
                break;
            } catch (ExecutionException e) {
                // getCause() unwraps the original exception thrown inside call().
                System.out.println("Task failed: " + e.getCause());
            }
        }

        pool.shutdown();
    }

    /** Simulates a slow computation. Callable can throw checked exceptions (unlike Runnable). */
    private static int slowSquare(int value) throws InterruptedException {
        Thread.sleep(180); // Simulate I/O or CPU work.
        return value * value;
    }

    /**
     * Demonstrates ScheduledExecutorService for periodic/delayed execution.
     *
     * Useful for heartbeats, polling loops, cache refreshes, etc.
     * scheduleAtFixedRate: fires every N ms regardless of task duration.
     * scheduleWithFixedDelay: waits N ms AFTER the previous execution finishes.
     */
    private static void runScheduledTaskDemo() {
        // Single-threaded scheduler. Use more threads if tasks may overlap.
        ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);

        Runnable heartbeatTask = () -> {
            String name = Thread.currentThread().getName();
            System.out.println("Heartbeat from " + name + " at " + System.currentTimeMillis());
        };

        // Schedule the heartbeat to run every 500ms, starting immediately (0 initial delay).
        // scheduleAtFixedRate: if one execution takes longer than the period,
        // the next one starts immediately after the previous completes.
        scheduler.scheduleAtFixedRate(heartbeatTask, 0, 500, TimeUnit.MILLISECONDS);

        try {
            // Let the scheduler run for ~2 seconds so we see several heartbeats.
            Thread.sleep(2100);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("Main interrupted during scheduled demo.");
        }

        // Graceful shutdown: stop scheduling new executions, finish the current one.
        scheduler.shutdown();
        try {
            if (!scheduler.awaitTermination(2, TimeUnit.SECONDS)) {
                scheduler.shutdownNow(); // Force if it’s stuck.
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            scheduler.shutdownNow();
        }
    }
}
