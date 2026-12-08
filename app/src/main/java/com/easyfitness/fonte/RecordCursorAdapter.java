package com.easyfitness.fonte;

import android.content.Context;
import android.database.Cursor;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CursorAdapter;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.cardview.widget.CardView;
import com.easyfitness.BtnClickListener;
import com.easyfitness.DAO.DAORecord;
import com.easyfitness.R;
import com.easyfitness.utils.DateConverter;
import com.easyfitness.utils.UnitConverter;
import java.text.DecimalFormat;
import java.util.Date;

/* loaded from: classes.dex */
public class RecordCursorAdapter extends CursorAdapter {
    private Context mContext;
    private BtnClickListener mCopyClickListener;
    private BtnClickListener mDeleteClickListener;
    private int mFirstColorOdd;
    private LayoutInflater mInflater;

    public RecordCursorAdapter(Context context, Cursor cursor, int i, BtnClickListener btnClickListener, BtnClickListener btnClickListener2) {
        super(context, cursor, i);
        this.mFirstColorOdd = 0;
        this.mContext = null;
        this.mDeleteClickListener = null;
        this.mCopyClickListener = null;
        this.mContext = context;
        this.mInflater = (LayoutInflater) context.getSystemService("layout_inflater");
        this.mDeleteClickListener = btnClickListener;
        this.mCopyClickListener = btnClickListener2;
    }

    @Override // android.widget.CursorAdapter
    public void bindView(View view, Context context, Cursor cursor) {
        boolean z;
        CardView cardView = (CardView) view.findViewById(R.id.CARDVIEW);
        int position = cursor.getPosition();
        if (position % 2 == this.mFirstColorOdd) {
            cardView.setBackgroundColor(context.getResources().getColor(R.color.background));
        } else {
            cardView.setBackgroundColor(context.getResources().getColor(R.color.background_even));
        }
        TextView textView = (TextView) view.findViewById(R.id.DATE_CELL);
        String string = cursor.getString(cursor.getColumnIndex("date"));
        Date DBDateStrToDate = DateConverter.DBDateStrToDate(string);
        textView.setText(DateConverter.dateToLocalDateStr(DBDateStrToDate, this.mContext));
        ((TextView) view.findViewById(R.id.TIME_CELL)).setText(cursor.getString(cursor.getColumnIndex(DAORecord.TIME)));
        ((TextView) view.findViewById(R.id.MACHINE_CELL)).setText(cursor.getString(cursor.getColumnIndex(DAORecord.EXERCISE)));
        TextView textView2 = (TextView) view.findViewById(R.id.SERIE_CELL);
        TextView textView3 = (TextView) view.findViewById(R.id.SERIE_LABEL);
        TextView textView4 = (TextView) view.findViewById(R.id.REPETITION_CELL);
        TextView textView5 = (TextView) view.findViewById(R.id.POIDS_CELL);
        TextView textView6 = (TextView) view.findViewById(R.id.WEIGHT_LABEL);
        LinearLayout linearLayout = (LinearLayout) view.findViewById(R.id.REP_LAYOUT);
        if (this.mCopyClickListener == null) {
            view.findViewById(R.id.copyButton).setVisibility(8);
        }
        int i = cursor.getInt(cursor.getColumnIndex("type"));
        if (i == 0) {
            textView3.setText(this.mContext.getString(R.string.SerieLabel));
            textView6.setText(this.mContext.getString(R.string.PoidsLabel));
            linearLayout.setVisibility(0);
            textView2.setText(cursor.getString(cursor.getColumnIndex(DAORecord.SERIE)));
            textView4.setText(cursor.getString(cursor.getColumnIndex(DAORecord.REPETITION)));
            String string2 = this.mContext.getString(R.string.KgUnitLabel);
            float f = cursor.getFloat(cursor.getColumnIndex("poids"));
            if (cursor.getInt(cursor.getColumnIndex("unit")) == 1) {
                f = UnitConverter.KgtoLbs(f);
                string2 = this.mContext.getString(R.string.LbsUnitLabel);
            }
            textView5.setText(new DecimalFormat("#.##").format(f) + string2);
        } else if (i == 1) {
            textView3.setText(this.mContext.getString(R.string.DistanceLabel));
            textView6.setText(this.mContext.getString(R.string.DurationLabel));
            linearLayout.setVisibility(8);
            textView2.setText(cursor.getString(cursor.getColumnIndex("distance")));
            textView5.setText(DateConverter.durationToHoursMinutesStr(cursor.getInt(cursor.getColumnIndex("duration"))));
        }
        if (position == 0) {
            z = true;
        } else {
            cursor.moveToPosition(position - 1);
            z = cursor.getString(cursor.getColumnIndex("date")).compareTo(string) != 0;
            cursor.moveToPosition(position);
        }
        TextView textView7 = (TextView) view.findViewById(R.id.SEPARATOR_CELL);
        if (z) {
            textView7.setText("- " + DateConverter.dateToLocalDateStr(DBDateStrToDate, this.mContext) + " -");
            textView7.setVisibility(0);
        } else {
            textView7.setText("");
            textView7.setVisibility(8);
        }
        ImageView imageView = (ImageView) view.findViewById(R.id.deleteButton);
        imageView.setTag(Long.valueOf(cursor.getLong(cursor.getColumnIndex("_id"))));
        imageView.setOnClickListener(new View.OnClickListener() { // from class: com.easyfitness.fonte.-$$Lambda$RecordCursorAdapter$4NsfLaBX3_lm0B8RaV_gCDAMKqg
            @Override // android.view.View.OnClickListener
            public final void onClick(View view2) {
                RecordCursorAdapter.this.lambda$bindView$0$RecordCursorAdapter(view2);
            }
        });
        ImageView imageView2 = (ImageView) view.findViewById(R.id.copyButton);
        imageView2.setTag(Long.valueOf(cursor.getLong(cursor.getColumnIndex("_id"))));
        imageView2.setOnClickListener(new View.OnClickListener() { // from class: com.easyfitness.fonte.-$$Lambda$RecordCursorAdapter$DiveBYM6Y5TtfXEH7mFQrCdoNdk
            @Override // android.view.View.OnClickListener
            public final void onClick(View view2) {
                RecordCursorAdapter.this.lambda$bindView$1$RecordCursorAdapter(view2);
            }
        });
    }

    public /* synthetic */ void lambda$bindView$0$RecordCursorAdapter(View view) {
        BtnClickListener btnClickListener = this.mDeleteClickListener;
        if (btnClickListener != null) {
            btnClickListener.onBtnClick(((Long) view.getTag()).longValue());
        }
    }

    public /* synthetic */ void lambda$bindView$1$RecordCursorAdapter(View view) {
        BtnClickListener btnClickListener = this.mCopyClickListener;
        if (btnClickListener != null) {
            btnClickListener.onBtnClick(((Long) view.getTag()).longValue());
        }
    }

    @Override // android.widget.CursorAdapter
    public View newView(Context context, Cursor cursor, ViewGroup viewGroup) {
        return this.mInflater.inflate(R.layout.row_fonte, viewGroup, false);
    }

    public void setFirstColorOdd(int i) {
        this.mFirstColorOdd = i;
    }
}
