import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Modern Laundry Management Dashboard.
 *
 * Public method signatures remain unchanged so SlotPool, Customer,
 * and LaundrySimulation do not need modification.
 */
public class LaundryGUI extends JFrame {

    private final Map<String, ResourceCard[]> resourceCards = new HashMap<>();
    private final Map<String, JLabel> countLabels = new HashMap<>();

    private final JLabel servedValue = new JLabel("0");
    private final JLabel queueValue = new JLabel("0");
    private final JLabel elapsedValue = new JLabel("0s");
    private final JLabel activityStatus = new JLabel("SYSTEM ONLINE");

    private final JPanel activityPanel = new JPanel();
    private final long startTime = System.currentTimeMillis();

    // Dashboard colors
    private static final Color BACKGROUND = new Color(245, 247, 250);
    private static final Color SIDEBAR = new Color(25, 30, 38);
    private static final Color CARD = Color.WHITE;
    private static final Color TEXT = new Color(35, 40, 48);
    private static final Color MUTED = new Color(120, 128, 140);
    private static final Color ACCENT = new Color(55, 120, 246);
    private static final Color SUCCESS = new Color(42, 175, 105);

    // Dark-green "IN USE" colors
    private static final Color BUSY_BACKGROUND = new Color(220, 235, 225);
    private static final Color BUSY_TEXT = new Color(25, 105, 60);
    private static final Color BUSY_BORDER = new Color(45, 130, 75);

    public LaundryGUI() {
        super("Laundry Operations Center");

        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setMinimumSize(new Dimension(1100, 720));
        setLayout(new BorderLayout());

        add(buildSidebar(), BorderLayout.WEST);
        add(buildMainContent(), BorderLayout.CENTER);

        setSize(1200, 780);
        setLocationRelativeTo(null);

        Timer clock = new Timer(1000, e -> {
            long elapsed = (System.currentTimeMillis() - startTime) / 1000;
            elapsedValue.setText(elapsed + "s");
        });

        clock.start();
    }

    // ============================================================
    // SIDEBAR
    // ============================================================

    private JPanel buildSidebar() {

        JPanel sidebar = new JPanel();

        sidebar.setPreferredSize(new Dimension(220, 0));
        sidebar.setBackground(SIDEBAR);
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(new EmptyBorder(25, 18, 25, 18));

        JLabel logo = new JLabel("LAUNDRY");

        logo.setFont(
                new Font("SansSerif", Font.BOLD, 23)
        );

        logo.setForeground(Color.WHITE);
        logo.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subtitle = new JLabel("OPERATIONS CENTER");

        subtitle.setFont(
                new Font("SansSerif", Font.PLAIN, 10)
        );

        subtitle.setForeground(
                new Color(150, 160, 175)
        );

        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        sidebar.add(logo);
        sidebar.add(Box.createVerticalStrut(3));
        sidebar.add(subtitle);

        sidebar.add(Box.createVerticalStrut(45));

        sidebar.add(createMenuItem("Dashboard", true));
        sidebar.add(Box.createVerticalStrut(10));

        sidebar.add(createMenuItem("Machines", false));
        sidebar.add(Box.createVerticalStrut(10));

        sidebar.add(createMenuItem("Payment Queue", false));
        sidebar.add(Box.createVerticalStrut(10));

        sidebar.add(createMenuItem("Activity Log", false));

        sidebar.add(Box.createVerticalGlue());

        JPanel status = new JPanel(
                new BorderLayout(8, 0)
        );

        status.setOpaque(false);
        status.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel dot = new JPanel();

        dot.setPreferredSize(
                new Dimension(10, 10)
        );

        dot.setBackground(SUCCESS);

        activityStatus.setFont(
                new Font("SansSerif", Font.BOLD, 10)
        );

        activityStatus.setForeground(
                new Color(150, 220, 180)
        );

        status.add(dot, BorderLayout.WEST);
        status.add(activityStatus, BorderLayout.CENTER);

        sidebar.add(status);

        JLabel version = new JLabel(
                "Laundry Simulation v1.0"
        );

        version.setFont(
                new Font("SansSerif", Font.PLAIN, 10)
        );

        version.setForeground(
                new Color(100, 110, 125)
        );

        version.setAlignmentX(Component.LEFT_ALIGNMENT);

        sidebar.add(Box.createVerticalStrut(15));
        sidebar.add(version);

        return sidebar;
    }

