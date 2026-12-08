package de.psdev.licensesdialog.licenses;

import android.content.Context;
import com.easyfitness.R;

/* loaded from: classes.dex */
public class GnuGeneralPublicLicense30 extends License {
    @Override // de.psdev.licensesdialog.licenses.License
    public String getName() {
        return "GNU General Public License 3.0";
    }

    @Override // de.psdev.licensesdialog.licenses.License
    public String getUrl() {
        return "https://www.gnu.org/licenses/";
    }

    @Override // de.psdev.licensesdialog.licenses.License
    public String getVersion() {
        return "3.0";
    }

    @Override // de.psdev.licensesdialog.licenses.License
    public String readSummaryTextFromResources(Context context) {
        return getContent(context, R.raw.gpl_30_summary);
    }

    @Override // de.psdev.licensesdialog.licenses.License
    public String readFullTextFromResources(Context context) {
        return getContent(context, R.raw.gpl_30_full);
    }
}
