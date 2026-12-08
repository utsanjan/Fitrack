package com.easyfitness.bodymeasures;

import androidx.appcompat.app.AlertDialog;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import android.app.DatePickerDialog;
import android.content.DialogInterface;
import android.database.Cursor;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.ListAdapter;
import android.widget.Toast;
import androidx.appcompat.widget.Toolbar;
import androidx.cardview.widget.CardView;
import androidx.fragment.app.Fragment;
import com.easyfitness.BtnClickListener;
import com.easyfitness.DAO.Profile;
import com.easyfitness.DAO.bodymeasures.BodyMeasure;
import com.easyfitness.DAO.bodymeasures.BodyPart;
import com.easyfitness.DAO.bodymeasures.DAOBodyMeasure;
import com.easyfitness.MainActivity;
import com.easyfitness.R;
import com.easyfitness.graph.Graph;
import com.easyfitness.utils.DateConverter;
import com.easyfitness.utils.ExpandedListView;
import com.easyfitness.utils.Keyboard;
import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.data.Entry;
import com.easyfitness.utils.AppToast;
import java.util.ArrayList;
import java.util.List;

/* loaded from: classes.dex */
public class BodyPartDetailsFragment extends Fragment {
    private int mBodyPartID;
    private String name;
    Button addButton = null;
    EditText measureEdit = null;
    EditText dateEdit = null;
    ExpandedListView measureList = null;
    Toolbar bodyToolbar = null;
    private LineChart mChart = null;
    private Graph mGraph = null;
    private DAOBodyMeasure mBodyMeasureDb = null;
    private DatePickerDialog.OnDateSetListener dateSet = new DatePickerDialog.OnDateSetListener() { // from class: com.easyfitness.bodymeasures.-$$Lambda$BodyPartDetailsFragment$ZgAcD7-Xlnp3tpEQiAf_V8-APLU
        @Override // android.app.DatePickerDialog.OnDateSetListener
        public final void onDateSet(DatePicker datePicker, int i, int i2, int i3) {
            BodyPartDetailsFragment.this.lambda$new$0$BodyPartDetailsFragment(datePicker, i, i2, i3);
        }
    };
    private View.OnClickListener clickDateEdit = new View.OnClickListener() { // from class: com.easyfitness.bodymeasures.-$$Lambda$BodyPartDetailsFragment$Vk6tZORLsmZtjr87eJQx-sxtCak
        @Override // android.view.View.OnClickListener
        public final void onClick(View view) {
            BodyPartDetailsFragment.this.lambda$new$1$BodyPartDetailsFragment(view);
        }
    };
    private View.OnFocusChangeListener focusDateEdit = new View.OnFocusChangeListener() { // from class: com.easyfitness.bodymeasures.-$$Lambda$BodyPartDetailsFragment$ARfnDpXYMupQDg4DeCxbTr2POcQ
        @Override // android.view.View.OnFocusChangeListener
        public final void onFocusChange(View view, boolean z) {
            BodyPartDetailsFragment.this.lambda$new$2$BodyPartDetailsFragment(view, z);
        }
    };
    private BtnClickListener itemClickDeleteRecord = new BtnClickListener() { // from class: com.easyfitness.bodymeasures.-$$Lambda$BodyPartDetailsFragment$LmrdfJfcXguukixzEdHGC6UnEPs
        @Override // com.easyfitness.BtnClickListener
        public final void onBtnClick(long j) {
            BodyPartDetailsFragment.this.showDeleteDialog(j);
        }
    };
    private View.OnClickListener onClickAddMeasure = new View.OnClickListener() { // from class: com.easyfitness.bodymeasures.BodyPartDetailsFragment.1
        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            // Typed in the unit chosen in Settings; stored in kg / cm.
            float value = com.easyfitness.utils.Units.measureFromInput(getContext(), mBodyPartID, measureEdit.getText().toString());
            if (!Float.isNaN(value)) {
                BodyPartDetailsFragment.this.mBodyMeasureDb.addBodyMeasure(DateConverter.editToDate(BodyPartDetailsFragment.this.dateEdit.getText().toString()), BodyPartDetailsFragment.this.mBodyPartID, value, BodyPartDetailsFragment.this.getProfile().getId());
                BodyPartDetailsFragment.this.refreshData();
                BodyPartDetailsFragment.this.measureEdit.setText("");
                Keyboard.hide(BodyPartDetailsFragment.this.getContext(), view);
                return;
            }
            AppToast.errorToast(BodyPartDetailsFragment.this.getActivity(), BodyPartDetailsFragment.this.getString(R.string.enter_measure), 80, AppToast.LENGTH_SHORT);
        }
    };
    private AdapterView.OnItemLongClickListener itemlongclickDeleteRecord = new AdapterView.OnItemLongClickListener() { // from class: com.easyfitness.bodymeasures.-$$Lambda$BodyPartDetailsFragment$pflPUAOGoF1VhlpLM89DnKmaSOY
        @Override // android.widget.AdapterView.OnItemLongClickListener
        public final boolean onItemLongClick(AdapterView adapterView, View view, int i, long j) {
            return BodyPartDetailsFragment.this.lambda$new$4$BodyPartDetailsFragment(adapterView, view, i, j);
        }
    };

    public Fragment getFragment() {
        return this;
    }

    public /* synthetic */ void lambda$new$0$BodyPartDetailsFragment(DatePicker datePicker, int i, int i2, int i3) {
        this.dateEdit.setText(DateConverter.dateToString(i, i2 + 1, i3));
    }

    public /* synthetic */ void lambda$new$1$BodyPartDetailsFragment(View view) {
        showDatePickerFragment();
    }

    public /* synthetic */ void lambda$new$2$BodyPartDetailsFragment(View view, boolean z) {
        if (z) {
            showDatePickerFragment();
        }
    }

    public /* synthetic */ boolean lambda$new$4$BodyPartDetailsFragment(AdapterView adapterView, View view, int i, final long j) {
        String[] strArr = {getActivity().getResources().getString(R.string.DeleteLabel)};
        AlertDialog.Builder builder = new MaterialAlertDialogBuilder(getActivity());
        builder.setTitle("").setItems(strArr, new DialogInterface.OnClickListener() { // from class: com.easyfitness.bodymeasures.-$$Lambda$BodyPartDetailsFragment$FyOI5L5yswjuxBQarT8QYUYb654
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i2) {
                BodyPartDetailsFragment.this.lambda$null$3$BodyPartDetailsFragment(j, dialogInterface, i2);
            }
        });
        builder.show();
        return true;
    }

    public /* synthetic */ void lambda$null$3$BodyPartDetailsFragment(long j, DialogInterface dialogInterface, int i) {
        if (i != 0) {
            return;
        }
        this.mBodyMeasureDb.deleteMeasure(j);
        refreshData();
        AppToast.show(getActivity(), R.string.removedid, AppToast.LENGTH_SHORT);
    }

    public static BodyPartDetailsFragment newInstance(int i, boolean z) {
        BodyPartDetailsFragment bodyPartDetailsFragment = new BodyPartDetailsFragment();
        Bundle bundle = new Bundle();
        bundle.putInt("bodyPartID", i);
        bundle.putBoolean("showInput", z);
        bodyPartDetailsFragment.setArguments(bundle);
        return bodyPartDetailsFragment;
    }

    private void showDatePickerFragment() {
        com.easyfitness.utils.M3Pickers.showDate(getActivity(), this.dateSet);
    }

    @Override // androidx.fragment.app.Fragment
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        View inflate = layoutInflater.inflate(R.layout.bodytracking_details_fragment, viewGroup, false);
        this.addButton = (Button) inflate.findViewById(R.id.buttonAddWeight);
        this.measureEdit = (EditText) inflate.findViewById(R.id.editWeight);
        this.dateEdit = (EditText) inflate.findViewById(R.id.profilEditDate);
        this.measureList = (ExpandedListView) inflate.findViewById(R.id.listWeightProfil);
        this.bodyToolbar = (Toolbar) inflate.findViewById(R.id.bodyTrackingDetailsToolbar);
        CardView cardView = (CardView) inflate.findViewById(R.id.addMeasureCardView);
        int i = getArguments().getInt("bodyPartID", 0);
        this.mBodyPartID = i;
        BodyPart bodyPart = new BodyPart(i);
        if (!getArguments().getBoolean("showInput", true)) {
            cardView.setVisibility(8);
        }
        // The box is narrow: keep the hint short and show the unit (cm/in, kg/lb or %) as a suffix while typing.
        ((com.google.android.material.textfield.TextInputLayout) inflate.findViewById(R.id.measureInputLayout)).setSuffixText(
                com.easyfitness.utils.Units.measureUnit(inflate.getContext(), i));
        this.addButton.setOnClickListener(this.onClickAddMeasure);
        this.dateEdit.setOnClickListener(this.clickDateEdit);
        this.dateEdit.setOnFocusChangeListener(this.focusDateEdit);
        this.measureList.setOnItemLongClickListener(this.itemlongclickDeleteRecord);
        com.easyfitness.utils.EmptyState.attach(this.measureList, inflate.findViewById(R.id.measureEmpty), R.drawable.ic_sym_straighten,
                getString(R.string.empty_measures_title), getString(R.string.empty_measures_hint));
        LineChart lineChart = (LineChart) inflate.findViewById(R.id.weightChart);
        this.mChart = lineChart;
        lineChart.setDescription(null);
        this.mGraph = new Graph(getContext(), this.mChart, "");
        this.mBodyMeasureDb = new DAOBodyMeasure(inflate.getContext());
        this.dateEdit.setText(DateConverter.currentDate());
        ((MainActivity) getActivity()).getActivityToolbar().setVisibility(8);
        this.bodyToolbar.setTitle(getContext().getString(bodyPart.getResourceNameID()));
        this.bodyToolbar.setNavigationIcon(R.drawable.ic_m3_arrow_back);
        this.bodyToolbar.setNavigationContentDescription(R.string.navigate_back);
        com.easyfitness.utils.EdgeToEdgeUtil.padAppBarForStatusBar(this.bodyToolbar);
        this.bodyToolbar.setNavigationOnClickListener(new View.OnClickListener() { // from class: com.easyfitness.bodymeasures.-$$Lambda$BodyPartDetailsFragment$4SyifOOdXbf_jLwZtbO_pzQlZWw
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                BodyPartDetailsFragment.this.lambda$onCreateView$5$BodyPartDetailsFragment(view);
            }
        });
        return inflate;
    }

    public /* synthetic */ void lambda$onCreateView$5$BodyPartDetailsFragment(View view) {
        getActivity().getOnBackPressedDispatcher().onBackPressed();
    }

    @Override // androidx.fragment.app.Fragment
    public void onStart() {
        super.onStart();
        refreshData();
    }

    private void DrawGraph(List<BodyMeasure> list) {
        if (list.size() < 1) {
            this.mChart.clear();
            return;
        }
        ArrayList<Entry> arrayList = new ArrayList<>();
        float f = -1.0f;
        for (int size = list.size() - 1; size >= 0; size--) {
            arrayList.add(new Entry((float) DateConverter.nbDays(list.get(size).getDate().getTime()),
                    com.easyfitness.utils.Units.storedToShown(com.easyfitness.utils.Units.kindOf(mBodyPartID), list.get(size).getBodyMeasure(),
                            com.easyfitness.utils.Units.pounds(getContext()), com.easyfitness.utils.Units.inches(getContext()))));
            if (f == -1.0f) {
                f = list.get(size).getBodyMeasure();
            } else if (list.get(size).getBodyMeasure() < f) {
                f = list.get(size).getBodyMeasure();
            }
        }
        this.mGraph.draw(arrayList);
    }

    private void FillRecordTable(List<BodyMeasure> list) {
        if (list.isEmpty()) {
            this.measureList.setAdapter((ListAdapter) null);
            return;
        }
        if (this.measureList.getAdapter() == null) {
            this.measureList.setAdapter((ListAdapter) new BodyMeasureCursorAdapter(getView().getContext(), this.mBodyMeasureDb.getCursor(), 0, this.itemClickDeleteRecord));
        } else {
            Cursor swapCursor = ((BodyMeasureCursorAdapter) this.measureList.getAdapter()).swapCursor(this.mBodyMeasureDb.getCursor());
            if (swapCursor != null) {
                swapCursor.close();
            }
        }
    }

    public String getName() {
        return getArguments().getString("name");
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void refreshData() {
        if (getView() == null || getProfile() == null) {
            return;
        }
        List<BodyMeasure> bodyPartMeasuresList = this.mBodyMeasureDb.getBodyPartMeasuresList(this.mBodyPartID, getProfile());
        DrawGraph(bodyPartMeasuresList);
        FillRecordTable(bodyPartMeasuresList);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showDeleteDialog(final long j) {
        DialogInterface.OnClickListener onClickListener = new DialogInterface.OnClickListener() { // from class: com.easyfitness.bodymeasures.-$$Lambda$BodyPartDetailsFragment$Rvbs47HWuB4KaxEVMgjXMvERlMU
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                BodyPartDetailsFragment.this.lambda$showDeleteDialog$6$BodyPartDetailsFragment(j, dialogInterface, i);
            }
        };
        new MaterialAlertDialogBuilder(getContext()).setMessage(getResources().getText(R.string.DeleteRecordDialog)).setPositiveButton(getResources().getText(R.string.global_yes), onClickListener).setNegativeButton(getResources().getText(R.string.global_no), onClickListener).show();
    }

    public /* synthetic */ void lambda$showDeleteDialog$6$BodyPartDetailsFragment(long j, DialogInterface dialogInterface, int i) {
        if (i != -1) {
            return;
        }
        this.mBodyMeasureDb.deleteMeasure(j);
        refreshData();
        AppToast.show(getActivity(), R.string.removedid, AppToast.LENGTH_SHORT);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public Profile getProfile() {
        return ((MainActivity) getActivity()).getCurrentProfil();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        // This screen hides the main toolbar while shown; restore it when leaving.
        if (getActivity() instanceof com.easyfitness.MainActivity) {
            ((com.easyfitness.MainActivity) getActivity()).getActivityToolbar().setVisibility(android.view.View.VISIBLE);
        }
    }
}
