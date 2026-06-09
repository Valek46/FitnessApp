package com.example.fitnessapp.data.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.fitnessapp.R;
import com.example.fitnessapp.data.model.WorkoutPlan;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class PlansAdapter extends RecyclerView.Adapter<PlansAdapter.ViewHolder> {

    private List<WorkoutPlan> plans = new ArrayList<>();
    private OnPlanClickListener clickListener;
    private OnPlanDeleteListener deleteListener;
    private OnPlanInfoListener infoListener;

    public interface OnPlanClickListener {
        void onPlanClick(WorkoutPlan plan);
    }

    public interface OnPlanDeleteListener {
        void onPlanDelete(WorkoutPlan plan, int position);
    }

    public interface OnPlanInfoListener {
        void onPlanInfoClick(WorkoutPlan plan);
    }

    public PlansAdapter(OnPlanClickListener clickListener, OnPlanDeleteListener deleteListener, OnPlanInfoListener infoListener) {
        this.clickListener = clickListener;
        this.deleteListener = deleteListener;
        this.infoListener = infoListener;
    }

    public void setPlans(List<WorkoutPlan> plans) {
        this.plans = plans != null ? new ArrayList<>(plans) : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_plan, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        if (position < 0 || position >= plans.size()) {
            return;
        }

        WorkoutPlan plan = plans.get(position);
        if (plan != null) {
            holder.bind(plan, position);
        }
    }

    @Override
    public int getItemCount() {
        return plans.size();
    }

    // ✅ Метод удаления плана — ВСЕГДА внутри класса, но вне других методов
    public void removePlan(WorkoutPlan plan) {
        if (plan == null || plans.isEmpty()) {
            return;
        }

        int position = plans.indexOf(plan);
        if (position != -1 && position < plans.size()) {
            plans.remove(position);
            notifyItemRemoved(position);
            notifyItemRangeChanged(position, plans.size());
        }
    }

    // ✅ ViewHolder — внутренний класс
    class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvPlanName, tvDate, tvExercisesCount;
        ImageButton btnDelete, btnInfo;

        ViewHolder(View itemView) {
            super(itemView);
            tvPlanName = itemView.findViewById(R.id.tvPlanName);
            tvDate = itemView.findViewById(R.id.tvDate);
            tvExercisesCount = itemView.findViewById(R.id.tvExercisesCount);
            btnDelete = itemView.findViewById(R.id.btnDelete);
            btnInfo = itemView.findViewById(R.id.btnInfo);
        }

        void bind(WorkoutPlan plan, int position) {
            tvPlanName.setText(plan.getName() != null ? plan.getName() : "Без названия");

            SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy", Locale.getDefault());
            tvDate.setText(sdf.format(new Date(plan.getCreatedAt())));

            int count = plan.getExercises() != null ? plan.getExercises().size() : 0;
            tvExercisesCount.setText(count + " упражнений");

            itemView.setOnClickListener(v -> {
                if (clickListener != null && position < plans.size()) {
                    clickListener.onPlanClick(plans.get(position));
                }
            });

            btnInfo.setOnClickListener(v -> {
                if (infoListener != null && position < plans.size()) {
                    infoListener.onPlanInfoClick(plans.get(position));
                }
            });

            btnDelete.setOnClickListener(v -> {
                if (deleteListener != null && position < plans.size()) {
                    deleteListener.onPlanDelete(plans.get(position), position);
                }
            });
        }
    }
} // ✅ Закрывающая скобка класса PlansAdapter — ОДНА в конце файла