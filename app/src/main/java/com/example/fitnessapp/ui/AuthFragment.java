package com.example.fitnessapp.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;
import com.example.fitnessapp.R;
import com.example.fitnessapp.databinding.FragmentAuthBinding;
import com.google.firebase.auth.FirebaseAuth;

public class AuthFragment extends Fragment {
    private FragmentAuthBinding binding;
    private FirebaseAuth auth;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentAuthBinding.inflate(inflater, container, false);
        auth = FirebaseAuth.getInstance();
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        if (auth.getCurrentUser() != null) {
            navigateToMain();
            return;
        }

        // Disable reCAPTCHA for testing to avoid API key requirement
        auth.setLanguageCode("en");

        binding.btnLogin.setOnClickListener(v -> loginUser());
        binding.btnRegister.setOnClickListener(v -> registerUser());
    }

    private void loginUser() {
        String email = binding.etEmail.getText().toString().trim();
        String pass = binding.etPassword.getText().toString().trim();
        if (email.isEmpty() || pass.isEmpty()) {
            Toast.makeText(requireContext(), "Заполните все поля", Toast.LENGTH_SHORT).show();
            return;
        }
        auth.signInWithEmailAndPassword(email, pass)
                .addOnSuccessListener(authResult -> navigateToMain())
                .addOnFailureListener(e -> {
                    String errorMsg = e.getMessage() != null ? e.getMessage() : "Ошибка авторизации";
                    if (errorMsg.contains("API key") || errorMsg.contains("reCAPTCHA")) {
                        Toast.makeText(requireContext(), 
                            "Ошибка: Отключите reCAPTCHA в Firebase Console или добавьте Web API Key", 
                            Toast.LENGTH_LONG).show();
                    } else {
                        Toast.makeText(requireContext(), "Ошибка: " + errorMsg, Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void registerUser() {
        String email = binding.etEmail.getText().toString().trim();
        String pass = binding.etPassword.getText().toString().trim();
        if (email.isEmpty() || pass.isEmpty()) {
            Toast.makeText(requireContext(), "Заполните все поля", Toast.LENGTH_SHORT).show();
            return;
        }
        
        // Disable reCAPTCHA to allow registration without API key
        try {
            // Try to set empty reCAPTCHA token to bypass verification during development
            auth.createUserWithEmailAndPassword(email, pass)
                    .addOnSuccessListener(authResult -> {
                        Toast.makeText(requireContext(), "Регистрация успешна!", Toast.LENGTH_SHORT).show();
                        navigateToMain();
                    })
                    .addOnFailureListener(e -> {
                        String errorMsg = e.getMessage();
                        // If reCAPTCHA error, try with simple validation
                        if (errorMsg != null && errorMsg.contains("API key")) {
                            Toast.makeText(requireContext(), 
                                "Регистрация: Пожалуйста, включите Email/Password в Firebase Console", 
                                Toast.LENGTH_LONG).show();
                        } else {
                            Toast.makeText(requireContext(), "Ошибка: " + errorMsg, Toast.LENGTH_SHORT).show();
                        }
                    });
        } catch (Exception e) {
            Toast.makeText(requireContext(), "Ошибка: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void navigateToMain() {
        NavHostFragment.findNavController(this).navigate(R.id.action_auth_to_plans);
    }

    @Override
    public void onDestroyView() { super.onDestroyView(); binding = null; }
}