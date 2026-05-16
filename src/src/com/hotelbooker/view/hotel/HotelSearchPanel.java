package com.hotelbooker.view.hotel;

import com.hotelbooker.HotelBookerApp;
import com.hotelbooker.model.Hotel;
import static com.hotelbooker.view.theme.Theme.*;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.BasicStroke;
import java.util.Calendar;
import java.util.List;
import java.util.stream.Collectors;

public class HotelSearchPanel extends JPanel {

    private final HotelBookerApp app;

    private JTextField destField;
    private CalendarDatePicker checkInPicker, checkOutPicker;
    private JComboBox<String> guestsBox;

    private HotelFilterPanel filterPanel;
    private boolean showFilters = false;

    private JPanel resultsGrid;

    public HotelSearchPanel(HotelBookerApp app) {
        this.app = app;
        setLayout(new BorderLayout());
        setBackground(C_BG);

        JScrollPane scroll = new JScrollPane(buildBody());
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        add(scroll, BorderLayout.CENTER);
    }

    private JPanel buildBody() {
        JPanel body = new JPanel();
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setBackground(C_BG);
        body.add(buildHero());

        JPanel resultsWrapper = new JPanel(new BorderLayout());
        resultsWrapper.setBackground(C_BG);
        resultsWrapper.setBorder(new EmptyBorder(20, 30, 30, 30));

        resultsGrid = new JPanel(new GridLayout(0, 3, 16, 16));
        resultsGrid.setBackground(C_BG);
        resultsWrapper.add(resultsGrid, BorderLayout.CENTER);
        body.add(resultsWrapper);
        return body;
    }

