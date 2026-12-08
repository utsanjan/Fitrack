package com.easyfitness.intro;

import android.content.Intent;
import android.os.Bundle;
import com.easyfitness.DAO.DAOProfil;
import com.easyfitness.R;
import com.heinrichreimersoftware.materialintro.app.IntroActivity;
import com.heinrichreimersoftware.materialintro.slide.FragmentSlide;
import com.heinrichreimersoftware.materialintro.slide.SimpleSlide;

/* loaded from: classes.dex */
public class MainIntroActivity extends IntroActivity {
    public static final String EXTRA_CUSTOM_FRAGMENTS = "com.heinrichreimersoftware.materialintro.demo.EXTRA_CUSTOM_FRAGMENTS";
    public static final String EXTRA_FINISH_ENABLED = "com.heinrichreimersoftware.materialintro.demo.EXTRA_FINISH_ENABLED";
    public static final String EXTRA_FULLSCREEN = "com.heinrichreimersoftware.materialintro.demo.EXTRA_FULLSCREEN";
    public static final String EXTRA_GET_STARTED_ENABLED = "com.heinrichreimersoftware.materialintro.demo.EXTRA_GET_STARTED_ENABLED";
    public static final String EXTRA_PERMISSIONS = "com.heinrichreimersoftware.materialintro.demo.EXTRA_PERMISSIONS";
    public static final String EXTRA_SCROLLABLE = "com.heinrichreimersoftware.materialintro.demo.EXTRA_SCROLLABLE";
    public static final String EXTRA_SHOW_BACK = "com.heinrichreimersoftware.materialintro.demo.EXTRA_SHOW_BACK";
    public static final String EXTRA_SHOW_NEXT = "com.heinrichreimersoftware.materialintro.demo.EXTRA_SHOW_NEXT";
    public static final String EXTRA_SKIP_ENABLED = "com.heinrichreimersoftware.materialintro.demo.EXTRA_SKIP_ENABLED";

    @Override // com.heinrichreimersoftware.materialintro.app.IntroActivity, androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, android.app.Activity
    protected void onCreate(Bundle bundle) {
        Intent intent = getIntent();
        intent.getBooleanExtra(EXTRA_CUSTOM_FRAGMENTS, true);
        boolean booleanExtra = intent.getBooleanExtra(EXTRA_PERMISSIONS, true);
        boolean booleanExtra2 = intent.getBooleanExtra(EXTRA_SHOW_BACK, true);
        boolean booleanExtra3 = intent.getBooleanExtra(EXTRA_SHOW_NEXT, true);
        boolean booleanExtra4 = intent.getBooleanExtra(EXTRA_SKIP_ENABLED, false);
        boolean booleanExtra5 = intent.getBooleanExtra(EXTRA_FINISH_ENABLED, true);
        boolean booleanExtra6 = intent.getBooleanExtra(EXTRA_GET_STARTED_ENABLED, false);
        setFullscreen(false);
        super.onCreate(bundle);
        setButtonBackFunction(booleanExtra4 ? 2 : 1);
        setButtonNextFunction(booleanExtra5 ? 2 : 1);
        setButtonBackVisible(booleanExtra2);
        setButtonNextVisible(booleanExtra3);
        setButtonCtaVisible(booleanExtra6);
        setButtonCtaTintMode(2);
        addSlide(new SimpleSlide.Builder().title(R.string.introSlide1Title).description(R.string.introSlide1Text).image(R.drawable.intro_art_logo).background(R.color.brand_blue).backgroundDark(R.color.md_theme_on_primary_fixed_variant).scrollable(true).build());
        addSlide(new SimpleSlide.Builder().title(R.string.introSlide2Title).description(R.string.introSlide2Text).image(R.drawable.intro_art_quick).background(R.color.md_theme_surface).backgroundDark(R.color.md_theme_primary).scrollable(true).build());
        addSlide(new SimpleSlide.Builder().title(R.string.titleSlideEssential).description(R.string.textSlideEssential).image(R.drawable.intro_art_essential).background(R.color.md_theme_surface).backgroundDark(R.color.md_theme_primary).scrollable(true).build());
        addSlide(new SimpleSlide.Builder().title(R.string.titleSlideOpenSource).description(R.string.textSlideOpenSource).image(R.drawable.intro_art_love).background(R.color.md_theme_surface).backgroundDark(R.color.md_theme_primary).scrollable(true).build());
        if (new DAOProfil(getApplicationContext()).getCount() == 0) {
            addSlide(new FragmentSlide.Builder().background(R.color.md_theme_surface).backgroundDark(R.color.md_theme_primary).fragment(NewProfileFragment.newInstance()).build());
            hideNextButtonOnProfileSlide(getCount() - 1);
        }
    }

    /** The profile slide has its own "Create profile" button, so the round next/finish button fades out there instead of doing the same thing twice. */
    private void hideNextButtonOnProfileSlide(final int profileSlide) {
        final android.view.View next = findViewById(R.id.mi_button_next);
        if (next == null) return;
        addOnPageChangeListener(new androidx.viewpager.widget.ViewPager.SimpleOnPageChangeListener() {
            @Override
            public void onPageScrolled(int position, float offset, int offsetPixels) {
                float alpha = position >= profileSlide ? 0f : (position == profileSlide - 1 ? 1f - offset : 1f);
                next.setAlpha(alpha);
                next.setVisibility(alpha <= 0.01f ? android.view.View.INVISIBLE : android.view.View.VISIBLE);
            }
        });
    }
}
