package com.hotelbooker.model;

public class Guest {
    private String id;
    private String name;
    private String email;
    private String phone;
    private String joinDate;
    private int totalBookings;
    private double totalSpent;
    private String lastBooking;
    private String status;
    private String[][] bookingHistory; // [confNum, hotel, checkIn, checkOut, amount]

    public int getHistoryCount() {
        return bookingHistory == null ? 0 : bookingHistory.length;
    }

    public String[] getHistoryItem(int index) {
        if (bookingHistory != null && index >= 0 && index < bookingHistory.length) {
            return bookingHistory[index];
        }
        return null; // or empty array
    }

    public Guest(String id, String name, String email, String phone, String joinDate,
            int totalBookings, double totalSpent, String lastBooking, String status, String[]... history) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.joinDate = joinDate;
        this.totalBookings = totalBookings;
        this.totalSpent = totalSpent;
        this.lastBooking = lastBooking;
        this.status = status;
        this.bookingHistory = history;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getJoinDate() {
        return joinDate;
    }

    public void setJoinDate(String joinDate) {
        this.joinDate = joinDate;
    }

    public int getTotalBookings() {
        return totalBookings;
    }

    public void setTotalBookings(int totalBookings) {
        this.totalBookings = totalBookings;
    }

    public double getTotalSpent() {
        return totalSpent;
    }

    public void setTotalSpent(double totalSpent) {
        this.totalSpent = totalSpent;
    }

    public String getLastBooking() {
        return lastBooking;
    }

    public void setLastBooking(String lastBooking) {
        this.lastBooking = lastBooking;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String[][] getBookingHistory() {
        return bookingHistory;
    }

    public void setBookingHistory(String[][] bookingHistory) {
        this.bookingHistory = bookingHistory;
    }
}
