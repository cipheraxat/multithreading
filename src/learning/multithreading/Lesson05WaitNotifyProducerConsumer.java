package learning.multithreading;

import java.util.LinkedList;
import java.util.Queue;

/**
 * Lesson 05: wait()/notifyAll() with Producer-Consumer
 *
 * Goals:
 * 1) Coordinate threads using object monitor methods
 * 2) Understand why waiting must happen in a loop
 * 3) Build a bounded buffer example
 */
public class Lesson05WaitNotifyProducerConsumer {

    /*
     * Detailed learning path for this lesson:
     * 1) Read the main() method first to understand demo order.
     * 2) Then read each helper/demo method in the same order it is called.
     * 3) Run once for baseline behavior, then rerun to notice scheduling differences.
     * 4) Change sleep timings or loop counts and predict output before rerunning.
     * 5) Focus on safety/correctness guarantees, not exact print ordering.
     */

    /**
     * BoundedBuffer is a thread-safe FIFO queue with a fixed capacity.
     *
     * When the buffer is FULL, the producer calls wait() to sleep
     * until the consumer removes an item and calls notifyAll().
     * When the buffer is EMPTY, the consumer calls wait() until
     * the producer adds an item and calls notifyAll().
     *
     * All public methods are synchronized, which means they hold
     * this object’s intrinsic monitor lock. wait() RELEASES that lock
     * so the other thread can enter its synchronized method.
     */
    static class BoundedBuffer {
        private final Queue<Integer> queue = new LinkedList<>();
        private final int capacity;

        BoundedBuffer(int capacity) {
            this.capacity = capacity;
        }

        public synchronized void put(int value) throws InterruptedException {
            // WHY while AND NOT if:
            // After notifyAll(), multiple threads may wake up. By the time this
            // thread re-acquires the monitor, the condition may have changed again.
            // A while loop re-checks the condition, preventing spurious wake-ups and
            // race-based bugs. This is a fundamental wait/notify best practice.
            while (queue.size() == capacity) {
                // Releases the monitor lock and puts this thread into WAITING state.
                wait();
            }

            queue.add(value);
            System.out.println("Produced: " + value + " | size=" + queue.size());

            // Wake ALL waiting threads (both producers and consumers) so each
            // can re-evaluate its own condition. Using notify() instead might
            // wake only a producer, which would not help if the consumer needs to run.
            notifyAll();
        }

        public synchronized int take() throws InterruptedException {
            // Same while-loop pattern: wait until there is something to consume.
            while (queue.isEmpty()) {
                wait();
            }

            int value = queue.remove();
            System.out.println("Consumed: " + value + " | size=" + queue.size());

            // Wake producers that may be blocked because the buffer was full.
            notifyAll();
            return value;
        }
    }

    public static void main(String[] args) {
        System.out.println("=== Lesson 05: wait()/notifyAll() Producer-Consumer ===");

        // Capacity of 3 intentionally causes the producer to block when the consumer
        // falls behind and the buffer fills up. This makes the wait/notify handoff visible.
        BoundedBuffer buffer = new BoundedBuffer(3);
        int itemCount = 8;

        // Producer thread: adds items faster than the consumer removes them.
        Thread producer = new Thread(() -> {
            try {
                for (int i = 1; i <= itemCount; i++) {
                    buffer.put(i);
                    Thread.sleep(90); // Simulates production workload.
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                System.out.println("Producer interrupted.");
            }
        }, "Producer-Thread");

        // Consumer thread: removes items more slowly, causing the buffer to fill.
        Thread consumer = new Thread(() -> {
            try {
                for (int i = 1; i <= itemCount; i++) {
                    buffer.take();
                    Thread.sleep(140); // Simulates slower processing.
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                System.out.println("Consumer interrupted.");
            }
        }, "Consumer-Thread");

        producer.start();
        consumer.start();

        try {
            producer.join();
            consumer.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("Main interrupted while waiting in Lesson 05.");
        }

        System.out.println("Lesson 05 complete.");
    }
}
