package com.example.fitnessapp.data.model;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

@Entity(tableName = "body_metrics")
public class BodyMetrics {
    @PrimaryKey(autoGenerate = true)
    private int id;

    @ColumnInfo(name = "userId")
    private String userId;

    @ColumnInfo(name = "weight")
    private float weight;

    @ColumnInfo(name = "fatPercentage")
    private float fatPercentage;

    @ColumnInfo(name = "waistCircumference")
    private float waistCircumference;

    @ColumnInfo(name = "height")
    private float height;

    @ColumnInfo(name = "bmi")
    private float bmi;

    @ColumnInfo(name = "timestamp")
    private long timestamp;

    public BodyMetrics() {
        this.timestamp = System.currentTimeMillis();
    }

    @Ignore
    public BodyMetrics(String userId, float weight, float fatPercentage, float waistCircumference, float height, float bmi) {
        this.userId = userId;
        this.weight = weight;
        this.fatPercentage = fatPercentage;
        this.waistCircumference = waistCircumference;
        this.height = height;
        this.bmi = bmi;
        this.timestamp = System.currentTimeMillis();
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public float getWeight() {
        return weight;
    }

    public void setWeight(float weight) {
        this.weight = weight;
    }

    public float getFatPercentage() {
        return fatPercentage;
    }

    public void setFatPercentage(float fatPercentage) {
        this.fatPercentage = fatPercentage;
    }

    public float getWaistCircumference() {
        return waistCircumference;
    }

    public void setWaistCircumference(float waistCircumference) {
        this.waistCircumference = waistCircumference;
    }

    public float getHeight() {
        return height;
    }

    public void setHeight(float height) {
        this.height = height;
    }

    public float getBmi() {
        return bmi;
    }

    public void setBmi(float bmi) {
        this.bmi = bmi;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }
}
