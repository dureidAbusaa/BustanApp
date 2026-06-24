package com.example.bustanapp.adapters;

import android.content.Context;
import android.content.Intent;
import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.RecyclerView;

import com.example.bustanapp.R;
import com.example.bustanapp.TimerActivity;
import com.example.bustanapp.model.Task;
import com.example.bustanapp.notifications.NotificationHelper;
import com.google.android.material.button.MaterialButton;

import java.util.List;

public class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.TaskHolder> {

    /** Lets the fragment save changes (delete / done toggle) to storage. */
    public interface Listener {
        void onTaskDeleted(Task task);
        void onTasksChanged();
    }

    private final List<Task> tasks;
    private final Context context;
    private final Listener listener;

    public TaskAdapter(Context context, List<Task> tasks, Listener listener) {
        this.context = context;
        this.tasks = tasks;
        this.listener = listener;
    }

    @NonNull
    @Override
    public TaskHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_task, parent, false);
        return new TaskHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull TaskHolder h, int position) {
        Task task = tasks.get(position);

        h.title.setText(task.title);
        h.meta.setText(task.meta);
        applyDoneStyle(h, task.done);

        // Toggle done state (now saved through the listener)
        h.check.setOnClickListener(v -> {
            task.done = !task.done;
            applyDoneStyle(h, task.done);
            if (listener != null) listener.onTasksChanged();
        });

        // Reminder bell -> shows an Action notification
        h.bell.setOnClickListener(v -> {
            NotificationHelper helper = new NotificationHelper(context);
            helper.showAction(context.getString(R.string.notif_reminder_title), task.title);
        });

        // Start -> opens the countdown timer for THIS task's duration
        h.start.setOnClickListener(v -> {
            Intent i = new Intent(context, TimerActivity.class);
            i.putExtra(TimerActivity.EXTRA_DURATION_SEC, task.durationSeconds);
            i.putExtra(TimerActivity.EXTRA_TASK_ID, task.id);
            i.putExtra(TimerActivity.EXTRA_TASK_TITLE, task.title);
            context.startActivity(i);
        });

        // Delete -> confirm, then remove only this task
        h.delete.setOnClickListener(v -> {
            int pos = h.getAdapterPosition();
            if (pos == RecyclerView.NO_POSITION) return;
            new AlertDialog.Builder(context)
                    .setTitle(R.string.delete_task_title)
                    .setMessage(context.getString(R.string.delete_task_message, tasks.get(pos).title))
                    .setPositiveButton(R.string.delete, (d, w) -> removeAt(pos))
                    .setNegativeButton(R.string.cancel, null)
                    .show();
        });
    }

    private void removeAt(int pos) {
        Task removed = tasks.remove(pos);
        notifyItemRemoved(pos);
        notifyItemRangeChanged(pos, getItemCount());
        if (listener != null) listener.onTaskDeleted(removed);
    }

    private void applyDoneStyle(TaskHolder h, boolean done) {
        if (done) {
            h.title.setPaintFlags(h.title.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
            h.title.setTextColor(context.getColor(R.color.ink3));
            h.check.setImageResource(R.drawable.ic_check);
            h.check.setBackgroundResource(R.drawable.bg_check_done);
        } else {
            h.title.setPaintFlags(h.title.getPaintFlags() & (~Paint.STRIKE_THRU_TEXT_FLAG));
            h.title.setTextColor(context.getColor(R.color.ink));
            h.check.setImageDrawable(null);
            h.check.setBackgroundResource(R.drawable.bg_check);
        }
    }

    @Override
    public int getItemCount() {
        return tasks.size();
    }

    static class TaskHolder extends RecyclerView.ViewHolder {
        ImageView check;
        TextView title, meta;
        MaterialButton bell, start, delete;

        TaskHolder(@NonNull View v) {
            super(v);
            check = v.findViewById(R.id.taskCheck);
            title = v.findViewById(R.id.taskTitle);
            meta = v.findViewById(R.id.taskMeta);
            bell = v.findViewById(R.id.taskBell);
            start = v.findViewById(R.id.taskStart);
            delete = v.findViewById(R.id.taskDelete);
        }
    }
}
