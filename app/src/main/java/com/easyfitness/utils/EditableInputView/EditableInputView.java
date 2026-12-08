package com.easyfitness.utils.EditableInputView;

import android.app.DatePickerDialog;
import android.content.Context;
import android.content.res.TypedArray;
import android.util.AttributeSet;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import com.easyfitness.utils.AppDialog;
import com.easyfitness.R;
import com.easyfitness.utils.DateConverter;
import java.util.Calendar;

/* loaded from: classes.dex */
public class EditableInputView extends RelativeLayout implements DatePickerDialog.OnDateSetListener {
    protected AppDialog customDialog;
    protected View editButton;
    protected OnTextChangedListener mConfirmClickListener;
    private CustomerDialogBuilder mCustomerDialogBuilder;
    protected View rootView;
    private int textViewInputType;
    protected TextView valueTextView;

    public interface CustomerDialogBuilder {
        AppDialog customerDialogBuilder(EditableInputView editableInputView);
    }

    public interface OnTextChangedListener {
        void onTextChanged(EditableInputView editableInputView);
    }

    public EditableInputView(Context context) {
        super(context);
        this.customDialog = null;
        this.mConfirmClickListener = null;
        this.textViewInputType = 2;
        this.mCustomerDialogBuilder = null;
        init(context, null);
    }

    public EditableInputView(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        this.customDialog = null;
        this.mConfirmClickListener = null;
        this.textViewInputType = 2;
        this.mCustomerDialogBuilder = null;
        init(context, attributeSet);
    }

    public EditableInputView(Context context, AttributeSet attributeSet, int i) {
        super(context, attributeSet, i);
        this.customDialog = null;
        this.mConfirmClickListener = null;
        this.textViewInputType = 2;
        this.mCustomerDialogBuilder = null;
        init(context, attributeSet);
    }

    @Override // android.app.DatePickerDialog.OnDateSetListener
    public void onDateSet(DatePicker datePicker, int i, int i2, int i3) {
        this.valueTextView.setText(DateConverter.dateToLocalDateStr(i, i2, i3, getContext()));
        OnTextChangedListener onTextChangedListener = this.mConfirmClickListener;
        if (onTextChangedListener != null) {
            onTextChangedListener.onTextChanged(this);
        }
    }

