package com.example.fitnessapp.data.model;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;
import java.util.List;

@Entity(tableName = "workout_logs")
public class WorkoutLog {
    @PrimaryKey(autoGenerate = true)
    public int id;

    @ColumnInfo(name = "userId")
    public String userId;

    @ColumnInfo(name = "plan_name")
    public String planName;

    @ColumnInfo(name = "completed_at")
    public long completedAt;

    @ColumnInfo(name = "exercises_log")
    public List<ExerciseLog> exercisesLog;

    @ColumnInfo(name = "duration")
    public String duration;

    @ColumnInfo(name = "notes")
    public String notes;

    @ColumnInfo(name = "weight")
    public float weight;

    public WorkoutLog() {}

    @Ignore
    public WorkoutLog(String userId, String planName, long completedAt, String duration, String notes, float weight, List<ExerciseLog> exercisesLog) {
        this.userId = userId;
        this.planName = planName;
        this.completedAt = completedAt;
        this.duration = duration;
        this.notes = notes;
        this.weight = weight;
        this.exercisesLog = exercisesLog;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    public String getPlanName() { return planName; }
    public void setPlanName(String planName) { this.planName = planName; }
    public long getCompletedAt() { return completedAt; }
    public void setCompletedAt(long completedAt) { this.completedAt = completedAt; }
    public List<ExerciseLog> getExercisesLog() { return exercisesLog; }
    public void setExercisesLog(List<ExerciseLog> exercisesLog) { this.exercisesLog = exercisesLog; }
    public String getDuration() { return duration; }
    public void setDuration(String duration) { this.duration = duration; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    public float getWeight() { return weight; }
    public void setWeight(float weight) { this.weight = weight; }
}