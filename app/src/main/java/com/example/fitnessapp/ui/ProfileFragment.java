package com.example.fitnessapp.ui;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;

import com.example.fitnessapp.R;
import java.util.Locale;
import com.example.fitnessapp.data.model.BodyMetrics;
import com.example.fitnessapp.databinding.FragmentProfileBinding;
import com.example.fitnessapp.model.PlanViewModel;
import com.google.firebase.auth.FirebaseAuth;

public class ProfileFragment extends Fragment {
    private FragmentProfileBinding binding;
    private PlanViewModel viewModel;
    private FirebaseAuth auth;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentProfileBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(requireActivity()).get(PlanViewModel.class);
        auth = FirebaseAuth.getInstance();

        setupUI();
        setupObservers();
        setupClickListeners();
    }

    private void setupUI() {
        String userEmail = auth.getCurrentUser() != null ? auth.getCurrentUser().getEmail() : "Неизвестный пользователь";
        binding.tvUserEmail.setText("Email: " + userEmail);
    }

    private void setupObservers() {
        viewModel.getLatestMetrics().observe(getViewLifecycleOwner(), metrics -> {
            if (metrics == null) {
                binding.tvMetrics.setText("Параметры тела не сохранены");
            } else {
                binding.tvMetrics.setText("Вес: " + metrics.getWeight() + " кг\n" +
                        "Рост: " + metrics.getHeight() + " см\n" +
                        "ИМТ: " + String.format(Locale.getDefault(), "%.1f", metrics.getBmi()) + "\n" +
                        "Жир: " + metrics.getFatPercentage() + " %\n" +
                        "Талия: " + metrics.getWaistCircumference() + " см");
            }
        });
    }

    private void setupClickListeners() {
        binding.btnLogout.setOnClickListener(v -> confirmLogout());
    }

    private void confirmLogout() {
        new AlertDialog.Builder(requireContext())
                .setTitle("Выход из аккаунта")
                .setMessage("Вы действительно хотите выйти?")
                .setPositiveButton("Да", (dialog, which) -> logout())
                .setNegativeButton("Отмена", null)
                .show();
    }

    private void logout() {
        auth.signOut();
        Toast.makeText(requireContext(), "Вы вышли из аккаунта", Toast.LENGTH_SHORT).show();
        NavHostFragment.findNavController(this).navigate(R.id.action_profile_to_auth);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
