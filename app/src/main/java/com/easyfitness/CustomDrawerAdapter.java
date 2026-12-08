package com.easyfitness;

import android.app.Activity;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.Spinner;
import android.widget.SpinnerAdapter;
import android.widget.TextView;
import android.widget.Toast;
import com.easyfitness.utils.ImageUtil;
import com.mikhaellopez.circularimageview.CircularImageView;
import java.util.ArrayList;
import java.util.List;

/* loaded from: classes.dex */
public class CustomDrawerAdapter extends ArrayAdapter<DrawerItem> {
    Context context;
    List<DrawerItem> drawerItemList;
    int layoutResID;

    public CustomDrawerAdapter(Context context, int i, List<DrawerItem> list) {
        super(context, i, list);
        this.context = context;
        this.drawerItemList = list;
        this.layoutResID = i;
    }

    @Override // android.widget.ArrayAdapter, android.widget.Adapter
    public View getView(int i, View view, ViewGroup viewGroup) {
        DrawerItemHolder drawerItemHolder;
        if (view == null) {
            LayoutInflater layoutInflater = ((Activity) this.context).getLayoutInflater();
            drawerItemHolder = new DrawerItemHolder();
            view = layoutInflater.inflate(this.layoutResID, viewGroup, false);
            drawerItemHolder.ItemName = (TextView) view.findViewById(R.id.drawer_itemName);
            drawerItemHolder.icon = (ImageView) view.findViewById(R.id.drawer_icon);
            drawerItemHolder.spinner = (Spinner) view.findViewById(R.id.drawerSpinner);
            drawerItemHolder.title = (TextView) view.findViewById(R.id.drawerTitle);
            drawerItemHolder.headerLayout = (RelativeLayout) view.findViewById(R.id.headerLayout);
            drawerItemHolder.itemLayout = (RelativeLayout) view.findViewById(R.id.itemLayout);
            drawerItemHolder.spinnerLayout = (LinearLayout) view.findViewById(R.id.spinnerLayout);
            drawerItemHolder.roundProfile = (CircularImageView) view.findViewById(R.id.header_icon);
            view.setTag(drawerItemHolder);
        } else {
            drawerItemHolder = (DrawerItemHolder) view.getTag();
        }
        DrawerItem drawerItem = this.drawerItemList.get(i);
        if (drawerItem.isSpinner()) {
            drawerItemHolder.headerLayout.setVisibility(8);
            drawerItemHolder.itemLayout.setVisibility(8);
            drawerItemHolder.spinnerLayout.setVisibility(0);
            ArrayList arrayList = new ArrayList();
            arrayList.add(new SpinnerItem(R.drawable.profilebw, "bloop", "bloop@gmail.com"));
            arrayList.add(new SpinnerItem(R.drawable.profilebw, "blip", "blip@gmail.com"));
            drawerItemHolder.spinner.setAdapter((SpinnerAdapter) new CustomSpinnerAdapter(this.context, R.layout.custom_spinner_item, arrayList));
            drawerItemHolder.spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() { // from class: com.easyfitness.CustomDrawerAdapter.1
                @Override // android.widget.AdapterView.OnItemSelectedListener
                public void onNothingSelected(AdapterView<?> adapterView) {
                }

                @Override // android.widget.AdapterView.OnItemSelectedListener
                public void onItemSelected(AdapterView<?> adapterView, View view2, int i2, long j) {
                    Toast.makeText(CustomDrawerAdapter.this.context, CustomDrawerAdapter.this.context.getResources().getString(R.string.userChanged), 0).show();
                }
            });
        } else if (drawerItem.getTitle() != null) {
            drawerItemHolder.headerLayout.setVisibility(0);
            drawerItemHolder.itemLayout.setVisibility(8);
            drawerItemHolder.spinnerLayout.setVisibility(8);
            drawerItemHolder.title.setText(drawerItem.getTitle());
            String thumbPath = new ImageUtil().getThumbPath(drawerItem.getImg());
            if (thumbPath != null) {
                ImageUtil.setPic(drawerItemHolder.roundProfile, thumbPath);
            } else {
                drawerItemHolder.roundProfile.setImageDrawable(view.getResources().getDrawable(drawerItem.getImgResID()));
            }
        } else {
            drawerItemHolder.headerLayout.setVisibility(8);
            drawerItemHolder.spinnerLayout.setVisibility(8);
            drawerItemHolder.itemLayout.setVisibility(0);
            drawerItemHolder.icon.setImageDrawable(view.getResources().getDrawable(drawerItem.getImgResID()));
            if (!drawerItem.isActive()) {
                drawerItemHolder.ItemName.setAlpha(0.5f);
                drawerItemHolder.ItemName.setText(drawerItem.getItemName() + "(soon)");
            } else {
                drawerItemHolder.ItemName.setText(drawerItem.getItemName());
            }
        }
        return view;
    }

    private static class DrawerItemHolder {
        TextView ItemName;
        RelativeLayout headerLayout;
        ImageView icon;
        RelativeLayout itemLayout;
        CircularImageView roundProfile;
        Spinner spinner;
        LinearLayout spinnerLayout;
        TextView title;

        private DrawerItemHolder() {
        }
    }
}
