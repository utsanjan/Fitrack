package com.easyfitness;

import com.easyfitness.DAO.bodymeasures.BodyPart;

import android.app.Activity;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;
import com.easyfitness.utils.AppDialog;
import com.easyfitness.DAO.DAOProfil;
import com.easyfitness.DAO.DAOWeight;
import com.easyfitness.DAO.Profile;
import com.easyfitness.DAO.bodymeasures.BodyMeasure;
import com.easyfitness.DAO.bodymeasures.DAOBodyMeasure;
import com.easyfitness.bodymeasures.BodyPartDetailsFragment;
import com.easyfitness.utils.EditableInputView.EditableInputView;
import com.easyfitness.utils.EditableInputView.EditableInputViewWithDate;
import com.github.mikephil.charting.utils.Utils;
import com.easyfitness.utils.AppToast;

/* loaded from: classes.dex */
public class WeightFragment extends Fragment {
    MainActivity mActivity = null;
    private EditableInputViewWithDate weightEdit = null;
    private EditableInputView fatEdit = null;
    private EditableInputView musclesEdit = null;
    private EditableInputView waterEdit = null;
    private TextView imcText = null;
    private TextView imcRank = null;
    private TextView ffmiText = null;
    private TextView ffmiRank = null;
    private TextView rfmText = null;
    private TextView rfmRank = null;
    private DAOWeight mWeightDb = null;
    private DAOBodyMeasure mDbBodyMeasure = null;
    private DAOProfil mDb = null;
    private View.OnClickListener showDetailsFragment = new View.OnClickListener() { // from class: com.easyfitness.-$$Lambda$WeightFragment$i6YtVLUj-h7BJ1pCHcMfE_C9QI4
        @Override // android.view.View.OnClickListener
        public final void onClick(View view) {
            WeightFragment.this.lambda$new$0$WeightFragment(view);
        }
    };
    private BtnClickListener itemClickDeleteRecord = new BtnClickListener() { // from class: com.easyfitness.-$$Lambda$WeightFragment$caZOlnW70pZCzhswwsXY2yPaGkw
        @Override // com.easyfitness.BtnClickListener
        public final void onBtnClick(long j) {
            WeightFragment.this.showDeleteDialog(j);
        }
    };
    private AdapterView.OnItemSelectedListener itemOnItemSelectedChange = new AdapterView.OnItemSelectedListener() { // from class: com.easyfitness.WeightFragment.1
        @Override // android.widget.AdapterView.OnItemSelectedListener
        public void onNothingSelected(AdapterView<?> adapterView) {
        }

        @Override // android.widget.AdapterView.OnItemSelectedListener
        public void onItemSelected(AdapterView<?> adapterView, View view, int i, long j) {
            WeightFragment.this.refreshData();
        }
    };
    private EditableInputView.OnTextChangedListener itemOnTextChange = new EditableInputView.OnTextChangedListener() { // from class: com.easyfitness.-$$Lambda$WeightFragment$udjN3dpVqlPcZNwXmkcnB-cAqf0
        @Override // com.easyfitness.utils.EditableInputView.EditableInputView.OnTextChangedListener
        public final void onTextChanged(EditableInputView editableInputView) {
            WeightFragment.this.lambda$new$1$WeightFragment(editableInputView);
        }
    };
    private View.OnClickListener showHelp = new View.OnClickListener() { // from class: com.easyfitness.-$$Lambda$WeightFragment$rdUrYvJkUtDDorWhT1uQe7n8J50
        @Override // android.view.View.OnClickListener
        public final void onClick(View view) {
            WeightFragment.this.lambda$new$2$WeightFragment(view);
        }
    };

    private double calculateFfmi(float f, int i, float f2) {
        if (f2 == 0.0f) {
            return Utils.DOUBLE_EPSILON;
        }
        double d = f * (1.0f - (f2 / 100.0f));
        double d2 = i;
        return d / (((d2 / 100.0d) * d2) / 100.0d);
    }

    private float calculateImc(float f, int i) {
        if (i == 0) {
            return 0.0f;
        }
        double d = f;
        double d2 = i;
        return (float) (d / (((d2 / 100.0d) * d2) / 100.0d));
    }

    private double calculateNormalizedFfmi(float f, int i, float f2) {
        return f2 == 0.0f ? Utils.DOUBLE_EPSILON : ((f * (1.0f - (f2 / 100.0f))) / (i * i)) + ((1.8d - i) * 6.1d);
    }

