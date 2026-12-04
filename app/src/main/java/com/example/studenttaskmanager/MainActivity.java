package com.example.studenttaskmanager;

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.example.studenttaskmanager.databinding.ActivityMainBinding;
import com.example.studenttaskmanager.fragment.CalendarFragment;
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
