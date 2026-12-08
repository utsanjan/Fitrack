package com.easyfitness.machines;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.TextView;
import com.easyfitness.DAO.Machine;
import com.easyfitness.R;
import com.easyfitness.utils.ImageUtil;
import com.easyfitness.utils.FavoriteButton;
import java.util.ArrayList;

/* loaded from: classes.dex */
public class MachineArrayFullAdapter extends ArrayAdapter<Machine> {
    public MachineArrayFullAdapter(Context context, ArrayList<Machine> arrayList) {
        super(context, 0, arrayList);
    }

    @Override // android.widget.ArrayAdapter, android.widget.Adapter
    public View getView(int i, View view, ViewGroup viewGroup) {
        Machine item = getItem(i);
        if (item == null) {
            return view;
        }
        if (view == null) {
            view = LayoutInflater.from(getContext()).inflate(R.layout.machinelist_row, viewGroup, false);
        }
        ((TextView) view.findViewById(R.id.LIST_MACHINE_ID)).setText(String.valueOf(item.getId()));
        ((TextView) view.findViewById(R.id.LIST_MACHINE_NAME)).setText(item.getName());
        TextView descView = (TextView) view.findViewById(R.id.LIST_MACHINE_SHORT_DESCRIPTION);
        String descText = item.getDescription();
        descView.setText(descText);
        descView.setVisibility(descText == null || descText.trim().isEmpty() ? View.GONE : View.VISIBLE);
        ImageView imageView = (ImageView) view.findViewById(R.id.LIST_MACHINE_PHOTO);
        String picture = item.getPicture();
        if (picture != null && !picture.isEmpty()) {
            try {
                ImageUtil.setThumb(imageView, new ImageUtil().getThumbPath(picture));
            } catch (Exception e) {
                imageView.setImageResource(R.drawable.ic_machine);
                e.printStackTrace();
            }
        } else {
            imageView.setImageResource(R.drawable.ic_machine);
        }
        ((FavoriteButton) view.findViewById(R.id.LIST_MACHINE_FAVORITE)).setFavorite(item.getFavorite().booleanValue());
        return view;
    }
}