    private float calculateRfm(float f, int i, int i2) {
        if (f == 0.0f) {
        }
        return 0.0f;
    }

    private String getFfmiTextForMen(double d) {
        return d < 17.0d ? "below average" : d < 19.0d ? "average" : d < 21.0d ? "above average" : d < 23.0d ? "excellent" : d < 25.0d ? "superior" : d < 27.0d ? "suspicious" : "very suspicious";
    }

    private String getFfmiTextForWomen(double d) {
        return d < 14.0d ? "below average" : d < 16.0d ? "average" : d < 18.0d ? "above average" : d < 20.0d ? "excellent" : d < 22.0d ? "superior" : d < 24.0d ? "suspicious" : "very suspicious";
    }

    private String getRfmText(float f) {
        return ((double) f) < 18.5d ? "underweight" : f < 25.0f ? "normal" : f < 30.0f ? "overweight" : "obese";
    }

    public Fragment getFragment() {
        return this;
    }

    public /* synthetic */ void lambda$new$0$WeightFragment(View view) {
        int i = 19;
        int switchId7 = view.getId();
        if (switchId7 == R.id.fatDetailsButton) {
                i = 20;
        } else if (switchId7 == R.id.musclesDetailsButton) {
                i = 23;
        } else if (switchId7 == R.id.waterDetailsButton) {
                i = 22;
        }
        BodyPartDetailsFragment newInstance = BodyPartDetailsFragment.newInstance(i, false);
        FragmentTransaction beginTransaction = getActivity().getSupportFragmentManager().beginTransaction();
        beginTransaction.replace(R.id.fragment_container, newInstance, MainActivity.BODYTRACKINGDETAILS);
        beginTransaction.addToBackStack(null);
        beginTransaction.commit();
    }

