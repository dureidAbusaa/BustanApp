package com.example.bustanapp;

import android.app.Application;

import com.example.bustanapp.notifications.AppNotificationChannels;

public class BustanApp extends Application {

    @Override
    public void onCreate() {
        super.onCreate();
        // Create notification channels once when the app starts.
        AppNotificationChannels.createAll(this);
    }
}
