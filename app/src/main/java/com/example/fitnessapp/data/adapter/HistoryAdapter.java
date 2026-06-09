package com.example.fitnessapp.data.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.fitnessapp.R;
import com.example.fitnessapp.data.model.WorkoutLog;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class HistoryAdapter extends RecyclerView.Adapter<HistoryAdapter.ViewHolder> {
    private List<WorkoutLog> logs = new ArrayList<>();

    public void setLogs(List<WorkoutLog> logs) {
        this.logs = logs != null ? logs : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_history, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.bind(logs.get(position));
    }

    @Override
    public int getItemCount() { return logs.size(); }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvPlanName, tvDate, tvWeight, tvExercises;
        ViewHolder(View itemView) {
            super(itemView);
            tvPlanName = itemView.findViewById(R.id.tvPlanName);
            tvDate = itemView.findViewById(R.id.tvDate);
            tvWeight = itemView.findViewById(R.id.tvWeight);
            tvExercises = itemView.findViewById(R.id.tvExercises);
        }
        void bind(WorkoutLog log) {
            tvPlanName.setText(log.getPlanName());
            SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault());
            tvDate.setText(sdf.format(new Date(log.getCompletedAt())));
            tvWeight.setText("Вес: " + log.getWeight() + " кг");
            int count = log.getExercisesLog() != null ? log.getExercisesLog().size() : 0;
            String details = count + " упражнений выполнено";
            if (log.getDuration() != null && !log.getDuration().isEmpty()) {
                details += " • " + log.getDuration() + " мин";
            }
            tvExercises.setText(details);
        }
    }
}