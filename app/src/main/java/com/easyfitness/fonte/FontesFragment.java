package com.easyfitness.fonte;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.os.Bundle;
import android.preference.PreferenceManager;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.TimePicker;
import android.widget.Toast;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;
import com.easyfitness.utils.AppDialog;
import com.easyfitness.BtnClickListener;
import com.easyfitness.CountdownDialogbox;
import com.easyfitness.DAO.Cardio;
import com.easyfitness.DAO.DAOCardio;
import com.easyfitness.DAO.DAOFonte;
import com.easyfitness.DAO.DAOMachine;
import com.easyfitness.DAO.DAORecord;
import com.easyfitness.DAO.Fonte;
import com.easyfitness.DAO.IRecord;
import com.easyfitness.DAO.Machine;
import com.easyfitness.DAO.Profile;
import com.easyfitness.DAO.Weight;
import com.easyfitness.DatePickerDialogFragment;
import com.easyfitness.MainActivity;
import com.easyfitness.R;
import com.easyfitness.TimePickerDialogFragment;
import com.easyfitness.fonte.FontesFragment;
import com.easyfitness.machines.ExerciseDetailsPager;
import com.easyfitness.machines.MachineArrayFullAdapter;
import com.easyfitness.machines.MachineCursorAdapter;
import com.easyfitness.utils.DateConverter;
import com.easyfitness.utils.ExpandedListView;
import com.easyfitness.utils.ImageUtil;
import com.easyfitness.utils.UnitConverter;
import com.mikhaellopez.circularimageview.CircularImageView;
import com.easyfitness.utils.AppToast;
import java.text.DecimalFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.TimeZone;

