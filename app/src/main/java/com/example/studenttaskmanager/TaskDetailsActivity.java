package com.example.studenttaskmanager;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import android.content.Context;
import com.example.studenttaskmanager.database.DatabaseHelper;
import com.example.studenttaskmanager.databinding.ActivityTaskDetailsBinding;
import com.example.studenttaskmanager.model.Task;
import com.example.studenttaskmanager.util.NotificationHelper;

public class TaskDetailsActivity extends AppCompatActivity {

    private ActivityTaskDetailsBinding binding;
    private DatabaseHelper dbHelper;
    private Task currentTask;
    private long taskId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityTaskDetailsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        dbHelper = DatabaseHelper.getInstance(this);
        taskId = getIntent().getLongExtra("EXTRA_TASK_ID", -1);

        if (taskId == -1) {
            Toast.makeText(this, "Task not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        binding.btnBack.setOnClickListener(v -> finish());

        binding.btnEdit.setOnClickListener(v -> {
            Intent intent = new Intent(TaskDetailsActivity.this, AddEditTaskActivity.class);
            intent.putExtra("EXTRA_TASK_ID", taskId);
            startActivity(intent);
        });

        binding.btnDelete.setOnClickListener(v -> confirmDelete());

        binding.btnToggleCompleted.setOnClickListener(v -> {
            if (currentTask != null) {
                boolean newStatus = !currentTask.isCompleted();
                dbHelper.toggleTaskCompleted(currentTask.getId(), newStatus);
                currentTask.setCompleted(newStatus);
                updateUi();
                Toast.makeText(this, newStatus ? "Task marked as completed!" : "Task marked as pending", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadTask();
    }

    private void loadTask() {
        currentTask = dbHelper.getTask(taskId);
        if (currentTask == null) {
            finish();
            return;
        }
        updateUi();
    }

    private void updateUi() {
        binding.tvDetailTitle.setText(currentTask.getTitle());
        binding.tvDetailDescription.setText(currentTask.getDescription());
        binding.tvDetailDueDate.setText(currentTask.getDueDate());

        String timeReminder = currentTask.getDueTime() + " · " + currentTask.getReminder();
        binding.tvDetailDueTime.setText(timeReminder);

        // Category Badge
        String category = currentTask.getCategory();
        binding.tvCategoryBadge.setText(category);
        if ("Study".equalsIgnoreCase(category)) {
            binding.tvCategoryBadge.setTextColor(ContextCompat.getColor(this, R.color.category_study));
        } else if ("Project".equalsIgnoreCase(category)) {
            binding.tvCategoryBadge.setTextColor(ContextCompat.getColor(this, R.color.category_project));
        } else if ("Exam".equalsIgnoreCase(category)) {
            binding.tvCategoryBadge.setTextColor(ContextCompat.getColor(this, R.color.category_exam));
        } else if ("Personal".equalsIgnoreCase(category)) {
            binding.tvCategoryBadge.setTextColor(ContextCompat.getColor(this, R.color.category_personal));
        } else {
            binding.tvCategoryBadge.setTextColor(ContextCompat.getColor(this, R.color.category_assignment));
        }

        // Priority Badge
        String priority = currentTask.getPriority();
        binding.tvPriorityBadge.setText(priority + " Priority");
        if ("High".equalsIgnoreCase(priority)) {
            binding.tvPriorityBadge.setBackgroundResource(R.drawable.bg_priority_high);
            binding.tvPriorityBadge.setTextColor(ContextCompat.getColor(this, R.color.priority_high_fg));
        } else if ("Low".equalsIgnoreCase(priority)) {
            binding.tvPriorityBadge.setBackgroundResource(R.drawable.bg_priority_low);
            binding.tvPriorityBadge.setTextColor(ContextCompat.getColor(this, R.color.priority_low_fg));
        } else {
            binding.tvPriorityBadge.setBackgroundResource(R.drawable.bg_priority_medium);
            binding.tvPriorityBadge.setTextColor(ContextCompat.getColor(this, R.color.priority_medium_fg));
        }

        // Subject Badge
        String subject = currentTask.getSubject();
        if (subject != null && !subject.trim().isEmpty()) {
            binding.tvSubjectBadge.setText("Course: " + subject);
            binding.tvSubjectBadge.setVisibility(View.VISIBLE);
        } else {
            binding.tvSubjectBadge.setVisibility(View.GONE);
        }

        // Status Badge & Action Button
        if (currentTask.isCompleted()) {
            binding.tvStatusBadge.setText("Completed");
            binding.tvStatusBadge.setBackgroundResource(R.drawable.bg_priority_low);
            binding.tvStatusBadge.setTextColor(ContextCompat.getColor(this, R.color.priority_low_fg));

            binding.btnToggleCompleted.setText("Mark as Pending");
            binding.btnToggleCompleted.setIconResource(R.drawable.ic_clock);
        } else {
            binding.tvStatusBadge.setText("Pending");
            binding.tvStatusBadge.setBackgroundResource(R.drawable.bg_priority_medium);
            binding.tvStatusBadge.setTextColor(ContextCompat.getColor(this, R.color.priority_medium_fg));

            binding.btnToggleCompleted.setText("Mark as Completed");
            binding.btnToggleCompleted.setIconResource(R.drawable.ic_check_circle);
        }
    }

    private void confirmDelete() {
        new AlertDialog.Builder(this)
                .setTitle("Delete Task")
                .setMessage("Are you sure you want to delete this task?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    NotificationHelper.cancelTaskNotification(TaskDetailsActivity.this, taskId);
                    dbHelper.deleteTask(taskId);
                    Toast.makeText(this, "Task deleted", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
