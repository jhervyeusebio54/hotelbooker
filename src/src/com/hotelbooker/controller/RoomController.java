package com.hotelbooker.controller;

import com.hotelbooker.model.Room;
import com.hotelbooker.util.service.RoomService;

import java.io.IOException;
import java.util.List;

/**
 * RoomController handles user actions related to rooms.
 * Routes UI interactions to RoomService business logic.
 */
public class RoomController {

    /**
     * Handle room creation from UI
     */
    public static void handleCreateRoom(int id, String name, String type, int price, String status) {
        try {
            RoomService.createRoom(id, name, type, price, status);
            System.out.println("Room created successfully: R" + id);
        } catch (IOException e) {
            System.err.println("Error creating room: " + e.getMessage());
        }
    }

    /**
     * Handle room retrieval
     */
    public static Room handleGetRoom(int id) {
        try {
            return RoomService.getRoomById(id);
        } catch (IOException e) {
            System.err.println("Error retrieving room: " + e.getMessage());
            return null;
        }
    }

    /**
     * Handle get all rooms
     */
    public static List<Room> handleGetAllRooms() {
        try {
            return RoomService.getAllRooms();
        } catch (IOException e) {
            System.err.println("Error retrieving rooms: " + e.getMessage());
            return null;
        }
    }

    /**
     * Handle room update
     */
    public static void handleUpdateRoom(int id, String name, String type, int price, String status) {
        try {
            RoomService.updateRoom(id, name, type, price, status);
            System.out.println("Room updated successfully: R" + id);
        } catch (IOException e) {
            System.err.println("Error updating room: " + e.getMessage());
        }
    }

    /**
     * Handle room deletion
     */
    public static void handleDeleteRoom(int id) {
        try {
            RoomService.deleteRoom(id);
            System.out.println("Room deleted successfully: R" + id);
        } catch (IOException e) {
            System.err.println("Error deleting room: " + e.getMessage());
        }
    }
}
