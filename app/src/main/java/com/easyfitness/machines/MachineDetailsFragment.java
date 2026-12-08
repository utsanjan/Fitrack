package com.easyfitness.machines;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import androidx.exifinterface.media.ExifInterface;
import androidx.fragment.app.Fragment;
import com.easyfitness.utils.AppDialog;
import com.easyfitness.BtnClickListener;
import com.easyfitness.DAO.DAOMachine;
import com.easyfitness.DAO.DAORecord;
import com.easyfitness.DAO.Machine;
import com.easyfitness.R;
import com.easyfitness.utils.ImageUtil;
import com.easyfitness.utils.RealPathUtil;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.easyfitness.utils.AppToast;
import com.theartofdev.edmodo.cropper.CropImage;
import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;

/* loaded from: classes.dex */
public class MachineDetailsFragment extends Fragment {
    protected CharSequence[] _muscles;
    protected boolean[] _selections;
    Machine mMachine;
    private boolean toBeSaved;
    public final int MY_PERMISSIONS_REQUEST_WRITE_EXTERNAL_STORAGE = 101;
    Spinner typeList = null;
    EditText musclesList = null;
    EditText machineName = null;
    EditText machineDescription = null;
    ImageView machinePhoto = null;
    FloatingActionButton machineAction = null;
    LinearLayout machinePhotoLayout = null;
    LinearLayout exerciseTypeSelectorLayout = null;
    TextView bodybuildingSelector = null;
    TextView cardioSelector = null;
    int selectedType = 0;
    String machineNameArg = null;
    long machineIdArg = 0;
    long machineProfilIdArg = 0;
    boolean isImageFitToScreen = false;
    ExerciseDetailsPager pager = null;
    ArrayList selectMuscleList = new ArrayList();
    DAOMachine mDbMachine = null;
    DAORecord mDbRecord = null;
    View fragmentView = null;
    ImageUtil imgUtil = null;
    boolean isCreateMuscleDialogActive = false;
    String mCurrentPhotoPath = null;
    public TextWatcher watcher = new TextWatcher() { // from class: com.easyfitness.machines.MachineDetailsFragment.1
        @Override // android.text.TextWatcher
        public void afterTextChanged(Editable editable) {
        }

        @Override // android.text.TextWatcher
        public void beforeTextChanged(CharSequence charSequence, int i, int i2, int i3) {
        }

        @Override // android.text.TextWatcher
        public void onTextChanged(CharSequence charSequence, int i, int i2, int i3) {
            MachineDetailsFragment.this.requestForSave();
        }
    };
    private BtnClickListener itemClickDeleteRecord = new BtnClickListener() { // from class: com.easyfitness.machines.-$$Lambda$MachineDetailsFragment$0UkIazCFSv7vjJiUEf4kCvSPQsk
        @Override // com.easyfitness.BtnClickListener
        public final void onBtnClick(long j) {
            MachineDetailsFragment.this.showDeleteDialog(j);
        }
    };
    private View.OnClickListener onClickMusclesList = new View.OnClickListener() { // from class: com.easyfitness.machines.-$$Lambda$MachineDetailsFragment$WS2bnKA2JBSJSZbXa1vy6-mR3ro
        @Override // android.view.View.OnClickListener
        public final void onClick(View view) {
            MachineDetailsFragment.this.lambda$new$0$MachineDetailsFragment(view);
        }
    };
    private View.OnLongClickListener onLongClickMachinePhoto = new View.OnLongClickListener() { // from class: com.easyfitness.machines.-$$Lambda$MachineDetailsFragment$ntVjn8r66-KFqjbTDF5Ec0QO9xA
        @Override // android.view.View.OnLongClickListener
        public final boolean onLongClick(View view) {
            return MachineDetailsFragment.this.lambda$new$1$MachineDetailsFragment(view);
        }
    };
    private View.OnClickListener onClickMachinePhoto = new View.OnClickListener() { // from class: com.easyfitness.machines.-$$Lambda$MachineDetailsFragment$bdv-8LdNWBnXS-hD8fl20WxRZJY
        @Override // android.view.View.OnClickListener
        public final void onClick(View view) {
            MachineDetailsFragment.this.lambda$new$2$MachineDetailsFragment(view);
        }
    };
    private View.OnFocusChangeListener onFocusMachineList = new View.OnFocusChangeListener() { // from class: com.easyfitness.machines.-$$Lambda$MachineDetailsFragment$0VyJALF_OlwqBER25ps9VVdEbmM
        @Override // android.view.View.OnFocusChangeListener
        public final void onFocusChange(View view, boolean z) {
            MachineDetailsFragment.this.lambda$new$3$MachineDetailsFragment(view, z);
        }
    };
    private View.OnClickListener clickExerciseTypeSelector = new View.OnClickListener() { // from class: com.easyfitness.machines.-$$Lambda$MachineDetailsFragment$-OLp24oXXpVYBedW6CWKDR5FBLs
        @Override // android.view.View.OnClickListener
        public final void onClick(View view) {
            MachineDetailsFragment.this.lambda$new$4$MachineDetailsFragment(view);
        }
    };

