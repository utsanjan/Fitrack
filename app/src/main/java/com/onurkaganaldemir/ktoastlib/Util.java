package com.onurkaganaldemir.ktoastlib;

/* loaded from: classes.dex */
public class Util {
    public static int toastTime(String str) {
        int length;
        if (str.length() <= 10) {
            return KToast.LENGTH_SHORT;
        }
        int length2 = str.length() % 10;
        if (length2 >= 5) {
            length = str.length() + 10;
        } else {
            length = str.length();
        }
        return (length - length2) * 65;
    }
}
