package com.heinrichreimersoftware.materialintro.view.parallax;

import android.os.Bundle;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import com.heinrichreimersoftware.materialintro.app.SlideFragment;
import java.util.LinkedList;

/* loaded from: classes.dex */
public class ParallaxSlideFragment extends SlideFragment implements Parallaxable {
    private Parallaxable parallaxLayout;

    @Override // androidx.fragment.app.Fragment
    public void onViewCreated(View view, Bundle bundle) {
        this.parallaxLayout = findParallaxLayout(view);
    }

    public Parallaxable findParallaxLayout(View view) {
        LinkedList linkedList = new LinkedList();
        linkedList.add(view);
        while (!linkedList.isEmpty()) {
            KeyEvent.Callback callback = (View) linkedList.remove();
            if (callback instanceof Parallaxable) {
                return (Parallaxable) callback;
            }
            if (callback instanceof ViewGroup) {
                ViewGroup viewGroup = (ViewGroup) callback;
                for (int childCount = viewGroup.getChildCount() - 1; childCount >= 0; childCount--) {
                    linkedList.add(viewGroup.getChildAt(childCount));
                }
            }
        }
        return null;
    }

    @Override // com.heinrichreimersoftware.materialintro.view.parallax.Parallaxable
    public void setOffset(float f) {
        Parallaxable parallaxable = this.parallaxLayout;
        if (parallaxable != null) {
            parallaxable.setOffset(f);
        }
    }
}
