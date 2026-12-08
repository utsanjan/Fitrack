package com.easyfitness.utils;

import android.content.Context;

import androidx.preference.PreferenceManager;

import com.easyfitness.DAO.bodymeasures.BodyPart;
import com.easyfitness.R;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

/**
 * Units chosen in Settings. Values are always stored in kilograms, centimetres and kilometres;
 * these helpers convert only what is shown or typed.
 *
 * <p>The plain conversion and parsing methods at the top don't touch Android, so they can be unit-tested.
 */
public final class Units {
    public static final String PREF_WEIGHT = "defaultUnit";    // "0" = kg | "1" = lb
    public static final String PREF_HEIGHT = "heightUnit";     // "cm" | "in"  (height and body measurements)
    public static final String PREF_DISTANCE = "distanceUnit"; // "km" | "mi"

    public static final float KG_PER_LB = 0.45359236f;
    public static final float CM_PER_INCH = 2.54f;
    public static final float KM_PER_MILE = 1.609344f;

    /** What a body measurement is measured in. */
    public enum MeasureKind { WEIGHT, LENGTH, PERCENT }

    private Units() {
    }

    // ---- pure conversions ---------------------------------------------------------------------

    public static float kgToLb(float kg) { return kg / KG_PER_LB; }
    public static float lbToKg(float lb) { return lb * KG_PER_LB; }
    public static float cmToIn(float cm) { return cm / CM_PER_INCH; }
    public static float inToCm(float in) { return in * CM_PER_INCH; }
    public static float kmToMi(float km) { return km / KM_PER_MILE; }
    public static float miToKm(float mi) { return mi * KM_PER_MILE; }

    /** A typed number, accepting "," or "." as the decimal mark. NaN if empty or not a number. */
    public static float parseNumber(String text) {
        if (text == null) return Float.NaN;
        String t = text.trim().replace(',', '.');
        if (t.isEmpty()) return Float.NaN;
        try {
            float v = Float.parseFloat(t);
            return Float.isInfinite(v) ? Float.NaN : v;
        } catch (NumberFormatException e) {
            return Float.NaN;
        }
    }

    /** Up to {@code decimals} decimals, without trailing zeros ("72.5", "80"). Always uses "." as the mark. */
    public static String format(float value, int decimals) {
        StringBuilder pattern = new StringBuilder("0");
        if (decimals > 0) pattern.append('.');
        for (int i = 0; i < decimals; i++) pattern.append('#');
        return new DecimalFormat(pattern.toString(), DecimalFormatSymbols.getInstance(Locale.US)).format(value);
    }

    /** Body part → what it is measured in. Body weight is a mass; bones, fat, water and muscle are %; the rest are lengths. */
    public static MeasureKind kindOf(int bodyPartId) {
        switch (bodyPartId) {
            case BodyPart.WEIGHT:
                return MeasureKind.WEIGHT;
            case BodyPart.BONES:
            case BodyPart.FAT:
            case BodyPart.WATER:
            case BodyPart.MUSCLES:
                return MeasureKind.PERCENT;
            default:
                return MeasureKind.LENGTH;
        }
    }

    /** Stored value → value in the chosen unit. */
    public static float storedToShown(MeasureKind kind, float stored, boolean pounds, boolean inches) {
        switch (kind) {
            case WEIGHT: return pounds ? kgToLb(stored) : stored;
            case LENGTH: return inches ? cmToIn(stored) : stored;
            default: return stored;
        }
    }

    /** Value in the chosen unit → stored value. */
    public static float shownToStored(MeasureKind kind, float shown, boolean pounds, boolean inches) {
        switch (kind) {
            case WEIGHT: return pounds ? lbToKg(shown) : shown;
            case LENGTH: return inches ? inToCm(shown) : shown;
            default: return shown;
        }
    }

    // ---- preferences --------------------------------------------------------------------------