/* loaded from: classes.dex */
public class FontesFragment extends Fragment {
    AlertDialog machineListDialog;
    MainActivity mActivity = null;
    Profile mProfile = null;
    EditText dateEdit = null;
    AutoCompleteTextView machineEdit = null;
    MachineArrayFullAdapter machineEditAdapter = null;
    EditText serieEdit = null;
    EditText repetitionEdit = null;
    EditText poidsEdit = null;
    LinearLayout detailsLayout = null;
    Button addButton = null;
    ExpandedListView recordList = null;
    String[] machineListArray = null;
    ImageButton machineListButton = null;
    Spinner unitSpinner = null;
    ImageButton detailsExpandArrow = null;
    EditText restTimeEdit = null;
    CheckBox restTimeCheck = null;
    DatePickerDialogFragment mDateFrag = null;
    TimePickerDialogFragment mDurationFrag = null;
    CircularImageView machineImage = null;
    TextView minText = null;
    TextView maxText = null;
    int lTableColor = 1;
    LinearLayout minMaxLayout = null;
    LinearLayout exerciseTypeSelectorLayout = null;
    TextView bodybuildingSelector = null;
    TextView cardioSelector = null;
    int selectedType = 0;
    LinearLayout bodyBuildingLayout = null;
    LinearLayout cardioLayout = null;
    LinearLayout restTimeLayout = null;
    EditText distanceEdit = null;
    EditText durationEdit = null;
    public TimePickerDialog.OnTimeSetListener timeSet = new TimePickerDialog.OnTimeSetListener() { // from class: com.easyfitness.fonte.-$$Lambda$FontesFragment$dNYCVbH6Hfg3frmRsvuZkixbNJM
        @Override // android.app.TimePickerDialog.OnTimeSetListener
        public final void onTimeSet(TimePicker timePicker, int i, int i2) {
            FontesFragment.this.lambda$new$0$FontesFragment(timePicker, i, i2);
        }
    };
    private DAOFonte mDbBodyBuilding = null;
    private DAOCardio mDbCardio = null;
    private DAORecord mDb = null;
    private DAOMachine mDbMachine = null;
    private View.OnClickListener collapseDetailsClick = new View.OnClickListener() { // from class: com.easyfitness.fonte.-$$Lambda$FontesFragment$vFATvzgXe9HuJlAoZYIa00snBzo
        @Override // android.view.View.OnClickListener
        public final void onClick(View view) {
            FontesFragment.this.lambda$new$1$FontesFragment(view);
        }
    };
    private View.OnClickListener clickExerciseTypeSelector = new View.OnClickListener() { // from class: com.easyfitness.fonte.-$$Lambda$FontesFragment$HV2h58G9Qdh0rLUYUABRAnUWUzo
        @Override // android.view.View.OnClickListener
        public final void onClick(View view) {
            FontesFragment.this.lambda$new$2$FontesFragment(view);
        }
    };
    private View.OnKeyListener checkExerciseExists = new View.OnKeyListener() { // from class: com.easyfitness.fonte.-$$Lambda$FontesFragment$34kgibT0wlSjZvW-Gs9O5xOCcSM
        @Override // android.view.View.OnKeyListener
        public final boolean onKey(View view, int i, KeyEvent keyEvent) {
            return FontesFragment.this.lambda$new$3$FontesFragment(view, i, keyEvent);
        }
    };
    private View.OnFocusChangeListener restTimeEditChange = new View.OnFocusChangeListener() { // from class: com.easyfitness.fonte.-$$Lambda$FontesFragment$feMDIvtjgZoz-L-S9ykHe05M_YA
        @Override // android.view.View.OnFocusChangeListener
        public final void onFocusChange(View view, boolean z) {
            FontesFragment.this.lambda$new$4$FontesFragment(view, z);
        }
    };
    private CompoundButton.OnCheckedChangeListener restTimeCheckChange = new CompoundButton.OnCheckedChangeListener() { // from class: com.easyfitness.fonte.-$$Lambda$FontesFragment$gT-GUXSM6uG8obFnuTqBeU5Xv9I
        @Override // android.widget.CompoundButton.OnCheckedChangeListener
        public final void onCheckedChanged(CompoundButton compoundButton, boolean z) {
            FontesFragment.this.lambda$new$5$FontesFragment(compoundButton, z);
        }
    };
    private BtnClickListener itemClickDeleteRecord = new BtnClickListener() { // from class: com.easyfitness.fonte.-$$Lambda$FontesFragment$KD8w6BVSaWvAQ0u3A-OVERb0bEc
        @Override // com.easyfitness.BtnClickListener
        public final void onBtnClick(long j) {
            FontesFragment.this.showDeleteDialog(j);
        }
    };
    private BtnClickListener itemClickCopyRecord = new BtnClickListener() { // from class: com.easyfitness.fonte.-$$Lambda$FontesFragment$-nN_LVDMEFdiDs520xF_ahLRdo8
        @Override // com.easyfitness.BtnClickListener
        public final void onBtnClick(long j) {
            FontesFragment.this.lambda$new$6$FontesFragment(j);
        }
    };
    private View.OnClickListener clickAddButton = new View.OnClickListener() { // from class: com.easyfitness.fonte.-$$Lambda$FontesFragment$khfHQqMbswIK6NQ3XH_ZQeQh460
        @Override // android.view.View.OnClickListener
        public final void onClick(View view) {
            FontesFragment.this.lambda$new$7$FontesFragment(view);
        }
    };
    private View.OnClickListener onClickMachineListWithIcons = new AnonymousClass1();
    private AdapterView.OnItemLongClickListener itemlongclickDeleteRecord = new AdapterView.OnItemLongClickListener() { // from class: com.easyfitness.fonte.-$$Lambda$FontesFragment$C3u3G-C8X0NhwJGU6pNxQwr9248
        @Override // android.widget.AdapterView.OnItemLongClickListener
        public final boolean onItemLongClick(AdapterView adapterView, View view, int i, long j) {
            return FontesFragment.this.lambda$new$8$FontesFragment(adapterView, view, i, j);
        }
    };
    private AdapterView.OnItemClickListener onItemClickFilterList = new AdapterView.OnItemClickListener() { // from class: com.easyfitness.fonte.-$$Lambda$FontesFragment$YIlvSAMYW3sp9OMyfAulLJVNnlA
        @Override // android.widget.AdapterView.OnItemClickListener
        public final void onItemClick(AdapterView adapterView, View view, int i, long j) {
            FontesFragment.this.lambda$new$9$FontesFragment(adapterView, view, i, j);
        }
    };
    private DatePickerDialog.OnDateSetListener dateSet = new DatePickerDialog.OnDateSetListener() { // from class: com.easyfitness.fonte.-$$Lambda$FontesFragment$5dHhaNSZge-68byseRixjdGVggQ
        @Override // android.app.DatePickerDialog.OnDateSetListener
        public final void onDateSet(DatePicker datePicker, int i, int i2, int i3) {
            FontesFragment.this.lambda$new$10$FontesFragment(datePicker, i, i2, i3);
        }
    };
    private View.OnClickListener clickDateEdit = new View.OnClickListener() { // from class: com.easyfitness.fonte.-$$Lambda$FontesFragment$CGbr8qrxD07N0B3xGgdB_6x6o9c
        @Override // android.view.View.OnClickListener
        public final void onClick(View view) {
            FontesFragment.this.lambda$new$11$FontesFragment(view);
        }
    };
    private View.OnFocusChangeListener touchRazEdit = new View.OnFocusChangeListener() { // from class: com.easyfitness.fonte.-$$Lambda$FontesFragment$A40khM4tZPjHDRFocOggEGH6hOk
        @Override // android.view.View.OnFocusChangeListener
        public final void onFocusChange(View view, boolean z) {
            FontesFragment.this.lambda$new$12$FontesFragment(view, z);
        }
    };

    public FontesFragment getFragment() {
        return this;
    }

    public /* synthetic */ void lambda$new$0$FontesFragment(TimePicker timePicker, int i, int i2) {
        String num;
        String num2;
        if (i2 < 10) {
            num = "0" + Integer.toString(i2);
        } else {
            num = Integer.toString(i2);
        }
        if (i < 10) {
            num2 = "0" + Integer.toString(i);
        } else {
            num2 = Integer.toString(i);
        }
        this.durationEdit.setText(num2 + ":" + num);
        hideKeyboard(this.durationEdit);
    }

    public /* synthetic */ void lambda$new$1$FontesFragment(View view) {
        LinearLayout linearLayout = this.detailsLayout;
        linearLayout.setVisibility(linearLayout.isShown() ? 8 : 0);
        this.detailsExpandArrow.setImageResource(this.detailsLayout.isShown() ? R.drawable.baseline_keyboard_arrow_up_black_36 : R.drawable.baseline_keyboard_arrow_down_black_36);
        saveSharedParams();
    }

    public /* synthetic */ void lambda$new$2$FontesFragment(View view) {
        if (view.getId() == R.id.cardioSelection) {
            changeExerciseTypeUI(1, true);
        } else {
            changeExerciseTypeUI(0, true);
        }
    }

