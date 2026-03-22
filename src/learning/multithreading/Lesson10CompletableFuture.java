package learning.multithreading;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;

/**
 * Lesson 10: CompletableFuture
 *
 * CompletableFuture helps compose async operations in a readable pipeline.
 *
 * In this lesson:
 * - supplyAsync() starts async computation
 * - thenApply() transforms result
 * - thenCombine() merges independent async computations
 * - exceptionally() handles failures
 *
 * Why this matters:
 * CompletableFuture enables declarative async pipelines where you describe
 * stages and dependencies, instead of manually coordinating thread joins.
 */
public class Lesson10CompletableFuture {

    /*
     * Detailed learning path for this lesson:
     * 1) Read the main() method first to understand demo order.
     * 2) Then read each helper/demo method in the same order it is called.
     * 3) Run once for baseline behavior, then rerun to notice scheduling differences.
     * 4) Change sleep timings or loop counts and predict output before rerunning.
     * 5) Focus on safety/correctness guarantees, not exact print ordering.
     */

    public static void main(String[] args) {
        System.out.println("=== Lesson 10: CompletableFuture ===");

        runPipelineDemo();
        System.out.println();
        runErrorHandlingDemo();

        System.out.println("Lesson 10 complete.");
    }

    /**
     * Demonstrates a multi-stage async pipeline using CompletableFuture.
     *
     * Key API methods used:
     * - supplyAsync(): starts an async computation on the ForkJoinPool common pool.
     * - thenApply(): transforms the result when the previous stage completes (non-blocking).
     * - thenCombine(): merges results of two independent async stages once both complete.
     * - join(): blocks the calling thread until the CompletableFuture resolves.
     *
     * Unlike Future.get(), join() wraps exceptions in unchecked CompletionException.
     */
    private static void runPipelineDemo() {
        // Stage 1: asynchronous supplier produces a base value on a background thread.
        CompletableFuture<Integer> base = CompletableFuture.supplyAsync(() -> {
            sleep(200); // Simulate slow computation.
            return 20;
        });

        // Stage 2: thenApply() chains a transformation that runs after Stage 1 completes.
        // No new thread is created unless you use thenApplyAsync().
        CompletableFuture<Integer> transformed = base.thenApply(value -> value * 2);

        // Independent branch: runs concurrently with Stages 1 and 2.
        CompletableFuture<Integer> other = CompletableFuture.supplyAsync(() -> {
            sleep(180);
            return 5;
        });

        // thenCombine(): waits for BOTH `transformed` and `other` to finish,
        // then applies the BiFunction (Integer::sum) to produce the final result.
        CompletableFuture<Integer> combined = transformed.thenCombine(other, Integer::sum);

        // join() blocks until the pipeline resolves. Result: (20 * 2) + 5 = 45.
        Integer finalResult = combined.join();
        System.out.println("Pipeline result (20*2 + 5): " + finalResult);
    }

    /**
     * Demonstrates error handling in async pipelines.
     *
     * exceptionally(): attaches a fallback function that is called ONLY if the
     * preceding stage completed with an exception. If the stage succeeded,
     * the fallback is skipped.
     *
     * Other error-handling options:
     * - handle(fn): called on both success AND failure; useful for unified logic.
     * - whenComplete(fn): like handle but doesn’t transform the result.
     */
    private static void runErrorHandlingDemo() {
        // This stage intentionally throws to simulate an async failure.
        CompletableFuture<Integer> risky = CompletableFuture.supplyAsync(() -> {
            sleep(100);
            throw new RuntimeException("Simulated async failure");
        });

        // exceptionally() provides a fallback value (-1) when the upstream fails.
        // If risky had succeeded, this lambda would never execute.
        CompletableFuture<Integer> recovered = risky.exceptionally(ex -> {
            System.out.println("Handled error: " + ex.getMessage());
            return -1;
        });

        try {
            // get() blocks and throws checked exceptions (InterruptedException, ExecutionException).
            // Since exceptionally() already recovered, get() returns -1 without throwing.
            System.out.println("Recovered result: " + recovered.get());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } catch (ExecutionException e) {
            // This branch should not execute because exceptionally() handled the error.
            System.out.println("Unexpected execution error: " + e.getMessage());
        }
    }

    /** Utility: sleep the current thread without propagating the checked exception. */
    private static void sleep(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            // Restore interrupt flag so the caller’s logic can detect cancellation.
            Thread.currentThread().interrupt();
        }
    }
}
