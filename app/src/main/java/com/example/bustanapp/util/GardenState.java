package com.example.bustanapp.util;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Stores the user's garden progress (plants grown and focus sessions completed)
 * so the home screen reflects new plants after a focus session.
 */
public class GardenState {

    private static final String PREFS = "bustan_prefs";
    private static final String KEY_PLANTS = "plants";
    private static final String KEY_SESSIONS = "sessions";

    /** Total number of pots shown in the garden grid. */
    public static final int SLOTS = 6;

    private final SharedPreferences prefs;

    public GardenState(Context context) {
        prefs = context.getApplicationContext()
                .getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public int getPlants() {
        return prefs.getInt(KEY_PLANTS, 3); // start with a few plants already grown
    }

    public int getSessions() {
        return prefs.getInt(KEY_SESSIONS, 3);
    }

    /** Focus minutes is derived from completed sessions (25 minutes each). */
    public int getMinutes() {
        return getSessions() * 25;
    }

    /** Called when a focus session completes: grows one plant and counts the session. */
    public void onSessionCompleted() {
        int plants = Math.min(getPlants() + 1, SLOTS);
        int sessions = getSessions() + 1;
        prefs.edit()
                .putInt(KEY_PLANTS, plants)
                .putInt(KEY_SESSIONS, sessions)
                .apply();
    }

    /** Clears all garden progress so the app returns to its initial state (used by Reset). */
    public void reset() {
        prefs.edit().clear().apply();
    }
}
