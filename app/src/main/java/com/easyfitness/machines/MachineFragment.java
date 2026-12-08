package com.easyfitness.machines;

import android.database.Cursor;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FilterQueryProvider;
import android.widget.ImageButton;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;
import com.easyfitness.utils.AppDialog;
import com.easyfitness.DAO.DAOFonte;
import com.easyfitness.DAO.DAOMachine;
import com.easyfitness.DAO.Profile;
import com.easyfitness.MainActivity;
import com.easyfitness.R;

/* loaded from: classes.dex */
public class MachineFragment extends Fragment {
    private int id;
    MachineCursorAdapter mTableAdapter;
    private String name;
    final int addId = 555;
    Spinner typeList = null;
    Spinner musclesList = null;
    EditText description = null;
    ImageButton renameMachineButton = null;
    ListView machineList = null;
    Button addButton = null;
    AutoCompleteTextView searchField = null;
    private DAOFonte mDbFonte = null;
    private DAOMachine mDbMachine = null;
    public TextWatcher onTextChangeListener = new TextWatcher() { // from class: com.easyfitness.machines.MachineFragment.1
        @Override // android.text.TextWatcher
        public void afterTextChanged(Editable editable) {
        }

        @Override // android.text.TextWatcher
        public void beforeTextChanged(CharSequence charSequence, int i, int i2, int i3) {
        }

        @Override // android.text.TextWatcher
        public void onTextChanged(CharSequence charSequence, int i, int i2, int i3) {
            MachineFragment.this.updateEmptyText(charSequence);
            if (charSequence.length() == 0) {
                MachineFragment.this.refreshData();
            } else if (MachineFragment.this.mTableAdapter != null) { // null while there are no exercises at all
                MachineFragment.this.mTableAdapter.getFilter().filter(charSequence);
                MachineFragment.this.mTableAdapter.notifyDataSetChanged();
            }
        }
    };
    private AdapterView.OnItemClickListener onClickListItem = new AdapterView.OnItemClickListener() { // from class: com.easyfitness.machines.-$$Lambda$MachineFragment$JUxuD25IDEZf-0GiKNT2DRJOSqE
        @Override // android.widget.AdapterView.OnItemClickListener
        public final void onItemClick(AdapterView adapterView, View view, int i, long j) {
            MachineFragment.this.lambda$new$0$MachineFragment(adapterView, view, i, j);
        }
    };
    private View.OnClickListener clickAddButton = new View.OnClickListener() { // from class: com.easyfitness.machines.-$$Lambda$MachineFragment$SUL1H2fdLsec12hvSLs_qPaj7aE
        @Override // android.view.View.OnClickListener
        public final void onClick(View view) {
            MachineFragment.this.lambda$new$3$MachineFragment(view);
        }
    };
    private AdapterView.OnItemSelectedListener onItemSelectedList = new AdapterView.OnItemSelectedListener() { // from class: com.easyfitness.machines.MachineFragment.2
        @Override // android.widget.AdapterView.OnItemSelectedListener
        public void onItemSelected(AdapterView<?> adapterView, View view, int i, long j) {
        }

        @Override // android.widget.AdapterView.OnItemSelectedListener
        public void onNothingSelected(AdapterView<?> adapterView) {
        }
    };

    public MachineFragment getThis() {
        return this;
    }

    public /* synthetic */ void lambda$new$0$MachineFragment(AdapterView adapterView, View view, int i, long j) {
        ExerciseDetailsPager newInstance = ExerciseDetailsPager.newInstance(Long.valueOf(((TextView) view.findViewById(R.id.LIST_MACHINE_ID)).getText().toString()).longValue(), ((MainActivity) getActivity()).getCurrentProfil().getId());
        FragmentTransaction beginTransaction = getActivity().getSupportFragmentManager().beginTransaction();
        beginTransaction.replace(R.id.fragment_container, newInstance, MainActivity.MACHINESDETAILS);
        beginTransaction.addToBackStack(null);
        beginTransaction.commit();
    }

    public /* synthetic */ void lambda$new$3$MachineFragment(View view) {
        AppDialog cancelClickListener = new AppDialog(getContext(), 0).setTitleText(getString(R.string.what_type_of_exercise)).setCancelText(getResources().getText(R.string.CardioLabel).toString()).setConfirmText(getResources().getText(R.string.FonteLabel).toString()).showCancelButton(true).setConfirmClickListener(new AppDialog.OnSweetClickListener() { // from class: com.easyfitness.machines.-$$Lambda$MachineFragment$oK7fnl8yMZPZOSxSQXOyhhikJSM
            @Override // com.easyfitness.utils.AppDialog.OnSweetClickListener
            public final void onClick(AppDialog sweetAlertDialog) {
                MachineFragment.this.lambda$null$1$MachineFragment(sweetAlertDialog);
            }
        }).setCancelClickListener(new AppDialog.OnSweetClickListener() { // from class: com.easyfitness.machines.-$$Lambda$MachineFragment$b--xQuPNvV_EGWKmaocea6YGGS4
            @Override // com.easyfitness.utils.AppDialog.OnSweetClickListener
            public final void onClick(AppDialog sweetAlertDialog) {
                MachineFragment.this.lambda$null$2$MachineFragment(sweetAlertDialog);
            }
        });
        cancelClickListener.show();
    }

    public /* synthetic */ void lambda$null$1$MachineFragment(AppDialog sweetAlertDialog) {
        long addMachine = new DAOMachine(getContext()).addMachine("", "", 0, "", false);
        sweetAlertDialog.dismissWithAnimation();
        ExerciseDetailsPager newInstance = ExerciseDetailsPager.newInstance(addMachine, ((MainActivity) getActivity()).getCurrentProfil().getId());
        FragmentTransaction beginTransaction = getActivity().getSupportFragmentManager().beginTransaction();
        beginTransaction.replace(R.id.fragment_container, newInstance, MainActivity.MACHINESDETAILS);
        beginTransaction.addToBackStack(null);
        beginTransaction.commit();
    }