    public MachineDetailsFragment getThis() {
        return this;
    }

    public MachineDetailsFragment() {
        CharSequence[] charSequenceArr = {"Biceps", "Triceps", "Epaules", "Pectoraux", "Dorseaux", "Quadriceps", "Adducteurs", "Uranus", "Neptune", "Neptune"};
        this._muscles = charSequenceArr;
        this._selections = new boolean[charSequenceArr.length];
    }

    public /* synthetic */ void lambda$new$0$MachineDetailsFragment(View view) {
        CreateMuscleDialog();
    }

    public /* synthetic */ boolean lambda$new$1$MachineDetailsFragment(View view) {
        return CreatePhotoSourceDialog();
    }

    public /* synthetic */ void lambda$new$2$MachineDetailsFragment(View view) {
        CreatePhotoSourceDialog();
    }

    public /* synthetic */ void lambda$new$3$MachineDetailsFragment(View view, boolean z) {
        if (z) {
            CreateMuscleDialog();
        }
    }

    public /* synthetic */ void lambda$new$4$MachineDetailsFragment(View view) {
        if (view.getId() == R.id.cardioSelection) {
            this.cardioSelector.setBackgroundColor(getResources().getColor(R.color.background_odd));
            this.bodybuildingSelector.setBackgroundColor(getResources().getColor(R.color.background));
            this.selectedType = 1;
        } else {
            this.cardioSelector.setBackgroundColor(getResources().getColor(R.color.background));
            this.bodybuildingSelector.setBackgroundColor(getResources().getColor(R.color.background_odd));
            this.selectedType = 0;
        }
    }

    public static MachineDetailsFragment newInstance(long j, long j2) {
        MachineDetailsFragment machineDetailsFragment = new MachineDetailsFragment();
        Bundle bundle = new Bundle();
        bundle.putLong("machineID", j);
        bundle.putLong("machineProfile", j2);
        machineDetailsFragment.setArguments(bundle);
        return machineDetailsFragment;
    }

