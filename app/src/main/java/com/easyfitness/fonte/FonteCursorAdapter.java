package com.easyfitness.fonte;

import android.content.Context;
import android.database.Cursor;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CursorAdapter;
import android.widget.ImageView;
import android.widget.TextView;
import com.easyfitness.BtnClickListener;
import com.easyfitness.DAO.DAOUtils;
import com.easyfitness.R;
import com.easyfitness.utils.UnitConverter;
import java.text.DateFormat;
import java.text.DecimalFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.TimeZone;

/* loaded from: classes.dex */
public class FonteCursorAdapter extends CursorAdapter {
    private Context mContext;
    BtnClickListener mDeleteClickListener;
    private int mFirstColorOdd;
    private LayoutInflater mInflater;

    public FonteCursorAdapter(Context context, Cursor cursor, int i, BtnClickListener btnClickListener) {
        super(context, cursor, i);
        this.mDeleteClickListener = null;
        this.mFirstColorOdd = 0;
        this.mContext = null;
        this.mContext = context;
        this.mInflater = (LayoutInflater) context.getSystemService("layout_inflater");
        this.mDeleteClickListener = btnClickListener;
    }

    @Override // android.widget.CursorAdapter
    public void bindView(View view, Context context, Cursor cursor) {
        if (cursor.getPosition() % 2 == this.mFirstColorOdd) {
            view.setBackgroundColor(context.getResources().getColor(R.color.background_odd));
        } else {
            view.setBackgroundColor(context.getResources().getColor(R.color.background_even));
        }
        TextView textView = (TextView) view.findViewById(R.id.DATE_CELL);
        try {
            SimpleDateFormat simpleDateFormat = new SimpleDateFormat(DAOUtils.DATE_FORMAT);
            simpleDateFormat.setTimeZone(TimeZone.getTimeZone("GMT"));
            Date parse = simpleDateFormat.parse(cursor.getString(1));
            DateFormat dateFormat = android.text.format.DateFormat.getDateFormat(this.mContext.getApplicationContext());
            dateFormat.setTimeZone(TimeZone.getTimeZone("GMT"));
            textView.setText(dateFormat.format(parse));
        } catch (ParseException e) {
            textView.setText("");
            e.printStackTrace();
        }
        ((TextView) view.findViewById(R.id.TIME_CELL)).setText(cursor.getString(10));
        ((TextView) view.findViewById(R.id.MACHINE_CELL)).setText(cursor.getString(2));
        ((TextView) view.findViewById(R.id.SERIE_CELL)).setText(cursor.getString(3));
        ((TextView) view.findViewById(R.id.REPETITION_CELL)).setText(cursor.getString(4));
        TextView textView2 = (TextView) view.findViewById(R.id.POIDS_CELL);
        String string = this.mContext.getString(R.string.KgUnitLabel);
        float f = cursor.getFloat(5);
        if (cursor.getInt(6) == 1) {
            f = UnitConverter.KgtoLbs(f);
            string = this.mContext.getString(R.string.LbsUnitLabel);
        }
        textView2.setText(new DecimalFormat("#.##").format(f) + string);
        ImageView imageView = (ImageView) view.findViewById(R.id.deleteButton);
        imageView.setTag(Long.valueOf(cursor.getLong(0)));
        imageView.setOnClickListener(new View.OnClickListener() { // from class: com.easyfitness.fonte.-$$Lambda$FonteCursorAdapter$bp5FjX8v-g02FxcTt-37Z_kH9VA
            @Override // android.view.View.OnClickListener
            public final void onClick(View view2) {
                FonteCursorAdapter.this.lambda$bindView$0$FonteCursorAdapter(view2);
            }
        });
    }

    public /* synthetic */ void lambda$bindView$0$FonteCursorAdapter(View view) {
        BtnClickListener btnClickListener = this.mDeleteClickListener;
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
