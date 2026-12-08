package com.easyfitness.utils;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.media.MediaPlayer;
import android.os.Handler;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.ImageButton;
import android.widget.SeekBar;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.easyfitness.R;
import java.io.File;
import java.io.IOException;
import java.util.List;

/* loaded from: classes.dex */
public class MusicController implements MusicPlaybackService.Controls {
    static final int MUSICCONTROLLER = 1563540;
    static final int MUSICCONTROLLER_PLAY_CLICK = 1563540;
    public static String PREFS_NAME = "music_prefsfile";
    private static final String PREF_TREE = "musicTreeUri";
    /** A playable file of the chosen folder. */
    private static final class Song {
        final String name;
        final android.net.Uri uri;
        Song(String name, android.net.Uri uri) { this.name = name; this.uri = uri; }
    }
    private androidx.activity.result.ActivityResultLauncher<android.net.Uri> folderLauncher;
    private android.net.Uri treeUri = null;
    private boolean receiverRegistered = false;
    AppCompatActivity mActivity;
    private MediaPlayer mediaPlayer;
    private List<Song> songList = new java.util.ArrayList<>();
    NoisyAudioStreamReceiver myNoisyAudioStreamReceiver = null;
    private ImageButton musicPlay = null;
    private ImageButton musicReplay = null;
    private TextView barSongTitle = null;
    private TextView barSongTime = null;
    private SeekBar seekProgressBar = null;
    private android.widget.ProgressBar miniProgress = null;
    private static final String PREF_EXPANDED = "playerExpanded";
    private UnitConverter utils = new UnitConverter();
    private boolean isStopped = true;
    private boolean isPaused = false;
    private boolean newSongSelected = false;
    private boolean isReplayOn = false;
    private String currentFile = "";
    private int currentIndexSongList = -1;
    private Handler mHandler = new Handler();
    private SeekBar.OnSeekBarChangeListener seekBarTouch = new SeekBar.OnSeekBarChangeListener() { // from class: com.easyfitness.utils.MusicController.1
        @Override // android.widget.SeekBar.OnSeekBarChangeListener
        public void onStartTrackingTouch(SeekBar seekBar) {
        }

        @Override // android.widget.SeekBar.OnSeekBarChangeListener
        public void onStopTrackingTouch(SeekBar seekBar) {
            MusicController.this.publishPosition(); // keeps the notification's progress bar in step
        }

        @Override // android.widget.SeekBar.OnSeekBarChangeListener
        public void onProgressChanged(SeekBar seekBar, int i, boolean z) {
            if (MusicController.this.isStopped || !z) {
                return;
            }
            MusicController.this.mediaPlayer.seekTo((int) (MusicController.this.mediaPlayer.getDuration() * (i / 100.0d)));
        }
    };
    private Runnable mUpdateTimeTask = new Runnable() { // from class: com.easyfitness.utils.MusicController.2
        @Override // java.lang.Runnable
        public void run() {
            if (MusicController.this.mediaPlayer == null || !MusicController.this.mediaPlayer.isPlaying()) {
                return;
            }
            long duration = MusicController.this.mediaPlayer.getDuration();
            long currentPosition = MusicController.this.mediaPlayer.getCurrentPosition();
            MusicController.this.barSongTime.setText("" + MusicController.this.utils.milliSecondsToTimer(currentPosition) + " / " + MusicController.this.utils.milliSecondsToTimer(duration));
            MusicController.this.setProgress(MusicController.this.utils.getProgressPercentage(currentPosition, duration));
            MusicController.this.mHandler.postDelayed(this, 201L);
        }
    };
    private IntentFilter intentFilter = null;
    private MediaPlayer.OnCompletionListener songCompletion = new MediaPlayer.OnCompletionListener() { // from class: com.easyfitness.utils.MusicController.3
        @Override // android.media.MediaPlayer.OnCompletionListener
        public void onCompletion(MediaPlayer mediaPlayer) {
            if (MusicController.this.currentIndexSongList + 1 >= MusicController.this.songList.size()) {
                if (MusicController.this.isReplayOn) {
                    MusicController.this.newSongSelected = true;
                    MusicController.this.currentIndexSongList = 0;
                    MusicController.this.Play();
                    return;
                }
                MusicController.this.Stop();
                return;
            }
            MusicController.this.Next();
        }
    };
    private MediaPlayer.OnPreparedListener mediaplayerReady = new MediaPlayer.OnPreparedListener() { // from class: com.easyfitness.utils.MusicController.4
        @Override // android.media.MediaPlayer.OnPreparedListener
        public void onPrepared(MediaPlayer mediaPlayer) {
            MusicController.this.mediaPlayer.start();
            MusicController.this.registerNoisyReceiver();
            MusicController.this.mediaPlayer.setOnCompletionListener(MusicController.this.songCompletion);
            MusicController.this.barSongTitle.setText(MusicPlaybackService.displayTitle(MusicController.this.currentFile));
            MusicController.this.musicPlay.setImageResource(R.drawable.ic_m3_pause);
            MusicController.this.updateProgressBar();
            MusicController.this.publishState(true);
        }
    };
    private View.OnClickListener playerClick = new View.OnClickListener() { // from class: com.easyfitness.utils.MusicController.5
        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            if (MusicController.this.mediaPlayer == null) {
                MusicController.this.createPlayer();
                MusicController.this.loadPreferences();
            }
            int id = view.getId();
            if (id == R.id.playerStop) {
                MusicController.this.Stop();
            } else if (id == R.id.playerList) {
                MusicController.this.showSongList();
            } else if (id == R.id.playerLoop) {
                MusicController.this.isReplayOn = !MusicController.this.isReplayOn;
                MusicController.this.updateRepeatTint();
            } else if (id == R.id.playerNext) {
                MusicController.this.Next();
            } else if (id == R.id.playerPlay) {
                if (MusicController.this.mediaPlayer.isPlaying()) {
                    MusicController.this.Pause();
                } else {
                    MusicController.this.Play();
                }
            } else if (id == R.id.playerPrevious) {
                MusicController.this.Previous();
            }
        }
    };

    public MusicController(AppCompatActivity appCompatActivity) {
        this.mActivity = appCompatActivity;
        // Created from MainActivity's field initializers, i.e. before onCreate: registering here is allowed.
        this.folderLauncher = appCompatActivity.registerForActivityResult(
                new androidx.activity.result.contract.ActivityResultContracts.OpenDocumentTree(), this::onFolderChosen);
    }

    private void chooseFolder() {
        try {
            this.folderLauncher.launch(this.treeUri != null ? this.treeUri
                    : android.provider.DocumentsContract.buildDocumentUri("com.android.externalstorage.documents", "primary:Music"));
        } catch (android.content.ActivityNotFoundException e) {
            Log.w("MusicController", "No folder picker", e);
        }
    }

    private void onFolderChosen(android.net.Uri uri) {
        if (uri == null) return;
        try {
            this.mActivity.getContentResolver().takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
        } catch (SecurityException ignored) {
        }
        this.treeUri = uri;
        savePreferences();
        updateIdleHint();
        buildSongList();
        if (this.songList.isEmpty()) {
            AppToast.errorToast(this.mActivity, this.mActivity.getString(R.string.music_no_audio), 80, AppToast.LENGTH_LONG);
            return;
        }
        if (this.mediaPlayer == null) createPlayer();
        this.currentIndexSongList = 0;
        this.newSongSelected = true;
        Play();
    }

    /** Song list of the current folder, with a button to pick another folder. */
    private void showSongList() {
        if (this.treeUri == null) {
            chooseFolder();
            return;
        }
        buildSongList();
        if (this.songList.isEmpty()) {
            chooseFolder();
            return;
        }
        CharSequence[] names = new CharSequence[this.songList.size()];
        for (int i = 0; i < names.length; i++) names[i] = this.songList.get(i).name;
        new com.google.android.material.dialog.MaterialAlertDialogBuilder(this.mActivity)
                .setTitle(R.string.music_songs)
                .setSingleChoiceItems(names, this.isStopped ? -1 : this.currentIndexSongList, (dialog, which) -> {
                    dialog.dismiss();
                    this.currentIndexSongList = which;
                    this.newSongSelected = true;
                    Play();
                })
                .setNeutralButton(R.string.music_change_folder, (dialog, which) -> chooseFolder())
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    /** Mirrors the state into the media notification (and keeps playback alive with the screen off). */
    private void publishState(boolean playing) {
        if (playing && this.mActivity instanceof com.easyfitness.MainActivity) {
            ((com.easyfitness.MainActivity) this.mActivity).requestNotificationPermission();
        }
        MusicPlaybackService.update(this.mActivity, this, this.currentFile, playing);
    }

    private void publishPosition() {
        if (!this.isStopped && this.mediaPlayer != null) {
            MusicPlaybackService.update(this.mActivity, this, this.currentFile, this.mediaPlayer.isPlaying());
        }
    }

    // MusicPlaybackService.Controls: notification, lock screen and headset buttons.
    @Override public long position() { try { return this.mediaPlayer != null && !this.isStopped ? this.mediaPlayer.getCurrentPosition() : 0; } catch (IllegalStateException e) { return 0; } }
    @Override public long duration() { try { return this.mediaPlayer != null && !this.isStopped ? this.mediaPlayer.getDuration() : 0; } catch (IllegalStateException e) { return 0; } }
    @Override public void seekTo(long ms) { if (this.mediaPlayer != null && !this.isStopped) { this.mediaPlayer.seekTo((int) ms); publishPosition(); } }
    @Override public void play() { if (this.mediaPlayer == null || !this.mediaPlayer.isPlaying()) Play(); }
    @Override public void pause() { if (this.mediaPlayer != null && this.mediaPlayer.isPlaying()) Pause(); }
    @Override public void next() { Next(); }
    @Override public void previous() { Previous(); }
    @Override public void stopPlayback() { Stop(); }

    private void createPlayer() {
        this.mediaPlayer = new MediaPlayer();
        this.mediaPlayer.setWakeMode(this.mActivity.getApplicationContext(), android.os.PowerManager.PARTIAL_WAKE_LOCK);
        this.mediaPlayer.setAudioAttributes(new android.media.AudioAttributes.Builder()
                .setUsage(android.media.AudioAttributes.USAGE_MEDIA)
                .setContentType(android.media.AudioAttributes.CONTENT_TYPE_MUSIC)
                .build());
        this.mediaPlayer.setOnPreparedListener(this.mediaplayerReady);
    }

    private void registerNoisyReceiver() {
        if (this.receiverRegistered) return;
        androidx.core.content.ContextCompat.registerReceiver(this.mActivity, this.myNoisyAudioStreamReceiver,
                this.intentFilter, androidx.core.content.ContextCompat.RECEIVER_NOT_EXPORTED);
        this.receiverRegistered = true;
    }

    private void unregisterNoisyReceiver() {
        if (!this.receiverRegistered) return;
        try {
            this.mActivity.unregisterReceiver(this.myNoisyAudioStreamReceiver);
        } catch (IllegalArgumentException ignored) {
        }
        this.receiverRegistered = false;
    }

    public void initView() {
        this.musicPlay = (ImageButton) this.mActivity.findViewById(R.id.playerPlay);
        ImageButton imageButton = (ImageButton) this.mActivity.findViewById(R.id.playerStop);
        ImageButton imageButton2 = (ImageButton) this.mActivity.findViewById(R.id.playerNext);
        ImageButton imageButton3 = (ImageButton) this.mActivity.findViewById(R.id.playerPrevious);
        ImageButton imageButton4 = (ImageButton) this.mActivity.findViewById(R.id.playerList);
        this.musicReplay = (ImageButton) this.mActivity.findViewById(R.id.playerLoop);
        updateRepeatTint();
        TextView textView = (TextView) this.mActivity.findViewById(R.id.playerSongTitle);
        this.barSongTitle = textView;
        textView.setSingleLine(true);
        this.barSongTitle.setEllipsize(TextUtils.TruncateAt.MARQUEE);
        this.barSongTitle.setHorizontallyScrolling(true);
        this.barSongTitle.setSelected(true);
        SeekBar seekBar = (SeekBar) this.mActivity.findViewById(R.id.playerSeekBar);
        this.seekProgressBar = seekBar;
        seekBar.setMax(100);
        this.miniProgress = (android.widget.ProgressBar) this.mActivity.findViewById(R.id.playerMiniProgress);
        setProgress(0);
        initExpand();
        this.barSongTime = (TextView) this.mActivity.findViewById(R.id.playerSongProgress);
        this.musicPlay.setOnClickListener(this.playerClick);
        imageButton.setOnClickListener(this.playerClick);
        imageButton2.setOnClickListener(this.playerClick);
        imageButton3.setOnClickListener(this.playerClick);
        imageButton4.setOnClickListener(this.playerClick);
        this.musicReplay.setOnClickListener(this.playerClick);
        this.seekProgressBar.setOnSeekBarChangeListener(this.seekBarTouch);
        this.myNoisyAudioStreamReceiver = new NoisyAudioStreamReceiver();
        this.intentFilter = new IntentFilter("android.media.AUDIO_BECOMING_NOISY");
        loadPreferences();
        updateIdleHint();
    }

    /** Seek bar (expanded) and thin progress line (collapsed) always show the same position. */
    private void setProgress(int percent) {
        if (this.seekProgressBar != null) this.seekProgressBar.setProgress(percent);
        if (this.miniProgress != null) this.miniProgress.setProgress(percent);
    }

    /** The chevron shows or hides the seek bar and secondary controls; the choice is remembered. */
    private void initExpand() {
        final View extra = this.mActivity.findViewById(R.id.playerExtra);
        final ImageButton expand = (ImageButton) this.mActivity.findViewById(R.id.playerExpand);
        if (extra == null || expand == null) return;
        final SharedPreferences prefs = this.mActivity.getSharedPreferences(PREFS_NAME, 0);
        applyExpanded(extra, expand, prefs.getBoolean(PREF_EXPANDED, false));
        expand.setOnClickListener(v -> {
            boolean now = extra.getVisibility() != View.VISIBLE;
            applyExpanded(extra, expand, now);
            prefs.edit().putBoolean(PREF_EXPANDED, now).apply();
        });
    }

    private void applyExpanded(View extra, ImageButton expand, boolean expanded) {
        extra.setVisibility(expanded ? View.VISIBLE : View.GONE);
        if (this.miniProgress != null) this.miniProgress.setVisibility(expanded ? View.GONE : View.VISIBLE);
        expand.setRotation(expanded ? 180f : 0f);
    }

    /** Subtitle shown while nothing plays: invite to pick a folder, or to press play. */
    private void updateIdleHint() {
        if (this.barSongTime != null) {
            this.barSongTime.setHint(this.treeUri != null ? R.string.player_ready : R.string.player_idle_subtitle);
        }
    }

    public void Play() {
        if (this.mediaPlayer == null) createPlayer();
        if (this.currentIndexSongList < 0) {
            if (this.treeUri == null) loadPreferences();
            buildSongList();
            if (this.songList.isEmpty()) {
                chooseFolder();
                return;
            }
            this.currentIndexSongList = 0;
            this.newSongSelected = true;
        }
        try {
            if (this.newSongSelected) {
                this.newSongSelected = false;
                Song song = this.songList.get(this.currentIndexSongList);
                this.currentFile = song.name;
                this.mediaPlayer.reset();
                this.mediaPlayer.setDataSource(this.mActivity, song.uri);
                this.mediaPlayer.prepareAsync();
                this.isStopped = false;
                this.isPaused = false;
            } else if (this.isPaused) {
                this.mediaPlayer.start();
                registerNoisyReceiver();
                this.musicPlay.setImageResource(R.drawable.ic_m3_pause);
                updateProgressBar();
                this.isStopped = false;
                this.isPaused = false;
                publishState(true);
            }
        } catch (IOException | RuntimeException e) {
            Log.w("MusicController", "Cannot play " + this.currentFile, e);
            AppToast.errorToast(this.mActivity, this.mActivity.getString(R.string.music_cannot_play), 80, AppToast.LENGTH_LONG);
        }
    }

    public void Pause() {
        if (this.mediaPlayer == null) return;
        this.mediaPlayer.pause();
        unregisterNoisyReceiver();
        this.isPaused = true;
        this.musicPlay.setImageResource(R.drawable.ic_m3_play);
        publishState(false);
    }

    public void Stop() {
        if (this.mediaPlayer == null) return;
        this.mediaPlayer.stop();
        unregisterNoisyReceiver();
        this.isStopped = true;
        this.isPaused = false;
        this.barSongTitle.setText("");
        setProgress(0);
        this.barSongTime.setText("");
        this.currentIndexSongList = -1;
        this.musicPlay.setImageResource(R.drawable.ic_m3_play);
        MusicPlaybackService.stop();
    }

    public void Next() {
        int i = this.currentIndexSongList;
        if (i < 0 || i + 1 >= this.songList.size()) {
            return;
        }
        this.currentIndexSongList++;
        this.newSongSelected = true;
        Play();
    }

    public void Previous() {
        int i = this.currentIndexSongList;
        if (i > 0) {
            this.currentIndexSongList = i - 1;
            this.newSongSelected = true;
            Play();
        }
    }

    private static boolean isAudio(String name, String mime) {
        if (mime != null && mime.startsWith("audio/")) return true;
        String n = name == null ? "" : name.toLowerCase(java.util.Locale.ROOT);
        for (String ext : new String[]{".mp3", ".3gp", ".mp4", ".m4a", ".aac", ".ts", ".flac", ".mid", ".ogg", ".opus", ".mkv", ".wav"}) {
            if (n.endsWith(ext)) return true;
        }
        return false;
    }

    /** Lists the audio files of the chosen folder (one query, sorted by name). */
    private void buildSongList() {
        this.songList = new java.util.ArrayList<>();
        if (this.treeUri == null) return;
        try {
            android.net.Uri children = android.provider.DocumentsContract.buildChildDocumentsUriUsingTree(
                    this.treeUri, android.provider.DocumentsContract.getTreeDocumentId(this.treeUri));
            try (android.database.Cursor c = this.mActivity.getContentResolver().query(children, new String[]{
                    android.provider.DocumentsContract.Document.COLUMN_DOCUMENT_ID,
                    android.provider.DocumentsContract.Document.COLUMN_DISPLAY_NAME,
                    android.provider.DocumentsContract.Document.COLUMN_MIME_TYPE}, null, null, null)) {
                while (c != null && c.moveToNext()) {
                    String name = c.getString(1);
                    if (!isAudio(name, c.getString(2))) continue;
                    this.songList.add(new Song(name,
                            android.provider.DocumentsContract.buildDocumentUriUsingTree(this.treeUri, c.getString(0))));
                }
            }
        } catch (RuntimeException e) {
            // Permission revoked or folder gone: forget it.
            Log.w("MusicController", "Cannot list music folder", e);
            this.treeUri = null;
            savePreferences();
        }
        java.util.Collections.sort(this.songList, (a, b) -> a.name.compareToIgnoreCase(b.name));
    }

    public void updateProgressBar() {
        this.mHandler.postDelayed(this.mUpdateTimeTask, 200L);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void loadPreferences() {
        String uri = this.mActivity.getSharedPreferences(PREFS_NAME, 0).getString(PREF_TREE, null);
        this.treeUri = uri != null ? android.net.Uri.parse(uri) : null;
    }

    private void savePreferences() {
        this.mActivity.getSharedPreferences(PREFS_NAME, 0).edit()
                .putString(PREF_TREE, this.treeUri != null ? this.treeUri.toString() : null)
                .apply();
    }

    public void releaseMediaPlayer() {
        MusicPlaybackService.stop();
        unregisterNoisyReceiver();
        this.mHandler.removeCallbacks(this.mUpdateTimeTask);
        if (this.mediaPlayer != null) {
            this.mediaPlayer.release();
            this.mediaPlayer = null;
        }
    }

    private class NoisyAudioStreamReceiver extends BroadcastReceiver {
        private NoisyAudioStreamReceiver() {
        }

        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            if ("android.media.AUDIO_BECOMING_NOISY".equals(intent.getAction())) {
                MusicController.this.Pause();
                Log.d("Message", "HeadPhone Unplugged");
            }
        }
    }

    /** Repeat icon uses the primary colour while repeat is on (M3 toggle-icon pattern). */
    void updateRepeatTint() {
        if (this.musicReplay == null) return;
        int attr = this.isReplayOn ? androidx.appcompat.R.attr.colorPrimary
                : com.google.android.material.R.attr.colorOnSurfaceVariant;
        this.musicReplay.setImageTintList(android.content.res.ColorStateList.valueOf(
            com.google.android.material.color.MaterialColors.getColor(this.musicReplay, attr)));
        this.musicReplay.setActivated(this.isReplayOn);
    }
}
