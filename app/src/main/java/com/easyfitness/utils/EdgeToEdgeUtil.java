package com.easyfitness.utils;

import android.view.View;

import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.easyfitness.R;

/** Helpers for drawing edge-to-edge (mandatory on Android 15+). */
public final class EdgeToEdgeUtil {
    private EdgeToEdgeUtil() {
    }

    /** Lets a top app bar extend under the status bar while keeping its content below it. */
    public static void padAppBarForStatusBar(View appBar) {
        final int baseHeight = appBar.getResources().getDimensionPixelSize(R.dimen.app_bar_height);
        ViewCompat.setOnApplyWindowInsetsListener(appBar, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout());
            v.setPadding(bars.left, bars.top, bars.right, v.getPaddingBottom());
            v.setMinimumHeight(baseHeight + bars.top);
            return insets;
        });
        ViewCompat.requestApplyInsets(appBar);
    }
}
