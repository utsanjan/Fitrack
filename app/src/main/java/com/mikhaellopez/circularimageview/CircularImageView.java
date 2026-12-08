package com.mikhaellopez.circularimageview;

import com.easyfitness.R;

import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Bitmap;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Shader;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.util.AttributeSet;
import android.view.View;
import android.widget.ImageView;
import androidx.appcompat.widget.AppCompatImageView;
import androidx.core.view.ViewCompat;

/* loaded from: classes.dex */
public class CircularImageView extends AppCompatImageView {
    private static final float DEFAULT_BORDER_WIDTH = 4.0f;
    private static final float DEFAULT_SHADOW_RADIUS = 8.0f;
    private float borderWidth;
    private int canvasSize;
    private ColorFilter colorFilter;
    private Drawable drawable;
    private Bitmap image;
    private Paint paint;
    private Paint paintBackground;
    private Paint paintBorder;
    private int shadowColor;
    private ShadowGravity shadowGravity;
    private float shadowRadius;

    public CircularImageView(Context context) {
        this(context, null);
    }

    public CircularImageView(Context context, AttributeSet attributeSet) {
        this(context, attributeSet, 0);
    }

    public CircularImageView(Context context, AttributeSet attributeSet, int i) {
        super(context, attributeSet, i);
        this.shadowColor = ViewCompat.MEASURED_STATE_MASK;
        this.shadowGravity = ShadowGravity.BOTTOM;
        init(context, attributeSet, i);
    }

    private void init(Context context, AttributeSet attributeSet, int i) {
        Paint paint = new Paint();
        this.paint = paint;
        paint.setAntiAlias(true);
        Paint paint2 = new Paint();
        this.paintBorder = paint2;
        paint2.setAntiAlias(true);
        Paint paint3 = new Paint();
        this.paintBackground = paint3;
        paint3.setAntiAlias(true);
        TypedArray obtainStyledAttributes = context.obtainStyledAttributes(attributeSet, R.styleable.CircularImageView, i, 0);
        if (obtainStyledAttributes.getBoolean(R.styleable.CircularImageView_civ_border, true)) {
            setBorderWidth(obtainStyledAttributes.getDimension(R.styleable.CircularImageView_civ_border_width, getContext().getResources().getDisplayMetrics().density * DEFAULT_BORDER_WIDTH));
            setBorderColor(obtainStyledAttributes.getColor(R.styleable.CircularImageView_civ_border_color, -1));
        }
        setBackgroundColor(obtainStyledAttributes.getColor(R.styleable.CircularImageView_civ_background_color, -1));
        if (obtainStyledAttributes.getBoolean(R.styleable.CircularImageView_civ_shadow, false)) {
            this.shadowRadius = DEFAULT_SHADOW_RADIUS;
            drawShadow(obtainStyledAttributes.getFloat(R.styleable.CircularImageView_civ_shadow_radius, this.shadowRadius), obtainStyledAttributes.getColor(R.styleable.CircularImageView_civ_shadow_color, this.shadowColor));
            this.shadowGravity = ShadowGravity.fromValue(obtainStyledAttributes.getInteger(R.styleable.CircularImageView_civ_shadow_gravity, ShadowGravity.BOTTOM.getValue()));
        }
        obtainStyledAttributes.recycle();
    }

    public void setBorderWidth(float f) {
        this.borderWidth = f;
        requestLayout();
        invalidate();
    }

    public void setBorderColor(int i) {
        Paint paint = this.paintBorder;
        if (paint != null) {
            paint.setColor(i);
        }
        invalidate();
    }

    @Override // android.view.View
    public void setBackgroundColor(int i) {
        Paint paint = this.paintBackground;
        if (paint != null) {
            paint.setColor(i);
        }
        invalidate();
    }

    public void addShadow() {
        if (this.shadowRadius == 0.0f) {
            this.shadowRadius = DEFAULT_SHADOW_RADIUS;
        }
        drawShadow(this.shadowRadius, this.shadowColor);
        invalidate();
    }

    public void setShadowRadius(float f) {
        drawShadow(f, this.shadowColor);
        invalidate();
    }

    public void setShadowColor(int i) {
        drawShadow(this.shadowRadius, i);
        invalidate();
    }

    public void setShadowGravity(ShadowGravity shadowGravity) {
        this.shadowGravity = shadowGravity;
        invalidate();
    }

    @Override // android.widget.ImageView
    public void setColorFilter(ColorFilter colorFilter) {
        if (this.colorFilter == colorFilter) {
            return;
        }
        this.colorFilter = colorFilter;
        this.drawable = null;
        invalidate();
    }

    @Override // android.widget.ImageView
    public ImageView.ScaleType getScaleType() {
        ImageView.ScaleType scaleType = super.getScaleType();
        return (scaleType == null || scaleType != ImageView.ScaleType.CENTER_INSIDE) ? ImageView.ScaleType.CENTER_CROP : scaleType;
    }

