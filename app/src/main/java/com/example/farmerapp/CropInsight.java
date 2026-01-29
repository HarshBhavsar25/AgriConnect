package com.example.farmerapp;

/** Simple class to hold a cropType and its average rate */
public class CropInsight {
    private String cropType;
    private double averageRate;

    public CropInsight(String cropType, double averageRate) {
        this.cropType = cropType;
        this.averageRate = averageRate;
    }

    public String getCropType() {
        return cropType;
    }

    public double getAverageRate() {
        return averageRate;
    }
}
