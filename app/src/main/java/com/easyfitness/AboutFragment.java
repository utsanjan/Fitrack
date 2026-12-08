package com.easyfitness;

import android.app.Activity;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.fragment.app.Fragment;

/* loaded from: classes.dex */
public class AboutFragment extends Fragment {
    private int id;
    private String name;
    private MainActivity mActivity = null;
    public static AboutFragment newInstance(String str, int i) {
        AboutFragment aboutFragment = new AboutFragment();
        Bundle bundle = new Bundle();
        bundle.putString("name", str);
        bundle.putInt("id", i);
        aboutFragment.setArguments(bundle);
        return aboutFragment;
    }

    @Override // androidx.fragment.app.Fragment
    public void onAttach(Activity activity) {
        super.onAttach(activity);
        this.mActivity = (MainActivity) activity;
    }

    @Override // androidx.fragment.app.Fragment
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        View view = layoutInflater.inflate(R.layout.tab_about, viewGroup, false);
        ((com.google.android.material.chip.Chip) view.findViewById(R.id.aboutVersionChip))
                .setText(getString(R.string.about_version, BuildConfig.VERSION_NAME));
        // The shield GIF loops on its own: it builds up, holds, then shrinks and fades out before starting again.
        ViewGroup rows = view.findViewById(R.id.aboutRows);
        addRow(layoutInflater, rows, R.drawable.ic_sym_person, getString(R.string.about_developer), "Utsanjan Maity", null);
        addRow(layoutInflater, rows, R.drawable.ic_sym_code, getString(R.string.about_based_on),
                getString(R.string.about_based_on_value), null);
        addRow(layoutInflater, rows, R.drawable.ic_sym_license, getString(R.string.about_licenses),
                getString(R.string.about_licenses_value), v -> showLicenses());
        return view;
    }

    private void addRow(LayoutInflater inflater, ViewGroup parent, int icon, CharSequence label, CharSequence value,
                        View.OnClickListener click) {
        View row = inflater.inflate(R.layout.about_row, parent, false);
        ((android.widget.ImageView) row.findViewById(R.id.aboutRowIcon)).setImageResource(icon);
        ((android.widget.TextView) row.findViewById(R.id.aboutRowLabel)).setText(label);
        ((android.widget.TextView) row.findViewById(R.id.aboutRowValue)).setText(value);
        if (click != null) {
            row.setOnClickListener(click);
            row.findViewById(R.id.aboutRowChevron).setVisibility(View.VISIBLE);
        } else {
            row.setClickable(false);
            row.setBackground(null);
        }
        parent.addView(row);
    }

    /** Third-party components bundled in the app and their licences. */
    private void showLicenses() {
        String[][] items = {
                {"FastNFitness", "Original open-source app Fitrack is built on"},
                {"Material Components for Android, AndroidX", "Apache License 2.0"},
                {"MPAndroidChart", "Apache License 2.0"},
                {"Android Image Cropper", "Apache License 2.0"},
                {"SmartTabLayout, PagerSlidingTabStrip", "Apache License 2.0"},
                {"LicensesDialog", "Apache License 2.0"},
                {"material-intro", "MIT License"},
                {"android-gif-drawable", "MIT License"},
                {"Java CSV", "GNU LGPL 2.1"},
                {"Google Sans Flex", "SIL Open Font License 1.1"},
                {"Material Symbols", "Apache License 2.0"},
        };
        android.text.SpannableStringBuilder text = new android.text.SpannableStringBuilder();
        for (String[] item : items) {
            if (text.length() > 0) text.append("\n\n");
            int start = text.length();
            text.append(item[0]);
            text.setSpan(new android.text.style.StyleSpan(android.graphics.Typeface.BOLD), start, text.length(), 0);
            text.append("\n").append(item[1]);
        }
        new com.google.android.material.dialog.MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.about_licenses)
                .setMessage(text)
                .setPositiveButton(android.R.string.ok, null)
                .show();
    }

    public MainActivity getMainActivity() {
        return this.mActivity;
    }
}
