package com.easyfitness.fonte;

import android.app.Activity;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.SpinnerAdapter;
import androidx.fragment.app.Fragment;
import com.easyfitness.DAO.DAOCardio;
import com.easyfitness.DAO.DAOFonte;
import com.easyfitness.DAO.DAOMachine;
import com.easyfitness.DAO.Machine;
import com.easyfitness.DAO.Profile;
import com.easyfitness.MainActivity;
import com.easyfitness.R;
import com.easyfitness.graph.Graph;
import com.github.mikephil.charting.charts.LineChart;
import android.preference.PreferenceManager;
import com.easyfitness.DateGraphData;
import com.easyfitness.utils.DateConverter;
import com.easyfitness.utils.UnitConverter;
import com.github.mikephil.charting.components.Description;
import com.github.mikephil.charting.data.Entry;
import java.util.ArrayList;
import java.util.List;

/* loaded from: classes.dex */
public class FonteGraphFragment extends Fragment {
    private int id;
    private String name;
    MainActivity mActivity = null;
    ArrayAdapter<String> mAdapterMachine = null;
    List<String> mMachinesArray = null;
    private Spinner functionList = null;
    private Spinner machineList = null;
    private Graph.zoomType currentZoom = Graph.zoomType.ZOOM_ALL;
    private LineChart mChart = null;
    private Graph mGraph = null;
    private DAOFonte mDbFonte = null;
    private DAOCardio mDbCardio = null;
    private DAOMachine mDbMachine = null;
    private View mFragmentView = null;
    private AdapterView.OnItemSelectedListener onItemSelectedList = new AdapterView.OnItemSelectedListener() { // from class: com.easyfitness.fonte.FonteGraphFragment.1
        @Override // android.widget.AdapterView.OnItemSelectedListener
        public void onNothingSelected(AdapterView<?> adapterView) {
        }

        @Override // android.widget.AdapterView.OnItemSelectedListener
        public void onItemSelected(AdapterView<?> adapterView, View view, int i, long j) {
            if (adapterView.getId() == R.id.filterGraphMachine) {
                FonteGraphFragment.this.updateFunctionSpinner();
            }
            FonteGraphFragment.this.drawGraph();
        }
    };
    private View.OnClickListener onZoomClick = new View.OnClickListener() { // from class: com.easyfitness.fonte.-$$Lambda$FonteGraphFragment$ZP4-Nl_fhsFezIe6TGbSkfDS7mg
        @Override // android.view.View.OnClickListener
        public final void onClick(View view) {
            FonteGraphFragment.this.lambda$new$0$FonteGraphFragment(view);
        }
    };

    public /* synthetic */ void lambda$new$0$FonteGraphFragment(View view) {
        int id = view.getId();
        if (id == R.id.allbutton) {
            this.currentZoom = Graph.zoomType.ZOOM_ALL;
        } else {
            int switchId5 = id;
            if (switchId5 == R.id.lastmonthbutton) {
                    this.currentZoom = Graph.zoomType.ZOOM_MONTH;
            } else if (switchId5 == R.id.lastweekbutton) {
                    this.currentZoom = Graph.zoomType.ZOOM_WEEK;
            } else if (switchId5 == R.id.lastyearbutton) {
                    this.currentZoom = Graph.zoomType.ZOOM_YEAR;
            }
        }
        this.mGraph.setZoom(this.currentZoom);
    }

    public static FonteGraphFragment newInstance(String str, int i) {
        FonteGraphFragment fonteGraphFragment = new FonteGraphFragment();
        Bundle bundle = new Bundle();
        bundle.putString("name", str);
        bundle.putInt("id", i);
        fonteGraphFragment.setArguments(bundle);
        return fonteGraphFragment;
    }

