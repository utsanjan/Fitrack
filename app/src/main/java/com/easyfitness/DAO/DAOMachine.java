package com.easyfitness.DAO;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import java.util.ArrayList;
import java.util.List;

/* loaded from: classes.dex */
public class DAOMachine extends DAOBase {
    public static final String BODYPARTS = "bodyparts";
    public static final String DESCRIPTION = "description";
    public static final String FAVORITES = "favorites";
    public static final String KEY = "_id";
    public static final String NAME = "name";
    public static final String PICTURE = "picture";
    public static final String TABLE_CREATE = "CREATE TABLE EFmachines (_id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT, description TEXT, type INTEGER, bodyparts TEXT, picture TEXT, favorites INTEGER);";
    public static final String TABLE_CREATE_5 = "CREATE TABLE EFmachines (_id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT, description TEXT, type INTEGER);";
    public static final String TABLE_DROP = "DROP TABLE IF EXISTS EFmachines;";
    public static final String TABLE_NAME = "EFmachines";
    public static final String TYPE = "type";
    public static final int TYPE_CARDIO = 1;
    public static final int TYPE_FONTE = 0;
    private Cursor mCursor;
    private Profile mProfile;

    public DAOMachine(Context context) {
        super(context);
        this.mProfile = null;
        this.mCursor = null;
    }

    public long addMachine(String str, String str2, int i, String str3, boolean z) {
        ContentValues contentValues = new ContentValues();
        contentValues.put("name", str);
        contentValues.put(DESCRIPTION, str2);
        contentValues.put("type", Integer.valueOf(i));
        contentValues.put(PICTURE, str3);
        contentValues.put(FAVORITES, Boolean.valueOf(z));
        long insert = getWritableDatabase().insert(TABLE_NAME, null, contentValues);
        close();
        return insert;
    }

    public Machine getMachine(long j) {
        SQLiteDatabase readableDatabase = getReadableDatabase();
        this.mCursor = null;
        Cursor query = readableDatabase.query(TABLE_NAME, new String[]{"_id", "name", DESCRIPTION, "type", BODYPARTS, PICTURE, FAVORITES}, "_id=?", new String[]{String.valueOf(j)}, null, null, null, null);
        this.mCursor = query;
        if (query != null) {
            query.moveToFirst();
        }
        if (this.mCursor.getCount() == 0) {
            return null;
        }
        Machine machine = new Machine(this.mCursor.getString(1), this.mCursor.getString(2), this.mCursor.getInt(3), this.mCursor.getString(4), this.mCursor.getString(5), Boolean.valueOf(this.mCursor.getInt(6) == 1));
        machine.setId(this.mCursor.getLong(0));
        this.mCursor.close();
        close();
        return machine;
    }

    public Machine getMachine(String str) {
        SQLiteDatabase readableDatabase = getReadableDatabase();
        this.mCursor = null;
        Cursor query = readableDatabase.query(TABLE_NAME, new String[]{"_id", "name", DESCRIPTION, "type", BODYPARTS, PICTURE, FAVORITES}, "name=?", new String[]{str}, null, null, null, null);
        this.mCursor = query;
        if (query != null) {
            query.moveToFirst();
        }
        if (this.mCursor.getCount() == 0) {
            return null;
        }
        Machine machine = new Machine(this.mCursor.getString(1), this.mCursor.getString(2), this.mCursor.getInt(3), this.mCursor.getString(4), this.mCursor.getString(5), Boolean.valueOf(this.mCursor.getInt(6) == 1));
        machine.setId(this.mCursor.getLong(0));
        this.mCursor.close();
        close();
        return machine;
    }

    public boolean machineExists(String str) {
        return getMachine(str) != null;
    }

    private ArrayList<Machine> getMachineList(String str) {
        ArrayList<Machine> arrayList = new ArrayList<>();
        SQLiteDatabase readableDatabase = getReadableDatabase();
        this.mCursor = null;
        Cursor rawQuery = readableDatabase.rawQuery(str, null);
        this.mCursor = rawQuery;
        if (rawQuery.moveToFirst()) {
            do {
                Machine machine = new Machine(this.mCursor.getString(1), this.mCursor.getString(2), this.mCursor.getInt(3), this.mCursor.getString(4), this.mCursor.getString(5), Boolean.valueOf(this.mCursor.getInt(6) == 1));
                machine.setId(this.mCursor.getLong(0));
                arrayList.add(machine);
            } while (this.mCursor.moveToNext());
        }
        return arrayList;
    }

