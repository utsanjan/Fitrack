package com.easyfitness.DAO;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import com.easyfitness.R;
import com.easyfitness.utils.DateConverter;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.TimeZone;

/* loaded from: classes.dex */
public class DAORecord extends DAOBase {
    public static final String DATE = "date";
    public static final String DISTANCE = "distance";
    public static final String DURATION = "duration";
    public static final String EXERCISE = "machine";
    public static final String KEY = "_id";
    public static final String MACHINE_KEY = "machine_id";
    public static final String NOTES = "notes";
    public static final String PROFIL_KEY = "profil_id";
    public static final String REPETITION = "repetition";
    public static final String SERIE = "serie";
    public static final String TABLE_CREATE = "CREATE TABLE EFfontes (_id INTEGER PRIMARY KEY AUTOINCREMENT, date DATE, machine TEXT, serie INTEGER, repetition INTEGER, poids REAL, profil_id INTEGER, unit INTEGER, notes TEXT, machine_id INTEGER,time TEXT,distance REAL, duration TEXT, type INTEGER);";
    public static final String TABLE_DROP = "DROP TABLE IF EXISTS EFfontes;";
    public static final String TABLE_NAME = "EFfontes";
    public static final String TIME = "time";
    public static final String TYPE = "type";
    public static final String UNIT = "unit";
    public static final String WEIGHT = "poids";
    protected Context mContext;
    protected Cursor mCursor;
    protected Profile mProfile;

    public DAORecord(Context context) {
        super(context);
        this.mProfile = null;
        this.mCursor = null;
        this.mContext = context;
    }

    public void setProfile(Profile profile) {
        this.mProfile = profile;
    }

    public Cursor getCursor() {
        return this.mCursor;
    }

    public int getCount() {
        open();
        Cursor rawQuery = getReadableDatabase().rawQuery("SELECT _id FROM EFfontes", null);
        int count = rawQuery.getCount();
        rawQuery.close();
        close();
        return count;
    }

    public long addRecord(Date date, String str, int i, int i2, int i3, float f, Profile profile, int i4, String str2, String str3, float f2, long j) {
        long id;
        ContentValues contentValues = new ContentValues();
        DAOMachine dAOMachine = new DAOMachine(this.mContext);
        if (!dAOMachine.machineExists(str)) {
            id = dAOMachine.addMachine(str, "", i, "", false);
        } else {
            id = dAOMachine.getMachine(str).getId();
        }
        contentValues.put("date", DateConverter.dateToDBDateStr(date));
        contentValues.put(EXERCISE, str);
        contentValues.put(SERIE, Integer.valueOf(i2));
        contentValues.put(REPETITION, Integer.valueOf(i3));
        contentValues.put("poids", Float.valueOf(f));
        contentValues.put("profil_id", Long.valueOf(profile.getId()));
        contentValues.put("unit", Integer.valueOf(i4));
        contentValues.put("notes", str2);
        contentValues.put("machine_id", Long.valueOf(id));
        contentValues.put(TIME, str3);
        contentValues.put("distance", Float.valueOf(f2));
        contentValues.put("duration", Long.valueOf(j));
        contentValues.put("type", Integer.valueOf(i));
        long insert = open().insert(TABLE_NAME, null, contentValues);
        close();
        return insert;
    }

    public void deleteRecord(long j) {
        SQLiteDatabase writableDatabase = getWritableDatabase();
        writableDatabase.delete(TABLE_NAME, "_id = ?", new String[]{String.valueOf(j)});
        // The database is a process-wide singleton: keep it open (closing it breaks concurrent users).
    }