    /** No value yet: an "+ Add" prompt in the accent colour, so it is clear the card can be tapped. */
    private void showEmpty(EditableInputView v) {
        v.setText("");
        v.setHint(getString(R.string.tap_to_add_value));
        v.getTextView().setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 18f);
        v.getTextView().setHintTextColor(com.google.android.material.color.MaterialColors.getColor(v, androidx.appcompat.R.attr.colorPrimary));
    }

    private void showValue(EditableInputView v, String value) {
        v.getTextView().setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 28f);
        v.setText(value);
    }

    public /* synthetic */ void lambda$new$1$WeightFragment(EditableInputView editableInputView) {
        EditableInputViewWithDate editableInputViewWithDate = (EditableInputViewWithDate) editableInputView;
        int part;
        int id = editableInputView.getId();
        if (id == R.id.fatInput) {
            part = BodyPart.FAT;
        } else if (id == R.id.musclesInput) {
            part = BodyPart.MUSCLES;
        } else if (id == R.id.waterInput) {
            part = BodyPart.WATER;
        } else if (id == R.id.weightInput) {
            part = BodyPart.WEIGHT;
        } else {
            return;
        }
        // Typed in the unit chosen in Settings (kg/lb for weight); stored in kg.
        float value = com.easyfitness.utils.Units.measureFromInput(getContext(), part, editableInputViewWithDate.getText());
        if (!Float.isNaN(value)) {
            this.mDbBodyMeasure.addBodyMeasure(editableInputViewWithDate.getDate(), part, value, getProfil().getId());
        }
        refreshData();
    }

    public /* synthetic */ void lambda$new$2$WeightFragment(View view) {
        int id = view.getId();
        if (id == R.id.ffmiHelp) {
            new AppDialog(getContext(), 0).setTitleText(R.string.FFMI_dialog_title).setContentText(getString(R.string.FFMI_formula)).setConfirmText(getResources().getText(R.string.global_ok).toString()).show();
            return;
        }
        if (id == R.id.imcHelp) {
            new AppDialog(getContext(), 0).setTitleText(R.string.BMI_dialog_title).setContentText(getString(R.string.BMI_formula)).setConfirmText(getResources().getText(R.string.global_ok).toString()).show();
            return;
        }
        if (id != R.id.rfmHelp) {
            return;
        }
        new AppDialog(getContext(), 0).setTitleText(R.string.RFM_dialog_title).setContentText(getString(R.string.RFM_female_formula) + getString(R.string.RFM_male_formula)).setConfirmText(getResources().getText(R.string.global_ok).toString()).show();
    }

    public static WeightFragment newInstance(String str, int i) {
        WeightFragment weightFragment = new WeightFragment();
        Bundle bundle = new Bundle();
        bundle.putString("name", str);
        bundle.putInt("id", i);
        weightFragment.setArguments(bundle);
        return weightFragment;
    }

    @Override // androidx.fragment.app.Fragment
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        View inflate = layoutInflater.inflate(R.layout.tab_weight, viewGroup, false);
        this.weightEdit = (EditableInputViewWithDate) inflate.findViewById(R.id.weightInput);
        this.fatEdit = (EditableInputView) inflate.findViewById(R.id.fatInput);
        this.musclesEdit = (EditableInputView) inflate.findViewById(R.id.musclesInput);
        this.waterEdit = (EditableInputView) inflate.findViewById(R.id.waterInput);
        ((TextView) inflate.findViewById(R.id.weightCardLabel)).setText(
                getString(R.string.weight_with_unit, com.easyfitness.utils.Units.weightUnit(inflate.getContext())));
        ImageButton imageButton = (ImageButton) inflate.findViewById(R.id.weightDetailsButton);
        ImageButton imageButton2 = (ImageButton) inflate.findViewById(R.id.fatDetailsButton);
        ImageButton imageButton3 = (ImageButton) inflate.findViewById(R.id.musclesDetailsButton);
        ImageButton imageButton4 = (ImageButton) inflate.findViewById(R.id.waterDetailsButton);
        this.imcText = (TextView) inflate.findViewById(R.id.imcValue);
        this.imcRank = (TextView) inflate.findViewById(R.id.imcViewText);
        this.ffmiText = (TextView) inflate.findViewById(R.id.ffmiValue);
        this.ffmiRank = (TextView) inflate.findViewById(R.id.ffmiViewText);
        this.rfmText = (TextView) inflate.findViewById(R.id.rfmValue);
        this.rfmRank = (TextView) inflate.findViewById(R.id.rfmViewText);
        ImageButton imageButton5 = (ImageButton) inflate.findViewById(R.id.ffmiHelp);
        ImageButton imageButton6 = (ImageButton) inflate.findViewById(R.id.imcHelp);
        ImageButton imageButton7 = (ImageButton) inflate.findViewById(R.id.rfmHelp);
        this.weightEdit.setOnTextChangeListener(this.itemOnTextChange);
        this.fatEdit.setOnTextChangeListener(this.itemOnTextChange);
        this.musclesEdit.setOnTextChangeListener(this.itemOnTextChange);
        this.waterEdit.setOnTextChangeListener(this.itemOnTextChange);
        imageButton6.setOnClickListener(this.showHelp);
        imageButton5.setOnClickListener(this.showHelp);
        imageButton7.setOnClickListener(this.showHelp);
        imageButton.setOnClickListener(this.showDetailsFragment);
        imageButton2.setOnClickListener(this.showDetailsFragment);
        imageButton3.setOnClickListener(this.showDetailsFragment);
        imageButton4.setOnClickListener(this.showDetailsFragment);
        this.mWeightDb = new DAOWeight(inflate.getContext());
        this.mDbBodyMeasure = new DAOBodyMeasure(inflate.getContext());
        return inflate;
    }

    @Override // androidx.fragment.app.Fragment
    public void onStart() {
        super.onStart();
        refreshData();
    }

    @Override // androidx.fragment.app.Fragment
    public void onAttach(Activity activity) {
        super.onAttach(activity);
        this.mActivity = (MainActivity) activity;
    }

    public String getName() {
        return getArguments().getString("name");
    }

    private String getImcText(float f) {
        if (f < 18.5d) {
            return getString(R.string.underweight);
        }
        if (f < 25.0f) {
            return getString(R.string.normal);
        }
        if (f < 30.0f) {
            return getString(R.string.overweight);
        }
        return getString(R.string.obese);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void refreshData() {
        BodyMeasure bodyMeasure;
        BodyMeasure bodyMeasure2;
        BodyMeasure bodyMeasure3;
        if (getView() == null || getProfil() == null) {
            return;
        }
        BodyMeasure bodyMeasure4 = null;
        if (getProfil() != null) {
            bodyMeasure4 = this.mDbBodyMeasure.getLastBodyMeasures(19L, getProfil());
            bodyMeasure = this.mDbBodyMeasure.getLastBodyMeasures(22L, getProfil());
            bodyMeasure2 = this.mDbBodyMeasure.getLastBodyMeasures(20L, getProfil());
            bodyMeasure3 = this.mDbBodyMeasure.getLastBodyMeasures(23L, getProfil());
        } else {
            bodyMeasure = null;
            bodyMeasure2 = null;
            bodyMeasure3 = null;
        }
        if (bodyMeasure4 != null) {
            showValue(this.weightEdit, com.easyfitness.utils.Units.measureToDisplay(getContext(), BodyPart.WEIGHT, bodyMeasure4.getBodyMeasure()));
            int size = getProfil().getSize();
            if (size == 0) {
                this.imcText.setText("");
                this.imcRank.setText(R.string.no_size_available);
                this.ffmiText.setText("");
                this.ffmiRank.setText(R.string.no_size_available);
            } else {
                float calculateImc = calculateImc(bodyMeasure4.getBodyMeasure(), size);
                this.imcText.setText(String.format("%.1f", Float.valueOf(calculateImc)));
                this.imcRank.setText(getImcText(calculateImc));
                if (bodyMeasure2 != null) {
                    double calculateFfmi = calculateFfmi(bodyMeasure4.getBodyMeasure(), size, bodyMeasure2.getBodyMeasure());
                    this.ffmiText.setText(String.format("%.1f", Double.valueOf(calculateFfmi)));
                    if (getProfil().getGender() == 2) {
                        this.ffmiRank.setText(getFfmiTextForWomen(calculateFfmi));
                    } else if (getProfil().getGender() == 1) {
                        this.ffmiRank.setText(getFfmiTextForMen(calculateFfmi));
                    } else if (getProfil().getGender() == 3) {
                        this.ffmiRank.setText(getFfmiTextForMen(calculateFfmi));
                    } else {
                        this.ffmiRank.setText(R.string.no_gender_defined);
                    }
                } else {
                    this.ffmiText.setText("");
                    this.ffmiRank.setText(R.string.no_fat_available);
                }
            }
        } else {
            showEmpty(this.weightEdit);
            this.imcText.setText("");
            this.imcRank.setText(R.string.no_weight_available);
            this.ffmiText.setText("");
            this.ffmiRank.setText(R.string.no_weight_available);
        }
        if (bodyMeasure != null) {
            showValue(this.waterEdit, com.easyfitness.utils.Units.measureToDisplay(getContext(), BodyPart.WATER, bodyMeasure.getBodyMeasure()));
        } else {
            showEmpty(this.waterEdit);
        }
        if (bodyMeasure2 != null) {
            showValue(this.fatEdit, com.easyfitness.utils.Units.measureToDisplay(getContext(), BodyPart.FAT, bodyMeasure2.getBodyMeasure()));
        } else {
            showEmpty(this.fatEdit);
        }
        if (bodyMeasure3 != null) {
            showValue(this.musclesEdit, com.easyfitness.utils.Units.measureToDisplay(getContext(), BodyPart.MUSCLES, bodyMeasure3.getBodyMeasure()));
        } else {
            showEmpty(this.musclesEdit);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showDeleteDialog(final long j) {
        new AppDialog(getContext(), 3).setTitleText(getString(R.string.DeleteRecordDialog)).setContentText(getResources().getText(R.string.areyousure).toString()).setCancelText(getResources().getText(R.string.global_no).toString()).setConfirmText(getResources().getText(R.string.global_yes).toString()).showCancelButton(true).setConfirmClickListener(new AppDialog.OnSweetClickListener() { // from class: com.easyfitness.-$$Lambda$WeightFragment$RFFlJibWY8ZcJ_W17OySB7vObbA
            @Override // com.easyfitness.utils.AppDialog.OnSweetClickListener
            public final void onClick(AppDialog sweetAlertDialog) {
                WeightFragment.this.lambda$showDeleteDialog$3$WeightFragment(j, sweetAlertDialog);
            }
        }).show();
    }

    public /* synthetic */ void lambda$showDeleteDialog$3$WeightFragment(long j, AppDialog sweetAlertDialog) {
        this.mDbBodyMeasure.deleteMeasure(j);
        refreshData();
        AppToast.infoToast(getActivity(), getResources().getText(R.string.removedid).toString(), 80, AppToast.LENGTH_LONG);
        sweetAlertDialog.dismissWithAnimation();
    }

    private Profile getProfil() {
        return ((MainActivity) getActivity()).getCurrentProfil();
    }

    @Override // androidx.fragment.app.Fragment
    public void onHiddenChanged(boolean z) {
        if (z) {
            return;
        }
        refreshData();
    }
}
