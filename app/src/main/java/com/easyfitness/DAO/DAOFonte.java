package com.easyfitness.DAO;

import android.content.ContentValues;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import com.easyfitness.DateGraphData;
import com.easyfitness.utils.DateConverter;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.TimeZone;

/* loaded from: classes.dex */
public class DAOFonte extends DAORecord {
    public static final int MAX1_FCT = 1;
    public static final int MAX5_FCT = 2;
    public static final int NBSERIE_FCT = 3;
    public static final int SUM_FCT = 0;
    private static final String TABLE_ARCHI = "_id,date,machine,serie,repetition,poids,unit,profil_id,notes,machine_id,time";

    public DAOFonte(Context context) {
        super(context);
    }

    public long addBodyBuildingRecord(Date date, String str, int i, int i2, float f, Profile profile, int i3, String str2, String str3) {
        return addRecord(date, str, 0, i, i2, f, profile, i3, str2, str3, 0.0f, 0L);
    }

    public Fonte getBodyBuildingRecord(long j) {
        List<Fonte> recordsList = getRecordsList("SELECT  _id,date,machine,serie,repetition,poids,unit,profil_id,notes,machine_id,time FROM EFfontes WHERE _id=" + j);
        if (recordsList.isEmpty()) {
            return null;
        }
        return recordsList.get(0);
    }

