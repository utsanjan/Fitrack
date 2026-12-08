package com.easyfitness.fonte;

import android.database.Cursor;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.SpinnerAdapter;
import android.widget.TextView;
import androidx.fragment.app.Fragment;
import com.easyfitness.utils.AppDialog;
import com.easyfitness.BtnClickListener;
import com.easyfitness.DAO.DAOMachine;
import com.easyfitness.DAO.DAORecord;
import com.easyfitness.DAO.DAOUtils;
import com.easyfitness.DAO.Machine;
import com.easyfitness.DAO.Profile;
import com.easyfitness.MainActivity;
import com.easyfitness.R;
import com.easyfitness.utils.AppToast;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.TimeZone;

/* loaded from: classes.dex */
public class FonteHistoryFragment extends Fragment {
    Spinner dateList = null;
    Spinner exerciseList = null;
    Button paramButton = null;
    ListView filterList = null;
    TextView tSerie = null;
    TextView tReps = null;
    TextView tWeight = null;
    MainActivity mActivity = null;
    List<String> mExerciseArray = null;
    List<String> mDateArray = null;
    ArrayAdapter<String> mAdapterMachine = null;
    ArrayAdapter<String> mAdapterDate = null;
    long machineIdArg = -1;
    long machineProfilIdArg = -1;
    Machine selectedMachine = null;
    private DAORecord mDb = null;
    private BtnClickListener itemClickDeleteRecord = new BtnClickListener() { // from class: com.easyfitness.fonte.-$$Lambda$FonteHistoryFragment$nyP8qAzlOljfI27w51Q39hH7fIc
        @Override // com.easyfitness.BtnClickListener
        public final void onBtnClick(long j) {
            FonteHistoryFragment.this.showDeleteDialog(j);
        }
    };
    private AdapterView.OnItemLongClickListener itemlongclickDeleteRecord = new AdapterView.OnItemLongClickListener() { // from class: com.easyfitness.fonte.-$$Lambda$FonteHistoryFragment$bvSSCxVxUr4CMnvRnwfoRyNNkVA
        @Override // android.widget.AdapterView.OnItemLongClickListener
        public final boolean onItemLongClick(AdapterView adapterView, View view, int i, long j) {
            return FonteHistoryFragment.this.lambda$new$0$FonteHistoryFragment(adapterView, view, i, j);
        }
    };
    private AdapterView.OnItemSelectedListener onItemSelectedList = new AdapterView.OnItemSelectedListener() { // from class: com.easyfitness.fonte.FonteHistoryFragment.1
        @Override // android.widget.AdapterView.OnItemSelectedListener
        public void onNothingSelected(AdapterView<?> adapterView) {
        }

        @Override // android.widget.AdapterView.OnItemSelectedListener
        public void onItemSelected(AdapterView<?> adapterView, View view, int i, long j) {
            if (adapterView.getId() == R.id.filterMachine) {
                DAOMachine dAOMachine = new DAOMachine(FonteHistoryFragment.this.getContext());
                if (!FonteHistoryFragment.this.exerciseList.getSelectedItem().toString().equals(FonteHistoryFragment.this.getView().getResources().getText(R.string.all).toString())) {
                    FonteHistoryFragment fonteHistoryFragment = FonteHistoryFragment.this;
                    fonteHistoryFragment.selectedMachine = dAOMachine.getMachine(fonteHistoryFragment.exerciseList.getSelectedItem().toString());
                } else {
                    FonteHistoryFragment.this.selectedMachine = null;
                }
                FonteHistoryFragment fonteHistoryFragment2 = FonteHistoryFragment.this;
                fonteHistoryFragment2.refreshDates(fonteHistoryFragment2.selectedMachine);
                if (FonteHistoryFragment.this.dateList.getCount() > 1) {
                    FonteHistoryFragment.this.dateList.setSelection(1);
                } else {
                    FonteHistoryFragment.this.dateList.setSelection(0);
                }
            }
            if (FonteHistoryFragment.this.dateList.getCount() < 1 || FonteHistoryFragment.this.exerciseList.getCount() < 1) {
                return;
            }
            FonteHistoryFragment fonteHistoryFragment3 = FonteHistoryFragment.this;
            fonteHistoryFragment3.FillRecordTable(fonteHistoryFragment3.exerciseList.getSelectedItem().toString(), FonteHistoryFragment.this.dateList.getSelectedItem().toString());
        }
    };

