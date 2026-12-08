package com.easyfitness.utils;

import android.app.Notification;
import android.app.NotificationManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.VibrationEffect;
import android.os.Vibrator;
import com.easyfitness.R;

/** Fires when the rest time ends: vibrates and/or beeps (per Settings) and, if allowed, posts a "rest is over" notification. */
public class AlarmReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        android.content.SharedPreferences prefs = androidx.preference.PreferenceManager.getDefaultSharedPreferences(context);
        Vibrator vibrator = context.getSystemService(Vibrator.class);
        if (vibrator != null && prefs.getBoolean("restVibrate", true)) {
            vibrator.vibrate(VibrationEffect.createWaveform(new long[]{0, 500, 500, 500, 500, 500}, -1));
        }
        if (prefs.getBoolean("restSound", false)) {
            android.media.Ringtone tone = android.media.RingtoneManager.getRingtone(context,
                    android.media.RingtoneManager.getDefaultUri(android.media.RingtoneManager.TYPE_NOTIFICATION));
            if (tone != null) {
                tone.setAudioAttributes(new android.media.AudioAttributes.Builder()
                        .setUsage(android.media.AudioAttributes.USAGE_ALARM)
                        .setContentType(android.media.AudioAttributes.CONTENT_TYPE_SONIFICATION).build());
                tone.play();
            }
        }
        if (!AppNotifications.canPost(context)) return;
        AppNotifications.ensureChannels(context);
        Notification notification = new Notification.Builder(context, AppNotifications.CHANNEL_REST)
                .setSmallIcon(R.drawable.ic_stat_timer)
                .setColor(context.getColor(R.color.brand_blue))
                .setContentTitle(context.getString(R.string.rest_over_title))
                .setContentText(context.getString(R.string.rest_over_text))
                .setCategory(Notification.CATEGORY_ALARM)
                .setContentIntent(AppNotifications.openAppIntent(context))
                .setAutoCancel(true)
                .setTimeoutAfter(2 * 60 * 1000)
                .build();
        NotificationManager nm = context.getSystemService(NotificationManager.class);
        if (nm != null) nm.notify(AppNotifications.ID_REST, notification);
    }
}
