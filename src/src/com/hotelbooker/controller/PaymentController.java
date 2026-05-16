package com.hotelbooker.controller;

import com.hotelbooker.model.Payment;
import com.hotelbooker.util.service.PaymentService;

import java.io.IOException;
import java.util.List;

/**
 * PaymentController handles user actions related to payments.
 * Routes UI interactions to PaymentService business logic.
 */
public class PaymentController {

    /**
     * Handle payment creation from UI
     */
    public static void handleCreatePayment(String id, String bookingId, int amount, String method) {
        try {
            PaymentService.createPayment(id, bookingId, amount, method);
            System.out.println("Payment created successfully: " + id);
        } catch (IOException e) {
            System.err.println("Error creating payment: " + e.getMessage());
        }
    }

    /**
     * Handle payment retrieval
     */
    public static Payment handleGetPayment(String id) {
        try {
            return PaymentService.getPaymentById(id);
        } catch (IOException e) {
            System.err.println("Error retrieving payment: " + e.getMessage());
            return null;
        }
    }

    /**
     * Handle get all payments
     */
    public static List<Payment> handleGetAllPayments() {
        try {
            return PaymentService.getAllPayments();
        } catch (IOException e) {
            System.err.println("Error retrieving payments: " + e.getMessage());
            return null;
        }
    }

    /**
     * Handle payment update
     */
    public static void handleUpdatePayment(String id, String bookingId, int amount, String method, String status) {
        try {
            PaymentService.updatePayment(id, bookingId, amount, method, status);
            System.out.println("Payment updated successfully: " + id);
        } catch (IOException e) {
            System.err.println("Error updating payment: " + e.getMessage());
        }
    }

    /**
     * Handle payment deletion
     */
    public static void handleDeletePayment(String id) {
        try {
            PaymentService.deletePayment(id);
            System.out.println("Payment deleted successfully: " + id);
        } catch (IOException e) {
            System.err.println("Error deleting payment: " + e.getMessage());
        }
    }
}
