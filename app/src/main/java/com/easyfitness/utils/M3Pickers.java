package com.easyfitness.utils;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Context;
import android.content.ContextWrapper;

import androidx.fragment.app.FragmentActivity;
import androidx.fragment.app.FragmentManager;

import com.easyfitness.R;
import com.google.android.material.datepicker.MaterialDatePicker;
import com.google.android.material.timepicker.MaterialTimePicker;
import com.google.android.material.timepicker.TimeFormat;

import java.util.Calendar;
import java.util.TimeZone;

/**
 * Material 3 date / time pickers that report back through the platform listener interfaces the
 * rest of the app already uses (the picker view argument is passed as null).
 */
public final class M3Pickers {
    private static final String TAG_DATE = "m3_date_picker";
    private static final String TAG_TIME = "m3_time_picker";

    private M3Pickers() {
    }

    public static void showDate(Context context, DatePickerDialog.OnDateSetListener listener) {
        showDate(context, Calendar.getInstance(), listener);
    }

    /** @param initial local date to pre-select. */
    public static void showDate(Context context, Calendar initial, DatePickerDialog.OnDateSetListener listener) {
        FragmentManager fm = fragmentManager(context);
        if (fm == null || fm.isStateSaved() || fm.findFragmentByTag(TAG_DATE) != null) return;

        // MaterialDatePicker works in UTC midnight millis.
        Calendar utc = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        utc.clear();
        utc.set(initial.get(Calendar.YEAR), initial.get(Calendar.MONTH), initial.get(Calendar.DAY_OF_MONTH));

        MaterialDatePicker<Long> picker = MaterialDatePicker.Builder.datePicker()
            .setSelection(utc.getTimeInMillis())
            .build();
        picker.addOnPositiveButtonClickListener(selection -> {
            if (selection == null || listener == null) return;
            Calendar picked = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
            picked.setTimeInMillis(selection);
            listener.onDateSet(null, picked.get(Calendar.YEAR), picked.get(Calendar.MONTH), picked.get(Calendar.DAY_OF_MONTH));
        });
        picker.show(fm, TAG_DATE);
    }

    /** Duration picker (hours / minutes, 24h clock starting at 00:00). */
    public static void showDuration(Context context, TimePickerDialog.OnTimeSetListener listener) {
        showDuration(context, null, listener);
    }

    /** @param current the field's "HH:mm" value, used as the starting point (may be null). */
    public static void showDuration(Context context, String current, TimePickerDialog.OnTimeSetListener listener) {
        FragmentManager fm = fragmentManager(context);
        if (fm == null || fm.isStateSaved() || fm.findFragmentByTag(TAG_TIME) != null) return;
        int hour = 0, minute = 0;
        if (current != null && current.matches("\\d{1,2}:\\d{1,2}")) {
            String[] parts = current.split(":");
            hour = Math.min(23, Integer.parseInt(parts[0]));
            minute = Math.min(59, Integer.parseInt(parts[1]));
        }
        MaterialTimePicker picker = new MaterialTimePicker.Builder()
            .setTimeFormat(TimeFormat.CLOCK_24H)
            .setHour(hour)
            .setMinute(minute)
            .setInputMode(MaterialTimePicker.INPUT_MODE_KEYBOARD)
            .setTitleText(R.string.duration_hint_hm)
            .build();
        picker.addOnPositiveButtonClickListener(v -> {
            if (listener != null) listener.onTimeSet(null, picker.getHour(), picker.getMinute());
        });
        picker.show(fm, TAG_TIME);
    }

    private static FragmentManager fragmentManager(Context context) {
        while (context instanceof ContextWrapper) {
            if (context instanceof FragmentActivity) {
                return ((FragmentActivity) context).getSupportFragmentManager();
            }
            context = ((ContextWrapper) context).getBaseContext();
        }
        return null;
    }
}
