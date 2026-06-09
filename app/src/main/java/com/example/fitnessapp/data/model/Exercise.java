package com.example.fitnessapp.data.model;

public class Exercise {
    private String id;
    private String name;
    private String description;
    private int sets;
    private int reps;
    private String videoUri;

    public Exercise() {}

    public Exercise(String name, String description, int sets, int reps) {
        this(name, description, sets, reps, null);
    }

    public Exercise(String name, String description, int sets, int reps, String videoUri) {
        this.name = name;
        this.description = description;
        this.sets = sets;
        this.reps = reps;
        this.videoUri = videoUri;
    }

    // Геттеры и сеттеры
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public int getSets() { return sets; }
    public void setSets(int sets) { this.sets = sets; }
    public int getReps() { return reps; }
    public void setReps(int reps) { this.reps = reps; }

    public String getVideoUri() { return videoUri; }
    public void setVideoUri(String videoUri) { this.videoUri = videoUri; }
}