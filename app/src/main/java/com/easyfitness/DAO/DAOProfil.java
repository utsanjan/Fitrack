package com.easyfitness.DAO;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import com.easyfitness.DAO.bodymeasures.BodyMeasure;
import com.easyfitness.DAO.bodymeasures.DAOBodyMeasure;
import com.easyfitness.utils.DateConverter;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/* loaded from: classes.dex */
public class DAOProfil extends DAOBase {
    public static final String BIRTHDAY = "birthday";
    public static final String CREATIONDATE = "creationdate";
    public static final String GENDER = "gender";
    public static final String KEY = "_id";
    public static final String NAME = "name";
    public static final String PHOTO = "photo";
    public static final String SIZE = "size";
    public static final String TABLE_CREATE = "CREATE TABLE EFprofil (_id INTEGER PRIMARY KEY AUTOINCREMENT, creationdate DATE, name TEXT, size INTEGER, birthday DATE, photo TEXT, gender INTEGER);";
    public static final String TABLE_DROP = "DROP TABLE IF EXISTS EFprofil;";
    public static final String TABLE_NAME = "EFprofil";
    private Cursor mCursor;

    public DAOProfil(Context context) {
        super(context);
        this.mCursor = null;
    }

    public void addProfil(Profile profile) {
        if (getProfil(profile.getName()) != null) {
            return;
        }
        SQLiteDatabase writableDatabase = getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put(CREATIONDATE, DateConverter.dateToDBDateStr(new Date()));
        contentValues.put("name", profile.getName());
        contentValues.put(BIRTHDAY, DateConverter.dateToDBDateStr(profile.getBirthday()));
        contentValues.put(SIZE, Integer.valueOf(profile.getSize()));
        contentValues.put(PHOTO, profile.getPhoto());
        contentValues.put(GENDER, Integer.valueOf(profile.getGender()));
        writableDatabase.insert(TABLE_NAME, null, contentValues);
        close();
    }

    public void addProfil(String str) {
        if (getProfil(str) != null) {
            return;
        }
        SQLiteDatabase writableDatabase = getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put(CREATIONDATE, DateConverter.dateToDBDateStr(new Date()));
        contentValues.put("name", str);
        writableDatabase.insert(TABLE_NAME, null, contentValues);
        close();
    }

    public Profile getProfil(long j) {
        Date date;
        SQLiteDatabase readableDatabase = getReadableDatabase();
        Cursor cursor = this.mCursor;
        if (cursor != null) {
            cursor.close();
        }
        this.mCursor = null;
        Cursor query = readableDatabase.query(TABLE_NAME, new String[]{"_id", CREATIONDATE, "name", SIZE, BIRTHDAY, PHOTO, GENDER}, "_id=?", new String[]{String.valueOf(j)}, null, null, null, null);
        this.mCursor = query;
        if (query != null && query.getCount() > 0) {
            this.mCursor.moveToFirst();
            Cursor cursor2 = this.mCursor;
            long j2 = cursor2.getLong(cursor2.getColumnIndex("_id"));
            Cursor cursor3 = this.mCursor;
            Date DBDateStrToDate = DateConverter.DBDateStrToDate(cursor3.getString(cursor3.getColumnIndex(CREATIONDATE)));
            Cursor cursor4 = this.mCursor;
            String string = cursor4.getString(cursor4.getColumnIndex("name"));
            Cursor cursor5 = this.mCursor;
            int i = cursor5.getInt(cursor5.getColumnIndex(SIZE));
            Cursor cursor6 = this.mCursor;
            if (cursor6.getString(cursor6.getColumnIndex(BIRTHDAY)) != null) {
                Cursor cursor7 = this.mCursor;
                date = DateConverter.DBDateStrToDate(cursor7.getString(cursor7.getColumnIndex(BIRTHDAY)));
            } else {
                date = new Date(0L);
            }
            Date date2 = date;
            Cursor cursor8 = this.mCursor;
            String string2 = cursor8.getString(cursor8.getColumnIndex(PHOTO));
            Cursor cursor9 = this.mCursor;
            Profile profile = new Profile(j2, DBDateStrToDate, string, i, date2, string2, cursor9.getInt(cursor9.getColumnIndex(GENDER)));
            this.mCursor.close();
            close();
            return profile;
        }
        this.mCursor.close();
        close();
        return null;
    }

