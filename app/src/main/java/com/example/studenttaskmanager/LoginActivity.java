package com.example.studenttaskmanager;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

import com.example.studenttaskmanager.databinding.ActivityLoginBinding;
import com.example.studenttaskmanager.util.UserManager;

import java.util.Locale;

public class LoginActivity extends AppCompatActivity {

    private ActivityLoginBinding binding;
    private UserManager userManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        userManager = new UserManager(this);
        AppCompatDelegate.setDefaultNightMode(userManager.isDarkMode() ?
                AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO);
        super.onCreate(savedInstanceState);

        if (userManager.isLoggedIn()) {
            startActivity(new Intent(LoginActivity.this, MainActivity.class));
            finish();
            return;
        }

        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.btnBack.setOnClickListener(v -> finish());

        binding.btnSignIn.setOnClickListener(v -> {
            String email = binding.etEmail.getText() != null ? binding.etEmail.getText().toString().trim() : "";
            String password = binding.etPassword.getText() != null ? binding.etPassword.getText().toString().trim() : "";

            if (email.isEmpty()) {
                binding.tilEmail.setError("Please enter your college email");
                return;
            }
            binding.tilEmail.setError(null);

            if (password.isEmpty()) {
                binding.tilPassword.setError("Please enter your password");
                return;
            }
            binding.tilPassword.setError(null);

            loginWithFirebase(email, password);
        });

        binding.btnGoogleLogin.setOnClickListener(v -> {
            String email = binding.etEmail.getText() != null ? binding.etEmail.getText().toString().trim() : "";
            if (email.isEmpty()) {
                email = "student.google@university.edu";
            }
            String derivedName = getNameFromEmail(email);
            completeLogin(email, derivedName);
        });

        binding.btnGuestDemo.setOnClickListener(v ->
            completeLogin("guest.student@university.edu", "Guest Student")
        );

        binding.tvCreateAccountLink.setOnClickListener(v -> {
            startActivity(new Intent(LoginActivity.this, RegisterActivity.class));
            finish();
        });
    }

    private void loginWithFirebase(String email, String password) {
        android.util.Log.d("FIREBASE_AUTH", "Attempting Firebase Login for: " + email);

        com.google.firebase.auth.FirebaseAuth.getInstance()
                .signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful() && task.getResult() != null && task.getResult().getUser() != null) {
                        String uid = task.getResult().getUser().getUid();
                        android.util.Log.d("FIREBASE_AUTH", "Firebase Auth Login Success! UID: " + uid);

                        com.google.firebase.firestore.FirebaseFirestore.getInstance()
                                .collection("users")
                                .document(uid)
                                .get()
                                .addOnSuccessListener(doc -> {
                                    String name = (doc != null && doc.contains("name")) ? doc.getString("name") : getNameFromEmail(email);
                                    String major = (doc != null && doc.contains("major")) ? doc.getString("major") : "B.S. Computer Science · Junior";
                                    userManager.setUserMajor(major);
                                    completeLogin(email, name);
                                })
                                .addOnFailureListener(e -> completeLogin(email, getNameFromEmail(email)));
                    } else {
                        String errMsg = (task.getException() != null) ? task.getException().getMessage() : "Invalid email or password.";
                        android.util.Log.e("FIREBASE_AUTH", "Firebase Auth Login Failure: " + errMsg);
                        binding.tilPassword.setError("Invalid email or password");
                        Toast.makeText(LoginActivity.this, "Login Failed: " + errMsg, Toast.LENGTH_LONG).show();
                    }
                });
    }

    public static String getNameFromEmail(String email) {
        if (email == null || !email.contains("@")) return "Student User";
        String prefix = email.split("@")[0];
        String[] parts = prefix.split("[._]");
        StringBuilder sb = new StringBuilder();
        for (String part : parts) {
            if (!part.isEmpty()) {
                if (sb.length() > 0) sb.append(" ");
                sb.append(Character.toUpperCase(part.charAt(0)));
                if (part.length() > 1) {
                    sb.append(part.substring(1).toLowerCase(Locale.getDefault()));
                }
            }
        }
        return sb.length() > 0 ? sb.toString() : "Student User";
    }

    private void completeLogin(String email, String name) {
        userManager.setLoggedIn(true);
        userManager.setUserEmail(email);
        userManager.setUserName(name);

        Toast.makeText(this, "Welcome, " + name + "!", Toast.LENGTH_SHORT).show();
        startActivity(new Intent(LoginActivity.this, SplashActivity.class));
        finish();
    }
}
