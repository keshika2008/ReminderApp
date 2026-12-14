package com.example.reminderapp;

import android.app.AlarmManager;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Calendar;
import java.util.Locale;

public class NotificationHelper {

    private static final String CHANNEL_ID = "family_events";

    public static void createNotificationChannel(Context context) {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    "Family Event Reminders",
                    NotificationManager.IMPORTANCE_HIGH
            );

            channel.setDescription("Family function reminders");

            NotificationManager manager =
                    context.getSystemService(NotificationManager.class);

            if (manager != null) {
                manager.createNotificationChannel(channel);
            }
        }
    }

    public static void showNotification(Context context, String eventName) {

        createNotificationChannel(context);

        NotificationCompat.Builder builder =
                new NotificationCompat.Builder(context, CHANNEL_ID)
                        .setSmallIcon(android.R.drawable.ic_dialog_info)
                        .setContentTitle("Family Event Reminder")
                        .setContentText("Upcoming event: " + eventName)
                        .setPriority(NotificationCompat.PRIORITY_HIGH)
                        .setAutoCancel(true);

        try {
            NotificationManagerCompat.from(context)
                    .notify((int) System.currentTimeMillis(), builder.build());
        } catch (SecurityException e) {
            // Notification permission is not granted.
        }
    }

    public static void scheduleReminder(
            Context context,
            String eventName,
            String eventDate,
            String eventTime,
            int requestCode) {

        try {

            SimpleDateFormat format =
                    new SimpleDateFormat("dd/MM/yyyy hh:mm a", Locale.getDefault());

            format.setLenient(false);

            Date date = format.parse(eventDate + " " + eventTime);

            if (date == null) return;

            Calendar calendar = Calendar.getInstance();
            calendar.setTime(date);

            if (calendar.getTimeInMillis() <= System.currentTimeMillis()) {
                cancelReminder(context, requestCode);
                return;
            }

            Intent intent = new Intent(context, ReminderReceiver.class);
            intent.putExtra("eventName", eventName);

            PendingIntent pendingIntent = PendingIntent.getBroadcast(
                    context,
                    requestCode,
                    intent,
                    PendingIntent.FLAG_UPDATE_CURRENT |
                            PendingIntent.FLAG_IMMUTABLE
            );

            AlarmManager alarmManager =
                    (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);

            if (alarmManager != null) {

                alarmManager.setAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        calendar.getTimeInMillis(),
                        pendingIntent
                );
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void cancelReminder(Context context, int requestCode) {

        Intent intent = new Intent(context, ReminderReceiver.class);

        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                context,
                requestCode,
                intent,
                PendingIntent.FLAG_NO_CREATE |
                        PendingIntent.FLAG_IMMUTABLE
        );

        if (pendingIntent != null) {

            AlarmManager alarmManager =
                    (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);

            if (alarmManager != null) {
                alarmManager.cancel(pendingIntent);
            }

            pendingIntent.cancel();
        }
    }
}