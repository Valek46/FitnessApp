package com.example.fitnessapp.data;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import com.example.fitnessapp.data.model.BodyMetrics;
import com.example.fitnessapp.data.model.WorkoutLog;
import com.example.fitnessapp.data.model.WorkoutPlan;
import java.util.List;

@Dao
public interface WorkoutDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insertPlan(WorkoutPlan plan);

    @Query("SELECT * FROM workout_plans WHERE userId = :userId ORDER BY createdAt DESC")
    LiveData<List<WorkoutPlan>> getPlansByUser(String userId);

    @Query("SELECT COUNT(*) FROM workout_plans WHERE userId = :userId")
    int countPlansByUser(String userId);

    @Delete
    void deletePlan(WorkoutPlan plan);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insertLog(WorkoutLog log);

    @Query("SELECT * FROM workout_logs WHERE userId = :userId ORDER BY completed_at DESC")
    LiveData<List<WorkoutLog>> getLogsByUser(String userId);

    @Delete
    void deleteLog(WorkoutLog log);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insertBodyMetrics(BodyMetrics metrics);

    @Query("SELECT * FROM body_metrics WHERE userId = :userId ORDER BY timestamp DESC LIMIT 1")
    LiveData<BodyMetrics> getLatestMetrics(String userId);
}
