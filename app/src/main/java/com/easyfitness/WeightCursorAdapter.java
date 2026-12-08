package com.easyfitness;

import android.content.Context;
import android.database.Cursor;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CursorAdapter;
import android.widget.TextView;
import androidx.cardview.widget.CardView;
import com.easyfitness.DAO.DAOUtils;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.TimeZone;

/* loaded from: classes.dex */
public class WeightCursorAdapter extends CursorAdapter {
    private LayoutInflater mInflater;

    public WeightCursorAdapter(Context context, Cursor cursor, int i) {
        super(context, cursor, i);
        this.mInflater = (LayoutInflater) context.getSystemService("layout_inflater");
    }

    @Override // android.widget.CursorAdapter
    public void bindView(View view, Context context, Cursor cursor) {
        CardView cardView = (CardView) view.findViewById(R.id.CARDVIEW);
        if (cursor.getPosition() % 2 == 1) {
            cardView.setBackgroundColor(context.getResources().getColor(R.color.background_even));
        } else {
            cardView.setBackgroundColor(context.getResources().getColor(R.color.background));
        }
        TextView textView = (TextView) view.findViewById(R.id.DATE_CELL);
        try {
            SimpleDateFormat simpleDateFormat = new SimpleDateFormat(DAOUtils.DATE_FORMAT);
            simpleDateFormat.setTimeZone(TimeZone.getTimeZone("GMT"));
            Date parse = simpleDateFormat.parse(cursor.getString(1));
            DateFormat dateFormat = android.text.format.DateFormat.getDateFormat(context.getApplicationContext());
            dateFormat.setTimeZone(TimeZone.getTimeZone("GMT"));
            textView.setText(dateFormat.format(parse));
        } catch (ParseException e) {
            textView.setText("");
            e.printStackTrace();
        }
        ((TextView) view.findViewById(R.id.MACHINE_CELL)).setText(cursor.getString(cursor.getColumnIndex(cursor.getColumnName(2))));
        ((TextView) view.findViewById(R.id.SERIE_CELL)).setText(cursor.getString(cursor.getColumnIndex(cursor.getColumnName(3))));
        ((TextView) view.findViewById(R.id.REPETITION_CELL)).setText(cursor.getString(cursor.getColumnIndex(cursor.getColumnName(4))));
        ((TextView) view.findViewById(R.id.POIDS_CELL)).setText(cursor.getString(cursor.getColumnIndex(cursor.getColumnName(5))));
    }

    @Override // android.widget.CursorAdapter
    public View newView(Context context, Cursor cursor, ViewGroup viewGroup) {
        return this.mInflater.inflate(R.layout.row_fonte, viewGroup, false);
    }
}
