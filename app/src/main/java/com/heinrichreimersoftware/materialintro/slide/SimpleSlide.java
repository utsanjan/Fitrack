package com.heinrichreimersoftware.materialintro.slide;

import android.content.Context;
import android.os.Build;
import android.os.Bundle;
import android.text.Html;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.ColorUtils;
import androidx.fragment.app.Fragment;
import com.easyfitness.R;
import com.heinrichreimersoftware.materialintro.view.parallax.ParallaxSlideFragment;
import java.util.ArrayList;
import java.util.Arrays;

/* loaded from: classes.dex */
public class SimpleSlide implements Slide, RestorableSlide, ButtonCtaSlide {
    private static final int DEFAULT_PERMISSIONS_REQUEST_CODE = 34;
    private final int backgroundDarkRes;
    private final int backgroundRes;
    private View.OnClickListener buttonCtaClickListener;
    private CharSequence buttonCtaLabel;
    private int buttonCtaLabelRes;
    private final boolean canGoBackward;
    private final boolean canGoForward;
    private final CharSequence description;
    private final int descriptionRes;
    private SimpleSlideFragment fragment;
    private final int imageRes;
    private final int layoutRes;
    private String[] permissions;
    private int permissionsRequestCode;
    private final CharSequence title;
    private final int titleRes;

    protected SimpleSlide(Builder builder) {
        this.buttonCtaLabel = null;
        this.buttonCtaLabelRes = 0;
        this.buttonCtaClickListener = null;
        this.fragment = SimpleSlideFragment.newInstance(builder.title, builder.titleRes, builder.description, builder.descriptionRes, builder.imageRes, builder.backgroundRes, builder.layoutRes, builder.permissionsRequestCode);
        this.title = builder.title;
        this.titleRes = builder.titleRes;
        this.description = builder.description;
        this.descriptionRes = builder.descriptionRes;
        this.imageRes = builder.imageRes;
        this.layoutRes = builder.layoutRes;
        this.backgroundRes = builder.backgroundRes;
        this.backgroundDarkRes = builder.backgroundDarkRes;
        this.canGoForward = builder.canGoForward;
        this.canGoBackward = builder.canGoBackward;
        this.permissions = builder.permissions;
        this.permissionsRequestCode = builder.permissionsRequestCode;
        this.buttonCtaLabel = builder.buttonCtaLabel;
        this.buttonCtaLabelRes = builder.buttonCtaLabelRes;
        this.buttonCtaClickListener = builder.buttonCtaClickListener;
        updatePermissions();
    }

    @Override // com.heinrichreimersoftware.materialintro.slide.Slide
    public Fragment getFragment() {
        return this.fragment;
    }

    @Override // com.heinrichreimersoftware.materialintro.slide.RestorableSlide
    public void setFragment(Fragment fragment) {
        if (fragment instanceof SimpleSlideFragment) {
            this.fragment = (SimpleSlideFragment) fragment;
        }
    }

    @Override // com.heinrichreimersoftware.materialintro.slide.Slide
    public int getBackground() {
        return this.backgroundRes;
    }

    @Override // com.heinrichreimersoftware.materialintro.slide.Slide
    public int getBackgroundDark() {
        return this.backgroundDarkRes;
    }

    @Override // com.heinrichreimersoftware.materialintro.slide.Slide
    public boolean canGoForward() {
        updatePermissions();
        return this.canGoForward && this.permissions == null;
    }

    @Override // com.heinrichreimersoftware.materialintro.slide.Slide
    public boolean canGoBackward() {
        return this.canGoBackward;
    }

