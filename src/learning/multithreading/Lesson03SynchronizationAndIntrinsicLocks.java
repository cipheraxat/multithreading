package learning.multithreading;

/**
 * Lesson 03: Synchronization and Intrinsic Locks
 *
 * This lesson shows why race conditions happen and how synchronized solves them.
 *
 * Core idea:
 * A shared variable update like value++ is a read-modify-write sequence,
 * not a single indivisible operation.
 */
public class Lesson03SynchronizationAndIntrinsicLocks {

    /*
     * Detailed learning path for this lesson:
     * 1) Read the main() method first to understand demo order.
     * 2) Then read each helper/demo method in the same order it is called.
     * 3) Run once for baseline behavior, then rerun to notice scheduling differences.
     * 4) Change sleep timings or loop counts and predict output before rerunning.
     * 5) Focus on safety/correctness guarantees, not exact print ordering.
     */

    /**
     * Shared counter with both unsafe and safe increment methods.
     *
     * Why value++ is unsafe:
     *   value++ is actually three CPU-level steps:
     *     1) READ  the current value from memory.
     *     2) ADD 1 to the read value.
     *     3) WRITE the new value back to memory.
     *   If two threads execute these steps at overlapping times (interleaving),
     *   one thread’s write can overwrite the other’s — this is a lost update / race condition.
     */
    static class SharedCounter {
        private int value = 0;

        // Unsafe: no synchronization — two threads can read the same stale value. critical section is the entire method body.
        void incrementUnsafe() { //race condition here
            value++;
        }

        // Safe: the ‘synchronized’ keyword acquires this object’s intrinsic monitor lock
        // before entering the method body. Only ONE thread at a time can hold the lock
        // for the SAME object, so read-modify-write becomes atomic relative to other
        // synchronized methods on the same instance.
        // TYPE 1: SYNCHRONIZED METHOD
        synchronized void incrementSafe() {
            value++;
        }

        // TYPE 2: SYNCHRONIZED BLOCK
        // More granular control — only the code inside the block is synchronized.
        // The lock is acquired on 'this' (the current object instance).
        // Useful when you want to synchronize only part of a method.
        void incrementSafeWithBlock() {
            // Code here would NOT be synchronized (if any existed) - critical section starts here
            synchronized (this) {
                value++; // Only this line is protected by the lock
            }
            // Code here would also NOT be synchronized (if any existed) - critical section ends here
        }

        int getValue() {
            // A plain int read is atomic on the JVM, but without synchronization
            // there is no happens-before guarantee — the calling thread might see
            // a stale cached value. In this lesson we read getValue() only AFTER
            // join(), which provides a happens-before edge, so it’s safe here.
            return value;
        }
    }

    public static void main(String[] args) {
        System.out.println("=== Lesson 03: Synchronization and Intrinsic Locks ===");

        runRaceConditionDemo();
        System.out.println();
        runSynchronizedDemo();
        System.out.println();
        runSynchronizedBlockDemo();

        System.out.println("Lesson 03 complete.");
    }

    /**
     * Shows race condition: two threads increment the same counter concurrently
     * WITHOUT synchronization. The final value is almost always LESS than expected
     * because of lost updates.
     */
    private static void runRaceConditionDemo() {
        SharedCounter counter = new SharedCounter();
        int loops = 120_000; // High loop count makes race condition statistically visible.

        Thread t1 = new Thread(() -> {
            for (int i = 0; i < loops; i++) {
                counter.incrementUnsafe();
            }
        }, "Unsafe-1");

        Thread t2 = new Thread(() -> {
            for (int i = 0; i < loops; i++) {
                counter.incrementUnsafe();
            }
        }, "Unsafe-2");

        t1.start();
        t2.start();

        // join() ensures we only read the counter AFTER both threads finish writing.
        joinBoth(t1, t2);

        int expected = loops * 2;
        // If you see a number less than expected, that’s the race condition in action.
        System.out.println("Unsafe result   : " + counter.getValue());
        System.out.println("Expected result : " + expected);
        System.out.println("Different values indicate race condition.");
    }

    /**
     * Same workload as the unsafe demo, but using synchronized METHOD.
     * The result should ALWAYS match the expected value because the lock
     * serializes access to the shared variable.
     */
    private static void runSynchronizedDemo() {
        SharedCounter counter = new SharedCounter();
        int loops = 120_000;

        Thread t1 = new Thread(() -> {
            for (int i = 0; i < loops; i++) {
                counter.incrementSafe(); // acquires monitor lock on 'counter'
            }
        }, "Safe-Method-1");

        Thread t2 = new Thread(() -> {
            for (int i = 0; i < loops; i++) {
                counter.incrementSafe(); // waits if Safe-Method-1 holds the lock
            }
        }, "Safe-Method-2");

        t1.start();
        t2.start();
        joinBoth(t1, t2);

        int expected = loops * 2;
        System.out.println("[Synchronized METHOD] Safe result     : " + counter.getValue());
        System.out.println("[Synchronized METHOD] Expected result : " + expected);
        System.out.println("Matching values show synchronized method correctness.");
    }

    /**
     * Same workload, but using synchronized BLOCK instead of synchronized method.
     * The result should ALWAYS match expected — functionally equivalent to synchronized method
     * when the entire method body is inside the synchronized block.
     */
    private static void runSynchronizedBlockDemo() {
        SharedCounter counter = new SharedCounter();
        int loops = 120_000;

        Thread t1 = new Thread(() -> {
            for (int i = 0; i < loops; i++) {
                counter.incrementSafeWithBlock(); // uses synchronized(this) block
            }
        }, "Safe-Block-1");

        Thread t2 = new Thread(() -> {
            for (int i = 0; i < loops; i++) {
                counter.incrementSafeWithBlock(); // waits if Safe-Block-1 holds the lock
            }
        }, "Safe-Block-2");

        t1.start();
        t2.start();
        joinBoth(t1, t2);

        int expected = loops * 2;
        System.out.println("[Synchronized BLOCK] Safe result     : " + counter.getValue());
        System.out.println("[Synchronized BLOCK] Expected result : " + expected);
        System.out.println("Matching values show synchronized block correctness.");
    }

    private static void joinBoth(Thread t1, Thread t2) {
        try {
            t1.join();
            t2.join();
        } catch (InterruptedException e) {
            // Restore flag and exit method; caller can decide how to proceed.
            Thread.currentThread().interrupt();
            System.out.println("Main interrupted while waiting.");
        }
    }
}
