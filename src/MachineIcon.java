import javax.swing.Timer;
import java.awt.*;

/**
 * Draws a stylised washing machine or dryer: a rounded body, a circular
 * door/drum, and a status LED. While busy, three dots orbit inside the
 * drum to simulate spinning clothes, driven by a Swing Timer (which
 * always fires on the Event Dispatch Thread, so this stays thread-safe).
 */
public class MachineIcon extends ResourceIcon {

    private final String typeLabel; // "W" for washer, "D" for dryer
    private double drumAngle = 0;
    private final Timer spinTimer;

    public MachineIcon(int number, String typeLabel) {
        super(number);
        this.typeLabel = typeLabel;
        setPreferredSize(new Dimension(88, 104));

        spinTimer = new Timer(80, e -> {
            drumAngle = (drumAngle + 18) % 360;
            repaint();
        });
    }

    @Override
    protected void onBusyChanged() {
        if (busy) {
            spinTimer.start();
        } else {
            spinTimer.stop();
            drumAngle = 0;
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();

        // Machine body (steel-grey rounded box)
        g2.setColor(new Color(226, 229, 233));
        g2.fillRoundRect(4, 4, w - 8, h - 8, 16, 16);
        g2.setColor(new Color(160, 165, 170));
        g2.drawRoundRect(4, 4, w - 8, h - 8, 16, 16);

        // Status LED (top right)
        g2.setColor(busy ? new Color(214, 48, 49) : new Color(39, 174, 96));
        g2.fillOval(w - 20, 10, 10, 10);
        g2.setColor(Color.DARK_GRAY);
        g2.drawOval(w - 20, 10, 10, 10);

        // Door / drum
        int doorSize = Math.min(w, h) - 42;
        int doorX = (w - doorSize) / 2;
        int doorY = 26;

        g2.setColor(new Color(72, 82, 97));
        g2.fillOval(doorX, doorY, doorSize, doorSize);

        g2.setColor(busy ? new Color(255, 159, 67) : new Color(133, 205, 255));
        g2.fillOval(doorX + 6, doorY + 6, doorSize - 12, doorSize - 12);

        // "Clothes" orbiting inside the drum while busy
        g2.setColor(Color.WHITE);
        int cx = doorX + doorSize / 2;
        int cy = doorY + doorSize / 2;
        int r = (doorSize - 12) / 2 - 6;
        int dots = busy ? 3 : 1;
        for (int i = 0; i < dots; i++) {
            double angle = Math.toRadians(drumAngle + i * 120);
            int dotX = (int) (cx + r * Math.cos(angle)) - 5;
            int dotY = (int) (cy + r * Math.sin(angle)) - 5;
            g2.fillOval(dotX, dotY, 10, 10);
        }

        g2.setColor(new Color(210, 215, 220));
        g2.drawOval(doorX, doorY, doorSize, doorSize);

        // Label ("W1", "D3", etc.)
        g2.setColor(Color.DARK_GRAY);
        g2.setFont(getFont().deriveFont(Font.BOLD, 13f));
        String label = typeLabel + number;
        FontMetrics fm = g2.getFontMetrics();
        int textWidth = fm.stringWidth(label);
        g2.drawString(label, (w - textWidth) / 2, h - 10);

        g2.dispose();
    }
}
