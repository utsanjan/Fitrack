package com.heinrichreimersoftware.materialintro.app;

import android.R;
import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ArgbEvaluator;
import android.animation.ValueAnimator;
import android.app.ActivityManager;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.content.res.Resources;
import android.content.res.TypedArray;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.AnimationUtils;
import android.view.animation.Interpolator;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextSwitcher;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.ColorUtils;
import androidx.core.graphics.drawable.DrawableCompat;
import androidx.core.util.Pair;
import androidx.core.view.ViewCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.LifecycleOwner;
import androidx.viewpager.widget.ViewPager;
import com.heinrichreimersoftware.materialintro.slide.ButtonCtaSlide;
import com.heinrichreimersoftware.materialintro.slide.Slide;
import com.heinrichreimersoftware.materialintro.slide.SlideAdapter;
import com.heinrichreimersoftware.materialintro.util.AnimUtils;
import com.heinrichreimersoftware.materialintro.util.CheatSheet;
import com.heinrichreimersoftware.materialintro.view.FadeableViewPager;
import com.heinrichreimersoftware.materialintro.view.InkPageIndicator;
import com.heinrichreimersoftware.materialintro.view.parallax.Parallaxable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;

/* loaded from: classes.dex */
public class IntroActivity extends AppCompatActivity {
    public static final Interpolator ACCELERATE_DECELERATE_INTERPOLATOR = new AccelerateDecelerateInterpolator();
    public static final int BUTTON_BACK_FUNCTION_BACK = 1;
    public static final int BUTTON_BACK_FUNCTION_SKIP = 2;
    public static final int BUTTON_CTA_TINT_MODE_BACKGROUND = 1;
    public static final int BUTTON_CTA_TINT_MODE_TEXT = 2;
    public static final int BUTTON_NEXT_FUNCTION_NEXT = 1;
    public static final int BUTTON_NEXT_FUNCTION_NEXT_FINISH = 2;
    public static final int DEFAULT_AUTOPLAY_DELAY = 1500;
    public static final int DEFAULT_AUTOPLAY_REPEAT_COUNT = -1;
    public static final int INFINITE = -1;
    private static final String KEY_BUTTON_CTA_VISIBLE = "com.heinrichreimersoftware.materialintro.app.IntroActivity.KEY_BUTTON_CTA_VISIBLE";
    private static final String KEY_CURRENT_ITEM = "com.heinrichreimersoftware.materialintro.app.IntroActivity.KEY_CURRENT_ITEM";
    private static final String KEY_FULLSCREEN = "com.heinrichreimersoftware.materialintro.app.IntroActivity.KEY_FULLSCREEN";
    private SlideAdapter adapter;
    private int autoplayCounter;
    private long autoplayDelay;
    private ImageButton buttonBack;
    private TextSwitcher buttonCta;
    private ImageButton buttonNext;
    private LinearLayout frame;
    private long pageScrollDuration;
    private Interpolator pageScrollInterpolator;
    private FadeableViewPager pager;
    private InkPageIndicator pagerIndicator;
    private final ArgbEvaluator evaluator = new ArgbEvaluator();
    private IntroPageChangeListener listener = new IntroPageChangeListener();
    private int position = 0;
    private float positionOffset = 0.0f;
    private boolean fullscreen = false;
    private boolean buttonCtaVisible = false;
    private int buttonNextFunction = 2;
    private int buttonBackFunction = 2;
    private int buttonCtaTintMode = 1;
    private NavigationPolicy navigationPolicy = null;
    private List<OnNavigationBlockedListener> navigationBlockedListeners = new ArrayList();
    private CharSequence buttonCtaLabel = null;
    private int buttonCtaLabelRes = 0;
    private View.OnClickListener buttonCtaClickListener = null;
    private Handler autoplayHandler = new Handler();
    private Runnable autoplayCallback = null;

    public Intent onSendActivityResult(int i) {
        return null;
    }