    public Profile getProfil(String str) {
        Date date;
        SQLiteDatabase readableDatabase = getReadableDatabase();
        Cursor cursor = this.mCursor;
        if (cursor != null) {
            cursor.close();
        }
        this.mCursor = null;
        Cursor query = readableDatabase.query(TABLE_NAME, new String[]{"_id", CREATIONDATE, "name", SIZE, BIRTHDAY, PHOTO, GENDER}, "name=?", new String[]{str}, null, null, null, null);
        this.mCursor = query;
        if (query != null && query.getCount() > 0) {
            this.mCursor.moveToFirst();
            Cursor cursor2 = this.mCursor;
            long j = cursor2.getLong(cursor2.getColumnIndex("_id"));
            Cursor cursor3 = this.mCursor;
            Date DBDateStrToDate = DateConverter.DBDateStrToDate(cursor3.getString(cursor3.getColumnIndex(CREATIONDATE)));
            Cursor cursor4 = this.mCursor;
            String string = cursor4.getString(cursor4.getColumnIndex("name"));
            Cursor cursor5 = this.mCursor;
            int i = cursor5.getInt(cursor5.getColumnIndex(SIZE));
            Cursor cursor6 = this.mCursor;
            if (cursor6.getString(cursor6.getColumnIndex(BIRTHDAY)) != null) {
                Cursor cursor7 = this.mCursor;
                date = DateConverter.DBDateStrToDate(cursor7.getString(cursor7.getColumnIndex(BIRTHDAY)));
            } else {
                date = new Date(0L);
            }
            Date date2 = date;
            Cursor cursor8 = this.mCursor;
            String string2 = cursor8.getString(cursor8.getColumnIndex(PHOTO));
            Cursor cursor9 = this.mCursor;
            Profile profile = new Profile(j, DBDateStrToDate, string, i, date2, string2, cursor9.getInt(cursor9.getColumnIndex(GENDER)));
            this.mCursor.close();
            close();
            return profile;
        }
        close();
        return null;
    }

    public List<Profile> getProfilsList(String str) {
        Date date;
        ArrayList arrayList = new ArrayList();
        SQLiteDatabase readableDatabase = getReadableDatabase();
        this.mCursor = null;
        Cursor rawQuery = readableDatabase.rawQuery(str, null);
        this.mCursor = rawQuery;
        if (rawQuery.moveToFirst()) {
            do {
                Cursor cursor = this.mCursor;
                long j = cursor.getLong(cursor.getColumnIndex("_id"));
                Cursor cursor2 = this.mCursor;
                Date DBDateStrToDate = DateConverter.DBDateStrToDate(cursor2.getString(cursor2.getColumnIndex(CREATIONDATE)));
                Cursor cursor3 = this.mCursor;
                String string = cursor3.getString(cursor3.getColumnIndex("name"));
                Cursor cursor4 = this.mCursor;
                int i = cursor4.getInt(cursor4.getColumnIndex(SIZE));
                Cursor cursor5 = this.mCursor;
                if (cursor5.getString(cursor5.getColumnIndex(BIRTHDAY)) != null) {
                    Cursor cursor6 = this.mCursor;
                    date = DateConverter.DBDateStrToDate(cursor6.getString(cursor6.getColumnIndex(BIRTHDAY)));
                } else {
                    date = new Date(0L);
                }
                Date date2 = date;
                Cursor cursor7 = this.mCursor;
                String string2 = cursor7.getString(cursor7.getColumnIndex(PHOTO));
                Cursor cursor8 = this.mCursor;
                arrayList.add(new Profile(j, DBDateStrToDate, string, i, date2, string2, cursor8.getInt(cursor8.getColumnIndex(GENDER))));
            } while (this.mCursor.moveToNext());
        }
        close();
        return arrayList;
    }