    private JPanel createMenuItem(
            String text,
            boolean selected) {

        JPanel item = new JPanel(
                new BorderLayout()
        );

        item.setMaximumSize(
                new Dimension(190, 42)
        );

        item.setPreferredSize(
                new Dimension(190, 42)
        );

        item.setBackground(
                selected
                        ? new Color(45, 55, 68)
                        : SIDEBAR
        );

        item.setBorder(
                new EmptyBorder(0, 14, 0, 10)
        );

        item.setAlignmentX(
                Component.LEFT_ALIGNMENT
        );

        JLabel label = new JLabel(text);

        label.setFont(
                new Font("SansSerif", Font.BOLD, 13)
        );

        label.setForeground(
                selected
                        ? Color.WHITE
                        : new Color(155, 165, 178)
        );

        item.add(label, BorderLayout.CENTER);

        return item;
    }

    // ============================================================
    // MAIN CONTENT
    // ============================================================

    private JPanel buildMainContent() {

        JPanel main = new JPanel(
                new BorderLayout(0, 20)
        );

        main.setBackground(BACKGROUND);

        main.setBorder(
                new EmptyBorder(25, 28, 25, 28)
        );

        main.add(
                buildHeader(),
                BorderLayout.NORTH
        );

        JPanel center = new JPanel();

        center.setOpaque(false);

        center.setLayout(
                new BorderLayout(0, 20)
        );

        center.add(
                buildStatistics(),
                BorderLayout.NORTH
        );

        center.add(
                buildMachineArea(),
                BorderLayout.CENTER
        );

        main.add(
                center,
                BorderLayout.CENTER
        );

        main.add(
                buildActivityPanel(),
                BorderLayout.SOUTH
        );

        return main;
    }

    private JPanel buildHeader() {

        JPanel header = new JPanel(
                new BorderLayout()
        );

        header.setOpaque(false);

        JPanel titlePanel = new JPanel();

        titlePanel.setOpaque(false);

        titlePanel.setLayout(
                new BoxLayout(
                        titlePanel,
                        BoxLayout.Y_AXIS
                )
        );

        JLabel title = new JLabel(
                "Laundry Dashboard"
        );

        title.setFont(
                new Font(
                        "SansSerif",
                        Font.BOLD,
                        27
                )
        );

        title.setForeground(TEXT);

        JLabel subtitle = new JLabel(
                "Real-time facility monitoring"
        );

        subtitle.setFont(
                new Font(
                        "SansSerif",
                        Font.PLAIN,
                        13
                )
        );

        subtitle.setForeground(MUTED);

        titlePanel.add(title);
        titlePanel.add(
                Box.createVerticalStrut(4)
        );
        titlePanel.add(subtitle);

        header.add(
                titlePanel,
                BorderLayout.WEST
        );

        JLabel live = new JLabel(
                "●  LIVE"
        );

        live.setFont(
                new Font(
                        "SansSerif",
                        Font.BOLD,
                        12
                )
        );

        live.setForeground(SUCCESS);

        header.add(
                live,
                BorderLayout.EAST
        );

        return header;
    }

    // ============================================================
    // STATISTICS
    // ============================================================

    private JPanel buildStatistics() {

        JPanel panel = new JPanel(
                new GridLayout(1, 3, 15, 0)
        );

        panel.setOpaque(false);

        panel.add(
                createStatCard(
                        "CUSTOMERS SERVED",
                        servedValue,
                        "completed"
                )
        );

        panel.add(
                createStatCard(
                        "PAYMENT QUEUE",
                        queueValue,
                        "waiting"
                )
        );

        panel.add(
                createStatCard(
                        "ELAPSED TIME",
                        elapsedValue,
                        "simulation runtime"
                )
        );

        return panel;
    }

    private JPanel createStatCard(
            String title,
            JLabel value,
            String description) {

        JPanel card = new JPanel(
                new BorderLayout(10, 5)
        );

        card.setBackground(CARD);

        card.setBorder(
                new EmptyBorder(
                        18,
                        20,
                        18,
                        20
                )
        );

        JLabel titleLabel = new JLabel(title);

        titleLabel.setFont(
                new Font(
                        "SansSerif",
                        Font.BOLD,
                        10
                )
        );

        titleLabel.setForeground(MUTED);

        value.setFont(
                new Font(
                        "SansSerif",
                        Font.BOLD,
                        28
                )
        );

        value.setForeground(TEXT);

        JLabel descriptionLabel =
                new JLabel(description);

        descriptionLabel.setFont(
                new Font(
                        "SansSerif",
                        Font.PLAIN,
                        11
                )
        );

        descriptionLabel.setForeground(MUTED);

        JPanel content = new JPanel();

        content.setOpaque(false);

        content.setLayout(
                new BoxLayout(
                        content,
                        BoxLayout.Y_AXIS
                )
        );

        content.add(titleLabel);

        content.add(
                Box.createVerticalStrut(7)
        );

        content.add(value);

        content.add(
                Box.createVerticalStrut(2)
        );

        content.add(descriptionLabel);

        card.add(
                content,
                BorderLayout.CENTER
        );

        return card;
    }

