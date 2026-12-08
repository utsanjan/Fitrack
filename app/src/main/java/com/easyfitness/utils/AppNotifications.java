package com.easyfitness.utils;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import androidx.core.content.ContextCompat;
import com.easyfitness.MainActivity;
import com.easyfitness.R;

/** Notification channels and helpers shared by the rest timer and the music player. */
public final class AppNotifications {
    public static final String CHANNEL_REST = "rest_timer_silent";
    public static final String CHANNEL_MUSIC = "music";
    public static final int ID_REST = 1001;
    public static final int ID_MUSIC = 1002;

    private AppNotifications() {
    }

    public static void ensureChannels(Context context) {
        NotificationManager nm = context.getSystemService(NotificationManager.class);
        if (nm == null) return;
        NotificationChannel rest = new NotificationChannel(CHANNEL_REST,
                context.getString(R.string.channel_rest_timer), NotificationManager.IMPORTANCE_HIGH);
        rest.enableVibration(false); // AlarmReceiver vibrates / beeps itself, per Settings
        rest.setSound(null, null);
        nm.deleteNotificationChannel("rest_timer"); // old channel had the default sound
        nm.createNotificationChannel(rest);
        NotificationChannel music = new NotificationChannel(CHANNEL_MUSIC,
                context.getString(R.string.channel_music), NotificationManager.IMPORTANCE_LOW);
        music.setShowBadge(false);
        nm.createNotificationChannel(music);
    }

    public static boolean canPost(Context context) {
        return Build.VERSION.SDK_INT < 33
                || ContextCompat.checkSelfPermission(context, android.Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED;
    }

    /** Brings the app back to the front (or starts it). */
    public static PendingIntent openAppIntent(Context context) {
        Intent intent = new Intent(context, MainActivity.class)
                .setAction(Intent.ACTION_MAIN)
                .addCategory(Intent.CATEGORY_LAUNCHER)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED);
        return PendingIntent.getActivity(context, 0, intent, PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
    }
}
