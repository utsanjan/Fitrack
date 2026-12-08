package com.easyfitness;

import android.app.Activity;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.fragment.app.Fragment;
import de.psdev.licensesdialog.LicensesDialog;
import de.psdev.licensesdialog.model.Notice;

/* loaded from: classes.dex */
public class AboutFragment extends Fragment {
    private int id;
    private String name;
    private MainActivity mActivity = null;
    private View.OnClickListener clickLicense = new View.OnClickListener() { // from class: com.easyfitness.-$$Lambda$AboutFragment$qXgYEN7M21eyEGbpsOF2TpygiZg
        @Override // android.view.View.OnClickListener
        public final void onClick(View view) {
            AboutFragment.this.lambda$new$0$AboutFragment(view);
        }
    };

    public /* synthetic */ void lambda$new$0$AboutFragment(View view) {
        new LicensesDialog.Builder(getMainActivity()).setNotices(new Notice(null, null, null, null)).build().show();
    }

    public static AboutFragment newInstance(String str, int i) {
        AboutFragment aboutFragment = new AboutFragment();
        Bundle bundle = new Bundle();
        bundle.putString("name", str);
        bundle.putInt("id", i);
        aboutFragment.setArguments(bundle);
        return aboutFragment;
    }

    @Override // androidx.fragment.app.Fragment
    public void onAttach(Activity activity) {
        super.onAttach(activity);
        this.mActivity = (MainActivity) activity;
    }

    @Override // androidx.fragment.app.Fragment
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        return layoutInflater.inflate(R.layout.tab_about, viewGroup, false);
    }

    public MainActivity getMainActivity() {
        return this.mActivity;
    }
}
