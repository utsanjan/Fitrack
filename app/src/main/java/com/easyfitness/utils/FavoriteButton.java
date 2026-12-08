package com.easyfitness.utils;

import android.content.Context;
import android.content.res.ColorStateList;
import android.util.AttributeSet;

import androidx.appcompat.widget.AppCompatImageButton;

import com.easyfitness.R;
import com.google.android.material.color.MaterialColors;

/**
 * Material 3 star toggle that replaces the old FavoriteButton library (same method names).
 * Clicking toggles the state unless the caller installs its own click listener.
 */
public class FavoriteButton extends AppCompatImageButton {
    private boolean favorite;

    public FavoriteButton(Context context) {
        this(context, null);
    }

    public FavoriteButton(Context context, AttributeSet attrs) {
        super(context, attrs, androidx.appcompat.R.attr.imageButtonStyle);
        setBackgroundResource(resolveBorderlessRipple(context));
        setScaleType(ScaleType.CENTER);
        super.setOnClickListener(v -> setFavoriteAnimated(!favorite));
        // ImageButton forces focusable=true; that would swallow ListView row clicks.
        setFocusable(false);
        updateIcon();
    }

    private static int resolveBorderlessRipple(Context context) {
        android.util.TypedValue tv = new android.util.TypedValue();
        context.getTheme().resolveAttribute(android.R.attr.selectableItemBackgroundBorderless, tv, true);
        return tv.resourceId;
    }

    public boolean isFavorite() {
        return favorite;
    }

    public void setFavorite(boolean favorite) {
        this.favorite = favorite;
        updateIcon();
    }

    public void setFavorite(boolean favorite, boolean animated) {
        if (animated) setFavoriteAnimated(favorite); else setFavorite(favorite);
    }

    public void setFavoriteAnimated(boolean favorite) {
        setFavorite(favorite);
        animate().cancel();
        setScaleX(0.7f);
        setScaleY(0.7f);
        animate().scaleX(1f).scaleY(1f).setDuration(180).start();
    }

    /** Kept for source compatibility with FavoriteButton; the animation is built in. */
    public void setAnimateFavorite(boolean animate) {
    }

    /** Kept for source compatibility with FavoriteButton. */
    public void setRotationDuration(int duration) {
    }

    private void updateIcon() {
        setImageResource(favorite ? R.drawable.ic_m3_star : R.drawable.ic_m3_star_border);
        int color = MaterialColors.getColor(this, favorite
                ? androidx.appcompat.R.attr.colorPrimary
                : com.google.android.material.R.attr.colorOnSurfaceVariant);
        setImageTintList(ColorStateList.valueOf(color));
        setContentDescription(getContext().getString(favorite ? R.string.favorite_remove : R.string.favorite_add));
    }
}
