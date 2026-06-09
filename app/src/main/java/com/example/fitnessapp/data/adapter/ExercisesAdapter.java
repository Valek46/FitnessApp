package com.example.fitnessapp.data.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.fitnessapp.R;
import com.example.fitnessapp.data.model.Exercise;

import java.util.ArrayList;
import java.util.List;

public class ExercisesAdapter extends RecyclerView.Adapter<ExercisesAdapter.ExerciseViewHolder> {

    public interface OnExerciseVideoClickListener {
        void onPlayVideoClick(Exercise exercise);
    }

    private List<Exercise> exercises = new ArrayList<>();
    private OnExerciseVideoClickListener videoClickListener;

    public void setExercises(List<Exercise> exercises) {
        this.exercises = exercises != null ? exercises : new ArrayList<>();
        notifyDataSetChanged();
    }

    public void setVideoClickListener(OnExerciseVideoClickListener listener) {
        this.videoClickListener = listener;
    }

    @NonNull
    @Override
    public ExerciseViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_exercise, parent, false);
        return new ExerciseViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ExerciseViewHolder holder, int position) {
        holder.bind(exercises.get(position), videoClickListener);
    }

    @Override
    public int getItemCount() {
        return exercises.size();
    }

    static class ExerciseViewHolder extends RecyclerView.ViewHolder {
        private final TextView tvExerciseName;
        private final TextView tvExerciseDetails;
        private final TextView tvExerciseDescription;
        private final TextView tvExerciseVideo;
        private final Button btnPlayVideo;

        public ExerciseViewHolder(@NonNull View itemView) {
            super(itemView);
            tvExerciseName = itemView.findViewById(R.id.tvExerciseName);
            tvExerciseDetails = itemView.findViewById(R.id.tvExerciseDetails);
            tvExerciseDescription = itemView.findViewById(R.id.tvExerciseDescription);
            tvExerciseVideo = itemView.findViewById(R.id.tvExerciseVideo);
            btnPlayVideo = itemView.findViewById(R.id.btnPlayVideo);
        }

        public void bind(Exercise exercise, OnExerciseVideoClickListener listener) {
            tvExerciseName.setText(exercise.getName());
            tvExerciseDetails.setText(exercise.getSets() + " подхода x " +
                    exercise.getReps() + " повторений");
            tvExerciseDescription.setText(exercise.getDescription());
            String videoLabel = (exercise.getVideoUri() != null && !exercise.getVideoUri().isEmpty())
                    ? "Видео прикреплено" : "Видео не добавлено";
            tvExerciseVideo.setText(videoLabel);

            boolean hasVideo = exercise.getVideoUri() != null && !exercise.getVideoUri().isEmpty();
            btnPlayVideo.setEnabled(hasVideo);
            btnPlayVideo.setAlpha(hasVideo ? 1f : 0.5f);

            if (hasVideo && listener != null) {
                btnPlayVideo.setOnClickListener(v -> listener.onPlayVideoClick(exercise));
            }
        }
    }
}