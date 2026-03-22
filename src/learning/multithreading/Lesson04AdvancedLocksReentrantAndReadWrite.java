package learning.multithreading;

import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;

/**
 * Lesson 04: Advanced Locks (ReentrantLock and ReadWriteLock)
 *
 * Topics:
 * - ReentrantLock with fairness option
 * - try/finally unlock discipline
 * - ReadWriteLock for many-readers/few-writers scenarios
 *
 * Why not only synchronized?
 * ReentrantLock and ReadWriteLock offer richer control APIs,
 * including fairness policies, timed lock attempts, and separate read/write semantics.
 */
public class Lesson04AdvancedLocksReentrantAndReadWrite {

    /*
     * Detailed learning path for this lesson:
     * 1) Read the main() method first to understand demo order.
     * 2) Then read each helper/demo method in the same order it is called.
     * 3) Run once for baseline behavior, then rerun to notice scheduling differences.
     * 4) Change sleep timings or loop counts and predict output before rerunning.
     * 5) Focus on safety/correctness guarantees, not exact print ordering.
     */

    /**
     * Counter protected by a fair ReentrantLock.
     *
     * ReentrantLock vs synchronized:
     * - Both provide mutual exclusion; only one thread enters the critical section.
     * - ReentrantLock adds: fairness policy, tryLock(timeout), lockInterruptibly(),
     *   and the ability to check lock state (isLocked(), getQueueLength()).
     * - "Reentrant" means the same thread can acquire the lock multiple times
     *   without deadlocking itself (it must unlock the same number of times).
     */
    static class FairCounter {
        // fairness=true: threads acquire the lock roughly in the order they requested it.
        // Without fairness, a newly arriving thread can “steal” the lock from a longer-waiting one.
        // Trade-off: fairness reduces throughput because the scheduler does more bookkeeping.
        private final Lock lock = new ReentrantLock(true);
        private int count;

        void increment() {
            // lock() blocks the current thread until the lock is available.
            lock.lock();
            try {
                // Critical section: only one thread at a time executes this line.
                count++;
            } finally {
                // ALWAYS unlock in a finally block.
                // If an exception occurs between lock() and unlock(), failing to unlock
                // would leave the lock permanently held — every other thread would block forever.
                lock.unlock();
            }
        }

        int getCount() {
            // We also protect reads with the same lock to guarantee memory visibility.
            // Without locking, the calling thread might see a stale cached value.
            lock.lock();
            try {
                return count;
            } finally {
                lock.unlock();
            }
        }
    }

    /**
     * Inventory protected by a ReadWriteLock.
     *
     * ReadWriteLock provides two view locks:
     * - readLock():  multiple threads can hold it concurrently (shared access).
     * - writeLock(): only one thread can hold it, and no readers can be active (exclusive access).
     *
     * Best for workloads where reads greatly outnumber writes.
     * Readers don’t block each other, so throughput is much higher than a plain lock.
     */
    static class Inventory {
        private final ReadWriteLock rwLock = new ReentrantReadWriteLock();
        private int stock = 100;

        int readStock() {
            // Acquire the shared read lock. Other readers can proceed simultaneously.
            rwLock.readLock().lock();
            try {
                return stock;
            } finally {
                rwLock.readLock().unlock();
            }
        }

        void addStock(int amount) {
            // Acquire the exclusive write lock. All readers and other writers are blocked
            // until this lock is released, ensuring the update is seen consistently.
            rwLock.writeLock().lock();
            try {
                stock += amount;
            } finally {
                rwLock.writeLock().unlock();
            }
        }
    }

    public static void main(String[] args) {
        System.out.println("=== Lesson 04: ReentrantLock and ReadWriteLock ===");

        runReentrantLockDemo();
        System.out.println();
        runReadWriteLockDemo();

        System.out.println("Lesson 04 complete.");
    }

    /** ReentrantLock demo: two threads safely increment a shared counter. */
    private static void runReentrantLockDemo() {
        FairCounter counter = new FairCounter();

        // Both threads call increment() in a tight loop.
        // The fair ReentrantLock ensures correct total despite high contention.
        Thread t1 = new Thread(() -> incrementMany(counter, 80_000), "Lock-Worker-1");
        Thread t2 = new Thread(() -> incrementMany(counter, 80_000), "Lock-Worker-2");

        t1.start();
        t2.start();
        join(t1);
        join(t2);

        // Expected: 160,000. Should always match because of the lock.
        System.out.println("ReentrantLock counter value: " + counter.getCount());
    }

    /** Tight increment loop to create lock contention for the demo. */
    private static void incrementMany(FairCounter counter, int times) {
        for (int i = 0; i < times; i++) {
            counter.increment();
        }
    }

    /** ReadWriteLock demo: multiple readers and one writer accessing the same inventory. */
    private static void runReadWriteLockDemo() {
        Inventory inventory = new Inventory();

        // Two reader threads perform read-only access (shared read lock).
        Thread reader1 = new Thread(() -> readInventory(inventory, "Reader-1"));
        Thread reader2 = new Thread(() -> readInventory(inventory, "Reader-2"));

        // One writer thread mutates shared state (exclusive write lock).
        Thread writer = new Thread(() -> {
            inventory.addStock(25);
            System.out.println("Writer added stock.");
        }, "Writer");

        reader1.start();
        reader2.start();
        writer.start();

        join(reader1);
        join(reader2);
        join(writer);

        // Final stock is 125 (100 initial + 25 added), regardless of execution order.
        System.out.println("Final stock: " + inventory.readStock());
    }

    private static void readInventory(Inventory inventory, String label) {
        int value = inventory.readStock();
        System.out.println(label + " saw stock=" + value);
    }

    private static void join(Thread thread) {
        try {
            thread.join();
        } catch (InterruptedException e) {
            // Preserve interrupt status for upper-level handling.
            Thread.currentThread().interrupt();
        }
    }
}
