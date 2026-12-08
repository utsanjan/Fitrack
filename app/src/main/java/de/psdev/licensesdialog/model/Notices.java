package de.psdev.licensesdialog.model;

import android.os.Parcel;
import android.os.Parcelable;
import java.util.ArrayList;
import java.util.List;

/* loaded from: classes.dex */
public class Notices implements Parcelable {
    public static Parcelable.Creator<Notices> CREATOR = new Parcelable.Creator<Notices>() { // from class: de.psdev.licensesdialog.model.Notices.1
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public Notices createFromParcel(Parcel parcel) {
            return new Notices(parcel);
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public Notices[] newArray(int i) {
            return new Notices[i];
        }
    };
    private final List<Notice> mNotices;

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    public Notices() {
        this.mNotices = new ArrayList();
    }

    public void addNotice(Notice notice) {
        this.mNotices.add(notice);
    }

    public List<Notice> getNotices() {
        return this.mNotices;
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel parcel, int i) {
        parcel.writeList(this.mNotices);
    }

    protected Notices(Parcel parcel) {
        ArrayList arrayList = new ArrayList();
        this.mNotices = arrayList;
        parcel.readList(arrayList, Notice.class.getClassLoader());
    }
}
