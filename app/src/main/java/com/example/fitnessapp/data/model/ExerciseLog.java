package com.example.fitnessapp.data.model;

public class ExerciseLog {
    private String exerciseName;
    private int completedSets;
    private int completedReps;

    public ExerciseLog() {}

    public ExerciseLog(String exerciseName, int completedSets, int completedReps) {
        this.exerciseName = exerciseName;
        this.completedSets = completedSets;
        this.completedReps = completedReps;
    }

    // Геттеры и сеттеры
    public String getExerciseName() { return exerciseName; }
    public void setExerciseName(String exerciseName) { this.exerciseName = exerciseName; }
    public int getCompletedSets() { return completedSets; }
    public void setCompletedSets(int completedSets) { this.completedSets = completedSets; }
    public int getCompletedReps() { return completedReps; }
    public void setCompletedReps(int completedReps) { this.completedReps = completedReps; }
}