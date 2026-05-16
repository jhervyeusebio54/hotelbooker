package com.hotelbooker.util.service;

import com.hotelbooker.model.Booking;
import com.hotelbooker.model.Guest;
import com.hotelbooker.model.Hotel;
import com.hotelbooker.model.Room;

import java.util.*;

/**
 * DataProvider provides mock data for the application.
 * This is a temporary layer to maintain backward compatibility with existing UI.
 * In a production system, this would load from files or a database.
 */
public class DataProvider {
    private static List<Hotel> hotels;
    private static List<Room> rooms;
    private static List<Guest> guests;
    private static List<Booking> bookings;

    private static final String DATA_DIR = "data";
    private static final String HOTELS_FILE = DATA_DIR + java.io.File.separator + "hotels.txt";
    private static final String ROOMS_FILE = DATA_DIR + java.io.File.separator + "rooms.txt";
    private static final String GUESTS_FILE = DATA_DIR + java.io.File.separator + "guests.txt";
    private static final String BOOKINGS_FILE = DATA_DIR + java.io.File.separator + "bookings.txt";

    static {
        try {
            // ensure data dir exists
            java.io.File d = new java.io.File(DATA_DIR);
            if (!d.exists()) d.mkdirs();
            // migrate legacy files from project root if present
            migrateIfNeeded("hotels.txt", HOTELS_FILE);
            migrateIfNeeded("rooms.txt", ROOMS_FILE);
            migrateIfNeeded("guests.txt", GUESTS_FILE);
            migrateIfNeeded("bookings.txt", BOOKINGS_FILE);
            loadFromFiles();
        } catch (Exception e) {
            // fallback to in-memory defaults and persist to data folder
            initializeMockData();
            try {
                saveToFiles();
            } catch (Exception ex) {
                // ignore write errors
            }
        }
    }

    private static void migrateIfNeeded(String legacyName, String targetPath) {
        java.io.File legacy = new java.io.File(legacyName);
        java.io.File target = new java.io.File(targetPath);
        if (legacy.exists() && !target.exists()) {
            try {
                java.nio.file.Files.move(legacy.toPath(), target.toPath());
            } catch (Exception ex) {
                // best-effort, ignore
            }
        }
    }

