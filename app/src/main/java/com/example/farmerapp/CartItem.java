package com.example.farmerapp;

import android.os.Parcel;
import android.os.Parcelable;

public class CartItem implements Parcelable {
    private String cropType;
    private String rate;
    private String quantity;
    private String cropImage;
    private String farmerEmail; // NEW

    public CartItem(String cropType, String rate, String quantity, String cropImage, String farmerEmail) {
        this.cropType = cropType;
        this.rate = rate;
        this.quantity = quantity;
        this.cropImage = cropImage;
        this.farmerEmail = farmerEmail;
    }

    // Constructor for Parcel
    protected CartItem(Parcel in) {
        cropType = in.readString();
        rate = in.readString();
        quantity = in.readString();
        cropImage = in.readString();
        farmerEmail = in.readString();
    }

    // Parcelable CREATOR
    public static final Creator<CartItem> CREATOR = new Creator<CartItem>() {
        @Override
        public CartItem createFromParcel(Parcel in) {
            return new CartItem(in);
        }

        @Override
        public CartItem[] newArray(int size) {
            return new CartItem[size];
        }
    };

    // Write object fields to Parcel
    @Override
    public void writeToParcel(Parcel parcel, int flags) {
        parcel.writeString(cropType);
        parcel.writeString(rate);
        parcel.writeString(quantity);
        parcel.writeString(cropImage);
        parcel.writeString(farmerEmail);
    }

    // REQUIRED by Parcelable interface
    @Override
    public int describeContents() {
        return 0;
    }

    public String getCropType() {
        return cropType;
    }

    public String getRate() {
        return rate;
    }

    public String getQuantity() {
        return quantity;
    }

    public String getCropImage() {
        return cropImage;
    }

    public String getFarmerEmail() {
        return farmerEmail;
    }
}
