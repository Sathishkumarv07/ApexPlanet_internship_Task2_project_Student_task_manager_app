package com.example.studenttaskmanager.fragment;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.studenttaskmanager.AddEditTaskActivity;
import com.example.studenttaskmanager.AnalyticsActivity;
import com.example.studenttaskmanager.MainActivity;
import com.example.studenttaskmanager.TaskDetailsActivity;
import com.example.studenttaskmanager.adapter.TaskAdapter;
import com.example.studenttaskmanager.database.DatabaseHelper;
import com.example.studenttaskmanager.databinding.FragmentHomeBinding;
import com.example.studenttaskmanager.model.Task;
import com.example.studenttaskmanager.util.UserManager;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class HomeFragment extends Fragment implements TaskAdapter.OnTaskActionListener {

    private FragmentHomeBinding binding;
    private DatabaseHelper dbHelper;
    private UserManager userManager;
    private TaskAdapter taskAdapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentHomeBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        dbHelper = DatabaseHelper.getInstance(requireContext());
        userManager = new UserManager(requireContext());

        taskAdapter = new TaskAdapter(requireContext(), this);
        binding.rvTodayTasks.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvTodayTasks.setAdapter(taskAdapter);

        binding.btnQuickAdd.setOnClickListener(v -> {
            Intent intent = new Intent(requireContext(), AddEditTaskActivity.class);
            startActivity(intent);
        });

        binding.btnCreateFirstTask.setOnClickListener(v -> {
            Intent intent = new Intent(requireContext(), AddEditTaskActivity.class);
            startActivity(intent);
        });

        binding.btnViewAnalytics.setOnClickListener(v -> {
            Intent intent = new Intent(requireContext(), AnalyticsActivity.class);
            startActivity(intent);
        });

        binding.btnProfileAvatar.setOnClickListener(v -> {
            if (requireActivity() instanceof MainActivity) {
                ((MainActivity) requireActivity()).selectProfileTab();
            }
        });

        refreshDashboard();
    }

    @Override
    public void onResume() {
        super.onResume();
        refreshDashboard();
    }

    private void refreshDashboard() {
        if (getContext() == null || binding == null) return;

        // Date and Greeting
        SimpleDateFormat dateFormat = new SimpleDateFormat("EEEE, MMM d", Locale.getDefault());
        binding.tvCurrentDate.setText(dateFormat.format(new Date()));
        binding.tvGreeting.setText("Good morning, " + userManager.getUserName().split(" ")[0]);

        // Daily Progress
        int todayTotal = dbHelper.getTodayTotalCount();
        int todayDone = dbHelper.getTodayCompletedCount();
        int percent = todayTotal > 0 ? (int) Math.round((todayDone * 100.0) / todayTotal) : 0;

        binding.tvProgressPercentage.setText(percent + "%");
        binding.tvProgressFraction.setText(todayDone + " of " + todayTotal + " today's tasks done");
        binding.progressDaily.setProgress(percent);

        // Stats
        int total = dbHelper.getTotalCount();
        binding.tvTotalCount.setText(String.valueOf(total));
        binding.tvCompletedCount.setText(String.valueOf(dbHelper.getCompletedCount()));
        binding.tvPendingCount.setText(String.valueOf(dbHelper.getPendingCount()));

        // Today's Tasks
        List<Task> todayTasks = dbHelper.getTasksForDate(DatabaseHelper.getTodayString());
        taskAdapter.setTasks(todayTasks);

        if (total == 0) {
            binding.cardEmptyHomeState.setVisibility(View.VISIBLE);
            binding.rvTodayTasks.setVisibility(View.GONE);
            binding.tvEmptyTodayTasks.setVisibility(View.GONE);
        } else if (todayTasks.isEmpty()) {
            binding.cardEmptyHomeState.setVisibility(View.GONE);
            binding.rvTodayTasks.setVisibility(View.GONE);
            binding.tvEmptyTodayTasks.setVisibility(View.VISIBLE);
        } else {
            binding.cardEmptyHomeState.setVisibility(View.GONE);
            binding.rvTodayTasks.setVisibility(View.VISIBLE);
            binding.tvEmptyTodayTasks.setVisibility(View.GONE);
        }
    }

    @Override
    public void onTaskClick(Task task) {
        Intent intent = new Intent(requireContext(), TaskDetailsActivity.class);
        intent.putExtra("EXTRA_TASK_ID", task.getId());
        startActivity(intent);
    }

    @Override
    public void onTaskToggleComplete(Task task, boolean isCompleted) {
        dbHelper.toggleTaskCompleted(task.getId(), isCompleted);
        refreshDashboard();
    }

    @Override
    public void onTaskEdit(Task task) {
        Intent intent = new Intent(requireContext(), AddEditTaskActivity.class);
        intent.putExtra("EXTRA_TASK_ID", task.getId());
        startActivity(intent);
    }

    @Override
    public void onTaskDelete(Task task) {
        dbHelper.deleteTask(task.getId());
        refreshDashboard();
    }
}
