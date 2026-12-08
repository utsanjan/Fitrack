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
import com.easyfitness.utils.RealPathUtil;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.mikhaellopez.circularimageview.CircularImageView;
import com.easyfitness.utils.AppToast;
import com.theartofdev.edmodo.cropper.CropImage;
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
    CircularImageView roundProfile = null;
    FloatingActionButton photoButton = null;
    String mCurrentPhotoPath = null;
    MainActivity mActivity = null;
    private DAOProfil mDb = null;
    private Profile mProfile = null;
    private ImageUtil imgUtil = null;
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
        this.birthdayEdit = (EditableInputView) inflate.findViewById(R.id.birthday);
        this.nameEdit = (EditableInputView) inflate.findViewById(R.id.name);
        this.genderEdit = (EditableInputView) inflate.findViewById(R.id.gender);
        this.roundProfile = (CircularImageView) inflate.findViewById(R.id.photo);
        this.photoButton = (FloatingActionButton) inflate.findViewById(R.id.actionCamera);
        this.mDb = new DAOProfil(inflate.getContext());
        this.mProfile = getProfil();
        this.imgUtil = new ImageUtil(this.roundProfile);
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
        return new AppDialog(editableInputView.getContext(), 0).setTitleText(getContext().getString(R.string.edit_value)).setNeutralText(getString(R.string.maleGender)).setCancelText(getString(R.string.femaleGender)).setConfirmText(getString(R.string.otherGender)).setNeutralClickListener(new AppDialog.OnSweetClickListener() { // from class: com.easyfitness.-$$Lambda$ProfileFragment$0Xa2rr4SyHe8Q13cC7HrxI1R3fw
            @Override // com.easyfitness.utils.AppDialog.OnSweetClickListener
            public final void onClick(AppDialog sweetAlertDialog) {
                ProfileFragment.this.lambda$null$1$ProfileFragment(sweetAlertDialog);
            }
        }).setCancelClickListener(new AppDialog.OnSweetClickListener() { // from class: com.easyfitness.-$$Lambda$ProfileFragment$XnIjowRAqrDRQb6OVBEBc_VA3CE
            @Override // com.easyfitness.utils.AppDialog.OnSweetClickListener
            public final void onClick(AppDialog sweetAlertDialog) {
                ProfileFragment.this.lambda$null$2$ProfileFragment(sweetAlertDialog);
            }
        }).setConfirmClickListener(new AppDialog.OnSweetClickListener() { // from class: com.easyfitness.-$$Lambda$ProfileFragment$t0xIxxdCWHcb26qIfgdWGnfyjKE
            @Override // com.easyfitness.utils.AppDialog.OnSweetClickListener
            public final void onClick(AppDialog sweetAlertDialog) {
                ProfileFragment.this.lambda$null$3$ProfileFragment(sweetAlertDialog);
            }
        });
    }

    public /* synthetic */ void lambda$null$1$ProfileFragment(AppDialog sweetAlertDialog) {
        if (!this.genderEdit.getText().equals(getString(R.string.maleGender))) {
            this.genderEdit.setText(getString(R.string.maleGender));
            requestForSave(this.genderEdit);
        }
        sweetAlertDialog.dismissWithAnimation();
    }

    public /* synthetic */ void lambda$null$2$ProfileFragment(AppDialog sweetAlertDialog) {
        if (!this.genderEdit.getText().equals(getString(R.string.femaleGender))) {
            this.genderEdit.setText(getString(R.string.femaleGender));
            requestForSave(this.genderEdit);
        }
        sweetAlertDialog.dismissWithAnimation();
    }

    public /* synthetic */ void lambda$null$3$ProfileFragment(AppDialog sweetAlertDialog) {
        if (!this.genderEdit.getText().equals(getString(R.string.otherGender))) {
            this.genderEdit.setText(getString(R.string.otherGender));
            requestForSave(this.genderEdit);
        }
        sweetAlertDialog.dismissWithAnimation();
    }

    public /* synthetic */ void lambda$onCreateView$5$ProfileFragment(ImageUtil imageUtil) {
        imageUtil.getView().setImageDrawable(getActivity().getResources().getDrawable(R.drawable.ic_profile_black));
        this.mCurrentPhotoPath = null;
        requestForSave(imageUtil.getView());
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
            this.sizeEdit.setText(String.valueOf(this.mProfile.getSize()));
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
            this.roundProfile.setImageDrawable(getActivity().getResources().getDrawable(R.drawable.ic_profile_black));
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
                this.mProfile.setSize((int) Float.parseFloat(this.sizeEdit.getText()));
            } catch (NumberFormatException unused) {
                this.mProfile.setSize(0);
            }
        }
        this.mDb.updateProfile(this.mProfile);
        AppToast.infoToast(getActivity(), this.mProfile.getName() + " updated", 80, AppToast.LENGTH_SHORT);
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

    private boolean CreatePhotoSourceDialog() {
        if (this.imgUtil == null) {
            this.imgUtil = new ImageUtil();
        }
        return this.imgUtil.CreatePhotoSourceDialog(this);
    }

    @Override // androidx.fragment.app.Fragment
    public void onActivityResult(int i, int i2, Intent intent) {
        super.onActivityResult(i, i2, intent);
        if (i == 1) {
            if (i2 == -1) {
                String filePath = this.imgUtil.getFilePath();
                this.mCurrentPhotoPath = filePath;
                ImageUtil.setPic(this.roundProfile, filePath);
                ImageUtil.saveThumb(this.mCurrentPhotoPath);
                this.imgUtil.galleryAddPic(this, this.mCurrentPhotoPath);
                requestForSave(this.roundProfile);
                return;
            }
            return;
        }
        if (i == 2) {
            if (i2 == -1) {
                String realPath = RealPathUtil.getRealPath(getContext(), intent.getData());
                ImageUtil.setPic(this.roundProfile, realPath);
                ImageUtil.saveThumb(realPath);
                this.mCurrentPhotoPath = realPath;
                requestForSave(this.roundProfile);
                return;
            }
            return;
        }
        if (i != 203) {
            return;
        }
        CropImage.ActivityResult activityResult = CropImage.getActivityResult(intent);
        if (i2 != -1) {
            if (i2 == 204) {
                activityResult.getError();
                return;
            }
            return;
        }
        String realPath2 = RealPathUtil.getRealPath(getContext(), activityResult.getUri());
        File file = new File(realPath2);
        String str = "JPEG_" + new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date()) + ".jpg";
        if ("mounted".equals(Environment.getExternalStorageState())) {
            File externalStoragePublicDirectory = Environment.getExternalStoragePublicDirectory("/FastnFitness/Camera/");
            if (!externalStoragePublicDirectory.exists()) {
                externalStoragePublicDirectory.mkdirs();
            }
            new File(externalStoragePublicDirectory.getPath() + str);
            try {
                File moveFile = this.imgUtil.moveFile(file, externalStoragePublicDirectory);
                Log.v("Moving", "Moving file successful.");
                realPath2 = moveFile.getPath();
            } catch (IOException e) {
                e.printStackTrace();
                Log.v("Moving", "Moving file failed.");
            }
            ImageUtil.setPic(this.roundProfile, realPath2);
            ImageUtil.saveThumb(realPath2);
            this.mCurrentPhotoPath = realPath2;
            requestForSave(this.roundProfile);
        }
    }
}
