package com.example.bustanapp;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.example.bustanapp.service.TimerService;
import com.example.bustanapp.view.RingView;
import com.google.android.material.button.MaterialButton;

import java.util.Locale;

/**
 * The countdown screen. It only DISPLAYS the timer; the countdown itself runs inside
 * {@link TimerService} (a foreground service), so it keeps going even if this screen is
 * closed or the app is swiped away. This screen receives tick/done broadcasts from the
 * service to update the ring and time.
 *
 * Started from Home with no extras -> a 25-minute focus session.
 * Started from a task's "ابدأ" button -> that task's chosen duration (minutes + seconds).
 */
public class TimerActivity extends AppCompatActivity {

    public static final String EXTRA_DURATION_SEC = "duration_sec";
    public static final String EXTRA_TASK_ID = "task_id";
    public static final String EXTRA_TASK_TITLE = "task_title";

    private static final int DEFAULT_DURATION_SEC = 25 * 60;

    private long totalMs = DEFAULT_DURATION_SEC * 1000L;
    private boolean finished = false;

    private RingView ring;
    private ImageView plant;
    private TextView timeText, hintText;
    private MaterialButton actionButton;

    private final BroadcastReceiver receiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context c, Intent intent) {
            if (TimerService.BROADCAST_TICK.equals(intent.getAction())) {
                long remaining = intent.getLongExtra(TimerService.EXTRA_REMAINING_MS, totalMs);
                long total = intent.getLongExtra(TimerService.EXTRA_TOTAL_MS, totalMs);
                onTick(remaining, total);
            } else if (TimerService.BROADCAST_DONE.equals(intent.getAction())) {
                showDone();
            }
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_timer);

        int durationSec = getIntent().getIntExtra(EXTRA_DURATION_SEC, 0);
        if (durationSec <= 0) durationSec = DEFAULT_DURATION_SEC;
        totalMs = durationSec * 1000L;
        int taskId = getIntent().getIntExtra(EXTRA_TASK_ID, -1);
        String taskTitle = getIntent().getStringExtra(EXTRA_TASK_TITLE);

        ring = findViewById(R.id.ring);
        plant = findViewById(R.id.timerPlant);
        timeText = findViewById(R.id.timerTime);
        hintText = findViewById(R.id.timerHint);
        actionButton = findViewById(R.id.timerButton);

        ring.setProgress(0f);
        plant.setImageResource(R.drawable.plant_stage1);
        timeText.setText(format(totalMs));
        hintText.setText(R.string.timer_hint);
        actionButton.setText(R.string.timer_end);

        actionButton.setOnClickListener(v -> {
            if (finished) {
                finish(); // return to the previous screen
            } else {
                stopTimer(); // user ends the session early
            }
        });

        // Start the background timer service (ignored by the service if one is already running)
        Intent start = new Intent(this, TimerService.class);
        start.setAction(TimerService.ACTION_START);
        start.putExtra(TimerService.EXTRA_DURATION_SEC, durationSec);
        start.putExtra(TimerService.EXTRA_TASK_ID, taskId);
        start.putExtra(TimerService.EXTRA_TASK_TITLE, taskTitle);
        ContextCompat.startForegroundService(this, start);
    }

    @Override
    protected void onStart() {
        super.onStart();
        IntentFilter filter = new IntentFilter();
        filter.addAction(TimerService.BROADCAST_TICK);
        filter.addAction(TimerService.BROADCAST_DONE);
        ContextCompat.registerReceiver(this, receiver, filter, ContextCompat.RECEIVER_NOT_EXPORTED);
    }

    @Override
    protected void onStop() {
        super.onStop();
        try {
            unregisterReceiver(receiver);
        } catch (IllegalArgumentException ignored) {
            // was not registered
        }
        // NOTE: we do NOT stop the service here, so the timer keeps running in the background.
    }

    private void onTick(long remaining, long total) {
        finished = false;
        float fraction = total > 0 ? (float) (total - remaining) / total : 0f;
        ring.setProgress(fraction);
        timeText.setText(format(remaining));
        plant.setImageResource(stageFor(fraction));
    }

    private void showDone() {
        finished = true;
        ring.setProgress(1f);
        plant.setImageResource(R.drawable.plant_stage3);
        timeText.setText(R.string.timer_done);
        hintText.setText(R.string.timer_grown);
        actionButton.setText(R.string.timer_back);
    }

    private void stopTimer() {
        Intent stop = new Intent(this, TimerService.class);
        stop.setAction(TimerService.ACTION_STOP);
        startService(stop);
        Toast.makeText(this, R.string.toast_session_ended, Toast.LENGTH_SHORT).show();
        finish();
    }

    private int stageFor(float fraction) {
        if (fraction < 0.34f) return R.drawable.plant_stage1;
        if (fraction < 0.70f) return R.drawable.plant_stage2;
        return R.drawable.plant_stage3;
    }

    private String format(long millis) {
        long totalSeconds = millis / 1000;
        long minutes = totalSeconds / 60;
        long seconds = totalSeconds % 60;
        return String.format(Locale.US, "%02d:%02d", minutes, seconds);
    }
}
