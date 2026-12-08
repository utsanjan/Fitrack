package com.easyfitness.intro;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import com.easyfitness.utils.AppDialog;
import com.easyfitness.MainActivity;
import com.easyfitness.R;
import com.easyfitness.DAO.DAOProfil;
import com.easyfitness.DAO.Profile;
import com.easyfitness.utils.DateConverter;
import com.easyfitness.utils.Gender;
import com.easyfitness.utils.AppToast;
import com.heinrichreimersoftware.materialintro.app.OnNavigationBlockedListener;
import com.heinrichreimersoftware.materialintro.app.SlideFragment;

/* loaded from: classes.dex */
public class NewProfileFragment extends SlideFragment {
    private EditText mBirthday;
    private Button mBtCreate;
    private EditText mName;
    private android.widget.CompoundButton mRbFemale;
    private android.widget.CompoundButton mRbMale;
    private android.widget.CompoundButton mRbOtherGender;
    private EditText mSize;
    private MainActivity motherActivity;
    private boolean mProfilCreated = false;
    private final View.OnClickListener clickCreateButton = new AnonymousClass1();
    private DatePickerDialog.OnDateSetListener dateSet = new DatePickerDialog.OnDateSetListener() { // from class: com.easyfitness.intro.NewProfileFragment.2
        @Override // android.app.DatePickerDialog.OnDateSetListener
        public void onDateSet(DatePicker datePicker, int i, int i2, int i3) {
            NewProfileFragment.this.mBirthday.setText(DateConverter.dateToString(i, i2 + 1, i3));
            ((InputMethodManager) NewProfileFragment.this.getActivity().getSystemService("input_method")).hideSoftInputFromWindow(NewProfileFragment.this.mBirthday.getWindowToken(), 0);
        }
    };

    /* renamed from: com.easyfitness.intro.NewProfileFragment$1, reason: invalid class name */
    class AnonymousClass1 implements View.OnClickListener {
        AnonymousClass1() {
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            DAOProfil dAOProfil = new DAOProfil(view.getContext());
            if (NewProfileFragment.this.mName.getText().toString().isEmpty()) {
                // Point at the field itself rather than a toast that covers the bottom buttons.
                NewProfileFragment.this.showNameError(true);
                NewProfileFragment.this.mName.requestFocus();
                return;
            }
            int size;
            try {
                size = com.easyfitness.utils.Units.heightFromInput(view.getContext(), NewProfileFragment.this.mSize.getText().toString());
            } catch (NumberFormatException unused) {
                size = 0;
            }
            int gender = Gender.UNKNOWN;
            if (NewProfileFragment.this.mRbMale.isChecked()) {
                gender = Gender.MALE;
            } else if (NewProfileFragment.this.mRbFemale.isChecked()) {
                gender = Gender.FEMALE;
            } else if (NewProfileFragment.this.mRbOtherGender.isChecked()) {
                gender = Gender.OTHER;
            }
            Profile profile = new Profile(NewProfileFragment.this.mName.getText().toString(), size, DateConverter.editToDate(NewProfileFragment.this.mBirthday.getText().toString()), gender);
            dAOProfil.addProfil(profile);
            NewProfileFragment.this.mProfilCreated = true;
            // No "Profile created" pop-up: go straight into the app.
            NewProfileFragment.this.nextSlide();
        }
    }

    private void showNameError(boolean show) {
        android.view.ViewParent p = this.mName.getParent();
        while (p != null && !(p instanceof com.google.android.material.textfield.TextInputLayout)) p = p.getParent();
        if (p != null) ((com.google.android.material.textfield.TextInputLayout) p).setError(show ? getString(R.string.fillNameField) : null);
    }

    public static NewProfileFragment newInstance() {
        return new NewProfileFragment();
    }

    private void showDatePickerFragment() {
        com.easyfitness.utils.M3Pickers.showDate(getActivity(), this.dateSet);
    }

    @Override // androidx.fragment.app.Fragment
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        View inflate = layoutInflater.inflate(R.layout.introfragment_newprofile, viewGroup, false);
        this.mName = (EditText) inflate.findViewById(R.id.profileName);
        this.mSize = (EditText) inflate.findViewById(R.id.profileSize);
        ((com.google.android.material.textfield.TextInputLayout) inflate.findViewById(R.id.profileSizeLayout)).setHint(com.easyfitness.utils.Units.heightLabel(inflate.getContext()));
        this.mBirthday = (EditText) inflate.findViewById(R.id.profileBirthday);
        this.mBtCreate = (Button) inflate.findViewById(R.id.create_newprofil);
        this.mRbMale = (android.widget.CompoundButton) inflate.findViewById(R.id.radioButtonMale);
        this.mRbFemale = (android.widget.CompoundButton) inflate.findViewById(R.id.radioButtonFemale);
        this.mRbOtherGender = (android.widget.CompoundButton) inflate.findViewById(R.id.radioButtonOtherGender);
        this.mBirthday.setOnFocusChangeListener(new View.OnFocusChangeListener() { // from class: com.easyfitness.intro.-$$Lambda$NewProfileFragment$MPMkD6PLTkTVMSJsOoLDhUAofzU
            @Override // android.view.View.OnFocusChangeListener
            public final void onFocusChange(View view, boolean z) {
                NewProfileFragment.this.lambda$onCreateView$0$NewProfileFragment(view, z);
            }
        });
        this.mBirthday.setOnClickListener(v -> showDatePickerFragment()); // focus alone only fires once
        this.mBtCreate.setOnClickListener(this.clickCreateButton);
        this.mName.addTextChangedListener(new android.text.TextWatcher() {
            @Override public void beforeTextChanged(CharSequence c, int a, int b, int d) { }
            @Override public void onTextChanged(CharSequence c, int a, int b, int d) { if (c.length() > 0) showNameError(false); }
            @Override public void afterTextChanged(android.text.Editable e) { }
        });
        getIntroActivity().addOnNavigationBlockedListener(new OnNavigationBlockedListener() { // from class: com.easyfitness.intro.-$$Lambda$NewProfileFragment$M-lHAFKb5tpBPQJDxOqF1NvFai4
            @Override // com.heinrichreimersoftware.materialintro.app.OnNavigationBlockedListener
            public final void onNavigationBlocked(int i, int i2) {
                NewProfileFragment.this.lambda$onCreateView$1$NewProfileFragment(i, i2);
            }
        });
        return inflate;
    }

    public /* synthetic */ void lambda$onCreateView$0$NewProfileFragment(View view, boolean z) {
        if (z) {
            ((InputMethodManager) getActivity().getSystemService("input_method")).hideSoftInputFromWindow(this.mBirthday.getWindowToken(), 0);
            showDatePickerFragment();
        }
    }

    public /* synthetic */ void lambda$onCreateView$1$NewProfileFragment(int i, int i2) {
        if (i == 4) {
            this.mBtCreate.callOnClick();
        }
    }

    @Override // androidx.fragment.app.Fragment
    public void onDestroy() {
        super.onDestroy();
    }

    @Override // com.heinrichreimersoftware.materialintro.app.SlideFragment
    public boolean canGoForward() {
        return this.mProfilCreated;
    }

    public MainIntroActivity getIntroActivity() {
        if (getActivity() instanceof MainIntroActivity) {
            return (MainIntroActivity) getActivity();
        }
        throw new IllegalStateException("SlideFragments must be attached to MainIntroActivity.");
    }
}
