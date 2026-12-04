package com.example.studenttaskmanager.fragment;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.PopupMenu;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.studenttaskmanager.AddEditTaskActivity;
import com.example.studenttaskmanager.R;
import com.example.studenttaskmanager.TaskDetailsActivity;
import com.example.studenttaskmanager.adapter.TaskAdapter;
import com.example.studenttaskmanager.database.DatabaseHelper;
import com.example.studenttaskmanager.databinding.FragmentTasksBinding;
import com.example.studenttaskmanager.model.Task;

import java.util.List;

public class TasksFragment extends Fragment implements TaskAdapter.OnTaskActionListener {

    private FragmentTasksBinding binding;
    private DatabaseHelper dbHelper;
    private TaskAdapter taskAdapter;

    private String currentFilter = "All";
    private String currentSort = "Due Date";
    private String currentSearch = "";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentTasksBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        dbHelper = DatabaseHelper.getInstance(requireContext());
        taskAdapter = new TaskAdapter(requireContext(), this);
        binding.rvTasks.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvTasks.setAdapter(taskAdapter);

        binding.btnCreateTaskEmpty.setOnClickListener(v -> {
            Intent intent = new Intent(requireContext(), AddEditTaskActivity.class);
            startActivity(intent);
        });

        setupSortMenu();
        setupFilterChips();
        setupSearch();

        loadTasks();
    }

    @Override
    public void onResume() {
        super.onResume();
        loadTasks();
    }

    private void setupSortMenu() {
        binding.btnSortMenu.setOnClickListener(v -> {
            PopupMenu popup = new PopupMenu(requireContext(), binding.btnSortMenu);
            popup.getMenu().add(0, 1, 0, "Sort by Due Date");
            popup.getMenu().add(0, 2, 1, "Sort by Priority (Matter)");
            popup.getMenu().add(0, 3, 2, "Sort by Title");

            popup.setOnMenuItemClickListener(item -> {
                int id = item.getItemId();
                if (id == 1) {
                    currentSort = "Due Date";
                } else if (id == 2) {
                    currentSort = "Priority";
                } else if (id == 3) {
                    currentSort = "Title";
                }
                loadTasks();
                return true;
            });
            popup.show();
        });
    }

    private void setupFilterChips() {
        binding.chipGroupFilter.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) return;
            int id = checkedIds.get(0);
            if (id == R.id.chipToday) currentFilter = "Today";
            else if (id == R.id.chipUpcoming) currentFilter = "Upcoming";
            else if (id == R.id.chipPending) currentFilter = "Pending";
            else if (id == R.id.chipCompleted) currentFilter = "Completed";
            else currentFilter = "All";
            loadTasks();
        });
    }

    private void setupSearch() {
        binding.etSearchTasks.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                currentSearch = s != null ? s.toString().trim() : "";
                loadTasks();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void loadTasks() {
        if (getContext() == null || binding == null) return;

        List<Task> tasks = dbHelper.getFilteredTasks(currentFilter, currentSearch, currentSort);
        taskAdapter.setTasks(tasks);

        int total = dbHelper.getTotalCount();
        int pending = dbHelper.getPendingCount();
        binding.tvTaskCountBadge.setText(total + " tasks · " + pending + " pending");

        if (tasks.isEmpty()) {
            binding.layoutEmptyTasksState.setVisibility(View.VISIBLE);
            binding.rvTasks.setVisibility(View.GONE);
        } else {
            binding.layoutEmptyTasksState.setVisibility(View.GONE);
            binding.rvTasks.setVisibility(View.VISIBLE);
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
        loadTasks();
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
        loadTasks();
    }
}