    public /* synthetic */ boolean lambda$new$3$FontesFragment(View view, int i, KeyEvent keyEvent) {
        Machine machine = this.mDbMachine.getMachine(this.machineEdit.getText().toString());
        if (machine == null) {
            showExerciseTypeSelector(true);
        } else {
            changeExerciseTypeUI(machine.getType(), false);
        }
        return false;
    }

    public /* synthetic */ void lambda$new$4$FontesFragment(View view, boolean z) {
        if (z) {
            return;
        }
        saveSharedParams();
    }

    public /* synthetic */ void lambda$new$5$FontesFragment(CompoundButton compoundButton, boolean z) {
        saveSharedParams();
    }

    public /* synthetic */ void lambda$new$6$FontesFragment(long j) {
        IRecord record = this.mDb.getRecord(j);
        if (record != null) {
            setCurrentMachine(record.getExercise());
            if (record.getType() == 0) {
                Fonte fonte = (Fonte) record;
                this.repetitionEdit.setText(String.format("%d", Integer.valueOf(fonte.getRepetition())));
                this.serieEdit.setText(String.format("%d", Integer.valueOf(fonte.getSerie())));
                this.poidsEdit.setText(new DecimalFormat("#.##").format(fonte.getPoids()));
            } else if (record.getType() == 1) {
                this.distanceEdit.setText(new DecimalFormat("#.##").format(((Cardio) record).getDistance()));
                this.durationEdit.setText(DateConverter.durationToHoursMinutesStr(((Cardio) record).getDuration()));
            }
            AppToast.infoToast(getMainActivity(), getString(R.string.recordcopied), 80, AppToast.LENGTH_SHORT);
        }
    }

    public /* synthetic */ void lambda$new$7$FontesFragment(View view) {
        Date date;
        int type;
        long j;
        float f;
        int i;
        int i2;
        if (this.machineEdit.getText().toString().isEmpty()) {
            AppToast.warningToast(getActivity(), getResources().getText(R.string.missinginfo).toString(), 80, AppToast.LENGTH_SHORT);
            return;
        }
        try {
            SimpleDateFormat simpleDateFormat = new SimpleDateFormat("dd/MM/yyyy");
            simpleDateFormat.setTimeZone(TimeZone.getTimeZone("GMT"));
            date = simpleDateFormat.parse(this.dateEdit.getText().toString());
        } catch (ParseException e) {
            e.printStackTrace();
            date = new Date();
        }
        Date date2 = date;
        Machine machine = this.mDbMachine.getMachine(this.machineEdit.getText().toString());
        if (machine == null) {
            type = this.selectedType;
        } else {
            type = machine.getType();
        }
        int i3 = 1;
        if (type == 0) {
            if (this.serieEdit.getText().toString().isEmpty() || this.repetitionEdit.getText().toString().isEmpty() || this.poidsEdit.getText().toString().isEmpty()) {
                AppToast.warningToast(getActivity(), getResources().getText(R.string.missinginfo).toString(), 80, AppToast.LENGTH_SHORT);
                return;
            }
            float parseFloat = Float.parseFloat(this.poidsEdit.getText().toString().replaceAll(",", "."));
            if (this.unitSpinner.getSelectedItem().toString().equals(getView().getContext().getString(R.string.LbsUnitLabel))) {
                f = UnitConverter.LbstoKg(parseFloat);
                i = 1;
            } else {
                f = parseFloat;
                i = 0;
            }
            this.mDbBodyBuilding.addBodyBuildingRecord(date2, this.machineEdit.getText().toString(), Integer.parseInt(this.serieEdit.getText().toString()), Integer.parseInt(this.repetitionEdit.getText().toString()), f, getProfil(), i, "", DateConverter.currentTime());
            float totalWeightSession = this.mDbBodyBuilding.getTotalWeightSession(date2);
            float totalWeightMachine = this.mDbBodyBuilding.getTotalWeightMachine(date2, this.machineEdit.getText().toString());
            int nbSeries = this.mDbBodyBuilding.getNbSeries(date2, this.machineEdit.getText().toString());
            boolean isChecked = this.restTimeCheck.isChecked();
            try {
                i2 = Integer.valueOf(this.restTimeEdit.getText().toString()).intValue();
            } catch (NumberFormatException unused) {
                i2 = 60;
                this.restTimeEdit.setText("60");
            }
            if (isChecked && DateConverter.dateToLocalDateStr(date2, getContext()).equals(DateConverter.dateToLocalDateStr(new Date(), getContext()))) {
                CountdownDialogbox countdownDialogbox = new CountdownDialogbox(this.mActivity, i2);
                countdownDialogbox.setNbSeries(nbSeries);
                countdownDialogbox.setTotalWeightMachine(totalWeightMachine);
                countdownDialogbox.setTotalWeightSession(totalWeightSession);
                countdownDialogbox.show();
            }
            i3 = 1;
        } else if (type == 1) {
            if (this.durationEdit.getText().toString().isEmpty() && this.distanceEdit.getText().toString().isEmpty()) {
                AppToast.warningToast(getActivity(), getResources().getText(R.string.missinginfo).toString(), 80, AppToast.LENGTH_SHORT);
                return;
            }
            try {
                SimpleDateFormat simpleDateFormat2 = new SimpleDateFormat("HH:mm");
                simpleDateFormat2.setTimeZone(TimeZone.getTimeZone("GMT"));
                j = simpleDateFormat2.parse(this.durationEdit.getText().toString()).getTime();
            } catch (ParseException e2) {
                e2.printStackTrace();
                j = 0;
            }
            this.mDbCardio.addCardioRecord(date2, DateConverter.currentTime(), this.machineEdit.getText().toString(), this.distanceEdit.getText().toString().isEmpty() ? 0.0f : Float.parseFloat(this.distanceEdit.getText().toString()), j, getProfil());
        }
        getActivity().findViewById(R.id.drawer_layout).requestFocus();
        hideKeyboard(view);
        this.lTableColor = (this.lTableColor + i3) % 2;
        refreshData();
        this.machineEdit.setAdapter(new ArrayAdapter(getView().getContext(), android.R.layout.simple_dropdown_item_1line, this.mDb.getAllMachines(getProfil())));
        this.addButton.setText(getView().getContext().getString(R.string.AddLabel) + "\n(" + DateConverter.currentTime() + ")");
        this.mDbCardio.closeCursor();
        this.mDbBodyBuilding.closeCursor();
        this.mDb.closeCursor();
    }

