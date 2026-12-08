package de.psdev.licensesdialog.licenses;

import android.content.Context;
import com.easyfitness.R;

/* loaded from: classes.dex */
public class CreativeCommonsAttributionNoDerivs30Unported extends License {
    @Override // de.psdev.licensesdialog.licenses.License
    public String getName() {
        return "Creative Commons Attribution-NoDerivs 3.0 Unported";
    }

    @Override // de.psdev.licensesdialog.licenses.License
    public String getUrl() {
        return "https://creativecommons.org/licenses/by-nd/3.0/";
    }

    @Override // de.psdev.licensesdialog.licenses.License
    public String getVersion() {
        return "3.0";
    }

    @Override // de.psdev.licensesdialog.licenses.License
    public String readSummaryTextFromResources(Context context) {
        return getContent(context, R.raw.ccand_30_summary);
    }

    @Override // de.psdev.licensesdialog.licenses.License
    public String readFullTextFromResources(Context context) {
        return getContent(context, R.raw.ccand_30_full);
    }
}