    @Override // android.widget.ImageView
    public void setScaleType(ImageView.ScaleType scaleType) {
        if (scaleType != ImageView.ScaleType.CENTER_CROP && scaleType != ImageView.ScaleType.CENTER_INSIDE) {
            throw new IllegalArgumentException(String.format("ScaleType %s not supported. Just ScaleType.CENTER_CROP & ScaleType.CENTER_INSIDE are available for this library.", scaleType));
        }
        super.setScaleType(scaleType);
    }

    @Override // android.widget.ImageView, android.view.View
    public void onDraw(Canvas canvas) {
        loadBitmap();
        if (this.image == null) {
            return;
        }
        if (!isInEditMode()) {
            this.canvasSize = Math.min(canvas.getWidth(), canvas.getHeight());
        }
        float f = this.canvasSize;
        float f2 = this.borderWidth;
        float f3 = this.shadowRadius * 2.0f;
        float f4 = ((int) (f - (f2 * 2.0f))) / 2;
        canvas.drawCircle(f4 + f2, f4 + f2, (f2 + f4) - f3, this.paintBorder);
        float f5 = this.borderWidth;
        float f6 = f4 - f3;
        canvas.drawCircle(f4 + f5, f5 + f4, f6, this.paintBackground);
        float f7 = this.borderWidth;
        canvas.drawCircle(f4 + f7, f4 + f7, f6, this.paint);
    }

    private void loadBitmap() {
        if (this.drawable == getDrawable()) {
            return;
        }
        Drawable drawable = getDrawable();
        this.drawable = drawable;
        this.image = drawableToBitmap(drawable);
        updateShader();
    }

    @Override // android.view.View
    protected void onSizeChanged(int i, int i2, int i3, int i4) {
        super.onSizeChanged(i, i2, i3, i4);
        this.canvasSize = Math.min(i, i2);
        if (this.image != null) {
            updateShader();
        }
    }

    private void drawShadow(float f, int i) {
        this.shadowRadius = f;
        this.shadowColor = i;
        setLayerType(1, this.paintBorder);
        int i2 = AnonymousClass1.$SwitchMap$com$mikhaellopez$circularimageview$CircularImageView$ShadowGravity[this.shadowGravity.ordinal()];
        float dx = 0.0f;
        float dy = 0.0f;
        if (i2 == 2) {
            dy = (-f) / 2.0f;
        } else if (i2 == 3) {
            dy = f / 2.0f;
        } else if (i2 == 4) {
            dx = (-f) / 2.0f;
        } else if (i2 == 5) {
            dx = f / 2.0f;
        }
        this.paintBorder.setShadowLayer(f, dx, dy, i);
    }

    private void updateShader() {
        float width;
        float height;
        int height2;
        float height3;
        float width2;
        int width3;
        float f;
        float f2;
        if (this.image == null) {
            return;
        }
        BitmapShader bitmapShader = new BitmapShader(this.image, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP);
        int i = AnonymousClass1.$SwitchMap$android$widget$ImageView$ScaleType[getScaleType().ordinal()];
        float f3 = 0.0f;
        if (i == 1) {
            if (this.image.getWidth() * getHeight() > getWidth() * this.image.getHeight()) {
                height3 = getHeight() / this.image.getHeight();
                width2 = getWidth();
                width3 = this.image.getWidth();
                f2 = (width2 - (width3 * height3)) * 0.5f;
                f3 = height3;
                f = 0.0f;
                Matrix matrix = new Matrix();
                matrix.setScale(f3, f3);
                matrix.postTranslate(f2, f);
                bitmapShader.setLocalMatrix(matrix);
                this.paint.setShader(bitmapShader);
                this.paint.setColorFilter(this.colorFilter);
            }
            width = getWidth() / this.image.getWidth();
            height = getHeight();
            height2 = this.image.getHeight();
            f3 = width;
            f = (height - (height2 * width)) * 0.5f;
            f2 = 0.0f;
            Matrix matrix2 = new Matrix();
            matrix2.setScale(f3, f3);
            matrix2.postTranslate(f2, f);
            bitmapShader.setLocalMatrix(matrix2);
            this.paint.setShader(bitmapShader);
            this.paint.setColorFilter(this.colorFilter);
        }
        if (i == 2) {
            if (this.image.getWidth() * getHeight() < getWidth() * this.image.getHeight()) {
                height3 = getHeight() / this.image.getHeight();
                width2 = getWidth();
                width3 = this.image.getWidth();
                f2 = (width2 - (width3 * height3)) * 0.5f;
                f3 = height3;
                f = 0.0f;
                Matrix matrix22 = new Matrix();
                matrix22.setScale(f3, f3);
                matrix22.postTranslate(f2, f);
                bitmapShader.setLocalMatrix(matrix22);
                this.paint.setShader(bitmapShader);
                this.paint.setColorFilter(this.colorFilter);
            }
            width = getWidth() / this.image.getWidth();
            height = getHeight();
            height2 = this.image.getHeight();
            f3 = width;
            f = (height - (height2 * width)) * 0.5f;
            f2 = 0.0f;
            Matrix matrix222 = new Matrix();
            matrix222.setScale(f3, f3);
            matrix222.postTranslate(f2, f);
            bitmapShader.setLocalMatrix(matrix222);
            this.paint.setShader(bitmapShader);
            this.paint.setColorFilter(this.colorFilter);
        }
        f = 0.0f;
        f2 = 0.0f;
        Matrix matrix2222 = new Matrix();
        matrix2222.setScale(f3, f3);
        matrix2222.postTranslate(f2, f);
        bitmapShader.setLocalMatrix(matrix2222);
        this.paint.setShader(bitmapShader);
        this.paint.setColorFilter(this.colorFilter);
    }

