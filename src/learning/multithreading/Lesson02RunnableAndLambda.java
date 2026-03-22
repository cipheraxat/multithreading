package learning.multithreading;

/**
 * Lesson 02: Runnable and Lambda
 *
 * Goals:
 * 1) Prefer task-oriented design using Runnable
 * 2) Create thread tasks with both class and lambda
 * 3) Understand why Runnable is often preferred over extending Thread
 */
public class Lesson02RunnableAndLambda {

    /*
     * Detailed learning path for this lesson:
     * 1) Read the main() method first to understand demo order.
     * 2) Then read each helper/demo method in the same order it is called.
     * 3) Run once for baseline behavior, then rerun to notice scheduling differences.
     * 4) Change sleep timings or loop counts and predict output before rerunning.
     * 5) Focus on safety/correctness guarantees, not exact print ordering.
     */

    /**
     * Runnable task implementation using a regular class.
     *
     * Runnable answers: "What work should be done?"
     * Thread answers:   "Where and when should it run?"
     *
     * Why prefer Runnable over extending Thread?
     * 1) Composition: the same Runnable can be reused with Thread, ExecutorService, etc.
     * 2) Single-inheritance: your class can still extend another class.
     * 3) Testability: you can call run() synchronously in tests without starting a thread.
     */
    static class MessageTask implements Runnable {
        private final String message;

        MessageTask(String message) {
            this.message = message;
        }

        @Override
        public void run() {
            for (int i = 1; i <= 4; i++) {
                // Thread.currentThread() returns whichever thread is executing this run().
                // The Runnable itself does not own a thread — it is decoupled.
                System.out.println(Thread.currentThread().getName() + " -> " + message + " (" + i + ")");
                try {
                    Thread.sleep(100);
                } catch (InterruptedException e) {
                    // Restore the interrupt flag and exit the task gracefully.
                    Thread.currentThread().interrupt();
                    System.out.println(Thread.currentThread().getName() + " interrupted.");
                    return;
                }
            }
        }
    }

    public static void main(String[] args) {
        System.out.println("=== Lesson 02: Runnable and Lambda ===");

        // --- Approach 1: Runnable using an explicit class ---
        // Clear and readable when the task logic is complex or needs constructor args.
        Runnable task1 = new MessageTask("Running class-based Runnable task");

        // --- Approach 2: Runnable using a lambda expression ---
        // Since Runnable has exactly one abstract method (run()),
        // it qualifies as a functional interface and can be written as a lambda.
        // Best when the task is short and doesn’t need reuse.
        Runnable task2 = () -> {
            for (int i = 1; i <= 4; i++) {
                System.out.println(Thread.currentThread().getName() + " -> Lambda task tick " + i);
                try {
                    Thread.sleep(130);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    System.out.println(Thread.currentThread().getName() + " interrupted.");
                    return;
                }
            }
        };

        // Pass each Runnable to a new Thread. The thread will call task.run() internally.
        Thread thread1 = new Thread(task1, "Runnable-Thread-1");
        Thread thread2 = new Thread(task2, "Runnable-Thread-2");

        // start() creates native threads and begins concurrent execution.
        thread1.start();
        thread2.start();

        // join() blocks main until both threads finish,
        // ensuring all output appears before "Lesson 02 complete."
        try {
            thread1.join();
            thread2.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("Main thread interrupted while waiting in Lesson 02.");
        }

        System.out.println("Lesson 02 complete.");
    }
}
