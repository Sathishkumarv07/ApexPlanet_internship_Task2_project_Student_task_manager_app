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
import com.example.studenttaskmanager.TaskDetailsActivity;
import com.example.studenttaskmanager.adapter.TaskAdapter;
import com.example.studenttaskmanager.database.DatabaseHelper;
import com.example.studenttaskmanager.databinding.FragmentCalendarBinding;
import com.example.studenttaskmanager.model.Task;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class CalendarFragment extends Fragment implements TaskAdapter.OnTaskActionListener {

    private FragmentCalendarBinding binding;
    private DatabaseHelper dbHelper;
    private TaskAdapter taskAdapter;
    private String selectedDate;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentCalendarBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        dbHelper = DatabaseHelper.getInstance(requireContext());
        taskAdapter = new TaskAdapter(requireContext(), this);
        binding.rvDateTasks.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvDateTasks.setAdapter(taskAdapter);

        // Default to today
        selectedDate = DatabaseHelper.getTodayString();

        binding.calendarView.setOnDateChangeListener((view1, year, month, dayOfMonth) -> {
            Calendar cal = Calendar.getInstance();
            cal.set(year, month, dayOfMonth);
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
            selectedDate = sdf.format(cal.getTime());
            loadDateTasks();
        });

        loadDateTasks();
    }

    @Override
    public void onResume() {
        super.onResume();
        loadDateTasks();
    }

    private void loadDateTasks() {
        if (getContext() == null || binding == null) return;

        List<Task> tasks = dbHelper.getTasksForDate(selectedDate);
        taskAdapter.setTasks(tasks);

        binding.tvSelectedDateTasks.setText("Deadlines: " + selectedDate);
        binding.tvDateTaskCount.setText(tasks.size() + (tasks.size() == 1 ? " task" : " tasks"));

        if (tasks.isEmpty()) {
            binding.tvNoTasksForDate.setVisibility(View.VISIBLE);
            binding.rvDateTasks.setVisibility(View.GONE);
        } else {
            binding.tvNoTasksForDate.setVisibility(View.GONE);
            binding.rvDateTasks.setVisibility(View.VISIBLE);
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
        loadDateTasks();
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
        loadDateTasks();
    }
}
