package com.hotelbooker.controller;

import com.hotelbooker.model.Booking;
import com.hotelbooker.util.service.BookingService;

import java.io.IOException;
import java.util.List;

/**
 * BookingController handles user actions related to bookings.
 * Routes UI interactions to BookingService business logic.
 */
public class BookingController {

    /**
     * Handle booking creation from UI
     */
    public static void handleCreateBooking(String id, String guestId, String roomId, String checkInDate, String checkOutDate) {
        try {
            BookingService.createBooking(id, guestId, roomId, checkInDate, checkOutDate);
            System.out.println("Booking created successfully: " + id);
        } catch (IOException e) {
            System.err.println("Error creating booking: " + e.getMessage());
        }
    }

    /**
     * Handle booking retrieval
     */
    public static Booking handleGetBooking(String id) {
        try {
            return BookingService.getBookingById(id);
        } catch (IOException e) {
            System.err.println("Error retrieving booking: " + e.getMessage());
            return null;
        }
    }

    /**
     * Handle get all bookings
     */
    public static List<Booking> handleGetAllBookings() {
        try {
            return BookingService.getAllBookings();
        } catch (IOException e) {
            System.err.println("Error retrieving bookings: " + e.getMessage());
            return null;
        }
    }

    /**
     * Handle booking update
     */
    public static void handleUpdateBooking(String id, String guestId, String roomId, String checkInDate, String checkOutDate) {
        try {
            BookingService.updateBooking(id, guestId, roomId, checkInDate, checkOutDate);
            System.out.println("Booking updated successfully: " + id);
        } catch (IOException e) {
            System.err.println("Error updating booking: " + e.getMessage());
        }
    }

    /**
     * Handle booking deletion
     */
    public static void handleDeleteBooking(String id) {
        try {
            BookingService.deleteBooking(id);
            System.out.println("Booking deleted successfully: " + id);
        } catch (IOException e) {
            System.err.println("Error deleting booking: " + e.getMessage());
        }
    }
}
