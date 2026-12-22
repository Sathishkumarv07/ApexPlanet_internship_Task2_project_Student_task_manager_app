package com.example.studenttaskmanager.util;

import android.content.Context;
import android.content.SharedPreferences;

public class UserManager {
    private static final String PREF_NAME = "stm_user_prefs";
    private static final String KEY_IS_LOGGED_IN = "is_logged_in";
    private static final String KEY_USER_NAME = "user_name";
    private static final String KEY_USER_EMAIL = "user_email";
    private static final String KEY_USER_PASSWORD = "user_password";
    private static final String KEY_USER_MAJOR = "user_major";
    private static final String KEY_DARK_MODE = "dark_mode";
    private static final String KEY_NOTIFICATIONS = "notifications";
    private static final String KEY_DEFAULT_REMINDER = "default_reminder";
    private static final String KEY_USER_AVATAR_URI = "user_avatar_uri";
    private static final String KEY_USER_LANGUAGE = "user_language";

    private final SharedPreferences prefs;

    public UserManager(Context context) {
        prefs = context.getApplicationContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public boolean isLoggedIn() {
        return prefs.getBoolean(KEY_IS_LOGGED_IN, false);
    }

    public void setLoggedIn(boolean loggedIn) {
        prefs.edit().putBoolean(KEY_IS_LOGGED_IN, loggedIn).apply();
    }

    public String getUserName() {
        return prefs.getString(KEY_USER_NAME, "Student");
    }

    public void setUserName(String name) {
        prefs.edit().putString(KEY_USER_NAME, name).apply();
    }

    public String getUserEmail() {
        return prefs.getString(KEY_USER_EMAIL, "Student.lin@university.edu");
    }

    public void setUserEmail(String email) {
        prefs.edit().putString(KEY_USER_EMAIL, email).apply();
    }

    public String getUserPassword() {
        return prefs.getString(KEY_USER_PASSWORD, null);
    }

    public void setUserPassword(String password) {
        prefs.edit().putString(KEY_USER_PASSWORD, password).apply();
    }

    public String getUserMajor() {
        return prefs.getString(KEY_USER_MAJOR, "B.S. Computer Science · Junior");
    }

    public void setUserMajor(String major) {
        prefs.edit().putString(KEY_USER_MAJOR, major).apply();
    }

    public boolean isDarkMode() {
        return prefs.getBoolean(KEY_DARK_MODE, false);
    }

    public void setDarkMode(boolean darkMode) {
        prefs.edit().putBoolean(KEY_DARK_MODE, darkMode).apply();
    }

    public boolean isNotificationsEnabled() {
        return prefs.getBoolean(KEY_NOTIFICATIONS, true);
    }

    public void setNotificationsEnabled(boolean enabled) {
        prefs.edit().putBoolean(KEY_NOTIFICATIONS, enabled).apply();
    }

    public String getDefaultReminder() {
        return prefs.getString(KEY_DEFAULT_REMINDER, "30 minutes before due time");
    }

    public void setDefaultReminder(String reminder) {
        prefs.edit().putString(KEY_DEFAULT_REMINDER, reminder).apply();
    }

    public String getUserAvatarUri() {
        return prefs.getString(KEY_USER_AVATAR_URI, null);
    }

    public void setUserAvatarUri(String uriStr) {
        prefs.edit().putString(KEY_USER_AVATAR_URI, uriStr).apply();
    }

    public String getUserLanguage() {
        return prefs.getString(KEY_USER_LANGUAGE, "English");
    }

    public void setUserLanguage(String language) {
        prefs.edit().putString(KEY_USER_LANGUAGE, language).apply();
    }

    public void logout() {
        prefs.edit().putBoolean(KEY_IS_LOGGED_IN, false).apply();
    }
}
