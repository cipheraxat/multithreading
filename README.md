# Java Multithreading Learning Program

This project is a **step-by-step learning path** for Java multithreading.

It starts from the basics and progresses to real-world concurrency patterns.
Each lesson has:

- A focused concept
- Runnable Java example code
- Detailed comments explaining *what* is happening and *why*

## Learning Order

1. `Lesson01CPUCoreProgramProcessThreadBasics` - CPU, cores, programs, processes, threads, multitasking vs multithreading
2. `Lesson02CreatingAndManagingThreads` - Thread creation, lifecycle basics, `Thread` vs `Runnable`, essential thread methods
3. `Lesson03SynchronizationAndIntrinsicLocks` - Race conditions, `synchronized`, intrinsic monitor locking
4. `Lesson04AdvancedLocksReentrantAndReadWrite` - `ReentrantLock` fairness, `ReadWriteLock` usage
5. `Lesson05DeadlockAndPrevention` - Deadlock concept and prevention patterns
6. `Lesson06ThreadCommunicationWaitNotify` - Inter-thread communication with `wait()` / `notifyAll()`
7. `Lesson07ThreadSafetyAndLambdaExpressions` - Thread safety patterns and lambda-based thread tasks
8. `Lesson08ExecutorFrameworkAndThreadPooling` - Executor framework and fixed thread pools
9. `Lesson09CountDownLatchAndCyclicBarrier` - Concurrency coordination utilities
10. `Lesson10CompletableFuture` - Non-blocking async composition and result handling

## Comment Improvement Summary

| Files | Key comment improvements |
|---|---|
| `Lesson01` (both) | Javadoc on `sleep()`, `join()`, `yield()`, `setPriority()` methods explaining behavior, state transitions, and pitfalls |
| `Lesson02` (both) | Explained `Thread` vs `Runnable` tradeoffs, lambda as functional interface, thread state lifecycle (`NEW -> RUNNABLE -> TERMINATED`), interrupt contract |
| `Lesson03` (both) | Detailed why `value++` is unsafe (3-step read-modify-write), intrinsic monitor lock semantics, all 5 thread states with annotations |
| `Lesson04` (both) | `ReentrantLock` vs `synchronized`, fairness tradeoff, why `unlock` in `finally`, `ReadWriteLock` shared/exclusive semantics, race condition mechanics |
| `Lesson05` (both) | Coffman conditions, lock ordering rationale, `tryLock` backoff strategy, `while` vs `if` around `wait()`, spurious wake-ups |
| `Lesson06` (both) | Thread pool queue model, graceful shutdown 3-step pattern, `wait()/notifyAll()` monitor contract, back-pressure explanation |
| `Lesson07` (both) | `Callable` vs `Runnable`, `Future.get()` blocking semantics, `AtomicInteger` CAS explanation, `synchronizedList` limitations |
| `Lesson08` (both) | Cooperative interruption contract, `sleep()` clearing the flag, graceful executor shutdown pattern with 3 explicit steps |
| `Lesson09` | `CountDownLatch` one-shot semantics, `countDown()` in `finally`, `CyclicBarrier` reuse/phase concept, `BrokenBarrierException` |
| `Lesson10` | Pipeline stage descriptions (`supplyAsync`, `thenApply`, `thenCombine`), `exceptionally()` vs `handle()`, `join()` vs `get()` |

## Project Structure

- `src/learning/multithreading/LearningProgram.java` - Optional runner to execute one lesson (or all)
- `src/learning/multithreading/LessonXX...java` - Individual lesson files

## How to Compile

From project root:

```bash
mkdir -p out
javac -d out $(find src -name "*.java")
```

## How to Run

Run the menu/dispatcher:

```bash
java -cp out learning.multithreading.LearningProgram
```

Run a specific lesson directly (example lesson 1):

```bash
java -cp out learning.multithreading.Lesson01CPUCoreProgramProcessThreadBasics
```

Run one lesson via dispatcher:

```bash
java -cp out learning.multithreading.LearningProgram 4
```

Run all lessons in sequence:

```bash
java -cp out learning.multithreading.LearningProgram all
```

## Suggested Study Method

1. Read one lesson file fully before running.
2. Run the lesson and inspect the output.
3. Change values (sleep time, loop counts, pool size) and rerun.
4. Predict output before running.
5. Move to next lesson only after understanding current one.

## Notes

- Thread scheduling is managed by the OS/JVM, so output order can vary.
- Small timing differences are normal.
- Focus on concepts and safety patterns, not exact output order.
