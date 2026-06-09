package com.example.fitnessapp.ui;

import android.app.AlertDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.fitnessapp.R;
import com.example.fitnessapp.data.adapter.PlansAdapter;
import com.example.fitnessapp.data.model.Exercise;
import com.example.fitnessapp.data.model.WorkoutPlan;
import com.example.fitnessapp.databinding.FragmentPlansBinding;
import com.example.fitnessapp.model.PlanViewModel;

import java.util.ArrayList;
import java.util.List;

public class PlansFragment extends Fragment implements
        PlansAdapter.OnPlanClickListener,
        PlansAdapter.OnPlanDeleteListener,
        PlansAdapter.OnPlanInfoListener {

    private FragmentPlansBinding binding;
    private PlanViewModel viewModel;
    private PlansAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentPlansBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(requireActivity()).get(PlanViewModel.class);

        setupRecyclerView();
        setupObservers();
        setupClickListeners();
    }

    private void setupRecyclerView() {
        adapter = new PlansAdapter(this, this, this);
        binding.recyclerPlans.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.recyclerPlans.setAdapter(adapter);
    }

    private void setupObservers() {
        // LiveData автоматически обновит список при изменении данных в Room
        viewModel.getPlans().observe(getViewLifecycleOwner(), this::updatePlansList);
    }

    private void updatePlansList(List<WorkoutPlan> plans) {
        if (plans == null || plans.isEmpty()) {
            adapter.setPlans(new ArrayList<>());
            Toast.makeText(requireContext(), "Нет планов. Создайте первый!", Toast.LENGTH_SHORT).show();
        } else {
            adapter.setPlans(plans);
        }
    }

    private void setupClickListeners() {
        View.OnClickListener addPlanClick = v -> NavHostFragment.findNavController(this)
                .navigate(R.id.action_plansFragment_to_createPlanFragment);

        binding.fabAddPlan.setOnClickListener(addPlanClick);
        binding.btnAddPlan.setOnClickListener(addPlanClick);
    }

    @Override
    public void onPlanClick(WorkoutPlan plan) {
        viewModel.setSelectedPlan(plan);
        Toast.makeText(requireContext(), "Выбран план: " + plan.getName(), Toast.LENGTH_SHORT).show();
        NavHostFragment.findNavController(this).navigate(R.id.diaryFragment);
    }

    @Override
    public void onPlanDelete(WorkoutPlan plan, int position) {
        new AlertDialog.Builder(requireContext())
                .setTitle("Удалить план")
                .setMessage("Вы уверены, что хотите удалить план \"" + plan.getName() + "\"?")
                .setPositiveButton("Удалить", (dialog, which) -> {
                    viewModel.deletePlan(plan);
                    Toast.makeText(requireContext(), "План удалён", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Отмена", null)
                .show();
    }

    @Override
    public void onPlanInfoClick(WorkoutPlan plan) {
        LinearLayout container = new LinearLayout(requireContext());
        container.setOrientation(LinearLayout.VERTICAL);
        int padding = (int) (16 * getResources().getDisplayMetrics().density);
        container.setPadding(padding, padding, padding, padding);

        if (plan.getExercises() != null && !plan.getExercises().isEmpty()) {
            for (Exercise exercise : plan.getExercises()) {
                TextView tvName = new TextView(requireContext());
                tvName.setText(exercise.getName());
                tvName.setTextSize(16f);
                tvName.setPadding(0, 0, 0, padding / 3);
                container.addView(tvName);

                TextView tvDetails = new TextView(requireContext());
                tvDetails.setText(exercise.getSets() + " подхода x " + exercise.getReps() + " повторений\n" + exercise.getDescription());
                tvDetails.setTextSize(14f);
                tvDetails.setPadding(0, 0, 0, padding / 3);
                container.addView(tvDetails);

                String videoUri = exercise.getVideoUri();
                if (videoUri != null && !videoUri.isEmpty()) {
                    Button btnPlay = new Button(requireContext());
                    btnPlay.setText("Просмотреть видео");
                    btnPlay.setOnClickListener(v -> playExerciseVideo(videoUri));
                    container.addView(btnPlay);
                } else {
                    TextView tvNoVideo = new TextView(requireContext());
                    tvNoVideo.setText("Видео не прикреплено");
                    tvNoVideo.setTextSize(12f);
                    tvNoVideo.setPadding(0, 0, 0, padding / 2);
                    container.addView(tvNoVideo);
                }
            }
        } else {
            TextView tvEmpty = new TextView(requireContext());
            tvEmpty.setText("Упражнения не заданы");
            container.addView(tvEmpty);
        }

        ScrollView scrollView = new ScrollView(requireContext());
        scrollView.addView(container);

        new AlertDialog.Builder(requireContext())
                .setTitle("Информация о плане")
                .setView(scrollView)
                .setPositiveButton("ОК", null)
                .show();
    }

    private void playExerciseVideo(String videoUri) {
        Intent intent = new Intent(requireContext(), VideoPlayerActivity.class);
        intent.putExtra(VideoPlayerActivity.EXTRA_VIDEO_URI, videoUri);
        startActivity(intent);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}