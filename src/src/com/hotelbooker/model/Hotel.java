package com.hotelbooker.model;

public class Hotel {
    private int id;
    private String name;
    private String location;
    private double rating;
    private int reviews;
    private int price;
    private String imageFileName;
    private String[] amenities;

    /**
     * @param imageFileName filename stored in data/images (e.g. "hotel1.jpg").
     *                      if null or empty, placeholder.jpg will be used.
     */
    public Hotel(int id, String name, String location, double rating, int reviews, int price, String imageFileName, String... amenities) {
        this.id = id;
        this.name = name;
        this.location = location;
        setRating(rating);
        this.reviews = reviews;
        setPrice(price);
        setImageFileName(imageFileName);
        this.amenities = amenities;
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

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public double getRating() {
        return rating;
    }

    public void setRating(double rating) {
        if (rating < 0.0 || rating > 5.0) {
            throw new IllegalArgumentException("Rating must be between 0 and 5");
        }
        this.rating = rating;
    }

    public int getReviews() {
        return reviews;
    }

    public void setReviews(int reviews) {
        if (reviews < 0) {
            throw new IllegalArgumentException("Reviews cannot be negative");
        }
        this.reviews = reviews;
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

    public String[] getAmenities() {
        return amenities;
    }

    public void setAmenities(String[] amenities) {
        this.amenities = amenities;
    }

    public String getImageFileName() {
        return imageFileName;
    }

    public void setImageFileName(String imageFileName) {
        if (imageFileName == null || imageFileName.isBlank()) {
            this.imageFileName = "placeholder.jpg";
        } else {
            this.imageFileName = imageFileName;
        }
    }

    // backwards compatibility helpers (deprecated)
    @Deprecated
    public String getImageUrl() {
        // alias for old callers
        return getImageFileName();
    }

    @Deprecated
    public void setImageUrl(String imageUrl) {
        setImageFileName(imageUrl);
    }
}
