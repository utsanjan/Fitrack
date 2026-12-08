package com.easyfitness.DAO;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;

/* loaded from: classes.dex */
public class DAOBase {
    private SQLiteDatabase database;
    private DatabaseHelper dbHelper;

    public DAOBase(Context context) {
        this.dbHelper = DatabaseHelper.getInstance(context);
    }

    public SQLiteDatabase open() {
        SQLiteDatabase writableDatabase = this.dbHelper.getWritableDatabase();
        this.database = writableDatabase;
        return writableDatabase;
    }

    public SQLiteDatabase getWritableDatabase() {
        SQLiteDatabase writableDatabase = this.dbHelper.getWritableDatabase();
        this.database = writableDatabase;
        return writableDatabase;
    }

    public SQLiteDatabase getReadableDatabase() {
        SQLiteDatabase readableDatabase = this.dbHelper.getReadableDatabase();
        this.database = readableDatabase;
        return readableDatabase;
    }

    /**
     * No-op. The helper is a process-wide singleton shared by every DAO and thread; closing it here
     * made other screens (or a background import/export) fail with "connection pool has been closed".
     * SQLite releases it when the process ends.
     */
    public void close() {
    }
}
