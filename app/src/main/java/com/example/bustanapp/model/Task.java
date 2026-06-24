package com.example.bustanapp.model;

/** A single study task shown on the Tasks screen. */
public class Task {

    public int id;               // unique id (also used as the completion notification id)
    public String title;
    public String meta;          // for user tasks this holds the duration label (mm:ss)
    public int durationSeconds;  // total countdown length in seconds (0 = none)
    public boolean done;

    /** Existing-style constructor: sample tasks with no timer. */
    public Task(String title, String meta, boolean done) {
        this(0, title, meta, 0, done);
    }

    /** Full constructor: used for user-created tasks and when loading from storage. */
    public Task(int id, String title, String meta, int durationSeconds, boolean done) {
        this.id = id;
        this.title = title;
        this.meta = meta;
        this.durationSeconds = durationSeconds;
        this.done = done;
    }

    /** True when the task has a countdown duration. */
    public boolean hasTimer() {
        return durationSeconds > 0;
    }
}
