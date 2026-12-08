package com.easyfitness.fonte;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.fragment.app.Fragment;
import androidx.viewpager.widget.ViewPager;
import com.easyfitness.MainActivity;
import com.easyfitness.R;
import com.ogaclejapan.smarttablayout.utils.v4.FragmentPagerItemAdapter;
import com.ogaclejapan.smarttablayout.utils.v4.FragmentPagerItems;

/* loaded from: classes.dex */
public class FontesPagerFragment extends Fragment {
    private int id;
    private String name;
    FragmentPagerItemAdapter pagerAdapter = null;
    ViewPager mViewPager = null;
    private FontesFragment mpFontesFrag = null;
    private FonteHistoryFragment mpHistoryFrag = null;
    private FonteGraphFragment mpGraphFrag = null;

    public void onPageSelected(int i) {
    }

    public static FontesPagerFragment newInstance(String str, int i) {
        FontesPagerFragment fontesPagerFragment = new FontesPagerFragment();
        Bundle bundle = new Bundle();
        bundle.putString("name", str);
        bundle.putInt("id", i);
        fontesPagerFragment.setArguments(bundle);
        return fontesPagerFragment;
    }

    @Override // androidx.fragment.app.Fragment
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        View inflate = layoutInflater.inflate(R.layout.pager, viewGroup, false);
        ViewPager viewPager = (ViewPager) inflate.findViewById(R.id.pager);
        this.mViewPager = viewPager;
        if (viewPager.getAdapter() == null) {
            Bundle arguments = getArguments();
            arguments.putLong("machineID", -1L);
            arguments.putLong("machineProfile", -1L);
            FragmentPagerItemAdapter fragmentPagerItemAdapter = new FragmentPagerItemAdapter(getChildFragmentManager(), FragmentPagerItems.with(getContext()).add(R.string.ExerciceLabel, FontesFragment.class).add(R.string.GraphLabel, FonteGraphFragment.class, arguments).add(R.string.HistoryLabel, FonteHistoryFragment.class, arguments).create());
            this.pagerAdapter = fragmentPagerItemAdapter;
            this.mViewPager.setAdapter(fragmentPagerItemAdapter);
            com.google.android.material.tabs.TabLayout smartTabLayout = (com.google.android.material.tabs.TabLayout) inflate.findViewById(R.id.viewpagertab);
            smartTabLayout.setupWithViewPager(this.mViewPager);
            this.mViewPager.addOnPageChangeListener(new ViewPager.OnPageChangeListener() { // from class: com.easyfitness.fonte.FontesPagerFragment.1
                @Override // androidx.viewpager.widget.ViewPager.OnPageChangeListener
                public void onPageScrollStateChanged(int i) {
                }

                @Override // androidx.viewpager.widget.ViewPager.OnPageChangeListener
                public void onPageScrolled(int i, float f, int i2) {
                }

                @Override // androidx.viewpager.widget.ViewPager.OnPageChangeListener
                public void onPageSelected(int i) {
                    Fragment page = FontesPagerFragment.this.pagerAdapter.getPage(i);
                    if (page != null) {
                        page.onHiddenChanged(false);
                    }
                }
            });
        }
        return inflate;
    }

    public ViewPager getViewPager() {
        return (ViewPager) getView().findViewById(R.id.pager);
    }

    public FragmentPagerItemAdapter getViewPagerAdapter() {
        return (FragmentPagerItemAdapter) ((ViewPager) getView().findViewById(R.id.pager)).getAdapter();
    }

    @Override // androidx.fragment.app.Fragment
    public void onActivityCreated(Bundle bundle) {
        super.onActivityCreated(bundle);
    }

    @Override // androidx.fragment.app.Fragment
    public void onSaveInstanceState(Bundle bundle) {
        super.onSaveInstanceState(bundle);
    }

    @Override // androidx.fragment.app.Fragment
    public void onHiddenChanged(boolean z) {
        if (z || getViewPagerAdapter() == null) {
            return;
        }
        for (int i = 0; i < 3; i++) {
            Fragment page = getViewPagerAdapter().getPage(i);
            if (page != null) {
                page.onHiddenChanged(false);
            }
        }
    }

    public FontesFragment getFontesFragment() {
        if (this.mpFontesFrag == null) {
            this.mpFontesFrag = (FontesFragment) getChildFragmentManager().findFragmentByTag(MainActivity.FONTES);
        }
        if (this.mpFontesFrag == null) {
            this.mpFontesFrag = FontesFragment.newInstance(MainActivity.FONTES, 1);
        }
        return this.mpFontesFrag;
    }

    public FonteGraphFragment getGraphFragment() {
        if (this.mpGraphFrag == null) {
            this.mpGraphFrag = (FonteGraphFragment) getChildFragmentManager().findFragmentByTag(MainActivity.GRAPHIC);
        }
        if (this.mpGraphFrag == null) {
            this.mpGraphFrag = FonteGraphFragment.newInstance(MainActivity.GRAPHIC, 2);
        }
        return this.mpGraphFrag;
    }

    public FonteHistoryFragment getHistoricFragment() {
        if (this.mpHistoryFrag == null) {
            this.mpHistoryFrag = (FonteHistoryFragment) getChildFragmentManager().findFragmentByTag(MainActivity.HISTORY);
        }
        if (this.mpHistoryFrag == null) {
            this.mpHistoryFrag = FonteHistoryFragment.newInstance(-1L, -1L);
        }
        return this.mpHistoryFrag;
    }
}
