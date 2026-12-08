package com.easyfitness.utils;

import android.app.Activity;
import android.content.res.ColorStateList;
import android.graphics.drawable.Drawable;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.DrawableRes;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.drawable.DrawableCompat;

import com.easyfitness.R;
import com.google.android.material.color.MaterialColors;
import com.google.android.material.snackbar.Snackbar;

/**
 * Every short message in the app: a themed M3 snackbar (Widget.App.Snackbar) with an icon for its kind,
 * shown above the music bar or the intro buttons instead of on top of them.
 * Keeps the API of the old AppToast library so existing call sites keep working; gravity is ignored.
 */
public final class AppToast {
    public static final int LENGTH_SHORT = 2000;
    public static final int LENGTH_LONG = 4000;

    private enum Kind { INFO, SUCCESS, WARNING, ERROR }

    private AppToast() {
    }

    public static void infoToast(Activity activity, String text, int gravity, int duration) {
        show(activity, text, duration, Kind.INFO);
    }

    public static void successToast(Activity activity, String text, int gravity, int duration) {
        show(activity, text, duration, Kind.SUCCESS);
    }

    public static void warningToast(Activity activity, String text, int gravity, int duration) {
        show(activity, text, duration, Kind.WARNING);
    }

    public static void errorToast(Activity activity, String text, int gravity, int duration) {
        show(activity, text, duration, Kind.ERROR);
    }

    /** Plain message, same look as {@link #infoToast}. */
    public static void show(Activity activity, int textRes, int duration) {
        if (activity != null) show(activity, activity.getString(textRes), duration, Kind.INFO);
    }

    private static void show(Activity activity, String text, int duration, Kind kind) {
        if (activity == null || activity.isFinishing()) {
            return;
        }
        View root = activity.findViewById(android.R.id.content);
        if (root == null) {
            Toast.makeText(activity, text, duration >= LENGTH_LONG ? Toast.LENGTH_LONG : Toast.LENGTH_SHORT).show();
            return;
        }
        Snackbar snackbar = Snackbar.make(root, text, duration >= LENGTH_LONG ? Snackbar.LENGTH_LONG : Snackbar.LENGTH_SHORT);
        View view = snackbar.getView();

        int iconColor;
        if (kind == Kind.ERROR) {
            view.setBackgroundTintList(ColorStateList.valueOf(
                    MaterialColors.getColor(view, com.google.android.material.R.attr.colorErrorContainer)));
            int onError = MaterialColors.getColor(view, com.google.android.material.R.attr.colorOnErrorContainer);
            snackbar.setTextColor(onError);
            iconColor = onError;
        } else if (kind == Kind.WARNING) {
            iconColor = MaterialColors.getColor(view, com.google.android.material.R.attr.colorTertiaryFixedDim);
        } else {
            iconColor = MaterialColors.getColor(view, com.google.android.material.R.attr.colorPrimaryInverse);
        }

        TextView message = view.findViewById(com.google.android.material.R.id.snackbar_text);
        if (message != null) {
            Drawable icon = tinted(activity, iconFor(kind), iconColor);
            if (icon != null) {
                int size = Math.round(20 * activity.getResources().getDisplayMetrics().density);
                icon.setBounds(0, 0, size, size);
                message.setCompoundDrawablesRelative(icon, null, null, null);
                message.setCompoundDrawablePadding(Math.round(12 * activity.getResources().getDisplayMetrics().density));
            }
        }

        View anchor = anchorFor(activity);
        if (anchor != null) snackbar.setAnchorView(anchor);
        snackbar.show();
    }

    @DrawableRes
    private static int iconFor(Kind kind) {
        switch (kind) {
            case SUCCESS: return R.drawable.ic_sym_check_circle;
            case WARNING: return R.drawable.ic_sym_warning;
            case ERROR: return R.drawable.ic_sym_error;
            default: return R.drawable.ic_sym_info;
        }
    }

    private static Drawable tinted(Activity activity, @DrawableRes int res, int color) {
        Drawable d = ContextCompat.getDrawable(activity, res);
        if (d == null) return null;
        d = DrawableCompat.wrap(d.mutate());
        DrawableCompat.setTint(d, color);
        return d;
    }

    /** Float above whatever sits at the bottom of the screen: the music bar, or the intro's buttons. */
    private static View anchorFor(Activity activity) {
        View music = activity.findViewById(R.id.musicToolbar);
        if (music != null && music.getVisibility() == View.VISIBLE && music.isShown()) return music;
        View introBar = activity.findViewById(R.id.mi_pager_indicator);
        if (introBar != null && introBar.isShown()) return introBar;
        return null;
    }
}
