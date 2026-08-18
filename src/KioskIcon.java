import java.awt.*;

/**
 * Draws a stylised payment kiosk: a screen on a stand, with a status LED
 * and card slot. Screen colour and LED flip between busy/free states.
 */
public class KioskIcon extends ResourceIcon {

    public KioskIcon(int number) {
        super(number);
        setPreferredSize(new Dimension(88, 104));
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();

        // Stand / base
        g2.setColor(new Color(190, 195, 200));
        g2.fillRoundRect(w / 2 - 6, h - 32, 12, 20, 4, 4);
        g2.fillRoundRect(w / 2 - 22, h - 16, 44, 8, 4, 4);

        // Kiosk body / bezel
        g2.setColor(new Color(70, 78, 90));
        g2.fillRoundRect(8, 8, w - 16, h - 48, 12, 12);

        // Screen
        Color screenColor = busy ? new Color(255, 200, 120) : new Color(150, 220, 255);
        g2.setColor(screenColor);
        g2.fillRoundRect(15, 15, w - 30, h - 62, 8, 8);

        // A little "processing / receipt" glyph on screen when busy
        if (busy) {
            g2.setColor(new Color(255, 255, 255, 180));
            g2.fillRoundRect(w / 2 - 10, h / 2 - 16, 20, 24, 3, 3);
        }

        // Status LED
        g2.setColor(busy ? new Color(214, 48, 49) : new Color(39, 174, 96));
        g2.fillOval(w - 24, 14, 9, 9);
        g2.setColor(Color.DARK_GRAY);
        g2.drawOval(w - 24, 14, 9, 9);

        // Card slot
        g2.setColor(new Color(30, 30, 30));
        g2.fillRoundRect(w / 2 - 10, h - 46, 20, 5, 2, 2);

        // Label ("K1", "K2")
        g2.setColor(Color.DARK_GRAY);
        g2.setFont(getFont().deriveFont(Font.BOLD, 13f));
        String label = "K" + number;
        FontMetrics fm = g2.getFontMetrics();
        int textWidth = fm.stringWidth(label);
        g2.drawString(label, (w - textWidth) / 2, h - 2);

        g2.dispose();
    }
}
