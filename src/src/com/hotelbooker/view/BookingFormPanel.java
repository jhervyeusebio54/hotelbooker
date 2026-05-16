package com.hotelbooker.view;

import com.hotelbooker.HotelBookerApp;
import com.hotelbooker.model.BookingData;
import com.hotelbooker.util.UserManager;
import com.hotelbooker.util.service.BookingService;
import com.hotelbooker.model.Hotel;
import com.hotelbooker.model.Room;
import static com.hotelbooker.view.theme.Theme.*;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.io.IOException;

public class BookingFormPanel extends JPanel {
    private HotelBookerApp app;
    private JTextField firstNameF, lastNameF, emailF, phoneF;
    private JSpinner checkInSpin, checkOutSpin;
    private JTextArea specialReqArea;
    private JTextField cardNumF, cardNameF, expiryF, cvvF;
    private JLabel summaryHotel, summaryRoom, summaryDates, summaryNights;
    private JLabel subTotalL, taxL, totalL;
    private Hotel hotel;
    private Room room;

    public BookingFormPanel(HotelBookerApp app) {
        this.app = app;
        setLayout(new BorderLayout());
        setBackground(C_BG);
    }

    public void load(Hotel h, Room r) {
        this.hotel = h;
        this.room = r;
        removeAll();

        JPanel header = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 10));
        header.setBackground(C_WHITE);
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, C_GRAY_200));
        JButton back = linkButton("← Back to Hotel");
        back.addActionListener(e -> app.showDetail());
        header.add(back);
        add(header, BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(20, 0));
        body.setBackground(C_BG);
        body.setBorder(new EmptyBorder(20, 30, 30, 30));

        JPanel forms = new JPanel();
        forms.setLayout(new BoxLayout(forms, BoxLayout.Y_AXIS));
        forms.setOpaque(false);
        forms.add(guestInfoCard());
        forms.add(Box.createVerticalStrut(14));
        forms.add(stayDetailsCard());
        forms.add(Box.createVerticalStrut(14));
        forms.add(paymentCard());

        JPanel summary = buildSummaryCard();
        summary.setPreferredSize(new Dimension(270, 0));

        body.add(forms, BorderLayout.CENTER);
        body.add(summary, BorderLayout.EAST);

        JScrollPane scroll = new JScrollPane(body);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        add(scroll, BorderLayout.CENTER);
        revalidate();
        repaint();
    }

    private JPanel guestInfoCard() {
        JPanel c = roundedCard();
        c.setLayout(new BoxLayout(c, BoxLayout.Y_AXIS));
        c.setAlignmentX(LEFT_ALIGNMENT);
        c.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));
        addTitle(c, "Guest Information");
        JPanel grid = new JPanel(new GridLayout(2, 2, 10, 10));
        grid.setOpaque(false);
        grid.setAlignmentX(LEFT_ALIGNMENT);
        firstNameF = new JTextField();
        lastNameF = new JTextField();
        emailF = new JTextField();
        phoneF = new JTextField();
        
        // Set default values
        firstNameF.setText("");
        lastNameF.setText("");
        emailF.setText("");
        phoneF.setText("");
        
        grid.add(labeled("First Name *", firstNameF));
        grid.add(labeled("Last Name *", lastNameF));
        grid.add(labeled("Email *", emailF));
        grid.add(labeled("Phone *", phoneF));
        c.add(grid);
        return c;
    }

    private JPanel stayDetailsCard() {
        JPanel c = roundedCard();
        c.setLayout(new BoxLayout(c, BoxLayout.Y_AXIS));
        c.setAlignmentX(LEFT_ALIGNMENT);
        c.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));
        addTitle(c, "Stay Details");
        JPanel datesRow = new JPanel(new GridLayout(1, 2, 10, 0));
        datesRow.setOpaque(false);
        checkInSpin = new JSpinner(new SpinnerDateModel());
        checkOutSpin = new JSpinner(new SpinnerDateModel());
        checkInSpin.setEditor(new JSpinner.DateEditor(checkInSpin, "yyyy-MM-dd"));
        checkOutSpin.setEditor(new JSpinner.DateEditor(checkOutSpin, "yyyy-MM-dd"));
        datesRow.add(labeled("Check-in Date *", checkInSpin));
        datesRow.add(labeled("Check-out Date *", checkOutSpin));
        datesRow.setAlignmentX(LEFT_ALIGNMENT);
        specialReqArea = new JTextArea(4, 30);
        specialReqArea.setLineWrap(true);
        specialReqArea.setWrapStyleWord(true);
        specialReqArea.setFont(new Font("SansSerif", Font.PLAIN, 13));
        JScrollPane sp = new JScrollPane(specialReqArea);
        sp.setAlignmentX(LEFT_ALIGNMENT);
        c.add(datesRow);
        c.add(Box.createVerticalStrut(10));
        c.add(smallLabel("Special Requests"));
        c.add(Box.createVerticalStrut(4));
        c.add(sp);
        return c;
    }

    private JPanel paymentCard() {
        JPanel c = roundedCard();
        c.setLayout(new BoxLayout(c, BoxLayout.Y_AXIS));
        c.setAlignmentX(LEFT_ALIGNMENT);
        c.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));
        JPanel titleRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        titleRow.setOpaque(false);
        titleRow.setAlignmentX(LEFT_ALIGNMENT);
        JLabel t = new JLabel("Payment Information");
        t.setFont(new Font("SansSerif", Font.BOLD, 16));
        JLabel lock = new JLabel("🔒 Secure");
        lock.setFont(new Font("SansSerif", Font.PLAIN, 11));
        lock.setForeground(C_GREEN);
        titleRow.add(t);
        titleRow.add(lock);
        c.add(titleRow);
        c.add(Box.createVerticalStrut(12));
        cardNumF = new JTextField();
        cardNameF = new JTextField();
        expiryF = new JTextField();
        cvvF = new JTextField();
        
        // Set default/placeholder values
        cardNumF.setText("");
        cardNameF.setText("");
        expiryF.setToolTipText("MM/YY");
        cvvF.setToolTipText("3-4 digits");
        
        cardNumF.setAlignmentX(LEFT_ALIGNMENT);
        cardNumF.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        cardNameF.setAlignmentX(LEFT_ALIGNMENT);
        cardNameF.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        JPanel row = new JPanel(new GridLayout(1, 2, 10, 0));
        row.setOpaque(false);
        row.setAlignmentX(LEFT_ALIGNMENT);
        row.add(labeled("Expiry (MM/YY) *", expiryF));
        row.add(labeled("CVV *", cvvF));
        c.add(labeled2("Card Number *", cardNumF));
        c.add(Box.createVerticalStrut(8));
        c.add(labeled2("Cardholder Name *", cardNameF));
        c.add(Box.createVerticalStrut(8));
        c.add(row);
        return c;
    }

    private JPanel buildSummaryCard() {
        JPanel c = roundedCard();
        c.setLayout(new BoxLayout(c, BoxLayout.Y_AXIS));
        JLabel t = new JLabel("Booking Summary");
        t.setFont(new Font("SansSerif", Font.BOLD, 16));
        t.setAlignmentX(LEFT_ALIGNMENT);
        c.add(t);
        c.add(Box.createVerticalStrut(12));

        summaryHotel = new JLabel(hotel.getName());
        summaryRoom = new JLabel(room.getName());
        summaryDates = new JLabel("Select dates above");
        summaryNights = new JLabel("");
        for (JLabel l : new JLabel[] { summaryHotel, summaryRoom, summaryDates, summaryNights }) {
            l.setFont(new Font("SansSerif", Font.PLAIN, 12));
            l.setForeground(C_GRAY_700);
            l.setAlignmentX(LEFT_ALIGNMENT);
        }
        summaryHotel.setFont(new Font("SansSerif", Font.BOLD, 13));

        c.add(smallLabel("Hotel"));
        c.add(summaryHotel);
        c.add(Box.createVerticalStrut(6));
        c.add(smallLabel("Room"));
        c.add(summaryRoom);
        c.add(Box.createVerticalStrut(6));
        c.add(smallLabel("Dates"));
        c.add(summaryDates);
        c.add(summaryNights);
        c.add(Box.createVerticalStrut(10));
        JSeparator sep = new JSeparator();
        sep.setAlignmentX(LEFT_ALIGNMENT);
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        c.add(sep);
        c.add(Box.createVerticalStrut(10));

        subTotalL = new JLabel("Subtotal: ₱" + room.getPrice());
        subTotalL.setFont(new Font("SansSerif", Font.PLAIN, 12));
        subTotalL.setAlignmentX(LEFT_ALIGNMENT);
        taxL = new JLabel("Taxes:    ₱" + String.format("%.2f", room.getPrice() * 0.1));
        taxL.setFont(new Font("SansSerif", Font.PLAIN, 12));
        taxL.setAlignmentX(LEFT_ALIGNMENT);
        totalL = new JLabel("Total:    ₱" + String.format("%.2f", room.getPrice() * 1.1));
        totalL.setFont(new Font("SansSerif", Font.BOLD, 14));
        totalL.setForeground(C_BLUE);
        totalL.setAlignmentX(LEFT_ALIGNMENT);
        c.add(subTotalL);
        c.add(Box.createVerticalStrut(4));
        c.add(taxL);
        c.add(Box.createVerticalStrut(6));
        c.add(totalL);
        c.add(Box.createVerticalGlue());
        c.add(Box.createVerticalStrut(14));

        JButton confirm = blueButton("Confirm Booking");
        confirm.setAlignmentX(LEFT_ALIGNMENT);
        confirm.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        confirm.addActionListener(e -> confirmBooking());
        c.add(confirm);

        JLabel note = new JLabel("By confirming you agree to our terms.");
        note.setFont(new Font("SansSerif", Font.ITALIC, 10));
        note.setForeground(C_GRAY_400);
        note.setAlignmentX(LEFT_ALIGNMENT);
        c.add(Box.createVerticalStrut(6));
        c.add(note);
        return c;
    }

    private void confirmBooking() {
        // Validate first name
        if (firstNameF.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "First Name is required.", "Missing Field",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // Validate last name
        if (lastNameF.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Last Name is required.", "Missing Field",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // Validate email
        String email = emailF.getText().trim();
        if (email.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Email is required.", "Missing Field",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!email.matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
            JOptionPane.showMessageDialog(this, "Please enter a valid email address.", "Invalid Email",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // Validate phone
        String phone = phoneF.getText().trim();
        if (phone.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Phone Number is required.", "Missing Field",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!phone.matches("\\+?\\d{7,15}")) {
            JOptionPane.showMessageDialog(this, "Please enter a valid phone number (7-15 digits).", "Invalid Phone",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // Validate card number
        String cardNum = cardNumF.getText().trim();
        if (cardNum.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Card Number is required.", "Missing Field",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!cardNum.matches("\\d{13,19}")) {
            JOptionPane.showMessageDialog(this, "Please enter a valid card number (13-19 digits).", "Invalid Card",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // Validate cardholder name
        String cardName = cardNameF.getText().trim();
        if (cardName.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Cardholder Name is required.", "Missing Field",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // Validate expiry
        String expiry = expiryF.getText().trim();
        if (expiry.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Expiry Date is required.", "Missing Field",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!expiry.matches("(0[1-9]|1[0-2])/\\d{2}")) {
            JOptionPane.showMessageDialog(this, "Please enter expiry in MM/YY format.", "Invalid Expiry",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // Validate CVV
        String cvv = cvvF.getText().trim();
        if (cvv.isEmpty()) {
            JOptionPane.showMessageDialog(this, "CVV is required.", "Missing Field",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!cvv.matches("\\d{3,4}")) {
            JOptionPane.showMessageDialog(this, "Please enter a valid CVV (3-4 digits).", "Invalid CVV",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        BookingData bd = new BookingData();
        bd.setHotel(hotel);
        bd.setRoom(room);
        bd.setFirstName(firstNameF.getText());
        bd.setLastName(lastNameF.getText());
        bd.setEmail(emailF.getText());
        bd.setPhone(phoneF.getText());
        bd.setCheckIn(checkInSpin.getValue().toString());
        bd.setCheckOut(checkOutSpin.getValue().toString());
        bd.setSpecialRequests(specialReqArea.getText());

        // Require login for booking
        if (UserManager.getCurrentUser() == null) {
            // ask user to login first; store pending booking in app
            app.requestBooking(bd);
            return;
        }

        // create booking record
        String bookingId = "BK" + Long.toHexString(System.currentTimeMillis()).toUpperCase();
        String guestId = UserManager.getCurrentUser().getUsername();
        String roomId = String.valueOf(room.getId());
        try {
            BookingService.createBooking(bookingId, guestId, roomId, bd.getCheckIn(), bd.getCheckOut());
            bd.setConfirmationNumber(bookingId);
            app.setBookingData(bd);
            JOptionPane.showMessageDialog(this, "Booking confirmed! Confirmation #: " + bd.getConfirmationNumber(), "Success", JOptionPane.INFORMATION_MESSAGE);
            app.showConfirm();
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Failed to create booking: " + ex.getMessage(), "Booking Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