    public /* synthetic */ boolean lambda$new$0$FonteHistoryFragment(AdapterView adapterView, View view, int i, long j) {
        this.mDb.deleteRecord(j);
        FillRecordTable(this.exerciseList.getSelectedItem().toString(), this.dateList.getSelectedItem().toString());
        AppToast.infoToast(getActivity(), getResources().getText(R.string.removedid).toString(), 80, AppToast.LENGTH_SHORT);
        return true;
    }

    public static FonteHistoryFragment newInstance(long j, long j2) {
        FonteHistoryFragment fonteHistoryFragment = new FonteHistoryFragment();
        Bundle bundle = new Bundle();
        bundle.putLong("machineID", j);
        bundle.putLong("machineProfile", j2);
        fonteHistoryFragment.setArguments(bundle);
        return fonteHistoryFragment;
    }

    @Override // androidx.fragment.app.Fragment
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        View inflate = layoutInflater.inflate(R.layout.tab_history, viewGroup, false);
        Bundle arguments = getArguments();
        this.machineIdArg = arguments.getLong("machineID");
        this.machineProfilIdArg = arguments.getLong("machineProfile");
        this.dateList = (Spinner) inflate.findViewById(R.id.filterDate);
        this.exerciseList = (Spinner) inflate.findViewById(R.id.filterMachine);
        this.filterList = (ListView) inflate.findViewById(R.id.listFilterRecord);
        com.easyfitness.utils.EmptyState.attach(this.filterList, inflate.findViewById(R.id.historyEmpty), R.drawable.ic_sym_history,
                getString(R.string.empty_history_title), getString(R.string.empty_history_hint));
        this.tSerie = (TextView) inflate.findViewById(R.id.SERIE_CELL);
        this.tReps = (TextView) inflate.findViewById(R.id.REPETITION_CELL);
        this.tWeight = (TextView) inflate.findViewById(R.id.POIDS_CELL);
        this.mDb = new DAORecord(inflate.getContext());
        ArrayList arrayList = new ArrayList();
        this.mExerciseArray = arrayList;
        arrayList.add(getContext().getResources().getText(R.string.all).toString());
        ArrayAdapter<String> arrayAdapter = new ArrayAdapter<>(getContext(), android.R.layout.simple_spinner_item, this.mExerciseArray);
        this.mAdapterMachine = arrayAdapter;
        arrayAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        this.exerciseList.setAdapter((SpinnerAdapter) this.mAdapterMachine);
        this.mDb.closeCursor();
        if (this.machineIdArg != -1) {
            inflate.findViewById(R.id.tableRowFilterMachine).setVisibility(8);
            Machine machine = new DAOMachine(getContext()).getMachine(this.machineIdArg);
            this.selectedMachine = machine;
            this.mExerciseArray.add(machine.getName());
            this.mAdapterMachine.notifyDataSetChanged();
            this.exerciseList.setSelection(this.mAdapterMachine.getPosition(this.selectedMachine.getName()));
        } else {
            this.exerciseList.setOnItemSelectedListener(this.onItemSelectedList);
        }
        ArrayList arrayList2 = new ArrayList();
        this.mDateArray = arrayList2;
        arrayList2.add(getContext().getResources().getText(R.string.all).toString());
        ArrayAdapter<String> arrayAdapter2 = new ArrayAdapter<>(getContext(), android.R.layout.simple_spinner_item, this.mDateArray);
        this.mAdapterDate = arrayAdapter2;
        arrayAdapter2.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        this.dateList.setAdapter((SpinnerAdapter) this.mAdapterDate);
        this.filterList.setOnItemLongClickListener(this.itemlongclickDeleteRecord);
        this.dateList.setOnItemSelectedListener(this.onItemSelectedList);
        return inflate;
    }

    @Override // androidx.fragment.app.Fragment
    public void onStart() {
        super.onStart();
        this.mActivity = (MainActivity) getActivity();
        refreshData();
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

    /* JADX INFO: Access modifiers changed from: private */
    public void FillRecordTable(String str, String str2) {
        Date date;
        if (!str2.equals(getContext().getResources().getText(R.string.all).toString())) {
            try {
                DateFormat dateFormat = com.easyfitness.utils.DateConverter.displayDateFormat();
                dateFormat.setTimeZone(TimeZone.getTimeZone("GMT"));
                date = dateFormat.parse(str2);
            } catch (ParseException e) {
                e.printStackTrace();
                date = new Date();
            }
            SimpleDateFormat simpleDateFormat = new SimpleDateFormat(DAOUtils.DATE_FORMAT);
            simpleDateFormat.setTimeZone(TimeZone.getTimeZone("GMT"));
            str2 = simpleDateFormat.format(date);
        }
        Cursor filteredRecords = this.mDb.getFilteredRecords(getProfil(), str, str2);
        if (filteredRecords == null || filteredRecords.getCount() == 0) {
            this.filterList.setAdapter((ListAdapter) null);
            return;
        }
        if (this.filterList.getAdapter() == null) {
            this.filterList.setAdapter((ListAdapter) new RecordCursorAdapter(getView().getContext(), filteredRecords, 0, this.itemClickDeleteRecord, null));
        } else {
            Cursor swapCursor = ((RecordCursorAdapter) this.filterList.getAdapter()).swapCursor(filteredRecords);
            if (swapCursor != null) {
                swapCursor.close();
            }
        }
    }

    private void refreshData() {
        if (getView() == null || getProfil() == null) {
            return;
        }
        if (this.machineIdArg == -1) {
            this.mExerciseArray.clear();
            this.mExerciseArray.add(getContext().getResources().getText(R.string.all).toString());
            this.mExerciseArray.addAll(this.mDb.getAllMachinesStrList(getProfil()));
            this.mAdapterMachine.notifyDataSetChanged();
            this.mDb.closeCursor();
            this.exerciseList.setSelection(0);
        }
        refreshDates(this.selectedMachine);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void refreshDates(Machine machine) {
        if (getView() == null || getProfil() == null) {
            return;
        }
        this.mDateArray.clear();
        this.mDateArray.add(getView().getResources().getText(R.string.all).toString());
        this.mDateArray.addAll(this.mDb.getAllDatesList(getProfil(), machine));
        if (this.mDateArray.size() > 1) {
            this.dateList.setSelection(1);
        }
        this.mAdapterDate.notifyDataSetChanged();
        this.mDb.closeCursor();
    }

    private Profile getProfil() {
        return this.mActivity.getCurrentProfil();
    }

    private String getFontesMachine() {
        return getMainActivity().getCurrentMachine();
    }

    @Override // androidx.fragment.app.Fragment
    public void onHiddenChanged(boolean z) {
        if (z) {
            return;
        }
        refreshData();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showDeleteDialog(final long j) {
        new AppDialog(getContext(), 3).setTitleText(getString(R.string.DeleteRecordDialog)).setContentText(getResources().getText(R.string.areyousure).toString()).setCancelText(getResources().getText(R.string.global_no).toString()).setConfirmText(getResources().getText(R.string.global_yes).toString()).showCancelButton(true).setConfirmClickListener(new AppDialog.OnSweetClickListener() { // from class: com.easyfitness.fonte.-$$Lambda$FonteHistoryFragment$K9oidIb_qDJDhVptJbZ5UGIt8NQ
            @Override // com.easyfitness.utils.AppDialog.OnSweetClickListener
            public final void onClick(AppDialog sweetAlertDialog) {
                FonteHistoryFragment.this.lambda$showDeleteDialog$1$FonteHistoryFragment(j, sweetAlertDialog);
            }
        }).show();
    }

    public /* synthetic */ void lambda$showDeleteDialog$1$FonteHistoryFragment(long j, AppDialog sweetAlertDialog) {
        this.mDb.deleteRecord(j);
        FillRecordTable(this.exerciseList.getSelectedItem().toString(), this.dateList.getSelectedItem().toString());
        AppToast.infoToast(getActivity(), getResources().getText(R.string.removedid).toString(), 80, AppToast.LENGTH_LONG);
        sweetAlertDialog.dismissWithAnimation();
    }
}
