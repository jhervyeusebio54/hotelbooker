package com.hotelbooker.model;

/**
 * Payment entity representing a payment transaction.
 * This is a transaction file entity used in the file-based storage system.
 */
public class Payment {
    private String id;            // Payment ID (e.g., PAY001)
    private String bookingId;     // Reference to Booking (e.g., BK001)
    private int amount;           // Payment amount
    private String method;        // Payment method (Cash, Card, Check, etc.)
    private String date;          // Payment date
    private String status;        // Payment status (Pending, Completed, Failed)

    public Payment(String id, String bookingId, int amount, String method) {
        this(id, bookingId, amount, method, java.time.LocalDate.now().toString(), "Pending");
    }

    public Payment(String id, String bookingId, int amount, String method, String date, String status) {
        this.id = id;
        this.bookingId = bookingId;
        setAmount(amount);
        this.method = method;
        this.date = date;
        this.status = status;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getBookingId() {
        return bookingId;
    }

    public void setBookingId(String bookingId) {
        this.bookingId = bookingId;
    }

    public int getAmount() {
        return amount;
    }

    public void setAmount(int amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("Amount cannot be negative");
        }
        this.amount = amount;
    }

    public String getMethod() {
        return method;
    }

    public void setMethod(String method) {
        this.method = method;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
