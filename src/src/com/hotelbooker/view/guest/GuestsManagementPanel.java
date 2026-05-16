package com.hotelbooker.view.guest;

import com.hotelbooker.HotelBookerApp;
import com.hotelbooker.model.Guest;
import static com.hotelbooker.view.theme.Theme.*;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.BasicStroke;
import java.util.List;

public class GuestsManagementPanel extends JPanel {
    private HotelBookerApp app;
    private JTextField searchField;
    private JComboBox<String> statusBox;
    private JPanel cardsGrid;

    public GuestsManagementPanel(HotelBookerApp app) {
        this.app = app;
        setLayout(new BorderLayout());
        setBackground(C_BG);

        // ── Body ────────────────────────────────────────────────────────────
        JPanel body = new JPanel(new BorderLayout(0, 14));
        body.setBackground(C_BG);
        body.setBorder(new EmptyBorder(24, 24, 24, 24));

        JPanel topPanel = new JPanel();
        topPanel.setLayout(new BoxLayout(topPanel, BoxLayout.Y_AXIS));
        topPanel.setOpaque(false);

        JLabel title = new JLabel("Guest Management");
        title.setFont(new Font("SansSerif", Font.BOLD, 22));
        JLabel sub = new JLabel("Manage your hotel guests and their information");
        sub.setFont(new Font("SansSerif", Font.PLAIN, 12));
        sub.setForeground(C_GRAY_600);
        JPanel tp = new JPanel(new BorderLayout(0, 3));
        tp.setOpaque(false);
        tp.add(title, BorderLayout.NORTH);
        tp.add(sub, BorderLayout.CENTER);
        topPanel.add(tp);
        topPanel.add(Box.createVerticalStrut(20));

        List<Guest> guestList = app.getHotelRepository().getGuests();
        long vips = guestList.stream().filter(g -> "vip".equals(g.getStatus())).count();
        long active = guestList.stream().filter(g -> "active".equals(g.getStatus())).count();
        double rev = guestList.stream().mapToDouble(Guest::getTotalSpent).sum();
        JPanel statsRow = new JPanel(new GridLayout(1, 4, 12, 0));
        statsRow.setOpaque(false);
        statsRow.add(miniStatCard("Total Guests", "" + guestList.size(), C_BLUE));
        statsRow.add(miniStatCard("VIP Guests", "" + vips, C_PURPLE));
        statsRow.add(miniStatCard("Active", "" + active, C_GREEN));
        statsRow.add(miniStatCard("Total Revenue", "$" + (int) rev, C_ORANGE));
        statsRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));
        topPanel.add(statsRow);
        topPanel.add(Box.createVerticalStrut(20));

        JPanel filterBar = roundedCard();
        filterBar.setLayout(new FlowLayout(FlowLayout.LEFT, 15, 12));
        searchField = new JTextField() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.dispose();
                super.paintComponent(g);
            }

            @Override
            protected void paintBorder(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(isFocusOwner() ? C_BLUE : C_GRAY_200);
                g2.setStroke(new BasicStroke(isFocusOwner() ? 2f : 1.5f));
                g2.drawRoundRect(1, 1, getWidth() - 2, getHeight() - 2, 8, 8);
                g2.dispose();
            }
        };
        searchField.setBackground(new Color(248, 250, 252));
        searchField.setForeground(C_GRAY_900);
        searchField.setCaretColor(C_BLUE);
        searchField.setPreferredSize(new Dimension(350, 36));
        searchField.setBorder(new EmptyBorder(6, 12, 6, 12));
        searchField.putClientProperty("JTextField.placeholderText", "Search guests...");
        searchField.setOpaque(false);
        searchField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                buildCards();
            }

            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                buildCards();
            }

            public void changedUpdate(javax.swing.event.DocumentEvent e) {
                buildCards();
            }
        });
        statusBox = new JComboBox<>(new String[] { "All Status", "vip", "active", "inactive" });
        statusBox.setPreferredSize(new Dimension(150, 36));
        JLabel searchLabel = new JLabel("Search 🔍");
        searchLabel.setFont(new Font("SansSerif", Font.BOLD, 13));
        searchLabel.setForeground(C_GRAY_700);

        JPanel searchPane = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        searchPane.setOpaque(false);
        searchPane.add(searchLabel);
        searchPane.add(searchField);

        JButton exportBtn = blueButton("⬇ Export");
        exportBtn.setPreferredSize(new Dimension(120, 36));

        filterBar.add(searchPane);
        filterBar.add(labeled("Status", statusBox));
        filterBar.add(exportBtn);
        filterBar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 70));
        topPanel.add(filterBar);
        topPanel.add(Box.createVerticalStrut(20));

        body.add(topPanel, BorderLayout.NORTH);

        cardsGrid = new JPanel(new GridLayout(0, 3, 14, 14));
        cardsGrid.setBackground(C_BG);
        buildCards();

        searchField.addActionListener(e -> buildCards());
        statusBox.addActionListener(e -> buildCards());

        body.add(cardsGrid, BorderLayout.CENTER);

        JScrollPane scroll = new JScrollPane(body);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        add(scroll, BorderLayout.CENTER);
    }

    private JPanel miniStatCard(String label, String value, Color color) {
        JPanel c = roundedCard();
        c.setLayout(new BorderLayout(0, 6));
        JPanel bar = new JPanel();
        bar.setBackground(color);
        bar.setPreferredSize(new Dimension(4, 40));
        bar.setMaximumSize(new Dimension(4, Integer.MAX_VALUE));
        JPanel right = new JPanel(new BorderLayout(0, 2));
        right.setOpaque(false);
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("SansSerif", Font.PLAIN, 11));
        lbl.setForeground(C_GRAY_600);
        JLabel val = new JLabel(value);
        val.setFont(new Font("SansSerif", Font.BOLD, 20));
        right.add(lbl, BorderLayout.NORTH);
        right.add(val, BorderLayout.CENTER);
        c.add(bar, BorderLayout.WEST);
        c.add(right, BorderLayout.CENTER);
        return c;
    }

    private void buildCards() {
        String q = searchField.getText().trim().toLowerCase();
        String sf = statusBox.getSelectedIndex() == 0 ? "all" : (String) statusBox.getSelectedItem();
        cardsGrid.removeAll();
        app.getHotelRepository().getGuests().stream()
                .filter(g -> q.isEmpty() || g.getName().toLowerCase().contains(q)
                        || g.getEmail().toLowerCase().contains(q) || g.getPhone().contains(q))
                .filter(g -> "all".equals(sf) || g.getStatus().equals(sf))
                .forEach(g -> cardsGrid.add(guestCard(g)));
        cardsGrid.revalidate();
        cardsGrid.repaint();
    }

    private JPanel guestCard(Guest g) {
        JPanel c = roundedCard();
        c.setLayout(new BoxLayout(c, BoxLayout.Y_AXIS));

        JPanel topRow = new JPanel(new BorderLayout(10, 0));
        topRow.setOpaque(false);
        topRow.setAlignmentX(LEFT_ALIGNMENT);
        JLabel avatar = new JLabel(g.getName().substring(0, 1), SwingConstants.CENTER);
        avatar.setFont(new Font("SansSerif", Font.BOLD, 20));
        avatar.setOpaque(true);
        avatar.setBackground(C_BLUE_LIGHT);
        avatar.setForeground(C_BLUE);
        avatar.setPreferredSize(new Dimension(44, 44));
        JPanel namePane = new JPanel(new BorderLayout(0, 2));
        namePane.setOpaque(false);
        JLabel nameL = new JLabel(g.getName());
        nameL.setFont(new Font("SansSerif", Font.BOLD, 13));
        Color sc = "vip".equals(g.getStatus()) ? C_PURPLE : "active".equals(g.getStatus()) ? C_GREEN : C_GRAY_400;
        Color sbg = "vip".equals(g.getStatus()) ? C_PURPLE_LIGHT
                : "active".equals(g.getStatus()) ? C_GREEN_LIGHT : C_GRAY_100;
        namePane.add(nameL, BorderLayout.NORTH);
        namePane.add(pill(g.getStatus().toUpperCase(), sbg, sc), BorderLayout.CENTER);
        topRow.add(avatar, BorderLayout.WEST);
        topRow.add(namePane, BorderLayout.CENTER);
        c.add(topRow);
        c.add(Box.createVerticalStrut(10));

        for (String[] row : new String[][] {
                { "✉ ", g.getEmail() }, { "📞", g.getPhone() }, { "📅", "Joined " + g.getJoinDate() }
        }) {
            JLabel l = new JLabel(row[0] + " " + row[1]);
            l.setFont(new Font("SansSerif", Font.PLAIN, 11));
            l.setForeground(C_GRAY_600);
            l.setAlignmentX(LEFT_ALIGNMENT);
            c.add(l);
            c.add(Box.createVerticalStrut(3));
        }

        JSeparator sep = new JSeparator();
        sep.setAlignmentX(LEFT_ALIGNMENT);
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        c.add(Box.createVerticalStrut(8));
        c.add(sep);
        c.add(Box.createVerticalStrut(8));

        JPanel stats = new JPanel(new GridLayout(1, 2));
        stats.setOpaque(false);
        stats.setAlignmentX(LEFT_ALIGNMENT);
        for (String[] s : new String[][] { { "Total Bookings", "" + g.getTotalBookings() },
                { "Total Spent", "$" + (int) g.getTotalSpent() } }) {
            JPanel sp = new JPanel(new BorderLayout());
            sp.setOpaque(false);
            JLabel sl = new JLabel(s[0]);
            sl.setFont(new Font("SansSerif", Font.PLAIN, 10));
            sl.setForeground(C_GRAY_600);
            JLabel sv = new JLabel(s[1]);
            sv.setFont(new Font("SansSerif", Font.BOLD, 18));
            sp.add(sl, BorderLayout.NORTH);
            sp.add(sv, BorderLayout.CENTER);
            stats.add(sp);
        }
        c.add(stats);
        c.add(Box.createVerticalStrut(10));

        JButton viewBtn = new JButton("👁 View Details");
        viewBtn.setBackground(C_BLUE_LIGHT);
        viewBtn.setForeground(C_BLUE);
        viewBtn.setFont(new Font("SansSerif", Font.PLAIN, 12));
        viewBtn.setBorderPainted(false);
        viewBtn.setFocusPainted(false);
        viewBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        viewBtn.setAlignmentX(LEFT_ALIGNMENT);
        viewBtn.addActionListener(e -> showGuestDetails(g));
        c.add(viewBtn);
        return c;
    }

    private void showGuestDetails(Guest g) {
        JDialog dlg = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Guest Details", true);
        dlg.setSize(600, 540);
        dlg.setLocationRelativeTo(this);
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(new EmptyBorder(20, 22, 20, 22));
        panel.setBackground(C_WHITE);

        JPanel hdr = new JPanel(new BorderLayout(12, 0));
        hdr.setOpaque(false);
        hdr.setAlignmentX(LEFT_ALIGNMENT);
        JLabel av = new JLabel(g.getName().substring(0, 1), SwingConstants.CENTER);
        av.setFont(new Font("SansSerif", Font.BOLD, 26));
        av.setOpaque(true);
        av.setBackground(C_BLUE_LIGHT);
        av.setForeground(C_BLUE);
        av.setPreferredSize(new Dimension(56, 56));
        JPanel np = new JPanel(new BorderLayout(0, 4));
        np.setOpaque(false);
        JLabel nl = new JLabel(g.getName());
        nl.setFont(new Font("SansSerif", Font.BOLD, 18));
        Color sc = "vip".equals(g.getStatus()) ? C_PURPLE : "active".equals(g.getStatus()) ? C_GREEN : C_GRAY_400;
        Color sbg = "vip".equals(g.getStatus()) ? C_PURPLE_LIGHT
                : "active".equals(g.getStatus()) ? C_GREEN_LIGHT : C_GRAY_100;
        np.add(nl, BorderLayout.NORTH);
        np.add(pill(g.getStatus().toUpperCase(), sbg, sc), BorderLayout.CENTER);
        hdr.add(av, BorderLayout.WEST);
        hdr.add(np, BorderLayout.CENTER);
        panel.add(hdr);
        panel.add(Box.createVerticalStrut(16));

        JPanel cols = new JPanel(new GridLayout(1, 2, 20, 0));
        cols.setOpaque(false);
        cols.setAlignmentX(LEFT_ALIGNMENT);
        JPanel col1 = new JPanel();
        col1.setLayout(new BoxLayout(col1, BoxLayout.Y_AXIS));
        col1.setOpaque(false);
        JPanel col2 = new JPanel();
        col2.setLayout(new BoxLayout(col2, BoxLayout.Y_AXIS));
        col2.setOpaque(false);
        addBoldL(col1, "Contact Information");
        col1.add(Box.createVerticalStrut(6));
        for (String[] row : new String[][] { { "Email", g.getEmail() }, { "Phone", g.getPhone() },
                { "Member Since", g.getJoinDate() } })
            addInfoL(col1, row[0], row[1]);
        addBoldL(col2, "Statistics");
        col2.add(Box.createVerticalStrut(6));
        for (String[] row : new String[][] { { "Total Bookings", "" + g.getTotalBookings() },
                { "Total Spent", "$" + (int) g.getTotalSpent() }, { "Last Booking", g.getLastBooking() } })
            addInfoL(col2, row[0], row[1]);
        cols.add(col1);
        cols.add(col2);
        panel.add(cols);
        panel.add(Box.createVerticalStrut(14));

        addBoldL(panel, "Booking History");
        panel.add(Box.createVerticalStrut(6));
        for (String[] b : g.getBookingHistory()) {
            JPanel bCard = new JPanel(new BorderLayout());
            bCard.setBackground(C_GRAY_100);
            bCard.setBorder(new EmptyBorder(10, 12, 10, 12));
            bCard.setAlignmentX(LEFT_ALIGNMENT);
            bCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 70));
            JLabel cn = new JLabel(b[0]);
            cn.setFont(new Font("SansSerif", Font.BOLD, 12));
            JLabel amt = new JLabel("$" + b[4]);
            amt.setFont(new Font("SansSerif", Font.BOLD, 12));
            amt.setForeground(C_GREEN);
            JPanel top2 = new JPanel(new BorderLayout());
            top2.setOpaque(false);
            top2.add(cn, BorderLayout.WEST);
            top2.add(amt, BorderLayout.EAST);
            JLabel ht = new JLabel(b[1]);
            ht.setFont(new Font("SansSerif", Font.PLAIN, 11));
            ht.setForeground(C_GRAY_600);
            JLabel dt = new JLabel(b[2] + " → " + b[3]);
            dt.setFont(new Font("SansSerif", Font.PLAIN, 11));
            dt.setForeground(C_GRAY_600);
            JPanel bot = new JPanel(new GridLayout(1, 2));
            bot.setOpaque(false);
            bot.add(ht);
            bot.add(dt);
            bCard.add(top2, BorderLayout.NORTH);
            bCard.add(bot, BorderLayout.CENTER);
            panel.add(bCard);
            panel.add(Box.createVerticalStrut(6));
        }

        panel.add(Box.createVerticalStrut(10));
        JPanel btnRow = new JPanel(new GridLayout(1, 2, 10, 0));
        btnRow.setOpaque(false);
        btnRow.setAlignmentX(LEFT_ALIGNMENT);
        btnRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        JButton close = outlineButton("Close");
        JButton email = blueButton("Send Email");
        close.addActionListener(e -> dlg.dispose());
        email.addActionListener(e -> JOptionPane.showMessageDialog(dlg, "Email sent to " + g.getEmail()));
        btnRow.add(close);
        btnRow.add(email);
        panel.add(btnRow);

        JScrollPane sp = new JScrollPane(panel);
        sp.setBorder(null);
        dlg.setContentPane(sp);
        dlg.setVisible(true);
    }

    private void addBoldL(JPanel p, String t) {
        JLabel l = new JLabel(t);
        l.setFont(new Font("SansSerif", Font.BOLD, 13));
        l.setAlignmentX(LEFT_ALIGNMENT);
        p.add(l);
    }

    private void addInfoL(JPanel p, String lbl, String val) {
        JLabel l = new JLabel("<html><span style='color:#6b7280'>" + lbl + ":</span>  " + val + "</html>");
        l.setFont(new Font("SansSerif", Font.PLAIN, 12));
        l.setAlignmentX(LEFT_ALIGNMENT);
        p.add(l);
        p.add(Box.createVerticalStrut(4));
    }
}