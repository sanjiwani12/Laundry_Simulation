import java.util.concurrent.ThreadLocalRandom;

/**
 * Represents one customer as an independent thread of execution.
 * Each customer moves through 3 stages in order: wash -> dry -> pay.
 *
 * Concurrency concepts demonstrated here:
 *  - Blocking acquire/release on shared SlotPools (mutual exclusion)
 *  - Retry loops for simulated equipment failure (washer, kiosk)
 *  - Thread-safe reporting into LaundryStats (atomic counters)
 */
public class Customer implements Runnable {

    private final int id;
    private final String name;

    private final SlotPool washerPool;
    private final SlotPool dryerPool;
    private final SlotPool kioskPool;
    private final LaundryStats stats;
    private final boolean congestedMode;

    private long customerStart;

    public Customer(int id, SlotPool washerPool, SlotPool dryerPool, SlotPool kioskPool,
                     LaundryStats stats, boolean congestedMode) {
        this.id = id;
        this.name = "Customer-" + id;
        this.washerPool = washerPool;
        this.dryerPool = dryerPool;
        this.kioskPool = kioskPool;
        this.stats = stats;
        this.congestedMode = congestedMode;
    }

    @Override
    public void run() {
        customerStart = System.currentTimeMillis();
        Logger.log(name, "arrived at the laundry facility.");

        try {
            doWashing();
            doDrying();
            doPayment();

            long totalTime = System.currentTimeMillis() - customerStart;
            stats.recordCustomerServed(totalTime);
            Logger.log(name, "departed. Total time in facility: " + totalTime + " ms.");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            Logger.log(name, "was interrupted and left without finishing.");
        }
    }

    // ---- Washing stage (5% mid-cycle failure -> retry) ----
    private void doWashing() throws InterruptedException {
        boolean washDone = false;
        while (!washDone) {
            Logger.log(name, "waiting for a washing machine...");
            int slot = washerPool.acquireSlot();
            stats.reportWashersInUse(washerPool.getInUse());
            Logger.log(name, "started washing on Washer #" + (slot + 1)
                    + ". Washers in use: " + washerPool.getInUse() + "/" + washerPool.getCapacity());

            int washTime = randomBetween(Config.WASH_MIN_MS, Config.WASH_MAX_MS);
            try {
                Thread.sleep(washTime / 2);

                if (ThreadLocalRandom.current().nextDouble() < Config.WASHER_FAILURE_CHANCE) {
                    Logger.log(name, "!! Washer #" + (slot + 1) + " FAILED mid-cycle. Will wait and retry.");
                    washDone = false;
                } else {
                    Thread.sleep(washTime - (washTime / 2));
                    Logger.log(name, "finished washing on Washer #" + (slot + 1) + ".");
                    washDone = true;
                }
            } finally {
                washerPool.releaseSlot(slot);
            }

            if (!washDone) {
                Thread.sleep(randomBetween(500, 1500)); // brief pause before retrying
            }
        }
    }

    // ---- Drying stage ----
    private void doDrying() throws InterruptedException {
        Logger.log(name, "waiting for a dryer...");
        int slot = dryerPool.acquireSlot();
        stats.reportDryersInUse(dryerPool.getInUse());
        Logger.log(name, "started drying on Dryer #" + (slot + 1)
                + ". Dryers in use: " + dryerPool.getInUse() + "/" + dryerPool.getCapacity());

        try {
            int dryTime = randomBetween(Config.DRY_MIN_MS, Config.DRY_MAX_MS);
            Thread.sleep(dryTime);
            Logger.log(name, "finished drying on Dryer #" + (slot + 1) + ".");
        } finally {
            dryerPool.releaseSlot(slot);
        }
    }

    // ---- Payment stage (5% failure -> 2s retry; feeds bonus congestion tracking) ----
    private void doPayment() throws InterruptedException {
        boolean paid = false;

        int waiting = stats.enterPaymentQueue();
        maybeCallOwner(waiting);

        while (!paid) {
            Logger.log(name, "waiting for a payment kiosk...");
            int slot = kioskPool.acquireSlot();
            Logger.log(name, "started payment processing at Kiosk #" + (slot + 1) + ".");

            try {
                int payTime = randomBetween(Config.PAY_MIN_MS, Config.PAY_MAX_MS);
                Thread.sleep(payTime);

                if (!congestedMode && ThreadLocalRandom.current().nextDouble() < Config.KIOSK_FAILURE_CHANCE) {
                    Logger.log(name, "!! Kiosk #" + (slot + 1) + " FAILED. Retrying in "
                            + Config.KIOSK_RETRY_WAIT_MS + " ms.");
                    paid = false;
                } else {
                    Logger.log(name, "payment successful at Kiosk #" + (slot + 1) + ".");
                    paid = true;
                }
            } finally {
                kioskPool.releaseSlot(slot);
            }

            if (!paid) {
                Thread.sleep(Config.KIOSK_RETRY_WAIT_MS);
            }
        }

        stats.leavePaymentQueue();
    }

    // Bonus: once enough customers are stuck waiting to pay, call the owner in
    // to restore the (simulated-broken) kiosks.
    private void maybeCallOwner(int waiting) {
        if (!congestedMode || waiting < Config.CONGESTION_OWNER_CALL_THRESHOLD) {
            return;
        }
        stats.tryCallOwnerOnce(() -> {
            Logger.log("SYSTEM", "*** " + waiting + " customers stuck at payment queue. OWNER CALLED IN! ***");
            Logger.log("SYSTEM", "*** Owner restores both payment kiosks to working order. ***");
            kioskPool.addPermits(Config.NUM_KIOSKS);
        });
    }

    private static int randomBetween(int minInclusive, int maxInclusive) {
        return ThreadLocalRandom.current().nextInt(minInclusive, maxInclusive + 1);
    }
}
