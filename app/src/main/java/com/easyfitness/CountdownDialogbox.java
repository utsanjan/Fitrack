package com.easyfitness;

import android.app.Activity;
import android.app.AlarmManager;
import android.app.Dialog;
import android.app.PendingIntent;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.os.SystemClock;
import android.preference.PreferenceManager;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import androidx.core.app.NotificationCompat;
import com.easyfitness.utils.AlarmReceiver;
import com.easyfitness.utils.UnitConverter;
import com.easyfitness.utils.M3DialogWindow;
import com.google.android.material.progressindicator.CircularProgressIndicator;
import gr.antoniom.chronometer.Chronometer;
import java.text.DecimalFormat;

/* loaded from: classes.dex */
public class CountdownDialogbox extends Dialog implements View.OnClickListener {
    public Activity activity;
    public Chronometer chrono;
    public Dialog d;
    public Button exit;
    private int iRestTime;
    private int lNbSerie;
    private float lTotalMachine;
    private float lTotalSession;
    private Chronometer.OnChronometerTickListener onChronometerTick;
    public DialogInterface.OnDismissListener onDismissChrono;
    private CircularProgressIndicator progressCircle;

    public /* synthetic */ void lambda$new$0$CountdownDialogbox(DialogInterface dialogInterface) {
        unregisterAlarm(getContext(), 100101);
    }

    public CountdownDialogbox(Activity activity, int i) {
        super(activity);
        this.onDismissChrono = new DialogInterface.OnDismissListener() { // from class: com.easyfitness.-$$Lambda$CountdownDialogbox$5ZsfAVuL4F88mMKBysWJmv_6uNw
            @Override // android.content.DialogInterface.OnDismissListener
            public final void onDismiss(DialogInterface dialogInterface) {
                CountdownDialogbox.this.lambda$new$0$CountdownDialogbox(dialogInterface);
            }
        };
        this.lNbSerie = 0;
        this.lTotalSession = 0.0f;
        this.lTotalMachine = 0.0f;
        this.iRestTime = 60;
        this.onChronometerTick = new Chronometer.OnChronometerTickListener() { // from class: com.easyfitness.CountdownDialogbox.1
            boolean bFirst = true;

            @Override // gr.antoniom.chronometer.Chronometer.OnChronometerTickListener
            public void onChronometerTick(Chronometer chronometer) {
                int timeElapsed = (int) (CountdownDialogbox.this.chrono.getTimeElapsed() / 1000);
                // Ring drains as the rest time runs out.
                CountdownDialogbox.this.progressCircle.setProgressCompat(Math.max(0, -timeElapsed), true);
                if (timeElapsed >= 0) {
                    CountdownDialogbox.this.chrono.stop();
                    CountdownDialogbox.this.dismiss();
                }
            }
        };
        this.activity = activity;
        this.iRestTime = i;
    }

    public static void registerAlarm(Context context, int i, long j) {
        PendingIntent broadcast = PendingIntent.getBroadcast(context, i, new Intent(context, (Class<?>) AlarmReceiver.class), PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (alarmManager == null) {
            return;
        }
        if (android.os.Build.VERSION.SDK_INT < 31 || alarmManager.canScheduleExactAlarms()) {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.ELAPSED_REALTIME_WAKEUP, j, broadcast);
        } else {
            alarmManager.setAndAllowWhileIdle(AlarmManager.ELAPSED_REALTIME_WAKEUP, j, broadcast);
        }
    }

    public static void unregisterAlarm(Context context, int i) {
        PendingIntent broadcast = PendingIntent.getBroadcast(context, i, new Intent(context, (Class<?>) AlarmReceiver.class), PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
        ((AlarmManager) context.getSystemService(Context.ALARM_SERVICE)).cancel(broadcast);
        broadcast.cancel();
    }

    @Override // android.app.Dialog
    protected void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        M3DialogWindow.prepare(this);
        setContentView(R.layout.dialog_rest);
        M3DialogWindow.style(this);
        setCanceledOnTouchOutside(true);
        this.exit = (Button) findViewById(R.id.btn_exit);
        this.chrono = (Chronometer) findViewById(R.id.chronoValue);
        TextView textView = (TextView) findViewById(R.id.idNbSeries);
        TextView textView2 = (TextView) findViewById(R.id.idTotalSession);
        TextView textView3 = (TextView) findViewById(R.id.idTotalWeightMachine);
        this.progressCircle = (CircularProgressIndicator) findViewById(R.id.donut_progress);
        this.progressCircle.setMax(Math.max(1, this.iRestTime));
        this.progressCircle.setProgress(this.iRestTime);
        this.exit.setOnClickListener(this);
        int intValue = Integer.valueOf(PreferenceManager.getDefaultSharedPreferences(getContext()).getString("defaultUnit", "0")).intValue();
        DecimalFormat decimalFormat = new DecimalFormat("#.##");
        if (intValue == 0) {
            textView3.setText(decimalFormat.format(this.lTotalMachine) + " " + ((Object) getContext().getResources().getText(R.string.KgUnitLabel)));
            textView2.setText(decimalFormat.format((double) this.lTotalSession) + " " + ((Object) getContext().getResources().getText(R.string.KgUnitLabel)));
        } else if (intValue == 1) {
            textView3.setText(decimalFormat.format(UnitConverter.KgtoLbs(this.lTotalMachine)) + " " + ((Object) getContext().getResources().getText(R.string.LbsUnitLabel)));
            textView2.setText(decimalFormat.format((double) UnitConverter.KgtoLbs(this.lTotalSession)) + " " + ((Object) getContext().getResources().getText(R.string.LbsUnitLabel)));
        }
        textView.setText(Integer.toString(this.lNbSerie));
        this.chrono.setOnChronometerTickListener(this.onChronometerTick);
        this.chrono.setBase(SystemClock.elapsedRealtime() + ((this.iRestTime + 1) * 1000));
        this.chrono.setPrecision(false);
        this.chrono.start();
        setOnDismissListener(this.onDismissChrono);
        registerAlarm(getContext(), 100101, SystemClock.elapsedRealtime() + ((this.iRestTime - 2) * 1000));
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        if (view.getId() == R.id.btn_exit) {
            this.chrono.stop();
            this.chrono.setText("00:00");
            dismiss();
        }
    }

    public void setTotalWeightSession(float f) {
        this.lTotalSession = f;
    }

    public void setTotalWeightMachine(float f) {
        this.lTotalMachine = f;
    }

    public void setNbSeries(int i) {
        this.lNbSerie = i;
    }
}