    private static void initializeMockData() {
        hotels = new ArrayList<>(Arrays.asList(
                // sample images; ensure data/images/hotel1.jpg ... hotel6.jpg exist
                new Hotel(1, "Grand Plaza Hotel", "New York, USA", 4.8, 324, 299, "hotel1.jpg", "Free WiFi", "Pool", "Spa", "Restaurant"),
                new Hotel(2, "Urban Luxury Suites", "Los Angeles, USA", 4.6, 198, 249, "hotel2.jpg", "Free WiFi", "Gym", "Bar", "Business Center"),
                new Hotel(3, "Beachside Paradise Resort", "Miami, USA", 4.9, 452, 399, "hotel3.jpg", "Beach Access", "Pool", "Spa", "Restaurant", "Water Sports"),
                new Hotel(4, "Boutique Heritage Inn", "San Francisco, USA", 4.7, 276, 189, "hotel4.jpg", "Free WiFi", "Breakfast", "Historic Building"),
                new Hotel(5, "Mountain Peak Lodge", "Aspen, USA", 4.9, 389, 349, "hotel5.jpg", "Ski-in/Ski-out", "Hot Tub", "Restaurant", "Mountain Views"),
                new Hotel(6, "City Center Comfort Hotel", "Chicago, USA", 4.5, 143, 159, "hotel6.jpg", "Free WiFi", "Parking", "Pet Friendly")));

        rooms = new ArrayList<>(Arrays.asList(
                new Room(1, "Standard Room", "Comfortable room with modern amenities and city views", 159, 2, "25 m²", "room1.jpg", 5, "Queen Bed", "Free WiFi", "TV", "Air Conditioning", "Mini Bar"),
                new Room(2, "Deluxe Room", "Spacious room with premium furnishings and enhanced comfort", 249, 3, "35 m²", "room2.jpg", 3, "King Bed", "Free WiFi", "Smart TV", "Balcony", "Coffee Machine", "Bathrobes"),
                new Room(3, "Executive Suite", "Luxurious suite with separate living area and premium amenities", 399, 4, "55 m²", "room3.jpg", 2, "King Bed", "Living Room", "Kitchen", "2 Bathrooms", "Premium View", "Concierge Service")));

        guests = new ArrayList<>(Arrays.asList(
                new Guest("1", "John Smith", "john.smith@example.com", "+1 (555) 123-4567", "2024-06-15", 8, 4567, "2026-02-05", "vip",
                        new String[] { "HB7A4F2C9", "Grand Plaza Hotel", "2026-02-05", "2026-02-08", "599" },
                        new String[] { "HB4C1D8E2", "Beachside Paradise Resort", "2025-12-20", "2025-12-25", "1995" }),
                new Guest("2", "Sarah Johnson", "sarah.j@example.com", "+1 (555) 234-5678", "2024-08-22", 5, 2847, "2026-02-08", "active",
                        new String[] { "HB9E2B1F8", "Beachside Paradise Resort", "2026-02-08", "2026-02-11", "1197" }),
                new Guest("3", "Michael Brown", "mbrown@example.com", "+1 (555) 345-6789", "2025-01-10", 12, 6234, "2026-02-03", "vip",
                        new String[] { "HB3C7D5A2", "Urban Luxury Suites", "2026-02-03", "2026-02-05", "498" }),
                new Guest("4", "Emily Davis", "emily.davis@example.com", "+1 (555) 456-7890", "2025-03-05", 3, 1876, "2026-02-10", "active",
                        new String[] { "HB1F8E4B6", "Mountain Peak Lodge", "2026-02-10", "2026-02-13", "1047" }),
                new Guest("5", "David Wilson", "dwilson@example.com", "+1 (555) 567-8901", "2024-11-18", 6, 3124, "2026-02-07", "active",
                        new String[] { "HB6A2C9E1", "Boutique Heritage Inn", "2026-02-07", "2026-02-09", "378" }),
                new Guest("6", "Lisa Anderson", "landerson@example.com", "+1 (555) 678-9012", "2023-05-12", 2, 876, "2025-11-20", "inactive",
                        new String[] { "HB8D4F1B3", "City Center Comfort Hotel", "2026-01-30", "2026-02-01", "318" })));

        bookings = new ArrayList<>(Arrays.asList(
                new Booking("BK001", "John Smith", "Grand Plaza Hotel", "2026-02-05", "confirmed", 599),
                new Booking("BK002", "Sarah Johnson", "Beachside Paradise", "2026-02-08", "confirmed", 1197),
                new Booking("BK003", "Michael Brown", "Urban Luxury Suites", "2026-02-03", "checked-in", 498),
                new Booking("BK004", "Emily Davis", "Mountain Peak Lodge", "2026-02-10", "pending", 1047),
                new Booking("BK005", "David Wilson", "Boutique Heritage Inn", "2026-02-07", "confirmed", 378),
                new Booking("BK006", "Lisa Anderson", "City Center Comfort", "2026-01-30", "completed", 318),
                new Booking("BK007", "John Smith", "Mountain Peak Lodge", "2026-01-15", "completed", 1396),
                new Booking("BK008", "Sarah Johnson", "Grand Plaza Hotel", "2026-01-20", "confirmed", 897)));
    }

    public static List<Hotel> getHotels() {
        return hotels;
    }

    // === persistence helpers ===
    private static void loadFromFiles() throws Exception {
        hotels = new ArrayList<>();
        rooms = new ArrayList<>();
        guests = new ArrayList<>();
        bookings = new ArrayList<>();
        // load each, throw if missing
        loadHotels();
        loadRooms();
        loadGuests();
        loadBookings();
    }

    private static void saveToFiles() throws Exception {
        saveHotels();
        saveRooms();
        saveGuests();
        saveBookings();
    }

