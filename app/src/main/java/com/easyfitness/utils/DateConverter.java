package com.easyfitness.utils;

import android.content.Context;
import com.easyfitness.DAO.DAOUtils;
import java.text.DateFormat;
import java.text.DecimalFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.TimeZone;

/* loaded from: classes.dex */
public class DateConverter {
    static final int MILLISECONDINDAY = 86400000;

    public static double nbDays(double d) {
        return (int) (d / 8.64E7d);
    }

    public static double nbMilliseconds(double d) {
        return d * 8.64E7d;
    }

    public static double nbMinutes(double d) {
        return (int) (d / 60000.0d);
    }

    /**
     * The one date format shown to the user, in lists, headers and date fields alike ("8 Dec 2026" / "Dec 8, 2026", per locale).
     * Dates are stored as midnight GMT, so the formatter works in GMT too.
     */
    public static DateFormat displayDateFormat() {
        DateFormat f = DateFormat.getDateInstance(DateFormat.MEDIUM);
        f.setTimeZone(TimeZone.getTimeZone("GMT"));
        return f;
    }

    /** Reads a date field: the display format, or the older dd/MM/yyyy form. */
    public static Date parseDisplayDate(String str) throws ParseException {
        try {
            return displayDateFormat().parse(str);
        } catch (ParseException e) {
            SimpleDateFormat legacy = new SimpleDateFormat("dd/MM/yyyy");
            legacy.setTimeZone(TimeZone.getTimeZone("GMT"));
            return legacy.parse(str);
        }
    }

    private static String displayDate(int year, int month0, int day) {
        Calendar c = Calendar.getInstance(TimeZone.getTimeZone("GMT"));
        c.clear();
        c.set(year, month0, day);
        return displayDateFormat().format(c.getTime());
    }

    public static Date getNewDate() {
        return new Date();
    }

    public static Date editToDate(String str) {
        try {
            return parseDisplayDate(str);
        } catch (ParseException e) {
            e.printStackTrace();
            return new Date(0L);
        }
    }

    public static Date localDateStrToDate(String str, Context context) {
        try {
            return parseDisplayDate(str);
        } catch (ParseException e) {
            e.printStackTrace();
            return new Date();
        }
    }

    public static String dateToLocalDateStr(Date date, Context context) {
        return displayDateFormat().format(date);
    }

    public static String dateToDBDateStr(Date date) {
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat(DAOUtils.DATE_FORMAT);
        simpleDateFormat.setTimeZone(TimeZone.getTimeZone("GMT"));
        return simpleDateFormat.format(date);
    }

    public static Date DBDateStrToDate(String str) {
        try {
            SimpleDateFormat simpleDateFormat = new SimpleDateFormat(DAOUtils.DATE_FORMAT);
            simpleDateFormat.setTimeZone(TimeZone.getTimeZone("GMT"));
            return simpleDateFormat.parse(str);
        } catch (ParseException e) {
            e.printStackTrace();
            return new Date(0L);
        }
    }

    public static String currentTime() {
        Calendar calendar = Calendar.getInstance();
        int i = calendar.get(11);
        int i2 = calendar.get(12);
        int i3 = calendar.get(13);
        DecimalFormat decimalFormat = new DecimalFormat("00");
        return decimalFormat.format(i) + ":" + decimalFormat.format(i2) + ":" + decimalFormat.format(i3);
    }

    public static String currentDate() {
        Calendar calendar = Calendar.getInstance();
        return displayDate(calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH));
    }

    public static String dateToString(int i, int i2, int i3) {
        // i = year, i2 = month (1-12), i3 = day
        return displayDate(i, i2 - 1, i3);
    }

    public static String dateToLocalDateStr(int i, int i2, int i3, Context context) {
        Calendar calendar = Calendar.getInstance();
        calendar.set(i, i2, i3);
        return dateToLocalDateStr(calendar.getTime(), context);
    }

    public static Date dateToDate(int i, int i2, int i3) {
        Calendar calendar = Calendar.getInstance();
        calendar.set(i, i2, i3);
        return calendar.getTime();
    }

    /** "20 min" or "1 h 05" — for showing a duration; {@link #durationToHoursMinutesStr} is the editable "HH:mm" form. */
    public static String durationToReadableStr(Context context, long ms) {
        int minutes = (int) (ms / 60000);
        int hours = minutes / 60;
        if (hours == 0) return context.getString(com.easyfitness.R.string.duration_min, minutes);
        return context.getString(com.easyfitness.R.string.duration_h_min, hours, minutes % 60);
    }

    public static String durationToHoursMinutesStr(long j) {
        int i = (int) (j / 1000);
        int i2 = i / 3600;
        return String.format("%02d:%02d", Integer.valueOf(i2), Integer.valueOf((i - (i2 * 3600)) / 60));
    }
}
