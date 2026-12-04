package com.example.studenttaskmanager.receiver;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import androidx.core.app.NotificationCompat;

import com.example.studenttaskmanager.R;
import com.example.studenttaskmanager.TaskDetailsActivity;

public class TaskNotificationReceiver extends BroadcastReceiver {

    public static final String CHANNEL_ID = "task_reminders_channel";
    public static final String EXTRA_TASK_ID = "EXTRA_TASK_ID";
    public static final String EXTRA_TASK_TITLE = "EXTRA_TASK_TITLE";
    public static final String EXTRA_TASK_CATEGORY = "EXTRA_TASK_CATEGORY";

    @Override
    @android.annotation.SuppressLint("MissingPermission")
    public void onReceive(Context context, Intent intent) {
        long taskId = intent.getLongExtra(EXTRA_TASK_ID, -1);
        String rawTitle = intent.getStringExtra(EXTRA_TASK_TITLE);
        String taskTitle = (rawTitle != null && !rawTitle.isEmpty()) ? rawTitle : "Task Reminder";
        String category = intent.getStringExtra(EXTRA_TASK_CATEGORY);

        NotificationManager notificationManager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    "Task Reminders",
                    NotificationManager.IMPORTANCE_HIGH
            );
            channel.setDescription("Notifications for upcoming task deadlines");
            if (notificationManager != null) {
                notificationManager.createNotificationChannel(channel);
            }
        }

        Intent openTaskIntent = new Intent(context, TaskDetailsActivity.class);
        openTaskIntent.putExtra("EXTRA_TASK_ID", taskId);
        openTaskIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);

        PendingIntent pendingIntent = PendingIntent.getActivity(
                context,
                (int) taskId,
                openTaskIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_task_alt)
                .setContentTitle("⏰ Reminder: " + taskTitle)
                .setContentText("Category: " + (category != null ? category : "Assignment") + " · Tap to view task details")
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .setContentIntent(pendingIntent);

        if (notificationManager != null) {
            try {
                notificationManager.notify((int) taskId, builder.build());
            } catch (SecurityException ignored) {
            }
        }
    }
}
