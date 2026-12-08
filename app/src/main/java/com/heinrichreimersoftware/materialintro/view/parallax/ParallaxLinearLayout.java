package com.heinrichreimersoftware.materialintro.view.parallax;

import android.content.Context;
import android.content.res.TypedArray;
import android.util.AttributeSet;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import com.easyfitness.R;

/* loaded from: classes.dex */
public class ParallaxLinearLayout extends LinearLayout implements Parallaxable {
    private float offset;

    public ParallaxLinearLayout(Context context) {
        super(context);
        this.offset = 0.0f;
    }

    public ParallaxLinearLayout(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        this.offset = 0.0f;
    }

    public ParallaxLinearLayout(Context context, AttributeSet attributeSet, int i) {
        super(context, attributeSet, i);
        this.offset = 0.0f;
    }

    @Override // android.widget.LinearLayout, android.view.ViewGroup
    protected boolean checkLayoutParams(ViewGroup.LayoutParams layoutParams) {
        return layoutParams instanceof LayoutParams;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // android.widget.LinearLayout, android.view.ViewGroup
    public LayoutParams generateDefaultLayoutParams() {
        return new LayoutParams(-1, -1);
    }

    @Override // android.widget.LinearLayout, android.view.ViewGroup
    public LayoutParams generateLayoutParams(AttributeSet attributeSet) {
        return new LayoutParams(getContext(), attributeSet);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // android.widget.LinearLayout, android.view.ViewGroup
    public LayoutParams generateLayoutParams(ViewGroup.LayoutParams layoutParams) {
        return new LayoutParams(layoutParams);
    }

    @Override // com.heinrichreimersoftware.materialintro.view.parallax.Parallaxable
    public void setOffset(float f) {
        this.offset = f;
        for (int childCount = getChildCount() - 1; childCount >= 0; childCount--) {
            View childAt = getChildAt(childCount);
            LayoutParams layoutParams = (LayoutParams) childAt.getLayoutParams();
            if (layoutParams.parallaxFactor != 0.0f) {
                childAt.setTranslationX(getWidth() * (-f) * layoutParams.parallaxFactor);
            }
        }
    }

    public static class LayoutParams extends LinearLayout.LayoutParams {
        float parallaxFactor;

        public LayoutParams(Context context, AttributeSet attributeSet) {
            super(context, attributeSet);
            this.parallaxFactor = 0.0f;
            TypedArray obtainStyledAttributes = context.obtainStyledAttributes(attributeSet, R.styleable.ParallaxLayout_Layout);
            this.parallaxFactor = obtainStyledAttributes.getFloat(R.styleable.ParallaxLayout_Layout_layout_parallaxFactor, this.parallaxFactor);
            obtainStyledAttributes.recycle();
        }

        public LayoutParams(int i, int i2) {
            super(i, i2);
            this.parallaxFactor = 0.0f;
        }

        public LayoutParams(int i, int i2, float f) {
            super(i, i2);
            this.parallaxFactor = 0.0f;
            this.parallaxFactor = f;
        }

        public LayoutParams(int i, int i2, int i3) {
            super(i, i2, i3);
            this.parallaxFactor = 0.0f;
        }

        public LayoutParams(int i, int i2, int i3, float f) {
            super(i, i2, i3);
            this.parallaxFactor = 0.0f;
            this.parallaxFactor = f;
        }

        public LayoutParams(ViewGroup.LayoutParams layoutParams) {
            super(layoutParams);
            this.parallaxFactor = 0.0f;
        }

        public LayoutParams(ViewGroup.LayoutParams layoutParams, float f) {
            super(layoutParams);
            this.parallaxFactor = 0.0f;
            this.parallaxFactor = f;
        }

        public LayoutParams(ViewGroup.MarginLayoutParams marginLayoutParams) {
            super(marginLayoutParams);
            this.parallaxFactor = 0.0f;
        }

        public LayoutParams(ViewGroup.MarginLayoutParams marginLayoutParams, float f) {
            super(marginLayoutParams);
            this.parallaxFactor = 0.0f;
            this.parallaxFactor = f;
        }
    }
}
