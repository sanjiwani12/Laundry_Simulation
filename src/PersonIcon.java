import javax.swing.JPanel;
import java.awt.*;

/**
 * Draws a simple person silhouette (head + body). Used to represent
 * individual customers waiting in the payment queue.
 */
public class PersonIcon extends JPanel {

    private final Color color;

    public PersonIcon(Color color) {
        this.color = color;
        setPreferredSize(new Dimension(24, 38));
        setOpaque(false);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        g2.setColor(color);
        g2.fillOval(5, 0, 14, 14);                 // head
        g2.fillRoundRect(1, 15, 22, 21, 10, 10);    // body

        g2.setColor(color.darker());
        g2.drawOval(5, 0, 14, 14);
        g2.drawRoundRect(1, 15, 22, 21, 10, 10);

        g2.dispose();
    }
}
