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
        private final ImageView ivTaskBanner;
        private final CheckBox cbComplete;
        private final TextView tvTaskTitle;
        private final ImageView ivCategoryIcon;
        private final TextView tvCategoryLabel;
        private final TextView tvDueDateLabel;
        private final TextView tvStatusBadge;
        private final TextView tvPriorityBadge;
        private final TextView tvSubjectBadge;
        private final ImageView btnEditTask;
        private final ImageView btnDeleteTask;

        public TaskViewHolder(@NonNull View itemView) {
            super(itemView);
            ivTaskBanner = itemView.findViewById(R.id.ivTaskBanner);
            cbComplete = itemView.findViewById(R.id.cbComplete);
            tvTaskTitle = itemView.findViewById(R.id.tvTaskTitle);
            ivCategoryIcon = itemView.findViewById(R.id.ivCategoryIcon);
            tvCategoryLabel = itemView.findViewById(R.id.tvCategoryLabel);
            tvDueDateLabel = itemView.findViewById(R.id.tvDueDateLabel);
            tvStatusBadge = itemView.findViewById(R.id.tvStatusBadge);
            tvPriorityBadge = itemView.findViewById(R.id.tvPriorityBadge);
            tvSubjectBadge = itemView.findViewById(R.id.tvSubjectBadge);
            btnEditTask = itemView.findViewById(R.id.btnEditTask);
            btnDeleteTask = itemView.findViewById(R.id.btnDeleteTask);
        }

        public void bind(Task task) {
            tvTaskTitle.setText(task.getTitle());

            // Strikethrough style & Status Badge for tasks
            if (task.isCompleted()) {
                tvTaskTitle.setPaintFlags(tvTaskTitle.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
                tvTaskTitle.setTextColor(ContextCompat.getColor(context, R.color.on_surface_subtle));
                tvStatusBadge.setText("Completed");
                tvStatusBadge.setBackgroundResource(R.drawable.bg_priority_low);
                tvStatusBadge.setTextColor(ContextCompat.getColor(context, R.color.priority_low_fg));
            } else {
                tvTaskTitle.setPaintFlags(tvTaskTitle.getPaintFlags() & (~Paint.STRIKE_THRU_TEXT_FLAG));
                tvTaskTitle.setTextColor(ContextCompat.getColor(context, R.color.on_surface));
                tvStatusBadge.setText("Pending");
                tvStatusBadge.setBackgroundResource(R.drawable.bg_priority_medium);
                tvStatusBadge.setTextColor(ContextCompat.getColor(context, R.color.priority_medium_fg));
            }

            // Temporarily detach listener to avoid trigger during binding
            cbComplete.setOnCheckedChangeListener(null);
            cbComplete.setChecked(task.isCompleted());
            cbComplete.setOnCheckedChangeListener((buttonView, isChecked) -> {
                if (listener != null) {
                    listener.onTaskToggleComplete(task, isChecked);
                }
            });

            // Category & Subject configuration & Google Classroom Style Subject Banners
            String category = task.getCategory();
            String subject = task.getSubject() != null ? task.getSubject().toUpperCase() : "";
            tvCategoryLabel.setText(category);
            int catIcon = R.drawable.ic_assignment;
            int catColor = ContextCompat.getColor(context, R.color.category_assignment);
            int bannerRes;

            if (subject.contains("CS") || subject.contains("CODE") || subject.contains("ALG") || subject.contains("SE")) {
                bannerRes = R.drawable.bg_banner_cs;
            } else if (subject.contains("MATH") || subject.contains("CALC") || subject.contains("STAT")) {
                bannerRes = R.drawable.bg_banner_math;
            } else if (subject.contains("PHYS") || subject.contains("CHEM") || subject.contains("BIO") || subject.contains("SCI")) {
                bannerRes = R.drawable.bg_banner_science;
            } else if ("Study".equalsIgnoreCase(category)) {
                catIcon = R.drawable.ic_study;
                catColor = ContextCompat.getColor(context, R.color.category_study);
                bannerRes = R.drawable.bg_banner_study;
            } else if ("Assignment".equalsIgnoreCase(category)) {
                catIcon = R.drawable.ic_assignment;
                catColor = ContextCompat.getColor(context, R.color.category_assignment);
                bannerRes = R.drawable.bg_banner_assignment;
            } else if ("Project".equalsIgnoreCase(category)) {
                catIcon = R.drawable.ic_project;
                catColor = ContextCompat.getColor(context, R.color.category_project);
                bannerRes = R.drawable.bg_banner_project;
            } else if ("Exam".equalsIgnoreCase(category)) {
                catIcon = R.drawable.ic_exam;
                catColor = ContextCompat.getColor(context, R.color.category_exam);
                bannerRes = R.drawable.bg_banner_exam;
            } else if ("Personal".equalsIgnoreCase(category)) {
                catIcon = R.drawable.ic_personal;
                catColor = ContextCompat.getColor(context, R.color.category_personal);
                bannerRes = R.drawable.bg_google_classroom_banner;
            } else {
                bannerRes = R.drawable.bg_google_classroom_banner;
            }

            ivCategoryIcon.setImageResource(catIcon);
            ivCategoryIcon.setColorFilter(catColor);
            ivTaskBanner.setImageResource(bannerRes);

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
            if (!subject.isEmpty() && !"GENERAL".equals(subject)) {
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
