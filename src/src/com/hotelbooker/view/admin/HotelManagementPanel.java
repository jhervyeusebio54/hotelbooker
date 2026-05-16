package com.hotelbooker.view.admin;

import com.hotelbooker.HotelBookerApp;
import com.hotelbooker.model.Hotel;
import static com.hotelbooker.view.theme.Theme.*;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.Arrays;
import javax.swing.SwingWorker;

public class HotelManagementPanel extends JPanel {
    private HotelBookerApp app;
    private JPanel grid;
    private JTextField searchField;

    public HotelManagementPanel(HotelBookerApp app) {
        this.app = app;
        setLayout(new BorderLayout());
        setBackground(C_BG);

        JPanel topBar = new JPanel(new BorderLayout(12, 0));
        topBar.setBackground(C_BG);
        topBar.setBorder(new EmptyBorder(22, 24, 10, 24));
        JPanel titlePane = new JPanel(new BorderLayout(0, 2));
        titlePane.setOpaque(false);
        JLabel title = new JLabel("Hotel Management");
        title.setFont(new Font("SansSerif", Font.BOLD, 22));
        JLabel sub = new JLabel("Manage your hotel properties");
        sub.setFont(new Font("SansSerif", Font.PLAIN, 12));
        sub.setForeground(C_GRAY_600);
        titlePane.add(title, BorderLayout.NORTH);
        titlePane.add(sub, BorderLayout.CENTER);
        JButton addBtn = blueButton("+ Add Hotel");
        addBtn.addActionListener(e -> showHotelDialog(null));
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        right.setOpaque(false);
        right.add(addBtn);
        topBar.add(titlePane, BorderLayout.CENTER);
        topBar.add(right, BorderLayout.EAST);

        JPanel body = new JPanel(new BorderLayout(0, 14));
        body.setBackground(C_BG);
        body.setBorder(new EmptyBorder(0, 24, 24, 24));

        JPanel topContainer = new JPanel();
        topContainer.setLayout(new BoxLayout(topContainer, BoxLayout.Y_AXIS));
        topContainer.setOpaque(false);
        topContainer.add(topBar);
        topContainer.add(Box.createVerticalStrut(10));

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
        searchField.setFont(new Font("SansSerif", Font.PLAIN, 13));
        searchField.setBackground(new Color(248, 250, 252));
        searchField.setForeground(C_GRAY_900);
        searchField.setCaretColor(C_BLUE);
        searchField.setPreferredSize(new Dimension(350, 38));
        searchField.setMaximumSize(new Dimension(350, 38));
        searchField.putClientProperty("JTextField.placeholderText", "Search hotels...");
        searchField.setBorder(new EmptyBorder(8, 12, 8, 12));
        searchField.setOpaque(false);
        searchField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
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

        JLabel searchLabel = new JLabel("Search 🔍");
        searchLabel.setFont(new Font("SansSerif", Font.BOLD, 13));
        searchLabel.setForeground(C_GRAY_700);
        searchLabel.setBorder(new EmptyBorder(0, 0, 0, 10));

        JPanel searchWrap = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        searchWrap.setOpaque(false);
        searchWrap.setBorder(new EmptyBorder(0, 24, 0, 24));
        searchWrap.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        searchWrap.add(searchLabel);
        searchWrap.add(searchField);
        topContainer.add(searchWrap);

        add(topContainer, BorderLayout.NORTH);

        grid = new JPanel(new GridLayout(0, 3, 14, 14));
        grid.setBackground(C_BG);
        JScrollPane scroll = new JScrollPane(grid);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        body.add(scroll, BorderLayout.CENTER);
        add(body, BorderLayout.CENTER);
        refresh();
    }

    public void refresh() {
        String q = searchField != null ? searchField.getText().trim().toLowerCase() : "";
        grid.removeAll();
        app.getHotelRepository().getHotels().stream()
                .filter(h -> q.isEmpty() || h.getName().toLowerCase().contains(q)
                        || h.getLocation().toLowerCase().contains(q))
                .forEach(h -> grid.add(hotelCard(h)));
        grid.revalidate();
        grid.repaint();
    }

