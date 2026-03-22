package learning.multithreading;

/**
 * Entry point for the full learning program.
 *
 * This dispatcher lets you run individual lessons by number or
 * all lessons in sequence. It keeps each lesson’s main() self-contained
 * so you can also run any lesson directly from its own class.
 *
 * Usage:
 * - No args: prints help
 * - One lesson number (1..10): runs that lesson
 * - "all": runs all lessons in order
 */
public class LearningProgram {

    public static void main(String[] args) {
        // No arguments — show usage instructions and exit.
        if (args.length == 0) {
            printUsage();
            return;
        }

        String arg = args[0].trim().toLowerCase();

        // Run every lesson in sequence.
        if ("all".equals(arg)) {
            runAllLessons();
            return;
        }

        // Try to parse the argument as a lesson number.
        try {
            int lesson = Integer.parseInt(arg);
            runSingleLesson(lesson);
        } catch (NumberFormatException ex) {
            System.out.println("Invalid input: " + arg);
            printUsage();
        }
    }

    /** Runs all 10 lessons in order with a separator between each. */
    private static void runAllLessons() {
        System.out.println("Running all lessons in sequence...\n");
        for (int lesson = 1; lesson <= 10; lesson++) {
            runSingleLesson(lesson);
            separator();
        }
        System.out.println("All lessons completed.");
    }

    /**
     * Dispatches to the correct lesson’s main() based on the lesson number.
     * Each lesson is a standalone class with its own main().
     */
    private static void runSingleLesson(int lesson) {
        System.out.println("Starting Lesson " + lesson + "...");
        switch (lesson) {
            case 1 -> Lesson01CPUCoreProgramProcessThreadBasics.main(new String[0]);
            case 2 -> Lesson02CreatingAndManagingThreads.main(new String[0]);
            case 3 -> Lesson03SynchronizationAndIntrinsicLocks.main(new String[0]);
            case 4 -> Lesson04AdvancedLocksReentrantAndReadWrite.main(new String[0]);
            case 5 -> Lesson05DeadlockAndPrevention.main(new String[0]);
            case 6 -> Lesson06ThreadCommunicationWaitNotify.main(new String[0]);
            case 7 -> Lesson07_1ThreadSafetyAndLambdaExpressions.main(new String[0]);
            case 8 -> Lesson08ExecutorFrameworkAndThreadPooling.main(new String[0]);
            case 9 -> Lesson09CountDownLatchAndCyclicBarrier.main(new String[0]);
            case 10 -> Lesson10CompletableFuture.main(new String[0]);
            default -> {
                System.out.println("Lesson must be from 1 to 10.");
                printUsage();
            }
        }
    }

    private static void printUsage() {
        System.out.println("Java Multithreading Learning Program");
        System.out.println("Usage:");
        System.out.println("  java -cp out learning.multithreading.LearningProgram <lesson_number>");
        System.out.println("  java -cp out learning.multithreading.LearningProgram all");
        System.out.println();
        System.out.println("Examples:");
        System.out.println("  java -cp out learning.multithreading.LearningProgram 1");
        System.out.println("  java -cp out learning.multithreading.LearningProgram all");
    }

    private static void separator() {
        System.out.println("\n--------------------------------------------------\n");
    }
}
