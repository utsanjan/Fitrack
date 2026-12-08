package com.easyfitness.utils.EditableInputView;

import android.app.DatePickerDialog;
import android.content.Context;
import android.text.InputType;
import android.util.AttributeSet;
import android.view.inputmethod.InputMethodManager;
import android.widget.DatePicker;
import android.widget.LinearLayout;
import com.easyfitness.R;
import com.easyfitness.utils.AppDialog;
import com.easyfitness.utils.DateConverter;
import com.easyfitness.utils.M3Pickers;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import java.util.Calendar;
import java.util.Date;

/**
 * A value that is recorded with a date (weight, body fat, ...). Its dialog asks for both;
 * nothing is saved until the user confirms.
 */
public class EditableInputViewWithDate extends EditableInputView implements DatePickerDialog.OnDateSetListener {
    private Date date;
    private TextInputEditText dialogDateField;

    public EditableInputViewWithDate(Context context) {
        super(context);
        init(context, null);
    }

    public EditableInputViewWithDate(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        init(context, attributeSet);
    }

    public EditableInputViewWithDate(Context context, AttributeSet attributeSet, int i) {
        super(context, attributeSet, i);
        init(context, attributeSet);
    }

    /** Date chosen in the picker: only updates the dialog; the value is saved on confirm. */
    @Override
    public void onDateSet(DatePicker datePicker, int year, int month, int day) {
        this.date = DateConverter.dateToDate(year, month, day);
        if (this.dialogDateField != null) {
            this.dialogDateField.setText(DateConverter.dateToLocalDateStr(this.date, getContext()));
        }
    }

    private TextInputLayout outlinedField(Context context, CharSequence hint) {
        TextInputLayout layout = new TextInputLayout(context, null, com.google.android.material.R.attr.textInputOutlinedStyle);
        layout.setHint(hint);
        return layout;
    }

    @Override
    protected void editDialog(Context context) {
        this.date = DateConverter.getNewDate();
        int gap = (int) (12 * context.getResources().getDisplayMetrics().density);

        TextInputLayout dateLayout = outlinedField(context, context.getString(R.string.DateLabel));
        dateLayout.setStartIconDrawable(R.drawable.ic_m3_event);
        TextInputEditText dateField = new TextInputEditText(dateLayout.getContext());
        dateField.setText(DateConverter.dateToLocalDateStr(this.date, context));
        dateField.setFocusable(false);
        dateField.setCursorVisible(false);
        dateField.setInputType(InputType.TYPE_NULL);
        dateLayout.addView(dateField, new LinearLayout.LayoutParams(-1, -2));
        Runnable pickDate = () -> {
            Calendar calendar = Calendar.getInstance();
            calendar.setTime(this.date);
            M3Pickers.showDate(getContext(), calendar, this);
        };
        dateField.setOnClickListener(v -> pickDate.run());
        dateLayout.setStartIconOnClickListener(v -> pickDate.run());
        this.dialogDateField = dateField;

        CharSequence label = getContentDescription();
        TextInputLayout valueLayout = outlinedField(context, label != null ? label : context.getString(R.string.edit_value));
        final TextInputEditText valueField = new TextInputEditText(valueLayout.getContext());
        String current = getText().trim();
        valueField.setText(current.equals("-") ? "" : current);
        valueField.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        valueField.setSelectAllOnFocus(true);
        valueLayout.addView(valueField, new LinearLayout.LayoutParams(-1, -2));

        LinearLayout content = new LinearLayout(context);
        content.setOrientation(LinearLayout.VERTICAL);
        content.addView(dateLayout, new LinearLayout.LayoutParams(-1, -2));
        LinearLayout.LayoutParams valueParams = new LinearLayout.LayoutParams(-1, -2);
        valueParams.topMargin = gap;
        content.addView(valueLayout, valueParams);

        AppDialog dialog = new AppDialog(context, 0)
                .setTitleText(label != null ? label : context.getString(R.string.edit_value))
                .setCancelText(context.getString(R.string.global_cancel))
                .setConfirmText(context.getString(R.string.AddLabel))
                .setConfirmClickListener(d -> {
                    String value = valueField.getText() == null ? "" : valueField.getText().toString().trim();
                    if (value.isEmpty()) {
                        valueLayout.setError(context.getString(R.string.value_missing));
                        return;
                    }
                    InputMethodManager imm = (InputMethodManager) getContext().getSystemService(Context.INPUT_METHOD_SERVICE);
                    if (imm != null) imm.hideSoftInputFromWindow(valueField.getWindowToken(), 0);
                    setText(value);
                    if (this.mConfirmClickListener != null) this.mConfirmClickListener.onTextChanged(this);
                    this.dialogDateField = null;
                    d.dismiss();
                });
        dialog.setCustomView(content);
        dialog.show();
        valueField.requestFocus();
    }

    public Date getDate() {
        return this.date;
    }
}