    private static void loadHotels() throws Exception {
        java.io.File f = new java.io.File(HOTELS_FILE);
        if (!f.exists()) throw new java.io.IOException("hotels file missing");
        try (java.io.BufferedReader r = new java.io.BufferedReader(new java.io.FileReader(f))) {
            String line;
            while ((line = r.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                String[] parts = line.split("\\|", -1);
                // id|name|location|rating|reviews|price|imageFileName|amenity1,amenity2...
                int id = Integer.parseInt(parts[0]);
                String name = parts[1];
                String loc = parts[2];
                double rating = Double.parseDouble(parts[3]);
                int reviews = Integer.parseInt(parts[4]);
                int price = Integer.parseInt(parts[5]);
                String img = parts[6];
                if (img == null || img.isBlank()) {
                    img = "placeholder.jpg";
                }
                String[] am = parts.length > 7 && !parts[7].isEmpty() ? parts[7].split(",") : new String[0];
                hotels.add(new Hotel(id, name, loc, rating, reviews, price, img, am));
            }
        }
    }

    private static void saveHotels() throws Exception {
        java.io.File f = new java.io.File(HOTELS_FILE);
        java.io.File p = f.getParentFile();
        if (p != null && !p.exists()) p.mkdirs();
        try (java.io.BufferedWriter w = new java.io.BufferedWriter(new java.io.FileWriter(f))) {
            for (Hotel h : hotels) {
                String am = String.join(",", h.getAmenities() == null ? new String[0] : h.getAmenities());
                w.write(String.join("|", String.valueOf(h.getId()), h.getName(), h.getLocation(),
                        String.valueOf(h.getRating()), String.valueOf(h.getReviews()), String.valueOf(h.getPrice()),
                        h.getImageFileName(), am));
                w.newLine();
            }
        }
    }

    private static void loadRooms() throws Exception {
        java.io.File f = new java.io.File(ROOMS_FILE);
        if (!f.exists()) throw new java.io.IOException("rooms file missing");
        try (java.io.BufferedReader r = new java.io.BufferedReader(new java.io.FileReader(f))) {
            String line;
            while ((line = r.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                String[] p = line.split("\\|", -1);
                int id = Integer.parseInt(p[0]);
                String name = p[1];
                String desc = p[2];
                int price = Integer.parseInt(p[3]);
                int cap = Integer.parseInt(p[4]);
                String size = p[5];
                String img = "";
                int availIndex = 6;
                if (p.length > 6) {
                    // new format: image between size and available
                    img = p[6];
                    if (p.length > 7) {
                        availIndex = 7;
                    } else {
                        // fall back when only 7 fields and image missing
                        availIndex = 6;
                        img = "";
                    }
                }
                int avail = 0;
                try {
                    avail = Integer.parseInt(p[availIndex]);
                } catch (NumberFormatException nfe) {
                    // if parsing fails treat as zero
                }
                String[] feats = p.length > availIndex + 1 && !p[availIndex + 1].isEmpty() ? p[availIndex + 1].split(",") : new String[0];
                rooms.add(new Room(id, name, desc, price, cap, size, img, avail, feats));
            }
        }
    }

    private static void saveRooms() throws Exception {
        java.io.File f = new java.io.File(ROOMS_FILE);
        java.io.File p = f.getParentFile();
        if (p != null && !p.exists()) p.mkdirs();
        try (java.io.BufferedWriter w = new java.io.BufferedWriter(new java.io.FileWriter(f))) {
            for (Room r : rooms) {
                String fts = String.join(",", r.getFeatures() == null ? new String[0] : r.getFeatures());
                w.write(String.join("|",
                        String.valueOf(r.getId()),
                        r.getName(),
                        r.getDescription(),
                        String.valueOf(r.getPrice()),
                        String.valueOf(r.getCapacity()),
                        r.getSize(),
                        r.getImageFileName() == null ? "" : r.getImageFileName(),
                        String.valueOf(r.getAvailable()),
                        fts));
                w.newLine();
            }
        }
    }
    private static void loadGuests() throws Exception {
        java.io.File f = new java.io.File(GUESTS_FILE);
        if (!f.exists()) throw new java.io.IOException("guests file missing");
        try (java.io.BufferedReader r = new java.io.BufferedReader(new java.io.FileReader(f))) {
            String line;
            while ((line = r.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                String[] p = line.split("\\|", -1);
                // id|name|email|phone|joinDate|totalBookings|totalSpent|lastBooking|status|historyItem1;;historyItem2
                String id = p[0];
                String name = p[1];
                String email = p[2];
                String phone = p[3];
                String join = p[4];
                int tb = Integer.parseInt(p[5]);
                double ts = Double.parseDouble(p[6]);
                String last = p[7];
                String status = p[8];
                String[][] history = new String[0][];
                if (p.length > 9 && !p[9].isEmpty()) {
                    String[] items = p[9].split(";;");
                    history = new String[items.length][];
                    for (int i = 0; i < items.length; i++) {
                        history[i] = items[i].split(",");
                    }
                }
                guests.add(new Guest(id, name, email, phone, join, tb, ts, last, status, history));
            }
        }
    }

    private static void saveGuests() throws Exception {
        java.io.File f = new java.io.File(GUESTS_FILE);
        java.io.File p = f.getParentFile();
        if (p != null && !p.exists()) p.mkdirs();
        try (java.io.BufferedWriter w = new java.io.BufferedWriter(new java.io.FileWriter(f))) {
            for (Guest g : guests) {
                StringBuilder hist = new StringBuilder();
                if (g.getBookingHistory() != null) {
                    for (int i = 0; i < g.getBookingHistory().length; i++) {
                        if (i > 0) hist.append(";;");
                        hist.append(String.join(",", g.getBookingHistory()[i]));
                    }
                }
                w.write(String.join("|", g.getId(), g.getName(), g.getEmail(), g.getPhone(), g.getJoinDate(),
                        String.valueOf(g.getTotalBookings()), String.valueOf(g.getTotalSpent()), g.getLastBooking(),
                        g.getStatus(), hist.toString()));
                w.newLine();
            }
        }
    }

    private static void loadBookings() throws Exception {
        java.io.File f = new java.io.File(BOOKINGS_FILE);
        if (!f.exists()) throw new java.io.IOException("bookings file missing");
        try (java.io.BufferedReader r = new java.io.BufferedReader(new java.io.FileReader(f))) {
            String line;
            while ((line = r.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                String[] p = line.split("\\|", -1);
                String id = p[0];
                String guest = p[1];
                String hotel = p[2];
                String checkIn = p[3];
                String status = p[4];
                int amt = Integer.parseInt(p[5]);
                bookings.add(new Booking(id, guest, hotel, checkIn, status, amt));
            }
        }
    }

    private static void saveBookings() throws Exception {
        java.io.File f = new java.io.File(BOOKINGS_FILE);
        java.io.File p = f.getParentFile();
        if (p != null && !p.exists()) p.mkdirs();
        try (java.io.BufferedWriter w = new java.io.BufferedWriter(new java.io.FileWriter(f))) {
            for (Booking b : bookings) {
                w.write(String.join("|", b.getId(), b.getGuest(), b.getHotel(), b.getCheckIn(),
                        b.getStatus(), String.valueOf(b.getAmount())));
                w.newLine();
            }
        }
    }

    public static List<Room> getRooms() {
        return rooms;
    }

    public static List<Guest> getGuests() {
        return guests;
    }

    public static List<Booking> getBookings() {
        return bookings;
    }

    public static void addHotel(Hotel hotel) {
        hotels.add(hotel);
        try {
            saveToFiles();
        } catch (Exception e) {
            // ignore persistence error
        }
    }

    public static void deleteHotel(int id) {
        hotels.removeIf(h -> h.getId() == id);
        try {
            saveToFiles();
        } catch (Exception e) {
            // ignore
        }
    }

    public static void updateHotel(Hotel hotel) {
        for (int i = 0; i < hotels.size(); i++) {
            if (hotels.get(i).getId() == hotel.getId()) {
                hotels.set(i, hotel);
                try {
                    saveToFiles();
                } catch (Exception e) {
                    // ignore
                }
                return;
            }
        }
    }
}
