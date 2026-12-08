package com.easyfitness.utils;

import android.R;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.os.Environment;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/* loaded from: classes.dex */
public class DirectoryChooserDialog {
    private ChosenDirectoryListener m_chosenDirectoryListener;
    private Context m_context;
    private String m_sdcardDirectory;
    private TextView m_titleView;
    private boolean m_isNewFolderEnabled = true;
    private String m_dir = "";
    private List<String> m_subdirs = null;
    private ArrayAdapter<String> m_listAdapter = null;

    public interface ChosenDirectoryListener {
        void onChosenDir(String str);
    }

    public DirectoryChooserDialog(Context context, ChosenDirectoryListener chosenDirectoryListener) {
        this.m_sdcardDirectory = "";
        this.m_chosenDirectoryListener = null;
        this.m_context = context;
        this.m_sdcardDirectory = Environment.getExternalStorageDirectory().getAbsolutePath();
        this.m_chosenDirectoryListener = chosenDirectoryListener;
        try {
            this.m_sdcardDirectory = new File(this.m_sdcardDirectory).getCanonicalPath();
        } catch (IOException unused) {
        }
    }

    public boolean getNewFolderEnabled() {
        return this.m_isNewFolderEnabled;
    }

    public void setNewFolderEnabled(boolean z) {
        this.m_isNewFolderEnabled = z;
    }

    public void chooseDirectory() {
        chooseDirectory(this.m_sdcardDirectory);
    }

    public void chooseDirectory(String str) {
        File file = new File(str);
        if (!file.exists() || !file.isDirectory()) {
            str = this.m_sdcardDirectory;
        }
        try {
            String canonicalPath = new File(str).getCanonicalPath();
            this.m_dir = canonicalPath;
            List<String> directories = getDirectories(canonicalPath);
            this.m_subdirs = directories;
            AlertDialog.Builder createDirectoryChooserDialog = createDirectoryChooserDialog(canonicalPath, directories, new DialogInterface.OnClickListener() { // from class: com.easyfitness.utils.DirectoryChooserDialog.1DirectoryOnClickListener
                @Override // android.content.DialogInterface.OnClickListener
                public void onClick(DialogInterface dialogInterface, int i) {
                    DirectoryChooserDialog.this.m_dir = DirectoryChooserDialog.this.m_dir + "/" + ((AlertDialog) dialogInterface).getListView().getAdapter().getItem(i);
                    DirectoryChooserDialog.this.updateDirectory();
                }
            });
            createDirectoryChooserDialog.setPositiveButton("OK", new DialogInterface.OnClickListener() { // from class: com.easyfitness.utils.-$$Lambda$DirectoryChooserDialog$UbBtDIrFFKkufI0GZryiq7x2fWE
                @Override // android.content.DialogInterface.OnClickListener
                public final void onClick(DialogInterface dialogInterface, int i) {
                    DirectoryChooserDialog.this.lambda$chooseDirectory$0$DirectoryChooserDialog(dialogInterface, i);
                }
            }).setNegativeButton("Cancel", (DialogInterface.OnClickListener) null);
            AlertDialog create = createDirectoryChooserDialog.create();
            create.setOnKeyListener(new DialogInterface.OnKeyListener() { // from class: com.easyfitness.utils.-$$Lambda$DirectoryChooserDialog$3QdKnTGE-uVrRH8BYj9kdYmq8Ik
                @Override // android.content.DialogInterface.OnKeyListener
                public final boolean onKey(DialogInterface dialogInterface, int i, KeyEvent keyEvent) {
                    return DirectoryChooserDialog.this.lambda$chooseDirectory$1$DirectoryChooserDialog(dialogInterface, i, keyEvent);
                }
            });
            create.show();
        } catch (IOException unused) {
        }
    }

    public /* synthetic */ void lambda$chooseDirectory$0$DirectoryChooserDialog(DialogInterface dialogInterface, int i) {
        ChosenDirectoryListener chosenDirectoryListener = this.m_chosenDirectoryListener;
        if (chosenDirectoryListener != null) {
            chosenDirectoryListener.onChosenDir(this.m_dir);
        }
    }

    public /* synthetic */ boolean lambda$chooseDirectory$1$DirectoryChooserDialog(DialogInterface dialogInterface, int i, KeyEvent keyEvent) {
        if (i != 4 || keyEvent.getAction() != 0 || this.m_dir.equals(this.m_sdcardDirectory)) {
            return false;
        }
        this.m_dir = new File(this.m_dir).getParent();
        updateDirectory();
        return true;
    }

