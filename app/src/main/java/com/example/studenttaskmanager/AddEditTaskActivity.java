package com.example.studenttaskmanager;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.view.inputmethod.InputMethodManager;
import android.widget.ArrayAdapter;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.example.studenttaskmanager.database.DatabaseHelper;
import com.example.studenttaskmanager.databinding.ActivityAddEditTaskBinding;
import com.example.studenttaskmanager.model.Task;
import com.example.studenttaskmanager.util.NotificationHelper;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class AddEditTaskActivity extends AppCompatActivity {

    private ActivityAddEditTaskBinding binding;
    private DatabaseHelper dbHelper;
    private Task editingTask = null;

    private String selectedDate;
    private String selectedTime = "05:00 PM";
    private String selectedCategory = "Assignment";
    private String selectedPriority = "Medium";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAddEditTaskBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        dbHelper = DatabaseHelper.getInstance(this);

        // Default date to today
        selectedDate = DatabaseHelper.getTodayString();
        binding.btnPickDate.setText(selectedDate);
        binding.btnPickTime.setText(selectedTime);

        setupReminderSpinner();
        setupDateTimePickers();
        setupCategoryChips();
        setupPriorityChips();

        // Check if editing existing task
        long taskId = getIntent().getLongExtra("EXTRA_TASK_ID", -1);
        if (taskId != -1) {
            editingTask = dbHelper.getTask(taskId);
            if (editingTask != null) {
                populateTaskData(editingTask);
            }
        }

        binding.btnBack.setOnClickListener(v -> finish());
        binding.btnCancelTask.setOnClickListener(v -> finish());

        binding.btnSaveTask.setOnClickListener(v -> {
            try {
                InputMethodManager imm = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
                if (imm != null && getCurrentFocus() != null) {
                    imm.hideSoftInputFromWindow(getCurrentFocus().getWindowToken(), 0);
                }
            } catch (Exception ignored) {}

            String title = binding.etTitle.getText() != null ? binding.etTitle.getText().toString().trim() : "";
            if (title.isEmpty()) {
                binding.etTitle.setError("Please enter a task title");
                Toast.makeText(this, "Please enter a task title", Toast.LENGTH_SHORT).show();
                return;
            }
            saveTask();
        });
    }

    private void setupReminderSpinner() {
        String[] reminders = {
                "At time of deadline",
                "15 mins before",
                "30 mins before",
                "1 hour before",
                "1 day before",
                "None"
        };
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, reminders);
        binding.spinnerReminder.setAdapter(adapter);
    }

    private void setupDateTimePickers() {
        binding.btnPickDate.setOnClickListener(v -> {
            Calendar cal = Calendar.getInstance();
            DatePickerDialog dialog = new DatePickerDialog(this,
                    (view, year, month, dayOfMonth) -> {
                        Calendar chosen = Calendar.getInstance();
                        chosen.set(year, month, dayOfMonth);
                        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
                        selectedDate = sdf.format(chosen.getTime());
                        binding.btnPickDate.setText(selectedDate);
                    },
                    cal.get(Calendar.YEAR),
                    cal.get(Calendar.MONTH),
                    cal.get(Calendar.DAY_OF_MONTH));
            dialog.show();
        });

        binding.btnPickTime.setOnClickListener(v -> {
            Calendar cal = Calendar.getInstance();
            TimePickerDialog dialog = new TimePickerDialog(this,
                    (view, hourOfDay, minute) -> {
                        Calendar chosen = Calendar.getInstance();
                        chosen.set(Calendar.HOUR_OF_DAY, hourOfDay);
                        chosen.set(Calendar.MINUTE, minute);
                        SimpleDateFormat sdf = new SimpleDateFormat("hh:mm a", Locale.getDefault());
                        selectedTime = sdf.format(chosen.getTime());
                        binding.btnPickTime.setText(selectedTime);
                    },
                    cal.get(Calendar.HOUR_OF_DAY),
                    cal.get(Calendar.MINUTE),
                    false);
            dialog.show();
        });
    }

    private void setupCategoryChips() {
        binding.chipGroupCategory.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) return;
            int id = checkedIds.get(0);
            if (id == R.id.chipStudy) selectedCategory = "Study";
            else if (id == R.id.chipAssignment) selectedCategory = "Assignment";
            else if (id == R.id.chipProject) selectedCategory = "Project";
            else if (id == R.id.chipExam) selectedCategory = "Exam";
            else if (id == R.id.chipPersonal) selectedCategory = "Personal";
            else if (id == R.id.chipOther) selectedCategory = "Other";
        });
    }

    private void setupPriorityChips() {
        binding.chipGroupPriority.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) return;
            int id = checkedIds.get(0);
            if (id == R.id.chipPriorityLow) selectedPriority = "Low";
            else if (id == R.id.chipPriorityMedium) selectedPriority = "Medium";
            else if (id == R.id.chipPriorityHigh) selectedPriority = "High";
        });
    }

    private void populateTaskData(Task task) {
        binding.tvHeaderTitle.setText("Edit Task");
        binding.etTitle.setText(task.getTitle());
        binding.etDescription.setText(task.getDescription());
        binding.etSubject.setText(task.getSubject());

        selectedDate = task.getDueDate();
        binding.btnPickDate.setText(selectedDate);

        if (task.getDueTime() != null && !task.getDueTime().isEmpty()) {
            selectedTime = task.getDueTime();
            binding.btnPickTime.setText(selectedTime);
        }

        // Set Category Chip
        selectedCategory = task.getCategory();
        if ("Study".equalsIgnoreCase(selectedCategory)) binding.chipStudy.setChecked(true);
        else if ("Assignment".equalsIgnoreCase(selectedCategory)) binding.chipAssignment.setChecked(true);
        else if ("Project".equalsIgnoreCase(selectedCategory)) binding.chipProject.setChecked(true);
        else if ("Exam".equalsIgnoreCase(selectedCategory)) binding.chipExam.setChecked(true);
        else if ("Personal".equalsIgnoreCase(selectedCategory)) binding.chipPersonal.setChecked(true);
        else if ("Other".equalsIgnoreCase(selectedCategory)) binding.chipOther.setChecked(true);

        // Set Priority Chip
        selectedPriority = task.getPriority();
        if ("Low".equalsIgnoreCase(selectedPriority)) binding.chipPriorityLow.setChecked(true);
        else if ("Medium".equalsIgnoreCase(selectedPriority)) binding.chipPriorityMedium.setChecked(true);
        else if ("High".equalsIgnoreCase(selectedPriority)) binding.chipPriorityHigh.setChecked(true);
    }

    private void saveTask() {
        String title = binding.etTitle.getText() != null ? binding.etTitle.getText().toString().trim() : "";
        String description = binding.etDescription.getText() != null ? binding.etDescription.getText().toString().trim() : "";
        String subject = binding.etSubject.getText() != null && !binding.etSubject.getText().toString().trim().isEmpty()
                ? binding.etSubject.getText().toString().trim().toUpperCase() : "General";
        String reminder = binding.spinnerReminder.getSelectedItem() != null ? binding.spinnerReminder.getSelectedItem().toString() : "30 mins before";

        Task taskToSave;
        if (editingTask != null) {
            editingTask.setTitle(title);
            editingTask.setDescription(description);
            editingTask.setCategory(selectedCategory);
            editingTask.setSubject(subject);
            editingTask.setPriority(selectedPriority);
            editingTask.setDueDate(selectedDate);
            editingTask.setDueTime(selectedTime);
            editingTask.setReminder(reminder);
            dbHelper.updateTask(editingTask);
            taskToSave = editingTask;
            Toast.makeText(this, "Task updated successfully", Toast.LENGTH_SHORT).show();
        } else {
            taskToSave = new Task(title, description, selectedCategory, subject, selectedPriority,
                    selectedDate, selectedTime, reminder, false);
            dbHelper.insertTask(taskToSave);
            Toast.makeText(this, "Task created successfully", Toast.LENGTH_SHORT).show();
        }

        NotificationHelper.scheduleTaskNotification(AddEditTaskActivity.this, taskToSave);

        finish();
    }
}
