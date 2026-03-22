package learning.multithreading;

/**
 * Lesson 01: CPU, Cores, Programs, Processes, and Threads
 *
 * Why this lesson exists:
 * Before writing multithreaded code, you should understand what the OS and JVM
 * are actually scheduling. This file is a concept-first lesson with a tiny demo.
 *
 * Study guidance:
 * 1) Read the printed definitions first.
 * 2) Run and observe that two threads progress independently.
 * 3) Re-run multiple times and notice output ordering can vary.
 */
public class Lesson01CPUCoreProgramProcessThreadBasics {

    /*
     * Detailed learning path for this lesson:
     * 1) Read the main() method first to understand demo order.
     * 2) Then read each helper/demo method in the same order it is called.
     * 3) Run once for baseline behavior, then rerun to notice scheduling differences.
     * 4) Change sleep timings or loop counts and predict output before rerunning.
     * 5) Focus on safety/correctness guarantees, not exact print ordering.
     */

    public static void main(String[] args) {
        System.out.println("=== Lesson 01: Fundamentals ===");

        // Part A: Vocabulary and mental model.
        explainCoreConcepts();

        // Part B: Everyday analogy to map abstract terms to real life.
        showSimpleAnalogy();

        // Part C: Tiny thread demo that reinforces the concepts.
        runMiniDemo();

        System.out.println("Lesson 01 complete.");
    }

    private static void explainCoreConcepts() {
        // CPU/core discussion: hardware capacity for parallel execution.
        System.out.println("\n[1] CPU and Cores");
        System.out.println("- CPU executes instructions.");
        System.out.println("- A core is an independent execution unit in the CPU.");
        System.out.println("- More cores allow more truly parallel work (hardware dependent).");

        // Program/process distinction: static artifact vs runtime entity.
        System.out.println("\n[2] Program vs Process");
        System.out.println("- Program: static code on disk (e.g., .class/.jar files).");
        System.out.println("- Process: running instance of a program with its own memory space.");

        // Thread definition: units that share process memory but have separate stacks.
        System.out.println("\n[3] Thread");
        System.out.println("- Thread: smallest unit of execution inside a process.");
        System.out.println("- Threads in same process share heap memory/resources.");
        System.out.println("- Each thread has its own stack and execution path.");

        // Scope clarification: OS-level process concurrency vs in-process thread concurrency.
        System.out.println("\n[4] Multitasking vs Multithreading");
        System.out.println("- Multitasking: OS runs multiple processes (browser + editor + music app).");
        System.out.println("- Multithreading: one process runs multiple threads (UI thread + worker thread).\n");
    }

    private static void showSimpleAnalogy() {
        // A simple analogy helps retain terminology quickly.
        System.out.println("Analogy:");
        System.out.println("- Restaurant building = Process");
        System.out.println("- Kitchen stations (burners) = CPU cores");
        System.out.println("- Recipe book = Program");
        System.out.println("- Chefs working in same kitchen = Threads\n");
    }

    private static void runMiniDemo() {
        // This mini demo shows two threads in one Java process.
        // They share process resources, but run independently.
        Thread worker1 = new Thread(() -> printWork("Worker-1"), "Worker-1");
        Thread worker2 = new Thread(() -> printWork("Worker-2"), "Worker-2");

        // start() asks JVM to schedule each thread asynchronously.
        worker1.start();
        worker2.start();

        // join() keeps main alive until both worker threads finish.
        // Without join(), program may terminate earlier than expected.
        try {
            worker1.join();
            worker2.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("Main interrupted while waiting.");
        }
    }

    private static void printWork(String label) {
        // This loop simulates unit steps of work on each thread.
        for (int i = 1; i <= 3; i++) {
            System.out.println(label + " is executing step " + i);
            try {
                // sleep() introduces a visible pause so interleaving is easy to observe.
                Thread.sleep(120);
            } catch (InterruptedException e) {
                // Best practice: restore interrupt status and exit promptly.
                Thread.currentThread().interrupt();
                return;
            }
        }
    }
}
