import javax.swing.SwingUtilities;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Smart Laundry Facility Simulation - Main entry point.
 * CT074-3-2 Concurrent Programming
 *
 * Spawns 50 customer threads that compete for 6 washers, 4 dryers,
 * and 2 payment kiosks, and displays live status in a Swing GUI.
 *
 * How to run:
 *   javac *.java
 *   java LaundrySimulation
 *
 * To run the BONUS congested scenario (both kiosks start broken,
 * owner is called in once the payment queue backs up):
 *   java LaundrySimulation congested
 *
 * Pass "nogui" as well to skip the dashboard and run console-only:
 *   java LaundrySimulation congested nogui
 */
public class LaundrySimulation {

    public static void main(String[] args) throws InterruptedException {
        boolean congestedMode = hasArg(args, "congested");
        boolean noGui = hasArg(args, "nogui");

        LaundryGUI gui = null;
        if (!noGui) {
            gui = new LaundryGUI();
            LaundryGUI finalGui = gui;
            SwingUtilities.invokeLater(() -> finalGui.setVisible(true));
            Logger.setGui(gui);
        }

        SlotPool washerPool = new SlotPool("Washer", Config.NUM_WASHERS);
        SlotPool dryerPool = new SlotPool("Dryer", Config.NUM_DRYERS);
        // Congested mode: both kiosks start "broken" (0 available permits)
        // until the owner is called in and restores them.
        SlotPool kioskPool = new SlotPool("Kiosk", Config.NUM_KIOSKS);

        if (gui != null) {
            washerPool.attachGui(gui);
            dryerPool.attachGui(gui);
            kioskPool.attachGui(gui);
        }

        LaundryStats stats = new LaundryStats();

        if (congestedMode) {
            Logger.log("MAIN", "*** BONUS CONGESTED SCENARIO ENABLED: both kiosks are down at start of day ***");
            // Simulate both kiosks broken by draining their permits immediately.
            kioskPool.acquireSlot(); // takes 1 permit, never releases it during setup
            kioskPool.acquireSlot(); // takes the 2nd permit
            // Note: these two "held" permits represent broken machines and are
            // only returned to the pool when the owner is called in (see Customer.maybeCallOwner).
        }

        Logger.log("MAIN", "Smart Laundry Facility Simulation starting...");
        Logger.log("MAIN", Config.NUM_WASHERS + " washers, " + Config.NUM_DRYERS + " dryers, "
                + Config.NUM_KIOSKS + " kiosks, " + Config.NUM_CUSTOMERS + " customers.");

        long simulationStart = System.currentTimeMillis();
        Thread[] customerThreads = new Thread[Config.NUM_CUSTOMERS];
        LaundryGUI guiRef = gui;

        for (int i = 1; i <= Config.NUM_CUSTOMERS; i++) {
            Customer customer = new Customer(i, washerPool, dryerPool, kioskPool, stats, congestedMode);
            Thread t = new Thread(wrapWithGuiUpdate(customer, stats, guiRef), "Customer-" + i);
            customerThreads[i - 1] = t;
            t.start();

            int arrivalGap = ThreadLocalRandom.current().nextInt(Config.ARRIVAL_MIN_MS, Config.ARRIVAL_MAX_MS + 1);
            Thread.sleep(arrivalGap);
        }

        for (Thread t : customerThreads) {
            t.join();
        }

        long simulationEnd = System.currentTimeMillis();
        printFinalStats(stats, simulationStart, simulationEnd, congestedMode);
    }

    // Wraps a Customer so that after it finishes, the GUI's "served" and
    // "queue waiting" counters get refreshed immediately.
    private static Runnable wrapWithGuiUpdate(Customer customer, LaundryStats stats, LaundryGUI gui) {
        return () -> {
            customer.run();
            if (gui != null) {
                gui.updateServedCount(stats.getTotalCustomersServed());
                gui.updateQueueWaiting(stats.getPaymentQueueWaiting());
            }
        };
    }

    private static boolean hasArg(String[] args, String target) {
        for (String arg : args) {
            if (arg.equalsIgnoreCase(target)) {
                return true;
            }
        }
        return false;
    }

    private static void printFinalStats(LaundryStats stats, long start, long end, boolean congestedMode) {
        int served = stats.getTotalCustomersServed();
        double avgTimeMs = stats.getAverageTimeMs();

        Logger.log("MAIN", "=========================================");
        Logger.log("MAIN", "SIMULATION COMPLETE");
        Logger.log("MAIN", "Total simulation duration: " + (end - start) / 1000.0 + " seconds");
        Logger.log("MAIN", "Total customers served: " + served);
        Logger.log("MAIN", "Average total time per customer: "
                + String.format("%.2f", avgTimeMs / 1000.0) + " seconds");
        Logger.log("MAIN", "Max concurrent washers in use: " + stats.getMaxWashersInUse() + " / " + Config.NUM_WASHERS);
        Logger.log("MAIN", "Max concurrent dryers in use: " + stats.getMaxDryersInUse() + " / " + Config.NUM_DRYERS);
        if (congestedMode) {
            Logger.log("MAIN", "Peak payment queue length: " + stats.getPeakPaymentQueue());
            Logger.log("MAIN", "Owner was called in: " + stats.wasOwnerCalled());
        }
        Logger.log("MAIN", "=========================================");
    }
}