    private JPanel hotelCard(Hotel h) {
        JPanel c = roundedCard();
        c.setLayout(new BorderLayout(0, 8));

        JPanel img = new JPanel(null) { // Changed to null layout for overlay
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int arc = 14;
                Shape clip = new java.awt.geom.RoundRectangle2D.Float(0, 0, getWidth(), getHeight() + arc, arc, arc);
                g2.setClip(clip);
                g2.setColor(C_GRAY_100);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
                super.paintComponent(g);
            }
        };
        img.setPreferredSize(new Dimension(0, 130));
        img.setOpaque(false);

        JLabel imgLabel = new JLabel();
        imgLabel.setHorizontalAlignment(SwingConstants.CENTER);
        imgLabel.setVerticalAlignment(SwingConstants.CENTER);
        img.add(imgLabel);
        JLabel price = new JLabel("₱" + h.getPrice() + "/night");
        price.setFont(new Font("SansSerif", Font.BOLD, 10));
        price.setBackground(new Color(15, 23, 42, 200));
        price.setForeground(Color.WHITE);
        price.setOpaque(true);
        price.setBorder(new EmptyBorder(3, 7, 3, 7));

        JPanel priceWrap = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        priceWrap.setOpaque(false);
        priceWrap.add(price);
        img.add(priceWrap);
        img.setComponentZOrder(priceWrap, 0); // Put price on top

