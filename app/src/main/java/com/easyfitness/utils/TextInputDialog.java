package com.easyfitness.utils;

import android.content.Context;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.WindowManager;
import android.view.inputmethod.EditorInfo;

import androidx.appcompat.app.AlertDialog;

import com.easyfitness.R;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

/** A Material 3 dialog with one outlined text field, used for naming and sharing. */
public final class TextInputDialog {

    /** Gets the entered text; return an error message to keep the dialog open, or null to close it. */
    public interface OnSubmit {
        String onSubmit(String text);
    }

    private TextInputDialog() {}

    /**
     * Shows the dialog. An empty entry shows {@code emptyError} under the field instead of closing.
     * Set {@code multiLine} for longer text (the field grows and Enter adds a line).
     */
    public static AlertDialog show(Context context, CharSequence title, CharSequence message,
                                   CharSequence hint, String initial, boolean multiLine,
                                   CharSequence positive, CharSequence emptyError,
                                   OnSubmit onSubmit, Runnable onCancel) {
        View body = LayoutInflater.from(context).inflate(R.layout.dialog_text_input, null);
        TextInputLayout layout = body.findViewById(R.id.dialogInputLayout);
        TextInputEditText input = body.findViewById(R.id.dialogInput);
        layout.setHint(hint);
        if (multiLine) {
            input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE
                    | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
            input.setMaxLines(6);
            input.setImeOptions(EditorInfo.IME_ACTION_NONE);
            layout.setEndIconMode(TextInputLayout.END_ICON_NONE);
        }
        if (initial != null) {
            input.setText(initial);
            input.setSelection(0, initial.length());
        }

        MaterialAlertDialogBuilder builder = new MaterialAlertDialogBuilder(context)
                .setTitle(title)
                .setView(body)
                .setPositiveButton(positive, null)
                .setNegativeButton(R.string.global_cancel, (d, w) -> { if (onCancel != null) onCancel.run(); });
        if (message != null) builder.setMessage(message);
        AlertDialog dialog = builder.create();
        dialog.setCanceledOnTouchOutside(onCancel == null);
        if (onCancel != null) dialog.setOnCancelListener(d -> onCancel.run());

        Runnable submit = () -> {
            String text = input.getText() == null ? "" : input.getText().toString().trim();
            if (text.isEmpty()) {
                if (emptyError != null) layout.setError(emptyError);
                return;
            }
            String error = onSubmit.onSubmit(text);
            if (error != null) {
                layout.setError(error);
                return;
            }
            dialog.dismiss();
        };
        input.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) {}
            @Override public void afterTextChanged(Editable s) { layout.setError(null); }
        });
        if (!multiLine) {
            input.setOnEditorActionListener((v, actionId, event) -> {
                if (actionId == EditorInfo.IME_ACTION_DONE) { submit.run(); return true; }
                return false;
            });
        }
        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> submit.run()));
        if (dialog.getWindow() != null) {
            dialog.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE);
        }
        dialog.show();
        input.requestFocus();
        return dialog;
    }
}
