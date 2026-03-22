package learning.multithreading;

import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Lesson 05: Deadlock and Prevention
 *
 * Deadlock happens when threads wait forever for each other's locks/resources.
 * Typical deadlock ingredients (Coffman conditions) include:
 * - mutual exclusion
 * - hold and wait
 * - no preemption
 * - circular wait
 *
 * This lesson demonstrates prevention strategies:
 * 1) Consistent lock ordering
 * 2) tryLock + timeout fallback
 */
public class Lesson05DeadlockAndPrevention {

    /*
     * Detailed learning path for this lesson:
     * 1) Read the main() method first to understand demo order.
     * 2) Then read each helper/demo method in the same order it is called.
     * 3) Run once for baseline behavior, then rerun to notice scheduling differences.
     * 4) Change sleep timings or loop counts and predict output before rerunning.
     * 5) Focus on safety/correctness guarantees, not exact print ordering.
     */

    /**
     * Account with its own ReentrantLock.
     *
     * In a real system every account has a balance and a lock protecting it.
     * When transferring money between two accounts, BOTH locks are needed
     * simultaneously, which opens the door to deadlock if lock ordering
     * is inconsistent.
     */
    static class Account {
        final String name;
        final ReentrantLock lock = new ReentrantLock();
        int balance;

        Account(String name, int balance) {
            this.name = name;
            this.balance = balance;
        }
    }

    public static void main(String[] args) {
        System.out.println("=== Lesson 05: Deadlock and Prevention ===");

        preventWithLockOrdering();
        System.out.println();
        preventWithTryLockTimeout();

        System.out.println("Lesson 05 complete.");
    }

    /**
     * Prevention strategy 1: CONSISTENT LOCK ORDERING.
     *
     * Deadlock requires a circular wait (A waits for B’s lock, B waits for A’s lock).
     * If EVERY thread acquires locks in the SAME global order, circularity is impossible.
     * Here we sort by account name to decide which lock to acquire first.
     */
    private static void preventWithLockOrdering() {
        Account a = new Account("A", 1000);
        Account b = new Account("B", 1000);

        // T1 transfers A->B, T2 transfers B->A.
        // Without ordering, T1 locks A then waits for B, while T2 locks B then waits for A = DEADLOCK.
        // With ordering, both threads lock A first, then B — no circular wait.
        Thread t1 = new Thread(() -> transferWithOrder(a, b, 100), "Order-T1");
        Thread t2 = new Thread(() -> transferWithOrder(b, a, 80), "Order-T2");

        t1.start();
        t2.start();
        join(t1);
        join(t2);

        // Total money is conserved: 1000 + 1000 = 2000 before and after.
        System.out.println("After ordered transfers -> A=" + a.balance + ", B=" + b.balance);
    }

    /**
     * Transfers money between accounts using deterministic lock ordering.
     * The "first" lock is always the account with the smaller name (alphabetically).
     */
    private static void transferWithOrder(Account from, Account to, int amount) {
        // Determine a global ordering. Here we use String.compareTo on account names.
        // Any deterministic ordering works (e.g., by id, hash code, creation order).
        Account first = from.name.compareTo(to.name) < 0 ? from : to;
        Account second = from == first ? to : from;

        first.lock.lock();   // Always acquire the "smaller" lock first.
        try {
            second.lock.lock(); // Then acquire the "larger" lock.
            try {
                if (from.balance >= amount) {
                    // Both locks held: transfer is atomic with respect to other transfers.
                    from.balance -= amount;
                    to.balance += amount;
                }
            } finally {
                second.lock.unlock(); // Release in reverse order (good practice).
            }
        } finally {
            first.lock.unlock();
        }
    }

    /**
     * Prevention strategy 2: tryLock WITH TIMEOUT.
     *
     * Instead of blocking forever, tryLock(timeout) gives up if the lock
     * isn’t available within the deadline. This breaks the “hold and wait”
     * condition because the thread releases what it has and backs off.
     */
    private static void preventWithTryLockTimeout() {
        Account c = new Account("C", 1000);
        Account d = new Account("D", 1000);

        Thread t1 = new Thread(() -> transferWithTryLock(c, d, 120), "TryLock-T1");
        Thread t2 = new Thread(() -> transferWithTryLock(d, c, 70), "TryLock-T2");

        t1.start();
        t2.start();
        join(t1);
        join(t2);

        System.out.println("After tryLock transfers -> C=" + c.balance + ", D=" + d.balance);
    }

    /**
     * Attempts to transfer using tryLock with a 200ms timeout on each lock.
     * If either lock cannot be acquired in time, the transfer is skipped.
     * In production you might retry or log the failure.
     */
    private static void transferWithTryLock(Account from, Account to, int amount) {
        boolean fromLocked = false;
        boolean toLocked = false;

        try {
            // Try to acquire the first lock within 200ms.
            fromLocked = from.lock.tryLock(200, TimeUnit.MILLISECONDS);
            if (!fromLocked) {
                // Could not get the lock — back off instead of blocking forever.
                System.out.println(Thread.currentThread().getName() + " could not lock " + from.name);
                return;
            }

            // Try to acquire the second lock within 200ms.
            toLocked = to.lock.tryLock(200, TimeUnit.MILLISECONDS);
            if (!toLocked) {
                System.out.println(Thread.currentThread().getName() + " could not lock " + to.name);
                return;
            }

            // Both locks acquired — perform the transfer.
            if (from.balance >= amount) {
                from.balance -= amount;
                to.balance += amount;
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            // IMPORTANT: release locks in reverse order, and only if they were acquired.
            if (toLocked) {
                to.lock.unlock();
            }
            if (fromLocked) {
                from.lock.unlock();
            }
        }
    }

    private static void join(Thread thread) {
        try {
            thread.join();
        } catch (InterruptedException e) {
            // Preserve interruption for caller/system.
            Thread.currentThread().interrupt();
        }
    }
}
