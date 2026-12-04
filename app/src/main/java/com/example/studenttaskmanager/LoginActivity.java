package com.example.studenttaskmanager;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.example.studenttaskmanager.databinding.ActivityLoginBinding;
import com.example.studenttaskmanager.util.UserManager;

public class LoginActivity extends AppCompatActivity {

    private ActivityLoginBinding binding;
    private UserManager userManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        userManager = new UserManager(this);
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

            completeLogin(email, "Maya Lin");
        });

        binding.btnGoogleLogin.setOnClickListener(v ->
            completeLogin("maya.lin@university.edu", "Maya Lin")
        );

        binding.btnGuestDemo.setOnClickListener(v ->
            completeLogin("guest.student@university.edu", "Guest Student")
        );

        binding.tvCreateAccountLink.setOnClickListener(v -> {
            startActivity(new Intent(LoginActivity.this, RegisterActivity.class));
            finish();
        });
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
