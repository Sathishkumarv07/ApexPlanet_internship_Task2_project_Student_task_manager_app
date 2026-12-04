package com.example.studenttaskmanager;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;

import com.example.studenttaskmanager.database.DatabaseHelper;
import com.example.studenttaskmanager.databinding.ActivityAnalyticsBinding;

public class AnalyticsActivity extends AppCompatActivity {

    private ActivityAnalyticsBinding binding;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAnalyticsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        dbHelper = DatabaseHelper.getInstance(this);

        binding.btnBack.setOnClickListener(v -> finish());

        loadAnalytics();
    }

    private void loadAnalytics() {
        int total = dbHelper.getTotalCount();
        int completed = dbHelper.getCompletedCount();
        int pending = dbHelper.getPendingCount();

        int percentage = total > 0 ? (int) Math.round((completed * 100.0) / total) : 0;

        binding.tvAnalyticsPercentage.setText(percentage + "%");
        binding.progressWeekly.setProgress(percentage);
        binding.tvAnalyticsFraction.setText(completed + " of " + total + " tasks finished this semester");

        binding.tvTotalCompleted.setText(String.valueOf(completed));
        binding.tvPendingDueSoon.setText(String.valueOf(pending));
    }
}
