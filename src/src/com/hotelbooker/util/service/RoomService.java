package com.hotelbooker.util.service;

import com.hotelbooker.model.Room;
import com.hotelbooker.util.FileHandler;

import java.io.IOException;
import java.util.*;

/**
 * RoomService handles business logic for Room CRUD operations.
 * Uses FileHandler to persist data to Rooms.txt (MASTER FILE)
 */
public class RoomService {
    private static final String ROOM_FILE = "Rooms.txt";
    private static final int ROOM_ID_INDEX = 0; // First field is Room ID

    /**
     * Create a new room record
     * Format: R101, Deluxe, 2 Beds, 2500, Available
     */
    public static void createRoom(int id, String name, String type, int price, String status) throws IOException {
        String record = String.format("R%d, %s, %s, %d, %s", id, name, type, price, status);
        FileHandler.appendRecord(ROOM_FILE, record);
    }

    /**
     * Read all rooms
     */
    public static List<Room> getAllRooms() throws IOException {
        List<Room> rooms = new ArrayList<>();
        List<String> records = FileHandler.readAllRecords(ROOM_FILE);

        for (String record : records) {
            Room room = parseRoom(record);
            if (room != null) {
                rooms.add(room);
            }
        }
        return rooms;
    }

    /**
     * Read a specific room by ID
     */
    public static Room getRoomById(int id) throws IOException {
        String record = FileHandler.readRecord(ROOM_FILE, "R" + id, ROOM_ID_INDEX);
        return record != null ? parseRoom(record) : null;
    }

    /**
     * Update room information
     */
    public static void updateRoom(int id, String name, String type, int price, String status) throws IOException {
        String newRecord = String.format("R%d, %s, %s, %d, %s", id, name, type, price, status);
        FileHandler.updateRecord(ROOM_FILE, "R" + id, newRecord, ROOM_ID_INDEX);
    }

    /**
     * Delete a room
     */
    public static void deleteRoom(int id) throws IOException {
        FileHandler.deleteRecord(ROOM_FILE, "R" + id, ROOM_ID_INDEX);
    }

    /**
     * Parse a CSV record into a Room object
     */
    private static Room parseRoom(String record) {
        try {
            String[] parts = record.split(",\\s*");
            if (parts.length < 5) return null;

            String idStr = parts[0].replaceAll("[^0-9]", "");
            int id = Integer.parseInt(idStr);
            String name = parts[1];
            String type = parts[2];
            int price = Integer.parseInt(parts[3]);

            // old format: R1, Name, Type, Price, Available
            // new format (optional image): R1, Name, Type, Price, Image, Available
            String image = null;
            String status;
            if (parts.length == 5) {
                status = parts[4];
            } else if (parts.length == 6) {
                // ambiguous; assume availability only
                status = parts[5];
            } else {
                // treat sixth field as image and seventh as status
                image = parts[4];
                status = parts[5];
            }

            int available = "Available".equalsIgnoreCase(status) ? 1 : 0;

            return new Room(
                id,
                name,
                type,
                price,
                2,          // capacity (default)
                "25 m²",   // size (default)
                image,
                available,
                "WiFi", "TV", "Amenity 1"
            );
        } catch (Exception e) {
            System.err.println("Error parsing room record: " + e.getMessage());
            return null;
        }
    }
}
