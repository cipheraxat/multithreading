package learning.multithreading;

/**
 * Lesson 01: Thread Basics
 *
 * Goals:
 * 1) Understand what a thread is
 * 2) Create a thread by extending the Thread class
 * 3) Start multiple threads and observe interleaving output
 * 4) Set thread priority using setPriority(...)
 * 5) Use sleep(...) to pause the current thread
 * 6) Use join(...) to wait for another thread to finish
 * 7) Use yield() to hint scheduler to let other threads run
 * 8) Use setDaemon(true) for background/support threads
 */
public class Lesson01ThreadBasics {

    /**
     * Custom thread class.
     *
     * By extending Thread, we override run() with the task logic.
     * NOTE: run() contains the code executed on the new thread,
     * while start() actually asks JVM to create/start the thread.
     */
    static class NumberPrinterThread extends Thread {
        private final String label;

        NumberPrinterThread(String label) {
            this.label = label;
        }

        @Override
        public void run() {
            // This loop simulates work done by this thread.
            for (int i = 1; i <= 5; i++) {
                System.out.println(label + " | " + getName() + " | value=" + i);
                try {
                    // Sleep pauses ONLY this thread (not the whole program).
                    // It helps us clearly see interleaving between threads.
                    Thread.sleep(150);
                } catch (InterruptedException e) {
                    // If interrupted while sleeping, we restore interrupt status and stop.
                    Thread.currentThread().interrupt();
                    System.out.println(label + " interrupted, exiting early.");
                    return;
                }
            }
        }
    }

    /**
     * Demonstrates Thread.sleep(millis).
     *
     * Key points:
     * - sleep() pauses ONLY the calling thread, not the whole JVM.
     * - The thread moves from RUNNABLE -> TIMED_WAITING during sleep.
     * - After the delay, the scheduler moves it back to RUNNABLE.
     * - sleep() can be interrupted; InterruptedException is thrown if so.
     */
    private static void runSleepExample() {
        System.out.println("\n--- sleep() example ---");

        Thread sleeper = new Thread(() -> {
            for (int i = 1; i <= 3; i++) {
                System.out.println("Sleeper thread step " + i + " (about to sleep 300ms)");
                try {
                    // Thread.sleep(ms) suspends this thread for ~300ms.
                    // Other threads continue running while this one sleeps.
                    Thread.sleep(300);
                } catch (InterruptedException e) {
                    // If another thread calls sleeper.interrupt() while sleeping,
                    // sleep() throws InterruptedException and clears the interrupt flag.
                    // We restore it here so callers higher up can detect interruption.
                    Thread.currentThread().interrupt();
                    System.out.println("Sleeper thread interrupted.");
                    return;
                }
            }
            System.out.println("Sleeper thread finished.");
        }, "Sleep-Example-Thread");

        sleeper.start();

        try {
            // join() here just keeps the demo output grouped together.
            sleeper.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("Main thread interrupted while waiting for sleep example.");
        }
    }

    /**
     * Demonstrates Thread.join().
     *
     * Key points:
     * - join() makes the CALLING thread wait until the TARGET thread finishes.
     * - Here, main thread calls worker.join(), so main blocks until worker terminates.
     * - Without join(), main could print "resumed" before worker even starts work.
     * - join(millis) variant waits at most the given time, then continues regardless.
     */
    private static void runJoinExample() {
        System.out.println("\n--- join() example ---");

        Thread worker = new Thread(() -> {
            System.out.println("Join worker started.");
            try {
                // Simulate a long-running task (700ms).
                Thread.sleep(700);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                System.out.println("Join worker interrupted.");
                return;
            }
            System.out.println("Join worker completed.");
        }, "Join-Worker");

        worker.start();
        // At this point, main and worker are both running.
        System.out.println("Main thread is now waiting with join()...");

        try {
            // worker.join() blocks main until worker's run() finishes.
            // Main thread state becomes WAITING during this call.
            worker.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("Main thread interrupted during join() example.");
            return;
        }

        // This line only executes AFTER worker has terminated.
        System.out.println("Main thread resumed after worker.join().");
    }

