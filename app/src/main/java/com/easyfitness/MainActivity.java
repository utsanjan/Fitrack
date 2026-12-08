package com.easyfitness;

import androidx.appcompat.app.AlertDialog;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.os.Bundle;
import android.preference.PreferenceManager;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.EditText;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.Toast;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.view.PointerIconCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;
import com.easyfitness.DAO.CVSManager;
import com.easyfitness.DAO.DAOCardio;
import com.easyfitness.DAO.DAOFonte;
import com.easyfitness.DAO.DAOMachine;
import com.easyfitness.DAO.DAOProfil;
import com.easyfitness.DAO.DatabaseHelper;
import com.easyfitness.DAO.Fonte;
import com.easyfitness.DAO.Machine;
import com.easyfitness.DAO.Profile;
import com.easyfitness.DAO.cardio.DAOOldCardio;
import com.easyfitness.DAO.cardio.OldCardio;
import com.easyfitness.bodymeasures.BodyPartListFragment;
import com.easyfitness.fonte.FontesPagerFragment;
import com.easyfitness.intro.MainIntroActivity;
import com.easyfitness.machines.MachineFragment;
import com.easyfitness.utils.CustomExceptionHandler;
import com.easyfitness.utils.ImageUtil;
import com.easyfitness.utils.MusicController;
import com.easyfitness.utils.AppToast;
import com.theartofdev.edmodo.cropper.CropImage;
import com.theartofdev.edmodo.cropper.CropImageView;
import java.io.File;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/* loaded from: classes.dex */
public class MainActivity extends AppCompatActivity {
    public static String ABOUT = "About";
    public static String BODYTRACKING = "BodyTracking";
    public static String BODYTRACKINGDETAILS = "BodyTrackingDetail";
    public static String FONTES = "Fonte";
    public static String FONTESPAGER = "FontePager";
    public static String GRAPHIC = "Graphics";
    public static String HISTORY = "History";
    public static String MACHINES = "Machines";
    public static String MACHINESDETAILS = "MachinesDetails";
    public static String PREFS_NAME = "prefsfile";
    public static String PROFILE = "Profile";
    public static String SETTINGS = "Settings";
    private static final int TIME_INTERVAL = 2000;
    public static String WEIGHT = "Weight";
    private long mBackPressed;
    private CharSequence mDrawerTitle;
    private CharSequence mTitle;
    private final int REQUEST_CODE_INTRO = 111;
    private FontesPagerFragment mpFontesPagerFrag = null;
    private WeightFragment mpWeightFrag = null;
    private ProfileFragment mpProfileFrag = null;
    private MachineFragment mpMachineFrag = null;
    private SettingsFragment mpSettingFrag = null;
    private AboutFragment mpAboutFrag = null;
    private BodyPartListFragment mpBodyPartListFrag = null;
    private String currentFragmentName = "";
    private DAOProfil mDbProfils = null;
    private Profile mCurrentProfile = null;
    private long mCurrentProfilID = -1;
    private static final String PREF_EXPORT_TREE = "exportTreeUri";
    private static final String STATE_FRAGMENT = "currentFragment";
    private static final String SHORTCUT_PREFIX = "com.utsanjan.fitrack.action.";
    /** Launcher shortcut to run once the activity is resumed (see res/xml/shortcuts.xml). */
    private String pendingShortcut = null;
    private CharSequence restoredTitle = null;
    private static boolean notificationPermissionAsked = false;
    private static boolean imagesSwept = false;
    private final androidx.activity.result.ActivityResultLauncher<String> notificationPermissionLauncher =
            registerForActivityResult(new androidx.activity.result.contract.ActivityResultContracts.RequestPermission(), granted -> { });
    private static final String STATE_TITLE = "toolbarTitle";
    private final java.util.concurrent.ExecutorService ioExecutor = java.util.concurrent.Executors.newSingleThreadExecutor();
    private final androidx.activity.result.ActivityResultLauncher<Intent> introLauncher =
            registerForActivityResult(new androidx.activity.result.contract.ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK) {
                    initActivity();
                    this.mIntro014Launched = true;
                    savePreferences();
                } else {
                    finish();
                }
            });
    private final androidx.activity.result.ActivityResultLauncher<android.net.Uri> exportFolderLauncher =
            registerForActivityResult(new androidx.activity.result.contract.ActivityResultContracts.OpenDocumentTree(), this::onExportFolderChosen);
    private final androidx.activity.result.ActivityResultLauncher<String[]> importFilesLauncher =
            registerForActivityResult(new androidx.activity.result.contract.ActivityResultContracts.OpenMultipleDocuments(), this::onImportFilesChosen);
    private Toolbar top_toolbar = null;
    private DrawerLayout mDrawerLayout = null;
    private com.google.android.material.navigation.NavigationView mNavView = null;
    private ActionBarDrawerToggle mDrawerToggle = null;
    private MusicController musicController = new MusicController(this);
    private android.widget.ImageView roundProfile = null;
    private String mCurrentMachine = "";
    private boolean mIntro014Launched = false;
    private boolean mMigrationBD15done = false;
    private final androidx.appcompat.widget.PopupMenu.OnMenuItemClickListener onMenuItemClick = this::lambda$new$2$MainActivity;

    public MainActivity getActivity() {
        return this;
    }

    public /* synthetic */ boolean lambda$new$2$MainActivity(MenuItem menuItem) {
        int switchId3 = menuItem.getItemId();
        if (switchId3 == R.id.change_profil) {
                String[] allProfil = getActivity().mDbProfils.getAllProfil();
                AlertDialog.Builder builder = new MaterialAlertDialogBuilder(getActivity());
                builder.setTitle(getActivity().getResources().getText(R.string.profil_select_profil)).setItems(allProfil, new DialogInterface.OnClickListener() { // from class: com.easyfitness.-$$Lambda$MainActivity$EJaRBRFa3p082pEofRLuRsFOeOQ
                    @Override // android.content.DialogInterface.OnClickListener
                    public final void onClick(DialogInterface dialogInterface, int i) {
                        MainActivity.this.lambda$null$0$MainActivity(dialogInterface, i);
                    }
                });
                builder.show();
                return true;
        } else if (switchId3 == R.id.create_newprofil) {
                getActivity().CreateNewProfil();
                return true;
        } else if (switchId3 == R.id.delete_profil) {
                String[] allProfil2 = getActivity().mDbProfils.getAllProfil();
                AlertDialog.Builder builder2 = new MaterialAlertDialogBuilder(getActivity());
                builder2.setTitle(getActivity().getResources().getText(R.string.profil_select_profil_to_delete)).setItems(allProfil2, new DialogInterface.OnClickListener() { // from class: com.easyfitness.-$$Lambda$MainActivity$ZSdkrg5eaj__s3KE41nTOUL-9VU
                    @Override // android.content.DialogInterface.OnClickListener
                    public final void onClick(DialogInterface dialogInterface, int i) {
                        MainActivity.this.lambda$null$1$MainActivity(dialogInterface, i);
                    }
                });
                builder2.show();
                return true;
        } else if (switchId3 == R.id.param_profil) {
                showFragment(PROFILE);
                return true;
        } else if (switchId3 == R.id.photo_profil) {
                getActivity().showFragment(PROFILE);
                getActivity().getSupportFragmentManager().executePendingTransactions();
                getActivity().getProfileFragment().showPhotoSourceDialog();
                return true;
        } else if (switchId3 == R.id.rename_profil) {
                getActivity().renameProfil();
                return true;
        } else {
                return false;
        }
    }

    public /* synthetic */ void lambda$null$0$MainActivity(DialogInterface dialogInterface, int i) {
        Object item = ((AlertDialog) dialogInterface).getListView().getAdapter().getItem(i);
        setCurrentProfil(item.toString());
        AppToast.infoToast(getActivity(), getString(R.string.profile_switched, item.toString()), 80, AppToast.LENGTH_SHORT);
    }

    public /* synthetic */ void lambda$null$1$MainActivity(DialogInterface dialogInterface, int i) {
        Object item = ((AlertDialog) dialogInterface).getListView().getAdapter().getItem(i);
        if (getCurrentProfil().getName().equals(item.toString())) {
            AppToast.errorToast(getActivity(), getActivity().getResources().getText(R.string.impossibleToDeleteProfile).toString(), 80, AppToast.LENGTH_LONG);
            return;
        }
        this.mDbProfils.deleteProfil(this.mDbProfils.getProfil(item.toString()));
        AppToast.infoToast(getActivity(), getString(R.string.profile_deleted_named, item.toString()), 80, AppToast.LENGTH_SHORT);
    }

    @Override // androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, android.app.Activity
    public void onCreate(Bundle bundle) {
        // Theme from Settings, set on this activity before it is created (see restartForTheme).
        getDelegate().setLocalNightMode(FitrackApp.modeFor(FitrackApp.savedTheme(this)));
        androidx.core.splashscreen.SplashScreen.installSplashScreen(this);
        // Edge-to-edge (mandatory from Android 15): light icons over the app bar, automatic for the nav bar.
        enableEdgeToEdge();
        super.onCreate(bundle);
        setContentView(R.layout.activity_main);
        applyWindowInsets();
        setupBackNavigation();
        Toolbar toolbar = (Toolbar) findViewById(R.id.actionToolbar);
        this.top_toolbar = toolbar;
        setSupportActionBar(toolbar);
        this.top_toolbar.setTitle(getResources().getText(R.string.app_name));
        if (bundle == null) {
            if (this.mpFontesPagerFrag == null) {
                this.mpFontesPagerFrag = FontesPagerFragment.newInstance(FONTESPAGER, 6);
            }
            if (this.mpWeightFrag == null) {
                this.mpWeightFrag = WeightFragment.newInstance(WEIGHT, 5);
            }
            if (this.mpProfileFrag == null) {
                this.mpProfileFrag = ProfileFragment.newInstance(PROFILE, 10);
            }
            if (this.mpSettingFrag == null) {
                this.mpSettingFrag = SettingsFragment.newInstance(SETTINGS, 8);
            }
            if (this.mpAboutFrag == null) {
                this.mpAboutFrag = AboutFragment.newInstance(ABOUT, 6);
            }
            if (this.mpMachineFrag == null) {
                this.mpMachineFrag = MachineFragment.newInstance(MACHINES, 7);
            }
            if (this.mpBodyPartListFrag == null) {
                this.mpBodyPartListFrag = BodyPartListFragment.newInstance(BODYTRACKING, 9);
            }
        } else {
            this.mpFontesPagerFrag = (FontesPagerFragment) getSupportFragmentManager().getFragment(bundle, FONTESPAGER);
            this.mpWeightFrag = (WeightFragment) getSupportFragmentManager().getFragment(bundle, WEIGHT);
            this.mpProfileFrag = (ProfileFragment) getSupportFragmentManager().getFragment(bundle, PROFILE);
            this.mpSettingFrag = (SettingsFragment) getSupportFragmentManager().getFragment(bundle, SETTINGS);
            this.mpAboutFrag = (AboutFragment) getSupportFragmentManager().getFragment(bundle, ABOUT);
            this.mpMachineFrag = (MachineFragment) getSupportFragmentManager().getFragment(bundle, MACHINES);
            this.mpBodyPartListFrag = (BodyPartListFragment) getSupportFragmentManager().getFragment(bundle, BODYTRACKING);
            // Restore what the user was looking at (e.g. after a dark-mode switch).
            this.currentFragmentName = bundle.getString(STATE_FRAGMENT, "");
            // Applied in onPostCreate: Activity.onPostCreate resets the toolbar to the app label.
            this.restoredTitle = bundle.getCharSequence(STATE_TITLE);
        }
        loadPreferences();
        DatabaseHelper.renameOldDatabase(this);
        if (!this.mMigrationBD15done) {
            DAOOldCardio dAOOldCardio = new DAOOldCardio(this);
            DAOMachine dAOMachine = new DAOMachine(this);
            if (dAOOldCardio.tableExists()) {
                DAOCardio dAOCardio = new DAOCardio(this);
                for (OldCardio oldCardio : dAOOldCardio.getAllRecords()) {
                    Machine machine = dAOMachine.getMachine(oldCardio.getExercice());
                    String exercice = oldCardio.getExercice();
                    dAOCardio.addCardioRecord(oldCardio.getDate(), "00:00", (machine == null || machine.getType() != 0) ? exercice : exercice + "-Cardio", oldCardio.getDistance(), oldCardio.getDuration(), oldCardio.getProfil());
                }
                dAOOldCardio.dropTable();
                DAOFonte dAOFonte = new DAOFonte(this);
                Iterator<Fonte> it = dAOFonte.getAllBodyBuildingRecords().iterator();
                while (it.hasNext()) {
                    dAOFonte.updateRecord(it.next());
                }
                Iterator<Machine> it2 = dAOMachine.getAllMachinesArray().iterator();
                while (it2.hasNext()) {
                    dAOMachine.updateMachine(it2.next());
                }
            }
            this.mMigrationBD15done = true;
            savePreferences();
        }
        // Crash reports go to the app's own storage (Android/data/<app>/files/crashreport), no permission needed.
        File file = new File(getExternalFilesDir(null), "crashreport");
        if ((file.exists() || file.mkdirs()) && !(Thread.getDefaultUncaughtExceptionHandler() instanceof CustomExceptionHandler)) {
            Thread.setDefaultUncaughtExceptionHandler(new CustomExceptionHandler(file.getAbsolutePath()));
        }
        if (bundle == null) {
            this.pendingShortcut = getIntent() != null ? getIntent().getAction() : null;
            showFragment(FONTESPAGER, false);
            this.currentFragmentName = FONTESPAGER;
            // The first screen is Workout: name it, as the drawer does when you pick it.
            if (this.restoredTitle == null) this.restoredTitle = getText(R.string.menu_Workout);
        }
        // Once per process start: unsaved photo edits never survive a process restart, so nothing in use is lost.
        if (!imagesSwept) {
            imagesSwept = true;
            final android.content.Context appContext = getApplicationContext();
            this.ioExecutor.execute(() -> ImageUtil.deleteUnusedImages(appContext));
        }
        this.mDrawerLayout = (DrawerLayout) findViewById(R.id.drawer_layout);
        this.mNavView = (com.google.android.material.navigation.NavigationView) findViewById(R.id.nav_view);
        syncDrawerSelection(this.currentFragmentName);
        // Status-bar icons: light over the blue app bar, dark over the open (light) drawer.
        this.mDrawerLayout.addDrawerListener(new DrawerLayout.SimpleDrawerListener() {
            @Override
            public void onDrawerSlide(View drawerView, float slideOffset) {
                boolean lightTheme = getResources().getBoolean(R.bool.light_system_bars);
                androidx.core.view.WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView())
                        .setAppearanceLightStatusBars(lightTheme && slideOffset > 0.5f);
            }
        });
        this.roundProfile = (android.widget.ImageView) this.top_toolbar.findViewById(R.id.imageProfile);
        this.mDrawerToggle = new ActionBarDrawerToggle(this, this.mDrawerLayout, this.top_toolbar, R.string.drawer_open, R.string.drawer_close);
        final DrawerItemClickListener drawerItemClickListener = new DrawerItemClickListener();
        this.mNavView.setNavigationItemSelectedListener(item -> {
            drawerItemClickListener.onItemClick(null, null, drawerPositionForMenuId(item.getItemId()), 0L);
            return true;
        });
        final View navHeader = this.mNavView.getHeaderView(0);
        final int navHeaderTop = navHeader.getPaddingTop();
        androidx.core.view.ViewCompat.setOnApplyWindowInsetsListener(navHeader, (hv, insets) -> {
            int top = insets.getInsets(androidx.core.view.WindowInsetsCompat.Type.systemBars()
                    | androidx.core.view.WindowInsetsCompat.Type.displayCutout()).top;
            hv.setPadding(hv.getPaddingLeft(), navHeaderTop + top, hv.getPaddingRight(), hv.getPaddingBottom());
            return insets;
        });
        this.mNavView.getHeaderView(0).setOnClickListener(v -> drawerItemClickListener.onItemClick(null, null, 0, 0L));
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setHomeButtonEnabled(true);
        this.musicController.initView();
        if (this.mIntro014Launched) {
            return;
        }
        this.introLauncher.launch(new Intent(this, (Class<?>) MainIntroActivity.class));
    }

    @Override // androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    protected void onStart() {
        super.onStart();
        if (this.mIntro014Launched) {
            initActivity();
        }
        showMP3Toolbar(PreferenceManager.getDefaultSharedPreferences(getBaseContext()).getBoolean("prefShowMP3", false));
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        this.pendingShortcut = intent.getAction();
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateExitConfirmCallback();
        applyKeepScreenOn(PreferenceManager.getDefaultSharedPreferences(this).getBoolean(SettingsFragment.PREF_KEEP_SCREEN_ON, false));
        String action = this.pendingShortcut;
        this.pendingShortcut = null;
        if (action == null || !action.startsWith(SHORTCUT_PREFIX) || !this.mIntro014Launched || this.mNavView == null) return;
        String which = action.substring(SHORTCUT_PREFIX.length());
        if (which.equals("STOPWATCH")) { // opens over whatever screen is showing
            new ChronoDialogbox(this).show();
            return;
        }
        // Back to the root screen first, so the shortcut's screen isn't hidden behind a details page.
        getSupportFragmentManager().popBackStack(null, androidx.fragment.app.FragmentManager.POP_BACK_STACK_INCLUSIVE);
        DrawerItemClickListener drawer = new DrawerItemClickListener();
        switch (which) {
            case "WORKOUT": drawer.onItemClick(null, null, 1, 0L); break;
            case "WEIGHT": drawer.onItemClick(null, null, 3, 0L); break;
            case "SETTINGS": drawer.onItemClick(null, null, drawerPositionForMenuId(R.id.nav_settings), 0L); break;
            default: break;
        }
    }

    /**
     * Android 13+: asks once per launch for the notification permission ("rest is over", music controls).
     * After the user has declined twice the system no longer shows the prompt.
     */
    public void requestNotificationPermission() {
        if (android.os.Build.VERSION.SDK_INT < 33 || notificationPermissionAsked
                || com.easyfitness.utils.AppNotifications.canPost(this)) return;
        notificationPermissionAsked = true;
        this.notificationPermissionLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS);
    }

    @Override // android.app.Activity
    public void onRestoreInstanceState(Bundle bundle) {
        super.onRestoreInstanceState(bundle);
    }

    @Override // androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, android.app.Activity
    protected void onSaveInstanceState(Bundle bundle) {
        super.onSaveInstanceState(bundle);
        bundle.putString(STATE_FRAGMENT, this.currentFragmentName);
        if (getSupportActionBar() != null) bundle.putCharSequence(STATE_TITLE, getSupportActionBar().getTitle());
        if (getFontesPagerFragment().isAdded()) {
            getSupportFragmentManager().putFragment(bundle, FONTESPAGER, this.mpFontesPagerFrag);
        }
        if (getWeightFragment().isAdded()) {
            getSupportFragmentManager().putFragment(bundle, WEIGHT, this.mpWeightFrag);
        }
        if (getProfileFragment().isAdded()) {
            getSupportFragmentManager().putFragment(bundle, PROFILE, this.mpProfileFrag);
        }
        if (getMachineFragment().isAdded()) {
            getSupportFragmentManager().putFragment(bundle, MACHINES, this.mpMachineFrag);
        }
        if (getAboutFragment().isAdded()) {
            getSupportFragmentManager().putFragment(bundle, ABOUT, this.mpAboutFrag);
        }
        if (getSettingsFragment().isAdded()) {
            getSupportFragmentManager().putFragment(bundle, SETTINGS, this.mpSettingFrag);
        }
        if (getBodyPartFragment().isAdded()) {
            getSupportFragmentManager().putFragment(bundle, BODYTRACKING, this.mpBodyPartListFrag);
        }
    }

    @Override // android.app.Activity
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_activity_actions, menu);
        Profile profile = this.mCurrentProfile;
        if (profile != null) {
            setPhotoProfile(profile.getPhoto());
        }
        return super.onCreateOptionsMenu(menu);
    }

    @Override // android.app.Activity
    public boolean onPrepareOptionsMenu(Menu menu) {
        menu.findItem(R.id.action_profil);
        this.roundProfile.setOnClickListener(new View.OnClickListener() { // from class: com.easyfitness.-$$Lambda$MainActivity$XhRiqxsZyUz9xmTkM6pqaCmoB6o
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MainActivity.this.lambda$onPrepareOptionsMenu$3$MainActivity(view);
            }
        });
        return super.onPrepareOptionsMenu(menu);
    }

    public /* synthetic */ void lambda$onPrepareOptionsMenu$3$MainActivity(View view) {
        androidx.appcompat.widget.PopupMenu popupMenu = new androidx.appcompat.widget.PopupMenu(this, view, android.view.Gravity.END);
        popupMenu.getMenuInflater().inflate(R.menu.profile_actions, popupMenu.getMenu());
        popupMenu.setForceShowIcon(true);
        androidx.core.view.MenuCompat.setGroupDividerEnabled(popupMenu.getMenu(), true);
        popupMenu.setOnMenuItemClickListener(this.onMenuItemClick);
        popupMenu.show();
    }

    public void exportDatabase() {
        AlertDialog.Builder builder = new MaterialAlertDialogBuilder(this);
        builder.setTitle(getActivity().getResources().getText(R.string.export_database));
        builder.setMessage(getString(R.string.export_question) + " " + getCurrentProfil().getName() + "?\n\n" + getString(R.string.export_choose_folder));
        builder.setPositiveButton(getActivity().getResources().getText(R.string.global_yes), new DialogInterface.OnClickListener() { // from class: com.easyfitness.-$$Lambda$MainActivity$u29pUP_30bfIEFDfZc2l0OcgcP0
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                MainActivity.this.lambda$exportDatabase$4$MainActivity(dialogInterface, i);
            }
        });
        builder.setNegativeButton(getActivity().getResources().getText(R.string.global_no), new DialogInterface.OnClickListener() { // from class: com.easyfitness.-$$Lambda$MainActivity$vuw8E0BihN5iD4PxNRU3kM82S7U
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                dialogInterface.dismiss();
            }
        });
        builder.create().show();
    }

    public /* synthetic */ void lambda$exportDatabase$4$MainActivity(DialogInterface dialogInterface, int i) {
        dialogInterface.dismiss();
        // Let the user pick (or confirm) the destination folder; start in the last one used.
        String last = getPreferences(MODE_PRIVATE).getString(PREF_EXPORT_TREE, null);
        try {
            this.exportFolderLauncher.launch(last != null ? android.net.Uri.parse(last)
                    : android.provider.DocumentsContract.buildDocumentUri("com.android.externalstorage.documents", "primary:Documents"));
        } catch (android.content.ActivityNotFoundException e) {
            AppToast.errorToast(this, getString(R.string.export_failed), 80, AppToast.LENGTH_LONG);
        }
    }

    private void onExportFolderChosen(android.net.Uri treeUri) {
        if (treeUri == null) return;
        try {
            getContentResolver().takePersistableUriPermission(treeUri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
        } catch (SecurityException ignored) {
        }
        getPreferences(MODE_PRIVATE).edit().putString(PREF_EXPORT_TREE, treeUri.toString()).apply();
        final Profile profile = getCurrentProfil();
        final android.content.Context appContext = getApplicationContext();
        this.ioExecutor.execute(() -> {
            String folder = new CVSManager(appContext).exportDatabase(profile, treeUri);
            runOnUiThread(() -> {
                if (isFinishing()) return;
                if (folder != null) {
                    AppToast.successToast(this, getString(R.string.export_success_folder, folder), 80, AppToast.LENGTH_LONG);
                } else {
                    AppToast.errorToast(this, profile.getName() + ": " + getString(R.string.export_failed), 80, AppToast.LENGTH_LONG);
                }
            });
        });
    }

    public void importDatabase() {
        try {
            this.importFilesLauncher.launch(new String[]{"text/*", "application/csv", "application/vnd.ms-excel", "application/octet-stream"});
        } catch (android.content.ActivityNotFoundException e) {
            AppToast.errorToast(this, getString(R.string.import_failed), 80, AppToast.LENGTH_LONG);
        }
    }

    private void onImportFilesChosen(List<android.net.Uri> uris) {
        if (uris == null || uris.isEmpty()) return;
        final Profile profile = getCurrentProfil();
        final android.content.Context appContext = getApplicationContext();
        this.ioExecutor.execute(() -> {
            CVSManager.ImportResult result = new CVSManager(appContext).importDatabase(uris, profile);
            runOnUiThread(() -> {
                if (isFinishing()) return;
                if (result != null) {
                    String message;
                    if (result.imported == 0 && result.duplicates > 0) {
                        message = getResources().getQuantityString(R.plurals.import_nothing_new, result.duplicates, result.duplicates);
                    } else {
                        message = getResources().getQuantityString(R.plurals.import_success, result.imported, result.imported);
                    }
                    if (result.imported > 0 && result.duplicates > 0) {
                        message += " · " + getResources().getQuantityString(R.plurals.import_duplicates, result.duplicates, result.duplicates);
                    }
                    AppToast.successToast(this, message, 80, AppToast.LENGTH_LONG);
                    refreshFragments();
                } else {
                    AppToast.errorToast(this, getString(R.string.import_failed), 80, AppToast.LENGTH_LONG);
                }
            });
        });
    }

    /** Lets the visible screens reload their data (after an import). */
    private void refreshFragments() {
        for (androidx.fragment.app.Fragment fragment : getSupportFragmentManager().getFragments()) {
            if (fragment != null && fragment.isAdded() && !fragment.isHidden()) {
                fragment.onHiddenChanged(false);
            }
        }
    }

    @Override // android.app.Activity
    public boolean onOptionsItemSelected(MenuItem menuItem) {
        if (this.mDrawerToggle.onOptionsItemSelected(menuItem)) {
            return true;
        }
        if (menuItem.getItemId() == R.id.action_chrono) {
            new ChronoDialogbox(this).show();
            return true;
        }
        return super.onOptionsItemSelected(menuItem);
    }

    /** Keeps the display awake while the app is in front (Settings > Keep screen on). */
    public void applyKeepScreenOn(boolean on) {
        if (on) {
            getWindow().addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        } else {
            getWindow().clearFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        }
    }

    /** Wipes every table and stored photo, then starts over at the intro. */
    public void deleteAllData() {
        android.database.sqlite.SQLiteDatabase db = com.easyfitness.DAO.DatabaseHelper.getInstance(this).getWritableDatabase();
        java.util.List<String> tables = new java.util.ArrayList<>();
        try (android.database.Cursor c = db.rawQuery("SELECT name FROM sqlite_master WHERE type='table'", null)) {
            while (c.moveToNext()) tables.add(c.getString(0));
        }
        db.beginTransaction();
        try {
            for (String t : tables) {
                if (t.equals("android_metadata") || t.startsWith("sqlite_")) continue;
                db.execSQL("DELETE FROM \"" + t + "\"");
            }
            if (tables.contains("sqlite_sequence")) db.execSQL("DELETE FROM sqlite_sequence");
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
        File images = new File(getFilesDir(), "images");
        File[] files = images.listFiles();
        if (files != null) for (File f : files) f.delete();
        this.mCurrentProfile = null;
        this.mIntro014Launched = false;
        getSharedPreferences(PREFS_NAME, 0).edit()
                .remove("currentProfil")
                .putBoolean("intro014Launched", false)
                .commit();
        Intent restart = new Intent(this, MainActivity.class)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        finish();
        startActivity(restart);
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
    }

    public boolean CreateNewProfil() {
        // Before any profile exists the dialog can't be dismissed; it simply reopens.
        Runnable onCancel = getCurrentProfil() == null ? this::CreateNewProfil : null;
        com.easyfitness.utils.TextInputDialog.show(this, getString(R.string.createProfilTitle), null,
                getString(R.string.profile_name_hint), null, false,
                getString(R.string.create), getString(R.string.profile_name_empty),
                name -> {
                    if (this.mDbProfils.getProfil(name) != null) return getString(R.string.profile_name_taken);
                    this.mDbProfils.addProfil(name);
                    setCurrentProfil(name);
                    return null;
                }, onCancel);
        return true;
    }

    public boolean renameProfil() {
        final Profile current = getCurrentProfil();
        if (current == null) return false;
        com.easyfitness.utils.TextInputDialog.show(this, getString(R.string.renameProfilTitle), null,
                getString(R.string.profile_name_hint), current.getName(), false,
                getString(R.string.save), getString(R.string.profile_name_empty),
                name -> {
                    if (name.equals(current.getName())) return null;
                    if (this.mDbProfils.getProfil(name) != null) return getString(R.string.profile_name_taken);
                    current.setName(name);
                    this.mDbProfils.updateProfile(current);
                    setCurrentProfil(name);
                    return null;
                }, null);
        return true;
    }

    private void setDrawerTitle(String str) {
        ((android.widget.TextView) this.mNavView.getHeaderView(0).findViewById(R.id.drawerTitle)).setText(str);
    }

    /** Drawer positions used by DrawerItemClickListener: 0 = profile header, 1..6 = menu entries. */
    private static final int[] DRAWER_MENU_IDS = {0, R.id.nav_workout, R.id.nav_exercises, R.id.nav_weight, R.id.nav_body, R.id.nav_settings, R.id.nav_about};

    private int drawerPositionForMenuId(int menuId) {
        for (int i = 1; i < DRAWER_MENU_IDS.length; i++) {
            if (DRAWER_MENU_IDS[i] == menuId) {
                return i;
            }
        }
        return 1;
    }

    /** Highlights the drawer entry for the screen being shown. */
    private void syncDrawerSelection(String tag) {
        if (this.mNavView == null) return;
        int id = 0;
        if (tag.equals(FONTESPAGER)) id = R.id.nav_workout;
        else if (tag.equals(MACHINES)) id = R.id.nav_exercises;
        else if (tag.equals(WEIGHT)) id = R.id.nav_weight;
        else if (tag.equals(BODYTRACKING)) id = R.id.nav_body;
        else if (tag.equals(SETTINGS)) id = R.id.nav_settings;
        else if (tag.equals(ABOUT)) id = R.id.nav_about;
        if (id != 0) this.mNavView.setCheckedItem(id);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void selectItem(int i) {
        if (i > 0 && i < DRAWER_MENU_IDS.length) {
            this.mNavView.setCheckedItem(DRAWER_MENU_IDS[i]);
        }
        this.mDrawerLayout.closeDrawer(androidx.core.view.GravityCompat.START);
    }

    @Override // android.app.Activity
    public void setTitle(CharSequence charSequence) {
        getSupportActionBar().setTitle(charSequence);
    }

    @Override // androidx.appcompat.app.AppCompatActivity, android.app.Activity
    protected void onPostCreate(Bundle bundle) {
        super.onPostCreate(bundle);
        this.mDrawerToggle.syncState();
        if (this.restoredTitle != null) {
            setTitle(this.restoredTitle);
            this.restoredTitle = null;
        }
    }

    @Override // androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity, android.content.ComponentCallbacks
    public void onConfigurationChanged(Configuration configuration) {
        super.onConfigurationChanged(configuration);
        this.mDrawerToggle.onConfigurationChanged(configuration);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showFragment(String str) {
        showFragment(str, true);
    }

    private void showFragment(String str, boolean z) {
        if (this.currentFragmentName.equals(str)) {
            return;
        }
        syncDrawerSelection(str);
        FragmentTransaction beginTransaction = getSupportFragmentManager().beginTransaction();
        if (str.equals(FONTESPAGER)) {
            beginTransaction.replace(R.id.fragment_container, getFontesPagerFragment(), FONTESPAGER);
        } else if (str.equals(WEIGHT)) {
            beginTransaction.replace(R.id.fragment_container, getWeightFragment(), WEIGHT);
        } else if (str.equals(SETTINGS)) {
            beginTransaction.replace(R.id.fragment_container, getSettingsFragment(), SETTINGS);
        } else if (str.equals(MACHINES)) {
            beginTransaction.replace(R.id.fragment_container, getMachineFragment(), MACHINES);
        } else if (str.equals(ABOUT)) {
            beginTransaction.replace(R.id.fragment_container, getAboutFragment(), ABOUT);
        } else if (str.equals(BODYTRACKING)) {
            beginTransaction.replace(R.id.fragment_container, getBodyPartFragment(), BODYTRACKING);
        } else if (str.equals(PROFILE)) {
            beginTransaction.replace(R.id.fragment_container, getProfileFragment(), PROFILE);
        }
        this.currentFragmentName = str;
        beginTransaction.commit();
    }

    @Override // androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    protected void onStop() {
        super.onStop();
        savePreferences();
    }

    @Override // androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    protected void onDestroy() {
        // Otherwise the MediaPlayer outlives the activity (e.g. on a dark-mode switch) and can't be stopped.
        this.musicController.releaseMediaPlayer();
        this.ioExecutor.shutdown();
        super.onDestroy();
        if (this.pendingThemeMode != null) {
            // Other screens (intro, details) follow the new theme too; the new MainActivity already has it locally.
            FitrackApp.applyTheme(this.pendingThemeMode);
            this.pendingThemeMode = null;
        }
    }

    public Profile getCurrentProfil() {
        return this.mCurrentProfile;
    }

    public void setCurrentProfil(String str) {
        setCurrentProfil(this.mDbProfils.getProfil(str));
    }

    public void setCurrentProfil(Profile profile) {
        if (profile != null) {
            if (this.mCurrentProfile != null && this.mCurrentProfilID == profile.getId() && this.mCurrentProfile.equals(profile)) {
                return;
            }
            this.mCurrentProfile = profile;
            this.mCurrentProfilID = profile.getId();
            FragmentManager supportFragmentManager = getSupportFragmentManager();
            for (int i = 0; i < supportFragmentManager.getFragments().size(); i++) {
                if (supportFragmentManager.getFragments().get(i) != null) {
                    supportFragmentManager.getFragments().get(i).onHiddenChanged(false);
                }
            }
            setDrawerTitle(this.mCurrentProfile.getName());
            setPhotoProfile(this.mCurrentProfile.getPhoto());
            savePreferences();
        }
    }

    public long getCurrentProfilID() {
        return this.mCurrentProfile.getId();
    }

    private void setPhotoProfile(String str) {
        String thumbPath = new ImageUtil().getThumbPath(str);
        android.widget.ImageView headerIcon = (android.widget.ImageView) this.mNavView.getHeaderView(0).findViewById(R.id.header_icon);
        if (thumbPath != null) {
            ImageUtil.setPic(this.roundProfile, thumbPath);
            ImageUtil.setPic(headerIcon, thumbPath);
            return;
        }
        this.roundProfile.setImageResource(R.drawable.ic_avatar_placeholder);
        headerIcon.setImageResource(R.drawable.ic_avatar_placeholder);
    }

    private void savePhotoProfile(String str) {
        this.mCurrentProfile.setPhoto(str);
        this.mDbProfils.updateProfile(this.mCurrentProfile);
    }

    public String getCurrentMachine() {
        return this.mCurrentMachine;
    }

    public void setCurrentMachine(String str) {
        this.mCurrentMachine = str;
    }

    private void loadPreferences() {
        SharedPreferences sharedPreferences = getSharedPreferences(PREFS_NAME, 0);
        this.mCurrentProfilID = sharedPreferences.getLong("currentProfil", -1L);
        this.mIntro014Launched = sharedPreferences.getBoolean("intro014Launched", false);
        this.mMigrationBD15done = sharedPreferences.getBoolean("migrationBD15done", false);
    }

    private void savePreferences() {
        SharedPreferences.Editor edit = getSharedPreferences(PREFS_NAME, 0).edit();
        Profile profile = this.mCurrentProfile;
        if (profile != null) {
            edit.putLong("currentProfil", profile.getId());
        }
        edit.putBoolean("intro014Launched", this.mIntro014Launched);
        edit.putBoolean("migrationBD15done", this.mMigrationBD15done);
        edit.apply();
    }

    private FontesPagerFragment getFontesPagerFragment() {
        if (this.mpFontesPagerFrag == null) {
            this.mpFontesPagerFrag = (FontesPagerFragment) getSupportFragmentManager().findFragmentByTag(FONTESPAGER);
        }
        if (this.mpFontesPagerFrag == null) {
            this.mpFontesPagerFrag = FontesPagerFragment.newInstance(FONTESPAGER, 6);
        }
        return this.mpFontesPagerFrag;
    }

    private WeightFragment getWeightFragment() {
        if (this.mpWeightFrag == null) {
            this.mpWeightFrag = (WeightFragment) getSupportFragmentManager().findFragmentByTag(WEIGHT);
        }
        if (this.mpWeightFrag == null) {
            this.mpWeightFrag = WeightFragment.newInstance(WEIGHT, 5);
        }
        return this.mpWeightFrag;
    }

    private ProfileFragment getProfileFragment() {
        if (this.mpProfileFrag == null) {
            this.mpProfileFrag = (ProfileFragment) getSupportFragmentManager().findFragmentByTag(PROFILE);
        }
        if (this.mpProfileFrag == null) {
            this.mpProfileFrag = ProfileFragment.newInstance(PROFILE, 10);
        }
        return this.mpProfileFrag;
    }

    private MachineFragment getMachineFragment() {
        if (this.mpMachineFrag == null) {
            this.mpMachineFrag = (MachineFragment) getSupportFragmentManager().findFragmentByTag(MACHINES);
        }
        if (this.mpMachineFrag == null) {
            this.mpMachineFrag = MachineFragment.newInstance(MACHINES, 7);
        }
        return this.mpMachineFrag;
    }

    private AboutFragment getAboutFragment() {
        if (this.mpAboutFrag == null) {
            this.mpAboutFrag = (AboutFragment) getSupportFragmentManager().findFragmentByTag(ABOUT);
        }
        if (this.mpAboutFrag == null) {
            this.mpAboutFrag = AboutFragment.newInstance(ABOUT, 6);
        }
        return this.mpAboutFrag;
    }

    private BodyPartListFragment getBodyPartFragment() {
        if (this.mpBodyPartListFrag == null) {
            this.mpBodyPartListFrag = (BodyPartListFragment) getSupportFragmentManager().findFragmentByTag(BODYTRACKING);
        }
        if (this.mpBodyPartListFrag == null) {
            this.mpBodyPartListFrag = BodyPartListFragment.newInstance(BODYTRACKING, 9);
        }
        return this.mpBodyPartListFrag;
    }

    private SettingsFragment getSettingsFragment() {
        if (this.mpSettingFrag == null) {
            this.mpSettingFrag = (SettingsFragment) getSupportFragmentManager().findFragmentByTag(SETTINGS);
        }
        if (this.mpSettingFrag == null) {
            this.mpSettingFrag = SettingsFragment.newInstance(SETTINGS, 8);
        }
        return this.mpSettingFrag;
    }

    public Toolbar getActivityToolbar() {
        return this.top_toolbar;
    }

    public void restoreToolbar() {
        Toolbar toolbar = this.top_toolbar;
        if (toolbar != null) {
            setSupportActionBar(toolbar);
        }
    }

    public void showMP3Toolbar(boolean z) {
        View toolbar = findViewById(R.id.musicToolbar);
        if (!z) {
            toolbar.setVisibility(8);
        } else {
            toolbar.setVisibility(0);
        }
    }

    private androidx.activity.OnBackPressedCallback exitConfirmCallback;

    /**
     * Predictive back: fragment back-stack pops are handled by the FragmentManager (with the system animation);
     * at the root, a first back press shows "press back again", the second one leaves the app.
     */
    private void setupBackNavigation() {
        this.exitConfirmCallback = new androidx.activity.OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (MainActivity.this.mDrawerLayout != null && MainActivity.this.mDrawerLayout.isDrawerOpen(androidx.core.view.GravityCompat.START)) {
                    MainActivity.this.mDrawerLayout.closeDrawer(androidx.core.view.GravityCompat.START);
                    return;
                }
                if (MainActivity.this.mBackPressed + 2000 > System.currentTimeMillis()) {
                    setEnabled(false);
                    MainActivity.this.getOnBackPressedDispatcher().onBackPressed();
                } else {
                    AppToast.show(MainActivity.this, R.string.pressBackAgain, AppToast.LENGTH_SHORT);
                    MainActivity.this.mBackPressed = System.currentTimeMillis();
                }
            }
        };
        getOnBackPressedDispatcher().addCallback(this, this.exitConfirmCallback);
        final int[] lastBackStackCount = {getSupportFragmentManager().getBackStackEntryCount()};
        getSupportFragmentManager().addOnBackStackChangedListener(() -> {
            updateExitConfirmCallback();
            int count = getSupportFragmentManager().getBackStackEntryCount();
            // Detail screens hide the main toolbar; bring it back only when one is popped.
            if (count < lastBackStackCount[0] && getSupportActionBar() != null) {
                getSupportActionBar().show();
            }
            lastBackStackCount[0] = count;
        });
    }

    private void updateExitConfirmCallback() {
        if (this.exitConfirmCallback != null) {
            this.exitConfirmCallback.setEnabled(getSupportFragmentManager().getBackStackEntryCount() == 0);
        }
    }

    /**
     * Applies a new theme (Settings > Theme) by reopening this screen the way a normal launch does, back on Settings.
     * Letting AppCompat recreate the activity in place leaves the new window laid out inside the system bars
     * (a blank strip above the app bar), so the theme is switched while this activity is already finishing.
     */
    private String pendingThemeMode = null;

    public void restartForTheme(String mode) {
        Intent intent = new Intent(this, MainActivity.class)
                .setAction(SHORTCUT_PREFIX + "SETTINGS")
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        this.pendingThemeMode = mode; // app-wide default is switched once this activity is gone (onDestroy)
        finish();
        startActivity(intent);
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
    }

    private void enableEdgeToEdge() {
        androidx.activity.EdgeToEdge.enable(this,
                androidx.activity.SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
                androidx.activity.SystemBarStyle.auto(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT));
    }

    /** Edge-to-edge: the app bar extends under the status bar; content stays clear of the nav bar and keyboard. */
    private void applyWindowInsets() {
        final View toolbar = findViewById(R.id.actionToolbar);
        final View content = ((android.view.ViewGroup) findViewById(R.id.drawer_layout)).getChildAt(0);
        final int toolbarHeight = getResources().getDimensionPixelSize(R.dimen.app_bar_height);
        androidx.core.view.ViewCompat.setOnApplyWindowInsetsListener(content, (v, insets) -> {
            androidx.core.graphics.Insets bars = insets.getInsets(androidx.core.view.WindowInsetsCompat.Type.systemBars()
                    | androidx.core.view.WindowInsetsCompat.Type.displayCutout());
            androidx.core.graphics.Insets ime = insets.getInsets(androidx.core.view.WindowInsetsCompat.Type.ime());
            toolbar.setPadding(bars.left, bars.top, bars.right, 0);
            toolbar.setMinimumHeight(toolbarHeight + bars.top);
            v.setPadding(0, 0, 0, Math.max(bars.bottom, ime.bottom));
            return insets;
        });
    }

    public void initActivity() {
        DAOProfil dAOProfil = new DAOProfil(getApplicationContext());
        this.mDbProfils = dAOProfil;
        Profile profil = dAOProfil.getProfil(this.mCurrentProfilID);
        this.mCurrentProfile = profil;
        if (profil == null) {
            try {
                this.mCurrentProfile = this.mDbProfils.getAllProfils().get(0);
            } catch (IndexOutOfBoundsException unused) {
                CreateNewProfil();
            }
        }
        Profile profile = this.mCurrentProfile;
        if (profile != null) {
            setCurrentProfil(profile.getName());
        }
    }

    private class DrawerItemClickListener implements AdapterView.OnItemClickListener {
        private DrawerItemClickListener() {
        }

        @Override // android.widget.AdapterView.OnItemClickListener
        public void onItemClick(AdapterView adapterView, View view, int i, long j) {
            MainActivity.this.selectItem(i);
            switch (i) {
                case 0:
                    MainActivity.this.showFragment(MainActivity.PROFILE);
                    MainActivity mainActivity = MainActivity.this;
                    mainActivity.setTitle(mainActivity.getString(R.string.ProfileLabel));
                    break;
                case 1:
                    MainActivity.this.showFragment(MainActivity.FONTESPAGER);
                    MainActivity mainActivity2 = MainActivity.this;
                    mainActivity2.setTitle(mainActivity2.getResources().getText(R.string.menu_Workout));
                    break;
                case 2:
                    MainActivity.this.showFragment(MainActivity.MACHINES);
                    MainActivity mainActivity3 = MainActivity.this;
                    mainActivity3.setTitle(mainActivity3.getResources().getText(R.string.MachinesLabel));
                    break;
                case 3:
                    MainActivity.this.showFragment(MainActivity.WEIGHT);
                    MainActivity mainActivity4 = MainActivity.this;
                    mainActivity4.setTitle(mainActivity4.getResources().getText(R.string.weightMenuLabel));
                    break;
                case 4:
                    MainActivity.this.showFragment(MainActivity.BODYTRACKING);
                    MainActivity mainActivity5 = MainActivity.this;
                    mainActivity5.setTitle(mainActivity5.getResources().getText(R.string.bodytracking));
                    break;
                case 5:
                    MainActivity.this.showFragment(MainActivity.SETTINGS);
                    MainActivity mainActivity6 = MainActivity.this;
                    mainActivity6.setTitle(mainActivity6.getResources().getText(R.string.SettingLabel));
                    break;
                case 6:
                    MainActivity.this.showFragment(MainActivity.ABOUT);
                    MainActivity mainActivity7 = MainActivity.this;
                    mainActivity7.setTitle(mainActivity7.getResources().getText(R.string.AboutLabel));
                    break;
                default:
                    MainActivity.this.showFragment(MainActivity.FONTESPAGER);
                    MainActivity mainActivity8 = MainActivity.this;
                    mainActivity8.setTitle(mainActivity8.getResources().getText(R.string.FonteLabel));
                    break;
            }
        }
    }
}
