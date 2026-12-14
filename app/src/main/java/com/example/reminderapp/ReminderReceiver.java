package com.example.reminderapp;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

public class ReminderReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {

        String eventName = intent.getStringExtra("eventName");

        if (eventName == null || eventName.isEmpty()) {
            eventName = "Your family event";
        }

        NotificationHelper.createNotificationChannel(context);
        NotificationHelper.showNotification(context, eventName);
    }
}