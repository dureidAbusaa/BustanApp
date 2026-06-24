package com.example.bustanapp.service;

import androidx.annotation.NonNull;

import com.example.bustanapp.R;
import com.example.bustanapp.notifications.NotificationHelper;
import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;

import java.util.Map;

/**
 * Receives push messages from Firebase Cloud Messaging.
 *
 * Send a test message from the Firebase Console (or your server) with a data field
 * "type" set to one of: simple, big_text, action, challenge — and this service
 * builds the matching notification.
 */
public class BustanMessagingService extends FirebaseMessagingService {

    @Override
    public void onNewToken(@NonNull String token) {
        super.onNewToken(token);
        // The token identifies this device. Send it to your server here.
        // For this project it is shown on the Settings screen instead.
    }

    @Override
    public void onMessageReceived(@NonNull RemoteMessage remoteMessage) {
        super.onMessageReceived(remoteMessage);

        NotificationHelper helper = new NotificationHelper(this);
        Map<String, String> data = remoteMessage.getData();

        String type = data.get("type");
        String title = data.get("title");
        String body = data.get("body");

        if (type == null) {
            // Fall back to a simple notification using the notification payload (if any).
            if (remoteMessage.getNotification() != null) {
                title = remoteMessage.getNotification().getTitle();
                body = remoteMessage.getNotification().getBody();
            }
            helper.showSimple(orDefault(title, getString(R.string.app_name)),
                    orDefault(body, getString(R.string.notif_push_default)));
            return;
        }

        switch (type) {
            case "big_text":
                helper.showBigText(orDefault(title, getString(R.string.notif_summary_title)),
                        orDefault(body, getString(R.string.notif_push_default)));
                break;
            case "action":
                helper.showAction(orDefault(title, getString(R.string.notif_reminder_title)),
                        orDefault(body, getString(R.string.notif_push_default)));
                break;
            case "challenge":
                helper.showFriendChallenge(orDefault(title, getString(R.string.notif_challenge_title)),
                        orDefault(body, getString(R.string.notif_challenge_text)));
                break;
            case "simple":
            default:
                helper.showSimple(orDefault(title, getString(R.string.app_name)),
                        orDefault(body, getString(R.string.notif_push_default)));
                break;
        }
    }

    private String orDefault(String value, String fallback) {
        return (value == null || value.isEmpty()) ? fallback : value;
    }
}
