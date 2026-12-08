package gr.antoniom.chronometer;

import android.content.Context;
import android.os.Handler;
import android.os.Message;
import android.os.SystemClock;
import android.util.AttributeSet;
import androidx.appcompat.widget.AppCompatTextView;
import java.text.DecimalFormat;

/* loaded from: classes.dex */
public class Chronometer extends AppCompatTextView {
    private static final String TAG = "Chronometer";
    private static final int TICK_WHAT = 2;
    private long mBase;
    private Handler mHandler;
    private OnChronometerTickListener mOnChronometerTickListener;
    private boolean mPreciseClock;
    private boolean mRunning;
    private boolean mStarted;
    private boolean mVisible;
    private long timeElapsed;

    public interface OnChronometerTickListener {
        void onChronometerTick(Chronometer chronometer);
    }

    public Chronometer(Context context) {
        this(context, null, 0);
    }

    public Chronometer(Context context, AttributeSet attributeSet) {
        this(context, attributeSet, 0);
    }

    public Chronometer(Context context, AttributeSet attributeSet, int i) {
        super(context, attributeSet, i);
        this.mPreciseClock = true;
        this.mHandler = new Handler() { // from class: gr.antoniom.chronometer.Chronometer.1
            @Override // android.os.Handler
            public void handleMessage(Message message) {
                if (Chronometer.this.mRunning) {
                    Chronometer.this.updateText(SystemClock.elapsedRealtime());
                    Chronometer.this.dispatchChronometerTick();
                    if (Chronometer.this.mPreciseClock) {
                        Chronometer.this.mHandler.sendMessageDelayed(Message.obtain(Chronometer.this.mHandler, 2), 100L);
                    } else {
                        Chronometer.this.mHandler.sendMessageDelayed(Message.obtain(Chronometer.this.mHandler, 2), 1000L);
                    }
                }
            }
        };
        init();
    }

    private void init() {
        long elapsedRealtime = SystemClock.elapsedRealtime();
        this.mBase = elapsedRealtime;
        updateText(elapsedRealtime);
    }

    public long getBase() {
        return this.mBase;
    }

    public void setBase(long j) {
        this.mBase = j;
        dispatchChronometerTick();
        updateText(SystemClock.elapsedRealtime());
    }

    public void setPrecision(boolean z) {
        this.mPreciseClock = z;
    }

    public OnChronometerTickListener getOnChronometerTickListener() {
        return this.mOnChronometerTickListener;
    }

    public void setOnChronometerTickListener(OnChronometerTickListener onChronometerTickListener) {
        this.mOnChronometerTickListener = onChronometerTickListener;
    }

    public void start() {
        this.mStarted = true;
        updateRunning();
    }

    public void stop() {
        this.mStarted = false;
        updateRunning();
    }

    public void setStarted(boolean z) {
        this.mStarted = z;
        updateRunning();
    }

    @Override // android.view.View
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        this.mVisible = false;
        updateRunning();
    }

    @Override // android.view.View
    protected void onWindowVisibilityChanged(int i) {
        super.onWindowVisibilityChanged(i);
        this.mVisible = i == 0;
        updateRunning();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public synchronized void updateText(long j) {
        this.timeElapsed = j - this.mBase;
        DecimalFormat decimalFormat = new DecimalFormat("00");
        int i = (int) (this.timeElapsed / 3600000);
        int i2 = (int) (this.timeElapsed % 3600000);
        int i3 = i2 / 60000;
        int i4 = i2 % 60000;
        int i5 = i4 / 1000;
        int i6 = i4 % 1000;
        int i7 = this.mPreciseClock ? (((int) this.timeElapsed) % 1000) / 100 : 0;
        String str = "";
        if (i > 0) {
            str = "" + decimalFormat.format(Math.abs(i)) + ":";
        }
        String str2 = (str + decimalFormat.format(Math.abs(i3)) + ":") + decimalFormat.format(Math.abs(i5));
        if (this.mPreciseClock) {
            str2 = str2 + ":" + i7;
        }
        setText(str2);
    }

    private void updateRunning() {
        boolean z = this.mVisible && this.mStarted;
        if (z != this.mRunning) {
            if (z) {
                updateText(SystemClock.elapsedRealtime());
                dispatchChronometerTick();
                if (this.mPreciseClock) {
                    Handler handler = this.mHandler;
                    handler.sendMessageDelayed(Message.obtain(handler, 2), 100L);
                } else {
                    Handler handler2 = this.mHandler;
                    handler2.sendMessageDelayed(Message.obtain(handler2, 2), 1000L);
                }
            } else {
                this.mHandler.removeMessages(2);
            }
            this.mRunning = z;
        }
    }

    void dispatchChronometerTick() {
        OnChronometerTickListener onChronometerTickListener = this.mOnChronometerTickListener;
        if (onChronometerTickListener != null) {
            onChronometerTickListener.onChronometerTick(this);
        }
    }

    public long getTimeElapsed() {
        return this.timeElapsed;
    }
}
