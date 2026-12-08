package com.easyfitness.licenses;

import android.content.Context;
import de.psdev.licensesdialog.licenses.License;

/* loaded from: classes.dex */
public class CustomLicense extends License {
    private static final long serialVersionUID = 5165684351346813168L;
    private String mLicenseName;
    private String mLicenseURL;

    @Override // de.psdev.licensesdialog.licenses.License
    public String getVersion() {
        return "";
    }

    @Override // de.psdev.licensesdialog.licenses.License
    public String readFullTextFromResources(Context context) {
        return "";
    }

    @Override // de.psdev.licensesdialog.licenses.License
    public String readSummaryTextFromResources(Context context) {
        return "";
    }

    public CustomLicense(String str, String str2) {
        this.mLicenseName = "";
        this.mLicenseURL = "";
        this.mLicenseName = str;
        this.mLicenseURL = str2;
    }

    @Override // de.psdev.licensesdialog.licenses.License
    public String getName() {
        return this.mLicenseName;
    }

    public void setName(String str) {
        this.mLicenseName = str;
    }

    @Override // de.psdev.licensesdialog.licenses.License
    public String getUrl() {
        return this.mLicenseURL;
    }

    public void setUrl(String str) {
        this.mLicenseURL = str;
    }
}
