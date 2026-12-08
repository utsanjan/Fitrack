package com.easyfitness.DAO;

import android.content.ContentValues;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import com.easyfitness.DateGraphData;
import com.easyfitness.R;
import com.easyfitness.utils.DateConverter;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.TimeZone;

/* loaded from: classes.dex */
public class DAOCardio extends DAORecord {
    public static final int DISTANCE_FCT = 0;
    public static final int DURATION_FCT = 1;
    public static final int MAXDISTANCE_FCT = 4;
    public static final int MAXDURATION_FCT = 3;
    public static final int NBSERIE_FCT = 5;
    private static final String OLD_TABLE_NAME = "EFcardio";
    public static final int SPEED_FCT = 2;
    private static final String TABLE_ARCHI = "_id,date,machine,distance,duration,profil_id,time";

    public DAOCardio(Context context) {
        super(context);
        this.mContext = context;
    }

    public long addCardioRecord(Date date, String str, String str2, float f, long j, Profile profile) {
        return addRecord(date, str2, 1, 0, 0, 0.0f, profile, 0, "", str, f, j);
    }

    @Override // com.easyfitness.DAO.DAORecord
    public Cardio getRecord(long j) {
        List<Cardio> recordsList = getRecordsList("SELECT  _id,date,machine,distance,duration,profil_id,time FROM EFfontes WHERE _id=" + j);
        if (recordsList.isEmpty()) {
            return null;
        }
        return recordsList.get(0);
    }

    private List<Cardio> getRecordsList(String str) {
        Date date;
        ArrayList arrayList = new ArrayList();
        SQLiteDatabase readableDatabase = getReadableDatabase();
        this.mCursor = null;
        this.mCursor = readableDatabase.rawQuery(str, null);
        if (this.mCursor.moveToFirst()) {
            do {
                try {
                    date = new SimpleDateFormat(DAOUtils.DATE_FORMAT).parse(this.mCursor.getString(this.mCursor.getColumnIndex("date")));
                } catch (ParseException e) {
                    e.printStackTrace();
                    date = new Date();
                }
                Cardio cardio = new Cardio(date, this.mCursor.getString(this.mCursor.getColumnIndex(DAORecord.EXERCISE)), this.mCursor.getFloat(this.mCursor.getColumnIndex("distance")), this.mCursor.getLong(this.mCursor.getColumnIndex("duration")), new DAOProfil(this.mContext).getProfil(this.mCursor.getLong(this.mCursor.getColumnIndex("profil_id"))));
                cardio.setId(Long.parseLong(this.mCursor.getString(this.mCursor.getColumnIndex("_id"))));
                arrayList.add(cardio);
            } while (this.mCursor.moveToNext());
        }
        return arrayList;
    }

    public List<Cardio> getAllRecords() {
        return getRecordsList("SELECT _id,date,machine,distance,duration,profil_id,time FROM EFfontes ORDER BY _id DESC");
    }

    public List<Cardio> getAllCardioRecordsByProfile(Profile profile) {
        return getRecordsList("SELECT _id,date,machine,distance,duration,profil_id,time FROM EFfontes WHERE profil_id=" + profile.getId() + " AND type=1 ORDER BY _id DESC");
    }

    public List<Cardio> getTop10Records(Profile profile) {
        return getRecordsList("SELECT TOP 10 * FROM EFfontes WHERE profil_id=" + profile.getId() + " AND type=1 ORDER BY _id DESC");
    }

