package com.easyfitness;

import android.app.Application;
import android.content.Context;

import androidx.appcompat.app.AppCompatDelegate;
import androidx.preference.PreferenceManager;

/** Applies the theme chosen in Settings (system / light / dark) before any screen is shown. */
public class FitrackApp extends Application {
    public static final String PREF_THEME = "appTheme";

    @Override
    public void onCreate() {
        super.onCreate();
        applyTheme(savedTheme(this));
    }

    public static void applyTheme(String value) {
        int mode = modeFor(value);
        if (AppCompatDelegate.getDefaultNightMode() != mode) AppCompatDelegate.setDefaultNightMode(mode);
    }

    public static int modeFor(String value) {
        if ("light".equals(value)) return AppCompatDelegate.MODE_NIGHT_NO;
        if ("dark".equals(value)) return AppCompatDelegate.MODE_NIGHT_YES;
        return AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM;
    }

    public static String savedTheme(Context context) {
        return PreferenceManager.getDefaultSharedPreferences(context).getString(PREF_THEME, "system");
    }
}
