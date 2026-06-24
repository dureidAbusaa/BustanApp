package com.example.bustanapp.fragments;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

import com.example.bustanapp.MainActivity;
import com.example.bustanapp.R;
import com.example.bustanapp.notifications.NotificationHelper;
import com.example.bustanapp.util.GardenState;
import com.example.bustanapp.util.TaskStore;
import com.google.android.material.button.MaterialButton;
import com.google.firebase.messaging.FirebaseMessaging;

public class SettingsFragment extends Fragment {

    private TextView tokenText;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_settings, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        tokenText = view.findViewById(R.id.tokenText);
        loadToken();

        MaterialButton copyButton = view.findViewById(R.id.copyTokenButton);
        copyButton.setOnClickListener(v -> copyToken());

        MaterialButton challengeButton = view.findViewById(R.id.challengeButton);
        challengeButton.setOnClickListener(v ->
                new NotificationHelper(requireContext()).showFriendChallenge(
                        getString(R.string.notif_challenge_title),
                        getString(R.string.notif_challenge_text)));

        MaterialButton resetButton = view.findViewById(R.id.resetButton);
        resetButton.setOnClickListener(v -> confirmReset());
    }

    /**
     * Loads the real FCM device token. If Firebase is not configured yet
     * (no valid google-services.json), a placeholder token is shown so the
     * screen still works during development.
     */
    private void loadToken() {
        try {
            FirebaseMessaging.getInstance().getToken()
                    .addOnCompleteListener(task -> {
                        if (task.isSuccessful() && task.getResult() != null) {
                            tokenText.setText(task.getResult());
                        } else {
                            tokenText.setText(R.string.token_placeholder);
                        }
                    });
        } catch (Exception e) {
            tokenText.setText(R.string.token_placeholder);
        }
    }

    private void copyToken() {
        ClipboardManager clipboard =
                (ClipboardManager) requireContext().getSystemService(Context.CLIPBOARD_SERVICE);
        if (clipboard != null) {
            clipboard.setPrimaryClip(ClipData.newPlainText("FCM Token", tokenText.getText()));
            Toast.makeText(requireContext(), R.string.toast_token_copied, Toast.LENGTH_SHORT).show();
        }
    }

    // ------------------------------------------------------------- Reset
    private void confirmReset() {
        new AlertDialog.Builder(requireContext())
                .setTitle(R.string.reset_title)
                .setMessage(R.string.reset_message)
                .setPositiveButton(R.string.reset, (d, w) -> doReset())
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    /** Clears all tasks and saved data, and returns the app to its initial state. */
    private void doReset() {
        new TaskStore(requireContext()).clear();
        new GardenState(requireContext()).reset();

        Toast.makeText(requireContext(), R.string.reset_done, Toast.LENGTH_SHORT).show();

        // Relaunch the app at its initial state (Home tab, default tasks, empty garden)
        Intent intent = new Intent(requireContext(), MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        requireActivity().finish();
    }
}
