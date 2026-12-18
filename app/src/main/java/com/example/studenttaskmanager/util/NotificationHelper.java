package com.example.studenttaskmanager.util;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.util.Log;

import com.example.studenttaskmanager.model.Task;
import com.example.studenttaskmanager.receiver.TaskNotificationReceiver;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class NotificationHelper {

    private static final String TAG = "NOTIFICATION_DEBUG";

    public static void scheduleTaskNotification(Context context, Task task) {
        if (task == null || "None".equalsIgnoreCase(task.getReminder())) {
            cancelTaskNotification(context, task != null ? task.getId() : -1);
            return;
        }

        long now = System.currentTimeMillis();
        long triggerAtMillis = calculateReminderTimeMillis(task.getDueDate(), task.getDueTime(), task.getReminder());

        if (triggerAtMillis <= now) {
            long dueMillis = parseDueTimeMillis(task.getDueDate(), task.getDueTime());
            if (dueMillis > now || isTodayDate(task.getDueDate())) {
                triggerAtMillis = now + 5000; // Trigger 5-sec alarm for nearby/today tasks
            } else {
                Log.d(TAG, "Task is in the past, skipping alarm for: " + task.getTitle());
                return;
            }
        }

        Log.d(TAG, "Scheduling Alarm for Task '" + task.getTitle() + "' at millis: " + triggerAtMillis + " (in " + ((triggerAtMillis - now) / 1000) + " seconds)");

        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (alarmManager == null) return;

        Intent intent = new Intent(context, TaskNotificationReceiver.class);
        intent.putExtra(TaskNotificationReceiver.EXTRA_TASK_ID, task.getId());
        intent.putExtra(TaskNotificationReceiver.EXTRA_TASK_TITLE, task.getTitle());
        intent.putExtra(TaskNotificationReceiver.EXTRA_TASK_CATEGORY, task.getCategory());

        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                context,
                (int) task.getId(),
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent);
            } else {
                alarmManager.setExact(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent);
            }
        } catch (SecurityException e) {
            alarmManager.set(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent);
        }
    }

    public static void cancelTaskNotification(Context context, long taskId) {
        if (taskId == -1) return;
        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (alarmManager == null) return;

        Intent intent = new Intent(context, TaskNotificationReceiver.class);
        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                context,
                (int) taskId,
                intent,
                PendingIntent.FLAG_NO_CREATE | PendingIntent.FLAG_IMMUTABLE
        );

        if (pendingIntent != null) {
            alarmManager.cancel(pendingIntent);
            pendingIntent.cancel();
        }
    }

    private static Date parseDateTime(String dueDate, String dueTime) {
        if (dueDate == null || dueDate.trim().isEmpty()) return null;
        String timeStr = (dueTime != null && !dueTime.trim().isEmpty()) ? dueTime.trim() : "05:00 PM";
        String dateTimeStr = dueDate.trim() + " " + timeStr;

        String[] patterns = {
                "yyyy-MM-dd h:mm a",
                "yyyy-MM-dd hh:mm a",
                "yyyy-MM-dd HH:mm",
                "yyyy-MM-dd H:mm"
        };

        for (String pattern : patterns) {
            try {
                SimpleDateFormat sdf = new SimpleDateFormat(pattern, Locale.US);
                Date date = sdf.parse(dateTimeStr);
                if (date != null) return date;
            } catch (Exception ignored) {}
        }
        return null;
    }

    private static long calculateReminderTimeMillis(String dueDate, String dueTime, String reminderStr) {
        Date due = parseDateTime(dueDate, dueTime);
        if (due == null) return -1;

        Calendar cal = Calendar.getInstance();
        cal.setTime(due);

        if ("At time of deadline".equalsIgnoreCase(reminderStr) || "At time of event".equalsIgnoreCase(reminderStr) || "0 mins before".equalsIgnoreCase(reminderStr)) {
            // Ring at exact due date & time
        } else if ("15 mins before".equalsIgnoreCase(reminderStr)) {
            cal.add(Calendar.MINUTE, -15);
        } else if ("30 mins before".equalsIgnoreCase(reminderStr)) {
            cal.add(Calendar.MINUTE, -30);
        } else if ("1 hour before".equalsIgnoreCase(reminderStr)) {
            cal.add(Calendar.HOUR_OF_DAY, -1);
        } else if ("1 day before".equalsIgnoreCase(reminderStr)) {
            cal.add(Calendar.DAY_OF_YEAR, -1);
        }

        return cal.getTimeInMillis();
    }

    private static long parseDueTimeMillis(String dueDate, String dueTime) {
        Date due = parseDateTime(dueDate, dueTime);
        return due != null ? due.getTime() : -1;
    }

    private static boolean isTodayDate(String dueDateStr) {
        if (dueDateStr == null || dueDateStr.isEmpty()) return false;
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        String today = sdf.format(new Date());
        return today.equalsIgnoreCase(dueDateStr);
    }
}
