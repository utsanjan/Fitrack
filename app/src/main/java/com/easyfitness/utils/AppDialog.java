package com.easyfitness.utils;

import android.content.Context;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;

import androidx.annotation.StringRes;
import androidx.appcompat.app.AlertDialog;

import com.easyfitness.R;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

/**
 * Material 3 dialog with the fluent API of the old AppDialog, so existing call sites keep working.
 *
 * <p>As with AppDialog, a button with a click listener does not dismiss the dialog by itself:
 * the listener decides (usually by calling {@link #dismissWithAnimation()}). Buttons without a listener
 * simply close the dialog.
 */
public class AppDialog {
    public static final int NORMAL_TYPE = 0;
    public static final int ERROR_TYPE = 1;
    public static final int SUCCESS_TYPE = 2;
    public static final int WARNING_TYPE = 3;

    public interface OnSweetClickListener {
        void onClick(AppDialog dialog);
    }

    public interface OnItemChosenListener {
        void onChosen(AppDialog dialog, int which);
    }

    private CharSequence[] choiceItems;
    private int choiceChecked = -1;
    private OnItemChosenListener choiceListener;

    /** Shows a single-choice list instead of action buttons (only a Cancel button remains). */
    public AppDialog setSingleChoiceItems(CharSequence[] items, int checked, OnItemChosenListener l) {
        this.choiceItems = items; this.choiceChecked = checked; this.choiceListener = l;
        return this;
    }

    private final Context context;
    private final int type;
    private CharSequence title;
    private CharSequence content;
    private CharSequence confirmText;
    private CharSequence cancelText;
    private CharSequence neutralText;
    private boolean showCancel;
    private boolean cancelable = true;
    private View customView;
    private OnSweetClickListener confirmListener;
    private OnSweetClickListener cancelListener;
    private OnSweetClickListener neutralListener;
    private AlertDialog dialog;

    public AppDialog(Context context) {
        this(context, NORMAL_TYPE);
    }

    public AppDialog(Context context, int type) {
        this.context = context;
        this.type = type;
    }

    public AppDialog setTitleText(CharSequence text) { this.title = text; return this; }

    public AppDialog setTitleText(@StringRes int res) { return setTitleText(context.getString(res)); }

    public AppDialog setContentText(CharSequence text) { this.content = text; return this; }

    public AppDialog setConfirmText(CharSequence text) { this.confirmText = text; return this; }

    public AppDialog setCancelText(CharSequence text) {
        this.cancelText = text;
        this.showCancel = text != null;
        return this;
    }

    public AppDialog setNeutralText(CharSequence text) { this.neutralText = text; return this; }

    public AppDialog showCancelButton(boolean show) { this.showCancel = show; return this; }

    public AppDialog setConfirmClickListener(OnSweetClickListener l) { this.confirmListener = l; return this; }

    public AppDialog setCancelClickListener(OnSweetClickListener l) { this.cancelListener = l; return this; }

    public AppDialog setNeutralClickListener(OnSweetClickListener l) { this.neutralListener = l; return this; }

    public AppDialog setCustomView(View view) { this.customView = view; return this; }

    public void setCancelable(boolean cancelable) {
        this.cancelable = cancelable;
        if (dialog != null) dialog.setCancelable(cancelable);
    }

    public void setCanceledOnTouchOutside(boolean cancel) {
        if (dialog != null) dialog.setCanceledOnTouchOutside(cancel);
    }

    public Context getContext() { return context; }

    public AppDialog show() {
        int iconRes = iconFor(type);
        MaterialAlertDialogBuilder builder = iconRes != 0
                ? new MaterialAlertDialogBuilder(context, com.google.android.material.R.style.ThemeOverlay_Material3_MaterialAlertDialog_Centered)
                : new MaterialAlertDialogBuilder(context);
        if (iconRes != 0) builder.setIcon(iconRes);
        if (title != null) builder.setTitle(title);
        if (content != null) builder.setMessage(content);
        if (customView != null) {
            if (customView.getParent() instanceof ViewGroup) ((ViewGroup) customView.getParent()).removeView(customView);
            FrameLayout frame = new FrameLayout(context);
            int pad = context.getResources().getDimensionPixelSize(R.dimen.dialog_content_padding);
            frame.setPadding(pad, pad / 2, pad, 0);
            frame.addView(customView);
            builder.setView(frame);
        }
        if (choiceItems != null) {
            builder.setSingleChoiceItems(choiceItems, choiceChecked, (d, which) -> {
                if (choiceListener != null) choiceListener.onChosen(this, which);
                dismiss();
            });
            builder.setNegativeButton(android.R.string.cancel, null);
            builder.setCancelable(cancelable);
            dialog = builder.show();
            return this;
        }
        builder.setPositiveButton(confirmText != null ? confirmText : context.getString(android.R.string.ok), null);
        if (showCancel) {
            builder.setNegativeButton(cancelText != null ? cancelText : context.getString(android.R.string.cancel), null);
        }
        if (neutralText != null) builder.setNeutralButton(neutralText, null);
        builder.setCancelable(cancelable);
        dialog = builder.show();
        wire(AlertDialog.BUTTON_POSITIVE, confirmListener);
        wire(AlertDialog.BUTTON_NEGATIVE, cancelListener);
        wire(AlertDialog.BUTTON_NEUTRAL, neutralListener);
        return this;
    }

    private void wire(int which, OnSweetClickListener listener) {
        View button = dialog.getButton(which);
        if (button == null) return;
        button.setOnClickListener(v -> {
            if (listener != null) {
                listener.onClick(this);
            } else {
                dismiss();
            }
        });
    }

    public void dismiss() {
        if (dialog != null && dialog.isShowing()) dialog.dismiss();
    }

    public void dismissWithAnimation() { dismiss(); }

    private static int iconFor(int type) {
        switch (type) {
            case ERROR_TYPE: return R.drawable.ic_m3_error;
            case SUCCESS_TYPE: return R.drawable.ic_m3_check_circle;
            case WARNING_TYPE: return R.drawable.ic_m3_warning;
            default: return 0;
        }
    }
}
