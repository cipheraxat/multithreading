package learning.multithreading;

import java.util.LinkedList;
import java.util.Queue;

/**
 * Lesson 06: Thread Communication (wait/notifyAll)
 *
 * This lesson teaches cooperation between producer and consumer threads.
 *
 * Key points:
 * - wait() releases monitor and suspends current thread
 * - notifyAll() wakes waiting threads on same monitor
 * - always use while(condition) around wait() to re-check state
 *
 * Important rule:
 * wait()/notifyAll() must be called while owning the same object's monitor,
 * which is why produce() and consume() are synchronized.
 */
public class Lesson06ThreadCommunicationWaitNotify {

    /*
     * Detailed learning path for this lesson:
     * 1) Read the main() method first to understand demo order.
     * 2) Then read each helper/demo method in the same order it is called.
     * 3) Run once for baseline behavior, then rerun to notice scheduling differences.
     * 4) Change sleep timings or loop counts and predict output before rerunning.
     * 5) Focus on safety/correctness guarantees, not exact print ordering.
     */

    /**
     * BoundedBuffer: a thread-safe FIFO queue with a maximum capacity.
     *
     * Thread communication contract:
     * - produce() adds an item; if the buffer is full, the producer WAITS until
     *   the consumer frees space.
     * - consume() removes an item; if the buffer is empty, the consumer WAITS until
     *   the producer adds something.
     *
     * Synchronization rules:
     * - wait() / notifyAll() must be called while holding the object’s monitor lock.
     *   That’s why produce() and consume() are ‘synchronized’ on this instance.
     * - wait() atomically releases the lock AND suspends the thread, allowing
     *   the other side to enter its synchronized method.
     */
    static class BoundedBuffer {
        // Queue holds the actual items. LinkedList is a convenient FIFO structure.
        private final Queue<Integer> queue = new LinkedList<>();
        private final int capacity;

        BoundedBuffer(int capacity) {
            this.capacity = capacity;
        }

        synchronized void produce(int value) throws InterruptedException {
            // While (not if!) the buffer is full, this producer must wait.
            // Using ‘while’ protects against spurious wake-ups and multi-producer races.
            while (queue.size() == capacity) {
                // Releases the monitor, suspends this thread, waits for notifyAll().
                wait();
            }

            queue.add(value);
            System.out.println("Produced " + value + " | size=" + queue.size());

            // notifyAll() wakes ALL waiting threads on this monitor.
            // Each awakened thread re-checks its condition in the while loop.
            notifyAll();
        }

        synchronized int consume() throws InterruptedException {
            // While the buffer is empty, consumer waits for a producer to add an item.
            while (queue.isEmpty()) {
                wait();
            }

            int value = queue.remove();
            System.out.println("Consumed " + value + " | size=" + queue.size());

            // Wake producers that may be blocked because the buffer was full.
            notifyAll();
            return value;
        }
    }

    public static void main(String[] args) {
        System.out.println("=== Lesson 06: Thread Communication ===");

        // Small capacity (3) intentionally creates back-pressure.
        // The producer is faster (80ms sleep) than the consumer (120ms sleep),
        // so the buffer fills up and the producer must wait.
        BoundedBuffer buffer = new BoundedBuffer(3);
        int totalItems = 8;

        Thread producer = new Thread(() -> {
            try {
                for (int i = 1; i <= totalItems; i++) {
                    buffer.produce(i);
                    Thread.sleep(80); // Producer pace: one item every ~80ms.
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }, "Producer");

        Thread consumer = new Thread(() -> {
            try {
                for (int i = 1; i <= totalItems; i++) {
                    buffer.consume();
                    Thread.sleep(120); // Consumer pace: one item every ~120ms (slower).
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }, "Consumer");

        producer.start();
        consumer.start();
        join(producer);
        join(consumer);

        System.out.println("Lesson 06 complete.");
    }

    private static void join(Thread t) {
        try {
            t.join();
        } catch (InterruptedException e) {
            // Preserve interrupt state so upstream logic can react.
            Thread.currentThread().interrupt();
        }
    }
}
