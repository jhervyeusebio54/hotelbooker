package com.hotelbooker.util.service;

import com.hotelbooker.model.Payment;
import com.hotelbooker.util.FileHandler;

import java.io.IOException;
import java.util.*;

/**
 * PaymentService handles business logic for Payment CRUD operations.
 * Uses FileHandler to persist data to PAY00x.txt files (TRANSACTION FILES)
 */
public class PaymentService {
    private static final String PAYMENTS_INDEX = "Payments.txt"; // Master index file
    private static final int PAYMENT_ID_INDEX = 0; // First field is Payment ID

    /**
     * Create a new payment record
     * Format: PAY001, BK001, 5000, Cash
     */
    public static void createPayment(String id, String bookingId, int amount, String method) throws IOException {
        String record = String.format("%s, %s, %d, %s", id, bookingId, amount, method);
        FileHandler.appendRecord(PAYMENTS_INDEX, record);
        
        // Also create individual transaction file
        String filename = id + ".txt";
        FileHandler.appendRecord(filename, record);
    }

    /**
     * Read all payments
     */
    public static List<Payment> getAllPayments() throws IOException {
        List<Payment> payments = new ArrayList<>();
        List<String> records = FileHandler.readAllRecords(PAYMENTS_INDEX);

        for (String record : records) {
            Payment payment = parsePayment(record);
            if (payment != null) {
                payments.add(payment);
            }
        }
        return payments;
    }

    /**
     * Read a specific payment by ID
     */
    public static Payment getPaymentById(String id) throws IOException {
        String record = FileHandler.readRecord(PAYMENTS_INDEX, id, PAYMENT_ID_INDEX);
        return record != null ? parsePayment(record) : null;
    }

    /**
     * Update payment information
     */
    public static void updatePayment(String id, String bookingId, int amount, String method, String status) throws IOException {
        String newRecord = String.format("%s, %s, %d, %s, %s", id, bookingId, amount, method, status);
        FileHandler.updateRecord(PAYMENTS_INDEX, id, newRecord, PAYMENT_ID_INDEX);
        
        // Also update individual transaction file
        String filename = id + ".txt";
        try {
            FileHandler.clearFile(filename);
            FileHandler.appendRecord(filename, newRecord);
        } catch (IOException e) {
            System.err.println("Error updating payment transaction file: " + e.getMessage());
        }
    }

    /**
     * Delete a payment
     */
    public static void deletePayment(String id) throws IOException {
        FileHandler.deleteRecord(PAYMENTS_INDEX, id, PAYMENT_ID_INDEX);
    }

    /**
     * Parse a CSV record into a Payment object
     */
    private static Payment parsePayment(String record) {
        try {
            String[] parts = record.split(",\\s*");
            if (parts.length < 4) return null;

            String id = parts[0];
            String bookingId = parts[1];
            int amount = Integer.parseInt(parts[2]);
            String method = parts[3];
            String status = parts.length > 4 ? parts[4] : "Completed";

            return new Payment(id, bookingId, amount, method, "", status);
        } catch (Exception e) {
            System.err.println("Error parsing payment record: " + e.getMessage());
            return null;
        }
    }
}
