package com.easyfitness;

import android.app.Activity;
import android.app.Dialog;
import android.os.Bundle;
import android.os.SystemClock;
import android.view.View;
import android.widget.Button;
import com.easyfitness.utils.M3DialogWindow;
import com.google.android.material.button.MaterialButton;
import gr.antoniom.chronometer.Chronometer;

/* loaded from: classes.dex */
public class ChronoDialogbox extends Dialog implements View.OnClickListener {
    public Activity c;
    public Chronometer chrono;
    private boolean chronoResetted;
    private boolean chronoStarted;
    public Dialog d;
    public Button exit;
    public Button reset;
    long startTime;
    public Button startstop;
    long stopTime;
    String strCurrentTime;

    public ChronoDialogbox(Activity activity) {
        super(activity);
        this.strCurrentTime = "";
        this.startTime = 0L;
        this.stopTime = 0L;
        this.chronoStarted = false;
        this.chronoResetted = false;
        this.c = activity;
    }

    @Override // android.app.Dialog
    protected void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        M3DialogWindow.prepare(this);
        setContentView(R.layout.dialog_chrono);
        M3DialogWindow.style(this);
        setCanceledOnTouchOutside(false);
        this.startstop = (Button) findViewById(R.id.btn_startstop);
        this.exit = (Button) findViewById(R.id.btn_exit);
        this.reset = (Button) findViewById(R.id.btn_reset);
        this.chrono = (Chronometer) findViewById(R.id.chronoValue);
        this.startstop.setOnClickListener(this);
        this.exit.setOnClickListener(this);
        this.reset.setOnClickListener(this);
        this.chrono.setBase(SystemClock.elapsedRealtime());
        this.chrono.start();
        this.startTime = SystemClock.elapsedRealtime();
        this.chronoStarted = true;
        showRunning(true);
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        int switchId1 = view.getId();
        if (switchId1 == R.id.btn_exit) {
                this.chrono.stop();
                this.chronoStarted = false;
                this.chrono.setText("00:00:0");
                showRunning(false);
                dismiss();
        } else if (switchId1 == R.id.btn_reset) {
                long elapsedRealtime = SystemClock.elapsedRealtime();
                this.startTime = elapsedRealtime;
                this.chrono.setBase(elapsedRealtime);
                this.chrono.setText("00:00:0");
                this.chronoResetted = true;
        } else if (switchId1 == R.id.btn_startstop) {
                if (this.chronoStarted) {
                    this.chrono.stop();
                    this.stopTime = SystemClock.elapsedRealtime();
                    this.chronoStarted = false;
                    showRunning(false);
                } else {
                    if (this.chronoResetted) {
                        long elapsedRealtime2 = SystemClock.elapsedRealtime();
                        this.startTime = elapsedRealtime2;
                        this.chrono.setBase(elapsedRealtime2);
                    } else {
                        long elapsedRealtime3 = SystemClock.elapsedRealtime() - (this.stopTime - this.startTime);
                        this.startTime = elapsedRealtime3;
                        this.chrono.setBase(elapsedRealtime3);
                    }
                    this.chrono.start();
                    this.chronoStarted = true;
                    showRunning(true);
                }
                this.chronoResetted = false;
        }
    }

    /** Start/stop button shows the action it will perform next. */
    private void showRunning(boolean running) {
        this.startstop.setText(running ? R.string.player_stop : R.string.start);
        if (this.startstop instanceof MaterialButton) {
            ((MaterialButton) this.startstop).setIconResource(running ? R.drawable.ic_m3_pause : R.drawable.ic_m3_play);
        }
    }
}
