package com.example.studenttaskmanager;

import android.app.Application;
import androidx.appcompat.app.AppCompatDelegate;
import com.example.studenttaskmanager.util.UserManager;

public class StudentTaskManagerApp extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        UserManager userManager = new UserManager(this);
        boolean darkMode = userManager.isDarkMode();
        AppCompatDelegate.setDefaultNightMode(darkMode ?
                AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO);
    }
}