    private boolean createSubDir(String str) {
        File file = new File(str);
        if (file.exists()) {
            return false;
        }
        return file.mkdir();
    }

    private List<String> getDirectories(String str) {
        File file;
        ArrayList arrayList = new ArrayList();
        try {
            file = new File(str);
        } catch (Exception unused) {
            return arrayList;
        }
        if (file.exists() && file.isDirectory()) {
            for (File file2 : file.listFiles()) {
                if (file2.isDirectory()) {
                    arrayList.add(file2.getName());
                }
            }
            Collections.sort(arrayList, $$Lambda$TEfSBt3hRUlBSSARfPEHsJesTtE.INSTANCE);
            return arrayList;
        }
        return arrayList;
    }

    private AlertDialog.Builder createDirectoryChooserDialog(String str, List<String> list, DialogInterface.OnClickListener onClickListener) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this.m_context);
        LinearLayout linearLayout = new LinearLayout(this.m_context);
        linearLayout.setOrientation(1);
        TextView textView = new TextView(this.m_context);
        this.m_titleView = textView;
        textView.setLayoutParams(new ViewGroup.LayoutParams(-1, -2));
        this.m_titleView.setTextAppearance(this.m_context, R.style.TextAppearance_Large);
        this.m_titleView.setTextColor(this.m_context.getResources().getColor(R.color.white));
        this.m_titleView.setGravity(17);
        this.m_titleView.setText(str);
        Button button = new Button(this.m_context);
        button.setLayoutParams(new ViewGroup.LayoutParams(-1, -2));
        button.setText(this.m_context.getString(com.easyfitness.R.string.new_folder));
        button.setOnClickListener(new View.OnClickListener() { // from class: com.easyfitness.utils.-$$Lambda$DirectoryChooserDialog$otVxLLgkWHZnSJId7ty8va_NyMk
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                DirectoryChooserDialog.this.lambda$createDirectoryChooserDialog$3$DirectoryChooserDialog(view);
            }
        });
        if (!this.m_isNewFolderEnabled) {
            button.setVisibility(8);
        }
        linearLayout.addView(this.m_titleView);
        linearLayout.addView(button);
        builder.setCustomTitle(linearLayout);
        ArrayAdapter<String> createListAdapter = createListAdapter(list);
        this.m_listAdapter = createListAdapter;
        builder.setSingleChoiceItems(createListAdapter, -1, onClickListener);
        builder.setCancelable(false);
        return builder;
    }

    public /* synthetic */ void lambda$createDirectoryChooserDialog$3$DirectoryChooserDialog(View view) {
        final EditText editText = new EditText(this.m_context);
        new AlertDialog.Builder(this.m_context).setTitle("New folder name").setView(editText).setPositiveButton(this.m_context.getString(com.easyfitness.R.string.global_ok), new DialogInterface.OnClickListener() { // from class: com.easyfitness.utils.-$$Lambda$DirectoryChooserDialog$2Y-d77mnVxiVubRylxcgY5EDt8E
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                DirectoryChooserDialog.this.lambda$null$2$DirectoryChooserDialog(editText, dialogInterface, i);
            }
        }).setNegativeButton(this.m_context.getString(com.easyfitness.R.string.global_cancel), (DialogInterface.OnClickListener) null).show();
    }

    public /* synthetic */ void lambda$null$2$DirectoryChooserDialog(EditText editText, DialogInterface dialogInterface, int i) {
        String obj = editText.getText().toString();
        if (createSubDir(this.m_dir + "/" + obj)) {
            this.m_dir += "/" + obj;
            updateDirectory();
            return;
        }
        Toast.makeText(this.m_context, "Failed to create '" + obj + "' folder", 0).show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateDirectory() {
        this.m_subdirs.clear();
        this.m_subdirs.addAll(getDirectories(this.m_dir));
        this.m_titleView.setText(this.m_dir);
        this.m_listAdapter.notifyDataSetChanged();
    }

    private ArrayAdapter<String> createListAdapter(List<String> list) {
        return new ArrayAdapter<String>(this.m_context, R.layout.select_dialog_item, R.id.text1, list) { // from class: com.easyfitness.utils.DirectoryChooserDialog.1
            @Override // android.widget.ArrayAdapter, android.widget.Adapter
            public View getView(int i, View view, ViewGroup viewGroup) {
                View view2 = super.getView(i, view, viewGroup);
                if (view2 instanceof TextView) {
                    TextView textView = (TextView) view2;
                    textView.getLayoutParams().height = -2;
                    textView.setEllipsize(null);
                }
                return view2;
            }
        };
    }
}
