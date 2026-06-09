package com.example.fitnessapp.ui;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.fitnessapp.data.adapter.ExercisesAdapter;
import com.example.fitnessapp.data.model.Exercise;
import com.example.fitnessapp.data.model.WorkoutPlan;
import com.example.fitnessapp.databinding.FragmentCreatePlanBinding;
import com.example.fitnessapp.model.PlanViewModel;

import java.util.ArrayList;
import java.util.List;

public class CreatePlanFragment extends Fragment {
    private FragmentCreatePlanBinding binding;
    private PlanViewModel planViewModel;
    private ExercisesAdapter exercisesAdapter;
    private final List<Exercise> exercisesList = new ArrayList<>();
    private ActivityResultLauncher<Intent> videoPickerLauncher;
    private String selectedVideoUri;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        videoPickerLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(), result -> {
                    if (result.getData() != null && result.getData().getData() != null) {
                        Uri uri = result.getData().getData();
                        selectedVideoUri = uri.toString();
                        int takeFlags = result.getData().getFlags() &
                                (Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
                        try {
                            requireActivity().getContentResolver().takePersistableUriPermission(uri, takeFlags);
                        } catch (SecurityException e) {
                            // Если взять persistable permission не удалось, всё равно сохраняем URI
                        }
                        binding.tvVideoSelected.setText("Видео выбрано");
                    }
                });

        binding = FragmentCreatePlanBinding.inflate(inflater, container, false);
        planViewModel = new ViewModelProvider(requireActivity()).get(PlanViewModel.class);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        setupRecyclerView();
        binding.btnSavePlan.setOnClickListener(v -> savePlan());
        binding.btnAddExercise.setOnClickListener(v -> addExercise());
        binding.btnSelectVideo.setOnClickListener(v -> openVideoChooser());
    }

    private void setupRecyclerView() {
        exercisesAdapter = new ExercisesAdapter();
        exercisesAdapter.setVideoClickListener(this::playExerciseVideo);
        binding.recyclerExercises.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.recyclerExercises.setAdapter(exercisesAdapter);
        updateExerciseListVisibility();
    }

    private void updateExerciseListVisibility() {
        boolean hasExercises = !exercisesList.isEmpty();
        binding.tvExercisesHeader.setVisibility(hasExercises ? View.VISIBLE : View.GONE);
        binding.recyclerExercises.setVisibility(hasExercises ? View.VISIBLE : View.GONE);
    }

    private void addExercise() {
        String name = binding.etExerciseName.getText().toString().trim();
        String description = binding.etExerciseDescription.getText().toString().trim();
        String sets = binding.etSets.getText().toString().trim();
        String reps = binding.etReps.getText().toString().trim();

        if (name.isEmpty() || sets.isEmpty() || reps.isEmpty()) {
            Toast.makeText(getContext(), "Заполните название, подходы и повторы", Toast.LENGTH_SHORT).show();
            return;
        }

        int setsCount;
        int repsCount;
        try {
            setsCount = Integer.parseInt(sets);
            repsCount = Integer.parseInt(reps);
        } catch (NumberFormatException e) {
            Toast.makeText(getContext(), "Неверный формат числа", Toast.LENGTH_SHORT).show();
            return;
        }

        Exercise exercise = new Exercise(name, description, setsCount, repsCount, selectedVideoUri);
        exercisesList.add(exercise);
        exercisesAdapter.setExercises(exercisesList);
        updateExerciseListVisibility();
        binding.etExerciseName.setText("");
        binding.etExerciseDescription.setText("");
        binding.etSets.setText("");
        binding.etReps.setText("");
        selectedVideoUri = null;
        binding.tvVideoSelected.setText("Видео не выбрано");
    }

    private void openVideoChooser() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("video/*");
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
        videoPickerLauncher.launch(intent);
    }

    private void playExerciseVideo(Exercise exercise) {
        if (exercise.getVideoUri() == null || exercise.getVideoUri().isEmpty()) {
            Toast.makeText(requireContext(), "Видео не добавлено к упражнению", Toast.LENGTH_SHORT).show();
            return;
        }
        
        Intent intent = new Intent(Intent.ACTION_VIEW);
        intent.setDataAndType(android.net.Uri.parse(exercise.getVideoUri()), "video/*");
        intent.setFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        try {
            startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(requireContext(), "Ошибка при открытии видео", Toast.LENGTH_SHORT).show();
        }
    }

    private void savePlan() {
        String planName = binding.etPlanName.getText().toString().trim();
        if (planName.isEmpty()) {
            Toast.makeText(getContext(), "Введите название плана", Toast.LENGTH_SHORT).show();
            return;
        }

        if (exercisesList.isEmpty()) {
            Toast.makeText(getContext(), "Добавьте хотя бы одно упражнение", Toast.LENGTH_SHORT).show();
            return;
        }

        WorkoutPlan plan = new WorkoutPlan(planName, exercisesList);
        planViewModel.insertPlan(plan);
        Toast.makeText(getContext(), "План сохранён", Toast.LENGTH_SHORT).show();
        NavHostFragment.findNavController(CreatePlanFragment.this).popBackStack();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
