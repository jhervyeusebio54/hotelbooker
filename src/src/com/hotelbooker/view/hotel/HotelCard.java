package com.hotelbooker.view.hotel;

import com.hotelbooker.HotelBookerApp;
import com.hotelbooker.model.Hotel;
import static com.hotelbooker.view.theme.Theme.*;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import javax.swing.SwingWorker;

public class HotelCard {

    private HotelCard() {
    }

    // ── palette ───────────────────────────────────────────────────────────────
    private static final Color C_PRICE_BG = new Color(15, 23, 42);
    private static final Color C_IMG_TOP = new Color(219, 234, 254);
    private static final Color C_IMG_BOT = new Color(147, 197, 253);
    private static final Color C_DIVIDER = new Color(241, 245, 249);
    private static final Color C_TAG_BG = new Color(248, 250, 252);
    private static final Color C_TAG_FG = new Color(71, 85, 105);
    private static final Color C_TAG_BORDER = new Color(226, 232, 240);
    private static final Color C_STAR_ON = new Color(245, 158, 11);
    private static final Color C_STAR_OFF = new Color(209, 213, 219);

    // ── ShadowCard — JPanel subclass with hover-shadow support ────────────────
    private static class ShadowCard extends JPanel {
        private boolean hovered = false;

        ShadowCard() {
            super(new BorderLayout());
            setOpaque(false);
        }

        void setHovered(boolean h) {
            if (hovered == h)
                return;
            hovered = h;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            int arc = 14;
            int w = getWidth();
            int h = getHeight();
            int sd = hovered ? 6 : 3; // shadow depth

            // Multi-layer shadow
            for (int i = sd; i >= 1; i--) {
                int alpha = hovered ? Math.max(3, 24 - i * 4)
                        : Math.max(2, 12 - i * 3);
                g2.setColor(new Color(30, 64, 175, alpha));
                g2.fill(new RoundRectangle2D.Float(i, i + i / 2f,
                        w - i * 2, h - i * 2, arc, arc));
            }

            // Card background
            g2.setColor(Color.WHITE);
            g2.fill(new RoundRectangle2D.Float(0, 0, w - sd, h - sd, arc, arc));

            // Blue top accent bar (visible only on hover)
            if (hovered) {
                g2.setColor(C_BLUE);
                g2.fill(new RoundRectangle2D.Float(0, 0, w - sd, 5, arc, arc));
                g2.fillRect(0, 3, w - sd, 4);
            }

            g2.dispose();
        }
    }

    // ── public factory ────────────────────────────────────────────────────────
    public static JPanel build(Hotel h, HotelBookerApp app) {

        ShadowCard wrapper = new ShadowCard();
        wrapper.setBorder(new EmptyBorder(2, 2, 8, 8)); // room for shadow
        wrapper.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JPanel card = new JPanel(new BorderLayout(0, 0));
        card.setOpaque(false);

        // ── image band ────────────────────────────────────────────────────────
        JPanel imgBand = new JPanel(null) { // Changed to null layout for overlay
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int arc = 20;
                Shape clip = new RoundRectangle2D.Float(0, 0, getWidth(), getHeight() + arc, arc, arc);
                g2.setClip(clip);

                GradientPaint gp = new GradientPaint(0, 0, C_IMG_TOP, 0, getHeight(), C_IMG_BOT);
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
                super.paintComponent(g);
            }
        };
        imgBand.setPreferredSize(new Dimension(0, 150));
        imgBand.setOpaque(false);

        // image label will show hotel photo scaled to fit container
        JLabel imgLabel = new JLabel();
        imgLabel.setHorizontalAlignment(SwingConstants.CENTER);
        imgLabel.setVerticalAlignment(SwingConstants.CENTER);
        imgBand.add(imgLabel);

        // Price badge — bottom left, dark pill
        JLabel priceBadge = new JLabel("₱" + String.format("%,d", (int) h.getPrice()) + "/night") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(C_PRICE_BG);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        priceBadge.setFont(new Font("SansSerif", Font.BOLD, 11));
        priceBadge.setForeground(Color.WHITE);
        priceBadge.setOpaque(false);
        priceBadge.setBorder(new EmptyBorder(4, 9, 4, 9));

        JPanel badgeWrap = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        badgeWrap.setOpaque(false);
        badgeWrap.add(priceBadge);
        imgBand.add(badgeWrap);
        imgBand.setComponentZOrder(badgeWrap, 0); // Put price on top

