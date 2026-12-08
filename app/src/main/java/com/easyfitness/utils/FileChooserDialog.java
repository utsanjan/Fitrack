package com.easyfitness.utils;

import android.R;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.os.Environment;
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
public class FileChooserDialog {
    private ChosenFileListener m_chosenFileListener;
    private Context m_context;
    private String m_sdcardDirectory;
    private TextView m_titleView;
    private boolean m_isNewFolderEnabled = false;
    private boolean m_displayFolderOnly = false;
    private String m_fileFilter = "*";
    private String m_dir = "";
    private List<String> m_subdirs = null;
    private ArrayAdapter<String> m_listAdapter = null;

    public interface ChosenFileListener {
        void onChosenFile(String str);
    }

    public FileChooserDialog(Context context, ChosenFileListener chosenFileListener) {
        this.m_sdcardDirectory = "";
        this.m_chosenFileListener = null;
        this.m_context = context;
        this.m_sdcardDirectory = Environment.getExternalStorageDirectory().getAbsolutePath();
        this.m_chosenFileListener = chosenFileListener;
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

    public boolean getDisplayFolderOnly() {
        return this.m_displayFolderOnly;
    }

    public void setDisplayFolderOnly(boolean z) {
        this.m_displayFolderOnly = z;
    }

    public String getFileFilter() {
        return this.m_fileFilter;
    }

    public void setFileFilter(String str) {
        this.m_fileFilter = str;
    }

    public void resetFileFilter(String str) {
        this.m_fileFilter = str;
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
            AlertDialog.Builder createDirectoryChooserDialog = createDirectoryChooserDialog(canonicalPath, directories, new DialogInterface.OnClickListener() { // from class: com.easyfitness.utils.FileChooserDialog.1DirectoryOnClickListener
                @Override // android.content.DialogInterface.OnClickListener
                public void onClick(DialogInterface dialogInterface, int i) {
                    AlertDialog alertDialog = (AlertDialog) dialogInterface;
                    if (alertDialog.getListView().getAdapter().getItem(i).toString().substring(0, 1).equals("/")) {
                        FileChooserDialog.this.m_dir = FileChooserDialog.this.m_dir + alertDialog.getListView().getAdapter().getItem(i);
                        alertDialog.getListView().smoothScrollToPositionFromTop(0, 0, 0);
                        FileChooserDialog.this.updateDirectory();
                        return;
                    }
                    if (!alertDialog.getListView().getAdapter().getItem(i).toString().equals("..")) {
                        if (FileChooserDialog.this.m_chosenFileListener != null) {
                            FileChooserDialog.this.m_chosenFileListener.onChosenFile(FileChooserDialog.this.m_dir + "/" + alertDialog.getListView().getAdapter().getItem(i).toString());
                            dialogInterface.dismiss();
                            return;
                        }
                        return;
                    }
                    FileChooserDialog.this.m_dir = new File(FileChooserDialog.this.m_dir).getParent();
                    alertDialog.getListView().smoothScrollToPositionFromTop(0, 0, 0);
                    FileChooserDialog.this.updateDirectory();
                }
            });
            createDirectoryChooserDialog.setNegativeButton("Cancel", (DialogInterface.OnClickListener) null);
            createDirectoryChooserDialog.create().show();
        } catch (IOException unused) {
        }
    }

    private boolean createSubDir(String str) {
        File file = new File(str);
        if (file.exists()) {
            return false;
        }
        return file.mkdir();
    }

    public List<String> getDirectories(String str) {
        File file;
        ArrayList arrayList = new ArrayList();
        try {
            file = new File(str);
        } catch (Exception unused) {
            return arrayList;
        }
        if (file.exists() && file.isDirectory()) {
            if (str.length() > 1) {
                arrayList.add("..");
            }
            for (File file2 : file.listFiles()) {
                if (file2.isDirectory()) {
                    arrayList.add("/" + file2.getName());
                } else if (!this.m_displayFolderOnly && isInFilter(file2.getName())) {
                    arrayList.add(file2.getName());
                }
            }
            Collections.sort(arrayList, $$Lambda$TEfSBt3hRUlBSSARfPEHsJesTtE.INSTANCE);
            return arrayList;
        }
        return arrayList;
    }

