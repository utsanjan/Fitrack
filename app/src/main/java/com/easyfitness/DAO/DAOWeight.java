package com.easyfitness.DAO;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.TimeZone;

/* loaded from: classes.dex */
public class DAOWeight extends DAOBase {
    public static final String DATE = "date";
    public static final String KEY = "_id";
    public static final String POIDS = "poids";
    public static final String PROFIL_KEY = "profil_id";
    public static final String TABLE_CREATE = "CREATE TABLE EFweight (_id INTEGER PRIMARY KEY AUTOINCREMENT, date DATE, poids REAL , profil_id INTEGER);";
    public static final String TABLE_DROP = "DROP TABLE IF EXISTS EFweight;";
    public static final String TABLE_NAME = "EFweight";
    private Cursor mCursor;
    private Profile mProfile;

    public DAOWeight(Context context) {
        super(context);
        this.mProfile = null;
        this.mCursor = null;
    }

    public void setProfil(Profile profile) {
        this.mProfile = profile;
    }

    public void addWeight(Date date, float f, Profile profile) {
        SQLiteDatabase writableDatabase = getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat(DAOUtils.DATE_FORMAT);
        simpleDateFormat.setTimeZone(TimeZone.getTimeZone("GMT"));
        contentValues.put("date", simpleDateFormat.format(date));
        contentValues.put("poids", Float.valueOf(f));
        contentValues.put("profil_id", Long.valueOf(profile.getId()));
        writableDatabase.insert(TABLE_NAME, null, contentValues);
        // The database is a process-wide singleton: keep it open (closing it breaks concurrent users).
    }

    private ProfileWeight getMeasure(long j) {
        Date date;
        SQLiteDatabase readableDatabase = getReadableDatabase();
        this.mCursor = null;
        Cursor query = readableDatabase.query(TABLE_NAME, new String[]{"_id", "date", "poids", "profil_id"}, "_id=?", new String[]{String.valueOf(j)}, null, null, null, null);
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
        ProfileWeight profileWeight = new ProfileWeight(this.mCursor.getLong(0), date, this.mCursor.getFloat(2), this.mCursor.getLong(3));
        // The database is a process-wide singleton: keep it open (closing it breaks concurrent users).
        return profileWeight;
    }

    public ProfileWeight getLastMeasure() {
        Date date;
        SQLiteDatabase readableDatabase = getReadableDatabase();
        this.mCursor = null;
        Cursor query = readableDatabase.query(TABLE_NAME, new String[]{"_id", "date", "poids", "profil_id"}, "profil_id=?", new String[]{String.valueOf(this.mProfile.getId())}, null, null, "date desc, _id desc", null);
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
        ProfileWeight profileWeight = new ProfileWeight(this.mCursor.getLong(0), date, this.mCursor.getFloat(2), this.mCursor.getLong(3));
        // The database is a process-wide singleton: keep it open (closing it breaks concurrent users).
        return profileWeight;
    }

    private List<ProfileWeight> getMeasuresList(String str) {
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
                arrayList.add(new ProfileWeight(this.mCursor.getLong(0), date, this.mCursor.getFloat(2), this.mCursor.getLong(3)));
            } while (this.mCursor.moveToNext());
        }
        return arrayList;
    }

    public Cursor GetCursor() {
        return this.mCursor;
    }

    public List<ProfileWeight> getWeightList(Profile profile) {
        return getMeasuresList("SELECT * FROM EFweight WHERE profil_id=" + profile.getId() + " GROUP BY date ORDER BY date(date) DESC");
    }

    public int updateMeasure(ProfileWeight profileWeight) {
        SQLiteDatabase writableDatabase = getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put("date", profileWeight.getDate().toString());
        contentValues.put("poids", Float.valueOf(profileWeight.getWeight()));
        contentValues.put("profil_id", Long.valueOf(profileWeight.getProfilId()));
        return writableDatabase.update(TABLE_NAME, contentValues, "_id = ?", new String[]{String.valueOf(profileWeight.getId())});
    }

    public void deleteMeasure(ProfileWeight profileWeight) {
        deleteMeasure(profileWeight.getId());
    }

    public void deleteMeasure(long j) {
        getWritableDatabase().delete(TABLE_NAME, "_id = ?", new String[]{String.valueOf(j)});
    }

    public int getCount() {
        open();
        Cursor rawQuery = getReadableDatabase().rawQuery("SELECT  * FROM EFweight", null);
        int count = rawQuery.getCount();
        rawQuery.close();
        close();
        return count;
    }

    public List<ProfileWeight> getAllRecords() {
        return getMeasuresList("SELECT * FROM EFweight");
    }

    public void populate() {
        Date date = new Date();
        for (int i = 1; i <= 5; i++) {
            date.setTime(date.getTime() + (i * 1000 * 60 * 60 * 24 * 2));
            addWeight(date, i, this.mProfile);
        }
    }
}
