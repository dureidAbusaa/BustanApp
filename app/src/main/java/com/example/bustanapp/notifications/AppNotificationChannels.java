package com.example.bustanapp.notifications;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.media.AudioAttributes;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Build;

import com.example.bustanapp.R;

/**
 * Creates the three notification channels used by the app.
 * Channels are required on Android 8.0 (API 26) and above to organize notifications.
 */
public class AppNotificationChannels {

    public static void createAll(Context context) {
        // Channels only exist on Android 8.0+
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
            return;
        }

        NotificationManager manager = context.getSystemService(NotificationManager.class);
        if (manager == null) {
            return;
        }

        // 1) Study reminders — high importance (heads-up + sound)
        NotificationChannel reminders = new NotificationChannel(
                context.getString(R.string.channel_reminders_id),
                context.getString(R.string.channel_reminders_name),
                NotificationManager.IMPORTANCE_HIGH);
        reminders.setDescription(context.getString(R.string.channel_reminders_desc));

        // 2) Achievements & growth — default importance
        NotificationChannel achievements = new NotificationChannel(
                context.getString(R.string.channel_achievements_id),
                context.getString(R.string.channel_achievements_name),
                NotificationManager.IMPORTANCE_DEFAULT);
        achievements.setDescription(context.getString(R.string.channel_achievements_desc));

        // 3) Friend challenges (Push from server) — low importance
        NotificationChannel friends = new NotificationChannel(
                context.getString(R.string.channel_friends_id),
                context.getString(R.string.channel_friends_name),
                NotificationManager.IMPORTANCE_LOW);
        friends.setDescription(context.getString(R.string.channel_friends_desc));

        // 4) Task due — high importance with an alarm sound
        NotificationChannel taskDue = new NotificationChannel(
                context.getString(R.string.channel_taskdue_id),
                context.getString(R.string.channel_taskdue_name),
                NotificationManager.IMPORTANCE_HIGH);
        taskDue.setDescription(context.getString(R.string.channel_taskdue_desc));
        Uri alarmSound = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM);
        if (alarmSound == null) {
            alarmSound = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION);
        }
        AudioAttributes attrs = new AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ALARM)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build();
        taskDue.setSound(alarmSound, attrs);
        taskDue.enableVibration(true);

        // 5) Ongoing timer — low importance, silent (live countdown notification)
        NotificationChannel timer = new NotificationChannel(
                context.getString(R.string.channel_timer_id),
                context.getString(R.string.channel_timer_name),
                NotificationManager.IMPORTANCE_LOW);
        timer.setDescription(context.getString(R.string.channel_timer_desc));
        timer.setShowBadge(false);

        manager.createNotificationChannel(reminders);
        manager.createNotificationChannel(achievements);
        manager.createNotificationChannel(friends);
        manager.createNotificationChannel(taskDue);
        manager.createNotificationChannel(timer);
    }
}
