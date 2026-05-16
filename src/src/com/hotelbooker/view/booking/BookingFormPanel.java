package com.hotelbooker.view.booking;

import com.hotelbooker.HotelBookerApp;
import com.hotelbooker.model.BookingData;
import com.hotelbooker.util.service.BookingService;
import com.hotelbooker.util.UserManager;
import com.hotelbooker.model.Hotel;
import com.hotelbooker.model.Room;
import com.hotelbooker.view.hotel.CalendarDatePicker;
import static com.hotelbooker.view.theme.Theme.*;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.BasicStroke;
import java.io.IOException;

public class BookingFormPanel extends JPanel {

    private HotelBookerApp app;
    private JTextField firstNameF, lastNameF, emailF, phoneF;
    private CalendarDatePicker checkInPicker, checkOutPicker;
    private JTextArea specialReqArea;
    private JTextField cardNumF, cardNameF, expiryF, cvvF;
    private JLabel summaryHotel, summaryRoom, summaryDates, summaryNights;
    private JLabel subTotalL, taxL, totalL;
    private Hotel hotel;
    private Room  room;

    public BookingFormPanel(HotelBookerApp app) {
        this.app = app;
        setLayout(new BorderLayout());
        setBackground(C_BG);
    }

    // ── load ───────────────────────────────────────────────────────────────────
    public void load(Hotel h, Room r) {
        this.hotel = h;
        this.room  = r;
        removeAll();

        // header
        JPanel header = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 10));
        header.setBackground(C_WHITE);
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, C_GRAY_200));
        JButton back = linkButton("← Back to Hotel");
        back.addActionListener(e -> app.showDetail());
        header.add(back);
        add(header, BorderLayout.NORTH);

        // body
        JPanel body = new JPanel(new BorderLayout(20, 0));
        body.setBackground(C_BG);
        body.setBorder(new EmptyBorder(24, 32, 32, 32));

        JPanel forms = new JPanel();
        forms.setLayout(new BoxLayout(forms, BoxLayout.Y_AXIS));
        forms.setOpaque(false);
        forms.add(guestInfoCard());
        forms.add(Box.createVerticalStrut(16));
        forms.add(stayDetailsCard());
        forms.add(Box.createVerticalStrut(16));
        forms.add(paymentCard());

        JPanel summary = buildSummaryCard();
        summary.setPreferredSize(new Dimension(290, 0));

        body.add(forms,   BorderLayout.CENTER);
        body.add(summary, BorderLayout.EAST);

        JScrollPane scroll = new JScrollPane(body);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        add(scroll, BorderLayout.CENTER);
        revalidate();
        repaint();
    }

    // ── guest info card ────────────────────────────────────────────────────────
    private JPanel guestInfoCard() {
        JPanel c = sectionCard();
        addSectionTitle(c, "👤  Guest Information");

        JPanel grid = new JPanel(new GridLayout(2, 2, 12, 12));
        grid.setOpaque(false);
        grid.setAlignmentX(LEFT_ALIGNMENT);

        firstNameF = styledField("e.g. Juan");
        lastNameF  = styledField("e.g. Dela Cruz");
        emailF     = styledField("e.g. juan@email.com");
        phoneF     = styledField("e.g. +639171234567");

        grid.add(labeled("First Name *", firstNameF));
        grid.add(labeled("Last Name *",  lastNameF));
        grid.add(labeled("Email *",      emailF));
        grid.add(labeled("Phone *",      phoneF));
        c.add(grid);
        return c;
    }

    // ── stay details card ──────────────────────────────────────────────────────
    private JPanel stayDetailsCard() {
        JPanel c = sectionCard();
        addSectionTitle(c, "📅  Stay Details");

        JPanel datesRow = new JPanel(new GridLayout(1, 2, 12, 0));
        datesRow.setOpaque(false);
        datesRow.setAlignmentX(LEFT_ALIGNMENT);

        checkInPicker  = styledPicker();
        checkOutPicker = styledPicker();

        datesRow.add(labeled("Check-in Date *",  checkInPicker));
        datesRow.add(labeled("Check-out Date *", checkOutPicker));
        c.add(datesRow);
        c.add(Box.createVerticalStrut(14));

        // special requests
        JLabel srLabel = new JLabel("Special Requests");
        srLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        srLabel.setForeground(C_GRAY_700);
        srLabel.setAlignmentX(LEFT_ALIGNMENT);
        c.add(srLabel);
        c.add(Box.createVerticalStrut(4));

        specialReqArea = new JTextArea(4, 30);
        specialReqArea.setLineWrap(true);
        specialReqArea.setWrapStyleWord(true);
        specialReqArea.setFont(new Font("SansSerif", Font.PLAIN, 13));
        specialReqArea.setForeground(C_GRAY_900);
        specialReqArea.setBackground(new Color(248, 250, 252));
        specialReqArea.setBorder(new EmptyBorder(8, 10, 8, 10));

        JScrollPane sp = new JScrollPane(specialReqArea);
        sp.setAlignmentX(LEFT_ALIGNMENT);
        sp.setBorder(new LineBorder(C_GRAY_200, 1, true));
        c.add(sp);
        return c;
    }

    // ── payment card ───────────────────────────────────────────────────────────
    private JPanel paymentCard() {
        JPanel c = sectionCard();

        // title row with lock badge
        JPanel titleRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        titleRow.setOpaque(false);
        titleRow.setAlignmentX(LEFT_ALIGNMENT);
        JLabel title = new JLabel("💳  Payment Information");
        title.setFont(new Font("SansSerif", Font.BOLD, 16));
        title.setForeground(C_GRAY_900);
        JLabel lock = pill("🔒 Secure", C_GREEN_LIGHT, C_GREEN);
        titleRow.add(title);
        titleRow.add(lock);
        c.add(titleRow);
        c.add(Box.createVerticalStrut(16));

        cardNumF  = styledField("1234 5678 9012 3456");
        cardNameF = styledField("Name as on card");
        expiryF   = styledField("MM/YY");
        cvvF      = styledField("•••");

        // card number full width
        JPanel cardNumWrap = new JPanel(new BorderLayout(0, 4));
        cardNumWrap.setOpaque(false);
        cardNumWrap.setAlignmentX(LEFT_ALIGNMENT);
        JLabel cnLabel = new JLabel("Card Number *");
        cnLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        cnLabel.setForeground(C_GRAY_700);
        cardNumWrap.add(cnLabel,   BorderLayout.NORTH);
        cardNumWrap.add(cardNumF,  BorderLayout.CENTER);
        c.add(cardNumWrap);
        c.add(Box.createVerticalStrut(10));

        // cardholder name full width
        JPanel cardNameWrap = new JPanel(new BorderLayout(0, 4));
        cardNameWrap.setOpaque(false);
        cardNameWrap.setAlignmentX(LEFT_ALIGNMENT);
        JLabel cnmLabel = new JLabel("Cardholder Name *");
        cnmLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        cnmLabel.setForeground(C_GRAY_700);
        cardNameWrap.add(cnmLabel,  BorderLayout.NORTH);
        cardNameWrap.add(cardNameF, BorderLayout.CENTER);
        c.add(cardNameWrap);
        c.add(Box.createVerticalStrut(10));

        // expiry + cvv side by side
        JPanel row = new JPanel(new GridLayout(1, 2, 12, 0));
        row.setOpaque(false);
        row.setAlignmentX(LEFT_ALIGNMENT);
        row.add(labeled("Expiry (MM/YY) *", expiryF));
        row.add(labeled("CVV *",            cvvF));
        c.add(row);

        // accepted cards note
        c.add(Box.createVerticalStrut(12));
        JLabel accepted = new JLabel("Accepted: Visa · Mastercard · JCB · Amex");
        accepted.setFont(new Font("SansSerif", Font.PLAIN, 11));
        accepted.setForeground(C_GRAY_400);
        accepted.setAlignmentX(LEFT_ALIGNMENT);
        c.add(accepted);

        return c;
    }

    // ── booking summary card ───────────────────────────────────────────────────
    private JPanel buildSummaryCard() {
        JPanel c = roundedCard();
        c.setLayout(new BoxLayout(c, BoxLayout.Y_AXIS));

        JLabel t = new JLabel("Booking Summary");
        t.setFont(new Font("SansSerif", Font.BOLD, 17));
        t.setForeground(C_GRAY_900);
        t.setAlignmentX(LEFT_ALIGNMENT);
        c.add(t);
        c.add(Box.createVerticalStrut(16));

        // hotel info block
        JPanel hotelBlock = new JPanel();
        hotelBlock.setLayout(new BoxLayout(hotelBlock, BoxLayout.Y_AXIS));
        hotelBlock.setOpaque(true);
        hotelBlock.setBackground(C_BLUE_LIGHT);
        hotelBlock.setBorder(new CompoundBorder(
                new LineBorder(C_BLUE, 1, true),
                new EmptyBorder(10, 12, 10, 12)));
        hotelBlock.setAlignmentX(LEFT_ALIGNMENT);
        hotelBlock.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));

        summaryHotel = new JLabel(hotel.getName());
        summaryHotel.setFont(new Font("SansSerif", Font.BOLD, 13));
        summaryHotel.setForeground(C_BLUE);
        summaryHotel.setAlignmentX(LEFT_ALIGNMENT);

        summaryRoom = new JLabel("🛏  " + room.getName());
        summaryRoom.setFont(new Font("SansSerif", Font.PLAIN, 12));
        summaryRoom.setForeground(C_GRAY_700);
        summaryRoom.setAlignmentX(LEFT_ALIGNMENT);

        hotelBlock.add(summaryHotel);
        hotelBlock.add(Box.createVerticalStrut(3));
        hotelBlock.add(summaryRoom);
        c.add(hotelBlock);
        c.add(Box.createVerticalStrut(14));

        // dates
        summaryDates = new JLabel("Select dates above");
        summaryDates.setFont(new Font("SansSerif", Font.PLAIN, 12));
        summaryDates.setForeground(C_GRAY_600);
        summaryDates.setAlignmentX(LEFT_ALIGNMENT);
        summaryNights = new JLabel("");
        summaryNights.setFont(new Font("SansSerif", Font.PLAIN, 11));
        summaryNights.setForeground(C_GRAY_400);
        summaryNights.setAlignmentX(LEFT_ALIGNMENT);
        c.add(smallLabel("Dates"));
        c.add(Box.createVerticalStrut(2));
        c.add(summaryDates);
        c.add(summaryNights);
        c.add(Box.createVerticalStrut(14));

        // divider
        JSeparator sep = new JSeparator();
        sep.setAlignmentX(LEFT_ALIGNMENT);
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        sep.setForeground(C_GRAY_200);
        c.add(sep);
        c.add(Box.createVerticalStrut(12));

        // price breakdown
        c.add(priceRow("Room rate", "₱" + room.getPrice()));
        c.add(Box.createVerticalStrut(6));
        c.add(priceRow("Taxes (10%)", "₱" + String.format("%.2f", room.getPrice() * 0.1)));
        c.add(Box.createVerticalStrut(8));

        JSeparator sep2 = new JSeparator();
        sep2.setAlignmentX(LEFT_ALIGNMENT);
        sep2.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        sep2.setForeground(C_GRAY_200);
        c.add(sep2);
        c.add(Box.createVerticalStrut(8));

        totalL = new JLabel("Total  ₱" + String.format("%.2f", room.getPrice() * 1.1));
        totalL.setFont(new Font("SansSerif", Font.BOLD, 16));
        totalL.setForeground(C_BLUE);
        totalL.setAlignmentX(LEFT_ALIGNMENT);
        c.add(totalL);

        c.add(Box.createVerticalGlue());
        c.add(Box.createVerticalStrut(16));

        JButton confirm = blueButton("Confirm Booking");
        confirm.setAlignmentX(LEFT_ALIGNMENT);
        confirm.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        confirm.addActionListener(e -> confirmBooking());
        c.add(confirm);

        c.add(Box.createVerticalStrut(8));
        JLabel note = new JLabel("By confirming you agree to our terms.");
        note.setFont(new Font("SansSerif", Font.ITALIC, 10));
        note.setForeground(C_GRAY_400);
        note.setAlignmentX(LEFT_ALIGNMENT);
        c.add(note);

        return c;
    }

    // ── confirm booking ────────────────────────────────────────────────────────
    private void confirmBooking() {
        if (firstNameF.getText().trim().isEmpty()) {
            showWarn("First Name is required."); return;
        }
        if (lastNameF.getText().trim().isEmpty()) {
            showWarn("Last Name is required."); return;
        }
        String email = emailF.getText().trim();
        if (email.isEmpty()) { showWarn("Email is required."); return; }
        if (!email.matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
            showWarn("Please enter a valid email address."); return;
        }
        String phone = phoneF.getText().trim();
        if (phone.isEmpty()) { showWarn("Phone Number is required."); return; }
        if (!phone.matches("\\+?\\d{7,15}")) {
            showWarn("Please enter a valid phone number (7-15 digits)."); return;
        }
        String cardNum = cardNumF.getText().replaceAll("\\s", "");
        if (cardNum.isEmpty()) { showWarn("Card Number is required."); return; }
        if (!cardNum.matches("\\d{13,19}")) {
            showWarn("Please enter a valid card number (13-19 digits)."); return;
        }
        if (cardNameF.getText().trim().isEmpty()) {
            showWarn("Cardholder Name is required."); return;
        }
        String expiry = expiryF.getText().trim();
        if (expiry.isEmpty()) { showWarn("Expiry Date is required."); return; }
        if (!expiry.matches("(0[1-9]|1[0-2])/\\d{2}")) {
            showWarn("Please enter expiry in MM/YY format."); return;
        }
        String cvv = cvvF.getText().trim();
        if (cvv.isEmpty()) { showWarn("CVV is required."); return; }
        if (!cvv.matches("\\d{3,4}")) {
            showWarn("Please enter a valid CVV (3-4 digits)."); return;
        }

        BookingData bd = new BookingData();
        bd.setHotel(hotel);
        bd.setRoom(room);
        bd.setFirstName(firstNameF.getText().trim());
        bd.setLastName(lastNameF.getText().trim());
        bd.setEmail(email);
        bd.setPhone(phone);
        bd.setCheckIn(checkInPicker.getDate().toString());
        bd.setCheckOut(checkOutPicker.getDate().toString());
        bd.setSpecialRequests(specialReqArea.getText());

        if (UserManager.getCurrentUser() == null) {
            app.requestBooking(bd);
            return;
        }

        String bookingId = "BK" + Long.toHexString(System.currentTimeMillis()).toUpperCase();
        String guestId   = UserManager.getCurrentUser().getUsername();
        String roomId    = String.valueOf(room.getId());
        try {
            BookingService.createBooking(bookingId, guestId, roomId, bd.getCheckIn(), bd.getCheckOut());
            bd.setConfirmationNumber(bookingId);
            app.setBookingData(bd);
            JOptionPane.showMessageDialog(this,
                    "Booking confirmed! Confirmation #: " + bd.getConfirmationNumber(),
                    "Success", JOptionPane.INFORMATION_MESSAGE);
            app.showConfirm();
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this,
                    "Failed to create booking: " + ex.getMessage(),
                    "Booking Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ── UI helpers ─────────────────────────────────────────────────────────────

    /** A card with standard padding and BoxLayout Y ready for content. */
    private JPanel sectionCard() {
        JPanel c = roundedCard();
        c.setLayout(new BoxLayout(c, BoxLayout.Y_AXIS));
        c.setAlignmentX(LEFT_ALIGNMENT);
        c.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));
        return c;
    }

    /** Bold section title with bottom spacing. */
    private void addSectionTitle(JPanel c, String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("SansSerif", Font.BOLD, 16));
        l.setForeground(C_GRAY_900);
        l.setAlignmentX(LEFT_ALIGNMENT);
        c.add(l);
        c.add(Box.createVerticalStrut(14));
    }

    /** Rounded text field with focus ring, matching the search panel style. */
    private JTextField styledField(String placeholder) {
        JTextField f = new JTextField() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.dispose();
                super.paintComponent(g);
                // placeholder
                if (getText().isEmpty() && !isFocusOwner()) {
                    Graphics2D pg = (Graphics2D) g.create();
                    pg.setFont(getFont().deriveFont(Font.ITALIC));
                    pg.setColor(C_GRAY_400);
                    FontMetrics fm = pg.getFontMetrics();
                    pg.drawString(placeholder, 12, (getHeight() + fm.getAscent() - fm.getDescent()) / 2);
                    pg.dispose();
                }
            }
            @Override protected void paintBorder(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(isFocusOwner() ? C_BLUE : C_GRAY_200);
                g2.setStroke(new BasicStroke(isFocusOwner() ? 2f : 1.5f));
                g2.drawRoundRect(1, 1, getWidth() - 2, getHeight() - 2, 8, 8);
                g2.dispose();
            }
        };
        f.setFont(new Font("SansSerif", Font.PLAIN, 13));
        f.setBackground(new Color(248, 250, 252));
        f.setForeground(C_GRAY_900);
        f.setCaretColor(C_BLUE);
        f.setBorder(new EmptyBorder(9, 12, 9, 12));
        f.setOpaque(false);
        f.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent e) { f.repaint(); }
            public void focusLost (java.awt.event.FocusEvent e) { f.repaint(); }
        });
        return f;
    }

    /** CalendarDatePicker styled to match the form fields. */
    private CalendarDatePicker styledPicker() {
        CalendarDatePicker p = new CalendarDatePicker();
        p.setPickerFont(new Font("SansSerif", Font.PLAIN, 13));
        p.setPickerBackground(new Color(248, 250, 252));
        p.setPickerForeground(C_GRAY_900);
        p.setPickerFocusPainted(false);
        p.setPickerBorder(new CompoundBorder(
                new LineBorder(C_GRAY_200, 1, true),
                new EmptyBorder(7, 10, 7, 10)));
        p.setPickerHorizontalAlignment(SwingConstants.LEFT);
        return p;
    }

    /** A two-column label/value row for the price breakdown. */
    private JPanel priceRow(String label, String value) {
        JPanel row = new JPanel(new BorderLayout());
        row.setOpaque(false);
        row.setAlignmentX(LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 20));
        JLabel l = new JLabel(label);
        l.setFont(new Font("SansSerif", Font.PLAIN, 12));
        l.setForeground(C_GRAY_600);
        JLabel v = new JLabel(value);
        v.setFont(new Font("SansSerif", Font.PLAIN, 12));
        v.setForeground(C_GRAY_700);
        row.add(l, BorderLayout.WEST);
        row.add(v, BorderLayout.EAST);
        return row;
    }

    private void showWarn(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Missing / Invalid Field", JOptionPane.WARNING_MESSAGE);
    }
}