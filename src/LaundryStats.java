import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Thread-safe collector for all simulation statistics.
 *
 * Uses AtomicInteger/AtomicLong for lock-free counters, and a
 * ReentrantLock only for the one piece of logic that must not run
 * twice concurrently (the "owner called in" bonus event).
 */
public class LaundryStats {

    private final AtomicInteger totalCustomersServed = new AtomicInteger(0);
    private final AtomicLong totalTimeAccumulatedMs = new AtomicLong(0);

    private final AtomicInteger maxWashersInUse = new AtomicInteger(0);
    private final AtomicInteger maxDryersInUse = new AtomicInteger(0);

    private final AtomicInteger paymentQueueWaiting = new AtomicInteger(0);
    private final AtomicInteger peakPaymentQueue = new AtomicInteger(0);

    private final ReentrantLock ownerCallLock = new ReentrantLock();
    private boolean ownerCalled = false;

    public void recordCustomerServed(long totalTimeMs) {
        totalCustomersServed.incrementAndGet();
        totalTimeAccumulatedMs.addAndGet(totalTimeMs);
    }

    public void reportWashersInUse(int currentInUse) {
        updateMax(currentInUse, maxWashersInUse);
    }

    public void reportDryersInUse(int currentInUse) {
        updateMax(currentInUse, maxDryersInUse);
    }

    public int enterPaymentQueue() {
        int waiting = paymentQueueWaiting.incrementAndGet();
        updateMax(waiting, peakPaymentQueue);
        return waiting;
    }

    public void leavePaymentQueue() {
        paymentQueueWaiting.decrementAndGet();
    }

    public int getPaymentQueueWaiting() {
        return paymentQueueWaiting.get();
    }

    /**
     * Runs the given action exactly once, the first time the payment
     * queue reaches the congestion threshold. Returns true if this call
     * is the one that triggered it.
     */
    public boolean tryCallOwnerOnce(Runnable onFirstCall) {
        if (ownerCalled) {
            return false;
        }
        ownerCallLock.lock();
        try {
            if (!ownerCalled) {
                ownerCalled = true;
                onFirstCall.run();
                return true;
            }
            return false;
        } finally {
            ownerCallLock.unlock();
        }
    }

    public boolean wasOwnerCalled() {
        return ownerCalled;
    }

    public int getTotalCustomersServed() {
        return totalCustomersServed.get();
    }

    public double getAverageTimeMs() {
        int served = totalCustomersServed.get();
        return served == 0 ? 0 : (double) totalTimeAccumulatedMs.get() / served;
    }

    public int getMaxWashersInUse() {
        return maxWashersInUse.get();
    }

    public int getMaxDryersInUse() {
        return maxDryersInUse.get();
    }

    public int getPeakPaymentQueue() {
        return peakPaymentQueue.get();
    }

    // Atomically raises 'max' to 'candidate' only if candidate is higher.
    private static void updateMax(int candidate, AtomicInteger max) {
        int prev;
        do {
            prev = max.get();
            if (candidate <= prev) {
                return;
            }
        } while (!max.compareAndSet(prev, candidate));
    }
}
