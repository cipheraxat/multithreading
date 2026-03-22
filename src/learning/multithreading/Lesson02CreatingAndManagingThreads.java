package learning.multithreading;

/**
 * Lesson 02: Creating and Managing Threads in Java
 *
 * Topics covered:
 * - Thread creation by extending Thread
 * - Thread creation using Runnable + lambda
 * - Basic lifecycle observations
 * - Essential methods: start(), run(), join(), sleep(), interrupt(), getState()
 *
 * Practical note:
 * In modern Java code, Runnable/Callable + ExecutorService is usually preferred
 * over directly extending Thread, because task logic and execution strategy remain separate.
 */
public class Lesson02CreatingAndManagingThreads {

    /*
     * Detailed learning path for this lesson:
     * 1) Read the main() method first to understand demo order.
     * 2) Then read each helper/demo method in the same order it is called.
     * 3) Run once for baseline behavior, then rerun to notice scheduling differences.
     * 4) Change sleep timings or loop counts and predict output before rerunning.
     * 5) Focus on safety/correctness guarantees, not exact print ordering.
     */

    /**
     * Approach 1: Extend Thread.
     *
     * When you extend Thread, your class IS a thread — task and execution are coupled.
     * Downsides:
     * - Java allows only single inheritance, so you cannot extend another class.
     * - Harder to reuse the task logic with a thread pool or executor.
     * Prefer Runnable/Callable in most practical code.
     */
    static class ExtendedThread extends Thread {
        ExtendedThread(String name) {
            // super(name) sets the thread’s internal name, visible in getName() and logs.
            super(name);
        }

        @Override
        public void run() {
            // run() is the entry point executed on the NEW thread after start() is called.
            // If you call run() directly (without start()), it runs on the caller’s thread.
            for (int i = 1; i <= 4; i++) {
                System.out.println(getName() + " (extends Thread) -> step " + i);
                safeSleep(100);
            }
        }
    }

    public static void main(String[] args) {
        System.out.println("=== Lesson 02: Creating and Managing Threads ===");

        // --- Approach 1: Extend Thread ---
        // The thread object IS the task. Simple, but inflexible.
        ExtendedThread threadA = new ExtendedThread("Thread-A");

        // --- Approach 2: Runnable via anonymous class ---
        // Runnable separates "what to do" from "how to run it".
        // The same Runnable can be passed to different Thread objects or an ExecutorService.
        Runnable runnableTask = new Runnable() {
            @Override
            public void run() {
                for (int i = 1; i <= 4; i++) {
                    // currentThread() returns the thread actually executing this code.
                    System.out.println(Thread.currentThread().getName() + " (Runnable class) -> step " + i);
                    safeSleep(110);
                }
            }
        };
        // Passing runnableTask to Thread constructor decouples task from thread.
        Thread threadB = new Thread(runnableTask, "Thread-B");

        // --- Approach 3: Runnable via lambda (modern and concise) ---
        // Runnable is a functional interface (single abstract method),
        // so it can be expressed as a lambda expression in Java 8+.
        Thread threadC = new Thread(() -> {
            for (int i = 1; i <= 4; i++) {
                System.out.println(Thread.currentThread().getName() + " (Lambda Runnable) -> step " + i);
                safeSleep(120);
            }
        }, "Thread-C");

        // --- Thread lifecycle: state = NEW ---
        // After construction, the thread exists but hasn’t been scheduled.
        System.out.println("State before start: " + threadA.getState()); // NEW

        // start() allocates a native OS thread and calls run() on it.
        // IMPORTANT: calling run() directly would execute on the CURRENT thread — no concurrency!
        threadA.start();
        threadB.start();
        threadC.start();

        // --- Thread lifecycle: state = RUNNABLE (or TIMED_WAITING if already sleeping) ---
        // The exact state depends on whether the thread has begun executing.
        System.out.println("State after start: " + threadA.getState());

        // join() blocks the calling thread (main) until the target thread finishes.
        // Without join(), main might exit before workers complete, so output would be lost.
        joinThread(threadA);
        joinThread(threadB);
        joinThread(threadC);

        // --- Thread lifecycle: state = TERMINATED ---
        // After run() returns (normally or via exception), the thread cannot be restarted.
        System.out.println("State after join: " + threadA.getState()); // TERMINATED

        // --- Interruption demo ---
        // interrupt() is Java’s cooperative cancellation mechanism:
        //   - It sets a boolean flag on the target thread.
        //   - It does NOT forcibly kill the thread.
        //   - The thread must CHECK the flag (isInterrupted()) or react to InterruptedException.
        Thread interruptDemo = new Thread(() -> {
            // Loop runs as long as the interrupt flag is NOT set.
            while (!Thread.currentThread().isInterrupted()) {
                System.out.println("Interrupt-demo thread running...");
                // safeSleep() internally catches InterruptedException and restores the flag,
                // which causes the while-loop condition to become false on the next check.
                safeSleep(80);
            }
            System.out.println("Interrupt-demo thread exits after interruption.");
        }, "Interrupt-Demo");

        interruptDemo.start();
        safeSleep(250); // Let it run a few iterations.
        // Signal the thread to stop. This sets its interrupt flag.
        interruptDemo.interrupt();
        joinThread(interruptDemo);

        System.out.println("Lesson 02 complete.");
    }

    /**
     * Utility: block current thread until the given thread terminates.
     * InterruptedException is caught and the interrupt flag is restored
     * so the caller can detect the interruption later.
     */
    private static void joinThread(Thread thread) {
        try {
            thread.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("Main interrupted while joining " + thread.getName());
        }
    }

    /**
     * Utility: sleep for the given duration while preserving interrupt status.
     *
     * When sleep() is interrupted, it clears the thread’s interrupt flag
     * and throws InterruptedException. We immediately re-set the flag so
     * that callers using isInterrupted() loops can still detect cancellation.
     */
    private static void safeSleep(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
