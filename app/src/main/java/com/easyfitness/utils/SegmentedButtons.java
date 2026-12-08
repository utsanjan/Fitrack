package com.easyfitness.utils;

import android.view.View;

import com.easyfitness.R;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.button.MaterialButtonToggleGroup;

/** M3 segmented buttons: only the selected segment shows a check mark, so unselected labels stay centred. */
public final class SegmentedButtons {
    private SegmentedButtons() { }

    public static void install(MaterialButtonToggleGroup group) {
        if (group == null) return;
        refresh(group);
        group.addOnButtonCheckedListener((g, id, checked) -> refresh(g));
    }

    private static void refresh(MaterialButtonToggleGroup group) {
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            if (child instanceof MaterialButton) {
                MaterialButton b = (MaterialButton) child;
                if (b.isChecked()) b.setIconResource(R.drawable.ic_m3_check);
                else b.setIcon(null);
            }
        }
    }
}