    /* renamed from: com.easyfitness.fonte.FontesFragment$1, reason: invalid class name */
    class AnonymousClass1 implements View.OnClickListener {
        AnonymousClass1() {
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            if (FontesFragment.this.machineListDialog == null || !FontesFragment.this.machineListDialog.isShowing()) {
                ListView listView = new ListView(view.getContext());
                Cursor allMachines = FontesFragment.this.mDbMachine.getAllMachines();
                if (allMachines == null || allMachines.getCount() == 0) {
                    AppToast.warningToast(FontesFragment.this.getActivity(), FontesFragment.this.getResources().getText(R.string.createExerciseFirst).toString(), 80, AppToast.LENGTH_SHORT);
                    listView.setAdapter((ListAdapter) null);
                    return;
                }
                if (listView.getAdapter() == null) {
                    listView.setAdapter((ListAdapter) new MachineCursorAdapter(view.getContext(), allMachines, 0, FontesFragment.this.mDbMachine));
                } else {
                    Cursor swapCursor = ((MachineCursorAdapter) listView.getAdapter()).swapCursor(allMachines);
                    if (swapCursor != null) {
                        swapCursor.close();
                    }
                }
                listView.setOnItemClickListener(new AdapterView.OnItemClickListener() { // from class: com.easyfitness.fonte.-$$Lambda$FontesFragment$1$S9_uTBOwozG_ByvPi26lqCSund4
                    @Override // android.widget.AdapterView.OnItemClickListener
                    public final void onItemClick(AdapterView adapterView, View view2, int i, long j) {
                        FontesFragment.AnonymousClass1.this.lambda$onClick$0$FontesFragment$1(adapterView, view2, i, j);
                    }
                });
                AlertDialog.Builder builder = new AlertDialog.Builder(view.getContext());
                builder.setTitle(R.string.selectMachineDialogLabel);
                builder.setView(listView);
                FontesFragment.this.machineListDialog = builder.create();
                FontesFragment.this.machineListDialog.show();
            }
        }

        public /* synthetic */ void lambda$onClick$0$FontesFragment$1(AdapterView adapterView, View view, int i, long j) {
            FontesFragment.this.setCurrentMachine(new DAOMachine(FontesFragment.this.getContext()).getMachine(Long.parseLong(((TextView) view.findViewById(R.id.LIST_MACHINE_ID)).getText().toString())).getName());
            FontesFragment.this.getMainActivity().findViewById(R.id.drawer_layout).requestFocus();
            FontesFragment fontesFragment = FontesFragment.this;
            fontesFragment.hideKeyboard(fontesFragment.getMainActivity().findViewById(R.id.drawer_layout));
            if (FontesFragment.this.machineListDialog.isShowing()) {
                FontesFragment.this.machineListDialog.dismiss();
            }
        }
    }

    public /* synthetic */ boolean lambda$new$8$FontesFragment(AdapterView adapterView, View view, int i, long j) {
        showRecordListMenu(j);
        return true;
    }

    public /* synthetic */ void lambda$new$9$FontesFragment(AdapterView adapterView, View view, int i, long j) {
        setCurrentMachine(this.machineEdit.getText().toString());
    }

    public /* synthetic */ void lambda$new$10$FontesFragment(DatePicker datePicker, int i, int i2, int i3) {
        this.dateEdit.setText(DateConverter.dateToString(i, i2 + 1, i3));
        hideKeyboard(this.dateEdit);
    }

    public /* synthetic */ void lambda$new$11$FontesFragment(View view) {
        int id = view.getId();
        if (id == R.id.editDate) {
            showDatePickerFragment();
        } else {
            if (id != R.id.editDuration) {
                return;
            }
            showTimePicker();
        }
    }

    public /* synthetic */ void lambda$new$12$FontesFragment(View view, boolean z) {
        if (z) {
            int switchId6 = view.getId();
            if (switchId6 == R.id.editDate) {
                    showDatePickerFragment();
            } else if (switchId6 == R.id.editDistance) {
                    this.distanceEdit.setText("");
            } else if (switchId6 == R.id.editDuration) {
                    showTimePicker();
            } else if (switchId6 == R.id.editMachine) {
                    this.machineEdit.setText("");
                    this.machineImage.setImageResource(R.drawable.ic_machine);
                    this.minMaxLayout.setVisibility(8);
                    showExerciseTypeSelector(true);
            } else if (switchId6 == R.id.editPoids) {
                    this.poidsEdit.setText("");
            } else if (switchId6 == R.id.editRepetition) {
                    this.repetitionEdit.setText("");
            } else if (switchId6 == R.id.editSerie) {
                    this.serieEdit.setText("");
            }
        }
        if (z || view.getId() != R.id.editMachine) {
            return;
        }
        setCurrentMachine(this.machineEdit.getText().toString());
    }

