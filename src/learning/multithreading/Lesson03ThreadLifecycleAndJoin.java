package learning.multithreading;

/**
 * Lesson 03: Thread Lifecycle and join()
 *
 * Goals:
 * 1) Observe basic thread states (NEW, RUNNABLE, TIMED_WAITING, TERMINATED)
 * 2) Use join() so one thread can wait for another to finish
 */
public class Lesson03ThreadLifecycleAndJoin {

    /*
     * Detailed learning path for this lesson:
     * 1) Read the main() method first to understand demo order.
     * 2) Then read each helper/demo method in the same order it is called.
     * 3) Run once for baseline behavior, then rerun to notice scheduling differences.
     * 4) Change sleep timings or loop counts and predict output before rerunning.
     * 5) Focus on safety/correctness guarantees, not exact print ordering.
     */

    public static void main(String[] args) {
        System.out.println("=== Lesson 03: Thread Lifecycle and join() ===");

        Thread worker = new Thread(() -> {
            // Inside run(), the thread is in RUNNABLE state
            // (it may briefly flip to READY on the OS but Java calls both RUNNABLE).
            System.out.println("Worker started. State inside run(): " + Thread.currentThread().getState());

            for (int i = 1; i <= 3; i++) {
                System.out.println("Worker doing step " + i);
                try {
                    // sleep() moves this thread from RUNNABLE -> TIMED_WAITING.
                    // The scheduler can let other threads use the CPU while this one waits.
                    Thread.sleep(200);
                } catch (InterruptedException e) {
                    // If interrupted during sleep, restore the flag and exit cleanly.
                    Thread.currentThread().interrupt();
                    System.out.println("Worker interrupted.");
                    return;
                }
            }

            System.out.println("Worker finished work.");
            // After run() returns, the thread transitions to TERMINATED.
        }, "Lifecycle-Worker");

        // --- State: NEW ---
        // The thread object has been created but start() hasn’t been called yet.
        // No OS thread exists at this point.
        System.out.println("State before start(): " + worker.getState()); // NEW

        worker.start();

        // --- State: RUNNABLE ---
        // After start(), the JVM creates an OS thread. It may already be executing
        // or waiting for CPU time, but Java reports both as RUNNABLE.
        System.out.println("State just after start(): " + worker.getState());

        try {
            // Pause main for 100ms so the worker likely enters sleep (TIMED_WAITING).
            Thread.sleep(100);
            // --- State: TIMED_WAITING ---
            // Worker is inside Thread.sleep(200), so it’s in TIMED_WAITING.
            System.out.println("State after 100ms: " + worker.getState());

            // join() blocks the current thread (main) until worker terminates.
            // Main’s state becomes WAITING while it is blocked on join().
            worker.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("Main interrupted in Lesson 03.");
            return;
        }

        // --- State: TERMINATED ---
        // run() has returned. The thread’s resources are released.
        // A TERMINATED thread cannot be restarted (calling start() again throws IllegalThreadStateException).
        System.out.println("State after join(): " + worker.getState()); // TERMINATED
        System.out.println("Lesson 03 complete.");
    }
}
