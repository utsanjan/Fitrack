package com.easyfitness.utils;

import static org.junit.Assert.assertEquals;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.text.ParseException;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

/** Reading and writing dates: dates are stored as midnight GMT, shown in the locale's medium format. */
public class DateConverterTest {
    private Locale savedLocale;
    private TimeZone savedZone;

    @Before
    public void setUp() {
        savedLocale = Locale.getDefault();
        savedZone = TimeZone.getDefault();
        // A zone far from GMT catches any code that mixes local time and GMT.
        TimeZone.setDefault(TimeZone.getTimeZone("Pacific/Kiritimati"));
    }

    @After
    public void tearDown() {
        Locale.setDefault(savedLocale);
        TimeZone.setDefault(savedZone);
    }

    private static Date gmt(int year, int month1, int day) {
        Calendar c = Calendar.getInstance(TimeZone.getTimeZone("GMT"));
        c.clear();
        c.set(year, month1 - 1, day);
        return c.getTime();
    }

    @Test
    public void readsOldDayMonthYearDates() throws ParseException {
        Locale.setDefault(Locale.US);
        assertEquals(gmt(2026, 12, 8), DateConverter.parseDisplayDate("08/12/2026"));
        assertEquals(gmt(2019, 1, 31), DateConverter.parseDisplayDate("31/01/2019"));
    }

    @Test
    public void displayedDatesReadBackToTheSameDay() throws ParseException {
        for (Locale locale : new Locale[]{Locale.US, Locale.UK, Locale.FRANCE, Locale.GERMANY}) {
            Locale.setDefault(locale);
            String shown = DateConverter.dateToString(2026, 12, 8);
            assertEquals(locale + " \"" + shown + "\"", gmt(2026, 12, 8), DateConverter.parseDisplayDate(shown));
        }
    }

    @Test
    public void todayIsTheLocalDateNotTheGmtDate() {
        // Kiritimati is GMT+14: for 14 hours a day its date differs from GMT's. The rest timer relies on this.
        Locale.setDefault(Locale.US);
        Calendar local = Calendar.getInstance();
        String expected = DateConverter.dateToString(local.get(Calendar.YEAR), local.get(Calendar.MONTH) + 1, local.get(Calendar.DAY_OF_MONTH));
        assertEquals(expected, DateConverter.currentDate());
    }

    @Test
    public void unreadableDatesFallBackToEpoch() {
        Locale.setDefault(Locale.US);
        assertEquals(new Date(0L), DateConverter.editToDate("not a date"));
    }

    @Test
    public void databaseFormatRoundTrips() {
        Date d = gmt(2024, 2, 29);
        assertEquals("2024-02-29", DateConverter.dateToDBDateStr(d));
        assertEquals(d, DateConverter.DBDateStrToDate("2024-02-29"));
    }
}
