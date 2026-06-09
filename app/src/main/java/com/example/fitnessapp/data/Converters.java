package com.example.fitnessapp.data;

import androidx.room.TypeConverter;
import com.example.fitnessapp.data.model.Exercise;
import com.example.fitnessapp.data.model.ExerciseLog;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.lang.reflect.Type;
import java.util.List;

public class Converters {
    private static final Gson gson = new Gson();

    @TypeConverter
    public static String fromExerciseList(List<Exercise> list) {
        return list == null ? null : gson.toJson(list);
    }

    @TypeConverter
    public static List<Exercise> toExerciseList(String json) {
        Type type = new TypeToken<List<Exercise>>(){}.getType();
        return json == null ? null : gson.fromJson(json, type);
    }

    @TypeConverter
    public static String fromLogList(List<ExerciseLog> list) {
        return list == null ? null : gson.toJson(list);
    }

    @TypeConverter
    public static List<ExerciseLog> toLogList(String json) {
        Type type = new TypeToken<List<ExerciseLog>>(){}.getType();
        return json == null ? null : gson.fromJson(json, type);
    }
}