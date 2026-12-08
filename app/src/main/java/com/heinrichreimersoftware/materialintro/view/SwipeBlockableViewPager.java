package com.heinrichreimersoftware.materialintro.view;

import android.content.Context;
import android.util.AttributeSet;
import android.view.MotionEvent;
import androidx.viewpager.widget.ViewPager;

/* loaded from: classes.dex */
public class SwipeBlockableViewPager extends ViewPager {
    private static final int SWIPE_DIRECTION_LEFT = 1;
    private static final int SWIPE_DIRECTION_NONE = 0;
    private static final int SWIPE_DIRECTION_RIGHT = -1;
    private static final int SWIPE_THRESHOLD = 0;
    private float initialX;
    private boolean locked;
    private boolean swipeLeftEnabled;
    private boolean swipeRightEnabled;

    public SwipeBlockableViewPager(Context context) {
        super(context);
        this.swipeRightEnabled = true;
        this.swipeLeftEnabled = true;
        this.locked = false;
    }

    public SwipeBlockableViewPager(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        this.swipeRightEnabled = true;
        this.swipeLeftEnabled = true;
        this.locked = false;
    }

    public void setSwipeRightEnabled(boolean z) {
        this.swipeRightEnabled = z;
    }

    public void setSwipeLeftEnabled(boolean z) {
        this.swipeLeftEnabled = z;
    }

    @Override // androidx.viewpager.widget.ViewPager, android.view.View
    public boolean onTouchEvent(MotionEvent motionEvent) {
        return handleTouchEvent(motionEvent) && super.onTouchEvent(motionEvent);
    }

    @Override // androidx.viewpager.widget.ViewPager, android.view.ViewGroup
    public boolean onInterceptTouchEvent(MotionEvent motionEvent) {
        return handleTouchEvent(motionEvent) && super.onInterceptTouchEvent(motionEvent);
    }

    private boolean handleTouchEvent(MotionEvent motionEvent) {
        if (getSwipeDirection(motionEvent) == -1 && !this.swipeRightEnabled) {
            if (!this.locked) {
                this.locked = true;
                updatePosition();
            }
            return false;
        }
        if (getSwipeDirection(motionEvent) == 1 && !this.swipeLeftEnabled) {
            if (!this.locked) {
                this.locked = true;
                updatePosition();
            }
            return false;
        }
        this.locked = false;
        return true;
    }

    private void updatePosition() {
        int currentItem = getCurrentItem();
        scrollTo(getWidth() * currentItem, getScrollY());
        setCurrentItem(currentItem);
    }

    public int getSwipeDirection(MotionEvent motionEvent) {
        if (motionEvent.getAction() == 0) {
            this.initialX = motionEvent.getX();
            return 0;
        }
        if (motionEvent.getAction() == 2 || motionEvent.getAction() == 1) {
            float x = motionEvent.getX() - this.initialX;
            if (0.0f > Math.abs(x)) {
                return 0;
            }
            if (x > 0.0f) {
                return -1;
            }
            if (x < 0.0f) {
                return 1;
            }
        }
        return 0;
    }
}