    // ============================================================
    // MACHINE AREA
    // ============================================================

    private JPanel buildMachineArea() {

        JPanel wrapper = new JPanel(
                new BorderLayout(0, 12)
        );

        wrapper.setOpaque(false);

        JPanel title = new JPanel(
                new BorderLayout()
        );

        title.setOpaque(false);

        JLabel heading = new JLabel(
                "Machine Status"
        );

        heading.setFont(
                new Font(
                        "SansSerif",
                        Font.BOLD,
                        18
                )
        );

        heading.setForeground(TEXT);

        JLabel legend = new JLabel(
                "● Available    ● In use"
        );

        legend.setFont(
                new Font(
                        "SansSerif",
                        Font.PLAIN,
                        11
                )
        );

        legend.setForeground(MUTED);

        title.add(
                heading,
                BorderLayout.WEST
        );

        title.add(
                legend,
                BorderLayout.EAST
        );

        wrapper.add(
                title,
                BorderLayout.NORTH
        );

        JPanel machines = new JPanel();

        machines.setOpaque(false);

        machines.setLayout(
                new BoxLayout(
                        machines,
                        BoxLayout.Y_AXIS
                )
        );

        machines.add(
                createMachineSection(
                        "WASHERS",
                        "Washer",
                        Config.NUM_WASHERS
                )
        );

        machines.add(
                Box.createVerticalStrut(12)
        );

        machines.add(
                createMachineSection(
                        "DRYERS",
                        "Dryer",
                        Config.NUM_DRYERS
                )
        );

        machines.add(
                Box.createVerticalStrut(12)
        );

        machines.add(
                createMachineSection(
                        "PAYMENT KIOSKS",
                        "Kiosk",
                        Config.NUM_KIOSKS
                )
        );

        wrapper.add(
                machines,
                BorderLayout.CENTER
        );

        return wrapper;
    }

    private JPanel createMachineSection(
            String title,
            String resourceName,
            int capacity) {

        JPanel section = new JPanel(
                new BorderLayout(0, 7)
        );

        section.setBackground(CARD);

        section.setBorder(
                new EmptyBorder(
                        12,
                        15,
                        12,
                        15
                )
        );

        JPanel heading = new JPanel(
                new BorderLayout()
        );

        heading.setOpaque(false);

        JLabel titleLabel = new JLabel(title);

        titleLabel.setFont(
                new Font(
                        "SansSerif",
                        Font.BOLD,
                        11
                )
        );

        titleLabel.setForeground(TEXT);

        JLabel count = new JLabel(
                "0 / " + capacity
        );

        count.setFont(
                new Font(
                        "SansSerif",
                        Font.BOLD,
                        11
                )
        );

        count.setForeground(MUTED);

        countLabels.put(
                resourceName,
                count
        );

        heading.add(
                titleLabel,
                BorderLayout.WEST
        );

        heading.add(
                count,
                BorderLayout.EAST
        );

        section.add(
                heading,
                BorderLayout.NORTH
        );

        JPanel machines = new JPanel(
                new GridLayout(
                        1,
                        capacity,
                        10,
                        0
                )
        );

        machines.setOpaque(false);

        ResourceCard[] cards =
                new ResourceCard[capacity];

        for (int i = 0; i < capacity; i++) {

            ResourceCard card =
                    new ResourceCard(
                            resourceName,
                            i + 1
                    );

            cards[i] = card;

            machines.add(card);
        }

        resourceCards.put(
                resourceName,
                cards
        );

        section.add(
                machines,
                BorderLayout.CENTER
        );

        return section;
    }

    // ============================================================
    // ACTIVITY PANEL
    // ============================================================

    private JPanel buildActivityPanel() {

        JPanel outer = new JPanel(
                new BorderLayout(0, 8)
        );

        outer.setOpaque(false);

        JLabel title = new JLabel(
                "Recent Activity"
        );

        title.setFont(
                new Font(
                        "SansSerif",
                        Font.BOLD,
                        16
                )
        );

        title.setForeground(TEXT);

        outer.add(
                title,
                BorderLayout.NORTH
        );

        activityPanel.setBackground(CARD);

        activityPanel.setLayout(
                new BoxLayout(
                        activityPanel,
                        BoxLayout.Y_AXIS
                )
        );

        activityPanel.setBorder(
                new EmptyBorder(
                        8,
                        15,
                        8,
                        15
                )
        );

        JScrollPane scroll =
                new JScrollPane(activityPanel);

        scroll.setBorder(null);

        scroll.setPreferredSize(
                new Dimension(0, 115)
        );

        outer.add(
                scroll,
                BorderLayout.CENTER
        );

        return outer;
    }