    @Override // androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, android.app.Activity
    protected void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        this.pageScrollInterpolator = AnimationUtils.loadInterpolator(this, R.interpolator.accelerate_decelerate);
        this.pageScrollDuration = getResources().getInteger(R.integer.config_shortAnimTime);
        if (bundle != null) {
            if (bundle.containsKey(KEY_CURRENT_ITEM)) {
                this.position = bundle.getInt(KEY_CURRENT_ITEM, this.position);
            }
            if (bundle.containsKey(KEY_FULLSCREEN)) {
                this.fullscreen = bundle.getBoolean(KEY_FULLSCREEN, this.fullscreen);
            }
            if (bundle.containsKey(KEY_BUTTON_CTA_VISIBLE)) {
                this.buttonCtaVisible = bundle.getBoolean(KEY_BUTTON_CTA_VISIBLE, this.buttonCtaVisible);
            }
        }
        if (this.fullscreen) {
            if (Build.VERSION.SDK_INT >= 16) {
                setSystemUiFlags(1280, true);
                updateFullscreen();
            } else {
                getWindow().setFlags(1024, 1024);
            }
        }
        getWindow().setSoftInputMode(16);
        setContentView(com.easyfitness.R.layout.activity_intro);
        findViews();
    }

    @Override // androidx.appcompat.app.AppCompatActivity, android.app.Activity
    protected void onPostCreate(Bundle bundle) {
        super.onPostCreate(bundle);
        updateTaskDescription();
        updateButtonNextDrawable();
        updateButtonBackDrawable();
        updateScrollPositions();
        this.frame.addOnLayoutChangeListener(new View.OnLayoutChangeListener() { // from class: com.heinrichreimersoftware.materialintro.app.IntroActivity.1
            @Override // android.view.View.OnLayoutChangeListener
            public void onLayoutChange(View view, int i, int i2, int i3, int i4, int i5, int i6, int i7, int i8) {
                IntroActivity.this.updateScrollPositions();
                view.removeOnLayoutChangeListener(this);
            }
        });
    }

    @Override // androidx.fragment.app.FragmentActivity, android.app.Activity
    protected void onResume() {
        super.onResume();
        updateFullscreen();
    }

    @Override // android.app.Activity
    public void onUserInteraction() {
        if (isAutoplaying()) {
            cancelAutoplay();
        }
    }

    @Override // androidx.fragment.app.FragmentActivity, android.app.Activity, androidx.core.app.ActivityCompat.OnRequestPermissionsResultCallback
    public void onRequestPermissionsResult(int i, String[] strArr, int[] iArr) {
        super.onRequestPermissionsResult(i, strArr, iArr);
        updateButtonCta();
    }

    @Override // androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, android.app.Activity
    protected void onSaveInstanceState(Bundle bundle) {
        super.onSaveInstanceState(bundle);
        bundle.putInt(KEY_CURRENT_ITEM, this.pager.getCurrentItem());
        bundle.putBoolean(KEY_FULLSCREEN, this.fullscreen);
        bundle.putBoolean(KEY_BUTTON_CTA_VISIBLE, this.buttonCtaVisible);
    }

    @Override // androidx.activity.ComponentActivity, android.app.Activity
    public void onBackPressed() {
        if (this.position > 0) {
            previousSlide();
            return;
        }
        Intent onSendActivityResult = onSendActivityResult(0);
        if (onSendActivityResult != null) {
            setResult(0, onSendActivityResult);
        } else {
            setResult(0);
        }
        super.onBackPressed();
    }

    @Override // androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    protected void onDestroy() {
        if (isAutoplaying()) {
            cancelAutoplay();
        }
        super.onDestroy();
    }

    private void setSystemUiFlags(int i, boolean z) {
        int systemUiVisibility = getWindow().getDecorView().getSystemUiVisibility();
        getWindow().getDecorView().setSystemUiVisibility(z ? i | systemUiVisibility : (~i) & systemUiVisibility);
    }

    private void setFullscreenFlags(boolean z) {
        setSystemUiFlags(Build.VERSION.SDK_INT >= 19 ? 4100 : 4, z);
    }

    private void findViews() {
        this.frame = (LinearLayout) findViewById(com.easyfitness.R.id.mi_frame);
        this.pager = (FadeableViewPager) findViewById(com.easyfitness.R.id.mi_pager);
        this.pagerIndicator = (InkPageIndicator) findViewById(com.easyfitness.R.id.mi_pager_indicator);
        this.buttonNext = (ImageButton) findViewById(com.easyfitness.R.id.mi_button_next);
        this.buttonBack = (ImageButton) findViewById(com.easyfitness.R.id.mi_button_skip);
        TextSwitcher textSwitcher = (TextSwitcher) findViewById(com.easyfitness.R.id.mi_button_cta);
        this.buttonCta = textSwitcher;
        if (textSwitcher != null) {
            textSwitcher.setInAnimation(this, com.easyfitness.R.anim.fade_in);
            this.buttonCta.setOutAnimation(this, com.easyfitness.R.anim.fade_out);
        }
        SlideAdapter slideAdapter = new SlideAdapter(getSupportFragmentManager());
        this.adapter = slideAdapter;
        this.pager.setAdapter(slideAdapter);
        this.pager.addOnPageChangeListener(this.listener);
        this.pager.setCurrentItem(this.position, false);
        this.pagerIndicator.setViewPager(this.pager);
        this.buttonNext.setOnClickListener(new View.OnClickListener() { // from class: com.heinrichreimersoftware.materialintro.app.IntroActivity.2
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                IntroActivity.this.nextSlide();
            }
        });
        this.buttonBack.setOnClickListener(new View.OnClickListener() { // from class: com.heinrichreimersoftware.materialintro.app.IntroActivity.3
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                IntroActivity.this.performButtonBackPress();
            }
        });
        CheatSheet.setup(this.buttonNext);
        CheatSheet.setup(this.buttonBack);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void smoothScrollPagerTo(final int i) {
        if (this.pager.isFakeDragging()) {
            return;
        }
        ValueAnimator ofFloat = ValueAnimator.ofFloat(this.pager.getCurrentItem(), i);
        ofFloat.addListener(new AnimatorListenerAdapter() { // from class: com.heinrichreimersoftware.materialintro.app.IntroActivity.4
            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationEnd(Animator animator) {
                if (IntroActivity.this.pager.isFakeDragging()) {
                    IntroActivity.this.pager.endFakeDrag();
                }
                IntroActivity.this.pager.setCurrentItem(i);
            }

            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationCancel(Animator animator) {
                if (IntroActivity.this.pager.isFakeDragging()) {
                    IntroActivity.this.pager.endFakeDrag();
                }
            }
        });
        ofFloat.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.heinrichreimersoftware.materialintro.app.IntroActivity.5
            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
            public void onAnimationUpdate(ValueAnimator valueAnimator) {
                fakeDragToPosition(((Float) valueAnimator.getAnimatedValue()).floatValue());
            }

            /* Restored from upstream material-intro (jadx mangled the beginFakeDrag() guard). */
            private boolean fakeDragToPosition(float f) {
                float scrollX = IntroActivity.this.pager.getScrollX();
                int width = IntroActivity.this.pager.getWidth();
                int currentItem = IntroActivity.this.pager.getCurrentItem();
                if (f > currentItem && Math.floor(f) != currentItem && f % 1.0f != 0.0f) {
                    IntroActivity.this.pager.setCurrentItem((int) Math.floor(f), false);
                } else if (f < currentItem && Math.ceil(f) != currentItem && f % 1.0f != 0.0f) {
                    IntroActivity.this.pager.setCurrentItem((int) Math.ceil(f), false);
                }
                if (!IntroActivity.this.pager.isFakeDragging() && !IntroActivity.this.pager.beginFakeDrag()) {
                    return false;
                }
                IntroActivity.this.pager.fakeDragBy(scrollX - (width * f));
                return true;
            }
        });
        int abs = Math.abs(i - this.pager.getCurrentItem());
        ofFloat.setInterpolator(this.pageScrollInterpolator);
        ofFloat.setDuration(calculateScrollDuration(abs));
        ofFloat.start();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public long calculateScrollDuration(int i) {
        double d = i;
        return Math.round((this.pageScrollDuration * (d + Math.sqrt(d))) / 2.0d);
    }

    public void nextSlide() {
        int currentItem = this.pager.getCurrentItem();
        if (currentItem > this.adapter.getCount() - 1) {
            finishIfNeeded();
        }
        if (canGoForward(currentItem, true)) {
            smoothScrollPagerTo(currentItem + 1);
        } else {
            AnimUtils.applyShakeAnimation(this, this.buttonNext);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public int nextSlideAuto() {
        int currentItem = this.pager.getCurrentItem();
        int count = getCount();
        if (count == 1) {
            return 0;
        }
        if (this.pager.getCurrentItem() >= count - 1) {
            while (currentItem >= 0 && canGoBackward(currentItem, true)) {
                currentItem--;
            }
            int i = this.autoplayCounter;
            if (i > 0) {
                this.autoplayCounter = i - 1;
            }
        } else if (canGoForward(currentItem, true)) {
            currentItem++;
        }
        int abs = Math.abs(currentItem - this.pager.getCurrentItem());
        if (currentItem == this.pager.getCurrentItem()) {
            return 0;
        }
        smoothScrollPagerTo(currentItem);
        if (this.autoplayCounter == 0) {
            return 0;
        }
        return abs;
    }

    public void previousSlide() {
        int currentItem = this.pager.getCurrentItem();
        if (currentItem <= 0) {
            return;
        }
        if (canGoBackward(currentItem, true)) {
            smoothScrollPagerTo(currentItem - 1);
        } else {
            AnimUtils.applyShakeAnimation(this, this.buttonBack);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void performButtonBackPress() {
        int i = this.buttonBackFunction;
        if (i != 2) {
            if (i == 1) {
                previousSlide();
            }
        } else {
            int count = getCount();
            int currentItem = this.pager.getCurrentItem();
            while (currentItem < count && canGoForward(currentItem, true)) {
                currentItem++;
            }
            smoothScrollPagerTo(currentItem);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean canGoForward(int i, boolean z) {
        boolean z2 = false;
        if (i >= getCount()) {
            return false;
        }
        if (this.buttonNextFunction == 1 && i >= getCount() - 1) {
            return false;
        }
        NavigationPolicy navigationPolicy = this.navigationPolicy;
        if ((navigationPolicy == null || navigationPolicy.canGoForward(i)) && getSlide(i).canGoForward()) {
            z2 = true;
        }
        if (!z2 && z) {
            Iterator<OnNavigationBlockedListener> it = this.navigationBlockedListeners.iterator();
            while (it.hasNext()) {
                it.next().onNavigationBlocked(i, 1);
            }
        }
        return z2;
    }

    private boolean canGoBackward(int i, boolean z) {
        boolean z2 = false;
        if (i <= 0) {
            return false;
        }
        NavigationPolicy navigationPolicy = this.navigationPolicy;
        if ((navigationPolicy == null || navigationPolicy.canGoBackward(i)) && getSlide(i).canGoBackward()) {
            z2 = true;
        }
        if (!z2 && z) {
            Iterator<OnNavigationBlockedListener> it = this.navigationBlockedListeners.iterator();
            while (it.hasNext()) {
                it.next().onNavigationBlocked(i, -1);
            }
        }
        return z2;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean finishIfNeeded() {
        if (this.positionOffset != 0.0f || this.position != this.adapter.getCount()) {
            return false;
        }
        Intent onSendActivityResult = onSendActivityResult(-1);
        if (onSendActivityResult != null) {
            setResult(-1, onSendActivityResult);
        } else {
            setResult(-1);
        }
        finish();
        overridePendingTransition(0, 0);
        return true;
    }

    private Pair<CharSequence, ? extends View.OnClickListener> getButtonCta(int i) {
        if (i < getCount() && (getSlide(i) instanceof ButtonCtaSlide)) {
            ButtonCtaSlide buttonCtaSlide = (ButtonCtaSlide) getSlide(i);
            if (buttonCtaSlide.getButtonCtaClickListener() != null && (buttonCtaSlide.getButtonCtaLabel() != null || buttonCtaSlide.getButtonCtaLabelRes() != 0)) {
                if (buttonCtaSlide.getButtonCtaLabel() != null) {
                    return Pair.create(buttonCtaSlide.getButtonCtaLabel(), buttonCtaSlide.getButtonCtaClickListener());
                }
                return Pair.create(getString(buttonCtaSlide.getButtonCtaLabelRes()), buttonCtaSlide.getButtonCtaClickListener());
            }
        }
        if (!this.buttonCtaVisible) {
            return null;
        }
        int i2 = this.buttonCtaLabelRes;
        if (i2 != 0) {
            return Pair.create(getString(i2), new ButtonCtaClickListener());
        }
        if (!TextUtils.isEmpty(this.buttonCtaLabel)) {
            return Pair.create(this.buttonCtaLabel, new ButtonCtaClickListener());
        }
        return Pair.create(getString(com.easyfitness.R.string.mi_label_button_cta), new ButtonCtaClickListener());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateTaskDescription() {
        int color;
        if (Build.VERSION.SDK_INT >= 21) {
            String charSequence = getTitle().toString();
            Drawable loadIcon = getApplicationInfo().loadIcon(getPackageManager());
            Bitmap bitmap = loadIcon instanceof BitmapDrawable ? ((BitmapDrawable) loadIcon).getBitmap() : null;
            if (this.position < getCount()) {
                try {
                    color = ContextCompat.getColor(this, getBackgroundDark(this.position));
                } catch (Resources.NotFoundException unused) {
                    color = ContextCompat.getColor(this, getBackground(this.position));
                }
            } else {
                TypedArray obtainStyledAttributes = obtainStyledAttributes(new TypedValue().data, new int[]{com.easyfitness.R.attr.colorPrimary});
                int color2 = obtainStyledAttributes.getColor(0, 0);
                obtainStyledAttributes.recycle();
                color = color2;
            }
            setTaskDescription(new ActivityManager.TaskDescription(charSequence, bitmap, ColorUtils.setAlphaComponent(color, 255)));
        }
    }

    private void updateBackground() {
        int alphaComponent;
        int alphaComponent2;
        int color;
        int color2;
        int color3;
        if (this.position == getCount()) {
            alphaComponent = 0;
            alphaComponent2 = 0;
            color = 0;
            color2 = 0;
        } else {
            int color4 = ContextCompat.getColor(this, getBackground(this.position));
            int color5 = ContextCompat.getColor(this, getBackground(Math.min(this.position + 1, getCount() - 1)));
            alphaComponent = ColorUtils.setAlphaComponent(color4, 255);
            alphaComponent2 = ColorUtils.setAlphaComponent(color5, 255);
            try {
                color = ContextCompat.getColor(this, getBackgroundDark(this.position));
            } catch (Resources.NotFoundException unused) {
                color = ContextCompat.getColor(this, com.easyfitness.R.color.mi_status_bar_background);
            }
            try {
                color2 = ContextCompat.getColor(this, getBackgroundDark(Math.min(this.position + 1, getCount() - 1)));
            } catch (Resources.NotFoundException unused2) {
                color2 = ContextCompat.getColor(this, com.easyfitness.R.color.mi_status_bar_background);
            }
        }
        if (this.position + this.positionOffset >= this.adapter.getCount() - 1) {
            alphaComponent2 = ColorUtils.setAlphaComponent(alphaComponent, 0);
            color2 = ColorUtils.setAlphaComponent(color, 0);
        }
        int intValue = ((Integer) this.evaluator.evaluate(this.positionOffset, Integer.valueOf(alphaComponent), Integer.valueOf(alphaComponent2))).intValue();
        int intValue2 = ((Integer) this.evaluator.evaluate(this.positionOffset, Integer.valueOf(color), Integer.valueOf(color2))).intValue();
        this.frame.setBackgroundColor(intValue);
        float[] fArr = new float[3];
        Color.colorToHSV(intValue2, fArr);
        fArr[2] = (float) (fArr[2] * 0.95d);
        int HSVToColor = Color.HSVToColor(fArr);
        this.pagerIndicator.setPageIndicatorColor(HSVToColor);
        ViewCompat.setBackgroundTintList(this.buttonNext, ColorStateList.valueOf(HSVToColor));
        ViewCompat.setBackgroundTintList(this.buttonBack, ColorStateList.valueOf(HSVToColor));
        int color6 = this.buttonCtaTintMode == 2 ? ContextCompat.getColor(this, R.color.white) : HSVToColor;
        ViewCompat.setBackgroundTintList(this.buttonCta.getChildAt(0), ColorStateList.valueOf(color6));
        ViewCompat.setBackgroundTintList(this.buttonCta.getChildAt(1), ColorStateList.valueOf(color6));
        if (ColorUtils.calculateLuminance(intValue2) > 0.4d) {
            color3 = ContextCompat.getColor(this, com.easyfitness.R.color.mi_icon_color_light);
        } else {
            color3 = ContextCompat.getColor(this, com.easyfitness.R.color.mi_icon_color_dark);
        }
        // Dots sit on the slide itself, so their contrast follows the slide background
        // (the darker accent colour is only behind the round buttons).
        if (ColorUtils.calculateLuminance(ColorUtils.setAlphaComponent(intValue, 255)) > 0.4d) {
            this.pagerIndicator.setCurrentPageIndicatorColor(HSVToColor);
            this.pagerIndicator.setPageIndicatorColor(ColorUtils.setAlphaComponent(HSVToColor, 0x59));
        } else {
            this.pagerIndicator.setCurrentPageIndicatorColor(Color.WHITE);
            this.pagerIndicator.setPageIndicatorColor(ColorUtils.setAlphaComponent(Color.WHITE, 0x59));
        }
        DrawableCompat.setTint(this.buttonNext.getDrawable(), color3);
        DrawableCompat.setTint(this.buttonBack.getDrawable(), color3);
        if (this.buttonCtaTintMode != 2) {
            HSVToColor = color3;
        }
        ((Button) this.buttonCta.getChildAt(0)).setTextColor(HSVToColor);
        ((Button) this.buttonCta.getChildAt(1)).setTextColor(HSVToColor);
        if (Build.VERSION.SDK_INT >= 21) {
            getWindow().setStatusBarColor(intValue); // same colour as the slide (transparent anyway on Android 15+)
            if (this.position == this.adapter.getCount()) {
                getWindow().setNavigationBarColor(0);
            } else if (this.position + this.positionOffset >= this.adapter.getCount() - 1) {
                TypedArray obtainStyledAttributes = obtainStyledAttributes(new TypedValue().data, new int[]{R.attr.navigationBarColor});
                int color7 = obtainStyledAttributes.getColor(0, ViewCompat.MEASURED_STATE_MASK);
                obtainStyledAttributes.recycle();
                getWindow().setNavigationBarColor(((Integer) this.evaluator.evaluate(this.positionOffset, Integer.valueOf(color7), 0)).intValue());
            }
            if (Build.VERSION.SDK_INT >= 23) {
                boolean lightSlide = ColorUtils.calculateLuminance(ColorUtils.setAlphaComponent(intValue, 255)) > 0.4d;
                androidx.core.view.WindowInsetsControllerCompat bars = androidx.core.view.WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
                bars.setAppearanceLightStatusBars(lightSlide);
                bars.setAppearanceLightNavigationBars(lightSlide);
            }
        }
    }

    private void updateButtonCta() {
        float f = this.position + this.positionOffset;
        float dimensionPixelSize = getResources().getDimensionPixelSize(com.easyfitness.R.dimen.mi_y_offset);
        if (f < this.adapter.getCount()) {
            Pair<CharSequence, ? extends View.OnClickListener> buttonCta = getButtonCta(this.position);
            Pair<CharSequence, ? extends View.OnClickListener> buttonCta2 = this.positionOffset == 0.0f ? null : getButtonCta(this.position + 1);
            if (buttonCta == null) {
                if (buttonCta2 == null) {
                    this.buttonCta.setVisibility(8);
                } else {
                    this.buttonCta.setVisibility(0);
                    if (!((Button) this.buttonCta.getCurrentView()).getText().equals(buttonCta2.first)) {
                        this.buttonCta.setText(buttonCta2.first);
                    }
                    this.buttonCta.getChildAt(0).setOnClickListener((View.OnClickListener) buttonCta2.second);
                    this.buttonCta.getChildAt(1).setOnClickListener((View.OnClickListener) buttonCta2.second);
                    this.buttonCta.setAlpha(this.positionOffset);
                    this.buttonCta.setScaleX(this.positionOffset);
                    this.buttonCta.setScaleY(this.positionOffset);
                    ViewGroup.LayoutParams layoutParams = this.buttonCta.getLayoutParams();
                    layoutParams.height = Math.round(getResources().getDimensionPixelSize(com.easyfitness.R.dimen.mi_button_cta_height) * ACCELERATE_DECELERATE_INTERPOLATOR.getInterpolation(this.positionOffset));
                    this.buttonCta.setLayoutParams(layoutParams);
                }
            } else if (buttonCta2 == null) {
                this.buttonCta.setVisibility(0);
                if (!((Button) this.buttonCta.getCurrentView()).getText().equals(buttonCta.first)) {
                    this.buttonCta.setText(buttonCta.first);
                }
                this.buttonCta.getChildAt(0).setOnClickListener((View.OnClickListener) buttonCta.second);
                this.buttonCta.getChildAt(1).setOnClickListener((View.OnClickListener) buttonCta.second);
                this.buttonCta.setAlpha(1.0f - this.positionOffset);
                this.buttonCta.setScaleX(1.0f - this.positionOffset);
                this.buttonCta.setScaleY(1.0f - this.positionOffset);
                ViewGroup.LayoutParams layoutParams2 = this.buttonCta.getLayoutParams();
                layoutParams2.height = Math.round(getResources().getDimensionPixelSize(com.easyfitness.R.dimen.mi_button_cta_height) * ACCELERATE_DECELERATE_INTERPOLATOR.getInterpolation(1.0f - this.positionOffset));
                this.buttonCta.setLayoutParams(layoutParams2);
            } else {
                this.buttonCta.setVisibility(0);
                ViewGroup.LayoutParams layoutParams3 = this.buttonCta.getLayoutParams();
                layoutParams3.height = getResources().getDimensionPixelSize(com.easyfitness.R.dimen.mi_button_cta_height);
                this.buttonCta.setLayoutParams(layoutParams3);
                if (this.positionOffset >= 0.5f) {
                    if (!((Button) this.buttonCta.getCurrentView()).getText().equals(buttonCta2.first)) {
                        this.buttonCta.setText(buttonCta2.first);
                    }
                    this.buttonCta.getChildAt(0).setOnClickListener((View.OnClickListener) buttonCta2.second);
                    this.buttonCta.getChildAt(1).setOnClickListener((View.OnClickListener) buttonCta2.second);
                } else {
                    if (!((Button) this.buttonCta.getCurrentView()).getText().equals(buttonCta.first)) {
                        this.buttonCta.setText(buttonCta.first);
                    }
                    this.buttonCta.getChildAt(0).setOnClickListener((View.OnClickListener) buttonCta.second);
                    this.buttonCta.getChildAt(1).setOnClickListener((View.OnClickListener) buttonCta.second);
                }
            }
        }
        if (f < this.adapter.getCount() - 1) {
            this.buttonCta.setTranslationY(0.0f);
        } else {
            this.buttonCta.setTranslationY(this.positionOffset * dimensionPixelSize);
        }
    }

    private void updateButtonBackPosition() {
        float f = this.position + this.positionOffset;
        float dimensionPixelSize = getResources().getDimensionPixelSize(com.easyfitness.R.dimen.mi_y_offset);
        if (f < 1.0f && this.buttonBackFunction == 1) {
            this.buttonBack.setTranslationY((1.0f - this.positionOffset) * dimensionPixelSize);
            return;
        }
        if (f < this.adapter.getCount() - 2) {
            this.buttonBack.setTranslationY(0.0f);
            this.buttonBack.setTranslationX(0.0f);
            return;
        }
        boolean z = false;
        if (f < this.adapter.getCount() - 1) {
            if (this.buttonBackFunction == 2) {
                if (Build.VERSION.SDK_INT >= 17 && getResources().getConfiguration().getLayoutDirection() == 1) {
                    z = true;
                }
                this.buttonBack.setTranslationX(this.positionOffset * (z ? 1 : -1) * this.pager.getWidth());
                return;
            }
            this.buttonBack.setTranslationX(0.0f);
            return;
        }
        if (this.buttonBackFunction == 2) {
            if (Build.VERSION.SDK_INT >= 17 && getResources().getConfiguration().getLayoutDirection() == 1) {
                z = true;
            }
            this.buttonBack.setTranslationX((z ? 1 : -1) * this.pager.getWidth());
            return;
        }
        this.buttonBack.setTranslationY(this.positionOffset * dimensionPixelSize);
    }

    private void updateButtonNextPosition() {
        float f = this.position + this.positionOffset;
        float dimensionPixelSize = getResources().getDimensionPixelSize(com.easyfitness.R.dimen.mi_y_offset);
        if (f < this.adapter.getCount() - 2) {
            this.buttonNext.setTranslationY(0.0f);
            return;
        }
        if (f < this.adapter.getCount() - 1) {
            if (this.buttonNextFunction == 2) {
                this.buttonNext.setTranslationY(0.0f);
                return;
            } else {
                this.buttonNext.setTranslationY(this.positionOffset * dimensionPixelSize);
                return;
            }
        }
        if (f >= this.adapter.getCount() - 1) {
            if (this.buttonNextFunction == 2) {
                this.buttonNext.setTranslationY(this.positionOffset * dimensionPixelSize);
            } else {
                this.buttonNext.setTranslationY(-dimensionPixelSize);
            }
        }
    }

    private void updatePagerIndicatorPosition() {
        float f = this.position + this.positionOffset;
        float dimensionPixelSize = getResources().getDimensionPixelSize(com.easyfitness.R.dimen.mi_y_offset);
        if (f < this.adapter.getCount() - 1) {
            this.pagerIndicator.setTranslationY(0.0f);
        } else {
            this.pagerIndicator.setTranslationY(this.positionOffset * dimensionPixelSize);
        }
    }

    private void updateParallax() {
        if (this.position == getCount()) {
            return;
        }
        LifecycleOwner fragment = getSlide(this.position).getFragment();
        LifecycleOwner fragment2 = this.position < getCount() + (-1) ? getSlide(this.position + 1).getFragment() : null;
        if (fragment instanceof Parallaxable) {
            ((Parallaxable) fragment).setOffset(this.positionOffset);
        }
        if (fragment2 instanceof Parallaxable) {
            ((Parallaxable) fragment2).setOffset(this.positionOffset - 1.0f);
        }
    }

    private void updateFullscreen() {
        if (Build.VERSION.SDK_INT >= 16) {
            if (this.adapter != null && this.position + this.positionOffset > this.adapter.getCount() - 1) {
                setFullscreenFlags(false);
            } else {
                setFullscreenFlags(this.fullscreen);
            }
        }
    }

    private void updateBackgroundFade() {
        if (this.position + this.positionOffset < this.adapter.getCount() - 1) {
            this.frame.setAlpha(1.0f);
        } else {
            this.frame.setAlpha(1.0f - (this.positionOffset * 0.5f));
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateScrollPositions() {
        updateBackground();
        updateButtonCta();
        updateButtonBackPosition();
        updateButtonNextPosition();
        updatePagerIndicatorPosition();
        updateParallax();
        updateFullscreen();
        updateBackgroundFade();
    }

    /* Restored from upstream material-intro 1.5.8 (jadx could not decompile this method). */
    public void updateButtonNextDrawable() {
        float realPosition = this.position + this.positionOffset;
        float offset = 0.0f;
        if (this.buttonNextFunction == BUTTON_NEXT_FUNCTION_NEXT_FINISH) {
            if (realPosition >= this.adapter.getCount() - 1) {
                offset = 1.0f;
            } else if (realPosition >= this.adapter.getCount() - 2) {
                offset = this.positionOffset;
            }
        }
        if (offset <= 0.0f) {
            this.buttonNext.setImageResource(com.easyfitness.R.drawable.ic_next);
            this.buttonNext.getDrawable().setAlpha(255);
        } else {
            this.buttonNext.setImageResource(com.easyfitness.R.drawable.ic_next_finish);
            if (this.buttonNext.getDrawable() != null && (this.buttonNext.getDrawable() instanceof android.graphics.drawable.LayerDrawable)) {
                android.graphics.drawable.LayerDrawable drawable = (android.graphics.drawable.LayerDrawable) this.buttonNext.getDrawable();
                drawable.getDrawable(0).setAlpha((int) ((1.0f - offset) * 255.0f));
                drawable.getDrawable(1).setAlpha((int) (offset * 255.0f));
            } else {
                this.buttonNext.setImageResource(offset > 0.0f ? com.easyfitness.R.drawable.ic_finish : com.easyfitness.R.drawable.ic_next);
            }
        }
    }

    private void updateButtonBackDrawable() {
        if (this.buttonBackFunction == 2) {
            this.buttonBack.setImageResource(com.easyfitness.R.drawable.ic_skip);
        } else {
            this.buttonBack.setImageResource(com.easyfitness.R.drawable.ic_previous);
        }
    }

    public void autoplay(long j, int i) {
        this.autoplayCounter = i;
        this.autoplayDelay = j;
        Runnable runnable = new Runnable() { // from class: com.heinrichreimersoftware.materialintro.app.IntroActivity.6
            @Override // java.lang.Runnable
            public void run() {
                if (IntroActivity.this.autoplayCounter != 0) {
                    int nextSlideAuto = IntroActivity.this.nextSlideAuto();
                    if (nextSlideAuto != 0) {
                        IntroActivity.this.autoplayHandler.postDelayed(IntroActivity.this.autoplayCallback, IntroActivity.this.autoplayDelay + IntroActivity.this.calculateScrollDuration(nextSlideAuto));
                        return;
                    }
                    return;
                }
                IntroActivity.this.cancelAutoplay();
            }
        };
        this.autoplayCallback = runnable;
        this.autoplayHandler.postDelayed(runnable, this.autoplayDelay);
    }

    public void autoplay(long j) {
        autoplay(j, -1);
    }

    public void autoplay(int i) {
        autoplay(1500L, i);
    }

    public void autoplay() {
        autoplay(1500L, -1);
    }

    public void cancelAutoplay() {
        this.autoplayHandler.removeCallbacks(this.autoplayCallback);
        this.autoplayCallback = null;
        this.autoplayCounter = 0;
        this.autoplayDelay = 0L;
    }

    public boolean isAutoplaying() {
        return this.autoplayCallback != null;
    }

    public long getPageScrollDuration() {
        return this.pageScrollDuration;
    }

    public void setPageScrollDuration(long j) {
        this.pageScrollDuration = j;
    }

    public Interpolator getPageScrollInterpolator() {
        return this.pageScrollInterpolator;
    }

    public void setPageScrollInterpolator(Interpolator interpolator) {
        this.pageScrollInterpolator = interpolator;
    }

    public void setPageScrollInterpolator(int i) {
        this.pageScrollInterpolator = AnimationUtils.loadInterpolator(this, i);
    }

    public boolean isFullscreen() {
        return this.fullscreen;
    }

    public void setFullscreen(boolean z) {
        this.fullscreen = z;
    }

    public boolean isButtonCtaVisible() {
        return this.buttonCtaVisible;
    }

    public void setButtonCtaVisible(boolean z) {
        this.buttonCtaVisible = z;
        updateButtonCta();
    }

    public int getButtonCtaTintMode() {
        return this.buttonCtaTintMode;
    }

    public void setButtonCtaTintMode(int i) {
        this.buttonCtaTintMode = i;
    }

    public int getButtonBackFunction() {
        return this.buttonBackFunction;
    }

    public void setButtonBackFunction(int i) {
        this.buttonBackFunction = i;
        if (i == 1) {
            CheatSheet.setup(this.buttonBack, com.easyfitness.R.string.mi_content_description_back);
        } else if (i == 2) {
            CheatSheet.setup(this.buttonBack, com.easyfitness.R.string.mi_content_description_skip);
        }
        updateButtonBackDrawable();
        updateButtonBackPosition();
    }

    @Deprecated
    public boolean isSkipEnabled() {
        return this.buttonBackFunction == 2;
    }

    @Deprecated
    public void setSkipEnabled(boolean z) {
        setButtonBackFunction(z ? 2 : 1);
    }

    public int getButtonNextFunction() {
        return this.buttonNextFunction;
    }

    public void setButtonNextFunction(int i) {
        this.buttonNextFunction = i;
        if (i == 1) {
            CheatSheet.setup(this.buttonNext, com.easyfitness.R.string.mi_content_description_next);
        } else if (i == 2) {
            CheatSheet.setup(this.buttonNext, com.easyfitness.R.string.mi_content_description_next_finish);
        }
        updateButtonNextDrawable();
        updateButtonNextPosition();
    }

    @Deprecated
    public boolean isFinishEnabled() {
        return this.buttonNextFunction == 2;
    }

    @Deprecated
    public void setFinishEnabled(boolean z) {
        setButtonNextFunction(z ? 2 : 1);
    }

    public boolean isButtonBackVisible() {
        return this.buttonBack.getVisibility() == 0;
    }

    public void setButtonBackVisible(boolean z) {
        this.buttonBack.setVisibility(z ? 0 : 4);
    }

    public boolean isButtonNextVisible() {
        return this.buttonNext.getVisibility() == 0;
    }

    public void setButtonNextVisible(boolean z) {
        this.buttonNext.setVisibility(z ? 0 : 4);
    }

    public boolean isPagerIndicatorVisible() {
        return this.pagerIndicator.getVisibility() == 0;
    }

    public void setPagerIndicatorVisible(boolean z) {
        this.pagerIndicator.setVisibility(z ? 0 : 8);
    }

    @Deprecated
    public void setOnPageChangeListener(ViewPager.OnPageChangeListener onPageChangeListener) {
        this.pager.setOnPageChangeListener(onPageChangeListener);
        this.pager.addOnPageChangeListener(this.listener);
    }

    public void addOnPageChangeListener(ViewPager.OnPageChangeListener onPageChangeListener) {
        this.pager.addOnPageChangeListener(onPageChangeListener);
    }

    public void removeOnPageChangeListener(ViewPager.OnPageChangeListener onPageChangeListener) {
        if (onPageChangeListener != this.listener) {
            this.pager.removeOnPageChangeListener(onPageChangeListener);
        }
    }

    public View.OnClickListener getButtonCtaClickListener() {
        return this.buttonCtaClickListener;
    }

    public void setButtonCtaClickListener(View.OnClickListener onClickListener) {
        this.buttonCtaClickListener = onClickListener;
        updateButtonCta();
    }

    public CharSequence getButtonCtaLabel() {
        CharSequence charSequence = this.buttonCtaLabel;
        return charSequence != null ? charSequence : getString(this.buttonCtaLabelRes);
    }

    public void setButtonCtaLabel(int i) {
        this.buttonCtaLabelRes = i;
        this.buttonCtaLabel = null;
        updateButtonCta();
    }

    public void setButtonCtaLabel(CharSequence charSequence) {
        this.buttonCtaLabel = charSequence;
        this.buttonCtaLabelRes = 0;
        updateButtonCta();
    }

    public void setNavigationPolicy(NavigationPolicy navigationPolicy) {
        this.navigationPolicy = navigationPolicy;
    }

    public void addOnNavigationBlockedListener(OnNavigationBlockedListener onNavigationBlockedListener) {
        this.navigationBlockedListeners.add(onNavigationBlockedListener);
    }

    public void removeOnNavigationBlockedListener(OnNavigationBlockedListener onNavigationBlockedListener) {
        this.navigationBlockedListeners.remove(onNavigationBlockedListener);
    }

    public void clearOnNavigationBlockedListeners() {
        this.navigationBlockedListeners.clear();
    }

    public void lockSwipeIfNeeded() {
        if (this.position < getCount()) {
            this.pager.setSwipeLeftEnabled(canGoForward(this.position, false));
            this.pager.setSwipeRightEnabled(canGoBackward(this.position, false));
        }
    }

    public void addSlide(int i, Slide slide) {
        this.adapter.addSlide(i, slide);
        notifyDataSetChanged();
    }

    public boolean addSlide(Slide slide) {
        boolean addSlide = this.adapter.addSlide(slide);
        if (addSlide) {
            notifyDataSetChanged();
        }
        return addSlide;
    }

    public boolean addSlides(int i, Collection<? extends Slide> collection) {
        boolean addSlides = this.adapter.addSlides(i, collection);
        if (addSlides) {
            notifyDataSetChanged();
        }
        return addSlides;
    }

    public boolean addSlides(Collection<? extends Slide> collection) {
        boolean addSlides = this.adapter.addSlides(collection);
        if (addSlides) {
            notifyDataSetChanged();
        }
        return addSlides;
    }

    public boolean clearSlides() {
        if (!this.adapter.clearSlides()) {
            return false;
        }
        notifyDataSetChanged();
        return true;
    }

    public boolean containsSlide(Object obj) {
        return this.adapter.containsSlide(obj);
    }

    public boolean containsSlides(Collection<?> collection) {
        return this.adapter.containsSlides(collection);
    }

    public Slide getSlide(int i) {
        return this.adapter.getSlide(i);
    }

    public Fragment getItem(int i) {
        return this.adapter.getItem(i);
    }

    public int getBackground(int i) {
        return this.adapter.getBackground(i);
    }

    public int getBackgroundDark(int i) {
        return this.adapter.getBackgroundDark(i);
    }

    public List<Slide> getSlides() {
        return this.adapter.getSlides();
    }

    public int indexOfSlide(Object obj) {
        return this.adapter.indexOfSlide(obj);
    }

    public boolean isEmpty() {
        return this.adapter.isEmpty();
    }

    public int getCount() {
        SlideAdapter slideAdapter = this.adapter;
        if (slideAdapter == null) {
            return 0;
        }
        return slideAdapter.getCount();
    }

    public int lastIndexOfSlide(Object obj) {
        return this.adapter.lastIndexOfSlide(obj);
    }

    public Slide removeSlide(int i) {
        Slide removeSlide = this.adapter.removeSlide(i);
        notifyDataSetChanged();
        return removeSlide;
    }

    public boolean removeSlide(Object obj) {
        boolean removeSlide = this.adapter.removeSlide(obj);
        if (removeSlide) {
            notifyDataSetChanged();
        }
        return removeSlide;
    }

    public boolean removeSlides(Collection<?> collection) {
        boolean removeSlides = this.adapter.removeSlides(collection);
        if (removeSlides) {
            notifyDataSetChanged();
        }
        return removeSlides;
    }

    public boolean retainSlides(Collection<?> collection) {
        boolean retainSlides = this.adapter.retainSlides(collection);
        if (retainSlides) {
            notifyDataSetChanged();
        }
        return retainSlides;
    }

    public Slide setSlide(int i, Slide slide) {
        Slide slide2 = this.adapter.setSlide(i, slide);
        notifyDataSetChanged();
        return slide2;
    }

    public List<Slide> setSlides(List<? extends Slide> list) {
        List<Slide> slides = this.adapter.setSlides(list);
        notifyDataSetChanged();
        return slides;
    }

    public void setPageTransformer(boolean z, ViewPager.PageTransformer pageTransformer) {
        this.pager.setPageTransformer(z, pageTransformer);
    }

    public void notifyDataSetChanged() {
        int i = this.position;
        this.pager.setAdapter(this.adapter);
        this.pager.setCurrentItem(i);
        if (finishIfNeeded()) {
            return;
        }
        updateTaskDescription();
        updateButtonBackDrawable();
        updateButtonNextDrawable();
        updateScrollPositions();
        lockSwipeIfNeeded();
    }

    private class IntroPageChangeListener extends FadeableViewPager.SimpleOnOverscrollPageChangeListener {
        private IntroPageChangeListener() {
        }

        @Override // com.heinrichreimersoftware.materialintro.view.FadeableViewPager.SimpleOnOverscrollPageChangeListener, androidx.viewpager.widget.ViewPager.OnPageChangeListener
        public void onPageScrolled(int i, float f, int i2) {
            float f2 = i + f;
            IntroActivity.this.position = (int) Math.floor(f2);
            IntroActivity.this.positionOffset = ((f2 % 1.0f) + 1.0f) % 1.0f;
            if (IntroActivity.this.finishIfNeeded()) {
                return;
            }
            if (Math.abs(f) < 0.1f) {
                IntroActivity.this.lockSwipeIfNeeded();
            }
            IntroActivity.this.updateButtonNextDrawable();
            IntroActivity.this.updateScrollPositions();
        }

        @Override // com.heinrichreimersoftware.materialintro.view.FadeableViewPager.SimpleOnOverscrollPageChangeListener, androidx.viewpager.widget.ViewPager.OnPageChangeListener
        public void onPageSelected(int i) {
            IntroActivity.this.position = i;
            IntroActivity.this.updateTaskDescription();
            IntroActivity.this.lockSwipeIfNeeded();
        }
    }

    private class ButtonCtaClickListener implements View.OnClickListener {
        private ButtonCtaClickListener() {
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            int count = IntroActivity.this.getCount();
            int currentItem = IntroActivity.this.pager.getCurrentItem();
            while (currentItem < count && IntroActivity.this.canGoForward(currentItem, true)) {
                currentItem++;
            }
            IntroActivity.this.smoothScrollPagerTo(currentItem);
        }
    }
}
