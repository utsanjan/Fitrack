package com.easyfitness.utils;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.InsetDrawable;
import android.view.Window;
import android.view.WindowManager;

import com.google.android.material.color.MaterialColors;
import com.google.android.material.shape.MaterialShapeDrawable;
import com.google.android.material.shape.ShapeAppearanceModel;

/**
 * Gives plain {@link Dialog} subclasses the Material 3 dialog surface
 * (surfaceContainerHigh, 28dp corners, no legacy title bar).
 * Call {@link #prepare(Dialog)} before setContentView() and {@link #style(Dialog)} after it.
 */
public final class M3DialogWindow {
    private M3DialogWindow() {
    }

    public static void prepare(Dialog dialog) {
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
    }

    public static void style(Dialog dialog) {
        Window window = dialog.getWindow();
        if (window == null) return;
        Context ctx = dialog.getContext();
        float density = ctx.getResources().getDisplayMetrics().density;

        MaterialShapeDrawable surface = new MaterialShapeDrawable(
            ShapeAppearanceModel.builder().setAllCornerSizes(28f * density).build());
        surface.initializeElevationOverlay(ctx);
        surface.setFillColor(android.content.res.ColorStateList.valueOf(
            MaterialColors.getColor(ctx, com.google.android.material.R.attr.colorSurfaceContainerHigh, Color.WHITE)));

        int inset = Math.round(24f * density);
        window.setBackgroundDrawable(new InsetDrawable(surface, inset, inset, inset, inset));
        window.setLayout(WindowManager.LayoutParams.WRAP_CONTENT, WindowManager.LayoutParams.WRAP_CONTENT);
    }
}
