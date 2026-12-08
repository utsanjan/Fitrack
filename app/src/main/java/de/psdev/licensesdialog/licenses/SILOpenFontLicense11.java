package de.psdev.licensesdialog.licenses;

import android.content.Context;
import com.easyfitness.R;

/* loaded from: classes.dex */
public class SILOpenFontLicense11 extends License {
    @Override // de.psdev.licensesdialog.licenses.License
    public String getName() {
        return "SIL Open Font License v1.1";
    }

    @Override // de.psdev.licensesdialog.licenses.License
    public String getUrl() {
        return "https://opensource.org/licenses/OFL-1.1";
    }

    @Override // de.psdev.licensesdialog.licenses.License
    public String getVersion() {
        return "1.1";
    }

    @Override // de.psdev.licensesdialog.licenses.License
    public String readSummaryTextFromResources(Context context) {
        return getContent(context, R.raw.sil_ofl_11_summary);
    }

    @Override // de.psdev.licensesdialog.licenses.License
    public String readFullTextFromResources(Context context) {
        return getContent(context, R.raw.sil_ofl_11_full);
    }
}