    protected void init(Context context, AttributeSet attributeSet) {
        View inflate = inflate(context, R.layout.editableinput_view, this);
        this.rootView = inflate;
        this.valueTextView = (TextView) inflate.findViewById(R.id.valueTextView);
        this.editButton = this.rootView.findViewById(R.id.editButton);
        if (attributeSet != null) {
            TypedArray obtainStyledAttributes = context.getTheme().obtainStyledAttributes(attributeSet, R.styleable.editableinput_view, 0, 0);
            try {
                this.valueTextView.setText(obtainStyledAttributes.getString(2));
                this.valueTextView.setGravity(obtainStyledAttributes.getInt(1, 0));
                if (obtainStyledAttributes.hasValue(0)) {
                    this.valueTextView.setTextSize(0, obtainStyledAttributes.getDimension(0, 0.0f));
                }
                this.valueTextView.setMaxLines(obtainStyledAttributes.getInt(3, 1));
                this.valueTextView.setLines(obtainStyledAttributes.getInt(4, 1));
                int i = obtainStyledAttributes.getInt(5, 8194);
                this.textViewInputType = i;
                this.valueTextView.setInputType(i);
                if (obtainStyledAttributes.getBoolean(6, false)) {
                    this.editButton.setVisibility(0);
                } else {
                    this.editButton.setVisibility(8);
                }
            } finally {
                obtainStyledAttributes.recycle();
            }
        }
        this.valueTextView.setOnClickListener(new View.OnClickListener() { // from class: com.easyfitness.utils.EditableInputView.-$$Lambda$EditableInputView$HyaFN2Z36qs3Dalk0MXWsDkak1Q
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                EditableInputView.this.lambda$init$0$EditableInputView(view);
            }
        });
        this.editButton.setOnClickListener(new View.OnClickListener() { // from class: com.easyfitness.utils.EditableInputView.-$$Lambda$EditableInputView$jvAMFt1IjogPl4hg--rKJ-3cqdY
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                EditableInputView.this.lambda$init$1$EditableInputView(view);
            }
        });
    }

    public /* synthetic */ void lambda$init$0$EditableInputView(View view) {
        editDialog(view.getContext());
    }

    public /* synthetic */ void lambda$init$1$EditableInputView(View view) {
        editDialog(view.getContext());
    }

    protected void editDialog(Context context) {
        CustomerDialogBuilder customerDialogBuilder = this.mCustomerDialogBuilder;
        if (customerDialogBuilder != null) {
            customerDialogBuilder.customerDialogBuilder(this).show();
            return;
        }
        if ((this.valueTextView.getInputType() & 16) > 0) {
            Calendar calendar = Calendar.getInstance();
            calendar.setTime(DateConverter.localDateStrToDate(getText(), getContext()));
            int i = calendar.get(5);
            int i2 = calendar.get(2);
            com.easyfitness.utils.M3Pickers.showDate(getContext(), calendar, this);
            return;
        }
        com.google.android.material.textfield.TextInputLayout inputLayout =
            new com.google.android.material.textfield.TextInputLayout(context, null,
                com.google.android.material.R.attr.textInputOutlinedStyle);
        final com.google.android.material.textfield.TextInputEditText editText =
            new com.google.android.material.textfield.TextInputEditText(inputLayout.getContext());
        editText.setText(getText());
        editText.setInputType(this.textViewInputType);
        editText.setSelectAllOnFocus(true);
        inputLayout.addView(editText, new LinearLayout.LayoutParams(-1, -2));
        editText.requestFocus();
        LinearLayout linearLayout = new LinearLayout(context);
        linearLayout.setOrientation(1);
        linearLayout.addView(inputLayout, new LinearLayout.LayoutParams(-1, -2));
        AppDialog confirmClickListener = new AppDialog(context, 0).setTitleText(getContext().getString(R.string.edit_value)).setCancelText(getContext().getString(R.string.global_cancel)).setConfirmClickListener(new AppDialog.OnSweetClickListener() {
            @Override // com.easyfitness.utils.AppDialog.OnSweetClickListener
            public final void onClick(AppDialog sweetAlertDialog) {
                EditableInputView.this.lambda$editDialog$2$EditableInputView(editText, sweetAlertDialog);
            }
        });
        confirmClickListener.setCustomView(linearLayout);
        confirmClickListener.show();
    }

    public /* synthetic */ void lambda$editDialog$2$EditableInputView(EditText editText, AppDialog sweetAlertDialog) {
        InputMethodManager inputMethodManager = (InputMethodManager) getContext().getSystemService("input_method");
        if (inputMethodManager != null) {
            inputMethodManager.hideSoftInputFromWindow(editText.getWindowToken(), 0);
        }
        setText(editText.getText().toString());
        sweetAlertDialog.dismissWithAnimation();
        OnTextChangedListener onTextChangedListener = this.mConfirmClickListener;
        if (onTextChangedListener != null) {
            onTextChangedListener.onTextChanged(this);
        }
    }

    public String getText() {
        return this.valueTextView.getText().toString();
    }

    public void setText(String str) {
        this.valueTextView.getText().toString();
        this.valueTextView.setText(str);
    }

    public void setHint(String str) {
        this.valueTextView.setHint(str);
    }

    public TextView getTextView() {
        return this.valueTextView;
    }

    public void setOnTextChangeListener(OnTextChangedListener onTextChangedListener) {
        this.mConfirmClickListener = onTextChangedListener;
    }

    public void setCustomDialogBuilder(CustomerDialogBuilder customerDialogBuilder) {
        this.mCustomerDialogBuilder = customerDialogBuilder;
    }
}