    public static boolean pounds(Context c) {
        return "1".equals(PreferenceManager.getDefaultSharedPreferences(c).getString(PREF_WEIGHT, "0"));
    }

    public static boolean inches(Context c) {
        return "in".equals(PreferenceManager.getDefaultSharedPreferences(c).getString(PREF_HEIGHT, "cm"));
    }

    public static boolean miles(Context c) {
        return "mi".equals(PreferenceManager.getDefaultSharedPreferences(c).getString(PREF_DISTANCE, "km"));
    }

    // ---- body weight and measurements ---------------------------------------------------------

    public static String weightUnit(Context c) {
        return c.getString(pounds(c) ? R.string.unit_lb : R.string.unit_kg);
    }

    public static String lengthUnit(Context c) {
        return c.getString(inches(c) ? R.string.unit_in : R.string.unit_cm);
    }

    /** "kg", "lb", "cm", "in" or "%" for this body part. */
    public static String measureUnit(Context c, int bodyPartId) {
        switch (kindOf(bodyPartId)) {
            case WEIGHT: return weightUnit(c);
            case LENGTH: return lengthUnit(c);
            default: return c.getString(R.string.unit_percent);
        }
    }

    /** Stored value as shown, without the unit ("72.5"). */
    public static String measureToDisplay(Context c, int bodyPartId, float stored) {
        return format(storedToShown(kindOf(bodyPartId), stored, pounds(c), inches(c)), 1);
    }

    /** Stored value as shown, with the unit ("72.5 kg", "18 %"). */
    public static String measureWithUnit(Context c, int bodyPartId, float stored) {
        String sep = kindOf(bodyPartId) == MeasureKind.PERCENT ? "" : " ";
        return measureToDisplay(c, bodyPartId, stored) + sep + measureUnit(c, bodyPartId);
    }

    /** Typed value in the chosen unit → stored value; NaN if empty or not a number. */
    public static float measureFromInput(Context c, int bodyPartId, String text) {
        float v = parseNumber(text);
        if (Float.isNaN(v)) return v;
        return shownToStored(kindOf(bodyPartId), v, pounds(c), inches(c));
    }

    // ---- height -------------------------------------------------------------------------------

    /** Field label: "Height (cm)" or "Height (in)". */
    public static String heightLabel(Context c) {
        return c.getString(inches(c) ? R.string.height_in : R.string.height_cm);
    }

    /** Stored centimetres, as shown/edited in the chosen unit ("" for 0). */
    public static String heightToDisplay(Context c, int cm) {
        if (cm <= 0) return "";
        return inches(c) ? format(cmToIn(cm), 1) : String.valueOf(cm);
    }

    /** Typed height in the chosen unit, back to whole centimetres (0 if empty or invalid). */
    public static int heightFromInput(Context c, String text) {
        float v = parseNumber(text);
        if (Float.isNaN(v) || v <= 0) return 0;
        return Math.round(inches(c) ? inToCm(v) : v);
    }

    // ---- distance -----------------------------------------------------------------------------

    public static String distanceUnit(Context c) {
        return c.getString(miles(c) ? R.string.unit_mi : R.string.unit_km);
    }

    /** Field label: "Distance (km)" or "Distance (mi)". */
    public static String distanceLabel(Context c) {
        return c.getString(R.string.distance_with_unit, distanceUnit(c));
    }

    /** Stored kilometres in the chosen unit. */
    public static float distanceFromKm(Context c, float km) {
        return miles(c) ? kmToMi(km) : km;
    }

    /** Typed distance in the chosen unit, back to kilometres (0 if empty or invalid). */
    public static float distanceToKm(Context c, String text) {
        float v = parseNumber(text);
        if (Float.isNaN(v)) return 0f;
        return miles(c) ? miToKm(v) : v;
    }

    public static String formatDistance(Context c, float km) {
        return format(distanceFromKm(c, km), 2);
    }
}
