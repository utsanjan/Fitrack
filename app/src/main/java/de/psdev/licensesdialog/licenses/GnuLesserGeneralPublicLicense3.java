package de.psdev.licensesdialog.licenses;

import android.content.Context;
import androidx.exifinterface.media.ExifInterface;
import com.easyfitness.R;

/* loaded from: classes.dex */
public class GnuLesserGeneralPublicLicense3 extends License {
    @Override // de.psdev.licensesdialog.licenses.License
    public String getName() {
        return "GNU Lesser General Public License 3";
    }

    @Override // de.psdev.licensesdialog.licenses.License
    public String getUrl() {
        return "https://www.gnu.org/licenses/lgpl.html";
    }

    @Override // de.psdev.licensesdialog.licenses.License
    public String getVersion() {
        return ExifInterface.GPS_MEASUREMENT_3D;
    }

    @Override // de.psdev.licensesdialog.licenses.License
    public String readSummaryTextFromResources(Context context) {
        return getContent(context, R.raw.lgpl_3_summary);
    }

    @Override // de.psdev.licensesdialog.licenses.License
    public String readFullTextFromResources(Context context) {
        return getContent(context, R.raw.lgpl_3_full);
    }
}
