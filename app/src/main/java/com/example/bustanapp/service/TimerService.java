package com.example.bustanapp.service;

import android.app.Notification;
import android.app.Service;
import android.content.Intent;
import android.content.pm.ServiceInfo;
import android.os.Build;
import android.os.CountDownTimer;
import android.os.IBinder;
import android.os.PowerManager;

import androidx.core.app.NotificationManagerCompat;
import androidx.core.app.ServiceCompat;

import com.example.bustanapp.R;
import com.example.bustanapp.model.Task;
import com.example.bustanapp.notifications.NotificationHelper;
import com.example.bustanapp.util.GardenState;
import com.example.bustanapp.util.TaskStore;

import java.util.List;
import java.util.Locale;

/**
 * Runs the focus/task countdown as a foreground service.
 *
 * Why this class exists: a {@code CountDownTimer} inside an Activity stops the moment the
 * screen is destroyed (for example when the user swipes the app away). A foreground service
 * keeps running with an ongoing notification, so the timer keeps counting in the background
 * and still fires the completion notification when it reaches zero — like the Forest app.
 * It uses only core Android components (Service + CountDownTimer + NotificationCompat),
 * matching the rest of the project, with no external library.
 */
public class TimerService extends Service {

    public static final String ACTION_START = "com.example.bustanapp.timer.START";
    public static final String ACTION_STOP  = "com.example.bustanapp.timer.STOP";

    public static final String EXTRA_DURATION_SEC = "duration_sec";
    public static final String EXTRA_TASK_ID = "task_id";
    public static final String EXTRA_TASK_TITLE = "task_title";

    // Broadcasts that update the timer screen while it is open
    public static final String BROADCAST_TICK = "com.example.bustanapp.timer.TICK";
    public static final String BROADCAST_DONE = "com.example.bustanapp.timer.DONE";
    public static final String EXTRA_REMAINING_MS = "remaining_ms";
    public static final String EXTRA_TOTAL_MS = "total_ms";

    private CountDownTimer timer;
    private PowerManager.WakeLock wakeLock;
    private boolean running = false;

    private int taskId = -1;
    private String taskTitle;
    private long totalMs;
    private long lastRemainingMs;

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        String action = intent != null ? intent.getAction() : null;

        if (ACTION_STOP.equals(action)) {
            stopTimer();
            return START_NOT_STICKY;
        }

        if (running) {
            // Already counting (e.g. the user reopened the screen). Re-enter the foreground
            // state to satisfy startForegroundService(), but keep the current countdown.
            startForegroundNow(format(lastRemainingMs > 0 ? lastRemainingMs : totalMs), taskTitle);
            return START_NOT_STICKY;
        }

        int durationSec = intent.getIntExtra(EXTRA_DURATION_SEC, 25 * 60);
        taskId = intent.getIntExtra(EXTRA_TASK_ID, -1);
        taskTitle = intent.getStringExtra(EXTRA_TASK_TITLE);
        totalMs = durationSec * 1000L;
        lastRemainingMs = totalMs;
        running = true;

        startForegroundNow(format(totalMs), taskTitle);
        acquireWakeLock(totalMs + 5000);
        startCountdown();
        return START_NOT_STICKY;
    }

    private void startForegroundNow(String timeText, String title) {
        Notification ongoing = new NotificationHelper(this).buildOngoingTimer(timeText, title);
        int type = 0;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            type = ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE;
        }
        ServiceCompat.startForeground(this, NotificationHelper.ID_TIMER, ongoing, type);
    }

    private void startCountdown() {
        timer = new CountDownTimer(totalMs, 1000) {
            @Override
            public void onTick(long remaining) {
                lastRemainingMs = remaining;

                // Update the ongoing notification with the remaining time
                Notification n = new NotificationHelper(TimerService.this)
                        .buildOngoingTimer(format(remaining), taskTitle);
                NotificationManagerCompat.from(TimerService.this).notify(NotificationHelper.ID_TIMER, n);

                // Update the on-screen ring/time, if the screen is open
                Intent t = new Intent(BROADCAST_TICK)
                        .putExtra(EXTRA_REMAINING_MS, remaining)
                        .putExtra(EXTRA_TOTAL_MS, totalMs)
                        .setPackage(getPackageName());
                sendBroadcast(t);
            }

            @Override
            public void onFinish() {
                complete();
            }
        };
        timer.start();
    }

    private void complete() {
        // Grow the garden + mark the task done + show the completion notification (with sound)
        new GardenState(this).onSessionCompleted();

        NotificationHelper helper = new NotificationHelper(this);
        if (taskId != -1) {
            markTaskDone(taskId);
            helper.showTaskDue(taskTitle, taskId);
        } else {
            helper.showSimple(
                    getString(R.string.notif_session_done_title),
                    getString(R.string.notif_session_done_text));
        }

        sendBroadcast(new Intent(BROADCAST_DONE).setPackage(getPackageName()));
        finishService();
    }

    private void stopTimer() {
        if (timer != null) {
            timer.cancel();
            timer = null;
        }
        finishService();
    }

    private void finishService() {
        running = false;
        releaseWakeLock();
        ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE);
        stopSelf();
    }

    private void markTaskDone(int id) {
        TaskStore store = new TaskStore(this);
        List<Task> tasks = store.load();
        for (Task t : tasks) {
            if (t.id == id) {
                t.done = true;
                break;
            }
        }
        store.save(tasks);
    }

    @Override
    public void onTaskRemoved(Intent rootIntent) {
        // Intentionally does NOT stop the service, so the timer keeps counting
        // after the app is swiped away from recents.
        super.onTaskRemoved(rootIntent);
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (timer != null) {
            timer.cancel();
        }
        releaseWakeLock();
    }

    private void acquireWakeLock(long timeoutMs) {
        PowerManager pm = (PowerManager) getSystemService(POWER_SERVICE);
        if (pm == null) return;
        wakeLock = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "bustan:timer");
        wakeLock.setReferenceCounted(false);
        wakeLock.acquire(timeoutMs); // keeps the CPU running so the countdown stays accurate
    }

    private void releaseWakeLock() {
        if (wakeLock != null && wakeLock.isHeld()) {
            wakeLock.release();
        }
        wakeLock = null;
    }

    private String format(long millis) {
        long totalSeconds = millis / 1000;
        long minutes = totalSeconds / 60;
        long seconds = totalSeconds % 60;
        return String.format(Locale.US, "%02d:%02d", minutes, seconds);
    }
}