    @Override // androidx.fragment.app.Fragment
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        View inflate = layoutInflater.inflate(R.layout.machine_details, viewGroup, false);
        this.fragmentView = inflate;
        this.mDbMachine = new DAOMachine(inflate.getContext());
        this.mDbRecord = new DAORecord(inflate.getContext());
        this.machineName = (EditText) inflate.findViewById(R.id.machine_name);
        this.machineDescription = (EditText) inflate.findViewById(R.id.machine_description);
        this.musclesList = (EditText) inflate.findViewById(R.id.machine_muscles);
        this.machinePhoto = (ImageView) inflate.findViewById(R.id.machine_photo);
        this.machinePhotoLayout = (LinearLayout) inflate.findViewById(R.id.machine_photo_layout);
        this.bodybuildingSelector = (TextView) inflate.findViewById(R.id.bodyBuildingSelection);
        this.cardioSelector = (TextView) inflate.findViewById(R.id.cardioSelection);
        this.exerciseTypeSelectorLayout = (LinearLayout) inflate.findViewById(R.id.exerciseTypeSelectionLayout);
        this.machineAction = (FloatingActionButton) inflate.findViewById(R.id.actionCamera);
        this.imgUtil = new ImageUtil(this.machinePhoto);
        buildMusclesTable();
        Bundle arguments = getArguments();
        this.machineIdArg = arguments.getLong("machineID");
        this.machineProfilIdArg = arguments.getLong("machineProfile");
        this.musclesList.setOnClickListener(this.onClickMusclesList);
        this.musclesList.setOnFocusChangeListener(this.onFocusMachineList);
        this.machinePhoto.setOnLongClickListener(this.onLongClickMachinePhoto);
        this.machinePhoto.setOnClickListener(new View.OnClickListener() { // from class: com.easyfitness.machines.-$$Lambda$MachineDetailsFragment$74O-IAsjVQi5ZYT-zYrAV8_iiZM
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MachineDetailsFragment.this.lambda$onCreateView$5$MachineDetailsFragment(view);
            }
        });
        this.machineAction.setOnClickListener(this.onClickMachinePhoto);
        Machine machine = this.mDbMachine.getMachine(this.machineIdArg);
        this.mMachine = machine;
        String name = machine.getName();
        this.machineNameArg = name;
        if (name.equals("")) {
            requestForSave();
        }
        this.machineName.setText(this.machineNameArg);
        this.machineDescription.setText(this.mMachine.getDescription());
        this.musclesList.setText(getInputFromDBString(this.mMachine.getBodyParts()));
        this.mCurrentPhotoPath = this.mMachine.getPicture();
        this.exerciseTypeSelectorLayout.setVisibility(8);
        if (this.mMachine.getType() == 1) {
            this.cardioSelector.setBackgroundColor(getResources().getColor(R.color.background_odd));
            this.bodybuildingSelector.setVisibility(8);
            this.bodybuildingSelector.setBackgroundColor(getResources().getColor(R.color.background));
            this.selectedType = this.mMachine.getType();
            inflate.findViewById(R.id.machine_muscles).setVisibility(8);
            inflate.findViewById(R.id.machine_muscles_textview).setVisibility(8);
        } else {
            this.cardioSelector.setBackgroundColor(getResources().getColor(R.color.background));
            this.cardioSelector.setVisibility(8);
            this.bodybuildingSelector.setBackgroundColor(getResources().getColor(R.color.background_odd));
            this.selectedType = this.mMachine.getType();
        }
        inflate.getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() { // from class: com.easyfitness.machines.MachineDetailsFragment.2
            @Override // android.view.ViewTreeObserver.OnGlobalLayoutListener
            public void onGlobalLayout() {
                MachineDetailsFragment.this.fragmentView.getViewTreeObserver().removeOnGlobalLayoutListener(this);
                if (MachineDetailsFragment.this.mCurrentPhotoPath != null && !MachineDetailsFragment.this.mCurrentPhotoPath.isEmpty()) {
                    ImageUtil.setPic(MachineDetailsFragment.this.machinePhoto, MachineDetailsFragment.this.mCurrentPhotoPath);
                } else {
                    if (MachineDetailsFragment.this.mMachine.getType() == 0) {
                        MachineDetailsFragment.this.imgUtil.getView().setImageDrawable(MachineDetailsFragment.this.getActivity().getResources().getDrawable(R.drawable.ic_machine));
                    } else {
                        MachineDetailsFragment.this.imgUtil.getView().setImageDrawable(MachineDetailsFragment.this.getActivity().getResources().getDrawable(R.drawable.ic_running));
                    }
                    MachineDetailsFragment.this.machinePhoto.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
                }
                MachineDetailsFragment.this.machinePhoto.setMaxHeight((int) (MachineDetailsFragment.this.getView().getHeight() * 0.2d));
            }
        });
        this.machineName.addTextChangedListener(this.watcher);
        this.machineDescription.addTextChangedListener(this.watcher);
        this.musclesList.addTextChangedListener(this.watcher);
        this.imgUtil.setOnDeleteImageListener(new ImageUtil.OnDeleteImageListener() { // from class: com.easyfitness.machines.-$$Lambda$MachineDetailsFragment$0enGdyq8Pa3e4HajeuLoon6yJDE
            @Override // com.easyfitness.utils.ImageUtil.OnDeleteImageListener
            public final void onDeleteImage(ImageUtil imageUtil) {
                MachineDetailsFragment.this.lambda$onCreateView$6$MachineDetailsFragment(imageUtil);
            }
        });
        if (getParentFragment() instanceof ExerciseDetailsPager) {
            this.pager = (ExerciseDetailsPager) getParentFragment();
        }
        return inflate;
    }

    public /* synthetic */ void lambda$onCreateView$5$MachineDetailsFragment(View view) {
        if (this.isImageFitToScreen) {
            this.isImageFitToScreen = false;
            this.machinePhoto.setLayoutParams(new LinearLayout.LayoutParams(-1, -2));
            this.machinePhoto.setAdjustViewBounds(true);
            this.machinePhoto.setMaxHeight((int) (getView().getHeight() * 0.2d));
            this.machinePhoto.setScaleType(ImageView.ScaleType.CENTER_CROP);
            return;
        }
        String str = this.mCurrentPhotoPath;
        if (str == null || str.isEmpty() || !new File(this.mCurrentPhotoPath).exists()) {
            return;
        }
        this.isImageFitToScreen = true;
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inJustDecodeBounds = true;
        BitmapFactory.decodeFile(this.mCurrentPhotoPath, options);
        float f = options.outWidth;
        this.machinePhoto.setAdjustViewBounds(true);
        this.machinePhoto.setMaxHeight((int) (options.outHeight / ((int) (f / this.machinePhoto.getWidth()))));
        this.machinePhoto.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
    }

    public /* synthetic */ void lambda$onCreateView$6$MachineDetailsFragment(ImageUtil imageUtil) {
        imageUtil.getView().setImageDrawable(getActivity().getResources().getDrawable(R.drawable.ic_machine));
        this.mCurrentPhotoPath = null;
        requestForSave();
    }

    @Override // androidx.fragment.app.Fragment
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
    }

    @Override // androidx.fragment.app.Fragment
    public void onStart() {
        super.onStart();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showDeleteDialog(final long j) {
        new AppDialog(getContext(), 3).setTitleText(getString(R.string.DeleteRecordDialog)).setContentText(getResources().getText(R.string.areyousure).toString()).setCancelText(getResources().getText(R.string.global_no).toString()).setConfirmText(getResources().getText(R.string.global_yes).toString()).showCancelButton(true).setConfirmClickListener(new AppDialog.OnSweetClickListener() { // from class: com.easyfitness.machines.-$$Lambda$MachineDetailsFragment$R4zqRAWKlR5J5uUzs2ISm0Fbg0Y
            @Override // com.easyfitness.utils.AppDialog.OnSweetClickListener
            public final void onClick(AppDialog sweetAlertDialog) {
                MachineDetailsFragment.this.lambda$showDeleteDialog$7$MachineDetailsFragment(j, sweetAlertDialog);
            }
        }).show();
    }

    public /* synthetic */ void lambda$showDeleteDialog$7$MachineDetailsFragment(long j, AppDialog sweetAlertDialog) {
        this.mDbRecord.deleteRecord(j);
        AppToast.infoToast(getActivity(), getResources().getText(R.string.removedid).toString(), 80, AppToast.LENGTH_LONG);
        sweetAlertDialog.dismissWithAnimation();
    }

    private boolean CreateMuscleDialog() {
        if (this.isCreateMuscleDialogActive) {
            return true;
        }
        this.isCreateMuscleDialogActive = true;
        AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());
        builder.setTitle(getResources().getString(R.string.selectMuscles));
        builder.setMultiChoiceItems(this._muscles, this._selections, new DialogInterface.OnMultiChoiceClickListener() { // from class: com.easyfitness.machines.-$$Lambda$MachineDetailsFragment$YZoMQC6D1x-P9XB895M-f9ta9Y0
            @Override // android.content.DialogInterface.OnMultiChoiceClickListener
            public final void onClick(DialogInterface dialogInterface, int i, boolean z) {
                MachineDetailsFragment.this.lambda$CreateMuscleDialog$8$MachineDetailsFragment(dialogInterface, i, z);
            }
        });
        builder.setPositiveButton(getResources().getString(R.string.global_ok), new DialogInterface.OnClickListener() { // from class: com.easyfitness.machines.-$$Lambda$MachineDetailsFragment$z2wRRcg2poRxiURnDsT3t9lY7FI
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                MachineDetailsFragment.this.lambda$CreateMuscleDialog$9$MachineDetailsFragment(dialogInterface, i);
            }
        });
        builder.setNegativeButton(getResources().getString(R.string.global_cancel), new DialogInterface.OnClickListener() { // from class: com.easyfitness.machines.-$$Lambda$MachineDetailsFragment$D87hs19Q3mi-i7u3Ev30IL2UN_g
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                MachineDetailsFragment.this.lambda$CreateMuscleDialog$10$MachineDetailsFragment(dialogInterface, i);
            }
        });
        builder.show();
        return true;
    }

    public /* synthetic */ void lambda$CreateMuscleDialog$8$MachineDetailsFragment(DialogInterface dialogInterface, int i, boolean z) {
        if (z) {
            this.selectMuscleList.add(Integer.valueOf(i));
        } else if (this.selectMuscleList.contains(Integer.valueOf(i))) {
            this.selectMuscleList.remove(Integer.valueOf(i));
        }
    }

    public /* synthetic */ void lambda$CreateMuscleDialog$9$MachineDetailsFragment(DialogInterface dialogInterface, int i) {
        StringBuilder sb = new StringBuilder();
        boolean z = true;
        int i2 = 0;
        while (true) {
            boolean[] zArr = this._selections;
            if (i2 < zArr.length) {
                if (zArr[i2] && z) {
                    sb = new StringBuilder(this._muscles[i2].toString());
                    z = false;
                } else if (this._selections[i2] && !z) {
                    sb.append(";");
                    sb.append(this._muscles[i2]);
                }
                i2++;
            } else {
                setMuscleText(sb.toString());
                this.isCreateMuscleDialogActive = false;
                return;
            }
        }
    }

    public /* synthetic */ void lambda$CreateMuscleDialog$10$MachineDetailsFragment(DialogInterface dialogInterface, int i) {
        this.isCreateMuscleDialogActive = false;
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
                ImageUtil.setPic(this.machinePhoto, filePath);
                ImageUtil.saveThumb(this.mCurrentPhotoPath);
                this.imgUtil.galleryAddPic(this, this.mCurrentPhotoPath);
                requestForSave();
                return;
            }
            return;
        }
        if (i == 2) {
            if (i2 == -1) {
                String realPath = RealPathUtil.getRealPath(getContext(), intent.getData());
                ImageUtil.setPic(this.machinePhoto, realPath);
                ImageUtil.saveThumb(realPath);
                this.mCurrentPhotoPath = realPath;
                requestForSave();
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
        new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
        if ("mounted".equals(Environment.getExternalStorageState())) {
            File externalStoragePublicDirectory = Environment.getExternalStoragePublicDirectory("/FastnFitness/Camera/");
            if (!externalStoragePublicDirectory.exists()) {
                externalStoragePublicDirectory.mkdirs();
            }
            try {
                File moveFile = this.imgUtil.moveFile(file, externalStoragePublicDirectory);
                Log.v("Moving", "Moving file successful.");
                realPath2 = moveFile.getPath();
            } catch (IOException e) {
                e.printStackTrace();
                Log.v("Moving", "Moving file failed.");
            }
            ImageUtil.setPic(this.machinePhoto, realPath2);
            ImageUtil.saveThumb(realPath2);
            this.mCurrentPhotoPath = realPath2;
            requestForSave();
        }
    }

    public void setMuscleText(String str) {
        this.musclesList.setText(str);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void requestForSave() {
        this.toBeSaved = true;
        ExerciseDetailsPager exerciseDetailsPager = this.pager;
        if (exerciseDetailsPager != null) {
            exerciseDetailsPager.requestForSave();
        }
    }

    public void buildMusclesTable() {
        this._muscles[0] = getActivity().getResources().getString(R.string.biceps);
        this._muscles[1] = getActivity().getResources().getString(R.string.triceps);
        this._muscles[2] = getActivity().getResources().getString(R.string.pectoraux);
        this._muscles[3] = getActivity().getResources().getString(R.string.dorseaux);
        this._muscles[4] = getActivity().getResources().getString(R.string.abdominaux);
        this._muscles[5] = getActivity().getResources().getString(R.string.quadriceps);
        this._muscles[6] = getActivity().getResources().getString(R.string.ischio_jambiers);
        this._muscles[7] = getActivity().getResources().getString(R.string.adducteurs);
        this._muscles[8] = getActivity().getResources().getString(R.string.mollets);
        this._muscles[9] = getActivity().getResources().getString(R.string.deltoids);
    }

    public String getMuscleNameFromId(int i) {
        try {
            return this._muscles[i].toString();
        } catch (Exception e) {
            e.printStackTrace();
            return "";
        }
    }

    public int getMuscleIdFromName(String str) {
        int i = 0;
        while (true) {
            CharSequence[] charSequenceArr = this._muscles;
            if (i >= charSequenceArr.length) {
                return -1;
            }
            if (charSequenceArr[i].toString().equals(str)) {
                return i;
            }
            i++;
        }
    }

    public String getDBStringFromInput(String str) {
        String[] split = str.split(";");
        StringBuilder sb = new StringBuilder();
        if (str.isEmpty()) {
            return "";
        }
        if (split.length > 0) {
            sb = new StringBuilder(String.valueOf(getMuscleIdFromName(split[0])));
            for (int i = 1; i < split.length; i++) {
                sb.append(";");
                sb.append(getMuscleIdFromName(split[i]));
            }
        }
        return sb.toString();
    }

    public String getInputFromDBString(String str) {
        String[] split = str.split(";");
        StringBuilder sb = new StringBuilder();
        try {
            if (split.length > 0) {
                if (split[0].isEmpty()) {
                    return "";
                }
                if (!split[0].equals("-1")) {
                    sb = new StringBuilder(getMuscleNameFromId(Integer.valueOf(split[0]).intValue()));
                    this._selections[Integer.valueOf(split[0]).intValue()] = true;
                    for (int i = 1; i < split.length; i++) {
                        if (!split[i].equals("-1")) {
                            sb.append(";");
                            sb.append(getMuscleNameFromId(Integer.valueOf(split[i]).intValue()));
                            this._selections[Integer.valueOf(split[i]).intValue()] = true;
                        }
                    }
                }
            }
        } catch (NumberFormatException e) {
            sb = new StringBuilder();
            e.printStackTrace();
        }
        return sb.toString();
    }

    public int getCameraPhotoOrientation(Context context, Uri uri, String str) {
        try {
            context.getContentResolver().notifyChange(uri, null);
            int attributeInt = new ExifInterface(new File(str).getAbsolutePath()).getAttributeInt(ExifInterface.TAG_ORIENTATION, 1);
            if (attributeInt == 3) {
                return 180;
            }
            if (attributeInt != 6) {
                return attributeInt != 8 ? 0 : 270;
            }
            return 90;
        } catch (Exception e) {
            e.printStackTrace();
            return 0;
        }
    }

    public boolean toBeSaved() {
        return this.toBeSaved;
    }

    public void machineSaved() {
        this.toBeSaved = false;
    }

    public Machine getMachine() {
        Machine machine = this.mMachine;
        machine.setName(this.machineName.getText().toString());
        machine.setDescription(this.machineDescription.getText().toString());
        machine.setBodyParts(getDBStringFromInput(this.musclesList.getText().toString()));
        machine.setPicture(this.mCurrentPhotoPath);
        machine.setFavorite(false);
        machine.setType(this.selectedType);
        return machine;
    }
}
