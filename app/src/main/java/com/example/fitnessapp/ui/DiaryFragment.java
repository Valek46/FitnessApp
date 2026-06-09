package com.example.fitnessapp.ui;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.fitnessapp.data.model.BodyMetrics;
import com.example.fitnessapp.data.model.Exercise;
import com.example.fitnessapp.data.model.ExerciseLog;
import com.example.fitnessapp.data.model.WorkoutLog;
import com.example.fitnessapp.data.model.WorkoutPlan;
import com.example.fitnessapp.databinding.FragmentDiaryBinding;
import com.example.fitnessapp.model.PlanViewModel;
import com.example.fitnessapp.notification.ReminderUtils;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class DiaryFragment extends Fragment {
    private FragmentDiaryBinding binding;
    private PlanViewModel planViewModel;
    private WorkoutPlan selectedPlan;
    private long selectedWorkoutDate;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentDiaryBinding.inflate(inflater, container, false);
        planViewModel = new ViewModelProvider(requireActivity()).get(PlanViewModel.class);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        selectedWorkoutDate = System.currentTimeMillis();
        updateSelectedDateText(selectedWorkoutDate);

        planViewModel.getSelectedPlan().observe(getViewLifecycleOwner(), plan -> {
            selectedPlan = plan;
            if (plan != null) {
                binding.tvSelectedPlan.setText("Выбранный план: " + plan.getName());
                int count = plan.getExercises() != null ? plan.getExercises().size() : 0;
                binding.tvPlanInfo.setText(count + " упражнений");
            } else {
                binding.tvSelectedPlan.setText("План не выбран");
                binding.tvPlanInfo.setText("Выберите план на вкладке Планы");
            }
        });

        binding.btnSelectDate.setOnClickListener(v -> showDatePicker());
        binding.btnLogWorkout.setOnClickListener(v -> logWorkout());
        binding.btnSaveMetrics.setOnClickListener(v -> saveBodyMetrics());
        binding.btnScheduleReminder.setOnClickListener(v -> scheduleReminder());
    }

    private void logWorkout() {
        if (selectedPlan == null) {
            Toast.makeText(requireContext(), "Сначала выберите план", Toast.LENGTH_SHORT).show();
            return;
        }

        String duration = binding.etDuration.getText().toString().trim();
        String notes = binding.etNotes.getText().toString().trim();

        if (duration.isEmpty()) {
            Toast.makeText(requireContext(), "Введите длительность тренировки", Toast.LENGTH_SHORT).show();
            return;
        }

        String weightText = binding.etWeight.getText().toString().trim();
        if (weightText.isEmpty()) {
            Toast.makeText(requireContext(), "Введите текущий вес для записи тренировки", Toast.LENGTH_SHORT).show();
            return;
        }

        float workoutWeight;
        try {
            workoutWeight = Float.parseFloat(weightText);
        } catch (NumberFormatException e) {
            Toast.makeText(requireContext(), "Неверный формат веса", Toast.LENGTH_SHORT).show();
            return;
        }

        List<ExerciseLog> exerciseLogs = convertExercisesToLog(selectedPlan.getExercises());
        WorkoutLog log = new WorkoutLog("", selectedPlan.getName(), selectedWorkoutDate, duration, notes, workoutWeight, exerciseLogs);
        planViewModel.insertLog(log);

        binding.etDuration.setText("");
        binding.etNotes.setText("");
        Toast.makeText(requireContext(), "Тренировка записана", Toast.LENGTH_SHORT).show();
    }

    private List<ExerciseLog> convertExercisesToLog(List<Exercise> exercises) {
        List<ExerciseLog> result = new ArrayList<>();
        if (exercises == null) {
            return result;
        }
        for (Exercise exercise : exercises) {
            if (exercise != null) {
                result.add(new ExerciseLog(exercise.getName(), exercise.getSets(), exercise.getReps()));
            }
        }
        return result;
    }

    private void saveBodyMetrics() {
        String weightText = binding.etWeight.getText().toString().trim();
        String fatText = binding.etFatPercentage.getText().toString().trim();
        String waistText = binding.etWaist.getText().toString().trim();

        if (weightText.isEmpty()) {
            Toast.makeText(requireContext(), "Введите вес", Toast.LENGTH_SHORT).show();
            return;
        }

        float weight;
        float fat;
        float waist;
        try {
            weight = Float.parseFloat(weightText);
            fat = fatText.isEmpty() ? 0f : Float.parseFloat(fatText);
            waist = waistText.isEmpty() ? 0f : Float.parseFloat(waistText);
        } catch (NumberFormatException e) {
            Toast.makeText(requireContext(), "Неверный формат чисел", Toast.LENGTH_SHORT).show();
            return;
        }

        String heightText = binding.etHeight.getText().toString().trim();
        if (heightText.isEmpty()) {
            Toast.makeText(requireContext(), "Введите рост", Toast.LENGTH_SHORT).show();
            return;
        }

        float height;
        try {
            height = Float.parseFloat(heightText);
        } catch (NumberFormatException e) {
            Toast.makeText(requireContext(), "Неверный формат роста", Toast.LENGTH_SHORT).show();
            return;
        }

        if (height <= 0) {
            Toast.makeText(requireContext(), "Рост должен быть положительным", Toast.LENGTH_SHORT).show();
            return;
        }

        float bmi = weight / ((height / 100f) * (height / 100f));
        BodyMetrics metrics = new BodyMetrics("", weight, fat, waist, height, bmi);
        planViewModel.saveBodyMetrics(metrics);

        binding.etWeight.setText("");
        binding.etHeight.setText("");
        binding.etFatPercentage.setText("");
        binding.etWaist.setText("");
        binding.tvBmiValue.setText(String.format(Locale.getDefault(), "ИМТ: %.1f", bmi));
        Toast.makeText(requireContext(), "Параметры тела сохранены", Toast.LENGTH_SHORT).show();
    }

    private void scheduleReminder() {
        String planName = selectedPlan != null ? selectedPlan.getName() : "тренировка";
        ReminderUtils.scheduleWorkoutReminderInOneDay(requireContext(), planName);
        Toast.makeText(requireContext(), "Напоминание установлено на завтра", Toast.LENGTH_SHORT).show();
    }

    private void showDatePicker() {
        Calendar calendar = Calendar.getInstance();
        calendar.setTimeInMillis(selectedWorkoutDate);
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog dialog = new DatePickerDialog(requireContext(), (view, year1, month1, dayOfMonth) -> {
            Calendar selected = Calendar.getInstance();
            selected.set(year1, month1, dayOfMonth, 0, 0, 0);
            selected.set(Calendar.MILLISECOND, 0);
            selectedWorkoutDate = selected.getTimeInMillis();
            updateSelectedDateText(selectedWorkoutDate);
        }, year, month, day);
        dialog.show();
    }

    private void updateSelectedDateText(long dateMillis) {
        SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy", Locale.getDefault());
        binding.tvSelectedDate.setText("Дата: " + sdf.format(new Date(dateMillis)));
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
