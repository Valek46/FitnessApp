package com.example.fitnessapp.model;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.fitnessapp.data.model.BodyMetrics;
import com.example.fitnessapp.data.model.WorkoutLog;
import com.example.fitnessapp.data.model.WorkoutPlan;
import com.example.fitnessapp.data.repository.WorkoutRepository;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import java.util.List;

public class PlanViewModel extends AndroidViewModel {

    private final WorkoutRepository repository;
    private final FirebaseAuth auth;

    private LiveData<List<WorkoutPlan>> plans;
    private LiveData<List<WorkoutLog>> logs;
    private LiveData<BodyMetrics> latestMetrics;
    private final MutableLiveData<WorkoutPlan> selectedPlan = new MutableLiveData<>();

    public PlanViewModel(@NonNull Application application) {
        super(application);
        repository = new WorkoutRepository(application.getApplicationContext());
        auth = FirebaseAuth.getInstance();
    }

    private String getCurrentUserId() {
        FirebaseUser user = auth.getCurrentUser();
        return user != null ? user.getUid() : "";
    }

    public LiveData<WorkoutPlan> getSelectedPlan() {
        return selectedPlan;
    }

    public void setSelectedPlan(WorkoutPlan plan) {
        selectedPlan.setValue(plan);
    }

    public LiveData<List<WorkoutPlan>> getPlans() {
        if (plans == null) {
            plans = repository.getPlans(getCurrentUserId());
        }
        return plans;
    }

    public LiveData<List<WorkoutLog>> getLogs() {
        if (logs == null) {
            logs = repository.getLogs(getCurrentUserId());
        }
        return logs;
    }

    public LiveData<BodyMetrics> getLatestMetrics() {
        if (latestMetrics == null) {
            latestMetrics = repository.getLatestMetrics(getCurrentUserId());
        }
        return latestMetrics;
    }

    public void insertPlan(WorkoutPlan plan) {
        if (plan == null) return;
        plan.setUserId(getCurrentUserId());
        repository.insertPlan(plan);
    }

    public void deletePlan(WorkoutPlan plan) {
        if (plan == null) return;
        repository.deletePlan(plan);
    }

    public void insertLog(WorkoutLog log) {
        if (log == null) return;
        log.setUserId(getCurrentUserId());
        repository.insertLog(log);
    }

    public void saveBodyMetrics(BodyMetrics metrics) {
        if (metrics == null) return;
        metrics.setUserId(getCurrentUserId());
        repository.insertBodyMetrics(metrics);
    }
}