    private Cursor getMachineListCursor(String str) {
        new ArrayList();
        return getReadableDatabase().rawQuery(str, null);
    }

    public Cursor getCursor() {
        return this.mCursor;
    }

    public void closeCursor() {
        this.mCursor.close();
    }

    public Cursor getAllMachines() {
        return getMachineListCursor("SELECT  * FROM EFmachines ORDER BY favorites DESC,name COLLATE NOCASE ASC");
    }

    public Cursor getAllMachines(int i) {
        return getMachineListCursor("SELECT  * FROM EFmachines WHERE type=" + i + " ORDER BY " + FAVORITES + " DESC,name COLLATE NOCASE ASC");
    }

    public Cursor getFilteredMachines(CharSequence charSequence) {
        return getMachineListCursor("SELECT  * FROM EFmachines WHERE name LIKE '%" + ((Object) charSequence) + "%'  ORDER BY " + FAVORITES + " DESC,name ASC");
    }

    public void deleteAllEmptyExercises() {
        SQLiteDatabase writableDatabase = getWritableDatabase();
        writableDatabase.delete(TABLE_NAME, "name = ?", new String[]{""});
        // The database is a process-wide singleton: keep it open (closing it breaks concurrent users).
    }

    public ArrayList<Machine> getAllMachinesArray() {
        return getMachineList("SELECT  * FROM EFmachines ORDER BY favorites DESC,name COLLATE NOCASE ASC");
    }

    public List<Machine> getAllMachines(List<Long> list) {
        return getMachineList("SELECT  * FROM EFmachines WHERE _id in " + list.toString().replace('[', '(').replace(']', ')') + " ORDER BY " + FAVORITES + " DESC,name COLLATE NOCASE ASC");
    }

    public String[] getAllMachinesName() {
        SQLiteDatabase readableDatabase = getReadableDatabase();
        this.mCursor = null;
        Cursor rawQuery = readableDatabase.rawQuery("SELECT DISTINCT  name FROM EFmachines ORDER BY name COLLATE NOCASE ASC", null);
        this.mCursor = rawQuery;
        String[] strArr = new String[rawQuery.getCount()];
        if (this.mCursor.moveToFirst()) {
            int i = 0;
            do {
                strArr[i] = this.mCursor.getString(0);
                i++;
            } while (this.mCursor.moveToNext());
        }
        this.mCursor.close();
        close();
        return strArr;
    }

    public int updateMachine(Machine machine) {
        SQLiteDatabase writableDatabase = getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put("name", machine.getName());
        contentValues.put(DESCRIPTION, machine.getDescription());
        contentValues.put("type", Integer.valueOf(machine.getType()));
        contentValues.put(BODYPARTS, machine.getBodyParts());
        contentValues.put(PICTURE, machine.getPicture());
        if (machine.getFavorite().booleanValue()) {
            contentValues.put(FAVORITES, (Integer) 1);
        } else {
            contentValues.put(FAVORITES, (Integer) 0);
        }
        return writableDatabase.update(TABLE_NAME, contentValues, "_id = ?", new String[]{String.valueOf(machine.getId())});
    }

    public void delete(Machine machine) {
        if (machine != null) {
            SQLiteDatabase writableDatabase = getWritableDatabase();
            writableDatabase.delete(TABLE_NAME, "_id = ?", new String[]{String.valueOf(machine.getId())});
            // The database is a process-wide singleton: keep it open (closing it breaks concurrent users).
        }
    }

    public void delete(long j) {
        SQLiteDatabase writableDatabase = getWritableDatabase();
        writableDatabase.delete(TABLE_NAME, "_id = ?", new String[]{String.valueOf(j)});
        // The database is a process-wide singleton: keep it open (closing it breaks concurrent users).
    }

    public int getCount() {
        open();
        Cursor rawQuery = getReadableDatabase().rawQuery("SELECT  * FROM EFmachines", null);
        int count = rawQuery.getCount();
        rawQuery.close();
        close();
        return count;
    }

    public void populate() {
        addMachine("Dev Couche", "Developper couche : blabla ", 0, "", true);
        addMachine("Biceps", "Developper couche : blabla ", 0, "", false);
    }
}
