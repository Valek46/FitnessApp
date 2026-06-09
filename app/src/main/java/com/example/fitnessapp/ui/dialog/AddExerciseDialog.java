package com.example.fitnessapp.ui.dialog;

import android.app.AlertDialog;
import android.app.Dialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;

import androidx.annotation.NonNull;
import androidx.fragment.app.DialogFragment;

import com.example.fitnessapp.R;
import com.example.fitnessapp.data.model.Exercise;

public class AddExerciseDialog extends DialogFragment {

    public interface OnExerciseAddedListener {
        void onExerciseAdded(Exercise exercise);
    }

    private OnExerciseAddedListener listener;

    @NonNull
    @Override
    public Dialog onCreateDialog(Bundle savedInstanceState) {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireActivity());

        View view = LayoutInflater.from(requireContext())
                .inflate(R.layout.dialog_add_exercise, null);

        EditText etExerciseName = view.findViewById(R.id.etExerciseName);
        EditText etExerciseDescription = view.findViewById(R.id.etExerciseDescription);
        EditText etSets = view.findViewById(R.id.etSets);
        EditText etReps = view.findViewById(R.id.etReps);

        builder.setTitle("Добавить упражнение")
                .setView(view)
                .setPositiveButton("Добавить", (dialog, which) -> {
                    String name = etExerciseName.getText().toString().trim();
                    String description = etExerciseDescription.getText().toString().trim();
                    int sets = parseInt(etSets.getText().toString());
                    int reps = parseInt(etReps.getText().toString());

                    if (!name.isEmpty() && sets > 0 && reps > 0) {
                        Exercise exercise = new Exercise(name, description, sets, reps);
                        if (listener != null) {
                            listener.onExerciseAdded(exercise);
                        }
                    }
                })
                .setNegativeButton("Отмена", (dialog, which) -> dialog.cancel());

        return builder.create();
    }

    private int parseInt(String value) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    public void setOnExerciseAddedListener(OnExerciseAddedListener listener) {
        this.listener = listener;
    }
}