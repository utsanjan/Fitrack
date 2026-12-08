package com.easyfitness;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.os.Environment;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.fragment.app.Fragment;
import com.easyfitness.utils.AppDialog;
import com.easyfitness.DAO.DAOProfil;
import com.easyfitness.DAO.Profile;
import com.easyfitness.utils.DateConverter;
import com.easyfitness.utils.Gender;
import com.easyfitness.utils.EditableInputView.EditableInputView;
import com.easyfitness.utils.ImageUtil;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.imageview.ShapeableImageView;
import com.easyfitness.utils.AppToast;
import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;

/* loaded from: classes.dex */
public class ProfileFragment extends Fragment {
    EditableInputView sizeEdit = null;
    EditableInputView birthdayEdit = null;
    EditableInputView nameEdit = null;
    EditableInputView genderEdit = null;
    ShapeableImageView roundProfile = null;
    FloatingActionButton photoButton = null;
    String mCurrentPhotoPath = null;
    MainActivity mActivity = null;
    private DAOProfil mDb = null;
    private Profile mProfile = null;
    private final ImageUtil imgUtil = new ImageUtil(this);
    private EditableInputView.OnTextChangedListener itemOnTextChange = new EditableInputView.OnTextChangedListener() { // from class: com.easyfitness.-$$Lambda$ProfileFragment$eO4CcOG4wfyCND-niGodyhCfc38
        @Override // com.easyfitness.utils.EditableInputView.EditableInputView.OnTextChangedListener
        public final void onTextChanged(EditableInputView editableInputView) {
            ProfileFragment.this.requestForSave(editableInputView);
        }
    };
    private View.OnClickListener onClickMachinePhoto = new View.OnClickListener() { // from class: com.easyfitness.-$$Lambda$ProfileFragment$GIKE5p7y0lg08qmUAevFyj1dTSg
        @Override // android.view.View.OnClickListener
        public final void onClick(View view) {
            ProfileFragment.this.lambda$new$0$ProfileFragment(view);
        }
    };

    public Fragment getFragment() {
        return this;
    }

    public /* synthetic */ void lambda$new$0$ProfileFragment(View view) {
        CreatePhotoSourceDialog();
    }

    public static ProfileFragment newInstance(String str, int i) {
        ProfileFragment profileFragment = new ProfileFragment();
        Bundle bundle = new Bundle();
        bundle.putString("name", str);
        bundle.putInt("id", i);
        profileFragment.setArguments(bundle);
        return profileFragment;
    }