    // ============================================================
    // PUBLIC METHODS USED BY OTHER CLASSES
    // ============================================================

    public void setSlotBusy(
            String resourceName,
            int index,
            boolean busy) {

        SwingUtilities.invokeLater(() -> {

            ResourceCard[] cards =
                    resourceCards.get(resourceName);

            if (cards == null
                    || index < 0
                    || index >= cards.length) {

                return;
            }

            cards[index].setBusy(busy);
        });
    }

    public void updateResourceCount(
            String resourceName,
            int inUse,
            int capacity) {

        SwingUtilities.invokeLater(() -> {

            JLabel label =
                    countLabels.get(resourceName);

            if (label != null) {

                label.setText(
                        inUse + " / " + capacity
                );
            }
        });
    }

    public void updateServedCount(
            int served) {

        SwingUtilities.invokeLater(() ->
                servedValue.setText(
                        String.valueOf(served)
                )
        );
    }

    public void updateQueueWaiting(
            int waiting) {

        SwingUtilities.invokeLater(() ->
                queueValue.setText(
                        String.valueOf(waiting)
                )
        );
    }

    public void appendLog(
            String line) {

        SwingUtilities.invokeLater(() -> {

            JLabel event =
                    new JLabel(
                            "  " + line
                    );

            event.setFont(
                    new Font(
                            "SansSerif",
                            Font.PLAIN,
                            11
                    )
            );

            event.setForeground(
                    new Color(80, 88, 98)
            );

            event.setBorder(
                    new EmptyBorder(
                            4,
                            0,
                            4,
                            0
                    )
            );

            activityPanel.add(
                    event,
                    0
            );

            while (
                    activityPanel.getComponentCount()
                            > 8
            ) {

                activityPanel.remove(
                        activityPanel.getComponentCount() - 1
                );
            }

            activityPanel.revalidate();
            activityPanel.repaint();
        });
    }

    // ============================================================
    // RESOURCE CARD
    // ============================================================

    private static class ResourceCard
            extends JPanel {

        private final String resourceName;
        private final int number;

        private boolean busy = false;

        private final JLabel statusLabel;

        ResourceCard(
                String resourceName,
                int number) {

            this.resourceName = resourceName;
            this.number = number;

            setLayout(
                    new BorderLayout(
                            8,
                            5
                    )
            );

            setPreferredSize(
                    new Dimension(
                            130,
                            70
                    )
            );

            setBackground(
                    new Color(
                            248,
                            249,
                            251
                    )
            );

            setBorder(
                    BorderFactory.createLineBorder(
                            new Color(
                                    225,
                                    228,
                                    233
                            )
                    )
            );

            JLabel name =
                    new JLabel(
                            resourceName.substring(
                                    0,
                                    1
                            ).toUpperCase()
                                    + resourceName.substring(
                                    1
                            )
                                    + " #"
                                    + number
                    );

            name.setFont(
                    new Font(
                            "SansSerif",
                            Font.BOLD,
                            12
                    )
            );

            name.setForeground(
                    TEXT
            );

            statusLabel =
                    new JLabel(
                            "AVAILABLE"
                    );

            statusLabel.setFont(
                    new Font(
                            "SansSerif",
                            Font.BOLD,
                            9
                    )
            );

            statusLabel.setForeground(
                    SUCCESS
            );

            JPanel content =
                    new JPanel();

            content.setOpaque(false);

            content.setBorder(
                    new EmptyBorder(
                            10,
                            10,
                            10,
                            10
                    )
            );

            content.setLayout(
                    new BoxLayout(
                            content,
                            BoxLayout.Y_AXIS
                    )
            );

            content.add(name);

            content.add(
                    Box.createVerticalStrut(5)
            );

            content.add(statusLabel);

            add(
                    content,
                    BorderLayout.CENTER
            );
        }

        void setBusy(boolean busy) {

            this.busy = busy;

            if (busy) {

                // DARK GREEN IN-USE STATE
                setBackground(
                        BUSY_BACKGROUND
                );

                statusLabel.setText(
                        "IN USE"
                );

                statusLabel.setForeground(
                        BUSY_TEXT
                );

                setBorder(
                        BorderFactory.createLineBorder(
                                BUSY_BORDER
                        )
                );

            } else {

                // AVAILABLE STATE
                setBackground(
                        new Color(
                                248,
                                249,
                                251
                        )
                );

                statusLabel.setText(
                        "AVAILABLE"
                );

                statusLabel.setForeground(
                        SUCCESS
                );

                setBorder(
                        BorderFactory.createLineBorder(
                                new Color(
                                        225,
                                        228,
                                        233
                                )
                        )
                );
            }

            repaint();
        }
    }
}