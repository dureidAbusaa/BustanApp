package com.example.bustanapp.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.bustanapp.R;
import com.example.bustanapp.adapters.TaskAdapter;
import com.example.bustanapp.model.Task;
import com.example.bustanapp.util.TaskStore;
import com.google.android.material.button.MaterialButton;

import java.util.List;

public class TasksFragment extends Fragment implements TaskAdapter.Listener {

    private TaskStore store;
    private List<Task> tasks;
    private TaskAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_tasks, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        store = new TaskStore(requireContext());
        tasks = store.load();

        RecyclerView list = view.findViewById(R.id.taskList);
        list.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new TaskAdapter(requireContext(), tasks, this);
        list.setAdapter(adapter);

        MaterialButton addButton = view.findViewById(R.id.addTaskButton);
        addButton.setOnClickListener(v -> showAddTaskDialog());
    }

    @Override
    public void onResume() {
        super.onResume();
        // Reflect tasks completed by the timer (even if it finished in the background)
        if (adapter != null) {
            tasks.clear();
            tasks.addAll(store.load());
            adapter.notifyDataSetChanged();
        }
    }

    // ---------------------------------------------------------- Add a task
    private void showAddTaskDialog() {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_add_task, null);
        EditText nameInput = dialogView.findViewById(R.id.inputTaskName);
        EditText minutesInput = dialogView.findViewById(R.id.inputTaskMinutes);
        EditText secondsInput = dialogView.findViewById(R.id.inputTaskSeconds);

        new AlertDialog.Builder(requireContext())
                .setTitle(R.string.add_task_title)
                .setView(dialogView)
                .setPositiveButton(R.string.add, (d, w) -> {
                    String name = nameInput.getText().toString().trim();
                    int minutes = parseNumber(minutesInput.getText().toString());
                    int seconds = parseNumber(secondsInput.getText().toString());
                    int totalSeconds = minutes * 60 + seconds;
                    if (name.isEmpty() || totalSeconds <= 0) {
                        Toast.makeText(requireContext(), R.string.invalid_task, Toast.LENGTH_SHORT).show();
                        return;
                    }
                    addTask(name, totalSeconds);
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    private int parseNumber(String text) {
        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private void addTask(String name, int totalSeconds) {
        int id = store.nextId();
        String meta = getString(R.string.task_duration_label, TaskStore.formatDuration(totalSeconds));
        Task task = new Task(id, name, meta, totalSeconds, false);

        tasks.add(task);
        adapter.notifyItemInserted(tasks.size() - 1);
        store.save(tasks);

        Toast.makeText(requireContext(), R.string.task_added, Toast.LENGTH_SHORT).show();
    }

    // -------------------------------------------------- Adapter callbacks
    @Override
    public void onTaskDeleted(Task task) {
        store.save(tasks);
        Toast.makeText(requireContext(), R.string.task_deleted, Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onTasksChanged() {
        store.save(tasks); // persist done/undone changes
    }
}
