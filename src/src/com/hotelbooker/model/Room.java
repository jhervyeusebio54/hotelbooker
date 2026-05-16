package com.hotelbooker.model;

public class Room {
    private int id;
    private String name;
    private String description;
    private int price;
    private int capacity;
    private String size;
    private String imageFileName; // new field for room image
    private int available;
    private String[] features;

    /**
     * @param imageFileName name of the image file residing in data/images (e.g. "room1.jpg").
     *                      can be null or blank, placeholder will be used.
     */
    public Room(int id, String name, String description, int price, int capacity, String size,
            String imageFileName, int available,
            String... features) {
        this.id = id;
        this.name = name;
        this.description = description;
        setPrice(price);
        this.capacity = capacity;
        this.size = size;
        this.imageFileName = imageFileName;
        this.available = available;
        this.features = features;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public int getPrice() {
        return price;
    }

    public void setPrice(int price) {
        if (price < 0) {
            throw new IllegalArgumentException("Price cannot be negative");
        }
        this.price = price;
    }

    public int getCapacity() {
        return capacity;
    }

    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }

    public String getSize() {
        return size;
    }

    public void setSize(String size) {
        this.size = size;
    }

    public int getAvailable() {
        return available;
    }

    public void setAvailable(int available) {
        this.available = available;
    }

    public String[] getFeatures() {
        return features;
    }

    public void setFeatures(String[] features) {
        this.features = features;
    }

    // ---- new image getter/setter ------------------------------------------------
    public String getImageFileName() {
        return imageFileName;
    }

    public void setImageFileName(String imageFileName) {
        this.imageFileName = imageFileName;
    }
}
