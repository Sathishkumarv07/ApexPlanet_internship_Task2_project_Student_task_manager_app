package com.example.studenttaskmanager;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.example.studenttaskmanager.databinding.ActivityRegisterBinding;
import com.example.studenttaskmanager.util.UserManager;

public class RegisterActivity extends AppCompatActivity {

    private ActivityRegisterBinding binding;
    private UserManager userManager;

    private String selectedDepartment = "Computer Science";
    private String selectedYear = "Junior";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        userManager = new UserManager(this);
        if (userManager.isLoggedIn()) {
            startActivity(new Intent(RegisterActivity.this, MainActivity.class));
            finish();
            return;
        }

        binding = ActivityRegisterBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.btnBack.setOnClickListener(v -> finish());

        // Default text for major
        updateMajorDisplay();

        binding.etMajor.setOnClickListener(v -> showDepartmentSelectionDialog());
        binding.tilMajor.setEndIconOnClickListener(v -> showDepartmentSelectionDialog());

        binding.btnCreateAccount.setOnClickListener(v -> {
            String fullName = binding.etFullName.getText() != null ? binding.etFullName.getText().toString().trim() : "";
            String email = binding.etEmail.getText() != null ? binding.etEmail.getText().toString().trim() : "";
            String majorYear = binding.etMajor.getText() != null ? binding.etMajor.getText().toString().trim() : "";

            if (fullName.isEmpty()) {
                binding.tilFullName.setError("Please enter your name");
                return;
            }
            binding.tilFullName.setError(null);

            if (email.isEmpty()) {
                binding.tilEmail.setError("Please enter your student email");
                return;
            }
            binding.tilEmail.setError(null);

            if (majorYear.isEmpty()) {
                majorYear = "B.S. Computer Science · Junior";
            }

            completeRegistration(fullName, email, majorYear);
        });

        binding.btnGoogleSignUp.setOnClickListener(v ->
            completeRegistration("Maya Lin", "maya.lin@university.edu", "B.S. Computer Science · Junior")
        );

        binding.tvSignInLink.setOnClickListener(v -> {
            startActivity(new Intent(RegisterActivity.this, LoginActivity.class));
            finish();
        });
    }

    private void showDepartmentSelectionDialog() {
        String[] departments = {
                "Computer Science & Engineering",
                "Data Science & AI",
                "Electrical & Computer Engineering",
                "Mechanical Engineering",
                "Business Administration",
                "Biomedical Engineering",
                "Architecture & Design",
                "Economics & Finance",
                "Biotechnology",
                "Civil Engineering"
        };

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Select Major Department");
        builder.setItems(departments, (dialog, which) -> {
            selectedDepartment = departments[which];
            showYearSelectionDialog();
        });
        builder.show();
    }

    private void showYearSelectionDialog() {
        String[] years = {
                "Freshman",
                "Sophomore",
                "Junior",
                "Senior",
                "Graduate"
        };

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Select Academic Year");
        builder.setItems(years, (dialog, which) -> {
            selectedYear = years[which];
            updateMajorDisplay();
        });
        builder.show();
    }

    private void updateMajorDisplay() {
        String displayStr = "B.S. " + selectedDepartment + " · " + selectedYear;
        binding.etMajor.setText(displayStr);
    }

    private void completeRegistration(String name, String email, String major) {
        userManager.setLoggedIn(true);
        userManager.setUserName(name);
        userManager.setUserEmail(email);
        userManager.setUserMajor(major);

        Toast.makeText(this, "Account created! Welcome, " + name + "!", Toast.LENGTH_SHORT).show();
        startActivity(new Intent(RegisterActivity.this, SplashActivity.class));
        finish();
    }
}
