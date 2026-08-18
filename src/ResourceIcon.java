import javax.swing.JPanel;

/**
 * Common base for anything drawn on the dashboard that has a "busy / free"
 * state (a washer, a dryer, a kiosk). Subclasses implement paintComponent()
 * to draw their own icon, and may override onBusyChanged() to start/stop
 * an animation (e.g. a spinning drum) when the state flips.
 */
public abstract class ResourceIcon extends JPanel {

    protected final int number;
    protected boolean busy = false;

    protected ResourceIcon(int number) {
        this.number = number;
        setOpaque(false);
    }

    /** Safe to call from any thread's perspective as long as the caller
     *  already hopped onto the Event Dispatch Thread (LaundryGUI does this). */
    public void setBusy(boolean busy) {
        this.busy = busy;
        onBusyChanged();
        repaint();
    }

    protected void onBusyChanged() {
        // Optional hook for subclasses (e.g. start/stop an animation timer).
    }
}
