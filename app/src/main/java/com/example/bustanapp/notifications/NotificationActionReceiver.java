package com.example.bustanapp.notifications;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.widget.Toast;

import androidx.core.app.NotificationManagerCompat;

import com.example.bustanapp.R;

/**
 * Receives taps on notification action buttons that do not open a screen,
 * such as "Snooze 10 minutes".
 */
public class NotificationActionReceiver extends BroadcastReceiver {

    public static final String ACTION_SNOOZE = "com.example.bustanapp.SNOOZE";
    public static final String EXTRA_NOTIFICATION_ID = "notification_id";

    @Override
    public void onReceive(Context context, Intent intent) {
        if (ACTION_SNOOZE.equals(intent.getAction())) {
            int id = intent.getIntExtra(EXTRA_NOTIFICATION_ID, -1);
            if (id != -1) {
                NotificationManagerCompat.from(context).cancel(id);
            }
            Toast.makeText(context, R.string.toast_snoozed, Toast.LENGTH_SHORT).show();
            // A real app would schedule the reminder again after 10 minutes here.
        }
    }
}