    public IRecord getRecord(long j) {
        Date date;
        long j2;
        IRecord cardio;
        Cursor recordsListCursor = getRecordsListCursor("SELECT  * FROM EFfontes WHERE _id=" + j);
        this.mCursor = recordsListCursor;
        if (!recordsListCursor.moveToFirst()) {
            return null;
        }
        try {
            SimpleDateFormat simpleDateFormat = new SimpleDateFormat(DAOUtils.DATE_FORMAT);
            simpleDateFormat.setTimeZone(TimeZone.getTimeZone("GMT"));
            date = simpleDateFormat.parse(this.mCursor.getString(this.mCursor.getColumnIndex("date")));
        } catch (ParseException e) {
            e.printStackTrace();
            date = new Date();
        }
        Date date2 = date;
        DAOProfil dAOProfil = new DAOProfil(this.mContext);
        Cursor cursor = this.mCursor;
        Profile profil = dAOProfil.getProfil(cursor.getLong(cursor.getColumnIndex("profil_id")));
        DAOMachine dAOMachine = new DAOMachine(this.mContext);
        Cursor cursor2 = this.mCursor;
        if (cursor2.getString(cursor2.getColumnIndex("machine_id")) == null) {
            Cursor cursor3 = this.mCursor;
            j2 = dAOMachine.addMachine(cursor3.getString(cursor3.getColumnIndex(EXERCISE)), "", 0, "", false);
        } else {
            Cursor cursor4 = this.mCursor;
            j2 = cursor4.getLong(cursor4.getColumnIndex("machine_id"));
        }
        long j3 = j2;
        Cursor cursor5 = this.mCursor;
        if (cursor5.getInt(cursor5.getColumnIndex("type")) == 0) {
            Cursor cursor6 = this.mCursor;
            String string = cursor6.getString(cursor6.getColumnIndex(EXERCISE));
            Cursor cursor7 = this.mCursor;
            int i = cursor7.getInt(cursor7.getColumnIndex(SERIE));
            Cursor cursor8 = this.mCursor;
            int i2 = cursor8.getInt(cursor8.getColumnIndex(REPETITION));
            Cursor cursor9 = this.mCursor;
            float f = cursor9.getFloat(cursor9.getColumnIndex("poids"));
            Cursor cursor10 = this.mCursor;
            int i3 = cursor10.getInt(cursor10.getColumnIndex("unit"));
            Cursor cursor11 = this.mCursor;
            String string2 = cursor11.getString(cursor11.getColumnIndex("notes"));
            Cursor cursor12 = this.mCursor;
            cardio = new Fonte(date2, string, i, i2, f, profil, i3, string2, j3, cursor12.getString(cursor12.getColumnIndex(TIME)));
        } else {
            Cursor cursor13 = this.mCursor;
            String string3 = cursor13.getString(cursor13.getColumnIndex(EXERCISE));
            Cursor cursor14 = this.mCursor;
            float f2 = cursor14.getFloat(cursor14.getColumnIndex("distance"));
            Cursor cursor15 = this.mCursor;
            cardio = new Cardio(date2, string3, f2, cursor15.getLong(cursor15.getColumnIndex("duration")), profil);
        }
        Cursor cursor16 = this.mCursor;
        cardio.setId(cursor16.getLong(cursor16.getColumnIndex("_id")));
        return cardio;
    }

    public Cursor getAllRecordByMachines(Profile profile, String str) {
        return getAllRecordByMachines(profile, str, -1);
    }

    public Cursor getAllRecordByMachines(Profile profile, String str, int i) {
        String str2;
        if (i == -1) {
            str2 = "";
        } else {
            str2 = " LIMIT " + i;
        }
        return getRecordsListCursor("SELECT * FROM EFfontes WHERE machine=\"" + str + "\" AND profil_id=" + profile.getId() + " ORDER BY date DESC,_id DESC" + str2);
    }

    public Cursor getAllRecordsByProfile(Profile profile) {
        return getAllRecordsByProfile(profile, -1);
    }

    public Cursor getAllRecordsByProfile(Profile profile, int i) {
        String str;
        if (i == -1) {
            str = "";
        } else {
            str = " LIMIT " + i;
        }
        return getRecordsListCursor("SELECT * FROM EFfontes WHERE profil_id=" + profile.getId() + " ORDER BY date DESC,_id DESC" + str);
    }

