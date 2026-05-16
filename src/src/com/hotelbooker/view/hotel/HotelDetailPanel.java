package com.hotelbooker.view.hotel;

import com.hotelbooker.HotelBookerApp;
import com.hotelbooker.model.Hotel;
import com.hotelbooker.model.Room;
import com.hotelbooker.model.BookingData;
import static com.hotelbooker.view.theme.Theme.*;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class HotelDetailPanel extends JPanel {

    private HotelBookerApp app;
    private JPanel         roomListPanel;
    private JLabel         hotelNameLabel, hotelLocLabel;
    private Room           selectedRoom;

    // booking-summary widgets
    private JLabel             selectedRoomLabel, priceLabel, totalLabel;
    private JButton            bookBtn;
    private CalendarDatePicker checkInPicker, checkOutPicker;

    // ── constructor ────────────────────────────────────────────────────────────
    public HotelDetailPanel(HotelBookerApp app) {
        this.app = app;
        setLayout(new BorderLayout());
        setBackground(C_BG);
    }

    // ── load hotel ─────────────────────────────────────────────────────────────
    public void load(Hotel h) {
        removeAll();
        selectedRoom = null;

        // ── top header bar ────────────────────────────────────────────────────
        JPanel header = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 10));
        header.setBackground(C_WHITE);
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, C_GRAY_200));
        JButton back = linkButton("← Back to Search");
        back.addActionListener(e -> app.showSearch());
        header.add(back);
        add(header, BorderLayout.NORTH);

        // ── scrollable body ───────────────────────────────────────────────────
        JPanel body = new JPanel(new BorderLayout(0, 0));
        body.setBackground(C_BG);
        body.setBorder(new EmptyBorder(24, 32, 32, 32));

        // hotel image banner
        JPanel imagePanel = new JPanel(new BorderLayout());
        imagePanel.setPreferredSize(new Dimension(0, 200));
        imagePanel.setBackground(C_GRAY_100);
        JLabel bannerLabel = new JLabel();
        bannerLabel.setHorizontalAlignment(SwingConstants.CENTER);
        bannerLabel.setVerticalAlignment(SwingConstants.CENTER);
        imagePanel.add(bannerLabel, BorderLayout.CENTER);
        // update banner when resized
        imagePanel.addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentResized(java.awt.event.ComponentEvent e) {
                Image orig = HotelCard.loadHotelImage(h.getImageFileName());
                if (orig != null) {
                    Image scaled = HotelCard.getScaledImage(orig, imagePanel.getWidth(), imagePanel.getHeight());
                    bannerLabel.setIcon(new ImageIcon(scaled));
                }
            }
        });
        SwingUtilities.invokeLater(() -> {
            Image orig = HotelCard.loadHotelImage(h.getImageFileName());
            if (orig != null) {
                Image scaled = HotelCard.getScaledImage(orig, imagePanel.getWidth(), imagePanel.getHeight());
                bannerLabel.setIcon(new ImageIcon(scaled));
            }
        });

        // hotel title row
        JPanel top = new JPanel(new BorderLayout(0, 6));
        top.setOpaque(false);
        hotelNameLabel = new JLabel(h.getName());
        hotelNameLabel.setFont(new Font("SansSerif", Font.BOLD, 26));
        hotelNameLabel.setForeground(C_GRAY_900);
        hotelLocLabel = new JLabel(
                "📍 " + h.getLocation()
                + "   ★ " + h.getRating()
                + "  (" + h.getReviews() + " reviews)");
        hotelLocLabel.setFont(new Font("SansSerif", Font.PLAIN, 13));
        hotelLocLabel.setForeground(C_GRAY_600);
        top.add(hotelNameLabel, BorderLayout.NORTH);
        top.add(hotelLocLabel,  BorderLayout.CENTER);

        // combine image and title
        JPanel headerContainer = new JPanel(new BorderLayout());
        headerContainer.setOpaque(false);
        headerContainer.add(imagePanel, BorderLayout.NORTH);
        headerContainer.add(top, BorderLayout.SOUTH);
        body.add(headerContainer, BorderLayout.NORTH);

        // ── two-column layout: rooms list  |  booking summary ─────────────────
        JPanel cols = new JPanel(new BorderLayout(20, 0));
        cols.setOpaque(false);
        cols.setBorder(new EmptyBorder(20, 0, 0, 0));

        // LEFT – rooms card
        JPanel roomsCard = roundedCard();
        roomsCard.setLayout(new BorderLayout(0, 12));

        JLabel roomsTitle = new JLabel("Choose Your Room");
        roomsTitle.setFont(new Font("SansSerif", Font.BOLD, 18));
        roomsTitle.setForeground(C_GRAY_900);
        roomsCard.add(roomsTitle, BorderLayout.NORTH);

        roomListPanel = new JPanel();
        roomListPanel.setLayout(new BoxLayout(roomListPanel, BoxLayout.Y_AXIS));
        roomListPanel.setOpaque(false);
        for (Room r : app.getHotelRepository().getRooms()) {
            roomListPanel.add(roomRow(r));
            roomListPanel.add(Box.createVerticalStrut(10));
        }
        roomsCard.add(roomListPanel, BorderLayout.CENTER);
        cols.add(roomsCard, BorderLayout.CENTER);

        // RIGHT – booking summary card
        cols.add(buildBookingCard(h), BorderLayout.EAST);

        body.add(cols, BorderLayout.CENTER);

        JScrollPane scroll = new JScrollPane(body);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        scroll.getHorizontalScrollBar().setUnitIncrement(16);
        add(scroll, BorderLayout.CENTER);

        revalidate();
        repaint();
    }

    // ── booking summary card ───────────────────────────────────────────────────
    private JPanel buildBookingCard(Hotel h) {
        JPanel card = roundedCard();
        card.setPreferredSize(new Dimension(280, 0));
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        // title
        JLabel bTitle = new JLabel("Booking Summary");
        bTitle.setFont(new Font("SansSerif", Font.BOLD, 17));
        bTitle.setForeground(C_GRAY_900);
        bTitle.setAlignmentX(LEFT_ALIGNMENT);
        card.add(bTitle);
        card.add(Box.createVerticalStrut(16));

        // ── Check-in picker ───────────────────────────────────────────────────
        card.add(pickerLabel("Check-in Date"));
        card.add(Box.createVerticalStrut(4));
        checkInPicker = buildStyledPicker();
        checkInPicker.setOnDateChanged(this::updateTotal);
        card.add(checkInPicker);
        card.add(Box.createVerticalStrut(10));

        // ── Check-out picker ──────────────────────────────────────────────────
        card.add(pickerLabel("Check-out Date"));
        card.add(Box.createVerticalStrut(4));
        checkOutPicker = buildStyledPicker();
        checkOutPicker.setOnDateChanged(this::updateTotal);
        card.add(checkOutPicker);
        card.add(Box.createVerticalStrut(16));

        // divider
        card.add(styledSeparator());
        card.add(Box.createVerticalStrut(12));

        // room selection info
        selectedRoomLabel = new JLabel("No room selected");
        selectedRoomLabel.setFont(new Font("SansSerif", Font.ITALIC, 12));
        selectedRoomLabel.setForeground(C_GRAY_400);
        selectedRoomLabel.setAlignmentX(LEFT_ALIGNMENT);

        priceLabel = new JLabel(" ");
        priceLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        priceLabel.setForeground(C_GRAY_600);
        priceLabel.setAlignmentX(LEFT_ALIGNMENT);

        totalLabel = new JLabel(" ");
        totalLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
        totalLabel.setForeground(C_BLUE);
        totalLabel.setAlignmentX(LEFT_ALIGNMENT);
        totalLabel.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));

        card.add(selectedRoomLabel);
        card.add(Box.createVerticalStrut(4));
        card.add(priceLabel);
        card.add(Box.createVerticalStrut(6));
        card.add(totalLabel);
        card.add(Box.createVerticalGlue());
        card.add(Box.createVerticalStrut(16));

        // book button
        bookBtn = blueButton("Select a Room First");
        bookBtn.setEnabled(false);
        bookBtn.setAlignmentX(LEFT_ALIGNMENT);
        bookBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        bookBtn.addActionListener(e -> {
            if (selectedRoom != null) {
                app.setSelectedHotel(h);
                app.setSelectedRoom(selectedRoom);
                BookingData bd = new BookingData();
                bd.setHotel(h);
                bd.setRoom(selectedRoom);
                bd.setCheckIn(checkInPicker.getDate().toString());
                bd.setCheckOut(checkOutPicker.getDate().toString());
                app.requestBooking(bd);
            }
        });
        card.add(bookBtn);

        // cancellation note
        card.add(Box.createVerticalStrut(8));
        JLabel cancel = new JLabel("✓  Free cancellation within 24 hours");
        cancel.setFont(new Font("SansSerif", Font.PLAIN, 11));
        cancel.setForeground(C_GREEN);
        cancel.setAlignmentX(LEFT_ALIGNMENT);
        card.add(cancel);

        return card;
    }

    // ── room row ───────────────────────────────────────────────────────────────
    private JPanel roomRow(Room r) {
        JPanel row = new JPanel(new BorderLayout(14, 0));
        row.setBackground(C_WHITE);
        row.setBorder(new CompoundBorder(
                new LineBorder(C_GRAY_200, 1, true),
                new EmptyBorder(14, 14, 14, 14)));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 120));
        row.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        // thumbnail – show actual image if available, otherwise fallback to gradient letter
        JLabel thumb = new JLabel();
        thumb.setPreferredSize(new Dimension(110, 90));
        thumb.setHorizontalAlignment(SwingConstants.CENTER);
        thumb.setVerticalAlignment(SwingConstants.CENTER);
        thumb.setOpaque(false);

        Image img = HotelCard.loadHotelImage(r.getImageFileName());
        if (img != null) {
            Image scaled = HotelCard.getScaledImage(img, 110, 90);
            if (scaled != null) {
                thumb.setIcon(new ImageIcon(scaled));
            }
        }
        if (thumb.getIcon() == null) {
            // draw gradient with first letter if image failed
            JPanel placeholder = new JPanel(new BorderLayout()) {
                @Override
                protected void paintComponent(Graphics g) {
                    super.paintComponent(g);
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    // subtle gradient background
                    GradientPaint gp = new GradientPaint(0, 0, C_BLUE_LIGHT, getWidth(), getHeight(), C_GRAY_100);
                    g2.setPaint(gp);
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                    g2.dispose();
                }
            };
            placeholder.setOpaque(false);
            placeholder.setPreferredSize(new Dimension(110, 90));
            JLabel ltr = new JLabel(r.getName().substring(0, 1), SwingConstants.CENTER);
            ltr.setFont(new Font("SansSerif", Font.BOLD, 36));
            ltr.setForeground(C_BLUE);
            placeholder.add(ltr);
            row.add(placeholder, BorderLayout.WEST);
        } else {
            row.add(thumb, BorderLayout.WEST);
        }

        // info
        JPanel info = new JPanel(new BorderLayout(0, 4));
        info.setOpaque(false);

        JLabel nameL = new JLabel(r.getName() + " — " + r.getSize()
                + " · Up to " + r.getCapacity() + " guests · "
                + r.getAvailable() + " left");
        nameL.setFont(new Font("SansSerif", Font.BOLD, 13));
        nameL.setForeground(C_GRAY_900);

        JLabel descL = new JLabel("<html>" + r.getDescription() + "</html>");
        descL.setFont(new Font("SansSerif", Font.PLAIN, 11));
        descL.setForeground(C_GRAY_600);

        JPanel featRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        featRow.setOpaque(false);
        int mx = Math.min(4, r.getFeatures().length);
        for (int i = 0; i < mx; i++)
            featRow.add(pill("✓ " + r.getFeatures()[i], C_GREEN_LIGHT, C_GREEN));

        info.add(nameL,   BorderLayout.NORTH);
        info.add(descL,   BorderLayout.CENTER);
        info.add(featRow, BorderLayout.SOUTH);

        // price
        JLabel price = new JLabel(
                "<html><div style='text-align:right'>"
                + "<b style='font-size:16px;color:#2563eb'>₱" + r.getPrice() + "</b>"
                + "<br><span style='font-size:10px;color:#4b5563'>per night</span>"
                + "</div></html>");
        price.setHorizontalAlignment(SwingConstants.RIGHT);
        price.setPreferredSize(new Dimension(96, 0));

        row.add(info,  BorderLayout.CENTER);
        row.add(price, BorderLayout.EAST);

        row.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e)  { selectRoom(r, row); }
            public void mouseEntered(MouseEvent e)  {
                if (selectedRoom != r)
                    row.setBorder(new CompoundBorder(
                            new LineBorder(C_BLUE, 1, true),
                            new EmptyBorder(14, 14, 14, 14)));
            }
            public void mouseExited(MouseEvent e)   {
                if (selectedRoom != r)
                    row.setBorder(new CompoundBorder(
                            new LineBorder(C_GRAY_200, 1, true),
                            new EmptyBorder(14, 14, 14, 14)));
            }
        });
        return row;
    }

    // ── select room ────────────────────────────────────────────────────────────
    private void selectRoom(Room r, JPanel row) {
        // reset all rows
        for (Component c : roomListPanel.getComponents()) {
            if (c instanceof JPanel p) {
                p.setBorder(new CompoundBorder(
                        new LineBorder(C_GRAY_200, 1, true),
                        new EmptyBorder(14, 14, 14, 14)));
            }
        }
        // highlight selected
        row.setBorder(new CompoundBorder(
                new LineBorder(C_BLUE, 2, true),
                new EmptyBorder(14, 14, 14, 14)));

        selectedRoom = r;
        selectedRoomLabel.setText("Room: " + r.getName());
        selectedRoomLabel.setFont(new Font("SansSerif", Font.BOLD, 12));
        selectedRoomLabel.setForeground(C_GRAY_900);
        selectedRoomLabel.setIcon(null);
        priceLabel.setText("₱" + r.getPrice() + " / night");
        updateTotal();
        // bookBtn state is handled entirely by updateTotal()
    }

    // ── real-time total calculation ────────────────────────────────────────────
    private void updateTotal() {
        if (selectedRoom == null || totalLabel == null) return;
        long nights = nightsBetween(checkInPicker.getDate(), checkOutPicker.getDate());
        if (nights <= 0) {
            totalLabel.setText("<html><span style='color:#dc2626'>⚠ Check-out date must be after check-in date.</span></html>");
            totalLabel.setForeground(new Color(220, 38, 38));
            priceLabel.setText("₱" + selectedRoom.getPrice() + " / night");
            bookBtn.setEnabled(false);
            bookBtn.setText("Fix Dates to Continue");
        } else {
            double total = selectedRoom.getPrice() * nights;
            priceLabel.setText("₱" + selectedRoom.getPrice() + " × " + nights
                    + " night" + (nights > 1 ? "s" : ""));
            totalLabel.setText("Total:  ₱" + String.format("%.2f", total));
            totalLabel.setForeground(C_BLUE);
            bookBtn.setEnabled(true);
            bookBtn.setText("Continue to Booking →");
        }
    }

    private long nightsBetween(java.util.Date from, java.util.Date to) {
        long diffMs = to.getTime() - from.getTime();
        return diffMs / (1000L * 60 * 60 * 24);
    }

    // ── helper: styled CalendarDatePicker ──────────────────────────────────────
    private CalendarDatePicker buildStyledPicker() {
        CalendarDatePicker picker = new CalendarDatePicker();
        picker.setAlignmentX(LEFT_ALIGNMENT);
        picker.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));

        // style the trigger button to match Theme
        picker.setPickerFont(new Font("SansSerif", Font.PLAIN, 12));
        picker.setPickerBackground(C_WHITE);
        picker.setPickerForeground(C_GRAY_700);
        picker.setPickerBorder(new CompoundBorder(
                new LineBorder(C_GRAY_200, 1, true),
                new EmptyBorder(6, 10, 6, 10)));
        picker.setPickerFocusPainted(false);
        picker.setPickerHorizontalAlignment(SwingConstants.LEFT);
        return picker;
    }

    // ── helper: small label above picker ──────────────────────────────────────
    private JLabel pickerLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("SansSerif", Font.PLAIN, 11));
        l.setForeground(C_GRAY_600);
        l.setAlignmentX(LEFT_ALIGNMENT);
        return l;
    }

    // ── helper: full-width separator ─────────────────────────────────────────
    private JSeparator styledSeparator() {
        JSeparator sep = new JSeparator();
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        sep.setForeground(C_GRAY_200);
        return sep;
    }
}