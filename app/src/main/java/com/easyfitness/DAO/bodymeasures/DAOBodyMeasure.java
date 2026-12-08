package com.easyfitness.DAO.bodymeasures;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import com.easyfitness.DAO.DAOBase;
import com.easyfitness.DAO.DAOUtils;
import com.easyfitness.DAO.Profile;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.TimeZone;

/* loaded from: classes.dex */
public class DAOBodyMeasure extends DAOBase {
    public static final String BODYPART_KEY = "bodypart_id";
    public static final String DATE = "date";
    public static final String KEY = "_id";
    public static final String MEASURE = "mesure";
    public static final String PROFIL_KEY = "profil_id";
    public static final String TABLE_CREATE = "CREATE TABLE EFbodymeasures (_id INTEGER PRIMARY KEY AUTOINCREMENT, date DATE, bodypart_id INTEGER, mesure REAL , profil_id INTEGER, unit INTEGER);";
    public static final String TABLE_DROP = "DROP TABLE IF EXISTS EFbodymeasures;";
    public static final String TABLE_NAME = "EFbodymeasures";
    public static final String UNIT = "unit";
    private Cursor mCursor;
    private Profile mProfile;

    public DAOBodyMeasure(Context context) {
        super(context);
        this.mProfile = null;
        this.mCursor = null;
    }

    public void setProfil(Profile profile) {
        this.mProfile = profile;
    }

    public void addBodyMeasure(Date date, int i, float f, long j) {
        SQLiteDatabase writableDatabase = getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat(DAOUtils.DATE_FORMAT);
        simpleDateFormat.setTimeZone(TimeZone.getTimeZone("GMT"));
        contentValues.put("date", simpleDateFormat.format(date));
        contentValues.put(BODYPART_KEY, Integer.valueOf(i));
        contentValues.put(MEASURE, Float.valueOf(f));
        contentValues.put("profil_id", Long.valueOf(j));
        writableDatabase.insert(TABLE_NAME, null, contentValues);
        // The database is a process-wide singleton: keep it open (closing it breaks concurrent users).
    }

    private BodyMeasure getMeasure(long j) {
        Date date;
        SQLiteDatabase readableDatabase = getReadableDatabase();
        this.mCursor = null;
        Cursor query = readableDatabase.query(TABLE_NAME, new String[]{"_id", "date", BODYPART_KEY, MEASURE, "profil_id"}, "_id=?", new String[]{String.valueOf(j)}, null, null, null, null);
        this.mCursor = query;
        if (query != null) {
            query.moveToFirst();
        }
        try {
            SimpleDateFormat simpleDateFormat = new SimpleDateFormat(DAOUtils.DATE_FORMAT);
            simpleDateFormat.setTimeZone(TimeZone.getTimeZone("GMT"));
            date = simpleDateFormat.parse(this.mCursor.getString(1));
        } catch (ParseException e) {
            e.printStackTrace();
            date = new Date();
        }
        BodyMeasure bodyMeasure = new BodyMeasure(this.mCursor.getLong(0), date, this.mCursor.getInt(2), this.mCursor.getFloat(3), this.mCursor.getLong(4));
        // The database is a process-wide singleton: keep it open (closing it breaks concurrent users).
        return bodyMeasure;
    }

    private List<BodyMeasure> getMeasuresList(String str) {
        Date date;
        ArrayList arrayList = new ArrayList();
        SQLiteDatabase readableDatabase = getReadableDatabase();
        this.mCursor = null;
        Cursor rawQuery = readableDatabase.rawQuery(str, null);
        this.mCursor = rawQuery;
        if (rawQuery.moveToFirst()) {
            do {
                try {
                    SimpleDateFormat simpleDateFormat = new SimpleDateFormat(DAOUtils.DATE_FORMAT);
                    simpleDateFormat.setTimeZone(TimeZone.getTimeZone("GMT"));
                    date = simpleDateFormat.parse(this.mCursor.getString(1));
                } catch (ParseException e) {
                    e.printStackTrace();
                    date = new Date();
                }
                arrayList.add(new BodyMeasure(this.mCursor.getLong(0), date, this.mCursor.getInt(2), this.mCursor.getFloat(3), this.mCursor.getLong(4)));
            } while (this.mCursor.moveToNext());
        }
        return arrayList;
    }

    public Cursor getCursor() {
        return this.mCursor;
    }

    public List<BodyMeasure> getBodyPartMeasuresList(long j, Profile profile) {
        return getMeasuresList("SELECT * FROM EFbodymeasures WHERE bodypart_id=" + j + " AND profil_id=" + profile.getId() + " GROUP BY date ORDER BY date(date) DESC");
    }

    public List<BodyMeasure> getBodyMeasuresList(Profile profile) {
        return getMeasuresList("SELECT * FROM EFbodymeasures WHERE profil_id=" + profile.getId() + " ORDER BY date(date) DESC");
    }

    public BodyMeasure getLastBodyMeasures(long j, Profile profile) {
        String str = "SELECT * FROM EFbodymeasures WHERE bodypart_id=" + j + " AND profil_id=" + profile.getId() + " GROUP BY date ORDER BY date(date) DESC";
        if (getMeasuresList(str).size() <= 0) {
            return null;
        }
        return getMeasuresList(str).get(0);
    }

    public int updateMeasure(BodyMeasure bodyMeasure) {
        SQLiteDatabase writableDatabase = getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat(DAOUtils.DATE_FORMAT);
        simpleDateFormat.setTimeZone(TimeZone.getTimeZone("GMT"));
        contentValues.put("date", simpleDateFormat.format(bodyMeasure.getDate()));
        contentValues.put(BODYPART_KEY, Integer.valueOf(bodyMeasure.getBodyPartID()));
        contentValues.put(MEASURE, Float.valueOf(bodyMeasure.getBodyMeasure()));
        contentValues.put("profil_id", Long.valueOf(bodyMeasure.getProfileID()));
        return writableDatabase.update(TABLE_NAME, contentValues, "_id = ?", new String[]{String.valueOf(bodyMeasure.getId())});
    }

    public void deleteMeasure(long j) {
        getWritableDatabase().delete(TABLE_NAME, "_id = ?", new String[]{String.valueOf(j)});
    }

    public int getCount() {
        open();
        Cursor rawQuery = getReadableDatabase().rawQuery("SELECT * FROM EFbodymeasures", null);
        int count = rawQuery.getCount();
        rawQuery.close();
        close();
        return count;
    }

    public void populate() {
        Date date = new Date();
        for (int i = 1; i <= 5; i++) {
            date.setTime(date.getTime() + (i * 1000 * 60 * 60 * 24 * 2));
        }
    }
}
