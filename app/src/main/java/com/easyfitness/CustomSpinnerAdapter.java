package com.easyfitness;

import android.app.Activity;
import android.content.Context;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.TextView;
import java.util.List;

/* loaded from: classes.dex */
public class CustomSpinnerAdapter extends ArrayAdapter<SpinnerItem> {
    private Context context;
    private int layoutResID;
    private List<SpinnerItem> spinnerData;

    public CustomSpinnerAdapter(Context context, int i, int i2, List<SpinnerItem> list) {
        super(context, i, i2, list);
        this.context = context;
        this.layoutResID = i;
        this.spinnerData = list;
    }

    public CustomSpinnerAdapter(Context context, int i, List<SpinnerItem> list) {
        super(context, i, list);
        this.context = context;
        this.layoutResID = i;
        this.spinnerData = list;
    }

    @Override // android.widget.ArrayAdapter, android.widget.BaseAdapter, android.widget.SpinnerAdapter
    public View getDropDownView(int i, View view, ViewGroup viewGroup) {
        return getCustomView(i, view, viewGroup);
    }

    @Override // android.widget.ArrayAdapter, android.widget.Adapter
    public View getView(int i, View view, ViewGroup viewGroup) {
        return getCustomView(i, view, viewGroup);
    }

    public View getCustomView(int i, View view, ViewGroup viewGroup) {
        SpinnerHolder spinnerHolder;
        if (view == null) {
            view = ((Activity) this.context).getLayoutInflater().inflate(this.layoutResID, viewGroup, false);
            spinnerHolder = new SpinnerHolder();
            spinnerHolder.userImage = (ImageView) view.findViewById(R.id.left_pic);
            spinnerHolder.name = (TextView) view.findViewById(R.id.text_main_name);
            spinnerHolder.email = (TextView) view.findViewById(R.id.sub_text_email);
            view.setTag(spinnerHolder);
        } else {
            spinnerHolder = (SpinnerHolder) view.getTag();
        }
        SpinnerItem spinnerItem = this.spinnerData.get(i);
        spinnerHolder.userImage.setImageDrawable(view.getResources().getDrawable(spinnerItem.getDrawableResID()));
        spinnerHolder.name.setText(spinnerItem.getName());
        spinnerHolder.email.setText(spinnerItem.getEmail());
        return view;
    }

    private static class SpinnerHolder {
        TextView email;
        TextView name;
        ImageView userImage;

        private SpinnerHolder() {
        }
    }
}
