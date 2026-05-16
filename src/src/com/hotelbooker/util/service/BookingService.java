package com.hotelbooker.util.service;

import com.hotelbooker.model.Booking;
import com.hotelbooker.util.FileHandler;

import java.io.IOException;
import java.util.*;

/**
 * BookingService handles business logic for Booking CRUD operations.
 * Uses FileHandler to persist data to BK00x.txt files (TRANSACTION FILES)
 */
public class BookingService {
    private static final String BOOKINGS_INDEX = "Bookings.txt"; // Master index file
    private static final int BOOKING_ID_INDEX = 0; // First field is Booking ID

    /**
     * Create a new booking record
     * Format: BK001, G001, R101, 2026-02-20, 2026-02-22
     */
    public static void createBooking(String id, String guestId, String roomId, String checkInDate, String checkOutDate) throws IOException {
        // Prevent duplicate booking for same guest + room + same dates
        if (isDuplicateBooking(guestId, roomId, checkInDate, checkOutDate)) {
            throw new IOException("Duplicate booking detected for this user and dates");
        }
        String record = String.format("%s, %s, %s, %s, %s", id, guestId, roomId, checkInDate, checkOutDate);
        FileHandler.appendRecord(BOOKINGS_INDEX, record);

        // Also create individual transaction file
        String filename = id + ".txt";
        FileHandler.appendRecord(filename, record);
    }

    /**
     * Read all bookings
     */
    public static List<Booking> getAllBookings() throws IOException {
        List<Booking> bookings = new ArrayList<>();
        List<String> records = FileHandler.readAllRecords(BOOKINGS_INDEX);

        for (String record : records) {
            Booking booking = parseBooking(record);
            if (booking != null) {
                bookings.add(booking);
            }
        }
        return bookings;
    }

    /**
     * Read a specific booking by ID
     */
    public static Booking getBookingById(String id) throws IOException {
        String record = FileHandler.readRecord(BOOKINGS_INDEX, id, BOOKING_ID_INDEX);
        return record != null ? parseBooking(record) : null;
    }

    /**
     * Update booking information
     */
    public static void updateBooking(String id, String guestId, String roomId, String checkInDate, String checkOutDate) throws IOException {
        String newRecord = String.format("%s, %s, %s, %s, %s", id, guestId, roomId, checkInDate, checkOutDate);
        FileHandler.updateRecord(BOOKINGS_INDEX, id, newRecord, BOOKING_ID_INDEX);
        
        // Also update individual transaction file
        String filename = id + ".txt";
        try {
            FileHandler.clearFile(filename);
            FileHandler.appendRecord(filename, newRecord);
        } catch (IOException e) {
            System.err.println("Error updating booking transaction file: " + e.getMessage());
        }
    }

    /**
     * Delete a booking
     */
    public static void deleteBooking(String id) throws IOException {
        FileHandler.deleteRecord(BOOKINGS_INDEX, id, BOOKING_ID_INDEX);
    }

    /**
     * Parse a CSV record into a Booking object
     */
    private static Booking parseBooking(String record) {
        try {
            String[] parts = record.split(",\\s*");
            if (parts.length < 5) return null;

            return new Booking(
                parts[0],           // id
                parts[1],           // guest
                parts[2],           // room
                parts[3],           // checkIn
                "confirmed",        // status (default)
                0                   // amount (default)
            );
        } catch (Exception e) {
            System.err.println("Error parsing booking record: " + e.getMessage());
            return null;
        }
    }

    /**
     * Basic duplicate check: same guest, same room, same dates.
     */
    public static boolean isDuplicateBooking(String guestId, String roomId, String checkInDate, String checkOutDate) {
        try {
            List<String> records = FileHandler.readAllRecords(BOOKINGS_INDEX);
            for (String rec : records) {
                String[] parts = rec.split(",\\s*");
                if (parts.length < 5) continue;
                String g = parts[1];
                String r = parts[2];
                String in = parts[3];
                String out = parts[4];
                if (g.equalsIgnoreCase(guestId) && r.equalsIgnoreCase(roomId) && in.equals(checkInDate) && out.equals(checkOutDate)) {
                    return true;
                }
            }
        } catch (IOException e) {
            return false;
        }
        return false;
    }
}
