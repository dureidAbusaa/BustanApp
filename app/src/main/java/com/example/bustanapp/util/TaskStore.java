package com.example.bustanapp.util;

import android.content.Context;
import android.content.SharedPreferences;

import com.example.bustanapp.R;
import com.example.bustanapp.model.Task;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Saves and loads the list of tasks using SharedPreferences.
 *
 * Why this class exists: it mirrors the existing {@link GardenState} pattern (one small
 * SharedPreferences helper per concern) so adding, deleting and resetting tasks all stay
 * in one place. The task list is encoded into a single String using control-character
 * separators, so no extra library (such as Gson) is needed.
 */
public class TaskStore {

    private static final String PREFS = "bustan_tasks";
    private static final String KEY_TASKS = "tasks";
    private static final String KEY_NEXT_ID = "next_id";
    private static final int DEFAULT_DURATION = 25 * 60; // 25 minutes (in seconds) for sample tasks

    // Separators that will not appear in normal text input.
    private static final String FIELD = "\u001F";   // between fields of one task
    private static final String RECORD = "\u001E";  // between tasks

    private final Context context;
    private final SharedPreferences prefs;

    public TaskStore(Context context) {
        this.context = context.getApplicationContext();
        this.prefs = this.context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    /** Loads the saved tasks, seeding the default sample tasks on first run. */
    public List<Task> load() {
        if (!prefs.contains(KEY_TASKS)) {
            List<Task> defaults = defaultTasks();
            save(defaults);
            return defaults;
        }
        return decode(prefs.getString(KEY_TASKS, ""));
    }

    public void save(List<Task> tasks) {
        prefs.edit().putString(KEY_TASKS, encode(tasks)).apply();
    }

    /** Returns a new unique id (starts at 2001 to avoid clashing with notification ids 1001-1005). */
    public int nextId() {
        int id = prefs.getInt(KEY_NEXT_ID, 2001);
        prefs.edit().putInt(KEY_NEXT_ID, id + 1).apply();
        return id;
    }

    /** Clears every saved task (used by the Reset button). */
    public void clear() {
        prefs.edit().clear().apply();
    }

    /** Formats a total number of seconds as mm:ss (Western digits, like the timer). */
    public static String formatDuration(int totalSeconds) {
        int minutes = totalSeconds / 60;
        int seconds = totalSeconds % 60;
        return String.format(Locale.US, "%02d:%02d", minutes, seconds);
    }

    // The original four sample tasks, each with a default timer duration.
    private List<Task> defaultTasks() {
        List<Task> list = new ArrayList<>();
        list.add(new Task(nextId(), context.getString(R.string.task_1_title), durationLabel(DEFAULT_DURATION), DEFAULT_DURATION, false));
        list.add(new Task(nextId(), context.getString(R.string.task_2_title), durationLabel(DEFAULT_DURATION), DEFAULT_DURATION, false));
        list.add(new Task(nextId(), context.getString(R.string.task_3_title), durationLabel(DEFAULT_DURATION), DEFAULT_DURATION, true));
        list.add(new Task(nextId(), context.getString(R.string.task_4_title), durationLabel(DEFAULT_DURATION), DEFAULT_DURATION, false));
        return list;
    }

    private String durationLabel(int totalSeconds) {
        return context.getString(R.string.task_duration_label, formatDuration(totalSeconds));
    }

    private String encode(List<Task> tasks) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < tasks.size(); i++) {
            Task t = tasks.get(i);
            if (i > 0) sb.append(RECORD);
            sb.append(t.id).append(FIELD)
                    .append(t.title).append(FIELD)
                    .append(t.meta).append(FIELD)
                    .append(t.durationSeconds).append(FIELD)
                    .append(t.done ? "1" : "0");
        }
        return sb.toString();
    }

    private List<Task> decode(String data) {
        List<Task> list = new ArrayList<>();
        if (data == null || data.isEmpty()) return list;
        String[] records = data.split(Pattern.quote(RECORD), -1);
        for (String record : records) {
            if (record.isEmpty()) continue;
            String[] f = record.split(Pattern.quote(FIELD), -1);
            if (f.length < 5) continue;
            try {
                int id = Integer.parseInt(f[0]);
                String title = f[1];
                String meta = f[2];
                int duration = Integer.parseInt(f[3]);
                boolean done = "1".equals(f[4]);
                list.add(new Task(id, title, meta, duration, done));
            } catch (NumberFormatException ignored) {
                // skip a malformed record
            }
        }
        return list;
    }
}