        // ── Optimized Image Loading ───────────────────────────────────────────
        Runnable updateImg = () -> {
            int tw = imgBand.getWidth();
            int th = imgBand.getHeight();
            if (tw <= 0 || th <= 0)
                return;

            // Positioning for null layout
            imgLabel.setBounds(0, 0, tw, th);
            Dimension pSize = badgeWrap.getPreferredSize();
            badgeWrap.setBounds(10, th - pSize.height - 10, pSize.width, pSize.height);

            imgBand.revalidate();
            imgBand.repaint();

            String fileName = h.getImageFileName();
            String cacheKey = (fileName == null ? "placeholder" : fileName) + "_" + tw + "_" + th;

            // 1. Check scaled cache first (instant)
            if (scaledCache.containsKey(cacheKey)) {
                imgLabel.setIcon(scaledCache.get(cacheKey));
                return;
            }

            // 2. Load asynchronously to prevent UI lag
            new SwingWorker<ImageIcon, Void>() {
                @Override
                protected ImageIcon doInBackground() {
                    Image orig = loadHotelImage(fileName);
                    if (orig == null)
                        return null;

                    Image scaled = getScaledImage(orig, tw, th);
                    if (scaled == null)
                        return null;

                    ImageIcon icon = new ImageIcon(scaled);
                    scaledCache.put(cacheKey, icon);
                    return icon;
                }

                @Override
                protected void done() {
                    try {
                        ImageIcon icon = get();
                        if (icon != null) {
                            imgLabel.setIcon(icon);
                        }
                    } catch (Exception ignored) {
                    }
                }
            }.execute();
        };

