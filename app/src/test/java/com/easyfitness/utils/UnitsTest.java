package com.easyfitness.utils;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import com.easyfitness.DAO.bodymeasures.BodyPart;
import com.easyfitness.utils.Units.MeasureKind;

import org.junit.Test;

/** Unit conversions: a mistake here would quietly store wrong numbers. */
public class UnitsTest {
    private static final float EPS = 0.001f;

    @Test
    public void kilogramsAndPounds() {
        assertEquals(220.462f, Units.kgToLb(100f), EPS);
        assertEquals(45.359f, Units.lbToKg(100f), EPS);
        assertEquals(72.5f, Units.lbToKg(Units.kgToLb(72.5f)), EPS);
    }

    @Test
    public void centimetresAndInches() {
        assertEquals(2.54f, Units.inToCm(1f), EPS);
        assertEquals(70.866f, Units.cmToIn(180f), EPS);
        assertEquals(180f, Units.inToCm(Units.cmToIn(180f)), EPS);
    }

    @Test
    public void kilometresAndMiles() {
        assertEquals(1.609344f, Units.miToKm(1f), EPS);
        assertEquals(3.107f, Units.kmToMi(5f), EPS);
        assertEquals(42.195f, Units.miToKm(Units.kmToMi(42.195f)), EPS);
    }

    @Test
    public void parsesBothDecimalMarks() {
        assertEquals(72.5f, Units.parseNumber("72.5"), EPS);
        assertEquals(72.5f, Units.parseNumber("72,5"), EPS);
        assertEquals(80f, Units.parseNumber("  80 "), EPS);
    }

    @Test
    public void rejectsEmptyAndInvalidInput() {
        assertTrue(Float.isNaN(Units.parseNumber(null)));
        assertTrue(Float.isNaN(Units.parseNumber("")));
        assertTrue(Float.isNaN(Units.parseNumber("   ")));
        assertTrue(Float.isNaN(Units.parseNumber("abc")));
        assertTrue(Float.isNaN(Units.parseNumber("1e999"))); // overflows to infinity
    }

    @Test
    public void formatsWithoutTrailingZeros() {
        assertEquals("72.5", Units.format(72.5f, 1));
        assertEquals("80", Units.format(80f, 1));
        assertEquals("3.11", Units.format(3.10686f, 2));
        assertEquals("4", Units.format(3.6f, 0));
    }

    @Test
    public void bodyPartsMapToTheRightKind() {
        assertEquals(MeasureKind.WEIGHT, Units.kindOf(BodyPart.WEIGHT));
        assertEquals(MeasureKind.PERCENT, Units.kindOf(BodyPart.FAT));
        assertEquals(MeasureKind.PERCENT, Units.kindOf(BodyPart.WATER));
        assertEquals(MeasureKind.PERCENT, Units.kindOf(BodyPart.MUSCLES));
        assertEquals(MeasureKind.PERCENT, Units.kindOf(BodyPart.BONES));
        assertEquals(MeasureKind.LENGTH, Units.kindOf(BodyPart.WAIST));
        assertEquals(MeasureKind.LENGTH, Units.kindOf(BodyPart.LEFTARM));
        assertEquals(MeasureKind.LENGTH, Units.kindOf(BodyPart.NECK));
    }

    @Test
    public void measuresConvertOnlyWhenTheUnitApplies() {
        // Pounds only affect weight; inches only affect lengths; percentages never change.
        assertEquals(176.37f, Units.storedToShown(MeasureKind.WEIGHT, 80f, true, true), 0.01f);
        assertEquals(80f, Units.storedToShown(MeasureKind.WEIGHT, 80f, false, true), EPS);
        assertEquals(31.496f, Units.storedToShown(MeasureKind.LENGTH, 80f, true, true), EPS);
        assertEquals(80f, Units.storedToShown(MeasureKind.LENGTH, 80f, true, false), EPS);
        assertEquals(18f, Units.storedToShown(MeasureKind.PERCENT, 18f, true, true), EPS);
    }

    @Test
    public void measuresRoundTrip() {
        for (MeasureKind kind : MeasureKind.values()) {
            for (boolean pounds : new boolean[]{false, true}) {
                for (boolean inches : new boolean[]{false, true}) {
                    float shown = Units.storedToShown(kind, 73.4f, pounds, inches);
                    assertEquals(kind + " lb=" + pounds + " in=" + inches,
                            73.4f, Units.shownToStored(kind, shown, pounds, inches), EPS);
                }
            }
        }
    }
}
