package com.easyfitness.DAO.cardio;

import com.easyfitness.DAO.Profile;
import java.util.Date;

/* loaded from: classes.dex */
public class OldCardio {
    private long id;
    private Date mDate;
    private float mDistance;
    private long mDuration;
    private String mExercice;
    private Profile mProfile;

    public OldCardio(Date date, String str, float f, long j, Profile profile) {
        this.mDate = date;
        this.mExercice = str;
        this.mDistance = f;
        this.mDuration = j;
        this.mProfile = profile;
    }

    public long getId() {
        return this.id;
    }

    public void setId(long j) {
        this.id = j;
    }

    public Date getDate() {
        return this.mDate;
    }

    public String getExercice() {
        return this.mExercice;
    }

    public float getDistance() {
        return this.mDistance;
    }

    public long getDuration() {
        return this.mDuration;
    }

    public Profile getProfil() {
        return this.mProfile;
    }
}
