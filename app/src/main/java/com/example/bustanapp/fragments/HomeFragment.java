package com.example.bustanapp.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.bustanapp.R;
import com.example.bustanapp.TimerActivity;
import com.example.bustanapp.adapters.GardenAdapter;
import com.example.bustanapp.notifications.NotificationHelper;
import com.example.bustanapp.util.GardenState;
import com.google.android.material.button.MaterialButton;

public class HomeFragment extends Fragment {

    private GardenAdapter gardenAdapter;
    private TextView sessionsValue, minutesValue, plantsValue;
    private GardenState state;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_home, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        state = new GardenState(requireContext());

        sessionsValue = view.findViewById(R.id.statSessions);
        minutesValue = view.findViewById(R.id.statMinutes);
        plantsValue = view.findViewById(R.id.statPlants);

        RecyclerView garden = view.findViewById(R.id.gardenGrid);
        garden.setLayoutManager(new GridLayoutManager(requireContext(), 3));
        garden.setNestedScrollingEnabled(false);
        gardenAdapter = new GardenAdapter(state.getPlants());
        garden.setAdapter(gardenAdapter);

        MaterialButton startFocus = view.findViewById(R.id.startFocusButton);
        startFocus.setOnClickListener(v ->
                startActivity(new Intent(requireContext(), TimerActivity.class)));

        MaterialButton summaryButton = view.findViewById(R.id.summaryButton);
        summaryButton.setOnClickListener(v -> sendDailySummary());

        refresh();
    }

    @Override
    public void onResume() {
        super.onResume();
        refresh(); // reflect new plants after a focus session
    }

    private void refresh() {
        gardenAdapter.setPlants(state.getPlants());
        sessionsValue.setText(String.valueOf(state.getSessions()));
        minutesValue.setText(String.valueOf(state.getMinutes()));
        plantsValue.setText(String.valueOf(state.getPlants()));
    }

    private void sendDailySummary() {
        String summary = getString(R.string.notif_summary_body,
                state.getMinutes(), state.getSessions(), state.getPlants());
        new NotificationHelper(requireContext())
                .showBigText(getString(R.string.notif_summary_title), summary);
    }
}
