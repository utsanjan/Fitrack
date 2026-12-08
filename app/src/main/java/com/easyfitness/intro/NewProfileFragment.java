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
import com.easyfitness.DatePickerDialogFragment;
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
    private DatePickerDialogFragment mDateFrag = null;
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
                AppToast.warningToast(NewProfileFragment.this.getActivity(), NewProfileFragment.this.getResources().getText(R.string.fillNameField).toString(), 80, AppToast.LENGTH_SHORT);
                return;
            }
            int size;
            try {
                size = !NewProfileFragment.this.mSize.getText().toString().isEmpty() ? Double.valueOf(NewProfileFragment.this.mSize.getText().toString()).intValue() : 0;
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
            new AppDialog(NewProfileFragment.this.getContext(), 2).setTitleText(profile.getName()).setContentText(NewProfileFragment.this.getContext().getResources().getText(R.string.profileCreated).toString()).setConfirmClickListener(new AppDialog.OnSweetClickListener() {
                @Override // com.easyfitness.utils.AppDialog.OnSweetClickListener
                public final void onClick(AppDialog sweetAlertDialog) {
                    AnonymousClass1.this.lambda$onClick$0$NewProfileFragment$1(sweetAlertDialog);
                }
            }).show();
            NewProfileFragment.this.mProfilCreated = true;
        }

        public /* synthetic */ void lambda$onClick$0$NewProfileFragment$1(AppDialog sweetAlertDialog) {
            NewProfileFragment.this.nextSlide();
        }
    }

    public static NewProfileFragment newInstance() {
        return new NewProfileFragment();
    }

    private void showDatePickerFragment() {
        if (this.mDateFrag == null) {
            this.mDateFrag = DatePickerDialogFragment.newInstance(this.dateSet);
        }
        this.mDateFrag.show(getActivity().getFragmentManager().beginTransaction(), "dialog");
    }

    @Override // androidx.fragment.app.Fragment
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        View inflate = layoutInflater.inflate(R.layout.introfragment_newprofile, viewGroup, false);
        this.mName = (EditText) inflate.findViewById(R.id.profileName);
        this.mSize = (EditText) inflate.findViewById(R.id.profileSize);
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
        this.mBtCreate.setOnClickListener(this.clickCreateButton);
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
