package com.example.studenttaskmanager.fragment;

import android.app.AlertDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.fragment.app.Fragment;

import com.example.studenttaskmanager.AnalyticsActivity;
import com.example.studenttaskmanager.LoginActivity;
import com.example.studenttaskmanager.R;
import com.example.studenttaskmanager.database.DatabaseHelper;
import com.example.studenttaskmanager.databinding.FragmentSettingsBinding;
import com.example.studenttaskmanager.util.UserManager;
import com.google.android.material.textfield.TextInputEditText;

public class SettingsFragment extends Fragment {

    private FragmentSettingsBinding binding;
    private UserManager userManager;
    private DatabaseHelper dbHelper;

    private ActivityResultLauncher<String> imagePickerLauncher;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        imagePickerLauncher = registerForActivityResult(
                new ActivityResultContracts.GetContent(),
                uri -> {
                    if (uri != null) {
                        try {
                            requireContext().getContentResolver().takePersistableUriPermission(
                                    uri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
                        } catch (Exception ignored) {}

                        userManager.setUserAvatarUri(uri.toString());
                        binding.imgAvatar.setImageURI(uri);
                        Toast.makeText(requireContext(), "Profile picture updated!", Toast.LENGTH_SHORT).show();
                    }
                }
        );
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentSettingsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        userManager = new UserManager(requireContext());
        dbHelper = DatabaseHelper.getInstance(requireContext());

        loadProfileData();

        binding.containerAvatar.setOnClickListener(v -> showAvatarUploadOptions());

        binding.btnAnalytics.setOnClickListener(v ->
                startActivity(new Intent(requireContext(), AnalyticsActivity.class))
        );

        binding.btnEditProfile.setOnClickListener(v -> showEditProfileDialog());

        binding.switchDarkMode.setChecked(userManager.isDarkMode());
        binding.switchDarkMode.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked != userManager.isDarkMode()) {
                userManager.setDarkMode(isChecked);
                AppCompatDelegate.setDefaultNightMode(isChecked ?
                        AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO);
                requireActivity().recreate();
            }
        });

        binding.switchNotifications.setChecked(userManager.isNotificationsEnabled());
        binding.switchNotifications.setOnCheckedChangeListener((buttonView, isChecked) ->
                userManager.setNotificationsEnabled(isChecked)
        );

        binding.rowDefaultReminder.setOnClickListener(v -> showReminderOptionsDialog());

        binding.btnLanguageDropdown.setOnClickListener(v -> showLanguageOptionsDialog());

        binding.btnResetData.setOnClickListener(v -> showResetConfirmationDialog());

        binding.btnSignOut.setOnClickListener(v -> {
            try {
                com.google.firebase.auth.FirebaseAuth.getInstance().signOut();
            } catch (Exception ignored) {}
            userManager.logout();
            Toast.makeText(requireContext(), "Signed out successfully", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(requireContext(), LoginActivity.class));
            requireActivity().finish();
        });
    }

    private void loadProfileData() {
        binding.tvUserName.setText(userManager.getUserName());
        binding.tvUserMajor.setText(userManager.getUserMajor());
        binding.tvDefaultReminderSub.setText(userManager.getDefaultReminder());

        String savedLang = userManager.getUserLanguage();
        binding.tvUserLanguageSub.setText(savedLang);
        binding.tvSelectedLanguage.setText(getShortLanguageName(savedLang));

        String avatarUriStr = userManager.getUserAvatarUri();
        if (avatarUriStr != null && !avatarUriStr.isEmpty()) {
            try {
                binding.imgAvatar.setImageURI(Uri.parse(avatarUriStr));
            } catch (Exception e) {
                binding.imgAvatar.setImageResource(R.drawable.ic_avatar_maya);
            }
        } else {
            binding.imgAvatar.setImageResource(R.drawable.ic_avatar_maya);
        }
    }

    private void showAvatarUploadOptions() {
        String[] options = {"Choose Photo from Gallery", "Use Default Avatar"};
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        builder.setTitle("Update Profile Photo");
        builder.setItems(options, (dialog, which) -> {
            if (which == 0) {
                imagePickerLauncher.launch("image/*");
            } else {
                userManager.setUserAvatarUri(null);
                binding.imgAvatar.setImageResource(R.drawable.ic_avatar_maya);
                Toast.makeText(requireContext(), "Default avatar restored", Toast.LENGTH_SHORT).show();
            }
        });
        builder.show();
    }

    private void showEditProfileDialog() {
        LayoutInflater inflater = LayoutInflater.from(requireContext());
        View dialogView = inflater.inflate(R.layout.dialog_edit_profile, null);

        final TextInputEditText etName = dialogView.findViewById(R.id.etEditName);
        final TextInputEditText etMajor = dialogView.findViewById(R.id.etEditMajor);

        etName.setText(userManager.getUserName());
        etMajor.setText(userManager.getUserMajor());

        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        builder.setView(dialogView);

        builder.setPositiveButton("Save", (dialog, which) -> {
            String newName = etName.getText() != null ? etName.getText().toString().trim() : "";
            String newMajor = etMajor.getText() != null ? etMajor.getText().toString().trim() : "";

            if (!newName.isEmpty()) {
                userManager.setUserName(newName);
            }
            if (!newMajor.isEmpty()) {
                userManager.setUserMajor(newMajor);
            }

            loadProfileData();
            Toast.makeText(requireContext(), "Profile updated successfully", Toast.LENGTH_SHORT).show();
        });

        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss());
        builder.show();
    }

    private void showReminderOptionsDialog() {
        String[] options = {"15 minutes before due time", "30 minutes before due time", "1 hour before due time", "1 day before due time"};
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        builder.setTitle("Select Default Reminder");
        builder.setItems(options, (dialog, which) -> {
            String selected = options[which];
            userManager.setDefaultReminder(selected);
            binding.tvDefaultReminderSub.setText(selected);
            Toast.makeText(requireContext(), "Reminder updated to: " + selected, Toast.LENGTH_SHORT).show();
        });
        builder.show();
    }

    private void showLanguageOptionsDialog() {
        String[] languages = {
                "English (US)",
                "Tamil (தமிழ்)",
                "Telugu (తెలుగు)",
                "Kannada (ಕನ್ನಡ)",
                "Malayalam (മലയാളം)",
                "Hindi (हिंदी)",
                "Spanish (Español)",
                "French (Français)"
        };
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        builder.setTitle("Select Language");
        builder.setItems(languages, (dialog, which) -> {
            String selected = languages[which];
            userManager.setUserLanguage(selected);
            binding.tvUserLanguageSub.setText(selected);
            binding.tvSelectedLanguage.setText(getShortLanguageName(selected));
            Toast.makeText(requireContext(), "Language updated to " + selected, Toast.LENGTH_SHORT).show();
        });
        builder.show();
    }

    private String getShortLanguageName(String fullLang) {
        if (fullLang == null) return "English";
        if (fullLang.contains("Tamil")) return "Tamil";
        if (fullLang.contains("Telugu")) return "Telugu";
        if (fullLang.contains("Kannada")) return "Kannada";
        if (fullLang.contains("Malayalam")) return "Malayalam";
        if (fullLang.contains("Hindi")) return "Hindi";
        if (fullLang.contains("Spanish")) return "Spanish";
        if (fullLang.contains("French")) return "French";
        return "English";
    }

    private void showResetConfirmationDialog() {
        new AlertDialog.Builder(requireContext())
                .setTitle("Reset Task Data")
                .setMessage("Are you sure you want to reset all tasks and restore default sample data?")
                .setPositiveButton("Reset", (dialog, which) -> {
                    dbHelper.seedInitialDataIfEmpty();
                    Toast.makeText(requireContext(), "All task data has been reset to default sample tasks.", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
