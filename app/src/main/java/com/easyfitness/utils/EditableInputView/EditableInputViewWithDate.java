package com.easyfitness.utils.EditableInputView;

import android.app.DatePickerDialog;
import android.content.Context;
import android.util.AttributeSet;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import com.easyfitness.utils.AppDialog;
import com.easyfitness.R;
import com.easyfitness.utils.DateConverter;
import java.util.Calendar;
import java.util.Date;

/* loaded from: classes.dex */
public class EditableInputViewWithDate extends EditableInputView implements DatePickerDialog.OnDateSetListener {
    private Date date;
    private TextView dateEditView;

    private EditableInputViewWithDate getEditableInputViewWithDate() {
        return this;
    }

    public EditableInputViewWithDate(Context context) {
        super(context);
        this.dateEditView = null;
        init(context, null);
    }

    public EditableInputViewWithDate(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        this.dateEditView = null;
        init(context, attributeSet);
    }

    public EditableInputViewWithDate(Context context, AttributeSet attributeSet, int i) {
        super(context, attributeSet, i);
        this.dateEditView = null;
        init(context, attributeSet);
    }

    @Override // com.easyfitness.utils.EditableInputView.EditableInputView, android.app.DatePickerDialog.OnDateSetListener
    public void onDateSet(DatePicker datePicker, int i, int i2, int i3) {
        Date dateToDate = DateConverter.dateToDate(i, i2, i3);
        this.date = dateToDate;
        TextView textView = this.dateEditView;
        if (textView != null) {
            textView.setText(DateConverter.dateToLocalDateStr(dateToDate, getContext()));
        }
        if (this.mConfirmClickListener != null) {
            this.mConfirmClickListener.onTextChanged(this);
        }
    }

    @Override // com.easyfitness.utils.EditableInputView.EditableInputView
    protected void editDialog(Context context) {
        final TextView textView = new TextView(getContext());
        Date newDate = DateConverter.getNewDate();
        this.date = newDate;
        textView.setText(DateConverter.dateToLocalDateStr(newDate, getContext()));
        textView.setTextSize(2, 16.0f);
        textView.setGravity(17);
        textView.setOnClickListener(new View.OnClickListener() { // from class: com.easyfitness.utils.EditableInputView.-$$Lambda$EditableInputViewWithDate$9Vpi1pkLX-RpTr8h4q-Ow7jH6QQ
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                EditableInputViewWithDate.this.lambda$editDialog$0$EditableInputViewWithDate(textView, view);
            }
        });
        final EditText editText = new EditText(getContext());
        if (getText().contentEquals("-")) {
            editText.setText("");
            editText.setHint("Enter date and value here");
        } else {
            editText.setText(getText());
        }
        editText.setInputType(8194);
        editText.setGravity(17);
        editText.requestFocus();
        editText.selectAll();
        LinearLayout linearLayout = new LinearLayout(getContext().getApplicationContext());
        linearLayout.setOrientation(1);
        linearLayout.addView(textView);
        linearLayout.addView(editText);
        AppDialog confirmClickListener = new AppDialog(getContext(), 0).setTitleText(getContext().getString(R.string.edit_value)).showCancelButton(true).setCancelText(getContext().getString(R.string.global_cancel)).setConfirmText(getContext().getString(R.string.AddLabel)).setConfirmClickListener(new AppDialog.OnSweetClickListener() { // from class: com.easyfitness.utils.EditableInputView.-$$Lambda$EditableInputViewWithDate$ic83krMNv4-MM1Vh4L_NlwPlW6w
            @Override // com.easyfitness.utils.AppDialog.OnSweetClickListener
            public final void onClick(AppDialog sweetAlertDialog) {
                EditableInputViewWithDate.this.lambda$editDialog$1$EditableInputViewWithDate(editText, sweetAlertDialog);
            }
        });
        confirmClickListener.setCustomView(linearLayout);
        confirmClickListener.show();
    }

    public /* synthetic */ void lambda$editDialog$0$EditableInputViewWithDate(TextView textView, View view) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(DateConverter.getNewDate());
        int i = calendar.get(5);
        int i2 = calendar.get(2);
        DatePickerDialog datePickerDialog = new DatePickerDialog(getContext(), getEditableInputViewWithDate(), calendar.get(1), i2, i);
        this.dateEditView = textView;
        datePickerDialog.show();
    }

    public /* synthetic */ void lambda$editDialog$1$EditableInputViewWithDate(EditText editText, AppDialog sweetAlertDialog) {
        InputMethodManager inputMethodManager = (InputMethodManager) getContext().getSystemService("input_method");
        if (inputMethodManager != null) {
            inputMethodManager.hideSoftInputFromWindow(editText.getWindowToken(), 0);
        }
        setText(editText.getText().toString());
        if (this.mConfirmClickListener != null) {
            this.mConfirmClickListener.onTextChanged(this);
        }
        sweetAlertDialog.dismissWithAnimation();
    }

    public Date getDate() {
        return this.date;
    }
}
