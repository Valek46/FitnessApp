package com.example.fitnessapp.data.model;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;
import java.util.List;
import java.util.ArrayList;

@Entity(tableName = "workout_plans")
public class WorkoutPlan {
    @PrimaryKey(autoGenerate = true)
    private int id;

    @ColumnInfo(name = "name")
    private String name;

    @ColumnInfo(name = "userId")
    private String userId;

    @ColumnInfo(name = "exercises")
    private List<Exercise> exercises;

    @ColumnInfo(name = "createdAt")
    private long createdAt;

    public WorkoutPlan() {
        this.exercises = new ArrayList<>();
        this.createdAt = System.currentTimeMillis();
    }

    @Ignore
    public WorkoutPlan(String name, List<Exercise> exercises) {
        this.name = name;
        this.exercises = exercises != null ? exercises : new ArrayList<>();
        this.userId = "";
        this.createdAt = System.currentTimeMillis();
    }

    @Ignore
    public WorkoutPlan(String name, String userId, List<Exercise> exercises, long createdAt) {
        this.name = name;
        this.userId = userId;
        this.exercises = exercises != null ? exercises : new ArrayList<>();
        this.createdAt = createdAt;
    }

    // Геттеры и сеттеры
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getName() { return name != null ? name : ""; }
    public void setName(String name) { this.name = name; }
    public String getUserId() { return userId != null ? userId : ""; }
    public void setUserId(String userId) { this.userId = userId; }
    public List<Exercise> getExercises() { return exercises != null ? exercises : new ArrayList<>(); }
    public void setExercises(List<Exercise> exercises) { this.exercises = exercises != null ? exercises : new ArrayList<>(); }
    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }
}