    /**
     * Demonstrates Thread.yield().
     *
     * Key points:
     * - yield() is a HINT to the scheduler that the current thread is willing
     *   to give up its remaining time slice so other threads can run.
     * - The scheduler may ignore the hint entirely — behavior is platform-dependent.
     * - yield() does NOT release any locks the thread holds.
     * - Unlike sleep(), yield() does NOT throw InterruptedException.
     * - Rarely used in production; primarily educational.
     */
    private static void runYieldExample() {
        System.out.println("\n--- yield() example ---");

        // Thread y1 yields at steps 2 and 4, giving y2 a chance to run.
        Thread y1 = new Thread(() -> {
            for (int i = 1; i <= 5; i++) {
                System.out.println("Yield-A step " + i);
                if (i == 2 || i == 4) {
                    System.out.println("Yield-A calling Thread.yield()...");
                    // Hint to the thread scheduler: "I can pause; let others run."
                    // On some JVMs/OSes this may have no visible effect.
                    Thread.yield();
                }
            }
        }, "Yield-A");

        // Thread y2 runs without yielding — it keeps its time slice as long as possible.
        Thread y2 = new Thread(() -> {
            for (int i = 1; i <= 5; i++) {
                System.out.println("Yield-B step " + i);
            }
        }, "Yield-B");

        y1.start();
        y2.start();

        try {
            y1.join();
            y2.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("Main thread interrupted during yield() example.");
        }
    }

    /**
     * Demonstrates Thread.setPriority(int) and Thread.getPriority().
     *
     * Key points:
     * - Java thread priority ranges from 1 (MIN_PRIORITY) to 10 (MAX_PRIORITY).
     * - Default is 5 (NORM_PRIORITY) — inherited from the creating thread.
     * - Priority is a HINT to the OS thread scheduler, not a guarantee.
     * - On many modern OSes (Linux, macOS), Java priority has minimal effect.
     * - Never rely on priority for correctness — use proper synchronization instead.
     */
    private static void applyPriorityExample(Thread lowPriorityThread, Thread highPriorityThread) {
        System.out.println("\n--- setPriority() example ---");

        // Set extreme priorities to make any scheduling difference visible.
        lowPriorityThread.setPriority(Thread.MIN_PRIORITY);   // 1
        highPriorityThread.setPriority(Thread.MAX_PRIORITY);   // 10

        // getPriority() confirms the value that was set.
        System.out.println("Configured priorities -> "
            + lowPriorityThread.getName() + ": " + lowPriorityThread.getPriority() + ", "
            + highPriorityThread.getName() + ": " + highPriorityThread.getPriority());
    }

    /**
     * Demonstrates Thread.setDaemon(true).
     *
     * Key points:
     * - Daemon threads are background/support threads.
     * - JVM exits when only daemon threads remain.
     * - setDaemon(true) must be called BEFORE start().
     * - Common use cases: monitoring, housekeeping, background cleanup.
     */
    private static void runSetDaemonExample() {
        System.out.println("\n--- setDaemon() example ---");

        Thread daemonWorker = new Thread(() -> {
            int tick = 1;
            while (true) {
                System.out.println("Daemon worker heartbeat " + tick++);
                try {
                    Thread.sleep(180);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return;
                }
            }
        }, "Daemon-Worker");

        // IMPORTANT: daemon flag must be set before start().
        daemonWorker.setDaemon(true);

        Thread userWorker = new Thread(() -> {
            for (int i = 1; i <= 3; i++) {
                System.out.println("User worker step " + i);
                try {
                    Thread.sleep(220);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return;
                }
            }
            System.out.println("User worker completed.");
        }, "User-Worker");

        daemonWorker.start();
        userWorker.start();

        try {
            // We wait for user thread only, not the daemon thread.
            userWorker.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("Main interrupted during setDaemon() example.");
            return;
        }

        System.out.println("Main will continue without joining daemon thread.");
        System.out.println("When only daemon threads remain, JVM can exit.");
    }

    public static void main(String[] args) {
        System.out.println("=== Lesson 01: Thread Basics ===");

        // Create thread objects (state is NEW before start()).
        NumberPrinterThread t1 = new NumberPrinterThread("Worker-A");
        NumberPrinterThread t2 = new NumberPrinterThread("Worker-B");

        // Set human-friendly names. Helpful during debugging/logging.
        t1.setName("Thread-A");
        t2.setName("Thread-B");

        applyPriorityExample(t1, t2);

        // IMPORTANT:
        // - start(): creates a NEW call stack and runs run() asynchronously.
        // - run(): just a normal method call on current thread.
        t1.start();
        t2.start();

        // Main thread continues running in parallel.
        for (int i = 1; i <= 3; i++) {
            System.out.println("Main thread is doing work... step " + i);
            try {
                Thread.sleep(120);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                System.out.println("Main thread interrupted.");
                return;
            }
        }

        // Wait for child threads to finish before exiting main.
        try {
            t1.join();
            t2.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("Main thread interrupted while waiting.");
        }

        // Run focused mini-demos, each showcasing one Thread method.
        // These are separated into methods so each concept is easy to read alone.
        runYieldExample();    // Thread.yield() scheduler hint
        runSleepExample();    // Thread.sleep(ms)  timed pause
        runJoinExample();     // Thread.join()      wait for completion
        runSetDaemonExample(); // Thread.setDaemon(true) background thread behavior

        System.out.println("Lesson 01 complete.");
    }
}
