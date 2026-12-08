package com.easyfitness.DAO;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import java.util.ArrayList;
import java.util.List;

/* loaded from: classes.dex */
public class DAOFavorites extends DAOBase {
    public static final String KEY = "_id";
    public static final String MACHINE_KEY = "machine_id";
    public static final String PROFIL_KEY = "profil_id";
    public static final String TABLE_CREATE = "CREATE TABLE EFfavorites (profil_id INTEGER, machine_id INTEGER);";
    public static final String TABLE_DROP = "DROP TABLE IF EXISTS EFfavorites;";
    public static final String TABLE_NAME = "EFfavorites";
    private Cursor mCursor;

    public DAOFavorites(Context context) {
        super(context);
        this.mCursor = null;
    }

    public void addFavorite(Machine machine, Profile profile) {
        SQLiteDatabase writableDatabase = getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put("machine_id", Long.valueOf(machine.getId()));
        contentValues.put("profil_id", Long.valueOf(profile.getId()));
        writableDatabase.insert(TABLE_NAME, null, contentValues);
        // The database is a process-wide singleton: keep it open (closing it breaks concurrent users).
    }

    public void deleteFavorite(long j, Profile profile) {
        getWritableDatabase().delete(TABLE_NAME, "machine_id = ? AND profil_id = ?", new String[]{String.valueOf(j), String.valueOf(profile.getId())});
    }

    private List<Long> getFavoritesList(String str) {
        ArrayList arrayList = new ArrayList();
        SQLiteDatabase readableDatabase = getReadableDatabase();
        this.mCursor = null;
        Cursor rawQuery = readableDatabase.rawQuery(str, null);
        this.mCursor = rawQuery;
        if (rawQuery.moveToFirst()) {
            do {
                arrayList.add(Long.valueOf(this.mCursor.getLong(0)));
            } while (this.mCursor.moveToNext());
        }
        return arrayList;
    }

    public boolean isFavorite(long j, long j2) {
        SQLiteDatabase readableDatabase = getReadableDatabase();
        this.mCursor = null;
        Cursor rawQuery = readableDatabase.rawQuery("SELECT machine_id FROM EFfavorites WHERE profil_id=" + j2 + " AND machine_id=" + j, null);
        this.mCursor = rawQuery;
        return rawQuery.moveToFirst() && this.mCursor.getCount() > 0;
    }

    public Cursor GetCursor() {
        return this.mCursor;
    }

    public List<Long> getFavoriteList(Profile profile) {
        return getFavoritesList("SELECT * FROM EFfavorites WHERE profil_id=" + profile.getId());
    }

    public int getCount() {
        open();
        Cursor rawQuery = getReadableDatabase().rawQuery("SELECT  * FROM EFfavorites", null);
        int count = rawQuery.getCount();
        rawQuery.close();
        close();
        return count;
    }
}
