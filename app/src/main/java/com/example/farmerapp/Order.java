package com.example.farmerapp;

public class Order {
    private String cropType;
    private String rate;
    private String quantityOrdered;
    private String cropImage;
    private String farmerEmail;
    private String buyerEmail;
    private String buyerPhone;
    private long timestamp;

    public Order() {
        // needed for Firestore
    }

    // Full constructor
    public Order(String cropType, String rate, String quantityOrdered, String cropImage,
                 String farmerEmail, String buyerEmail, String buyerPhone, long timestamp) {
        this.cropType = cropType;
        this.rate = rate;
        this.quantityOrdered = quantityOrdered;
        this.cropImage = cropImage;
        this.farmerEmail = farmerEmail;
        this.buyerEmail = buyerEmail;
        this.buyerPhone = buyerPhone;
        this.timestamp = timestamp;
    }

    // GETTERS
    public String getCropType() {
        return cropType;
    }

    public String getRate() {
        return rate;
    }

    public String getQuantityOrdered() {
        return quantityOrdered;
    }

    public String getCropImage() {
        return cropImage;
    }

    public String getFarmerEmail() {
        return farmerEmail;
    }

    public String getBuyerEmail() {
        return buyerEmail;
    }

    public String getBuyerPhone() {
        return buyerPhone;
    }

    public long getTimestamp() {
        return timestamp;
    }

    // optionally: setTimestamp(...), setRate(...), etc.
}
