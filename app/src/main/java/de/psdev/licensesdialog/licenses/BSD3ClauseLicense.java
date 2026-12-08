package de.psdev.licensesdialog.licenses;

import android.content.Context;
import com.easyfitness.R;

/* loaded from: classes.dex */
public class BSD3ClauseLicense extends License {
    private static final long serialVersionUID = -5205394619884057474L;

    @Override // de.psdev.licensesdialog.licenses.License
    public String getName() {
        return "BSD 3-Clause License";
    }

    @Override // de.psdev.licensesdialog.licenses.License
    public String getUrl() {
        return "https://opensource.org/licenses/BSD-3-Clause";
    }

    @Override // de.psdev.licensesdialog.licenses.License
    public String getVersion() {
        return "";
    }

    @Override // de.psdev.licensesdialog.licenses.License
    public String readSummaryTextFromResources(Context context) {
        return getContent(context, R.raw.bsd3_summary);
    }

    @Override // de.psdev.licensesdialog.licenses.License
    public String readFullTextFromResources(Context context) {
        return getContent(context, R.raw.bsd3_full);
    }
}
