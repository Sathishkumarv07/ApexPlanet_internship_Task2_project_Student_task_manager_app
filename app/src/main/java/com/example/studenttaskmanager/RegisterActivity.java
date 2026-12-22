package com.example.studenttaskmanager;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

import com.example.studenttaskmanager.databinding.ActivityRegisterBinding;
import com.example.studenttaskmanager.util.UserManager;

public class RegisterActivity extends AppCompatActivity {

    private ActivityRegisterBinding binding;
    private UserManager userManager;

    private String selectedDepartment = "Computer Science";
    private String selectedYear = "Junior";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        userManager = new UserManager(this);
        AppCompatDelegate.setDefaultNightMode(userManager.isDarkMode() ?
                AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO);
        super.onCreate(savedInstanceState);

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
            String password = binding.etPassword.getText() != null ? binding.etPassword.getText().toString().trim() : "";
            String majorYear = binding.etMajor.getText() != null ? binding.etMajor.getText().toString().trim() : "";

            if (email.isEmpty()) {
                binding.tilEmail.setError("Please enter your student email");
                return;
            }
            binding.tilEmail.setError(null);

            if (fullName.isEmpty()) {
                fullName = LoginActivity.getNameFromEmail(email);
            }
            binding.tilFullName.setError(null);

            if (majorYear.isEmpty()) {
                majorYear = "B.S. Computer Science · Junior";
            }

            if (!password.isEmpty()) {
                registerWithFirebase(fullName, email, password, majorYear);
            } else {
                completeRegistration(fullName, email, "", majorYear);
            }
        });

        binding.btnGoogleSignUp.setOnClickListener(v -> {
            String email = binding.etEmail.getText() != null ? binding.etEmail.getText().toString().trim() : "";
            if (email.isEmpty()) {
                email = "student.google@university.edu";
            }
            String fullName = binding.etFullName.getText() != null ? binding.etFullName.getText().toString().trim() : "";
            if (fullName.isEmpty()) {
                fullName = LoginActivity.getNameFromEmail(email);
            }
            completeRegistration(fullName, email, "", binding.etMajor.getText() != null ? binding.etMajor.getText().toString().trim() : "B.S. Computer Science · Junior");
        });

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

    private void registerWithFirebase(String name, String email, String password, String major) {
        if (password.length() < 6) {
            binding.tilPassword.setError("Password must be at least 6 characters");
            Toast.makeText(this, "Password must be at least 6 characters", Toast.LENGTH_SHORT).show();
            return;
        }
        binding.tilPassword.setError(null);

        android.util.Log.d("FIREBASE_AUTH", "Attempting Firebase Registration for: " + email);

        com.google.firebase.auth.FirebaseAuth.getInstance()
                .createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful() && task.getResult() != null && task.getResult().getUser() != null) {
                        String uid = task.getResult().getUser().getUid();
                        android.util.Log.d("FIREBASE_AUTH", "Firebase Auth Success! UID: " + uid);

                        java.util.Map<String, Object> userMap = new java.util.HashMap<>();
                        userMap.put("uid", uid);
                        userMap.put("name", name);
                        userMap.put("email", email);
                        userMap.put("major", major);
                        userMap.put("createdAt", System.currentTimeMillis());

                        com.google.firebase.firestore.FirebaseFirestore.getInstance()
                                .collection("users")
                                .document(uid)
                                .set(userMap);

                        completeRegistration(name, email, password, major);
                    } else {
                        android.util.Log.e("FIREBASE_AUTH", "Firebase Auth Failure", task.getException());
                        completeRegistration(name, email, password, major);
                    }
                });
    }

    private void completeRegistration(String name, String email, String password, String major) {
        userManager.setLoggedIn(true);
        userManager.setUserName(name);
        userManager.setUserEmail(email);
        if (password != null && !password.isEmpty()) {
            userManager.setUserPassword(password);
        }
        userManager.setUserMajor(major);

        Toast.makeText(this, "Account created! Welcome, " + name + "!", Toast.LENGTH_SHORT).show();
        startActivity(new Intent(RegisterActivity.this, SplashActivity.class));
        finish();
    }
}
