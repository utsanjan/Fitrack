package com.easyfitness;

import android.content.Context;
import android.database.Cursor;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CursorAdapter;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.cardview.widget.CardView;
import com.easyfitness.DAO.DAOUtils;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.TimeZone;

/* loaded from: classes.dex */
public class ProfilWeightCursorAdapter extends CursorAdapter {
    private Context mContext;
    BtnClickListener mDeleteClickListener;
    private int mFirstColorOdd;
    private LayoutInflater mInflater;

    public ProfilWeightCursorAdapter(Context context, Cursor cursor, int i, BtnClickListener btnClickListener) {
        super(context, cursor, i);
        this.mDeleteClickListener = null;
        this.mFirstColorOdd = 0;
        this.mContext = null;
        this.mInflater = (LayoutInflater) context.getSystemService("layout_inflater");
        this.mContext = context;
        this.mDeleteClickListener = btnClickListener;
    }

    @Override // android.widget.CursorAdapter
    public void bindView(View view, Context context, Cursor cursor) {
        CardView cardView = (CardView) view.findViewById(R.id.CARDVIEW);
        if (cursor.getPosition() % 2 == this.mFirstColorOdd) {
            cardView.setBackgroundColor(context.getResources().getColor(R.color.background_even));
        } else {
            cardView.setBackgroundColor(context.getResources().getColor(R.color.background));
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
        ((TextView) view.findViewById(R.id.WEIGHT_CELL)).setText(cursor.getString(2));
        ImageView imageView = (ImageView) view.findViewById(R.id.deleteButton);
        imageView.setTag(Long.valueOf(cursor.getLong(0)));
        imageView.setOnClickListener(new View.OnClickListener() { // from class: com.easyfitness.-$$Lambda$ProfilWeightCursorAdapter$NVldECBS7kKuYxHJrrmiMpY9XWM
            @Override // android.view.View.OnClickListener
            public final void onClick(View view2) {
                ProfilWeightCursorAdapter.this.lambda$bindView$0$ProfilWeightCursorAdapter(view2);
            }
        });
    }

    public /* synthetic */ void lambda$bindView$0$ProfilWeightCursorAdapter(View view) {
        BtnClickListener btnClickListener = this.mDeleteClickListener;
        if (btnClickListener != null) {
            btnClickListener.onBtnClick(((Long) view.getTag()).longValue());
        }
    }

    @Override // android.widget.CursorAdapter
    public View newView(Context context, Cursor cursor, ViewGroup viewGroup) {
        return this.mInflater.inflate(R.layout.row_profilweight, viewGroup, false);
    }

    public void setFirstColorOdd(int i) {
        this.mFirstColorOdd = i;
    }
}
