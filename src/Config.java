/**
 * Central configuration for the Smart Laundry Facility Simulation.
 * Keeping all tunable numbers in one place makes it easy to adjust
 * timing to hit the ~60 second target run without touching logic code.
 */
public class Config {

    // ---------- Facility size ----------
    public static final int NUM_WASHERS = 6;
    public static final int NUM_DRYERS = 4;
    public static final int NUM_KIOSKS = 2;
    public static final int NUM_CUSTOMERS = 50;

    // ---------- Timing (all in milliseconds) ----------
    public static final int ARRIVAL_MIN_MS = 0;
    public static final int ARRIVAL_MAX_MS = 3000;

    public static final int WASH_MIN_MS = 4000;
    public static final int WASH_MAX_MS = 6000;

    public static final int DRY_MIN_MS = 3000;
    public static final int DRY_MAX_MS = 5000;

    public static final int PAY_MIN_MS = 1000;
    public static final int PAY_MAX_MS = 2000;

    // ---------- Failure simulation ----------
    public static final double WASHER_FAILURE_CHANCE = 0.05;
    public static final double KIOSK_FAILURE_CHANCE = 0.05;
    public static final int KIOSK_RETRY_WAIT_MS = 2000;

    // ---------- Bonus: congestion scenario ----------
    public static final int CONGESTION_OWNER_CALL_THRESHOLD = 30;

    private Config() {
        // no instances
    }
}
