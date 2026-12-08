package com.easyfitness.DAO.cardio;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteException;
import com.easyfitness.DAO.DAOBase;
import com.easyfitness.DAO.DAOProfil;
import com.easyfitness.DAO.DAOUtils;
import com.easyfitness.DAO.Profile;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/* loaded from: classes.dex */
public class DAOOldCardio extends DAOBase {
    public static final String DATE = "date";
    public static final String DISTANCE = "distance";
    public static final String DISTANCE_UNIT = "distance_unit";
    public static final String DURATION = "duration";
    public static final String EXERCICE = "exercice";
    public static final String KEY = "_id";
    public static final String NOTES = "notes";
    public static final String PROFIL_KEY = "profil_id";
    public static final String TABLE_CREATE = "CREATE TABLE EFcardio (_id INTEGER PRIMARY KEY AUTOINCREMENT, date DATE, exercice TEXT, distance FLOAT, duration INTEGER, profil_id INTEGER, notes TEXT, distance_unit TEXT, vitesse FLOAT);";
    public static final String TABLE_DROP = "DROP TABLE IF EXISTS EFcardio;";
    public static final String TABLE_NAME = "EFcardio";
    public static final String VITESSE = "vitesse";
    private Context mContext;
    private Cursor mCursor;

    public DAOOldCardio(Context context) {
        super(context);
        this.mCursor = null;
        this.mContext = null;
        this.mContext = context;
    }

    private List<OldCardio> getRecordsList(String str) {
        Date date;
        ArrayList arrayList = new ArrayList();
        SQLiteDatabase readableDatabase = getReadableDatabase();
        this.mCursor = null;
        Cursor rawQuery = readableDatabase.rawQuery(str, null);
        this.mCursor = rawQuery;
        if (rawQuery.moveToFirst()) {
            do {
                try {
                    date = new SimpleDateFormat(DAOUtils.DATE_FORMAT).parse(this.mCursor.getString(this.mCursor.getColumnIndex("date")));
                } catch (ParseException e) {
                    e.printStackTrace();
                    date = new Date();
                }
                Date date2 = date;
                DAOProfil dAOProfil = new DAOProfil(this.mContext);
                Cursor cursor = this.mCursor;
                Profile profil = dAOProfil.getProfil(cursor.getLong(cursor.getColumnIndex("profil_id")));
                Cursor cursor2 = this.mCursor;
                String string = cursor2.getString(cursor2.getColumnIndex(EXERCICE));
                Cursor cursor3 = this.mCursor;
                float f = cursor3.getFloat(cursor3.getColumnIndex("distance"));
                Cursor cursor4 = this.mCursor;
                OldCardio oldCardio = new OldCardio(date2, string, f, cursor4.getLong(cursor4.getColumnIndex("duration")), profil);
                Cursor cursor5 = this.mCursor;
                oldCardio.setId(Long.parseLong(cursor5.getString(cursor5.getColumnIndex("_id"))));
                arrayList.add(oldCardio);
            } while (this.mCursor.moveToNext());
        }
        return arrayList;
    }

    public Cursor GetCursor() {
        return this.mCursor;
    }

    public List<OldCardio> getAllRecords() {
        return getRecordsList("SELECT  * FROM EFcardio ORDER BY _id DESC");
    }

    public int getCount() {
        open();
        Cursor rawQuery = getReadableDatabase().rawQuery("SELECT  * FROM EFcardio", null);
        int count = rawQuery.getCount();
        rawQuery.close();
        close();
        return count;
    }

    public boolean tableExists() {
        try {
            getReadableDatabase().rawQuery("SELECT * FROM EFcardio", null).close();
            return true;
        } catch (SQLiteException unused) {
            return false;
        }
    }

    public boolean dropTable() {
        getReadableDatabase().execSQL(TABLE_DROP);
        return true;
    }
}
