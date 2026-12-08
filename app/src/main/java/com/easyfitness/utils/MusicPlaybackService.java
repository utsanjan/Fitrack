package com.easyfitness.utils;

import android.app.Notification;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ServiceInfo;
import android.graphics.drawable.Icon;
import android.media.MediaMetadata;
import android.media.session.MediaSession;
import android.media.session.PlaybackState;
import android.os.IBinder;
import androidx.core.app.ServiceCompat;
import androidx.core.content.ContextCompat;
import com.easyfitness.R;

/**
 * Foreground service for the mini music player: keeps playback alive with the screen off and shows a
 * media notification (lock screen / quick settings controls) backed by a MediaSession.
 * The MediaPlayer itself stays in {@link MusicController}; this service forwards the controls to it.
 */
public class MusicPlaybackService extends Service {
    public interface Controls {
        void play();
        void pause();
        void next();
        void previous();
        void stopPlayback();
        long position();
        long duration();
        void seekTo(long ms);
    }

    private static final String ACTION_PLAY_PAUSE = "fitrack.music.PLAY_PAUSE";
    private static final String ACTION_NEXT = "fitrack.music.NEXT";
    private static final String ACTION_PREVIOUS = "fitrack.music.PREVIOUS";
    private static final String ACTION_STOP = "fitrack.music.STOP";

    private static MusicPlaybackService instance;
    private static Controls controls;
    private static String title = "";
    private static boolean playing;

    private MediaSession session;

    /** Called by the player whenever the song or the play/pause state changes. */
    public static void update(Context context, Controls c, String songTitle, boolean isPlaying) {
        controls = c;
        title = songTitle == null ? "" : songTitle;
        playing = isPlaying;
        if (instance != null) {
            instance.refresh();
        } else if (isPlaying) {
            ContextCompat.startForegroundService(context, new Intent(context, MusicPlaybackService.class));
        }
    }

    /** Playback stopped or the player is gone: remove the notification and the service. */
    public static void stop() {
        if (instance != null) instance.shutdown();
    }

    @Override
    public void onCreate() {
        super.onCreate();
        instance = this;
        AppNotifications.ensureChannels(this);
        this.session = new MediaSession(this, "Fitrack");
        this.session.setCallback(new MediaSession.Callback() {
            @Override public void onPlay() { if (controls != null) controls.play(); }
            @Override public void onPause() { if (controls != null) controls.pause(); }
            @Override public void onSkipToNext() { if (controls != null) controls.next(); }
            @Override public void onSkipToPrevious() { if (controls != null) controls.previous(); }
            @Override public void onStop() { if (controls != null) controls.stopPlayback(); }
            @Override public void onSeekTo(long pos) { if (controls != null) controls.seekTo(pos); }
        });
        this.session.setActive(true);
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        String action = intent != null ? intent.getAction() : null;
        if (controls != null && action != null) {
            switch (action) {
                case ACTION_PLAY_PAUSE: if (playing) controls.pause(); else controls.play(); break;
                case ACTION_NEXT: controls.next(); break;
                case ACTION_PREVIOUS: controls.previous(); break;
                case ACTION_STOP: controls.stopPlayback(); break;
                default: break;
            }
        }
        if (instance == this && this.session != null) refresh();
        return START_NOT_STICKY;
    }

    private PendingIntent action(String action, int requestCode) {
        return PendingIntent.getService(this, requestCode, new Intent(this, MusicPlaybackService.class).setAction(action),
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
    }

    private Notification.Action button(int icon, int label, String action, int requestCode) {
        return new Notification.Action.Builder(Icon.createWithResource(this, icon), getString(label), action(action, requestCode)).build();
    }

    /** "My song.mp3" -> "My song" */
    static String displayTitle(String fileName) {
        if (fileName == null) return "";
        int dot = fileName.lastIndexOf('.');
        return dot > 0 ? fileName.substring(0, dot) : fileName;
    }

    private void refresh() {
        String shownTitle = displayTitle(title);
        long duration = controls != null ? controls.duration() : 0;
        long position = controls != null ? controls.position() : PlaybackState.PLAYBACK_POSITION_UNKNOWN;
        this.session.setMetadata(new MediaMetadata.Builder()
                .putString(MediaMetadata.METADATA_KEY_TITLE, shownTitle)
                .putLong(MediaMetadata.METADATA_KEY_DURATION, duration > 0 ? duration : -1)
                .putString(MediaMetadata.METADATA_KEY_ARTIST, getString(R.string.app_name))
                .build());
        this.session.setPlaybackState(new PlaybackState.Builder()
                .setActions(PlaybackState.ACTION_PLAY | PlaybackState.ACTION_PAUSE | PlaybackState.ACTION_PLAY_PAUSE
                        | PlaybackState.ACTION_SKIP_TO_NEXT | PlaybackState.ACTION_SKIP_TO_PREVIOUS | PlaybackState.ACTION_STOP | PlaybackState.ACTION_SEEK_TO)
                .setState(playing ? PlaybackState.STATE_PLAYING : PlaybackState.STATE_PAUSED,
                        position, playing ? 1f : 0f)
                .build());
        Notification notification = new Notification.Builder(this, AppNotifications.CHANNEL_MUSIC)
                .setSmallIcon(R.drawable.ic_stat_music)
                .setColor(getColor(R.color.brand_blue))
                .setContentTitle(shownTitle)
                .setContentText(getString(R.string.app_name))
                .setContentIntent(AppNotifications.openAppIntent(this))
                .setDeleteIntent(action(ACTION_STOP, 4))
                .setOngoing(playing)
                .setShowWhen(false)
                .setCategory(Notification.CATEGORY_TRANSPORT)
                .setVisibility(Notification.VISIBILITY_PUBLIC)
                .addAction(button(R.drawable.ic_stat_prev, R.string.player_previous, ACTION_PREVIOUS, 1))
                .addAction(playing ? button(R.drawable.ic_stat_pause, R.string.player_pause, ACTION_PLAY_PAUSE, 2)
                        : button(R.drawable.ic_stat_play, R.string.player_resume, ACTION_PLAY_PAUSE, 2))
                .addAction(button(R.drawable.ic_stat_next, R.string.player_next, ACTION_NEXT, 3))
                .setStyle(new Notification.MediaStyle()
                        .setMediaSession(this.session.getSessionToken())
                        .setShowActionsInCompactView(0, 1, 2))
                .build();
        ServiceCompat.startForeground(this, AppNotifications.ID_MUSIC, notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK);
    }

    private void shutdown() {
        ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE);
        stopSelf();
    }

    @Override
    public void onDestroy() {
        if (this.session != null) this.session.release();
        this.session = null;
        if (instance == this) instance = null;
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
