package com.heinrichreimersoftware.materialintro.slide;

import androidx.fragment.app.Fragment;

/* loaded from: classes.dex */
public interface Slide {
    boolean canGoBackward();

    boolean canGoForward();

    int getBackground();

    int getBackgroundDark();

    Fragment getFragment();
}
