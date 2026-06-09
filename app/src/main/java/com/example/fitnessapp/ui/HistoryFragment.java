package com.example.fitnessapp.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.fitnessapp.data.adapter.HistoryAdapter;
import com.example.fitnessapp.data.model.BodyMetrics;
import com.example.fitnessapp.data.model.WorkoutLog;
import com.example.fitnessapp.databinding.FragmentHistoryBinding;
import com.example.fitnessapp.model.PlanViewModel;

import java.util.ArrayList;
import java.util.List;

public class HistoryFragment extends Fragment {
    private FragmentHistoryBinding binding;
    private PlanViewModel planViewModel;
    private HistoryAdapter historyAdapter;
    private List<WorkoutLog> currentLogs = new ArrayList<>();
    private BodyMetrics currentMetrics;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentHistoryBinding.inflate(inflater, container, false);
        planViewModel = new ViewModelProvider(requireActivity()).get(PlanViewModel.class);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        setupRecyclerView();

        planViewModel.getLogs().observe(getViewLifecycleOwner(), logs -> {
            currentLogs = logs != null ? logs : new ArrayList<>();
            updateHistoryList(currentLogs);
            updateStats(currentMetrics, currentLogs.size());
        });

        planViewModel.getLatestMetrics().observe(getViewLifecycleOwner(), metrics -> {
            currentMetrics = metrics;
            updateStats(currentMetrics, currentLogs.size());
        });
    }

    private void setupRecyclerView() {
        historyAdapter = new HistoryAdapter();
        binding.recyclerHistory.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.recyclerHistory.setAdapter(historyAdapter);
    }

    private void updateHistoryList(List<WorkoutLog> logs) {
        if (logs == null || logs.isEmpty()) {
            binding.recyclerHistory.setVisibility(View.GONE);
            binding.tvEmpty.setVisibility(View.VISIBLE);
            historyAdapter.setLogs(new ArrayList<>());
        } else {
            binding.recyclerHistory.setVisibility(View.VISIBLE);
            binding.tvEmpty.setVisibility(View.GONE);
            historyAdapter.setLogs(logs);
        }
    }

    private void updateStats(BodyMetrics metrics, int count) {
        StringBuilder text = new StringBuilder();
        text.append("Всего тренировок: ").append(count).append("\n");
        if (metrics != null) {
            text.append("Последний вес: ").append(metrics.getWeight()).append(" кг");
            text.append(" • Жир: ").append(metrics.getFatPercentage()).append(" %");
            text.append(" • Талия: ").append(metrics.getWaistCircumference()).append(" см");
        } else {
            text.append("Параметры тела не сохранены");
        }
        binding.tvStats.setText(text.toString());
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
