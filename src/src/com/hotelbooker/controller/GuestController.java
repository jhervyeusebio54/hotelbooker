package com.hotelbooker.controller;

import com.hotelbooker.model.Guest;
import com.hotelbooker.util.service.GuestService;

import java.io.IOException;
import java.util.List;

/**
 * GuestController handles user actions related to guests.
 * Routes UI interactions to GuestService business logic.
 */
public class GuestController {

    /**
     * Handle guest creation from UI
     */
    public static void handleCreateGuest(String id, String name, String age, String address, String phone) {
        try {
            GuestService.createGuest(id, name, age, address, phone);
            System.out.println("Guest created successfully: " + id);
        } catch (IOException e) {
            System.err.println("Error creating guest: " + e.getMessage());
        }
    }

    /**
     * Handle guest retrieval
     */
    public static Guest handleGetGuest(String id) {
        try {
            return GuestService.getGuestById(id);
        } catch (IOException e) {
            System.err.println("Error retrieving guest: " + e.getMessage());
            return null;
        }
    }

    /**
     * Handle get all guests
     */
    public static List<Guest> handleGetAllGuests() {
        try {
            return GuestService.getAllGuests();
        } catch (IOException e) {
            System.err.println("Error retrieving guests: " + e.getMessage());
            return null;
        }
    }

    /**
     * Handle guest update
     */
    public static void handleUpdateGuest(String id, String name, String age, String address, String phone) {
        try {
            GuestService.updateGuest(id, name, age, address, phone);
            System.out.println("Guest updated successfully: " + id);
        } catch (IOException e) {
            System.err.println("Error updating guest: " + e.getMessage());
        }
    }

    /**
     * Handle guest deletion
     */
    public static void handleDeleteGuest(String id) {
        try {
            GuestService.deleteGuest(id);
            System.out.println("Guest deleted successfully: " + id);
        } catch (IOException e) {
            System.err.println("Error deleting guest: " + e.getMessage());
        }
    }
}