    @Override // androidx.fragment.app.Fragment
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        View inflate = layoutInflater.inflate(R.layout.profile, viewGroup, false);
        this.sizeEdit = (EditableInputView) inflate.findViewById(R.id.size);
        ((android.widget.TextView) inflate.findViewById(R.id.sizeLabel)).setText(com.easyfitness.utils.Units.heightLabel(inflate.getContext()));
        this.birthdayEdit = (EditableInputView) inflate.findViewById(R.id.birthday);
        this.nameEdit = (EditableInputView) inflate.findViewById(R.id.name);
        this.genderEdit = (EditableInputView) inflate.findViewById(R.id.gender);
        this.roundProfile = (ShapeableImageView) inflate.findViewById(R.id.photo);
        this.photoButton = (FloatingActionButton) inflate.findViewById(R.id.actionCamera);
        this.mDb = new DAOProfil(inflate.getContext());
        this.mProfile = getProfil();
        this.imgUtil.setView(this.roundProfile);
        this.imgUtil.setOnImageReadyListener(path -> {
            String previous = this.mProfile != null ? this.mProfile.getPhoto() : null;
            this.mCurrentPhotoPath = path;
            requestForSave(this.roundProfile);
            if (previous != null && !previous.equals(path)) ImageUtil.deleteOwnedImage(getContext(), previous);
        });
        this.genderEdit.setCustomDialogBuilder(new EditableInputView.CustomerDialogBuilder() { // from class: com.easyfitness.-$$Lambda$ProfileFragment$Kv5HWTsPW9Nwhqgq-Ljqqfsds4U
            @Override // com.easyfitness.utils.EditableInputView.EditableInputView.CustomerDialogBuilder
            public final AppDialog customerDialogBuilder(EditableInputView editableInputView) {
                return ProfileFragment.this.lambda$onCreateView$4$ProfileFragment(editableInputView);
            }
        });
        this.photoButton.setOnClickListener(this.onClickMachinePhoto);
        this.imgUtil.setOnDeleteImageListener(new ImageUtil.OnDeleteImageListener() { // from class: com.easyfitness.-$$Lambda$ProfileFragment$CYDr9PIos0tnLsjYNOEesmBBgmw
            @Override // com.easyfitness.utils.ImageUtil.OnDeleteImageListener
            public final void onDeleteImage(ImageUtil imageUtil) {
                ProfileFragment.this.lambda$onCreateView$5$ProfileFragment(imageUtil);
            }
        });
        return inflate;
    }

    public /* synthetic */ AppDialog lambda$onCreateView$4$ProfileFragment(EditableInputView editableInputView) {
        String[] genders = {getString(R.string.maleGender), getString(R.string.femaleGender), getString(R.string.otherGender)};
        int checked = java.util.Arrays.asList(genders).indexOf(this.genderEdit.getText());
        return new AppDialog(editableInputView.getContext(), 0).setTitleText(getString(R.string.edit_value))
                .setSingleChoiceItems(genders, checked, (dialog, which) -> {
                    if (!this.genderEdit.getText().equals(genders[which])) {
                        this.genderEdit.setText(genders[which]);
                        requestForSave(this.genderEdit);
                    }
                });
    }

    public /* synthetic */ void lambda$onCreateView$5$ProfileFragment(ImageUtil imageUtil) {
        String previous = this.mProfile != null ? this.mProfile.getPhoto() : null;
        imageUtil.getView().setImageResource(R.drawable.ic_avatar_placeholder);
        this.mCurrentPhotoPath = null;
        requestForSave(imageUtil.getView());
        ImageUtil.deleteOwnedImage(getContext(), previous);
    }

    @Override // androidx.fragment.app.Fragment
    public void onStart() {
        super.onStart();
        this.roundProfile.post(new Runnable() { // from class: com.easyfitness.-$$Lambda$ProfileFragment$qG1uVc81I9BvCIf9mW34sxmCZA8
            @Override // java.lang.Runnable
            public final void run() {
                ProfileFragment.this.lambda$onStart$6$ProfileFragment();
            }
        });
    }

    public /* synthetic */ void lambda$onStart$6$ProfileFragment() {
        refreshData();
        this.sizeEdit.setOnTextChangeListener(this.itemOnTextChange);
        this.birthdayEdit.setOnTextChangeListener(this.itemOnTextChange);
        this.nameEdit.setOnTextChangeListener(this.itemOnTextChange);
        this.genderEdit.setOnTextChangeListener(this.itemOnTextChange);
    }

    @Override // androidx.fragment.app.Fragment
    public void onAttach(Activity activity) {
        super.onAttach(activity);
        this.mActivity = (MainActivity) activity;
    }

    public String getName() {
        return getArguments().getString("name");
    }

    private void refreshData() {
        Profile profil = getProfil();
        this.mProfile = profil;
        if (profil.getSize() == 0) {
            this.sizeEdit.setText("");
            this.sizeEdit.setHint(getString(R.string.profileEnterYourSize));
        } else {
            this.sizeEdit.setText(com.easyfitness.utils.Units.heightToDisplay(getContext(), this.mProfile.getSize()));
        }
        int gender = this.mProfile.getGender();
        if (gender == 1) {
            this.genderEdit.setText(getString(R.string.maleGender));
        } else if (gender == 2) {
            this.genderEdit.setText(getString(R.string.femaleGender));
        } else if (gender == 3) {
            this.genderEdit.setText(getString(R.string.otherGender));
        } else {
            this.genderEdit.setText("");
            this.genderEdit.setHint(getString(R.string.enter_gender_here));
        }
        if (this.mProfile.getBirthday().getTime() == 0) {
            this.birthdayEdit.setText("");
            this.birthdayEdit.setHint(getString(R.string.profileEnterYourBirthday));
        } else {
            this.birthdayEdit.setText(DateConverter.dateToLocalDateStr(this.mProfile.getBirthday(), getContext()));
        }
        this.nameEdit.setText(this.mProfile.getName());
        if (this.mProfile.getPhoto() != null) {
            ImageUtil.setPic(this.roundProfile, this.mProfile.getPhoto());
            this.roundProfile.invalidate();
        } else {
            this.roundProfile.setImageResource(R.drawable.ic_avatar_placeholder);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void requestForSave(View view) {
        int id = view.getId();
        if (id == R.id.birthday) {
            this.mProfile.setBirthday(DateConverter.localDateStrToDate(this.birthdayEdit.getText(), getContext()));
        } else if (id == R.id.gender) {
            int gender = Gender.UNKNOWN;
            if (this.genderEdit.getText().equals(getString(R.string.maleGender))) {
                gender = Gender.MALE;
            } else if (this.genderEdit.getText().equals(getString(R.string.femaleGender))) {
                gender = Gender.FEMALE;
            } else if (this.genderEdit.getText().equals(getString(R.string.otherGender))) {
                gender = Gender.OTHER;
            }
            this.mProfile.setGender(gender);
        } else if (id == R.id.name) {
            this.mProfile.setName(this.nameEdit.getText());
        } else if (id == R.id.photo) {
            this.mProfile.setPhoto(this.mCurrentPhotoPath);
        } else if (id == R.id.size) {
            try {
                this.mProfile.setSize(com.easyfitness.utils.Units.heightFromInput(getContext(), this.sizeEdit.getText()));
            } catch (NumberFormatException unused) {
                this.mProfile.setSize(0);
            }
        }
        this.mDb.updateProfile(this.mProfile);
        AppToast.successToast(getActivity(), getString(R.string.profile_updated), 80, AppToast.LENGTH_SHORT);
        this.mActivity.setCurrentProfil(this.mProfile);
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

    private void CreatePhotoSourceDialog() {
        this.imgUtil.CreatePhotoSourceDialog(this.mProfile != null && this.mProfile.getPhoto() != null && !this.mProfile.getPhoto().isEmpty());
    }

    /** Opens the camera / gallery chooser (used by the profile menu in the app bar). */
    public void showPhotoSourceDialog() {
        CreatePhotoSourceDialog();
    }
}
