package com.example.studenttaskmanager;

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.example.studenttaskmanager.databinding.ActivityMainBinding;
import com.example.studenttaskmanager.database.DatabaseHelper;
import com.example.studenttaskmanager.api.ApiClient;
import com.example.studenttaskmanager.api.TaskDto;
import com.example.studenttaskmanager.fragment.CalendarFragment;
import java.util.List;
import com.example.studenttaskmanager.fragment.HomeFragment;
import com.example.studenttaskmanager.fragment.SettingsFragment;
import com.example.studenttaskmanager.fragment.TasksFragment;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private HomeFragment homeFragment;
    private TasksFragment tasksFragment;
    private CalendarFragment calendarFragment;
    private SettingsFragment settingsFragment;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        homeFragment = new HomeFragment();
        tasksFragment = new TasksFragment();
        calendarFragment = new CalendarFragment();
        settingsFragment = new SettingsFragment();

        // Load default fragment
        if (savedInstanceState == null) {
            loadFragment(homeFragment);
        }

        // Fetch tasks from Firestore (Read Operation Test)
        DatabaseHelper.getInstance(this).fetchTasksFromFirestore();

        // Fetch tasks from REST API (Retrofit)
        ApiClient.getClient().getTasks().enqueue(new retrofit2.Callback<List<TaskDto>>() {
            @Override
            public void onResponse(retrofit2.Call<List<TaskDto>> call, retrofit2.Response<List<TaskDto>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    for (TaskDto taskDto : response.body()) {
                        android.util.Log.d("REST_API_LOG", "REST Task: " + taskDto.getTitle() + " (Completed: " + taskDto.isCompleted() + ")");
                    }
                }
            }

            @Override
            public void onFailure(retrofit2.Call<List<TaskDto>> call, Throwable t) {
                android.util.Log.e("REST_API_LOG", "REST API Error", t);
            }
        });

        binding.bottomNavigation.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_home) {
                loadFragment(homeFragment);
                binding.fabAddTask.show();
                return true;
            } else if (itemId == R.id.nav_tasks) {
                loadFragment(tasksFragment);
                binding.fabAddTask.show();
                return true;
            } else if (itemId == R.id.nav_calendar) {
                loadFragment(calendarFragment);
                binding.fabAddTask.show();
                return true;
            } else if (itemId == R.id.nav_profile) {
                loadFragment(settingsFragment);
                binding.fabAddTask.hide();
                return true;
            }
            return false;
        });

        binding.fabAddTask.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AddEditTaskActivity.class);
            startActivity(intent);
        });
    }

    private void loadFragment(Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .commit();
    }

    public void selectProfileTab() {
        binding.bottomNavigation.setSelectedItemId(R.id.nav_profile);
        loadFragment(settingsFragment);
        binding.fabAddTask.hide();
    }
}