    private Cursor getRecordsListCursor(String str) {
        return getReadableDatabase().rawQuery(str, null);
    }

    public List<String> getAllMachinesStrList() {
        return getAllMachinesStrList(null);
    }

    public List<String> getAllMachinesStrList(Profile profile) {
        String str;
        SQLiteDatabase readableDatabase = getReadableDatabase();
        this.mCursor = null;
        if (profile == null) {
            str = "SELECT DISTINCT machine FROM EFfontes ORDER BY machine ASC";
        } else {
            str = "SELECT DISTINCT machine FROM EFfontes  WHERE profil_id=" + profile.getId() + " ORDER BY " + EXERCISE + " ASC";
        }
        Cursor rawQuery = readableDatabase.rawQuery(str, null);
        this.mCursor = rawQuery;
        ArrayList arrayList = new ArrayList(rawQuery.getCount());
        if (this.mCursor.moveToFirst()) {
            do {
                arrayList.add(this.mCursor.getString(0));
            } while (this.mCursor.moveToNext());
        }
        close();
        return arrayList;
    }

    public String[] getAllMachines(Profile profile) {
        SQLiteDatabase readableDatabase = getReadableDatabase();
        this.mCursor = null;
        Cursor rawQuery = readableDatabase.rawQuery("SELECT DISTINCT machine FROM EFfontes  WHERE profil_id=" + profile.getId() + " ORDER BY " + EXERCISE + " ASC", null);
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

    public String[] getAllMachines() {
        SQLiteDatabase readableDatabase = getReadableDatabase();
        this.mCursor = null;
        Cursor rawQuery = readableDatabase.rawQuery("SELECT DISTINCT  machine FROM EFfontes ORDER BY machine ASC", null);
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

    public List<String> getAllDatesList(Profile profile, Machine machine) {
        Date date;
        SQLiteDatabase readableDatabase = getReadableDatabase();
        this.mCursor = null;
        String str = "SELECT DISTINCT date FROM EFfontes";
        if (machine != null) {
            str = "SELECT DISTINCT date FROM EFfontes WHERE machine_id=" + machine.getId();
            if (profile != null) {
                str = str + " AND profil_id=" + profile.getId();
            }
        } else if (profile != null) {
            str = "SELECT DISTINCT date FROM EFfontes WHERE profil_id=" + profile.getId();
        }
        Cursor rawQuery = readableDatabase.rawQuery(str + " ORDER BY date DESC", null);
        this.mCursor = rawQuery;
        ArrayList arrayList = new ArrayList(rawQuery.getCount());
        if (this.mCursor.moveToFirst()) {
            do {
                try {
                    SimpleDateFormat simpleDateFormat = new SimpleDateFormat(DAOUtils.DATE_FORMAT);
                    simpleDateFormat.setTimeZone(TimeZone.getTimeZone("GMT"));
                    date = simpleDateFormat.parse(this.mCursor.getString(0));
                } catch (ParseException e) {
                    e.printStackTrace();
                    date = new Date();
                }
                DateFormat dateFormat = com.easyfitness.utils.DateConverter.displayDateFormat();
                dateFormat.setTimeZone(TimeZone.getTimeZone("GMT"));
                arrayList.add(dateFormat.format(date));
            } while (this.mCursor.moveToNext());
        }
        close();
        return arrayList;
    }

    public Cursor getTop3DatesRecords(Profile profile) {
        if (profile == null) {
            return null;
        }
        return getRecordsListCursor("SELECT * FROM EFfontes WHERE profil_id=" + profile.getId() + " AND date IN (SELECT DISTINCT date FROM " + TABLE_NAME + " WHERE profil_id=" + profile.getId() + " ORDER BY date DESC LIMIT 3) ORDER BY date DESC,_id DESC");
    }

    public Cursor getFilteredRecords(Profile profile, String str, String str2) {
        String str3;
        boolean z = false;
        boolean z2 = (str == null || str.isEmpty() || str.equals(this.mContext.getResources().getText(R.string.all).toString())) ? false : true;
        if (str2 != null && !str2.isEmpty() && !str2.equals(this.mContext.getResources().getText(R.string.all).toString())) {
            z = true;
        }
        if (z2 && z) {
            str3 = "SELECT * FROM EFfontes WHERE machine=\"" + str + "\" AND date=\"" + str2 + "\" AND profil_id=" + profile.getId() + " ORDER BY date DESC,_id DESC";
        } else if (!z2 && z) {
            str3 = "SELECT * FROM EFfontes WHERE date=\"" + str2 + "\" AND profil_id=" + profile.getId() + " ORDER BY date DESC,_id DESC";
        } else if (z2) {
            str3 = "SELECT * FROM EFfontes WHERE machine=\"" + str + "\" AND profil_id=" + profile.getId() + " ORDER BY date DESC,_id DESC";
        } else {
            str3 = "SELECT * FROM EFfontes WHERE profil_id=" + profile.getId() + " ORDER BY date DESC,_id DESC";
        }
        return getRecordsListCursor(str3);
    }

    public IRecord getLastRecord(Profile profile) {
        SQLiteDatabase readableDatabase = getReadableDatabase();
        IRecord iRecord = null;
        this.mCursor = null;
        Cursor rawQuery = readableDatabase.rawQuery("SELECT MAX(_id) FROM EFfontes WHERE profil_id=" + profile.getId(), null);
        this.mCursor = rawQuery;
        if (rawQuery.moveToFirst()) {
            try {
                iRecord = getRecord(this.mCursor.getLong(0));
            } catch (NumberFormatException unused) {
            }
        }
        close();
        return iRecord;
    }

    public IRecord getLastExerciseRecord(long j, Profile profile) {
        String str;
        SQLiteDatabase readableDatabase = getReadableDatabase();
        IRecord iRecord = null;
        this.mCursor = null;
        if (profile == null) {
            str = "SELECT MAX(_id) FROM EFfontes WHERE machine_id=" + j;
        } else {
            str = "SELECT MAX(_id) FROM EFfontes WHERE machine_id=" + j + " AND profil_id=" + profile.getId();
        }
        Cursor rawQuery = readableDatabase.rawQuery(str, null);
        this.mCursor = rawQuery;
        if (rawQuery.moveToFirst()) {
            try {
                iRecord = getRecord(this.mCursor.getLong(0));
            } catch (NumberFormatException unused) {
            }
        }
        close();
        return iRecord;
    }

    public List<IRecord> getAllRecordByMachinesArray(Profile profile, String str) {
        return getAllRecordByMachinesArray(profile, str, -1);
    }

    public List<IRecord> getAllRecordByMachinesArray(Profile profile, String str, int i) {
        String str2;
        if (i == -1) {
            str2 = "";
        } else {
            str2 = " LIMIT " + i;
        }
        return getRecordsList("SELECT * FROM EFfontes WHERE machine=\"" + str + "\" AND profil_id=" + profile.getId() + " ORDER BY date DESC,_id DESC" + str2);
    }

    private List<IRecord> getRecordsList(String str) {
        Date date;
        long j;
        IRecord cardio;
        ArrayList arrayList = new ArrayList();
        SQLiteDatabase readableDatabase = getReadableDatabase();
        this.mCursor = null;
        Cursor rawQuery = readableDatabase.rawQuery(str, null);
        this.mCursor = rawQuery;
        if (rawQuery.moveToFirst() && this.mCursor.getCount() > 0) {
            do {
                try {
                    SimpleDateFormat simpleDateFormat = new SimpleDateFormat(DAOUtils.DATE_FORMAT);
                    simpleDateFormat.setTimeZone(TimeZone.getTimeZone("GMT"));
                    date = simpleDateFormat.parse(this.mCursor.getString(this.mCursor.getColumnIndex("date")));
                } catch (ParseException e) {
                    e.printStackTrace();
                    date = new Date();
                }
                Date date2 = date;
                DAOProfil dAOProfil = new DAOProfil(this.mContext);
                Cursor cursor = this.mCursor;
                Profile profil = dAOProfil.getProfil(cursor.getLong(cursor.getColumnIndex("profil_id")));
                DAOMachine dAOMachine = new DAOMachine(this.mContext);
                Cursor cursor2 = this.mCursor;
                if (cursor2.getString(cursor2.getColumnIndex("machine_id")) == null) {
                    Cursor cursor3 = this.mCursor;
                    String string = cursor3.getString(cursor3.getColumnIndex(EXERCISE));
                    Cursor cursor4 = this.mCursor;
                    j = dAOMachine.addMachine(string, "", cursor4.getInt(cursor4.getColumnIndex("type")), "", false);
                } else {
                    Cursor cursor5 = this.mCursor;
                    j = cursor5.getLong(cursor5.getColumnIndex("machine_id"));
                }
                long j2 = j;
                Cursor cursor6 = this.mCursor;
                if (cursor6.getInt(cursor6.getColumnIndex("type")) == 0) {
                    Cursor cursor7 = this.mCursor;
                    String string2 = cursor7.getString(cursor7.getColumnIndex(EXERCISE));
                    Cursor cursor8 = this.mCursor;
                    int i = cursor8.getInt(cursor8.getColumnIndex(SERIE));
                    Cursor cursor9 = this.mCursor;
                    int i2 = cursor9.getInt(cursor9.getColumnIndex(REPETITION));
                    Cursor cursor10 = this.mCursor;
                    float f = cursor10.getFloat(cursor10.getColumnIndex("poids"));
                    Cursor cursor11 = this.mCursor;
                    int i3 = cursor11.getInt(cursor11.getColumnIndex("unit"));
                    Cursor cursor12 = this.mCursor;
                    String string3 = cursor12.getString(cursor12.getColumnIndex("notes"));
                    Cursor cursor13 = this.mCursor;
                    cardio = new Fonte(date2, string2, i, i2, f, profil, i3, string3, j2, cursor13.getString(cursor13.getColumnIndex(TIME)));
                } else {
                    Cursor cursor14 = this.mCursor;
                    String string4 = cursor14.getString(cursor14.getColumnIndex(EXERCISE));
                    Cursor cursor15 = this.mCursor;
                    float f2 = cursor15.getFloat(cursor15.getColumnIndex("distance"));
                    Cursor cursor16 = this.mCursor;
                    cardio = new Cardio(date2, string4, f2, cursor16.getLong(cursor16.getColumnIndex("duration")), profil);
                }
                Cursor cursor17 = this.mCursor;
                cardio.setId(cursor17.getLong(cursor17.getColumnIndex("_id")));
                arrayList.add(cardio);
            } while (this.mCursor.moveToNext());
        }
        return arrayList;
    }

    public int updateRecord(IRecord iRecord) {
        SQLiteDatabase writableDatabase = getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat(DAOUtils.DATE_FORMAT);
        simpleDateFormat.setTimeZone(TimeZone.getTimeZone("GMT"));
        contentValues.put("date", simpleDateFormat.format(iRecord.getDate()));
        contentValues.put(EXERCISE, iRecord.getExercise());
        contentValues.put("profil_id", Long.valueOf(iRecord.getProfilKey()));
        contentValues.put(TIME, iRecord.getTime());
        contentValues.put("type", Integer.valueOf(iRecord.getType()));
        contentValues.put("machine_id", Long.valueOf(iRecord.getExerciseKey()));
        return writableDatabase.update(TABLE_NAME, contentValues, "_id = ?", new String[]{String.valueOf(iRecord.getId())});
    }

    public void closeCursor() {
        Cursor cursor = this.mCursor;
        if (cursor != null) {
            cursor.close();
        }
    }

    public void closeAll() {
        Cursor cursor = this.mCursor;
        if (cursor != null) {
            cursor.close();
        }
        close();
    }
}
