package com.example.bustanapp.notifications;

import android.app.NotificationManager;
import android.app.Notification;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.media.RingtoneManager;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;

import com.example.bustanapp.R;
import com.example.bustanapp.TimerActivity;

/**
 * Central place that builds every notification type the app shows.
 * Each method demonstrates one Android notification style:
 *   - showSimple   : basic notification (title + text)
 *   - showBigText  : expandable long-text notification
 *   - showAction   : notification with action buttons
 *   - showProgress : ongoing notification with a progress bar
 */
public class NotificationHelper {

    // Stable notification IDs so we can update/cancel them
    public static final int ID_SIMPLE   = 1001;
    public static final int ID_BIG_TEXT = 1002;
    public static final int ID_ACTION   = 1003;
    public static final int ID_PROGRESS = 1004;
    public static final int ID_PUSH     = 1005;
    public static final int ID_TIMER    = 1006; // ongoing foreground timer notification

    private final Context context;

    public NotificationHelper(Context context) {
        this.context = context.getApplicationContext();
    }

    // ---------------------------------------------------------------- Simple
    public void showSimple(String title, String message) {
        NotificationCompat.Builder b = base(R.string.channel_achievements_id)
                .setContentTitle(title)
                .setContentText(message)
                .setAutoCancel(true);
        notify(ID_SIMPLE, b);
    }

    // -------------------------------------------------------------- Big text
    public void showBigText(String title, String message) {
        NotificationCompat.Builder b = base(R.string.channel_achievements_id)
                .setContentTitle(title)
                .setContentText(message)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(message))
                .setAutoCancel(true);
        notify(ID_BIG_TEXT, b);
    }

    // ---------------------------------------------------------------- Action
    public void showAction(String title, String message) {
        // Action 1: "Start focus session" -> opens the timer screen
        Intent startIntent = new Intent(context, TimerActivity.class);
        startIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent startPending = PendingIntent.getActivity(
                context, 0, startIntent, pendingFlags());

        // Action 2: "Snooze 10 minutes" -> handled by a BroadcastReceiver
        Intent snoozeIntent = new Intent(context, NotificationActionReceiver.class);
        snoozeIntent.setAction(NotificationActionReceiver.ACTION_SNOOZE);
        snoozeIntent.putExtra(NotificationActionReceiver.EXTRA_NOTIFICATION_ID, ID_ACTION);
        PendingIntent snoozePending = PendingIntent.getBroadcast(
                context, 1, snoozeIntent, pendingFlags());

        NotificationCompat.Builder b = base(R.string.channel_reminders_id)
                .setContentTitle(title)
                .setContentText(message)
                .setAutoCancel(true)
                .addAction(0, context.getString(R.string.action_start_session), startPending)
                .addAction(0, context.getString(R.string.action_snooze), snoozePending);
        notify(ID_ACTION, b);
    }

    // -------------------------------------------------------------- Progress
    /** Show or update an ongoing progress notification. */
    public void showProgress(int progress, boolean completed) {
        NotificationCompat.Builder b = base(R.string.channel_reminders_id);
        if (completed) {
            b.setContentTitle(context.getString(R.string.notif_session_done_title))
                    .setContentText(context.getString(R.string.notif_session_done_text))
                    .setProgress(0, 0, false)
                    .setOngoing(false)
                    .setAutoCancel(true);
        } else {
            b.setContentTitle(context.getString(R.string.notif_progress_title))
                    .setContentText(context.getString(R.string.notif_progress_text))
                    .setProgress(100, progress, false)
                    .setOngoing(true);
        }
        notify(ID_PROGRESS, b);
    }

    public void cancelProgress() {
        NotificationManagerCompat.from(context).cancel(ID_PROGRESS);
    }

    // ----------------------------------------------------- Push (from server)
    /** Demonstrates a notification arriving from the server via FCM. */
    public void showFriendChallenge(String title, String message) {
        Intent startIntent = new Intent(context, TimerActivity.class);
        startIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent startPending = PendingIntent.getActivity(
                context, 2, startIntent, pendingFlags());

        NotificationCompat.Builder b = base(R.string.channel_friends_id)
                .setContentTitle(title)
                .setContentText(message)
                .setAutoCancel(true)
                .addAction(0, context.getString(R.string.action_accept_challenge), startPending);
        notify(ID_PUSH, b);
    }

    // --------------------------------------------------- Task due (alarm)
    /** Shown by the alarm when a task's chosen time is reached, with an alarm sound. */
    public void showTaskDue(String taskTitle, int id) {
        String text = (taskTitle == null || taskTitle.isEmpty())
                ? context.getString(R.string.notif_taskdue_text)
                : context.getString(R.string.notif_taskdue_with_name, taskTitle);

        NotificationCompat.Builder b = base(R.string.channel_taskdue_id)
                .setContentTitle(context.getString(R.string.notif_taskdue_title))
                .setContentText(text)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(text))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setCategory(NotificationCompat.CATEGORY_ALARM)
                .setSound(RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM))
                .setAutoCancel(true);
        notify(id, b);
    }

    // ---------------------------------------------- Ongoing timer (foreground)
    /** Builds the persistent notification the foreground service shows while a timer runs. */
    public Notification buildOngoingTimer(String timeText, String taskTitle) {
        String subtitle = (taskTitle == null || taskTitle.isEmpty())
                ? context.getString(R.string.notif_timer_focus)
                : taskTitle;

        Intent openIntent = new Intent(context, TimerActivity.class);
        openIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent contentPending = PendingIntent.getActivity(context, 3, openIntent, pendingFlags());

        return base(R.string.channel_timer_id)
                .setContentTitle(context.getString(R.string.notif_timer_title, timeText))
                .setContentText(subtitle)
                .setOngoing(true)
                .setOnlyAlertOnce(true)
                .setSilent(true)
                .setPriority(NotificationCompat.PRIORITY_LOW)
                .setContentIntent(contentPending)
                .build();
    }

    // --------------------------------------------------------------- helpers
    private NotificationCompat.Builder base(int channelIdRes) {
        return new NotificationCompat.Builder(context, context.getString(channelIdRes))
                .setSmallIcon(R.drawable.ic_leaf)
                .setColor(context.getColor(R.color.green))
                .setPriority(NotificationCompat.PRIORITY_DEFAULT);
    }

    private void notify(int id, NotificationCompat.Builder builder) {
        // On Android 13+ the POST_NOTIFICATIONS permission must be granted (requested in MainActivity).
        try {
            NotificationManagerCompat.from(context).notify(id, builder.build());
        } catch (SecurityException ignored) {
            // Permission not granted yet.
        }
    }

    private int pendingFlags() {
        return PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE;
    }

    public static void cancel(Context context, int id) {
        NotificationManagerCompat.from(context).cancel(id);
    }

    @SuppressWarnings("unused")
    private NotificationManager systemManager() {
        return context.getSystemService(NotificationManager.class);
    }
}
