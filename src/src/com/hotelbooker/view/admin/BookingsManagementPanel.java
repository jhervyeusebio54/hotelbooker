package com.hotelbooker.view.admin;

import com.hotelbooker.HotelBookerApp;
import static com.hotelbooker.view.theme.Theme.*;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.BasicStroke;

public class BookingsManagementPanel extends JPanel {
    private HotelBookerApp app;
    private JTextField searchField;
    private JComboBox<String> statusBox;
    private JComboBox<String> hotelBox;
    private JTable table;
    private DefaultTableModel tableModel;

    public BookingsManagementPanel(HotelBookerApp app) {
        this.app = app;
        setLayout(new BorderLayout());
        setBackground(C_BG);
        JPanel body = new JPanel(new BorderLayout(0, 14));
        body.setBackground(C_BG);
        body.setBorder(new EmptyBorder(24, 24, 24, 24));

        JLabel title = new JLabel("Bookings Management");
        title.setFont(new Font("SansSerif", Font.BOLD, 22));
        JLabel sub = new JLabel("View and manage all hotel bookings");
        sub.setFont(new Font("SansSerif", Font.PLAIN, 12));
        sub.setForeground(C_GRAY_600);
        JPanel titlePane = new JPanel(new BorderLayout(0, 3));
        titlePane.setOpaque(false);
        titlePane.add(title, BorderLayout.NORTH);
        titlePane.add(sub, BorderLayout.CENTER);

        JPanel filters = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        filters.setOpaque(false);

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
        searchField.putClientProperty("JTextField.placeholderText", "Search bookings...");
        searchField.setOpaque(false);
        searchField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                refreshTable();
            }

            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                refreshTable();
            }

            public void changedUpdate(javax.swing.event.DocumentEvent e) {
                refreshTable();
            }
        });

        statusBox = new JComboBox<>(
                new String[] { "All Status", "Confirmed", "Checked-In", "Pending", "Completed" });
        statusBox.setPreferredSize(new Dimension(150, 36));
        statusBox.addActionListener(e -> refreshTable());

        hotelBox = new JComboBox<>(
                new String[] { "All Hotels", "Grand Plaza Hotel", "Beachside Paradise", "Urban Luxury Suites",
                        "Mountain Peak Lodge", "Boutique Heritage Inn", "City Center Comfort" });
        hotelBox.setPreferredSize(new Dimension(200, 36));
        hotelBox.addActionListener(e -> refreshTable());

        JLabel searchLabel = new JLabel("Search 🔍");
        searchLabel.setFont(new Font("SansSerif", Font.BOLD, 13));
        searchLabel.setForeground(C_GRAY_700);

        JPanel searchPane = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        searchPane.setOpaque(false);
        searchPane.add(searchLabel);
        searchPane.add(searchField);

        filters.add(searchPane);
        filters.add(labeled("Status", statusBox));
        filters.add(labeled("Hotel", hotelBox));

        JPanel topPanel = new JPanel();
        topPanel.setLayout(new BoxLayout(topPanel, BoxLayout.Y_AXIS));
        topPanel.setOpaque(false);
        topPanel.add(titlePane);
        topPanel.add(Box.createVerticalStrut(20));
        topPanel.add(filters);

        body.add(topPanel, BorderLayout.NORTH);

        String[] cols = { "Booking ID", "Guest", "Hotel", "Check-in", "Status", "Amount", "Action" };
        tableModel = new DefaultTableModel(null, cols) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return c == 6;
            }
        };
        table = new JTable(tableModel);
        styleTable(table);
        table.getColumnModel().getColumn(4).setCellRenderer(statusRenderer());
        table.getColumnModel().getColumn(6).setCellRenderer((t, v, sel, foc, r, c) -> {
            JButton b = new JButton("View");
            b.setFont(new Font("SansSerif", Font.PLAIN, 11));
            b.setBackground(C_BLUE_LIGHT);
            b.setForeground(C_BLUE);
            b.setBorderPainted(false);
            return b;
        });
        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(new LineBorder(C_GRAY_200, 1, true));
        JPanel tableCard = roundedCard();
        tableCard.setLayout(new BorderLayout());
        tableCard.add(sp);
        body.add(tableCard, BorderLayout.CENTER);

        JScrollPane mainScroll = new JScrollPane(body);
        mainScroll.setBorder(null);
        mainScroll.getVerticalScrollBar().setUnitIncrement(16);
        add(mainScroll);

        refreshTable();
    }

    private void refreshTable() {
        String query = searchField.getText().trim().toLowerCase();
        String statusFilter = statusBox.getSelectedItem().toString();
        String hotelFilter = hotelBox.getSelectedItem().toString();

        tableModel.setRowCount(0);

        app.getHotelRepository().getBookings().stream()
                .filter(b -> query.isEmpty() ||
                        b.getId().toLowerCase().contains(query) ||
                        b.getGuest().toLowerCase().contains(query))
                .filter(b -> statusFilter.equals("All Status") ||
                        b.getStatus().equalsIgnoreCase(statusFilter))
                .filter(b -> hotelFilter.equals("All Hotels") ||
                        b.getHotel().equalsIgnoreCase(hotelFilter))
                .forEach(b -> tableModel.addRow(new Object[] {
                        b.getId(),
                        b.getGuest(),
                        b.getHotel(),
                        b.getCheckIn(),
                        b.getStatus().toUpperCase(),
                        "₱" + b.getAmount(),
                        "View"
                }));
    }
}