    private JPanel buildHero() {
        JPanel hero = new JPanel(new BorderLayout());
        hero.setBackground(C_BLUE);
        hero.setBorder(new EmptyBorder(30, 30, 30, 30));

        JPanel titles = new JPanel();
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));
        titles.setOpaque(false);
        JLabel h1 = new JLabel("Find Your Perfect Stay");
        h1.setFont(new Font("SansSerif", Font.BOLD, 28));
        h1.setForeground(C_WHITE);
        JLabel sub = new JLabel("Search from thousands of hotels worldwide");
        sub.setFont(new Font("SansSerif", Font.PLAIN, 15));
        sub.setForeground(new Color(191, 219, 254));
        titles.add(h1);
        titles.add(Box.createVerticalStrut(4));
        titles.add(sub);
        hero.add(titles, BorderLayout.NORTH);

        JPanel card = new JPanel(new BorderLayout(0, 14));
        card.setBackground(C_WHITE);
        card.setBorder(new CompoundBorder(
                new LineBorder(C_GRAY_200, 1, true),
                new EmptyBorder(20, 20, 20, 20)));
        card.add(buildFieldRow(), BorderLayout.CENTER);
        card.add(buildButtonRow(), BorderLayout.SOUTH);

        filterPanel = new HotelFilterPanel(this::refresh);
        filterPanel.setVisible(false);

        JPanel cardWrapper = new JPanel(new BorderLayout(0, 6));
        cardWrapper.setOpaque(false);
        cardWrapper.add(card, BorderLayout.CENTER);
        cardWrapper.add(filterPanel, BorderLayout.SOUTH);

        hero.setMaximumSize(new Dimension(Integer.MAX_VALUE, 380));
        hero.add(Box.createVerticalStrut(16), BorderLayout.CENTER);
        hero.add(cardWrapper, BorderLayout.SOUTH);
        return hero;
    }

    private JPanel buildFieldRow() {
        JPanel fields = new JPanel(new GridLayout(1, 4, 12, 0));
        fields.setOpaque(false);

        destField = new JTextField() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.dispose();
                super.paintComponent(g);
            }

            @Override
            protected void paintBorder(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(isFocusOwner() ? C_BLUE : C_GRAY_200);
                g2.setStroke(new BasicStroke(isFocusOwner() ? 2f : 1.5f));
                g2.drawRoundRect(1, 1, getWidth() - 2, getHeight() - 2, 8, 8);
                g2.dispose();
            }
        };
        destField.setFont(new Font("SansSerif", Font.PLAIN, 13));
        destField.setBackground(new Color(248, 250, 252));
        destField.setForeground(C_GRAY_900);
        destField.setCaretColor(C_BLUE);
        destField.setBorder(new EmptyBorder(8, 12, 8, 12));
        destField.setOpaque(false);
        destField.getDocument().addDocumentListener(
                new javax.swing.event.DocumentListener() {
                    public void insertUpdate(javax.swing.event.DocumentEvent e) {
                        refresh();
                    }

                    public void removeUpdate(javax.swing.event.DocumentEvent e) {
                        refresh();
                    }

                    public void changedUpdate(javax.swing.event.DocumentEvent e) {
                        refresh();
                    }
                });

        checkInPicker = new CalendarDatePicker();
        checkOutPicker = new CalendarDatePicker();
        stylePickerButton(checkInPicker);
        stylePickerButton(checkOutPicker);

        Calendar tomorrow = Calendar.getInstance();
        tomorrow.add(Calendar.DAY_OF_MONTH, 1);
        checkOutPicker.setDate(tomorrow.getTime());

        guestsBox = new JComboBox<>(
                new String[] { "1 Guest", "2 Guests", "3 Guests", "4 Guests", "5+ Guests" });
        guestsBox.setSelectedIndex(1);
        guestsBox.setFont(new Font("SansSerif", Font.PLAIN, 13));
        guestsBox.setBackground(new Color(248, 250, 252));
        guestsBox.setForeground(C_GRAY_900);
        guestsBox.setBorder(new EmptyBorder(2, 6, 2, 6));
        guestsBox.setFocusable(false);
        guestsBox.setOpaque(false);
        guestsBox.addActionListener(e -> refresh());

        // Wrap guestsBox in a custom-painted panel to get the same rounded border as
        // destField
        JPanel guestsWrapper = new JPanel(new BorderLayout()) {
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
                boolean focused = guestsBox.hasFocus() || guestsBox.isPopupVisible();
                g2.setColor(focused ? C_BLUE : C_GRAY_200);
                g2.setStroke(new BasicStroke(focused ? 2f : 1.5f));
                g2.drawRoundRect(1, 1, getWidth() - 2, getHeight() - 2, 8, 8);
                g2.dispose();
            }
        };
        guestsWrapper.setOpaque(false);
        guestsWrapper.add(guestsBox, BorderLayout.CENTER);

        fields.add(localLabeled("Destination", destField));
        fields.add(localLabeled("Check-in", checkInPicker));
        fields.add(localLabeled("Check-out", checkOutPicker));
        fields.add(localLabeled("Guests", guestsWrapper));
        return fields;
    }

    private JPanel buildButtonRow() {
        JPanel btns = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        btns.setOpaque(false);

        JButton searchBtn = new JButton("Search Hotels") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                        RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                int w = getWidth(), h = getHeight();
                Color fill = getModel().isPressed() ? C_BLUE.darker()
                        : getModel().isRollover() ? C_BLUE.brighter()
                                : C_BLUE;
                g2.setColor(fill);
                g2.fillRoundRect(0, 0, w, h, 10, 10);
                g2.setColor(Color.WHITE);
                g2.setFont(getFont());
                FontMetrics fm = g2.getFontMetrics();
                int tx = (w - fm.stringWidth(getText())) / 2;
                int ty = (h - fm.getHeight()) / 2 + fm.getAscent();
                g2.drawString(getText(), tx, ty);
                g2.dispose();
            }
        };
        searchBtn.setFont(new Font("SansSerif", Font.BOLD, 15));
        searchBtn.setPreferredSize(new Dimension(880, 46));
        searchBtn.setFocusPainted(false);
        searchBtn.setBorderPainted(false);
        searchBtn.setContentAreaFilled(false);
        searchBtn.setOpaque(false);
        searchBtn.setRolloverEnabled(true);
        searchBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        searchBtn.addActionListener(e -> refresh());

        JButton filterBtn = new JButton("Filters") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                        RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                int w = getWidth(), h = getHeight();
                if (getModel().isRollover() || getModel().isPressed()) {
                    g2.setColor(new Color(239, 246, 255));
                    g2.fillRoundRect(0, 0, w, h, 10, 10);
                }
                g2.setColor(getModel().isPressed() ? C_BLUE : C_GRAY_200);
                g2.setStroke(new BasicStroke(1.5f));
                g2.drawRoundRect(1, 1, w - 2, h - 2, 10, 10);
                g2.setColor(C_GRAY_900);
                g2.setFont(getFont());
                FontMetrics fm = g2.getFontMetrics();
                int tx = (w - fm.stringWidth(getText())) / 2;
                int ty = (h - fm.getHeight()) / 2 + fm.getAscent();
                g2.drawString(getText(), tx, ty);
                g2.dispose();
            }
        };
        filterBtn.setFont(new Font("SansSerif", Font.PLAIN, 14));
        filterBtn.setPreferredSize(new Dimension(100, 46));
        filterBtn.setFocusPainted(false);
        filterBtn.setBorderPainted(false);
        filterBtn.setContentAreaFilled(false);
        filterBtn.setOpaque(false);
        filterBtn.setRolloverEnabled(true);
        filterBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        filterBtn.addActionListener(e -> {
            showFilters = !showFilters;
            filterPanel.setVisible(showFilters);
            filterBtn.setText(showFilters ? "Hide Filters" : "Filters");
        });

        btns.add(searchBtn);
        btns.add(filterBtn);
        return btns;
    }

    public void refresh() {
        String dest = destField.getText().trim().toLowerCase();
        int minP = filterPanel != null ? filterPanel.getMinPrice() : 0;
        int maxP = filterPanel != null ? filterPanel.getMaxPrice() : 1000;
        double minR = filterPanel != null ? filterPanel.getMinRating() : 0.0;

        List<Hotel> filtered = app.getHotelRepository().getHotels().stream()
                .filter(h -> dest.isEmpty()
                        || h.getLocation().toLowerCase().contains(dest))
                .filter(h -> h.getPrice() >= minP && h.getPrice() <= maxP)
                .filter(h -> h.getRating() >= minR)
                .collect(Collectors.toList());

        resultsGrid.removeAll();
        for (Hotel h : filtered)
            resultsGrid.add(HotelCard.build(h, app));

        int cols = Math.max(1, Math.min(3, filtered.size()));
        ((GridLayout) resultsGrid.getLayout()).setColumns(cols);
        resultsGrid.revalidate();
        resultsGrid.repaint();
    }

    // ── helpers ───────────────────────────────────────────────────────────────
    private static JPanel localLabeled(String labelText, JComponent field) {
        JPanel p = new JPanel(new BorderLayout(0, 4));
        p.setOpaque(false);
        JLabel l = new JLabel(labelText);
        l.setFont(new Font("SansSerif", Font.PLAIN, 12));
        l.setForeground(C_GRAY_700);
        p.add(l, BorderLayout.NORTH);
        p.add(field, BorderLayout.CENTER);
        return p;
    }

    private static void stylePickerButton(CalendarDatePicker picker) {
        picker.setPickerFont(new Font("SansSerif", Font.PLAIN, 13));
        picker.setPickerBackground(new Color(248, 250, 252));
        picker.setPickerForeground(new Color(30, 41, 59));
        picker.setPickerFocusPainted(false);
        // Only set inner padding; the trigger button now paints its own rounded border
        picker.setPickerBorder(new EmptyBorder(6, 12, 6, 12));
        picker.setPickerHorizontalAlignment(SwingConstants.LEFT);
    }
}