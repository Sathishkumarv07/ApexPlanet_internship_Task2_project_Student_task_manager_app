package com.example.studenttaskmanager.fragment;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.studenttaskmanager.AddEditTaskActivity;
import com.example.studenttaskmanager.TaskDetailsActivity;
import com.example.studenttaskmanager.adapter.CalendarDayAdapter;
import com.example.studenttaskmanager.adapter.TaskAdapter;
import com.example.studenttaskmanager.database.DatabaseHelper;
import com.example.studenttaskmanager.databinding.FragmentCalendarBinding;
import com.example.studenttaskmanager.model.CalendarDay;
import com.example.studenttaskmanager.model.Task;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class CalendarFragment extends Fragment implements TaskAdapter.OnTaskActionListener, CalendarDayAdapter.OnDayClickListener {

    private FragmentCalendarBinding binding;
    private DatabaseHelper dbHelper;
    private TaskAdapter taskAdapter;
    private CalendarDayAdapter dayAdapter;
    private Calendar currentCalendar;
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

        dayAdapter = new CalendarDayAdapter(requireContext(), this);
        binding.rvCalendarGrid.setLayoutManager(new GridLayoutManager(requireContext(), 7));
        binding.rvCalendarGrid.setAdapter(dayAdapter);

        currentCalendar = Calendar.getInstance();
        selectedDate = DatabaseHelper.getTodayString();

        binding.btnPrevMonth.setOnClickListener(v -> {
            currentCalendar.add(Calendar.MONTH, -1);
            generateMonthGrid();
        });

        binding.btnNextMonth.setOnClickListener(v -> {
            currentCalendar.add(Calendar.MONTH, 1);
            generateMonthGrid();
        });

        generateMonthGrid();
        loadDateTasks();
    }

    private void generateMonthGrid() {
        if (getContext() == null || binding == null) return;

        SimpleDateFormat monthFormat = new SimpleDateFormat("MMMM yyyy", Locale.getDefault());
        binding.tvMonthTitle.setText(monthFormat.format(currentCalendar.getTime()));

        Calendar cal = (Calendar) currentCalendar.clone();
        cal.set(Calendar.DAY_OF_MONTH, 1);

        int firstDayOfWeek = cal.get(Calendar.DAY_OF_WEEK) - 1; // 0 for Sunday
        int maxDays = cal.getActualMaximum(Calendar.DAY_OF_MONTH);

        List<CalendarDay> days = new ArrayList<>();

        // Previous month padding days
        for (int i = 0; i < firstDayOfWeek; i++) {
            days.add(new CalendarDay("", 0, false, false, false, new ArrayList<>()));
        }

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        String todayStr = DatabaseHelper.getTodayString();

        for (int day = 1; day <= maxDays; day++) {
            cal.set(Calendar.DAY_OF_MONTH, day);
            String dateStr = sdf.format(cal.getTime());
            List<Task> tasksForDay = dbHelper.getTasksForDate(dateStr);
            boolean isSelected = dateStr.equals(selectedDate);
            boolean isToday = dateStr.equals(todayStr);

            days.add(new CalendarDay(dateStr, day, true, isSelected, isToday, tasksForDay));
        }

        dayAdapter.setDays(days);
    }

    @Override
    public void onDayClick(CalendarDay day) {
        selectedDate = day.getDateString();
        generateMonthGrid();
        loadDateTasks();
    }

    @Override
    public void onResume() {
        super.onResume();
        generateMonthGrid();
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
        generateMonthGrid();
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
        generateMonthGrid();
        loadDateTasks();
    }
}
