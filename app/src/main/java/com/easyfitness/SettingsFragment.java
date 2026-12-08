package com.easyfitness;

import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;

import androidx.preference.ListPreference;
import androidx.preference.Preference;
import androidx.preference.PreferenceFragmentCompat;
import androidx.preference.PreferenceManager;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;

/** Settings: workout, rest timer, units, appearance, general (language, notifications) and your data. */
public class SettingsFragment extends PreferenceFragmentCompat {
    public static final String PREF_REST_DEFAULT = "restDefault";
    public static final String PREF_REST_VIBRATE = "restVibrate";
    public static final String PREF_REST_SOUND = "restSound";
    public static final String PREF_KEEP_SCREEN_ON = "keepScreenOn";

    MainActivity mActivity = null;

    public static SettingsFragment newInstance(String str, int i) {
        return new SettingsFragment();
    }

    @Override
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        this.mActivity = (MainActivity) getActivity();
    }

    @Override
    public void onCreatePreferences(Bundle bundle, String str) {
        setPreferencesFromResource(R.xml.settings2, str);

        Preference mp3 = findPreference("prefShowMP3");
        if (mp3 != null) mp3.setOnPreferenceChangeListener((p, value) -> {
            if (value instanceof Boolean) this.mActivity.showMP3Toolbar((Boolean) value);
            return true;
        });

        ListPreference unit = findPreference("defaultUnit");
        updateSummary(unit, PreferenceManager.getDefaultSharedPreferences(requireContext()).getString("defaultUnit", "0"));
        if (unit != null) unit.setOnPreferenceChangeListener((p, value) -> {
            updateSummary((ListPreference) p, String.valueOf(value));
            return true;
        });

        Preference keepOn = findPreference(PREF_KEEP_SCREEN_ON);
        if (keepOn != null) keepOn.setOnPreferenceChangeListener((p, value) -> {
            this.mActivity.applyKeepScreenOn(Boolean.TRUE.equals(value));
            return true;
        });

        // Default rest time: readable entries ("1 min 30 s"); a new default also fills the Workout screen's field.
        ListPreference rest = findPreference(PREF_REST_DEFAULT);
        if (rest != null) {
            CharSequence[] values = rest.getEntryValues();
            CharSequence[] entries = new CharSequence[values.length];
            for (int i = 0; i < values.length; i++) entries[i] = formatRest(Integer.parseInt(values[i].toString()));
            rest.setEntries(entries);
            rest.setOnPreferenceChangeListener((p, value) -> {
                requireActivity().getPreferences(0).edit().putString("restTime", String.valueOf(value)).apply();
                return true;
            });
        }

        Preference theme = findPreference(FitrackApp.PREF_THEME);
        if (theme != null) {
            theme.setOnPreferenceChangeListener((pref, value) -> {
                // Saved first (the reopened screen reads it), then the screen restarts in the new theme.
                final String mode = String.valueOf(value);
                PreferenceManager.getDefaultSharedPreferences(requireContext()).edit().putString(FitrackApp.PREF_THEME, mode).commit();
                this.mActivity.restartForTheme(mode);
                return true;
            });
        }

        // Per-app language is an Android 13+ system setting; older versions follow the phone's language.
        Preference language = findPreference("language");
        if (language != null) {
            if (Build.VERSION.SDK_INT >= 33) {
                language.setOnPreferenceClickListener(p -> openSystemPage(new Intent(Settings.ACTION_APP_LOCALE_SETTINGS)));
            } else {
                language.setVisible(false);
            }
        }
        Preference notifications = findPreference("notifications");
        if (notifications != null) notifications.setOnPreferenceClickListener(p ->
                openSystemPage(new Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                        .putExtra(Settings.EXTRA_APP_PACKAGE, requireContext().getPackageName())));

        Preference export = findPreference("exportData");
        if (export != null) export.setOnPreferenceClickListener(p -> { this.mActivity.exportDatabase(); return true; });
        Preference importData = findPreference("importData");
        if (importData != null) importData.setOnPreferenceClickListener(p -> { this.mActivity.importDatabase(); return true; });
        Preference delete = findPreference("deleteAllData");
        if (delete != null) delete.setOnPreferenceClickListener(p -> { confirmDeleteAll(); return true; });
    }

    @Override
    public void onViewCreated(android.view.View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        setDivider(null); // M3 settings: sections are separated by their headers, not lines
    }

    /** List settings open as Material 3 dialogs, like the rest of the app. */
    @Override
    public void onDisplayPreferenceDialog(Preference preference) {
        if (!(preference instanceof ListPreference)) {
            super.onDisplayPreferenceDialog(preference);
            return;
        }
        final ListPreference list = (ListPreference) preference;
        int checked = list.findIndexOfValue(list.getValue());
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(list.getTitle())
                .setSingleChoiceItems(list.getEntries(), checked, (dialog, which) -> {
                    String value = list.getEntryValues()[which].toString();
                    dialog.dismiss();
                    if (list.callChangeListener(value)) list.setValue(value);
                })
                .setNegativeButton(R.string.global_cancel, null)
                .show();
    }

    private void confirmDeleteAll() {
        new MaterialAlertDialogBuilder(requireContext(), R.style.ThemeOverlay_App_DestructiveDialog)
                .setIcon(R.drawable.ic_sym_warning)
                .setTitle(R.string.delete_all_title)
                .setMessage(R.string.delete_all_message)
                .setNegativeButton(R.string.global_cancel, null)
                .setPositiveButton(R.string.delete_all_confirm, (d, w) -> this.mActivity.deleteAllData())
                .show();
    }

    private boolean openSystemPage(Intent intent) {
        if (intent.getData() == null && Settings.ACTION_APP_LOCALE_SETTINGS.equals(intent.getAction())) {
            intent.setData(Uri.fromParts("package", requireContext().getPackageName(), null));
        }
        try {
            startActivity(intent);
        } catch (android.content.ActivityNotFoundException e) {
            startActivity(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                    Uri.fromParts("package", requireContext().getPackageName(), null)));
        }
        return true;
    }

    private String formatRest(int seconds) {
        if (seconds < 60) return getString(R.string.rest_seconds, seconds);
        if (seconds % 60 == 0) return getString(R.string.rest_minutes, seconds / 60);
        return getString(R.string.rest_min_sec, seconds / 60, seconds % 60);
    }

    private void updateSummary(ListPreference listPreference, String str) {
        if (listPreference == null || listPreference.getEntries() == null) return;
        int findIndexOfValue = listPreference.findIndexOfValue(str);
        if (findIndexOfValue >= 0) {
            listPreference.setSummary(listPreference.getEntries()[findIndexOfValue]);
        }
    }
}