        imgBand.addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentResized(java.awt.event.ComponentEvent e) {
                updateImg.run();
            }
        });
        imgBand.addHierarchyListener(e -> {
            if ((e.getChangeFlags() & java.awt.event.HierarchyEvent.SHOWING_CHANGED) != 0 && imgBand.isShowing()) {
                updateImg.run();
            }
        });
        SwingUtilities.invokeLater(updateImg);

        // ── info section ──────────────────────────────────────────────────────
        JPanel info = new JPanel();
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        info.setOpaque(false);
        info.setBorder(new EmptyBorder(12, 14, 14, 14));

        // Name — LEFT aligned, bold
        JLabel name = new JLabel(h.getName());
        name.setFont(new Font("SansSerif", Font.BOLD, 15));
        name.setForeground(C_GRAY_900);
        name.setAlignmentX(Component.LEFT_ALIGNMENT);
        name.setHorizontalAlignment(SwingConstants.LEFT);

        // Location — LEFT aligned
        JLabel loc = new JLabel("📍 " + h.getLocation());
        loc.setFont(new Font("SansSerif", Font.PLAIN, 12));
        loc.setForeground(C_GRAY_600);
        loc.setAlignmentX(Component.LEFT_ALIGNMENT);
        loc.setHorizontalAlignment(SwingConstants.LEFT);

        // Thin divider
        JSeparator sep = new JSeparator();
        sep.setForeground(C_DIVIDER);
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        sep.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Star rating row — LEFT aligned
        JPanel ratingRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 2, 0));
        ratingRow.setOpaque(false);
        ratingRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        ratingRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 22));

        double rating = h.getRating();
        int fullStars = (int) Math.floor(rating);
        for (int i = 1; i <= 5; i++) {
            JLabel star = new JLabel(i <= fullStars ? "★" : "☆");
            star.setFont(new Font("SansSerif", Font.PLAIN, 13));
            star.setForeground(i <= fullStars ? C_STAR_ON : C_STAR_OFF);
            ratingRow.add(star);
        }
        JLabel ratingNum = new JLabel(String.format("  %.1f", rating));
        ratingNum.setFont(new Font("SansSerif", Font.BOLD, 12));
        ratingNum.setForeground(C_GRAY_900);
        JLabel revCount = new JLabel("  (" + h.getReviews() + ")");
        revCount.setFont(new Font("SansSerif", Font.PLAIN, 11));
        revCount.setForeground(C_GRAY_400);
        ratingRow.add(ratingNum);
        ratingRow.add(revCount);

        // Amenity pills — LEFT aligned
        JPanel amenRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 2));
        amenRow.setOpaque(false);
        amenRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        amenRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));

        int max = Math.min(3, h.getAmenities().length);
        for (int i = 0; i < max; i++)
            amenRow.add(buildPill(h.getAmenities()[i]));
        if (h.getAmenities().length > 3)
            amenRow.add(buildPill("+" + (h.getAmenities().length - 3) + " more"));

        info.add(name);
        info.add(Box.createVerticalStrut(3));
        info.add(loc);
        info.add(Box.createVerticalStrut(9));
        info.add(sep);
        info.add(Box.createVerticalStrut(9));
        info.add(ratingRow);
        info.add(Box.createVerticalStrut(7));
        info.add(amenRow);

        card.add(imgBand, BorderLayout.NORTH);
        card.add(info, BorderLayout.CENTER);
        wrapper.add(card, BorderLayout.CENTER);

        // ── hover + click listeners ───────────────────────────────────────────
        MouseAdapter ma = new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                app.setSelectedHotel(h);
                app.showDetail();
            }

            @Override
            public void mouseEntered(MouseEvent e) {
                wrapper.setHovered(true);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                wrapper.setHovered(false);
            }
        };

        // Attach to all sub-panels so hover fires correctly
        for (Component c : new Component[] { wrapper, card, imgBand, info }) {
            ((JComponent) c).addMouseListener(ma);
        }

        return wrapper;
    }

    // ── caching ──────────────────────────────────────────────────────────────
    private static final Map<String, Image> originalCache = new ConcurrentHashMap<>();
    private static final Map<String, ImageIcon> scaledCache = new ConcurrentHashMap<>();

    public static Map<String, ImageIcon> getScaledCache() {
        return scaledCache;
    }

    /**
     * Load the hotel image from data/images/ directory.
     * Returns placeholder on failure and logs error.
     */
    public static Image loadHotelImage(String fileName) {
        if (fileName == null || fileName.isBlank()) {
            fileName = "placeholder.jpg";
        }

        // Check memory cache
        if (originalCache.containsKey(fileName)) {
            return originalCache.get(fileName);
        }

        // Try multiple potential base paths for robustness
        String[] basePaths = {
                "data" + java.io.File.separator + "images",
                ".." + java.io.File.separator + "data" + java.io.File.separator + "images",
                "ito na po princess lianne lerios" + java.io.File.separator + "data" + java.io.File.separator + "images"
        };

        for (String base : basePaths) {
            java.io.File f = new java.io.File(base, fileName);
            if (f.exists()) {
                try {
                    Image img = javax.imageio.ImageIO.read(f);
                    if (img != null) {
                        originalCache.put(fileName, img);
                        return img;
                    }
                } catch (Exception e) {
                    System.err.println("HotelCard: Error reading image " + f.getAbsolutePath() + ": " + e.getMessage());
                }
            }
        }

        // Fallback to placeholder if original not found or failed to load
        if (!fileName.equals("placeholder.jpg")) {
            return loadHotelImage("placeholder.jpg");
        }

        return createPlaceholder();
    }

    /**
     * Construct a simple programmatic placeholder when image file cannot be loaded.
     */
    private static Image createPlaceholder() {
        int w = 400, h = 300;
        java.awt.image.BufferedImage img = new java.awt.image.BufferedImage(w, h,
                java.awt.image.BufferedImage.TYPE_INT_RGB);
        Graphics2D g2 = img.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Premium gradient background
        GradientPaint gp = new GradientPaint(0, 0, C_IMG_TOP, 0, h, C_IMG_BOT);
        g2.setPaint(gp);
        g2.fillRect(0, 0, w, h);

        g2.setColor(C_BLUE);
        g2.setFont(new Font("SansSerif", Font.BOLD, 28));
        FontMetrics fm = g2.getFontMetrics();
        String t = "Hotel Preview";
        int tx = (w - fm.stringWidth(t)) / 2;
        int ty = (h - fm.getHeight()) / 2 + fm.getAscent();
        g2.drawString(t, tx, ty);
        g2.dispose();
        return img;
    }

    /**
     * Scale an image to fit within target dimensions while preserving aspect ratio.
     */
    public static Image getScaledImage(Image src, int targetW, int targetH) {
        if (src == null || targetW <= 0 || targetH <= 0)
            return null;

        int iw = src.getWidth(null);
        int ih = src.getHeight(null);
        if (iw <= 0 || ih <= 0)
            return src;

        // Cover logic: scale to fill the largest dimension requirement
        double scale = Math.max((double) targetW / iw, (double) targetH / ih);
        int nw = (int) (iw * scale);
        int nh = (int) (ih * scale);

        // Synchronous high-quality scaling
        java.awt.image.BufferedImage result = new java.awt.image.BufferedImage(targetW, targetH,
                java.awt.image.BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = result.createGraphics();

        // Quality settings
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Center crop
        int x = (targetW - nw) / 2;
        int y = (targetH - nh) / 2;

        g2.drawImage(src, x, y, nw, nh, null);
        g2.dispose();

        return result;
    }

    // ── pill helper ───────────────────────────────────────────────────────────
    private static JLabel buildPill(String text) {
        JLabel pill = new JLabel(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(C_TAG_BG);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
                g2.setColor(C_TAG_BORDER);
                g2.setStroke(new BasicStroke(1f));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 20, 20);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        pill.setFont(new Font("SansSerif", Font.PLAIN, 10));
        pill.setForeground(C_TAG_FG);
        pill.setOpaque(false);
        pill.setBorder(new EmptyBorder(3, 8, 3, 8));
        return pill;
    }
}