package com.hotelbooker.view.admin;

import com.hotelbooker.HotelBookerApp;
import com.hotelbooker.view.reports.BarChartPanel;
import com.hotelbooker.view.reports.PieChartPanel;
import static com.hotelbooker.view.theme.Theme.*;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class AdminDashboardPanel extends JPanel {
    private HotelBookerApp app;
    private AdminLayoutPanel layout;

    public AdminDashboardPanel(HotelBookerApp app, AdminLayoutPanel layout) {
        this.app = app;
        this.layout = layout;
        setLayout(new BorderLayout());
        setBackground(C_BG);
        JScrollPane scroll = new JScrollPane(buildBody());
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        add(scroll);
    }

    private JPanel buildBody() {
        JPanel body = new JPanel();
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setBackground(C_BG);
        body.setBorder(new EmptyBorder(28, 28, 28, 28));

        JLabel title = new JLabel("Dashboard Overview");
        title.setFont(new Font("SansSerif", Font.BOLD, 24));
        title.setAlignmentX(LEFT_ALIGNMENT);
        JLabel sub = new JLabel("Monitor your hotel business performance");
        sub.setFont(new Font("SansSerif", Font.PLAIN, 13));
        sub.setForeground(C_GRAY_600);
        sub.setAlignmentX(LEFT_ALIGNMENT);
        body.add(title);
        body.add(Box.createVerticalStrut(4));
        body.add(sub);
        body.add(Box.createVerticalStrut(22));

        String[][] stats = {
                { "₱364,000", "Total Revenue", "+12.5%" },
                { "983", "Total Bookings", "+8.2%" },
                { "156", "Active Guests", "+3.1%" },
                { "6", "Hotels", "0%" }
        };
        Color[] statColors = { C_BLUE, C_GREEN, C_PURPLE, C_ORANGE };
        String[] statIcons = { "💰", "📅", "👥", "🏨" };
        JPanel statsRow = new JPanel(new GridLayout(1, 4, 14, 0));
        statsRow.setOpaque(false);
        statsRow.setAlignmentX(LEFT_ALIGNMENT);
        statsRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 110));
        for (int i = 0; i < stats.length; i++) {
            statsRow.add(statCard(stats[i][0], stats[i][1], stats[i][2], statColors[i], statIcons[i]));
        }
        body.add(statsRow);
        body.add(Box.createVerticalStrut(20));

        JPanel chartsRow = new JPanel(new GridLayout(1, 2, 14, 0));
        chartsRow.setOpaque(false);
        chartsRow.setAlignmentX(LEFT_ALIGNMENT);
        chartsRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 300));

        JPanel revenueCard = roundedCard();
        revenueCard.setLayout(new BorderLayout(0, 8));
        JLabel revTitle = new JLabel("Revenue & Bookings Trend");
        revTitle.setFont(new Font("SansSerif", Font.BOLD, 15));
        revenueCard.add(revTitle, BorderLayout.NORTH);
        int[] revenues = { 45000, 52000, 48000, 61000, 73000, 85000 };
        int[] bookings = { 120, 145, 135, 168, 195, 220 };
        String[] months = { "Jan", "Feb", "Mar", "Apr", "May", "Jun" };
        revenueCard.add(new BarChartPanel(months, revenues, bookings), BorderLayout.CENTER);
        chartsRow.add(revenueCard);

        JPanel occCard = roundedCard();
        occCard.setLayout(new BorderLayout(0, 8));
        JLabel occTitle = new JLabel("Room Occupancy");
        occTitle.setFont(new Font("SansSerif", Font.BOLD, 15));
        occCard.add(occTitle, BorderLayout.NORTH);
        int[] occVals = { 156, 44, 8 };
        String[] occLabels = { "Occupied", "Available", "Maintenance" };
        Color[] occColors = { C_BLUE, C_GREEN, C_YELLOW };
        occCard.add(new PieChartPanel(occLabels, occVals, occColors), BorderLayout.CENTER);
        chartsRow.add(occCard);

        body.add(chartsRow);
        body.add(Box.createVerticalStrut(20));

        JPanel tableCard = roundedCard();
        tableCard.setLayout(new BorderLayout(0, 10));
        tableCard.setAlignmentX(LEFT_ALIGNMENT);
        tableCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));
        JPanel tableHeader = new JPanel(new BorderLayout());
        tableHeader.setOpaque(false);
        JLabel tableTitle = new JLabel("Recent Bookings");
        tableTitle.setFont(new Font("SansSerif", Font.BOLD, 15));
        JButton viewAll = linkButton("View All →");
        viewAll.addActionListener(e -> layout.showSection("bookings"));
        tableHeader.add(tableTitle, BorderLayout.WEST);
        tableHeader.add(viewAll, BorderLayout.EAST);
        tableCard.add(tableHeader, BorderLayout.NORTH);
        tableCard.add(buildBookingsTable(), BorderLayout.CENTER);
        body.add(tableCard);
        return body;
    }

    private JPanel statCard(String value, String label, String change, Color color, String icon) {
        JPanel c = roundedCard();
        c.setLayout(new BorderLayout(0, 6));
        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        JLabel iconL = new JLabel(icon);
        iconL.setFont(new Font("SansSerif", Font.PLAIN, 22));
        iconL.setOpaque(true);
        iconL.setBackground(color);
        iconL.setForeground(Color.WHITE);
        iconL.setBorder(new EmptyBorder(6, 8, 6, 8));
        JLabel chg = new JLabel("↑ " + change);
        chg.setFont(new Font("SansSerif", Font.PLAIN, 11));
        chg.setForeground(C_GREEN);
        top.add(iconL, BorderLayout.WEST);
        top.add(chg, BorderLayout.EAST);
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lbl.setForeground(C_GRAY_600);
        JLabel val = new JLabel(value);
        val.setFont(new Font("SansSerif", Font.BOLD, 22));
        c.add(top, BorderLayout.NORTH);
        c.add(lbl, BorderLayout.CENTER);
        c.add(val, BorderLayout.SOUTH);
        return c;
    }

    private JScrollPane buildBookingsTable() {
        String[] cols = { "Booking ID", "Guest", "Hotel", "Check-in", "Status", "Amount" };
        Object[][] data = app
                .getHotelRepository().getBookings().stream().limit(5).map(b -> new Object[] { b.getId(), b.getGuest(),
                        b.getHotel(), b.getCheckIn(), b.getStatus().toUpperCase(), "₱" + b.getAmount() })
                .toArray(Object[][]::new);
        DefaultTableModel model = new DefaultTableModel(data, cols) {
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        JTable table = new JTable(model);
        styleTable(table);
        table.getColumnModel().getColumn(4).setCellRenderer(new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int r, int c) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(t, v, sel, foc, r, c);
                String s = v.toString().toLowerCase();
                if (s.contains("confirm")) {
                    l.setForeground(C_BLUE);
                } else if (s.contains("check")) {
                    l.setForeground(C_GREEN);
                } else if (s.contains("pend")) {
                    l.setForeground(C_YELLOW);
                } else {
                    l.setForeground(C_GRAY_600);
                }
                l.setFont(l.getFont().deriveFont(Font.BOLD));
                return l;
            }
        });
        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(null);
        return sp;
    }
}
