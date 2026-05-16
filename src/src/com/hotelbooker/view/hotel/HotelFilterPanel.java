package com.hotelbooker.view.hotel;

import static com.hotelbooker.view.theme.Theme.*;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.BasicStroke;

/**
 * The collapsible filter panel shown below the search bar.
 * Contains: Max Price slider, Guest Rating dropdown, Amenity checkboxes.
 *
 * The owning panel passes a Runnable (refresh callback) so this class
 * can trigger a search refresh whenever a filter value changes —
 * without needing a direct reference to HotelSearchPanel.
 *
 * Public getters expose each filter value for use in refresh():
 * getMinPrice() → always 0
 * getMaxPrice() → current slider value
 * getMinRating() → current rating as double (0.0 / 3.0 / 3.5 / 4.0 / 4.5 / 4.8)
 */
public class HotelFilterPanel extends JPanel {

    // ── filter controls (package-accessible via getters) ─────────────────────
    private final JSlider maxPriceSlider;
    private final JSlider minPriceSlider; // fixed at 0; kept for refresh() parity
    private final JComboBox<String> ratingBox;
    private final JComboBox<String> hotelTypeBox;
    private final JCheckBox cbWifi, cbPool, cbParking, cbGym, cbSpa, cbBreakfast;

    public HotelFilterPanel(Runnable onFilterChanged) {

        setLayout(new BorderLayout(0, 14));
        setBackground(C_WHITE);
        setBorder(new CompoundBorder(
                new LineBorder(C_GRAY_200, 1, true),
                new EmptyBorder(18, 24, 18, 24)));

        // ── title row ─────────────────────────────────────────────────────────
        JLabel title = new JLabel("Filter Results");
        title.setFont(new Font("SansSerif", Font.BOLD, 14));
        title.setForeground(C_GRAY_900);

        JButton clearBtn = new JButton("Clear all") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                        RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                g2.setColor(getModel().isRollover() ? C_BLUE : C_GRAY_600);
                g2.setFont(getFont());
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(getText(), 0, fm.getAscent());
                g2.dispose();
            }
        };
        clearBtn.setFont(new Font("SansSerif", Font.PLAIN, 12));
        clearBtn.setPreferredSize(new Dimension(55, 16));
        clearBtn.setFocusPainted(false);
        clearBtn.setBorderPainted(false);
        clearBtn.setContentAreaFilled(false);
        clearBtn.setRolloverEnabled(true);
        clearBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JPanel titleRow = new JPanel(new BorderLayout());
        titleRow.setOpaque(false);
        titleRow.add(title, BorderLayout.WEST);
        titleRow.add(clearBtn, BorderLayout.EAST);
        add(titleRow, BorderLayout.NORTH);

        // ── 3-column layout ───────────────────────────────────────────────────
        JPanel cols = new JPanel(new GridLayout(1, 3, 28, 0));
        cols.setOpaque(false);

        // ── COLUMN 1: Price ───────────────────────────────────────────────────
        minPriceSlider = new JSlider(0, 1000, 0); // fixed at 0, not shown
        maxPriceSlider = new JSlider(0, 1000, 1000);
        styleSlider(maxPriceSlider);

        JLabel priceValLbl = new JLabel("Up to  ₱1000");
        priceValLbl.setFont(new Font("SansSerif", Font.BOLD, 13));
        priceValLbl.setForeground(C_BLUE);

        maxPriceSlider.addChangeListener(e -> {
            priceValLbl.setText("Up to  ₱" + maxPriceSlider.getValue());
            onFilterChanged.run();
        });

        JPanel priceCol = makeColumn("💰  Max Price per Night");
        priceCol.add(maxPriceSlider);
        priceCol.add(Box.createVerticalStrut(4));
        priceCol.add(priceValLbl);

        // ── COLUMN 2: Rating ──────────────────────────────────────────────────
        ratingBox = new JComboBox<>(new String[] {
                "Any Rating",
                "3.0+  ★★★",
                "3.5+  ★★★½",
                "4.0+  ★★★★",
                "4.5+  ★★★★½",
                "4.8+  ★★★★★"
        });
        ratingBox.addActionListener(e -> onFilterChanged.run());

        JPanel ratingCol = makeColumn("⭐  Guest Rating");
        ratingCol.add(styleComboWrapped(ratingBox));

        // ── COLUMN 3: Amenities ───────────────────────────────────────────────
        cbWifi = makeCheckBox("📶  Free WiFi", onFilterChanged);
        cbPool = makeCheckBox("🏊  Swimming Pool", onFilterChanged);
        cbParking = makeCheckBox("🅿️  Free Parking", onFilterChanged);
        cbGym = makeCheckBox("🏋️  Fitness Center", onFilterChanged);
        cbSpa = makeCheckBox("💆  Spa & Wellness", onFilterChanged);
        cbBreakfast = makeCheckBox("🍳  Breakfast Included", onFilterChanged);

        JPanel cbGrid = new JPanel(new GridLayout(3, 2, 2, 2));
        cbGrid.setOpaque(false);
        cbGrid.setAlignmentX(LEFT_ALIGNMENT);
        cbGrid.add(cbWifi);
        cbGrid.add(cbPool);
        cbGrid.add(cbParking);
        cbGrid.add(cbGym);
        cbGrid.add(cbSpa);
        cbGrid.add(cbBreakfast);

        JPanel amenCol = makeColumn("✨  Amenities");
        amenCol.add(cbGrid);

        // ── also init hotelTypeBox (declared for future use, not wired to filter) ──
        hotelTypeBox = new JComboBox<>(new String[] {
                "All Types", "Resort", "Boutique Hotel",
                "Business Hotel", "Budget / Hostel", "Serviced Apartment" });
        styleCombo(hotelTypeBox);

        cols.add(priceCol);
        cols.add(ratingCol);
        cols.add(amenCol);
        add(cols, BorderLayout.CENTER);

        // ── clear all ─────────────────────────────────────────────────────────
        clearBtn.addActionListener(e -> {
            maxPriceSlider.setValue(1000);
            ratingBox.setSelectedIndex(0);
            cbWifi.setSelected(false);
            cbPool.setSelected(false);
            cbParking.setSelected(false);
            cbGym.setSelected(false);
            cbSpa.setSelected(false);
            cbBreakfast.setSelected(false);
            onFilterChanged.run();
        });
    }

    // ── public getters for refresh() in HotelSearchPanel ─────────────────────

    /** Min price — always 0 (slider fixed at 0). */
    public int getMinPrice() {
        return minPriceSlider.getValue();
    }

    /** Max price selected by the user. */
    public int getMaxPrice() {
        return maxPriceSlider.getValue();
    }

    /** Minimum rating threshold as a double (0.0 means "any"). */
    public double getMinRating() {
        return switch (ratingBox.getSelectedIndex()) {
            case 1 -> 3.0;
            case 2 -> 3.5;
            case 3 -> 4.0;
            case 4 -> 4.5;
            case 5 -> 4.8;
            default -> 0.0;
        };
    }

    // ── private helpers ───────────────────────────────────────────────────────

    /** Creates a BoxLayout(Y_AXIS) column with a bold heading label. */
    private JPanel makeColumn(String heading) {
        JPanel col = new JPanel();
        col.setLayout(new BoxLayout(col, BoxLayout.Y_AXIS));
        col.setOpaque(false);

        JLabel lbl = new JLabel(heading);
        lbl.setFont(new Font("SansSerif", Font.BOLD, 12));
        lbl.setForeground(C_GRAY_900);
        lbl.setAlignmentX(LEFT_ALIGNMENT);
        col.add(lbl);
        col.add(Box.createVerticalStrut(8));
        return col;
    }

    private static JCheckBox makeCheckBox(String text, Runnable onChange) {
        JCheckBox cb = new JCheckBox(text);
        cb.setFont(new Font("SansSerif", Font.PLAIN, 12));
        cb.setForeground(C_GRAY_900);
        cb.setOpaque(false);
        cb.setFocusPainted(false);
        cb.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        cb.addActionListener(e -> onChange.run());
        return cb;
    }

    private static JPanel styleComboWrapped(JComboBox<?> box) {
        box.setFont(new Font("SansSerif", Font.PLAIN, 13));
        box.setBackground(new Color(248, 250, 252));
        box.setForeground(new Color(30, 41, 59));
        box.setFocusable(false);
        box.setOpaque(false);
        box.setBorder(new EmptyBorder(2, 6, 2, 6));
        box.setAlignmentX(LEFT_ALIGNMENT);
        box.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));

        JPanel wrapper = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(248, 250, 252));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.dispose();
                super.paintComponent(g);
            }

            @Override
            protected void paintBorder(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                boolean open = box.hasFocus() || box.isPopupVisible();
                g2.setColor(open ? C_BLUE : C_GRAY_200);
                g2.setStroke(new BasicStroke(open ? 2f : 1.5f));
                g2.drawRoundRect(1, 1, getWidth() - 2, getHeight() - 2, 8, 8);
                g2.dispose();
            }
        };
        wrapper.setOpaque(false);
        wrapper.setAlignmentX(LEFT_ALIGNMENT);
        wrapper.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        wrapper.add(box, BorderLayout.CENTER);
        return wrapper;
    }

    private static void styleCombo(JComboBox<?> box) {
        box.setFont(new Font("SansSerif", Font.PLAIN, 13));
        box.setBackground(new Color(248, 250, 252));
        box.setForeground(new Color(30, 41, 59));
        box.setFocusable(false);
        box.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(226, 232, 240), 1, true),
                new EmptyBorder(4, 8, 4, 8)));
    }

    private static void styleSlider(JSlider s) {
        s.setOpaque(false);
        s.setPaintTicks(false);
        s.setPaintLabels(false);
        s.setPaintTrack(true);
        s.setAlignmentX(LEFT_ALIGNMENT);
        s.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));
        s.setForeground(new Color(59, 130, 246));
    }
}