    public Cursor GetCursor() {
        return this.mCursor;
    }

    public List<Profile> getAllProfils() {
        return getProfilsList("SELECT  * FROM EFprofil ORDER BY _id DESC");
    }

    public List<Profile> getTop10Profils() {
        return getProfilsList("SELECT TOP 10 * FROM EFprofil ORDER BY _id DESC");
    }

    public String[] getAllProfil() {
        SQLiteDatabase readableDatabase = getReadableDatabase();
        this.mCursor = null;
        Cursor rawQuery = readableDatabase.rawQuery("SELECT DISTINCT  name FROM EFprofil ORDER BY name ASC", null);
        this.mCursor = rawQuery;
        String[] strArr = new String[rawQuery.getCount()];
        if (this.mCursor.moveToFirst()) {
            int i = 0;
            do {
                strArr[i] = this.mCursor.getString(0);
                i++;
            } while (this.mCursor.moveToNext());
        }
        close();
        return strArr;
    }

    public Profile getLastProfil() {
        SQLiteDatabase readableDatabase = getReadableDatabase();
        this.mCursor = null;
        Cursor rawQuery = readableDatabase.rawQuery("SELECT MAX(_id) FROM EFprofil", null);
        this.mCursor = rawQuery;
        rawQuery.moveToFirst();
        Profile profil = getProfil(Long.parseLong(this.mCursor.getString(0)));
        this.mCursor.close();
        close();
        return profil;
    }

    public int updateProfile(Profile profile) {
        SQLiteDatabase writableDatabase = getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put(CREATIONDATE, DateConverter.dateToDBDateStr(profile.getCreationDate()));
        contentValues.put("name", profile.getName());
        contentValues.put(BIRTHDAY, DateConverter.dateToDBDateStr(profile.getBirthday()));
        contentValues.put(SIZE, Integer.valueOf(profile.getSize()));
        contentValues.put(PHOTO, profile.getPhoto());
        contentValues.put(GENDER, Integer.valueOf(profile.getGender()));
        return writableDatabase.update(TABLE_NAME, contentValues, "_id = ?", new String[]{String.valueOf(profile.getId())});
    }

    public void deleteProfil(Profile profile) {
        deleteProfil(profile.getId());
    }

    public void deleteProfil(long j) {
        open();
        DAOWeight dAOWeight = new DAOWeight(null);
        List<ProfileWeight> weightList = dAOWeight.getWeightList(getProfil(j));
        for (int i = 0; i < weightList.size(); i++) {
            dAOWeight.deleteMeasure(weightList.get(i).getId());
        }
        DAOBodyMeasure dAOBodyMeasure = new DAOBodyMeasure(null);
        List<BodyMeasure> bodyMeasuresList = dAOBodyMeasure.getBodyMeasuresList(getProfil(j));
        for (int i2 = 0; i2 < bodyMeasuresList.size(); i2++) {
            dAOBodyMeasure.deleteMeasure(bodyMeasuresList.get(i2).getId());
        }
        getWritableDatabase().delete(TABLE_NAME, "_id = ?", new String[]{String.valueOf(j)});
        close();
    }

    public int getCount() {
        open();
        Cursor rawQuery = getReadableDatabase().rawQuery("SELECT  * FROM EFprofil", null);
        int count = rawQuery.getCount();
        rawQuery.close();
        close();
        return count;
    }

    public void populate() {
        Date date = new Date();
        Date newDate = DateConverter.getNewDate();
        addProfil(new Profile(0L, date, "Champignon", 120, newDate, null, 0));
        addProfil(new Profile(0L, date, "Musclor", 150, newDate, null, 0));
    }
}
