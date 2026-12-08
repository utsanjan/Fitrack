package com.easyfitness.utils;

import android.view.View;
import android.widget.AdapterView;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.DrawableRes;

import com.easyfitness.R;

/** Fills a {@code view_empty_state} include and shows it whenever its list has nothing in it. */
public final class EmptyState {
    private EmptyState() {
    }

    /** Sets the icon, title and hint, and makes {@code list} show this view while it is empty. */
    public static void attach(AdapterView<?> list, View emptyView, @DrawableRes int icon, CharSequence title, CharSequence hint) {
        set(emptyView, icon, title, hint);
        list.setEmptyView(emptyView);
    }

    /** Changes what the empty view says (for example "no matches" while searching). */
    public static void set(View emptyView, @DrawableRes int icon, CharSequence title, CharSequence hint) {
        ((ImageView) emptyView.findViewById(R.id.emptyIcon)).setImageResource(icon);
        ((TextView) emptyView.findViewById(R.id.emptyTitle)).setText(title);
        TextView hintView = emptyView.findViewById(R.id.emptyHint);
        hintView.setText(hint);
        hintView.setVisibility(hint == null || hint.length() == 0 ? View.GONE : View.VISIBLE);
    }
}
