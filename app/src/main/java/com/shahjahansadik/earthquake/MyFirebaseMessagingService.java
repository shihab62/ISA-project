package com.shahjahansadik.earthquake;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Build;
import android.util.Log;

import androidx.core.app.NotificationCompat;

import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;

import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;

public class MyFirebaseMessagingService extends FirebaseMessagingService {

    private static final String CHANNEL_ID = "quake_channel";

    @Override
    public void onMessageReceived(RemoteMessage remoteMessage) {

        Log.d("FCM", "MESSAGE RECEIVED ✔");

        String title = "New Alert";
        String body = "Tap to view details";
        String imageUrl = null;
        String targetActivity = "MainActivity";
        String requestId = "";

        // 🔥 Notification payload
        if (remoteMessage.getNotification() != null) {
            title = remoteMessage.getNotification().getTitle();
            body = remoteMessage.getNotification().getBody();
        }

        // 🔥 Data payload (main use)
        if (remoteMessage.getData() != null && !remoteMessage.getData().isEmpty()) {

            title = remoteMessage.getData().getOrDefault("title", title);
            body = remoteMessage.getData().getOrDefault("body", body);
            imageUrl = remoteMessage.getData().get("image");
            requestId = remoteMessage.getData().getOrDefault("request_id", "");
            targetActivity = remoteMessage.getData().getOrDefault("target_activity", "MainActivity");
        }

        sendNotification(title, body, imageUrl, targetActivity, requestId);
    }

    @Override
    public void onNewToken(String token) {
        Log.d("FCM_TOKEN", "NEW TOKEN: " + token);
    }

    // 🔥 MAIN NOTIFICATION METHOD
    private void sendNotification(String title, String body, String imageUrl,
                                  String targetActivity, String requestId) {

        createChannel();

        Intent intent;

        // 🔥 Activity routing
        switch (targetActivity) {

            case "MainActivity10":
                intent = new Intent(this, MainActivity.class);
                break;

            default:
                intent = new Intent(this, MainActivity.class);
                break;
        }

        intent.putExtra("request_id", requestId);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);

        PendingIntent pendingIntent = PendingIntent.getActivity(
                this,
                (int) System.currentTimeMillis(),
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        Uri soundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION);

        // 🔥 Base builder
        NotificationCompat.Builder builder =
                new NotificationCompat.Builder(this, CHANNEL_ID)
                        .setSmallIcon(R.drawable.ic_launcher_foreground) // ✔ FIXED ICON
                        .setContentTitle(title)
                        .setContentText(body)
                        .setAutoCancel(true)
                        .setSound(soundUri)
                        .setContentIntent(pendingIntent)
                        .setPriority(NotificationCompat.PRIORITY_HIGH);

        // 🖼️ IMAGE SUPPORT
        if (imageUrl != null && !imageUrl.isEmpty()) {

            new Thread(() -> {

                Bitmap bitmap = getBitmapFromURL(imageUrl);

                if (bitmap != null) {

                    NotificationCompat.BigPictureStyle style =
                            new NotificationCompat.BigPictureStyle()
                                    .bigPicture(bitmap)
                                    .setSummaryText(body);

                    builder.setStyle(style);
                    builder.setLargeIcon(bitmap);
                } else {

                    builder.setStyle(
                            new NotificationCompat.BigTextStyle()
                                    .bigText(body)
                    );
                }

                showNotification(builder, requestId);

            }).start();

        } else {

            builder.setStyle(
                    new NotificationCompat.BigTextStyle()
                            .bigText(body)
            );

            showNotification(builder, requestId);
        }
    }

    // 🔥 CREATE CHANNEL
    private void createChannel() {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    "Earthquake Alerts",
                    NotificationManager.IMPORTANCE_HIGH
            );

            channel.setDescription("FCM Notifications");

            NotificationManager manager =
                    getSystemService(NotificationManager.class);

            manager.createNotificationChannel(channel);
        }
    }

    // 🔥 SHOW NOTIFICATION
    private void showNotification(NotificationCompat.Builder builder, String requestId) {

        NotificationManager manager =
                (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);

        manager.notify(
                requestId != null ? requestId.hashCode() : (int) System.currentTimeMillis(),
                builder.build()
        );
    }

    // 🔥 IMAGE DOWNLOAD METHOD
    private Bitmap getBitmapFromURL(String imageUrl) {

        try {
            URL url = new URL(imageUrl);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setDoInput(true);
            connection.connect();

            InputStream input = connection.getInputStream();
            return BitmapFactory.decodeStream(input);

        } catch (Exception e) {
            e.printStackTrace();
            Log.e("FCM_IMAGE", "Image load failed");
            return null;
        }
    }
}