    /* renamed from: com.mikhaellopez.circularimageview.CircularImageView$1, reason: invalid class name */
    static /* synthetic */ class AnonymousClass1 {
        static final /* synthetic */ int[] $SwitchMap$android$widget$ImageView$ScaleType;
        static final /* synthetic */ int[] $SwitchMap$com$mikhaellopez$circularimageview$CircularImageView$ShadowGravity;

        static {
            int[] iArr = new int[ImageView.ScaleType.values().length];
            $SwitchMap$android$widget$ImageView$ScaleType = iArr;
            try {
                iArr[ImageView.ScaleType.CENTER_CROP.ordinal()] = 1;
            } catch (NoSuchFieldError unused) {
            }
            try {
                $SwitchMap$android$widget$ImageView$ScaleType[ImageView.ScaleType.CENTER_INSIDE.ordinal()] = 2;
            } catch (NoSuchFieldError unused2) {
            }
            int[] iArr2 = new int[ShadowGravity.values().length];
            $SwitchMap$com$mikhaellopez$circularimageview$CircularImageView$ShadowGravity = iArr2;
            try {
                iArr2[ShadowGravity.CENTER.ordinal()] = 1;
            } catch (NoSuchFieldError unused3) {
            }
            try {
                $SwitchMap$com$mikhaellopez$circularimageview$CircularImageView$ShadowGravity[ShadowGravity.TOP.ordinal()] = 2;
            } catch (NoSuchFieldError unused4) {
            }
            try {
                $SwitchMap$com$mikhaellopez$circularimageview$CircularImageView$ShadowGravity[ShadowGravity.BOTTOM.ordinal()] = 3;
            } catch (NoSuchFieldError unused5) {
            }
            try {
                $SwitchMap$com$mikhaellopez$circularimageview$CircularImageView$ShadowGravity[ShadowGravity.START.ordinal()] = 4;
            } catch (NoSuchFieldError unused6) {
            }
            try {
                $SwitchMap$com$mikhaellopez$circularimageview$CircularImageView$ShadowGravity[ShadowGravity.END.ordinal()] = 5;
            } catch (NoSuchFieldError unused7) {
            }
        }
    }

    private Bitmap drawableToBitmap(Drawable drawable) {
        if (drawable == null) {
            return null;
        }
        if (drawable instanceof BitmapDrawable) {
            return ((BitmapDrawable) drawable).getBitmap();
        }
        try {
            Bitmap createBitmap = Bitmap.createBitmap(drawable.getIntrinsicWidth(), drawable.getIntrinsicHeight(), Bitmap.Config.ARGB_8888);
            Canvas canvas = new Canvas(createBitmap);
            drawable.setBounds(0, 0, canvas.getWidth(), canvas.getHeight());
            drawable.draw(canvas);
            return createBitmap;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    @Override // android.widget.ImageView, android.view.View
    protected void onMeasure(int i, int i2) {
        setMeasuredDimension(measureWidth(i), measureHeight(i2));
    }

    private int measureWidth(int i) {
        int mode = View.MeasureSpec.getMode(i);
        int size = View.MeasureSpec.getSize(i);
        return (mode == 1073741824 || mode == Integer.MIN_VALUE) ? size : this.canvasSize;
    }

    private int measureHeight(int i) {
        int mode = View.MeasureSpec.getMode(i);
        int size = View.MeasureSpec.getSize(i);
        if (mode != 1073741824 && mode != Integer.MIN_VALUE) {
            size = this.canvasSize;
        }
        return size + 2;
    }

    public enum ShadowGravity {
        CENTER,
        TOP,
        BOTTOM,
        START,
        END;

        public int getValue() {
            int i = AnonymousClass1.$SwitchMap$com$mikhaellopez$circularimageview$CircularImageView$ShadowGravity[ordinal()];
            int i2 = 1;
            if (i != 1) {
                i2 = 2;
                if (i != 2) {
                    i2 = 3;
                    if (i != 3) {
                        i2 = 4;
                        if (i != 4) {
                            if (i == 5) {
                                return 5;
                            }
                            throw new IllegalArgumentException("Not value available for this ShadowGravity: " + this);
                        }
                    }
                }
            }
            return i2;
        }

        public static ShadowGravity fromValue(int i) {
            if (i == 1) {
                return CENTER;
            }
            if (i == 2) {
                return TOP;
            }
            if (i == 3) {
                return BOTTOM;
            }
            if (i == 4) {
                return START;
            }
            if (i == 5) {
                return END;
            }
            throw new IllegalArgumentException("This value is not supported for ShadowGravity: " + i);
        }
    }
}