    @Override // com.heinrichreimersoftware.materialintro.slide.ButtonCtaSlide
    public View.OnClickListener getButtonCtaClickListener() {
        updatePermissions();
        if (this.permissions == null) {
            return this.buttonCtaClickListener;
        }
        return new View.OnClickListener() { // from class: com.heinrichreimersoftware.materialintro.slide.SimpleSlide.1
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                if (SimpleSlide.this.fragment.getActivity() != null) {
                    ActivityCompat.requestPermissions(SimpleSlide.this.fragment.getActivity(), SimpleSlide.this.permissions, SimpleSlide.this.permissionsRequestCode);
                }
            }
        };
    }

    @Override // com.heinrichreimersoftware.materialintro.slide.ButtonCtaSlide
    public CharSequence getButtonCtaLabel() {
        updatePermissions();
        if (this.permissions == null) {
            return this.buttonCtaLabel;
        }
        Context context = this.fragment.getContext();
        if (context != null) {
            return context.getResources().getQuantityText(R.plurals.mi_label_grant_permission, this.permissions.length);
        }
        return null;
    }

    @Override // com.heinrichreimersoftware.materialintro.slide.ButtonCtaSlide
    public int getButtonCtaLabelRes() {
        updatePermissions();
        if (this.permissions == null) {
            return this.buttonCtaLabelRes;
        }
        return 0;
    }

    private synchronized void updatePermissions() {
        if (this.permissions != null) {
            ArrayList arrayList = new ArrayList();
            for (String str : this.permissions) {
                if (this.fragment.getContext() == null || ContextCompat.checkSelfPermission(this.fragment.getContext(), str) != 0) {
                    arrayList.add(str);
                }
            }
            if (arrayList.size() > 0) {
                this.permissions = (String[]) arrayList.toArray(new String[arrayList.size()]);
            } else {
                this.permissions = null;
            }
        } else {
            this.permissions = null;
        }
    }

    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        SimpleSlide simpleSlide = (SimpleSlide) obj;
        if (this.titleRes != simpleSlide.titleRes || this.descriptionRes != simpleSlide.descriptionRes || this.imageRes != simpleSlide.imageRes || this.layoutRes != simpleSlide.layoutRes || this.backgroundRes != simpleSlide.backgroundRes || this.backgroundDarkRes != simpleSlide.backgroundDarkRes || this.canGoForward != simpleSlide.canGoForward || this.canGoBackward != simpleSlide.canGoBackward || this.permissionsRequestCode != simpleSlide.permissionsRequestCode || this.buttonCtaLabelRes != simpleSlide.buttonCtaLabelRes) {
            return false;
        }
        SimpleSlideFragment simpleSlideFragment = this.fragment;
        if (simpleSlideFragment == null ? simpleSlide.fragment != null : !simpleSlideFragment.equals(simpleSlide.fragment)) {
            return false;
        }
        CharSequence charSequence = this.title;
        if (charSequence == null ? simpleSlide.title != null : !charSequence.equals(simpleSlide.title)) {
            return false;
        }
        CharSequence charSequence2 = this.description;
        if (charSequence2 == null ? simpleSlide.description != null : !charSequence2.equals(simpleSlide.description)) {
            return false;
        }
        if (!Arrays.equals(this.permissions, simpleSlide.permissions)) {
            return false;
        }
        CharSequence charSequence3 = this.buttonCtaLabel;
        if (charSequence3 == null ? simpleSlide.buttonCtaLabel != null : !charSequence3.equals(simpleSlide.buttonCtaLabel)) {
            return false;
        }
        View.OnClickListener onClickListener = this.buttonCtaClickListener;
        View.OnClickListener onClickListener2 = simpleSlide.buttonCtaClickListener;
        return onClickListener != null ? onClickListener.equals(onClickListener2) : onClickListener2 == null;
    }

    public int hashCode() {
        SimpleSlideFragment simpleSlideFragment = this.fragment;
        int hashCode = (simpleSlideFragment != null ? simpleSlideFragment.hashCode() : 0) * 31;
        CharSequence charSequence = this.title;
        int hashCode2 = (((hashCode + (charSequence != null ? charSequence.hashCode() : 0)) * 31) + this.titleRes) * 31;
        CharSequence charSequence2 = this.description;
        int hashCode3 = (((((((((((((((((((hashCode2 + (charSequence2 != null ? charSequence2.hashCode() : 0)) * 31) + this.descriptionRes) * 31) + this.imageRes) * 31) + this.layoutRes) * 31) + this.backgroundRes) * 31) + this.backgroundDarkRes) * 31) + (this.canGoForward ? 1 : 0)) * 31) + (this.canGoBackward ? 1 : 0)) * 31) + Arrays.hashCode(this.permissions)) * 31) + this.permissionsRequestCode) * 31;
        CharSequence charSequence3 = this.buttonCtaLabel;
        int hashCode4 = (((hashCode3 + (charSequence3 != null ? charSequence3.hashCode() : 0)) * 31) + this.buttonCtaLabelRes) * 31;
        View.OnClickListener onClickListener = this.buttonCtaClickListener;
        return hashCode4 + (onClickListener != null ? onClickListener.hashCode() : 0);
    }

    public static class Builder {
        private int backgroundRes = 0;
        private int backgroundDarkRes = 0;
        private CharSequence title = null;
        private int titleRes = 0;
        private CharSequence description = null;
        private int descriptionRes = 0;
        private int imageRes = 0;
        private int layoutRes = R.layout.fragment_simple_slide;
        private boolean canGoForward = true;
        private boolean canGoBackward = true;
        private String[] permissions = null;
        private CharSequence buttonCtaLabel = null;
        private int buttonCtaLabelRes = 0;
        private View.OnClickListener buttonCtaClickListener = null;
        private int permissionsRequestCode = 34;

        public Builder background(int i) {
            this.backgroundRes = i;
            return this;
        }

        public Builder backgroundDark(int i) {
            this.backgroundDarkRes = i;
            return this;
        }

        public Builder title(CharSequence charSequence) {
            this.title = charSequence;
            this.titleRes = 0;
            return this;
        }

        public Builder titleHtml(String str) {
            if (Build.VERSION.SDK_INT >= 24) {
                this.title = Html.fromHtml(str, 0);
            } else {
                this.title = Html.fromHtml(str);
            }
            this.titleRes = 0;
            return this;
        }

        public Builder title(int i) {
            this.titleRes = i;
            this.title = null;
            return this;
        }

        public Builder description(CharSequence charSequence) {
            this.description = charSequence;
            this.descriptionRes = 0;
            return this;
        }

        public Builder descriptionHtml(String str) {
            if (Build.VERSION.SDK_INT >= 24) {
                this.description = Html.fromHtml(str, 0);
            } else {
                this.description = Html.fromHtml(str);
            }
            this.descriptionRes = 0;
            return this;
        }

        public Builder description(int i) {
            this.descriptionRes = i;
            this.description = null;
            return this;
        }

        public Builder image(int i) {
            this.imageRes = i;
            return this;
        }

        public Builder layout(int i) {
            this.layoutRes = i;
            return this;
        }

        public Builder scrollable(boolean z) {
            this.layoutRes = z ? R.layout.fragment_simple_slide_scrollable : R.layout.fragment_simple_slide;
            return this;
        }

        public Builder canGoForward(boolean z) {
            this.canGoForward = z;
            return this;
        }

        public Builder canGoBackward(boolean z) {
            this.canGoBackward = z;
            return this;
        }

        public Builder permissions(String[] strArr) {
            this.permissions = strArr;
            return this;
        }

        public Builder permission(String str) {
            this.permissions = new String[]{str};
            return this;
        }

        public Builder permissionsRequestCode(int i) {
            this.permissionsRequestCode = i;
            return this;
        }

        public Builder buttonCtaLabel(CharSequence charSequence) {
            this.buttonCtaLabel = charSequence;
            this.buttonCtaLabelRes = 0;
            return this;
        }

        public Builder buttonCtaLabelHtml(String str) {
            if (Build.VERSION.SDK_INT >= 24) {
                this.buttonCtaLabel = Html.fromHtml(str, 0);
            } else {
                this.buttonCtaLabel = Html.fromHtml(str);
            }
            this.buttonCtaLabelRes = 0;
            return this;
        }

        public Builder buttonCtaLabel(int i) {
            this.buttonCtaLabelRes = i;
            this.buttonCtaLabel = null;
            return this;
        }

        public Builder buttonCtaClickListener(View.OnClickListener onClickListener) {
            this.buttonCtaClickListener = onClickListener;
            return this;
        }

        public SimpleSlide build() {
            if (this.backgroundRes == 0) {
                throw new IllegalArgumentException("You must set a background.");
            }
            return new SimpleSlide(this);
        }
    }

    public static class SimpleSlideFragment extends ParallaxSlideFragment {
        private static final String ARGUMENT_BACKGROUND_RES = "com.heinrichreimersoftware.materialintro.SimpleFragment.ARGUMENT_BACKGROUND_RES";
        private static final String ARGUMENT_DESCRIPTION = "com.heinrichreimersoftware.materialintro.SimpleFragment.ARGUMENT_DESCRIPTION";
        private static final String ARGUMENT_DESCRIPTION_RES = "com.heinrichreimersoftware.materialintro.SimpleFragment.ARGUMENT_DESCRIPTION_RES";
        private static final String ARGUMENT_IMAGE_RES = "com.heinrichreimersoftware.materialintro.SimpleFragment.ARGUMENT_IMAGE_RES";
        private static final String ARGUMENT_LAYOUT_RES = "com.heinrichreimersoftware.materialintro.SimpleFragment.ARGUMENT_LAYOUT_RES";
        private static final String ARGUMENT_PERMISSIONS_REQUEST_CODE = "com.heinrichreimersoftware.materialintro.SimpleFragment.ARGUMENT_PERMISSIONS_REQUEST_CODE";
        private static final String ARGUMENT_TITLE = "com.heinrichreimersoftware.materialintro.SimpleFragment.ARGUMENT_TITLE";
        private static final String ARGUMENT_TITLE_RES = "com.heinrichreimersoftware.materialintro.SimpleFragment.ARGUMENT_TITLE_RES";

        public static SimpleSlideFragment newInstance(CharSequence charSequence, int i, CharSequence charSequence2, int i2, int i3, int i4, int i5, int i6) {
            Bundle bundle = new Bundle();
            bundle.putCharSequence(ARGUMENT_TITLE, charSequence);
            bundle.putInt(ARGUMENT_TITLE_RES, i);
            bundle.putCharSequence(ARGUMENT_DESCRIPTION, charSequence2);
            bundle.putInt(ARGUMENT_DESCRIPTION_RES, i2);
            bundle.putInt(ARGUMENT_IMAGE_RES, i3);
            bundle.putInt(ARGUMENT_BACKGROUND_RES, i4);
            bundle.putInt(ARGUMENT_LAYOUT_RES, i5);
            bundle.putInt(ARGUMENT_PERMISSIONS_REQUEST_CODE, i6);
            SimpleSlideFragment simpleSlideFragment = new SimpleSlideFragment();
            simpleSlideFragment.setArguments(bundle);
            return simpleSlideFragment;
        }

        @Override // androidx.fragment.app.Fragment
        public void onCreate(Bundle bundle) {
            super.onCreate(bundle);
            setRetainInstance(true);
            updateNavigation();
        }

        @Override // androidx.fragment.app.Fragment
        public void onResume() {
            super.onResume();
            updateNavigation();
        }

        @Override // androidx.fragment.app.Fragment
        public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
            int color;
            int color2;
            Bundle arguments = getArguments();
            View inflate = layoutInflater.inflate(arguments.getInt(ARGUMENT_LAYOUT_RES, R.layout.fragment_simple_slide), viewGroup, false);
            TextView textView = (TextView) inflate.findViewById(R.id.mi_title);
            TextView textView2 = (TextView) inflate.findViewById(R.id.mi_description);
            ImageView imageView = (ImageView) inflate.findViewById(R.id.mi_image);
            CharSequence charSequence = arguments.getCharSequence(ARGUMENT_TITLE);
            int i = arguments.getInt(ARGUMENT_TITLE_RES);
            CharSequence charSequence2 = arguments.getCharSequence(ARGUMENT_DESCRIPTION);
            int i2 = arguments.getInt(ARGUMENT_DESCRIPTION_RES);
            int i3 = arguments.getInt(ARGUMENT_IMAGE_RES);
            int i4 = arguments.getInt(ARGUMENT_BACKGROUND_RES);
            if (textView != null) {
                if (charSequence != null) {
                    textView.setText(charSequence);
                    textView.setVisibility(0);
                } else if (i != 0) {
                    textView.setText(i);
                    textView.setVisibility(0);
                } else {
                    textView.setVisibility(8);
                }
            }
            if (textView2 != null) {
                if (charSequence2 != null) {
                    textView2.setText(charSequence2);
                    textView2.setVisibility(0);
                } else if (i2 != 0) {
                    textView2.setText(i2);
                    textView2.setVisibility(0);
                } else {
                    textView2.setVisibility(8);
                }
            }
            if (imageView != null) {
                if (i3 != 0) {
                    imageView.setImageResource(i3);
                    imageView.setVisibility(0);
                } else {
                    imageView.setVisibility(8);
                }
            }
            if (i4 != 0 && ColorUtils.calculateLuminance(ContextCompat.getColor(getContext(), i4)) < 0.6d) {
                color = ContextCompat.getColor(getContext(), R.color.mi_text_color_primary_dark);
                color2 = ContextCompat.getColor(getContext(), R.color.mi_text_color_secondary_dark);
            } else {
                color = ContextCompat.getColor(getContext(), R.color.mi_text_color_primary_light);
                color2 = ContextCompat.getColor(getContext(), R.color.mi_text_color_secondary_light);
            }
            if (textView != null) {
                textView.setTextColor(color);
            }
            if (textView2 != null) {
                textView2.setTextColor(color2);
            }
            return inflate;
        }

        @Override // androidx.fragment.app.Fragment
        public void onRequestPermissionsResult(int i, String[] strArr, int[] iArr) {
            if (i == (getArguments() != null ? getArguments().getInt(ARGUMENT_PERMISSIONS_REQUEST_CODE, 34) : 34)) {
                updateNavigation();
            }
        }
    }
}