    public /* synthetic */ void lambda$null$2$MachineFragment(AppDialog sweetAlertDialog) {
        long addMachine = new DAOMachine(getContext()).addMachine("", "", 1, "", false);
        sweetAlertDialog.dismissWithAnimation();
        ExerciseDetailsPager newInstance = ExerciseDetailsPager.newInstance(addMachine, ((MainActivity) getActivity()).getCurrentProfil().getId());
        FragmentTransaction beginTransaction = getActivity().getSupportFragmentManager().beginTransaction();
        beginTransaction.replace(R.id.fragment_container, newInstance, MainActivity.MACHINESDETAILS);
        beginTransaction.addToBackStack(null);
        beginTransaction.commit();
    }

    public static MachineFragment newInstance(String str, int i) {
        MachineFragment machineFragment = new MachineFragment();
        Bundle bundle = new Bundle();
        bundle.putString("name", str);
        bundle.putInt("id", i);
        machineFragment.setArguments(bundle);
        return machineFragment;
    }

    private static String[] prepend(String[] strArr, String str) {
        String[] strArr2 = new String[strArr.length + 1];
        strArr2[0] = str;
        System.arraycopy(strArr, 0, strArr2, 1, strArr.length);
        return strArr2;
    }

    @Override // androidx.fragment.app.Fragment
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        setHasOptionsMenu(true);
        View inflate = layoutInflater.inflate(R.layout.tab_machine, viewGroup, false);
        Button button = (Button) inflate.findViewById(R.id.addExercise);
        this.addButton = button;
        button.setOnClickListener(this.clickAddButton);
        AutoCompleteTextView autoCompleteTextView = (AutoCompleteTextView) inflate.findViewById(R.id.searchField);
        this.searchField = autoCompleteTextView;
        autoCompleteTextView.addTextChangedListener(this.onTextChangeListener);
        ListView listView = (ListView) inflate.findViewById(R.id.listMachine);
        this.machineList = listView;
        listView.setOnItemClickListener(this.onClickListItem);
        this.emptyView = inflate.findViewById(R.id.machineEmpty);
        com.easyfitness.utils.EmptyState.attach(listView, this.emptyView, R.drawable.ic_sym_exercise,
                getString(R.string.empty_exercises_title), getString(R.string.empty_exercises_hint));
        this.mDbFonte = new DAOFonte(inflate.getContext());
        this.mDbMachine = new DAOMachine(inflate.getContext());
        return inflate;
    }

    @Override // androidx.fragment.app.Fragment
    public boolean onOptionsItemSelected(MenuItem menuItem) {
        if (menuItem.getItemId() == 555) {
            this.clickAddButton.onClick(getView());
        }
        return super.onOptionsItemSelected(menuItem);
    }

    @Override // androidx.fragment.app.Fragment
    public void onStart() {
        super.onStart();
        this.mDbMachine.deleteAllEmptyExercises();
        refreshData();
        this.searchField.setText("");
        this.machineList.setOnItemSelectedListener(this.onItemSelectedList);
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

    private View emptyView;

    /** "No exercises yet" normally; "No matches" while the search box has text. */
    private void updateEmptyText(CharSequence query) {
        if (this.emptyView == null) return;
        if (query == null || query.length() == 0) {
            com.easyfitness.utils.EmptyState.set(this.emptyView, R.drawable.ic_sym_exercise,
                    getString(R.string.empty_exercises_title), getString(R.string.empty_exercises_hint));
        } else {
            com.easyfitness.utils.EmptyState.set(this.emptyView, R.drawable.ic_sym_search_off,
                    getString(R.string.empty_search_title), getString(R.string.empty_search_hint, query.toString().trim()));
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void refreshData() {
        if (getView() == null || getProfil() == null) {
            return;
        }
        Cursor allMachines = this.mDbMachine.getAllMachines();
        if (allMachines == null || allMachines.getCount() == 0) {
            this.machineList.setAdapter((ListAdapter) null);
            return;
        }
        if (this.machineList.getAdapter() == null) {
            MachineCursorAdapter machineCursorAdapter = new MachineCursorAdapter(getView().getContext(), allMachines, 0, this.mDbMachine);
            this.mTableAdapter = machineCursorAdapter;
            this.machineList.setAdapter((ListAdapter) machineCursorAdapter);
        } else {
            MachineCursorAdapter machineCursorAdapter2 = (MachineCursorAdapter) this.machineList.getAdapter();
            this.mTableAdapter = machineCursorAdapter2;
            Cursor swapCursor = machineCursorAdapter2.swapCursor(allMachines);
            if (swapCursor != null) {
                swapCursor.close();
            }
        }
        this.mTableAdapter.setFilterQueryProvider(new FilterQueryProvider() { // from class: com.easyfitness.machines.-$$Lambda$MachineFragment$1fW84u_3W7IOXUoLdMz8qWAvopI
            @Override // android.widget.FilterQueryProvider
            public final Cursor runQuery(CharSequence charSequence) {
                return MachineFragment.this.lambda$refreshData$4$MachineFragment(charSequence);
            }
        });
    }

    public /* synthetic */ Cursor lambda$refreshData$4$MachineFragment(CharSequence charSequence) {
        return this.mDbMachine.getFilteredMachines(charSequence);
    }

    @Override // androidx.fragment.app.Fragment
    public void onHiddenChanged(boolean z) {
        if (z) {
            return;
        }
        refreshData();
    }

    private Profile getProfil() {
        return ((MainActivity) getActivity()).getCurrentProfil();
    }
}