        Runnable updateImg = () -> {
            int tw = img.getWidth();
            int th = img.getHeight();
            if (tw <= 0 || th <= 0)
                return;

            // Positioning for null layout
            imgLabel.setBounds(0, 0, tw, th);
            Dimension pSize = priceWrap.getPreferredSize();
            priceWrap.setBounds(tw - pSize.width - 6, 6, pSize.width, pSize.height);

            img.revalidate();
            img.repaint();

            String fileName = h.getImageFileName();
            // Use the same cache key format as HotelCard
            String cacheKey = (fileName == null ? "placeholder" : fileName) + "_" + tw + "_" + th;

            // Check shared cache first
            if (com.hotelbooker.view.hotel.HotelCard.getScaledCache().containsKey(cacheKey)) {
                imgLabel.setIcon(com.hotelbooker.view.hotel.HotelCard.getScaledCache().get(cacheKey));
                return;
            }

            new SwingWorker<ImageIcon, Void>() {
                @Override
                protected ImageIcon doInBackground() {
                    Image orig = com.hotelbooker.view.hotel.HotelCard.loadHotelImage(fileName);
                    if (orig == null)
                        return null;
                    Image scaled = com.hotelbooker.view.hotel.HotelCard.getScaledImage(orig, tw, th);
                    if (scaled == null)
                        return null;

                    ImageIcon icon = new ImageIcon(scaled);
                    com.hotelbooker.view.hotel.HotelCard.getScaledCache().put(cacheKey, icon);
                    return icon;
                }

                @Override
                protected void done() {
                    try {
                        ImageIcon icon = get();
                        if (icon != null)
                            imgLabel.setIcon(icon);
                    } catch (Exception ignored) {
                    }
                }
            }.execute();
        };
        img.addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentResized(java.awt.event.ComponentEvent e) {
                updateImg.run();
            }
        });
        img.addHierarchyListener(e -> {
            if ((e.getChangeFlags() & java.awt.event.HierarchyEvent.SHOWING_CHANGED) != 0 && img.isShowing()) {
                updateImg.run();
            }
        });
        SwingUtilities.invokeLater(updateImg);

        c.add(img, BorderLayout.NORTH);

        JPanel info = new JPanel();
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        info.setOpaque(false);
        JLabel name = new JLabel(h.getName());
        name.setFont(new Font("SansSerif", Font.BOLD, 13));
        JLabel loc = new JLabel("📍 " + h.getLocation());
        loc.setFont(new Font("SansSerif", Font.PLAIN, 11));
        loc.setForeground(C_GRAY_600);
        JLabel rat = new JLabel("★ " + h.getRating() + "  (" + h.getReviews() + " reviews)");
        rat.setFont(new Font("SansSerif", Font.PLAIN, 11));
        rat.setForeground(C_GRAY_600);
        JPanel amen = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        amen.setOpaque(false);
        int mx = Math.min(3, h.getAmenities().length);
        for (int i = 0; i < mx; i++)
            amen.add(pill(h.getAmenities()[i], C_GRAY_100, C_GRAY_700));
        if (h.getAmenities().length > 3)
            amen.add(pill("+" + (h.getAmenities().length - 3), C_GRAY_100, C_GRAY_700));
        info.add(name);
        info.add(Box.createVerticalStrut(3));
        info.add(loc);
        info.add(Box.createVerticalStrut(2));
        info.add(rat);
        info.add(Box.createVerticalStrut(6));
        info.add(amen);
        c.add(info, BorderLayout.CENTER);

        JPanel btns = new JPanel(new GridLayout(1, 2, 8, 0));
        btns.setOpaque(false);
        JButton edit = new JButton("✏ Edit");
        edit.setFont(new Font("SansSerif", Font.PLAIN, 12));
        edit.setBackground(C_BLUE_LIGHT);
        edit.setForeground(C_BLUE);
        edit.setOpaque(true);
        edit.setBorder(new EmptyBorder(8, 12, 8, 12));
        edit.setFocusPainted(false);
        edit.setHorizontalAlignment(SwingConstants.CENTER);
        edit.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        edit.addActionListener(e -> showHotelDialog(h));
        JButton del = new JButton("🗑 Delete");
        del.setFont(new Font("SansSerif", Font.PLAIN, 12));
        del.setBackground(C_RED_LIGHT);
        del.setForeground(C_RED);
        del.setOpaque(true);
        del.setBorder(new EmptyBorder(8, 12, 8, 12));
        del.setFocusPainted(false);
        del.setHorizontalAlignment(SwingConstants.CENTER);
        del.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        del.addActionListener(e -> {
            int r = JOptionPane.showConfirmDialog(this, "Delete " + h.getName() + "?", "Confirm",
                    JOptionPane.YES_NO_OPTION);
            if (r == JOptionPane.YES_OPTION) {
                app.getHotelRepository().deleteHotel(h.getId());
                refresh();
            }
        });
        btns.add(edit);
        btns.add(del);
        c.add(btns, BorderLayout.SOUTH);
        return c;
    }

    private void showHotelDialog(Hotel existing) {
        JDialog dlg = new JDialog((Frame) SwingUtilities.getWindowAncestor(this),
                existing == null ? "Add Hotel" : "Edit Hotel", true);
        dlg.setSize(520, 520);
        dlg.setLocationRelativeTo(this);
        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBorder(new EmptyBorder(18, 20, 18, 20));
        form.setBackground(C_WHITE);

        JTextField nameF = new JTextField(existing != null ? existing.getName() : "");
        JTextField locF = new JTextField(existing != null ? existing.getLocation() : "");
        JTextField priceF = new JTextField(existing != null ? String.valueOf(existing.getPrice()) : "");
        JTextField ratF = new JTextField(existing != null ? String.valueOf(existing.getRating()) : "4.5");
        JTextField revF = new JTextField(existing != null ? String.valueOf(existing.getReviews()) : "0");
        JTextField imgF = new JTextField(existing != null ? existing.getImageFileName() : "");
        JTextArea amenA = new JTextArea(existing != null ? String.join(", ", existing.getAmenities()) : "");
        amenA.setRows(2);
        amenA.setLineWrap(true);
        amenA.setFont(new Font("SansSerif", Font.PLAIN, 13));

        for (JComponent c : new JComponent[] { nameF, locF, priceF, ratF, revF, imgF }) {
            c.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
            ((JTextField) c).setFont(new Font("SansSerif", Font.PLAIN, 13));
        }

        form.add(labeled2("Hotel Name *", nameF));
        form.add(Box.createVerticalStrut(10));
        form.add(labeled2("Location *", locF));
        form.add(Box.createVerticalStrut(10));
        form.add(labeled2("Image filename (data/images/) ", imgF));
        form.add(Box.createVerticalStrut(10));
        JPanel row1 = new JPanel(new GridLayout(1, 2, 10, 0));
        row1.setOpaque(false);
        row1.setAlignmentX(LEFT_ALIGNMENT);
        row1.add(labeled("Price / night *", priceF));
        row1.add(labeled("Rating *", ratF));
        row1.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));
        form.add(row1);
        form.add(Box.createVerticalStrut(10));
        form.add(labeled2("Reviews", revF));
        form.add(Box.createVerticalStrut(10));
        JPanel amenPane = new JPanel();
        amenPane.setLayout(new BoxLayout(amenPane, BoxLayout.Y_AXIS));
        amenPane.setOpaque(false);
        amenPane.setAlignmentX(LEFT_ALIGNMENT);
        JLabel amenLbl = smallLabel("Amenities (comma separated) *");
        amenLbl.setAlignmentX(LEFT_ALIGNMENT);
        JScrollPane aSP = new JScrollPane(amenA);
        aSP.setAlignmentX(LEFT_ALIGNMENT);
        aSP.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));
        amenPane.add(amenLbl);
        amenPane.add(Box.createVerticalStrut(4));
        amenPane.add(aSP);
        form.add(amenPane);
        form.add(Box.createVerticalGlue());
        form.add(Box.createVerticalStrut(14));

        JPanel btnRow = new JPanel(new GridLayout(1, 2, 10, 0));
        btnRow.setOpaque(false);
        btnRow.setAlignmentX(LEFT_ALIGNMENT);
        btnRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        JButton cancel = outlineButton("Cancel");
        JButton save = blueButton(existing == null ? "Add Hotel" : "Update Hotel");
        cancel.addActionListener(e -> dlg.dispose());
        save.addActionListener(e -> {
            if (nameF.getText().isBlank() || locF.getText().isBlank()) {
                JOptionPane.showMessageDialog(dlg, "Name and location required.");
                return;
            }
            String[] amenArr = Arrays.stream(amenA.getText().split(",")).map(String::trim).filter(s -> !s.isEmpty())
                    .toArray(String[]::new);
            try {
                if (existing == null) {
                    int newId = app.getHotelRepository().getHotels().stream().mapToInt(Hotel::getId).max().orElse(0)
                            + 1;
                    app.getHotelRepository().addHotel(new Hotel(newId, nameF.getText().trim(), locF.getText().trim(),
                            Double.parseDouble(ratF.getText()), Integer.parseInt(revF.getText()),
                            Integer.parseInt(priceF.getText()), imgF.getText().trim(), amenArr));
                } else {
                    existing.setName(nameF.getText().trim());
                    existing.setLocation(locF.getText().trim());
                    existing.setImageFileName(imgF.getText().trim());
                    existing.setPrice(Integer.parseInt(priceF.getText()));
                    existing.setRating(Double.parseDouble(ratF.getText()));
                    existing.setReviews(Integer.parseInt(revF.getText()));
                    existing.setAmenities(amenArr);
                    app.getHotelRepository().updateHotel(existing);
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dlg, "Price, rating and reviews must be numbers.");
                return;
            }
            dlg.dispose();
            refresh();
        });
        btnRow.add(cancel);
        btnRow.add(save);
        form.add(btnRow);

        JScrollPane sp = new JScrollPane(form);
        sp.setBorder(null);
        dlg.setContentPane(sp);
        dlg.setVisible(true);
    }
}