    private List<Fonte> getRecordsList(String str) {
        Date date;
        long j;
        ArrayList arrayList = new ArrayList();
        SQLiteDatabase readableDatabase = getReadableDatabase();
        this.mCursor = null;
        this.mCursor = readableDatabase.rawQuery(str, null);
        if (this.mCursor.moveToFirst() && this.mCursor.getCount() > 0) {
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
                Profile profil = new DAOProfil(this.mContext).getProfil(this.mCursor.getLong(this.mCursor.getColumnIndex("profil_id")));
                DAOMachine dAOMachine = new DAOMachine(this.mContext);
                if (this.mCursor.getString(this.mCursor.getColumnIndex("machine_id")) == null) {
                    j = dAOMachine.addMachine(this.mCursor.getString(this.mCursor.getColumnIndex(DAORecord.EXERCISE)), "", 0, "", false);
                } else {
                    j = this.mCursor.getLong(this.mCursor.getColumnIndex("machine_id"));
                }
                Fonte fonte = new Fonte(date2, this.mCursor.getString(this.mCursor.getColumnIndex(DAORecord.EXERCISE)), this.mCursor.getInt(this.mCursor.getColumnIndex(DAORecord.SERIE)), this.mCursor.getInt(this.mCursor.getColumnIndex(DAORecord.REPETITION)), this.mCursor.getFloat(this.mCursor.getColumnIndex("poids")), profil, this.mCursor.getInt(this.mCursor.getColumnIndex("unit")), this.mCursor.getString(this.mCursor.getColumnIndex("notes")), j, this.mCursor.getString(this.mCursor.getColumnIndex(DAORecord.TIME)));
                fonte.setId(this.mCursor.getLong(this.mCursor.getColumnIndex("_id")));
                arrayList.add(fonte);
            } while (this.mCursor.moveToNext());
        }
        return arrayList;
    }

    public List<Fonte> getAllBodyBuildingRecords() {
        return getRecordsList("SELECT  _id,date,machine,serie,repetition,poids,unit,profil_id,notes,machine_id,time FROM EFfontes WHERE type=0 ORDER BY date DESC,_id DESC");
    }

    public List<Fonte> getAllBodyBuildingRecordsByProfileArray(Profile profile) {
        return getAllBodyBuildingRecordsByProfileArray(profile, -1);
    }

    private List<Fonte> getAllBodyBuildingRecordsByProfileArray(Profile profile, int i) {
        String str;
        if (i == -1) {
            str = "";
        } else {
            str = " LIMIT " + i;
        }
        return getRecordsList("SELECT _id,date,machine,serie,repetition,poids,unit,profil_id,notes,machine_id,time FROM EFfontes WHERE profil_id=" + profile.getId() + " AND type=0 ORDER BY date DESC,_id DESC" + str);
    }

    public List<DateGraphData> getBodyBuildingFunctionRecords(Profile profile, String str, int i) {
        String str2;
        Date date;
        if (i == 0) {
            str2 = "SELECT SUM(serie*repetition*poids), date FROM EFfontes WHERE machine=\"" + str + "\" AND profil_id=" + profile.getId() + " GROUP BY date ORDER BY date(date) ASC";
        } else if (i == 2) {
            str2 = "SELECT MAX(poids) , date FROM EFfontes WHERE machine=\"" + str + "\" AND " + DAORecord.REPETITION + ">=5 AND profil_id=" + profile.getId() + " GROUP BY date ORDER BY date(date) ASC";
        } else if (i == 1) {
            str2 = "SELECT MAX(poids) , date FROM EFfontes WHERE machine=\"" + str + "\" AND " + DAORecord.REPETITION + ">=1 AND profil_id=" + profile.getId() + " GROUP BY date ORDER BY date(date) ASC";
        } else if (i == 3) {
            str2 = "SELECT count(_id) , date FROM EFfontes WHERE machine=\"" + str + "\" AND profil_id=" + profile.getId() + " GROUP BY date ORDER BY date(date) ASC";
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

    /** Sets of this exercise logged by the profile on that day. */
    public int getNbSeries(Date date, String str, Profile profile) {
        long id = new DAOMachine(this.mContext).getMachine(str).getId();
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat(DAOUtils.DATE_FORMAT);
        simpleDateFormat.setTimeZone(TimeZone.getTimeZone("GMT"));
        String format = simpleDateFormat.format(date);
        SQLiteDatabase readableDatabase = getReadableDatabase();
        this.mCursor = null;
        this.mCursor = readableDatabase.rawQuery("SELECT SUM(serie) FROM EFfontes WHERE date=\"" + format + "\" AND machine_id=" + id + " AND profil_id=" + profile.getId(), null);
        this.mCursor.moveToFirst();
        int i = 0;
        try {
            i = this.mCursor.getInt(0);
        } catch (NumberFormatException unused) {
        }
        close();
        return i;
    }

    /** Weight lifted on this exercise by the profile that day (sets x reps x weight). */
    public float getTotalWeightMachine(Date date, String str, Profile profile) {
        long id = new DAOMachine(this.mContext).getMachine(str).getId();
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat(DAOUtils.DATE_FORMAT);
        simpleDateFormat.setTimeZone(TimeZone.getTimeZone("GMT"));
        String format = simpleDateFormat.format(date);
        SQLiteDatabase readableDatabase = getReadableDatabase();
        this.mCursor = null;
        this.mCursor = readableDatabase.rawQuery("SELECT serie, poids, repetition FROM EFfontes WHERE date=\"" + format + "\" AND machine_id=" + id + " AND profil_id=" + profile.getId(), null);
        float f = 0.0f;
        if (this.mCursor.moveToFirst()) {
            do {
                f += this.mCursor.getInt(0) * this.mCursor.getFloat(1) * this.mCursor.getInt(2);
            } while (this.mCursor.moveToNext());
        }
        close();
        return f;
    }

    /** Weight lifted by the profile across all exercises that day; other profiles' sets are not counted. */
    public float getTotalWeightSession(Date date, Profile profile) {
        SQLiteDatabase readableDatabase = getReadableDatabase();
        this.mCursor = null;
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat(DAOUtils.DATE_FORMAT);
        simpleDateFormat.setTimeZone(TimeZone.getTimeZone("GMT"));
        this.mCursor = readableDatabase.rawQuery("SELECT serie, poids, repetition FROM EFfontes WHERE date=\"" + simpleDateFormat.format(date) + "\" AND profil_id=" + profile.getId(), null);
        float f = 0.0f;
        if (this.mCursor.moveToFirst()) {
            do {
                f += this.mCursor.getInt(0) * this.mCursor.getFloat(1) * this.mCursor.getInt(2);
            } while (this.mCursor.moveToNext());
        }
        close();
        return f;
    }

    public Weight getMax(Profile profile, Machine machine) {
        SQLiteDatabase readableDatabase = getReadableDatabase();
        Weight weight = null;
        this.mCursor = null;
        this.mCursor = readableDatabase.rawQuery("SELECT MAX(poids), unit FROM EFfontes WHERE profil_id=" + profile.getId() + " AND machine_id=" + machine.getId(), null);
        if (this.mCursor.moveToFirst()) {
            do {
                weight = new Weight(this.mCursor.getFloat(0), this.mCursor.getInt(1));
            } while (this.mCursor.moveToNext());
        }
        close();
        return weight;
    }

    public Weight getMin(Profile profile, Machine machine) {
        SQLiteDatabase readableDatabase = getReadableDatabase();
        Weight weight = null;
        this.mCursor = null;
        this.mCursor = readableDatabase.rawQuery("SELECT MIN(poids), unit FROM EFfontes WHERE profil_id=" + profile.getId() + " AND machine_id=" + machine.getId(), null);
        if (this.mCursor.moveToFirst()) {
            do {
                weight = new Weight(this.mCursor.getFloat(0), this.mCursor.getInt(1));
            } while (this.mCursor.moveToNext());
        }
        close();
        return weight;
    }

    public int updateRecord(Fonte fonte) {
        SQLiteDatabase writableDatabase = getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat(DAOUtils.DATE_FORMAT);
        simpleDateFormat.setTimeZone(TimeZone.getTimeZone("GMT"));
        contentValues.put("date", simpleDateFormat.format(fonte.getDate()));
        contentValues.put(DAORecord.EXERCISE, fonte.getExercise());
        contentValues.put("machine_id", Long.valueOf(fonte.getExerciseKey()));
        contentValues.put(DAORecord.SERIE, Integer.valueOf(fonte.getSerie()));
        contentValues.put(DAORecord.REPETITION, Integer.valueOf(fonte.getRepetition()));
        contentValues.put("poids", Float.valueOf(fonte.getPoids()));
        contentValues.put("unit", Integer.valueOf(fonte.getUnit()));
        contentValues.put("notes", fonte.getNote());
        contentValues.put("profil_id", Long.valueOf(fonte.getProfilKey()));
        contentValues.put(DAORecord.TIME, fonte.getTime());
        contentValues.put("type", (Integer) 0);
        return writableDatabase.update(DAORecord.TABLE_NAME, contentValues, "_id = ?", new String[]{String.valueOf(fonte.getId())});
    }

    public void populate() {
        Date date = new Date();
        for (int i = 1; i <= 5; i++) {
            int i2 = i * 10;
            date.setDate(date.getDay() + i2);
            addBodyBuildingRecord(date, "Biceps", i * 2, i + 10, i2, this.mProfile, 0, "", "12:34:56");
        }
        Date date2 = new Date();
        for (int i3 = 1; i3 <= 5; i3++) {
            date2.setDate(date2.getDay() + (i3 * 10));
            addBodyBuildingRecord(date2, "Dev Couche", i3 * 2, i3 + 10, 12 * i3, this.mProfile, 0, "", "12:34:56");
        }
    }
}