    @Override // androidx.fragment.app.Fragment
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        View inflate = layoutInflater.inflate(R.layout.tab_graph, viewGroup, false);
        this.mFragmentView = inflate;
        this.functionList = (Spinner) inflate.findViewById(R.id.filterGraphFunction);
        com.easyfitness.utils.SegmentedButtons.install((com.google.android.material.button.MaterialButtonToggleGroup) inflate.findViewById(R.id.graphPeriodToggle));
        this.machineList = (Spinner) inflate.findViewById(R.id.filterGraphMachine);
        Button button = (Button) inflate.findViewById(R.id.allbutton);
        Button button2 = (Button) inflate.findViewById(R.id.lastyearbutton);
        Button button3 = (Button) inflate.findViewById(R.id.lastmonthbutton);
        Button button4 = (Button) inflate.findViewById(R.id.lastweekbutton);
        this.machineList.setOnItemSelectedListener(this.onItemSelectedList);
        this.functionList.setOnItemSelectedListener(this.onItemSelectedList);
        button.setOnClickListener(this.onZoomClick);
        button2.setOnClickListener(this.onZoomClick);
        button3.setOnClickListener(this.onZoomClick);
        button4.setOnClickListener(this.onZoomClick);
        this.mChart = (LineChart) inflate.findViewById(R.id.graphChart);
        this.mGraph = new Graph(getContext(), this.mChart, getResources().getText(R.string.weightLabel).toString());
        if (this.mDbFonte == null) {
            this.mDbFonte = new DAOFonte(getContext());
        }
        if (this.mDbCardio == null) {
            this.mDbCardio = new DAOCardio(getContext());
        }
        if (this.mDbMachine == null) {
            this.mDbMachine = new DAOMachine(getContext());
        }
        return inflate;
    }

    @Override // androidx.fragment.app.Fragment
    public void onStart() {
        super.onStart();
        if (getProfil() != null) {
            this.mMachinesArray = new ArrayList(0);
            ArrayAdapter<String> arrayAdapter = new ArrayAdapter<>(getContext(), android.R.layout.simple_spinner_item, this.mMachinesArray);
            this.mAdapterMachine = arrayAdapter;
            arrayAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            this.machineList.setAdapter((SpinnerAdapter) this.mAdapterMachine);
            this.mDbFonte.closeCursor();
        }
        if (getUserVisibleHint()) {
            refreshData();
        }
    }

    @Override // androidx.fragment.app.Fragment
    public void onAttach(Activity activity) {
        super.onAttach(activity);
        this.mActivity = (MainActivity) activity;
    }

    @Override // androidx.fragment.app.Fragment
    public void onStop() {
        super.onStop();
    }

    public MainActivity getMainActivity() {
        return this.mActivity;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateFunctionSpinner() {
        if (this.machineList.getSelectedItem() == null) {
            return;
        }
        Machine machine = this.mDbMachine.getMachine(this.machineList.getSelectedItem().toString());
        if (machine == null) {
            return;
        }
        ArrayAdapter arrayAdapter = null;
        if (machine.getType() == 0) {
            arrayAdapter = new ArrayAdapter(getContext(), android.R.layout.simple_spinner_item, this.mActivity.getResources().getStringArray(R.array.graph_functions));
        } else if (machine.getType() == 1) {
            arrayAdapter = new ArrayAdapter(getContext(), android.R.layout.simple_spinner_item, this.mActivity.getResources().getStringArray(R.array.graph_cardio_functions));
        }
        arrayAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        this.functionList.setAdapter((SpinnerAdapter) arrayAdapter);
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* Reconstructed by hand: jadx could not decompile this method. */
    public void drawGraph() {
        if (getProfil() == null) {
            return;
        }
        this.mChart.clear();
        if (this.machineList.getSelectedItem() == null || this.functionList.getSelectedItem() == null) {
            return;
        }
        String machineName = this.machineList.getSelectedItem().toString();
        String function = this.functionList.getSelectedItem().toString();
        Machine machine = new DAOMachine(this.mActivity).getMachine(machineName);
        if (machine == null) {
            return;
        }
        ArrayList<Entry> entries = new ArrayList<>();
        Description description = new Description();
        if (machine.getType() == 0) {
            int functionType;
            if (function.equals(this.mActivity.getResources().getString(R.string.maxRep1))) {
                functionType = 1;
            } else if (function.equals(this.mActivity.getResources().getString(R.string.maxRep5d))) {
                functionType = 2;
            } else {
                functionType = 0; // R.string.sum
            }
            description.setText(machineName + "/" + function + "(" + com.easyfitness.utils.Units.weightUnit(this.mActivity) + ")");
            List<DateGraphData> records = this.mDbFonte.getBodyBuildingFunctionRecords(getProfil(), machineName, functionType);
            if (records.size() <= 0) {
                return;
            }
            int unit;
            try {
                unit = Integer.valueOf(PreferenceManager.getDefaultSharedPreferences(getActivity()).getString("defaultUnit", "0")).intValue();
            } catch (NumberFormatException unused) {
                unit = 0;
            }
            for (int i = 0; i < records.size(); i++) {
                float x = (float) records.get(i).getX();
                float y = (float) records.get(i).getY();
                entries.add(new Entry(x, unit == 1 ? UnitConverter.KgtoLbs(y) : y));
            }
        } else if (machine.getType() == 1) {
            int functionType = 0;
            if (function.equals(this.mActivity.getResources().getString(R.string.sumDistance))) {
                description.setText(machineName + "/" + function + "(" + com.easyfitness.utils.Units.distanceUnit(this.mActivity) + ")");
                functionType = 0;
            } else if (function.equals(this.mActivity.getResources().getString(R.string.sumDuration))) {
                description.setText(machineName + "/" + function + "(min)");
                functionType = 1;
            } else if (function.equals(this.mActivity.getResources().getString(R.string.speed))) {
                description.setText(machineName + "/" + function + "(" + com.easyfitness.utils.Units.distanceUnit(this.mActivity) + "/h)");
                functionType = 2;
            }
            List<DateGraphData> records = this.mDbCardio.getFunctionRecords(getProfil(), machineName, functionType);
            if (records.size() <= 0) {
                return;
            }
            for (int i = 0; i < records.size(); i++) {
                float x = (float) records.get(i).getX();
                if (functionType == 1) {
                    entries.add(new Entry(x, (float) DateConverter.nbMinutes(records.get(i).getY())));
                } else if (functionType == 2) {
                    entries.add(new Entry(x, com.easyfitness.utils.Units.distanceFromKm(this.mActivity, ((float) records.get(i).getY()) * 3600000.0f)));
                } else {
                    entries.add(new Entry(x, com.easyfitness.utils.Units.distanceFromKm(this.mActivity, (float) records.get(i).getY())));
                }
            }
        }
        android.graphics.Typeface appFont = androidx.core.content.res.ResourcesCompat.getFont(this.mActivity, R.font.google_sans_flex);
        if (appFont != null) description.setTypeface(appFont);
        this.mGraph.getLineChart().setDescription(description);
        this.mGraph.draw(entries);
    }

    public String getName() {
        return getArguments().getString("name");
    }

    public int getFragmentId() {
        return getArguments().getInt("id", 0);
    }

    public DAOFonte getDB() {
        return this.mDbFonte;
    }

    private void refreshData() {
        if (this.mFragmentView == null || getProfil() == null) {
            return;
        }
        if (this.mAdapterMachine == null) {
            this.mMachinesArray = this.mDbFonte.getAllMachinesStrList();
            ArrayAdapter<String> arrayAdapter = new ArrayAdapter<>(getContext(), android.R.layout.simple_spinner_item, this.mMachinesArray);
            this.mAdapterMachine = arrayAdapter;
            arrayAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            this.machineList.setAdapter((SpinnerAdapter) this.mAdapterMachine);
        } else {
            List<String> list = this.mMachinesArray;
            if (list == null) {
                this.mMachinesArray = this.mDbFonte.getAllMachinesStrList();
            } else {
                list.clear();
                this.mMachinesArray.addAll(this.mDbFonte.getAllMachinesStrList());
                this.mAdapterMachine.notifyDataSetChanged();
                this.mDbFonte.closeCursor();
            }
        }
        int position = this.mAdapterMachine.getPosition(getFontesMachine());
        if (position != -1) {
            if (this.machineList.getSelectedItemPosition() != position) {
                this.machineList.setSelection(position);
                return;
            } else {
                drawGraph();
                return;
            }
        }
        this.mChart.clear();
    }

    private ArrayAdapter<String> getAdapterMachine() {
        this.mMachinesArray = new ArrayList(0);
        ArrayAdapter<String> arrayAdapter = new ArrayAdapter<>(getContext(), android.R.layout.simple_spinner_item, this.mMachinesArray);
        this.mAdapterMachine = arrayAdapter;
        arrayAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        this.machineList.setAdapter((SpinnerAdapter) this.mAdapterMachine);
        return this.mAdapterMachine;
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

    public void saveSharedParams(String str, String str2) {
        SharedPreferences.Editor edit = this.mActivity.getPreferences(0).edit();
        edit.putString(str, str2);
        edit.apply();
    }

    public String getSharedParams(String str) {
        return this.mActivity.getPreferences(0).getString(str, "");
    }
}