    public List<DateGraphData> getFunctionRecords(Profile profile, String str, int i) {
        String str2;
        Date date;
        if (str != null && !str.isEmpty()) {
            str.equals(this.mContext.getResources().getText(R.string.all).toString());
        }
        if (i == 0) {
            str2 = "SELECT SUM(distance), date FROM EFfontes WHERE machine=\"" + str + "\" AND profil_id=" + profile.getId() + " GROUP BY date ORDER BY date(date) ASC";
        } else if (i == 1) {
            str2 = "SELECT SUM(duration) , date FROM EFfontes WHERE machine=\"" + str + "\" AND profil_id=" + profile.getId() + " GROUP BY date ORDER BY date(date) ASC";
        } else if (i == 2) {
            str2 = "SELECT SUM(distance) / SUM(duration),date FROM EFfontes WHERE machine=\"" + str + "\" AND profil_id=" + profile.getId() + " GROUP BY date ORDER BY date(date) ASC";
        } else if (i == 4) {
            str2 = "SELECT MAX(distance) , date FROM EFfontes WHERE machine=\"" + str + "\" AND profil_id=" + profile.getId() + " GROUP BY date ORDER BY date(date) ASC";
        } else {
            str2 = null;
        }
        ArrayList arrayList = new ArrayList();
        SQLiteDatabase readableDatabase = getReadableDatabase();
        this.mCursor = null;
        this.mCursor = readableDatabase.rawQuery(str2, null);
        if (this.mCursor.moveToFirst()) {
            do {
                try {
                    SimpleDateFormat simpleDateFormat = new SimpleDateFormat(DAOUtils.DATE_FORMAT);
                    simpleDateFormat.setTimeZone(TimeZone.getTimeZone("GMT"));
                    date = simpleDateFormat.parse(this.mCursor.getString(1));
                } catch (ParseException e) {
                    e.printStackTrace();
                    date = new Date();
                }
                arrayList.add(new DateGraphData(DateConverter.nbDays(date.getTime()), this.mCursor.getDouble(0)));
            } while (this.mCursor.moveToNext());
        }
        return arrayList;
    }

    @Override // com.easyfitness.DAO.DAORecord
    public String[] getAllMachines(Profile profile) {
        SQLiteDatabase readableDatabase = getReadableDatabase();
        this.mCursor = null;
        this.mCursor = readableDatabase.rawQuery("SELECT DISTINCT  machine FROM EFfontes WHERE profil_id=" + profile.getId() + " AND type=1 ORDER BY " + DAORecord.EXERCISE + " COLLATE NOCASE ASC", null);
        String[] strArr = new String[this.mCursor.getCount()];
        if (this.mCursor.moveToFirst()) {
            int i = 0;
            do {
                strArr[i] = this.mCursor.getString(this.mCursor.getColumnIndex(DAORecord.EXERCISE));
                i++;
            } while (this.mCursor.moveToNext());
        }
        close();
        return strArr;
    }

    public List<Cardio> getAllCardioRecordByMachines(Profile profile, String str) {
        return getRecordsList("SELECT * FROM EFfontes WHERE machine=\"" + str + "\" AND profil_id=" + profile.getId() + " ORDER BY _id DESC");
    }

    public int updateRecord(Profile profile, Cardio cardio) {
        SQLiteDatabase writableDatabase = getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put("date", cardio.getDate().toString());
        contentValues.put(DAORecord.EXERCISE, cardio.getExercise());
        contentValues.put("machine_id", Long.valueOf(cardio.getExerciseKey()));
        contentValues.put("distance", Float.valueOf(cardio.getDistance()));
        contentValues.put("duration", Long.valueOf(cardio.getDuration()));
        contentValues.put("profil_id", Long.valueOf(profile.getId()));
        return writableDatabase.update(DAORecord.TABLE_NAME, contentValues, "_id = ?", new String[]{String.valueOf(cardio.getId())});
    }

    public void populate() {
        Date date = new Date();
        for (int i = 1; i <= 5; i++) {
            date.setDate(date.getDay() + (i * 10));
            addCardioRecord(date, "00:00", "Tapis", i * 20.0f, 120000 * i, this.mProfile);
        }
        Date date2 = new Date();
        for (int i2 = 1; i2 <= 5; i2++) {
            date2.setDate(date2.getDay() + (i2 * 10));
            addCardioRecord(date2, "00:00", "Rameur", 0.0f, i2 * 120000 * 3, this.mProfile);
        }
    }
}