    public List<String> getFiles(String str) {
        File file;
        ArrayList arrayList = new ArrayList();
        try {
            file = new File(str);
        } catch (Exception unused) {
            return arrayList;
        }
        if (file.exists() && file.isDirectory()) {
            for (File file2 : file.listFiles()) {
                if (!file2.isDirectory() && !this.m_displayFolderOnly && isInFilter(file2.getName())) {
                    arrayList.add(file2.getName());
                }
            }
            Collections.sort(arrayList, $$Lambda$TEfSBt3hRUlBSSARfPEHsJesTtE.INSTANCE);
            return arrayList;
        }
        return arrayList;
    }

    private boolean isInFilter(String str) {
        return this.m_fileFilter.contains("*") || this.m_fileFilter.contains(getExtension(str));
    }

    private String getExtension(String str) {
        int lastIndexOf = str.lastIndexOf(46);
        return lastIndexOf > Math.max(str.lastIndexOf(47), str.lastIndexOf(92)) ? str.substring(lastIndexOf + 1) : "";
    }

    private AlertDialog.Builder createDirectoryChooserDialog(String str, List<String> list, DialogInterface.OnClickListener onClickListener) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this.m_context);
        LinearLayout linearLayout = new LinearLayout(this.m_context);
        linearLayout.setOrientation(1);
        TextView textView = new TextView(this.m_context);
        this.m_titleView = textView;
        textView.setLayoutParams(new ViewGroup.LayoutParams(-1, -2));
        this.m_titleView.setTextAppearance(this.m_context, R.style.TextAppearance_DeviceDefault_Medium);
        this.m_titleView.setTextColor(this.m_context.getResources().getColor(R.color.black));
        this.m_titleView.setGravity(8388627);
        this.m_titleView.setText(str);
        Button button = new Button(this.m_context);
        button.setLayoutParams(new ViewGroup.LayoutParams(-1, -2));
        button.setText("New folder");
        button.setOnClickListener(new View.OnClickListener() { // from class: com.easyfitness.utils.-$$Lambda$FileChooserDialog$tpXfHQ26I36e6GZUZ8teekfuCzQ
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                FileChooserDialog.this.lambda$createDirectoryChooserDialog$1$FileChooserDialog(view);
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

    public /* synthetic */ void lambda$createDirectoryChooserDialog$1$FileChooserDialog(View view) {
        final EditText editText = new EditText(this.m_context);
        new AlertDialog.Builder(this.m_context).setTitle("New folder name").setView(editText).setPositiveButton(this.m_context.getResources().getText(com.easyfitness.R.string.global_ok), new DialogInterface.OnClickListener() { // from class: com.easyfitness.utils.-$$Lambda$FileChooserDialog$t0CAHdz7RiduWTlNB-Zk_91Muso
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                FileChooserDialog.this.lambda$null$0$FileChooserDialog(editText, dialogInterface, i);
            }
        }).setNegativeButton(this.m_context.getResources().getText(com.easyfitness.R.string.global_cancel), (DialogInterface.OnClickListener) null).show();
    }

    public /* synthetic */ void lambda$null$0$FileChooserDialog(EditText editText, DialogInterface dialogInterface, int i) {
        String obj = editText.getText().toString();
        if (createSubDir(this.m_dir + "/" + obj)) {
            this.m_dir += "/" + obj;
            updateDirectory();
            return;
        }
        Toast.makeText(this.m_context, ((Object) this.m_context.getResources().getText(com.easyfitness.R.string.failedtocreatefolder)) + " " + obj, 0).show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateDirectory() {
        this.m_subdirs.clear();
        this.m_subdirs.addAll(getDirectories(this.m_dir));
        this.m_titleView.setText(this.m_dir);
        this.m_listAdapter.notifyDataSetChanged();
    }

    private ArrayAdapter<String> createListAdapter(List<String> list) {
        return new ArrayAdapter<String>(this.m_context, R.layout.simple_list_item_1, R.id.text1, list) { // from class: com.easyfitness.utils.FileChooserDialog.1
            @Override // android.widget.ArrayAdapter, android.widget.Adapter
            public View getView(int i, View view, ViewGroup viewGroup) {
                View view2 = super.getView(i, view, viewGroup);
                if (view2 instanceof TextView) {
                    TextView textView = (TextView) view2;
                    textView.getLayoutParams().height = -2;
                    textView.setEllipsize(null);
                    textView.setTextAppearance(FileChooserDialog.this.m_context, R.style.TextAppearance_DeviceDefault_Small);
                }
                return view2;
            }
        };
    }
}
