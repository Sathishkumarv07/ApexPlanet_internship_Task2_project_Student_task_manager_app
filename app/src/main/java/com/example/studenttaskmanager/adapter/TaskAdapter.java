package com.example.studenttaskmanager.adapter;

import android.content.Context;
import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.studenttaskmanager.R;
import com.example.studenttaskmanager.model.Task;

import java.util.ArrayList;
import java.util.List;

public class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.TaskViewHolder> {

    public interface OnTaskActionListener {
        void onTaskClick(Task task);
        void onTaskToggleComplete(Task task, boolean isCompleted);
        void onTaskEdit(Task task);
        void onTaskDelete(Task task);
    }

    private final Context context;
    private List<Task> taskList = new ArrayList<>();
    private final OnTaskActionListener listener;

    public TaskAdapter(Context context, OnTaskActionListener listener) {
        this.context = context;
        this.listener = listener;
    }

    public void setTasks(List<Task> tasks) {
        this.taskList = tasks != null ? tasks : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public TaskViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_task, parent, false);
        return new TaskViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TaskViewHolder holder, int position) {
        Task task = taskList.get(position);
        holder.bind(task);
    }

    @Override
    public int getItemCount() {
        return taskList.size();
    }

    class TaskViewHolder extends RecyclerView.ViewHolder {
        private final CheckBox cbComplete;
        private final TextView tvTaskTitle;
        private final ImageView ivCategoryIcon;
        private final TextView tvCategoryLabel;
        private final TextView tvDueDateLabel;
        private final TextView tvPriorityBadge;
        private final TextView tvSubjectBadge;
        private final ImageView btnEditTask;
        private final ImageView btnDeleteTask;

        public TaskViewHolder(@NonNull View itemView) {
            super(itemView);
            cbComplete = itemView.findViewById(R.id.cbComplete);
            tvTaskTitle = itemView.findViewById(R.id.tvTaskTitle);
            ivCategoryIcon = itemView.findViewById(R.id.ivCategoryIcon);
            tvCategoryLabel = itemView.findViewById(R.id.tvCategoryLabel);
            tvDueDateLabel = itemView.findViewById(R.id.tvDueDateLabel);
            tvPriorityBadge = itemView.findViewById(R.id.tvPriorityBadge);
            tvSubjectBadge = itemView.findViewById(R.id.tvSubjectBadge);
            btnEditTask = itemView.findViewById(R.id.btnEditTask);
            btnDeleteTask = itemView.findViewById(R.id.btnDeleteTask);
        }

        public void bind(Task task) {
            tvTaskTitle.setText(task.getTitle());

            // Strikethrough style for completed tasks
            if (task.isCompleted()) {
                tvTaskTitle.setPaintFlags(tvTaskTitle.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
                tvTaskTitle.setTextColor(ContextCompat.getColor(context, R.color.on_surface_subtle));
            } else {
                tvTaskTitle.setPaintFlags(tvTaskTitle.getPaintFlags() & (~Paint.STRIKE_THRU_TEXT_FLAG));
                tvTaskTitle.setTextColor(ContextCompat.getColor(context, R.color.on_surface));
            }

            // Temporarily detach listener to avoid trigger during binding
            cbComplete.setOnCheckedChangeListener(null);
            cbComplete.setChecked(task.isCompleted());
            cbComplete.setOnCheckedChangeListener((buttonView, isChecked) -> {
                if (listener != null) {
                    listener.onTaskToggleComplete(task, isChecked);
                }
            });

            // Category configuration
            String category = task.getCategory();
            tvCategoryLabel.setText(category);
            int catIcon = R.drawable.ic_assignment;
            int catColor = ContextCompat.getColor(context, R.color.category_assignment);
            if ("Study".equalsIgnoreCase(category)) {
                catIcon = R.drawable.ic_study;
                catColor = ContextCompat.getColor(context, R.color.category_study);
            } else if ("Project".equalsIgnoreCase(category)) {
                catIcon = R.drawable.ic_project;
                catColor = ContextCompat.getColor(context, R.color.category_project);
            } else if ("Exam".equalsIgnoreCase(category)) {
                catIcon = R.drawable.ic_exam;
                catColor = ContextCompat.getColor(context, R.color.category_exam);
            } else if ("Personal".equalsIgnoreCase(category)) {
                catIcon = R.drawable.ic_personal;
                catColor = ContextCompat.getColor(context, R.color.category_personal);
            } else if ("Other".equalsIgnoreCase(category)) {
                catIcon = R.drawable.ic_other;
                catColor = ContextCompat.getColor(context, R.color.category_other);
            }
            ivCategoryIcon.setImageResource(catIcon);
            ivCategoryIcon.setColorFilter(catColor);

            // Due Date & Time
            String dueInfo = task.getDueDate();
            if (task.getDueTime() != null && !task.getDueTime().isEmpty()) {
                dueInfo += ", " + task.getDueTime();
            }
            tvDueDateLabel.setText(dueInfo);

            // Priority Badge
            String priority = task.getPriority();
            tvPriorityBadge.setText(priority);
            if ("High".equalsIgnoreCase(priority)) {
                tvPriorityBadge.setBackgroundResource(R.drawable.bg_priority_high);
                tvPriorityBadge.setTextColor(ContextCompat.getColor(context, R.color.priority_high_fg));
            } else if ("Low".equalsIgnoreCase(priority)) {
                tvPriorityBadge.setBackgroundResource(R.drawable.bg_priority_low);
                tvPriorityBadge.setTextColor(ContextCompat.getColor(context, R.color.priority_low_fg));
            } else {
                tvPriorityBadge.setBackgroundResource(R.drawable.bg_priority_medium);
                tvPriorityBadge.setTextColor(ContextCompat.getColor(context, R.color.priority_medium_fg));
            }

            // Subject Badge
            String subject = task.getSubject();
            if (subject != null && !subject.trim().isEmpty()) {
                tvSubjectBadge.setText(subject);
                tvSubjectBadge.setVisibility(View.VISIBLE);
            } else {
                tvSubjectBadge.setVisibility(View.GONE);
            }

            // Click listener for details
            itemView.setOnClickListener(v -> {
                if (listener != null) listener.onTaskClick(task);
            });

            // Edit and Delete buttons
            btnEditTask.setOnClickListener(v -> {
                if (listener != null) listener.onTaskEdit(task);
            });

            btnDeleteTask.setOnClickListener(v -> {
                if (listener != null) listener.onTaskDelete(task);
            });
        }
    }
}
