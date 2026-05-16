package com.hotelbooker.model;

public class Booking {
    private String id;
    private String guest;
    private String hotel;
    private String checkIn;
    private String status;
    private int amount;

    public Booking(String id, String guest, String hotel, String checkIn, String status, int amount) {
        this.id = id;
        this.guest = guest;
        this.hotel = hotel;
        this.checkIn = checkIn;
        this.status = status;
        setAmount(amount);
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getGuest() {
        return guest;
    }

    public void setGuest(String guest) {
        this.guest = guest;
    }

    public String getHotel() {
        return hotel;
    }

    public void setHotel(String hotel) {
        this.hotel = hotel;
    }

    public String getCheckIn() {
        return checkIn;
    }

    public void setCheckIn(String checkIn) {
        this.checkIn = checkIn;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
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
}
