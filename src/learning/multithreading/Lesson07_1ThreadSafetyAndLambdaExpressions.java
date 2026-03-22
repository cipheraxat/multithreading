package learning.multithreading;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Lesson 07: Thread Safety and Lambda Expressions
 *
 * Topics:
 * - What thread safety means
 * - Unsafe shared state vs safe alternatives
 * - Lambda expressions for concise thread task creation
 *
 * Thread safety means code behaves correctly when accessed by multiple threads,
 * independent of timing/interleaving.
 */
public class Lesson07_1ThreadSafetyAndLambdaExpressions {

    /*
     * Detailed learning path for this lesson:
     * 1) Read the main() method first to understand demo order.
     * 2) Then read each helper/demo method in the same order it is called.
     * 3) Run once for baseline behavior, then rerun to notice scheduling differences.
     * 4) Change sleep timings or loop counts and predict output before rerunning.
     * 5) Focus on safety/correctness guarantees, not exact print ordering.
     */

    /**
     * Plain int counter with NO synchronization.
     * This is deliberately unsafe — used to demonstrate the problem.
     */
    static class UnsafeCounter {
        // value is accessed by multiple threads without any protection.
        // value++ is read-modify-write, so concurrent calls can lose updates.
        int value;

        void increment() {
            value++;
        }
    }

    public static void main(String[] args) {
        System.out.println("=== Lesson 07: Thread Safety and Lambda Expressions ===");

        unsafeCounterDemo();
        System.out.println();
        atomicCounterDemo();
        System.out.println();
        synchronizedCollectionDemo();

        System.out.println("Lesson 07 complete.");
    }

    /**
     * Shows that even with lambda’s concise syntax, shared mutable state
     * is still unsafe without proper synchronization.
     * Lambda does NOT magically make code thread-safe.
     */
    private static void unsafeCounterDemo() {
        UnsafeCounter counter = new UnsafeCounter();

        // Lambda expression creates a Runnable inline.
        // Both threads share the same counter object.
        Thread t1 = new Thread(() -> addManyUnsafe(counter, 100_000), "Unsafe-Lambda-1");
        Thread t2 = new Thread(() -> addManyUnsafe(counter, 100_000), "Unsafe-Lambda-2");

        t1.start();
        t2.start();
        join(t1);
        join(t2);

        // Result is almost always < 200000 due to lost updates.
        System.out.println("Unsafe counter value: " + counter.value + " (expected 200000)");
    }

    /** Performs many unsafe increments to trigger visible lost updates. */
    private static void addManyUnsafe(UnsafeCounter counter, int loops) {
        for (int i = 0; i < loops; i++) {
            counter.increment(); // NOT thread-safe.
        }
    }

    /**
     * Fix #1: Use AtomicInteger for lock-free thread-safe integer operations.
     *
     * AtomicInteger uses CPU-level compare-and-swap (CAS) instructions.
     * No locks are needed, so there’s no risk of deadlock and throughput
     * is often higher than synchronized under moderate contention.
     */
    private static void atomicCounterDemo() {
        AtomicInteger atomic = new AtomicInteger(0);

        Thread t1 = new Thread(() -> incrementAtomic(atomic, 100_000), "Atomic-Lambda-1");
        Thread t2 = new Thread(() -> incrementAtomic(atomic, 100_000), "Atomic-Lambda-2");

        t1.start();
        t2.start();
        join(t1);
        join(t2);

        // Always exactly 200000 — CAS guarantees no lost updates.
        System.out.println("Atomic counter value: " + atomic.get() + " (expected 200000)");
    }

    /** incrementAndGet() atomically reads, adds 1, and writes back in one CPU instruction. */
    private static void incrementAtomic(AtomicInteger atomic, int loops) {
        for (int i = 0; i < loops; i++) {
            atomic.incrementAndGet();
        }
    }

    /**
     * Fix #2: Use Collections.synchronizedList() to make an ArrayList thread-safe.
     *
     * synchronizedList wraps every method (add, get, size, etc.) with a synchronized block.
     * Caution: compound operations like "check size then get" are NOT automatically safe —
     * you must synchronize externally if you need atomicity across multiple calls.
     */
    private static void synchronizedCollectionDemo() {
        List<Integer> safeList = Collections.synchronizedList(new ArrayList<>());

        // Two threads write to the same list concurrently.
        Thread t1 = new Thread(() -> addToList(safeList, 0, 1000), "List-Writer-1");
        Thread t2 = new Thread(() -> addToList(safeList, 1000, 2000), "List-Writer-2");

        t1.start();
        t2.start();
        join(t1);
        join(t2);

        // Always 2000 because each add() is individually thread-safe.
        System.out.println("Synchronized list size: " + safeList.size() + " (expected 2000)");
    }

    /** Adds integers in the range [start, end) to the list. */
    private static void addToList(List<Integer> list, int start, int end) {
        for (int i = start; i < end; i++) {
            list.add(i); // Thread-safe because list is a synchronizedList wrapper.
        }
    }

    private static void join(Thread t) {
        try {
            t.join();
        } catch (InterruptedException e) {
            // Preserve interruption for cooperative cancellation chains.
            Thread.currentThread().interrupt();
        }
    }
}
