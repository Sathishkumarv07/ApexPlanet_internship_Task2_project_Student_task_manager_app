package com.example.studenttaskmanager.util;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import com.example.studenttaskmanager.model.Task;
import com.example.studenttaskmanager.receiver.TaskNotificationReceiver;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class NotificationHelper {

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
                triggerAtMillis = now + 5000; // Schedule 5-sec alarm for nearby due tasks
            } else {
                return; // Don't schedule past tasks
            }
        }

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

    private static long calculateReminderTimeMillis(String dueDate, String dueTime, String reminderStr) {
        if (dueDate == null || dueDate.isEmpty()) return -1;

        try {
            String dateTimeStr = dueDate + " " + (dueTime != null && !dueTime.isEmpty() ? dueTime : "05:00 PM");
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd hh:mm a", Locale.getDefault());
            Date due = sdf.parse(dateTimeStr);
            if (due == null) return -1;

            Calendar cal = Calendar.getInstance();
            cal.setTime(due);

            if ("15 mins before".equalsIgnoreCase(reminderStr)) {
                cal.add(Calendar.MINUTE, -15);
            } else if ("30 mins before".equalsIgnoreCase(reminderStr)) {
                cal.add(Calendar.MINUTE, -30);
            } else if ("1 hour before".equalsIgnoreCase(reminderStr)) {
                cal.add(Calendar.HOUR_OF_DAY, -1);
            } else if ("1 day before".equalsIgnoreCase(reminderStr)) {
                cal.add(Calendar.DAY_OF_YEAR, -1);
            }

            return cal.getTimeInMillis();
        } catch (Exception e) {
            return -1;
        }
    }

    private static long parseDueTimeMillis(String dueDate, String dueTime) {
        if (dueDate == null || dueDate.isEmpty()) return -1;
        try {
            String dateTimeStr = dueDate + " " + (dueTime != null && !dueTime.isEmpty() ? dueTime : "05:00 PM");
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd hh:mm a", Locale.getDefault());
            Date due = sdf.parse(dateTimeStr);
            return due != null ? due.getTime() : -1;
        } catch (Exception e) {
            return -1;
        }
    }

    private static boolean isTodayDate(String dueDateStr) {
        if (dueDateStr == null || dueDateStr.isEmpty()) return false;
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        String today = sdf.format(new Date());
        return today.equalsIgnoreCase(dueDateStr);
    }
}
