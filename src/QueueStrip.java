import javax.swing.*;
import java.awt.*;

/**
 * A horizontal strip of PersonIcons representing how many customers are
 * currently waiting in the payment queue. Caps the number of icons drawn
 * for performance/readability and shows "+N more" beyond that cap.
 */
public class QueueStrip extends JPanel {

    private static final int MAX_ICONS_SHOWN = 14;
    private static final Color WAITING_COLOR = new Color(230, 150, 40);

    public QueueStrip() {
        setLayout(new FlowLayout(FlowLayout.LEFT, 4, 2));
        setOpaque(false);
        setPreferredSize(new Dimension(760, 46));
    }

    /** Safe to call from the EDT only; LaundryGUI wraps callers in invokeLater. */
    public void setWaitingCount(int count) {
        removeAll();

        int shown = Math.min(count, MAX_ICONS_SHOWN);
        for (int i = 0; i < shown; i++) {
            add(new PersonIcon(WAITING_COLOR));
        }
        if (count > MAX_ICONS_SHOWN) {
            JLabel overflow = new JLabel("+" + (count - MAX_ICONS_SHOWN) + " more");
            overflow.setFont(overflow.getFont().deriveFont(Font.ITALIC, 12f));
            add(overflow);
        }
        if (count == 0) {
            JLabel none = new JLabel("(no one waiting)");
            none.setFont(none.getFont().deriveFont(Font.ITALIC, 12f));
            none.setForeground(Color.GRAY);
            add(none);
        }

        revalidate();
        repaint();
    }
}
