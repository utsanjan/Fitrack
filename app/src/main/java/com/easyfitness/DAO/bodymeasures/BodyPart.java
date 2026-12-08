package com.easyfitness.DAO.bodymeasures;

import com.easyfitness.R;

/* loaded from: classes.dex */
public class BodyPart {
    public static final int ABDOMINAUX = 0;
    public static final int ADDUCTEURS = 1;
    public static final int BEHIND = 18;
    public static final int BICEPS = 2;
    public static final int BONES = 21;
    public static final int DELTOIDS = 4;
    public static final int DORSEAUX = 7;
    public static final int FAT = 20;
    public static final int ISCHIOJAMBIERS = 9;
    public static final int LEFTARM = 10;
    public static final int LEFTCALVES = 14;
    public static final int LEFTTHIGH = 12;
    public static final int MOLLETS = 5;
    public static final int MUSCLES = 23;
    public static final int NECK = 17;
    public static final int PECTORAUX = 6;
    public static final int QUADRICEPS = 8;
    public static final int RIGHTARM = 11;
    public static final int RIGHTCALVES = 15;
    public static final int RIGHTTHIGH = 13;
    public static final int TRICEPS = 3;
    public static final int WAIST = 16;
    public static final int WATER = 22;
    public static final int WEIGHT = 19;
    private int id;
    private BodyMeasure mLastMeasure;

    private static int getBodyLogoID(int i) {
        switch (i) {
            case 0:
                return R.drawable.ic_chest;
            case 1:
                return R.drawable.ic_leg;
            case 2:
            case 3:
                return R.drawable.ic_arm;
            case 4:
                return R.drawable.ic_chest;
            case 5:
                return R.drawable.ic_leg;
            case 6:
                return R.drawable.ic_chest_measure;
            case 7:
                return R.drawable.ic_chest;
            case 8:
            case 9:
                return R.drawable.ic_leg;
            case 10:
            case 11:
                return R.drawable.ic_arm_measure;
            case 12:
            case 13:
                return R.drawable.ic_tight_measure;
            case 14:
            case 15:
                return R.drawable.ic_calve_measure;
            case 16:
                return R.drawable.ic_waist_measure;
            case 17:
                return R.drawable.ic_neck;
            case 18:
                return R.drawable.ic_buttock_measure;
            default:
                return 0;
        }
    }

    private static int getBodyResourceID(int i) {
        switch (i) {
            case 0:
                return R.string.abdominaux;
            case 1:
                return R.string.adducteurs;
            case 2:
                return R.string.biceps;
            case 3:
                return R.string.triceps;
            case 4:
                return R.string.deltoids;
            case 5:
                return R.string.mollets;
            case 6:
                return R.string.pectoraux;
            case 7:
                return R.string.dorseaux;
            case 8:
                return R.string.quadriceps;
            case 9:
                return R.string.ischio_jambiers;
            case 10:
                return R.string.left_arm;
            case 11:
                return R.string.right_arm;
            case 12:
                return R.string.left_thigh;
            case 13:
                return R.string.right_thigh;
            case 14:
                return R.string.left_calves;
            case 15:
                return R.string.right_calves;
            case 16:
                return R.string.waist;
            case 17:
                return R.string.neck;
            case 18:
                return R.string.behind;
            case 19:
                return R.string.weightLabel;
            case 20:
                return R.string.fatLabel;
            case 21:
                return R.string.bonesLabel;
            case 22:
                return R.string.waterLabel;
            case 23:
                return R.string.musclesLabel;
            default:
                return 0;
        }
    }

    public BodyPart(int i) {
        this.id = i;
        this.mLastMeasure = null;
    }

    public BodyPart(int i, BodyMeasure bodyMeasure) {
        this.id = i;
        this.mLastMeasure = bodyMeasure;
    }

    public long getId() {
        return this.id;
    }

    public int getResourceNameID() {
        return getBodyResourceID(this.id);
    }

    public int getResourceLogoID() {
        return getBodyLogoID(this.id);
    }

    public BodyMeasure getLastMeasure() {
        return this.mLastMeasure;
    }

    public void setLastMeasure(BodyMeasure bodyMeasure) {
        this.mLastMeasure = bodyMeasure;
    }
}
