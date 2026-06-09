package com.example.fitnessapp.notification;

import android.content.Context;

import androidx.work.Data;
import androidx.work.ExistingWorkPolicy;
import androidx.work.OneTimeWorkRequest;
import androidx.work.WorkManager;

import java.util.concurrent.TimeUnit;

public class ReminderUtils {
    public static void scheduleWorkoutReminder(Context context, long delayMillis, String planName) {
        Data inputData = new Data.Builder()
                .putString("PLAN_NAME", planName != null ? planName : "")
                .build();

        OneTimeWorkRequest request = new OneTimeWorkRequest.Builder(ReminderWorker.class)
                .setInitialDelay(delayMillis, TimeUnit.MILLISECONDS)
                .setInputData(inputData)
                .build();

        WorkManager.getInstance(context)
                .enqueueUniqueWork("workout_reminder", ExistingWorkPolicy.REPLACE, request);
    }

    public static void scheduleWorkoutReminderInOneDay(Context context, String planName) {
        scheduleWorkoutReminder(context, TimeUnit.DAYS.toMillis(1), planName);
    }
}
