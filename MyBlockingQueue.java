
/**
 *
 * @author Danny Clemens
 * @author Ezra Cooper
 * @author Killian Sullivan
 */

import java.util.*;
import java.util.concurrent.Semaphore;

public class MyBlockingQueue<T> {

    private int rear = 0;   // the back of the queue
    private ArrayList<T> queue; // We use an object, which can store generics and act like an array
    private int numElements;       // max size of the queue

    private Semaphore semaphore;

    public MyBlockingQueue(int numElements) {
        this.numElements = numElements;
        this.queue = new ArrayList<>(numElements);
        this.semaphore = new Semaphore(numElements, true);
    }

    public synchronized void add(T item) {
        try {
            while (semaphore.availablePermits() <= 0) {
                wait(); // block if the queue is full
            }
            semaphore.acquire();
            queue.add(rear, item); // add item to queue
            rear++; // update the back of the line
            notifyAll(); // notify any waiting threads

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt(); //interrupted status
        }
    }
    

    public synchronized T remove() {
        try {
            while (rear <= 0) {
                wait(); // block if the queue is empty
            }
            T item = queue.get(0); // get the first item in the queue
            queue.remove(0); // remove node from memory
            rear--; // decrease the rear pointer
            semaphore.release();
            notifyAll(); // notify any waiting threads
            return item;

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt(); //interrupted status
            return null; // throw a RuntimeException if you want to indicate unexpected interruption
        }
    }
    

    public boolean isFull() {
        return numElements == rear;
    }

    public boolean isEmpty() {
        return rear == 0;
    }

    public int getNumElements() {
        return rear;
    }

    public int getFreeSpace() {
        return this.semaphore.availablePermits();
    }

    @Override
    public String toString() {
        return this.queue.toString();
    }
}
