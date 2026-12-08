package com.easyfitness;

/* loaded from: classes.dex */
public class SpinnerItem {
    int drawableResID;
    String email;
    String name;

    public SpinnerItem(int i, String str, String str2) {
        this.drawableResID = i;
        this.name = str;
        this.email = str2;
    }

    public int getDrawableResID() {
        return this.drawableResID;
    }

    public void setDrawableResID(int i) {
        this.drawableResID = i;
    }

    public String getName() {
        return this.name;
    }

    public void setName(String str) {
        this.name = str;
    }

    public String getEmail() {
        return this.email;
    }

    public void setEmail(String str) {
        this.email = str;
    }
}
