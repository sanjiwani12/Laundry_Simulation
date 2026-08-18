import java.util.concurrent.Semaphore;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Represents a pool of identical, numbered resources (e.g. 6 washing
 * machines, 4 dryers, 2 payment kiosks).
 *
 * Concurrency design:
 *  - A Semaphore enforces mutual exclusion / bounded access: a thread
 *    must acquire a permit before it may use ANY slot, and the number
 *    of permits equals the number of physical machines.
 *  - A synchronized block protects the bookkeeping array that tracks
 *    WHICH specific slot (machine #) a thread is using, so the GUI and
 *    logs can show individually numbered machines instead of just a
 *    count.
 *
 * This means two customers can never be assigned the same washer
 * number, and no more customers can be washing at once than there are
 * physical washers.
 */
public class SlotPool {

    private final String resourceName;
    private final int capacity;
    private final Semaphore semaphore;
    private final boolean[] slotBusy;
    private final Object slotLock = new Object();
    private final AtomicInteger inUse = new AtomicInteger(0);

    private LaundryGUI gui; // optional, may be null if running headless

    public SlotPool(String resourceName, int capacity) {
        this.resourceName = resourceName;
        this.capacity = capacity;
        this.semaphore = new Semaphore(capacity, true); // fair semaphore -> FIFO-ish waiting
        this.slotBusy = new boolean[capacity];
    }

    public void attachGui(LaundryGUI gui) {
        this.gui = gui;
    }

    public String getResourceName() {
        return resourceName;
    }

    public int getCapacity() {
        return capacity;
    }

    public int getInUse() {
        return inUse.get();
    }

    /**
     * Blocks until a slot is available, claims it, and returns its
     * index (0-based). Caller MUST call releaseSlot(index) when done,
     * ideally in a finally block.
     */
    public int acquireSlot() throws InterruptedException {
        semaphore.acquire();
        int index;
        synchronized (slotLock) {
            index = findFreeSlotIndex();
            slotBusy[index] = true;
        }
        int currentInUse = inUse.incrementAndGet();

        if (gui != null) {
            gui.setSlotBusy(resourceName, index, true);
            gui.updateResourceCount(resourceName, currentInUse, capacity);
        }
        return index;
    }

    /**
     * Releases the slot at the given index back to the pool.
     */
    public void releaseSlot(int index) {
        synchronized (slotLock) {
            slotBusy[index] = false;
        }
        int currentInUse = inUse.decrementAndGet();

        if (gui != null) {
            gui.setSlotBusy(resourceName, index, false);
            gui.updateResourceCount(resourceName, currentInUse, capacity);
        }
        semaphore.release();
    }

    /**
     * Adds extra permits at runtime. Used by the bonus congestion
     * scenario to simulate the owner "fixing" broken kiosks.
     */
    public void addPermits(int extraPermits) {
        semaphore.release(extraPermits);
    }

    private int findFreeSlotIndex() {
        for (int i = 0; i < capacity; i++) {
            if (!slotBusy[i]) {
                return i;
            }
        }
        // Should never happen: the semaphore guarantees a free slot exists.
        throw new IllegalStateException("No free slot found in " + resourceName
                + " despite semaphore permit granted.");
    }
}