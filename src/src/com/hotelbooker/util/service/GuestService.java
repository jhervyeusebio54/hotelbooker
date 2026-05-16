package com.hotelbooker.util.service;

import com.hotelbooker.model.Guest;
import com.hotelbooker.util.FileHandler;

import java.io.IOException;
import java.util.*;

/**
 * GuestService handles business logic for Guest CRUD operations.
 * Uses FileHandler to persist data to Guests.txt (MASTER FILE)
 */
public class GuestService {
    private static final String GUEST_FILE = "Guests.txt";
    private static final int GUEST_ID_INDEX = 0; // First field is Guest ID

    /**
     * Create a new guest record
     * Format: G001, Ian Sinag, 21, Quiapo Manila, 09123456789
     */
    public static void createGuest(String id, String name, String age, String address, String phone) throws IOException {
        String record = String.format("%s, %s, %s, %s, %s", id, name, age, address, phone);
        FileHandler.appendRecord(GUEST_FILE, record);
    }

    /**
     * Read all guests
     */
    public static List<Guest> getAllGuests() throws IOException {
        List<Guest> guests = new ArrayList<>();
        List<String> records = FileHandler.readAllRecords(GUEST_FILE);

        for (String record : records) {
            Guest guest = parseGuest(record);
            if (guest != null) {
                guests.add(guest);
            }
        }
        return guests;
    }

    /**
     * Read a specific guest by ID
     */
    public static Guest getGuestById(String id) throws IOException {
        String record = FileHandler.readRecord(GUEST_FILE, id, GUEST_ID_INDEX);
        return record != null ? parseGuest(record) : null;
    }

    /**
     * Update guest information
     */
    public static void updateGuest(String id, String name, String age, String address, String phone) throws IOException {
        String newRecord = String.format("%s, %s, %s, %s, %s", id, name, age, address, phone);
        FileHandler.updateRecord(GUEST_FILE, id, newRecord, GUEST_ID_INDEX);
    }

    /**
     * Delete a guest
     */
    public static void deleteGuest(String id) throws IOException {
        FileHandler.deleteRecord(GUEST_FILE, id, GUEST_ID_INDEX);
    }

    /**
     * Parse a CSV record into a Guest object
     */
    private static Guest parseGuest(String record) {
        try {
            String[] parts = record.split(",\\s*");
            if (parts.length < 5) return null;

            return new Guest(
                parts[0],           // id
                parts[1],           // name
                parts[2],           // email (reusing for age)
                parts[3],           // phone (reusing for address)
                "",                 // joinDate
                0,                  // totalBookings
                0.0,                // totalSpent
                "",                 // lastBooking
                "active",           // status
                new String[0]       // bookingHistory
            );
        } catch (Exception e) {
            System.err.println("Error parsing guest record: " + e.getMessage());
            return null;
        }
    }
}