    public static FontesFragment newInstance(String str, int i) {
        FontesFragment fontesFragment = new FontesFragment();
        Bundle bundle = new Bundle();
        bundle.putString("name", str);
        bundle.putInt("id", i);
        fontesFragment.setArguments(bundle);
        return fontesFragment;
    }

    private void showRecordListMenu(final long j) {
        String[] strArr = {getActivity().getResources().getString(R.string.DeleteLabel), getActivity().getResources().getString(R.string.EditLabel), getActivity().getResources().getString(R.string.ShareLabel)};
        AlertDialog.Builder builder = new AlertDialog.Builder(getView().getContext());
        builder.setTitle("").setItems(strArr, new DialogInterface.OnClickListener() { // from class: com.easyfitness.fonte.-$$Lambda$FontesFragment$30PoTtI3F5wzJATt-Es-rTLXW9U
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                FontesFragment.this.lambda$showRecordListMenu$13$FontesFragment(j, dialogInterface, i);
            }
        });
        builder.show();
    }

    public /* synthetic */ void lambda$showRecordListMenu$13$FontesFragment(long j, DialogInterface dialogInterface, int i) {
        String replace;
        ((AlertDialog) dialogInterface).getListView();
        if (i == 0) {
            showDeleteDialog(j);
            return;
        }
        if (i == 1) {
            Toast.makeText(getActivity(), R.string.edit_soon_available, 0).show();
            return;
        }
        if (i != 2) {
            return;
        }
        IRecord record = this.mDb.getRecord(j);
        if (record.getType() == 0) {
            Fonte fonte = (Fonte) record;
            replace = getView().getContext().getResources().getText(R.string.ShareTextDefault).toString().replace(getView().getContext().getResources().getText(R.string.ShareParamWeight), String.valueOf(fonte.getPoids())).replace(getView().getContext().getResources().getText(R.string.ShareParamMachine), fonte.getExercise());
        } else {
            Cardio cardio = (Cardio) record;
            replace = "I have done __METER__ in __TIME__ on __MACHINE__.".replace("__METER__", String.valueOf(cardio.getDistance())).replace("__TIME__", String.valueOf(cardio.getDuration())).replace(getView().getContext().getResources().getText(R.string.ShareParamMachine), cardio.getExercise());
        }
        shareRecord(replace);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showDeleteDialog(final long j) {
        new AppDialog(getContext(), 3).setTitleText(getString(R.string.DeleteRecordDialog)).setContentText(getResources().getText(R.string.areyousure).toString()).setCancelText(getResources().getText(R.string.global_no).toString()).setConfirmText(getResources().getText(R.string.global_yes).toString()).showCancelButton(true).setConfirmClickListener(new AppDialog.OnSweetClickListener() { // from class: com.easyfitness.fonte.-$$Lambda$FontesFragment$VIwFSwHb1ZC33NVUgGISvr5-US4
            @Override // com.easyfitness.utils.AppDialog.OnSweetClickListener
            public final void onClick(AppDialog sweetAlertDialog) {
                FontesFragment.this.lambda$showDeleteDialog$14$FontesFragment(j, sweetAlertDialog);
            }
        }).show();
    }

    public /* synthetic */ void lambda$showDeleteDialog$14$FontesFragment(long j, AppDialog sweetAlertDialog) {
        this.mDb.deleteRecord(j);
        updateRecordTable(this.machineEdit.getText().toString());
        AppToast.infoToast(getActivity(), getResources().getText(R.string.removedid).toString(), 80, AppToast.LENGTH_LONG);
        sweetAlertDialog.dismissWithAnimation();
    }

    @Override // androidx.fragment.app.Fragment
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        int i;
        View inflate = layoutInflater.inflate(R.layout.tab_fontes, viewGroup, false);
        this.dateEdit = (EditText) inflate.findViewById(R.id.editDate);
        this.machineEdit = (AutoCompleteTextView) inflate.findViewById(R.id.editMachine);
        this.serieEdit = (EditText) inflate.findViewById(R.id.editSerie);
        this.repetitionEdit = (EditText) inflate.findViewById(R.id.editRepetition);
        this.poidsEdit = (EditText) inflate.findViewById(R.id.editPoids);
        this.recordList = (ExpandedListView) inflate.findViewById(R.id.listRecord);
        this.machineListButton = (ImageButton) inflate.findViewById(R.id.buttonListMachine);
        this.addButton = (Button) inflate.findViewById(R.id.addperff);
        this.unitSpinner = (Spinner) inflate.findViewById(R.id.spinnerUnit);
        this.detailsLayout = (LinearLayout) inflate.findViewById(R.id.notesLayout);
        this.detailsExpandArrow = (ImageButton) inflate.findViewById(R.id.buttonExpandArrow);
        this.restTimeEdit = (EditText) inflate.findViewById(R.id.editRestTime);
        this.restTimeCheck = (CheckBox) inflate.findViewById(R.id.restTimecheckBox);
        this.machineImage = (CircularImageView) inflate.findViewById(R.id.imageMachine);
        this.minText = (TextView) inflate.findViewById(R.id.minText);
        this.maxText = (TextView) inflate.findViewById(R.id.maxText);
        this.bodyBuildingLayout = (LinearLayout) inflate.findViewById(R.id.bodybuildingLayout);
        this.cardioLayout = (LinearLayout) inflate.findViewById(R.id.cardioLayout);
        this.bodybuildingSelector = (TextView) inflate.findViewById(R.id.bodyBuildingSelection);
        this.cardioSelector = (TextView) inflate.findViewById(R.id.cardioSelection);
        this.exerciseTypeSelectorLayout = (LinearLayout) inflate.findViewById(R.id.exerciseTypeSelectionLayout);
        this.minMaxLayout = (LinearLayout) inflate.findViewById(R.id.minmaxLayout);
        this.restTimeLayout = (LinearLayout) inflate.findViewById(R.id.restTimeLayout);
        this.durationEdit = (EditText) inflate.findViewById(R.id.editDuration);
        this.distanceEdit = (EditText) inflate.findViewById(R.id.editDistance);
        this.addButton.setOnClickListener(this.clickAddButton);
        this.machineListButton.setOnClickListener(this.onClickMachineListWithIcons);
        this.dateEdit.setOnClickListener(this.clickDateEdit);
        this.dateEdit.setOnFocusChangeListener(this.touchRazEdit);
        this.serieEdit.setOnFocusChangeListener(this.touchRazEdit);
        this.repetitionEdit.setOnFocusChangeListener(this.touchRazEdit);
        this.poidsEdit.setOnFocusChangeListener(this.touchRazEdit);
        this.distanceEdit.setOnFocusChangeListener(this.touchRazEdit);
        this.durationEdit.setOnClickListener(this.clickDateEdit);
        this.durationEdit.setOnFocusChangeListener(this.touchRazEdit);
        this.machineEdit.setOnKeyListener(this.checkExerciseExists);
        this.machineEdit.setOnFocusChangeListener(this.touchRazEdit);
        this.machineEdit.setOnItemClickListener(this.onItemClickFilterList);
        this.recordList.setOnItemLongClickListener(this.itemlongclickDeleteRecord);
        this.detailsExpandArrow.setOnClickListener(this.collapseDetailsClick);
        this.restTimeEdit.setOnFocusChangeListener(this.restTimeEditChange);
        this.restTimeCheck.setOnCheckedChangeListener(this.restTimeCheckChange);
        this.bodybuildingSelector.setOnClickListener(this.clickExerciseTypeSelector);
        this.cardioSelector.setOnClickListener(this.clickExerciseTypeSelector);
        restoreSharedParams();
        try {
            i = Integer.valueOf(PreferenceManager.getDefaultSharedPreferences(getActivity()).getString("defaultUnit", "0")).intValue();
        } catch (NumberFormatException unused) {
            i = 0;
        }
        this.unitSpinner.setSelection(i);
        this.mDbBodyBuilding = new DAOFonte(getContext());
        this.mDbCardio = new DAOCardio(getContext());
        this.mDb = new DAORecord(getContext());
        this.mDbMachine = new DAOMachine(getContext());
        this.dateEdit.setText(DateConverter.currentDate());
        this.selectedType = 0;
        this.machineImage.setOnClickListener(new View.OnClickListener() { // from class: com.easyfitness.fonte.-$$Lambda$FontesFragment$P9-hk97RhmGRMwz4fAsh6n4hWJw
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                FontesFragment.this.lambda$onCreateView$15$FontesFragment(view);
            }
        });
        return inflate;
    }

    public /* synthetic */ void lambda$onCreateView$15$FontesFragment(View view) {
        Machine machine = this.mDbMachine.getMachine(this.machineEdit.getText().toString());
        if (machine != null) {
            ExerciseDetailsPager newInstance = ExerciseDetailsPager.newInstance(machine.getId(), ((MainActivity) getActivity()).getCurrentProfil().getId());
            FragmentTransaction beginTransaction = getActivity().getSupportFragmentManager().beginTransaction();
            beginTransaction.replace(R.id.fragment_container, newInstance, MainActivity.MACHINESDETAILS);
            beginTransaction.addToBackStack(null);
            beginTransaction.commit();
        }
    }

    @Override // androidx.fragment.app.Fragment
    public void onStart() {
        super.onStart();
        this.mActivity = (MainActivity) getActivity();
        refreshData();
    }

    @Override // androidx.fragment.app.Fragment
    public void onActivityCreated(Bundle bundle) {
        super.onActivityCreated(bundle);
    }

    @Override // androidx.fragment.app.Fragment
    public void onSaveInstanceState(Bundle bundle) {
        super.onSaveInstanceState(bundle);
    }

    public String getName() {
        return getArguments().getString("name");
    }

    public int getFragmentId() {
        return getArguments().getInt("id", 0);
    }

    public MainActivity getMainActivity() {
        return this.mActivity;
    }

    private void showDatePickerFragment() {
        DatePickerDialogFragment datePickerDialogFragment = this.mDateFrag;
        if (datePickerDialogFragment == null) {
            DatePickerDialogFragment newInstance = DatePickerDialogFragment.newInstance(this.dateSet);
            this.mDateFrag = newInstance;
            newInstance.show(getActivity().getFragmentManager().beginTransaction(), "dialog");
        } else {
            if (datePickerDialogFragment.isVisible()) {
                return;
            }
            this.mDateFrag.show(getActivity().getFragmentManager().beginTransaction(), "dialog");
        }
    }

    private void showTimePicker() {
        TimePickerDialogFragment timePickerDialogFragment = this.mDurationFrag;
        if (timePickerDialogFragment == null) {
            TimePickerDialogFragment newInstance = TimePickerDialogFragment.newInstance(this.timeSet);
            this.mDurationFrag = newInstance;
            newInstance.show(getActivity().getFragmentManager().beginTransaction(), "dialog_time");
        } else {
            if (timePickerDialogFragment.isVisible()) {
                return;
            }
            this.mDurationFrag.show(getActivity().getFragmentManager().beginTransaction(), "dialog_time");
        }
    }

    public boolean shareRecord(String str) {
        AlertDialog.Builder builder = new AlertDialog.Builder(getView().getContext());
        builder.setTitle(getView().getContext().getResources().getText(R.string.ShareTitle));
        builder.setMessage(getView().getContext().getResources().getText(R.string.ShareInstruction));
        final EditText editText = new EditText(getView().getContext());
        editText.setText(str);
        builder.setView(editText);
        builder.setPositiveButton(getView().getContext().getResources().getText(R.string.ShareText), new DialogInterface.OnClickListener() { // from class: com.easyfitness.fonte.FontesFragment.2
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialogInterface, int i) {
                String obj = editText.getText().toString();
                Intent intent = new Intent();
                intent.setAction("android.intent.action.SEND");
                intent.putExtra("android.intent.extra.TEXT", obj);
                intent.setType("text/plain");
                FontesFragment.this.startActivity(intent);
            }
        });
        builder.setNegativeButton(getView().getContext().getResources().getText(R.string.global_cancel), new DialogInterface.OnClickListener() { // from class: com.easyfitness.fonte.FontesFragment.3
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialogInterface, int i) {
            }
        });
        builder.show();
        return true;
    }

    public DAOFonte getDB() {
        return this.mDbBodyBuilding;
    }

    private Profile getProfil() {
        return this.mActivity.getCurrentProfil();
    }

    public String getMachine() {
        return this.machineEdit.getText().toString();
    }

    public void setCurrentMachine(String str) {
        if (str.isEmpty()) {
            this.machineImage.setImageResource(R.drawable.ic_machine);
            showExerciseTypeSelector(true);
            this.minMaxLayout.setVisibility(8);
            return;
        }
        Machine machine = this.mDbMachine.getMachine(str);
        if (machine == null) {
            this.machineImage.setImageResource(R.drawable.ic_machine);
            showExerciseTypeSelector(true);
            this.minMaxLayout.setVisibility(8);
            return;
        }
        this.machineEdit.setText(machine.getName());
        this.machineImage.setImageResource(R.drawable.ic_machine);
        ImageUtil.setThumb(this.machineImage, new ImageUtil().getThumbPath(machine.getPicture()));
        updateRecordTable(machine.getName());
        changeExerciseTypeUI(machine.getType(), false);
        updateMinMax(machine);
        updateLastRecord(machine);
    }

    private void updateMinMax(Machine machine) {
        float storedWeight;
        String string;
        float storedWeight2;
        String string2;
        if (getProfil() != null && machine != null) {
            if (machine.getType() == 0) {
                Weight min = this.mDbBodyBuilding.getMin(getProfil(), machine);
                if (min != null) {
                    this.minMaxLayout.setVisibility(0);
                    if (min.getStoredUnit() == 1) {
                        storedWeight = UnitConverter.KgtoLbs(min.getStoredWeight());
                        string = getContext().getString(R.string.LbsUnitLabel);
                    } else {
                        storedWeight = min.getStoredWeight();
                        string = getContext().getString(R.string.KgUnitLabel);
                    }
                    DecimalFormat decimalFormat = new DecimalFormat("#.##");
                    this.minText.setText(decimalFormat.format(storedWeight) + " " + string);
                    Weight max = this.mDbBodyBuilding.getMax(getProfil(), machine);
                    if (max.getStoredUnit() == 1) {
                        storedWeight2 = UnitConverter.KgtoLbs(max.getStoredWeight());
                        string2 = getContext().getString(R.string.LbsUnitLabel);
                    } else {
                        storedWeight2 = max.getStoredWeight();
                        string2 = getContext().getString(R.string.KgUnitLabel);
                    }
                    this.maxText.setText(decimalFormat.format(storedWeight2) + " " + string2);
                    return;
                }
                this.minText.setText("-");
                this.maxText.setText("-");
                this.minMaxLayout.setVisibility(8);
                return;
            }
            if (machine.getType() == 1) {
                this.minMaxLayout.setVisibility(8);
                return;
            }
            return;
        }
        this.minText.setText("-");
        this.maxText.setText("-");
        this.minMaxLayout.setVisibility(8);
    }

    private void updateLastRecord(Machine machine) {
        IRecord lastExerciseRecord = this.mDb.getLastExerciseRecord(machine.getId(), getProfil());
        if (lastExerciseRecord == null) {
            return;
        }
        if (lastExerciseRecord.getType() == 0) {
            Fonte fonte = (Fonte) lastExerciseRecord;
            this.serieEdit.setText(String.valueOf(fonte.getSerie()));
            this.repetitionEdit.setText(String.valueOf(fonte.getRepetition()));
            this.unitSpinner.setSelection(fonte.getUnit());
            DecimalFormat decimalFormat = new DecimalFormat("#.##");
            if (fonte.getUnit() == 1) {
                this.poidsEdit.setText(decimalFormat.format(UnitConverter.KgtoLbs(fonte.getPoids())));
                return;
            } else {
                this.poidsEdit.setText(decimalFormat.format(fonte.getPoids()));
                return;
            }
        }
        if (lastExerciseRecord.getType() == 1) {
            Cardio cardio = (Cardio) lastExerciseRecord;
            this.distanceEdit.setText(String.valueOf(cardio.getDistance()));
            this.durationEdit.setText(DateConverter.durationToHoursMinutesStr(cardio.getDuration()));
        }
    }

    private void updateRecordTable(String str) {
        getMainActivity().setCurrentMachine(str);
        getView().post(new Runnable() { // from class: com.easyfitness.fonte.-$$Lambda$FontesFragment$7RNld87u65Rc8eMHKUZ5lu4XEKE
            @Override // java.lang.Runnable
            public final void run() {
                FontesFragment.this.lambda$updateRecordTable$16$FontesFragment();
            }
        });
    }

    public /* synthetic */ void lambda$updateRecordTable$16$FontesFragment() {
        if (this.mDb.getLastRecord(getProfil()) != null) {
            Cursor top3DatesRecords = this.mDb.getTop3DatesRecords(getProfil());
            if (top3DatesRecords == null || top3DatesRecords.getCount() == 0) {
                this.recordList.setAdapter((ListAdapter) null);
                return;
            }
            if (this.recordList.getAdapter() == null) {
                RecordCursorAdapter recordCursorAdapter = new RecordCursorAdapter(getContext(), top3DatesRecords, 0, this.itemClickDeleteRecord, this.itemClickCopyRecord);
                recordCursorAdapter.setFirstColorOdd(this.lTableColor);
                this.recordList.setAdapter((ListAdapter) recordCursorAdapter);
            } else {
                RecordCursorAdapter recordCursorAdapter2 = (RecordCursorAdapter) this.recordList.getAdapter();
                recordCursorAdapter2.setFirstColorOdd(this.lTableColor);
                Cursor swapCursor = recordCursorAdapter2.swapCursor(top3DatesRecords);
                if (swapCursor != null) {
                    swapCursor.close();
                }
            }
        }
    }

    private void refreshData() {
        if (getView() == null || getProfil() == null) {
            return;
        }
        this.mDb.setProfile(getProfil());
        MachineArrayFullAdapter machineArrayFullAdapter = new MachineArrayFullAdapter(getContext(), this.mDbMachine.getAllMachinesArray());
        this.machineEditAdapter = machineArrayFullAdapter;
        this.machineEdit.setAdapter(machineArrayFullAdapter);
        this.mProfile = getProfil();
        if (this.machineEdit.getText().toString().isEmpty()) {
            IRecord lastRecord = this.mDb.getLastRecord(getProfil());
            if (lastRecord != null) {
                setCurrentMachine(lastRecord.getExercise());
            } else {
                this.machineEdit.setText("");
                this.serieEdit.setText("1");
                this.repetitionEdit.setText("10");
                this.poidsEdit.setText("50");
                this.distanceEdit.setText("1");
                this.durationEdit.setText("10:00");
                setCurrentMachine("");
                changeExerciseTypeUI(0, true);
            }
        } else {
            setCurrentMachine(this.machineEdit.getText().toString());
        }
        this.dateEdit.setText(DateConverter.currentDate());
        updateRecordTable(this.machineEdit.getText().toString());
    }

    private void showExerciseTypeSelector(boolean z) {
        if (z) {
            this.exerciseTypeSelectorLayout.setVisibility(0);
        } else {
            this.exerciseTypeSelectorLayout.setVisibility(8);
        }
    }

    private void changeExerciseTypeUI(int i, boolean z) {
        showExerciseTypeSelector(z);
        if (i == 1) {
            this.cardioSelector.setBackgroundColor(getResources().getColor(R.color.background_odd));
            this.bodybuildingSelector.setBackgroundColor(getResources().getColor(R.color.background));
            this.bodyBuildingLayout.setVisibility(8);
            this.cardioLayout.setVisibility(0);
            this.restTimeLayout.setVisibility(8);
            this.minMaxLayout.setVisibility(8);
            this.selectedType = 1;
            return;
        }
        this.cardioSelector.setBackgroundColor(getResources().getColor(R.color.background));
        this.bodybuildingSelector.setBackgroundColor(getResources().getColor(R.color.background_odd));
        this.bodyBuildingLayout.setVisibility(0);
        this.restTimeLayout.setVisibility(0);
        this.cardioLayout.setVisibility(8);
        this.selectedType = 0;
    }

    public void saveSharedParams() {
        SharedPreferences.Editor edit = getActivity().getPreferences(0).edit();
        edit.putString("restTime", this.restTimeEdit.getText().toString());
        edit.putBoolean("restCheck", this.restTimeCheck.isChecked());
        edit.putBoolean("showDetails", this.detailsLayout.isShown());
        edit.apply();
    }

    public void restoreSharedParams() {
        SharedPreferences preferences = getActivity().getPreferences(0);
        this.restTimeEdit.setText(preferences.getString("restTime", ""));
        this.restTimeCheck.setChecked(preferences.getBoolean("restCheck", true));
        if (preferences.getBoolean("showDetails", false)) {
            this.detailsLayout.setVisibility(0);
        } else {
            this.detailsLayout.setVisibility(8);
        }
        this.detailsExpandArrow.setImageResource(preferences.getBoolean("showDetails", false) ? R.drawable.baseline_keyboard_arrow_up_black_36 : R.drawable.baseline_keyboard_arrow_down_black_36);
    }

    @Override // androidx.fragment.app.Fragment
    public void onHiddenChanged(boolean z) {
        if (z) {
            return;
        }
        refreshData();
    }

    public void hideKeyboard(View view) {
        ((InputMethodManager) getActivity().getSystemService("input_method")).hideSoftInputFromWindow(view.getWindowToken(), 0);
    }
}
