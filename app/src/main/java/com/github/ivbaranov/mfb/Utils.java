package com.github.ivbaranov.mfb;

import android.content.res.Resources;
import android.util.TypedValue;

/* loaded from: classes.dex */
public class Utils {
    public static int dpToPx(float f, Resources resources) {
        return (int) TypedValue.applyDimension(1, f, resources.getDisplayMetrics());
    }
}
