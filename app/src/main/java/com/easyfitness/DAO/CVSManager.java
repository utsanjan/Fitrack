package com.easyfitness.DAO;

import android.content.Context;
import android.os.Environment;
import com.csvreader.CsvReader;
import com.csvreader.CsvWriter;
import com.easyfitness.DAO.bodymeasures.BodyMeasure;
import com.easyfitness.DAO.bodymeasures.BodyPart;
import com.easyfitness.DAO.bodymeasures.DAOBodyMeasure;
import com.easyfitness.DAO.cardio.DAOOldCardio;
import com.easyfitness.utils.DateConverter;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.charset.Charset;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/* loaded from: classes.dex */
public class CVSManager {
    private static String ID_HEAD = "id";
    private static String TABLE_HEAD = "table";
    private Context mContext;

    public CVSManager(Context context) {
        this.mContext = null;
        this.mContext = context;
    }

    public boolean exportDatabase(Profile profile) {
        DateFormat.getDateInstance(3, Locale.getDefault());
        if (!"mounted".equals(Environment.getExternalStorageState())) {
            return false;
        }
        File externalStoragePublicDirectory = Environment.getExternalStoragePublicDirectory("/FastnFitness/export/" + new SimpleDateFormat("yyyy_MM_dd_H_m_s_").format(new Date()) + profile.getName());
        if (!externalStoragePublicDirectory.exists()) {
            externalStoragePublicDirectory.mkdirs();
        }
        try {
            exportFontes(externalStoragePublicDirectory, profile);
            exportCardio(externalStoragePublicDirectory, profile);
            exportProfileWeight(externalStoragePublicDirectory, profile);
            exportBodyMeasures(externalStoragePublicDirectory, profile);
            exportExercise(externalStoragePublicDirectory, profile);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean exportFontes(File file, Profile profile) {
        try {
            CsvWriter csvWriter = new CsvWriter(file.getPath() + "/EF_" + profile.getName() + "_BodyBuilding_" + new SimpleDateFormat("yyyy_MM_dd_H_m_s").format(new Date()) + ".csv", ',', Charset.forName("UTF-8"));
            DAOFonte dAOFonte = new DAOFonte(this.mContext);
            dAOFonte.open();
            List<Fonte> allBodyBuildingRecordsByProfileArray = dAOFonte.getAllBodyBuildingRecordsByProfileArray(profile);
            csvWriter.write(TABLE_HEAD);
            csvWriter.write(ID_HEAD);
            csvWriter.write("date");
            csvWriter.write(DAORecord.EXERCISE);
            csvWriter.write("poids");
            csvWriter.write(DAORecord.REPETITION);
            csvWriter.write(DAORecord.SERIE);
            csvWriter.write("profil_id");
            csvWriter.write("unit");
            csvWriter.write("notes");
            csvWriter.endRecord();
            for (int i = 0; i < allBodyBuildingRecordsByProfileArray.size(); i++) {
                csvWriter.write(DAORecord.TABLE_NAME);
                csvWriter.write(Long.toString(allBodyBuildingRecordsByProfileArray.get(i).getId()));
                csvWriter.write(new SimpleDateFormat(DAOUtils.DATE_FORMAT).format(allBodyBuildingRecordsByProfileArray.get(i).getDate()));
                csvWriter.write(allBodyBuildingRecordsByProfileArray.get(i).getExercise());
                csvWriter.write(Float.toString(allBodyBuildingRecordsByProfileArray.get(i).getPoids()));
                csvWriter.write(Integer.toString(allBodyBuildingRecordsByProfileArray.get(i).getRepetition()));
                csvWriter.write(Integer.toString(allBodyBuildingRecordsByProfileArray.get(i).getSerie()));
                if (allBodyBuildingRecordsByProfileArray.get(i).getProfil() != null) {
                    csvWriter.write(Long.toString(allBodyBuildingRecordsByProfileArray.get(i).getProfil().getId()));
                } else {
                    csvWriter.write("-1");
                }
                csvWriter.write(Integer.toString(allBodyBuildingRecordsByProfileArray.get(i).getUnit()));
                if (allBodyBuildingRecordsByProfileArray.get(i).getNote() == null) {
                    csvWriter.write("");
                } else {
                    csvWriter.write(allBodyBuildingRecordsByProfileArray.get(i).getNote());
                }
                csvWriter.endRecord();
            }
            csvWriter.close();
            dAOFonte.closeAll();
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean exportProfileWeight(File file, Profile profile) {
        try {
            CsvWriter csvWriter = new CsvWriter(file.getPath() + "/EF_" + profile.getName() + "_ProfilWeight_" + new SimpleDateFormat("yyyy_MM_dd_H_m_s").format(new Date()) + ".csv", ',', Charset.forName("UTF-8"));
            DAOWeight dAOWeight = new DAOWeight(this.mContext);
            dAOWeight.open();
            List<ProfileWeight> weightList = dAOWeight.getWeightList(profile);
            csvWriter.write(TABLE_HEAD);
            csvWriter.write(ID_HEAD);
            csvWriter.write("poids");
            csvWriter.write("date");
            csvWriter.endRecord();
            for (int i = 0; i < weightList.size(); i++) {
                csvWriter.write(DAOWeight.TABLE_NAME);
                csvWriter.write(Long.toString(weightList.get(i).getId()));
                csvWriter.write(Float.toString(weightList.get(i).getWeight()));
                csvWriter.write(new SimpleDateFormat(DAOUtils.DATE_FORMAT).format(weightList.get(i).getDate()));
                csvWriter.endRecord();
            }
            csvWriter.close();
            dAOWeight.close();
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean exportBodyMeasures(File file, Profile profile) {
        try {
            CsvWriter csvWriter = new CsvWriter(file.getPath() + "/EF_" + profile.getName() + "_BodyMeasures_" + new SimpleDateFormat("yyyy_MM_dd_H_m_s").format(new Date()) + ".csv", ',', Charset.forName("UTF-8"));
            DAOBodyMeasure dAOBodyMeasure = new DAOBodyMeasure(this.mContext);
            dAOBodyMeasure.open();
            List<BodyMeasure> bodyMeasuresList = dAOBodyMeasure.getBodyMeasuresList(profile);
            csvWriter.write(TABLE_HEAD);
            csvWriter.write(ID_HEAD);
            csvWriter.write("date");
            csvWriter.write(DAOBodyMeasure.BODYPART_KEY);
            csvWriter.write("bodypart_label");
            csvWriter.write(DAOBodyMeasure.MEASURE);
            csvWriter.write("profil_id");
            csvWriter.endRecord();
            for (int i = 0; i < bodyMeasuresList.size(); i++) {
                csvWriter.write(DAOBodyMeasure.TABLE_NAME);
                csvWriter.write(Long.toString(bodyMeasuresList.get(i).getId()));
                csvWriter.write(DateConverter.dateToDBDateStr(bodyMeasuresList.get(i).getDate()));
                csvWriter.write(Long.toString(bodyMeasuresList.get(i).getBodyPartID()));
                csvWriter.write(this.mContext.getString(new BodyPart(bodyMeasuresList.get(i).getBodyPartID()).getResourceNameID()));
                csvWriter.write(Float.toString(bodyMeasuresList.get(i).getBodyMeasure()));
                csvWriter.write(Long.toString(bodyMeasuresList.get(i).getProfileID()));
                csvWriter.endRecord();
            }
            csvWriter.close();
            dAOBodyMeasure.close();
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean exportCardio(File file, Profile profile) {
        try {
            CsvWriter csvWriter = new CsvWriter(file.getPath() + "/EF_" + profile.getName() + "_Cardio_" + new SimpleDateFormat("yyyy_MM_dd_H_m_s").format(new Date()) + ".csv", ',', Charset.forName("UTF-8"));
            DAOCardio dAOCardio = new DAOCardio(this.mContext);
            dAOCardio.open();
            List<Cardio> allCardioRecordsByProfile = dAOCardio.getAllCardioRecordsByProfile(profile);
            csvWriter.write(TABLE_HEAD);
            csvWriter.write(ID_HEAD);
            csvWriter.write("date");
            csvWriter.write(DAORecord.TIME);
            csvWriter.write(DAORecord.EXERCISE);
            csvWriter.write("duration");
            csvWriter.write("distance");
            csvWriter.write("profil_id");
            csvWriter.endRecord();
            for (int i = 0; i < allCardioRecordsByProfile.size(); i++) {
                csvWriter.write(DAORecord.TABLE_NAME);
                csvWriter.write(Long.toString(allCardioRecordsByProfile.get(i).getId()));
                csvWriter.write(new SimpleDateFormat(DAOUtils.DATE_FORMAT).format(allCardioRecordsByProfile.get(i).getDate()));
                csvWriter.write(allCardioRecordsByProfile.get(i).getTime());
                csvWriter.write(allCardioRecordsByProfile.get(i).getExercise());
                csvWriter.write(Long.toString(allCardioRecordsByProfile.get(i).getDuration()));
                csvWriter.write(Float.toString(allCardioRecordsByProfile.get(i).getDistance()));
                if (allCardioRecordsByProfile.get(i).getProfil() != null) {
                    csvWriter.write(Long.toString(allCardioRecordsByProfile.get(i).getProfil().getId()));
                } else {
                    csvWriter.write("-1");
                }
                csvWriter.endRecord();
            }
            csvWriter.close();
            dAOCardio.close();
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean exportExercise(File file, Profile profile) {
        try {
            CsvWriter csvWriter = new CsvWriter(file.getPath() + "/EF_" + profile.getName() + "_Exercises_" + new SimpleDateFormat("yyyy_MM_dd_H_m_s").format(new Date()) + ".csv", ',', Charset.forName("UTF-8"));
            DAOMachine dAOMachine = new DAOMachine(this.mContext);
            dAOMachine.open();
            ArrayList<Machine> allMachinesArray = dAOMachine.getAllMachinesArray();
            csvWriter.write(TABLE_HEAD);
            csvWriter.write(ID_HEAD);
            csvWriter.write("name");
            csvWriter.write(DAOMachine.DESCRIPTION);
            csvWriter.write("type");
            csvWriter.write(DAOMachine.BODYPARTS);
            csvWriter.write(DAOMachine.FAVORITES);
            csvWriter.endRecord();
            for (int i = 0; i < allMachinesArray.size(); i++) {
                csvWriter.write(DAOMachine.TABLE_NAME);
                csvWriter.write(Long.toString(allMachinesArray.get(i).getId()));
                csvWriter.write(allMachinesArray.get(i).getName());
                csvWriter.write(allMachinesArray.get(i).getDescription());
                csvWriter.write(Integer.toString(allMachinesArray.get(i).getType()));
                csvWriter.write(allMachinesArray.get(i).getBodyParts());
                csvWriter.write(Boolean.toString(allMachinesArray.get(i).getFavorite().booleanValue()));
                csvWriter.endRecord();
            }
            csvWriter.close();
            dAOMachine.close();
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    /* JADX WARN: Failed to restore switch over string. Please report as a decompilation issue */
    public boolean importDatabase(String str, Profile profile) {
        try {
            CsvReader csvReader = new CsvReader(str, ',', Charset.forName("UTF-8"));
            csvReader.readHeaders();
            boolean z = true;
            while (csvReader.readRecord()) {
                String str2 = csvReader.get(TABLE_HEAD);
                char c = 65535;
                switch (str2.hashCode()) {
                    case 622940183:
                        if (str2.equals(DAOOldCardio.TABLE_NAME)) {
                            c = 1;
                            break;
                        }
                        break;
                    case 721653022:
                        if (str2.equals(DAORecord.TABLE_NAME)) {
                            c = 0;
                            break;
                        }
                        break;
                    case 1010731549:
                        if (str2.equals(DAOProfil.TABLE_NAME)) {
                            c = 3;
                            break;
                        }
                        break;
                    case 1198952025:
                        if (str2.equals(DAOWeight.TABLE_NAME)) {
                            c = 2;
                            break;
                        }
                        break;
                    case 1467554989:
                        if (str2.equals(DAOMachine.TABLE_NAME)) {
                            c = 4;
                            break;
                        }
                        break;
                }
                if (c == 0) {
                    DAOFonte dAOFonte = new DAOFonte(this.mContext);
                    DAOCardio dAOCardio = new DAOCardio(this.mContext);
                    DAOMachine dAOMachine = new DAOMachine(this.mContext);
                    dAOFonte.open();
                    try {
                        Date parse = new SimpleDateFormat(DAOUtils.DATE_FORMAT).parse(csvReader.get("date"));
                        String str3 = csvReader.get(DAORecord.EXERCISE);
                        if (dAOMachine.getMachine(str3).getType() == 0) {
                            dAOFonte.addBodyBuildingRecord(parse, str3, Integer.valueOf(csvReader.get(DAORecord.SERIE)).intValue(), Integer.valueOf(csvReader.get(DAORecord.REPETITION)).intValue(), Float.valueOf(csvReader.get("poids")).floatValue(), profile, !csvReader.get("unit").isEmpty() ? Integer.valueOf(csvReader.get("unit")).intValue() : 0, csvReader.get("notes"), csvReader.get(DAORecord.TIME));
                            dAOFonte.close();
                        } else {
                            dAOCardio.addCardioRecord(parse, csvReader.get(DAORecord.TIME), csvReader.get(DAORecord.EXERCISE), Float.valueOf(csvReader.get("distance")).floatValue(), Integer.valueOf(csvReader.get("duration")).intValue(), profile);
                            dAOCardio.close();
                        }
                    } catch (ParseException e) {
                        e.printStackTrace();
                        z = false;
                    }
                } else if (c == 1) {
                    DAOCardio dAOCardio2 = new DAOCardio(this.mContext);
                    dAOCardio2.open();
                    try {
                        dAOCardio2.addCardioRecord(new SimpleDateFormat(DAOUtils.DATE_FORMAT).parse(csvReader.get("date")), "", csvReader.get(DAOOldCardio.EXERCICE), Float.valueOf(csvReader.get("distance")).floatValue(), Integer.valueOf(csvReader.get("duration")).intValue(), profile);
                        dAOCardio2.close();
                    } catch (ParseException e2) {
                        e2.printStackTrace();
                        z = false;
                    }
                } else if (c == 2) {
                    DAOWeight dAOWeight = new DAOWeight(this.mContext);
                    dAOWeight.open();
                    try {
                        dAOWeight.addWeight(new SimpleDateFormat(DAOUtils.DATE_FORMAT).parse(csvReader.get("date")), Float.valueOf(csvReader.get("poids")).floatValue(), profile);
                    } catch (ParseException e4) {
                        e4.printStackTrace();
                        z = false;
                    }
                } else if (c == 4) {
                    DAOMachine dAOMachine2 = new DAOMachine(this.mContext);
                    String str4 = csvReader.get("name");
                    String str5 = csvReader.get(DAOMachine.DESCRIPTION);
                    int intValue = Integer.valueOf(csvReader.get("type")).intValue();
                    boolean booleanValue = Boolean.valueOf(csvReader.get(DAOMachine.FAVORITES)).booleanValue();
                    if (dAOMachine2.getMachine(str4) == null) {
                        dAOMachine2.addMachine(str4, str5, intValue, "", booleanValue);
                    }
                }
            }
            csvReader.close();
            return z;
        } catch (FileNotFoundException e5) {
            e5.printStackTrace();
            return false;
        } catch (IOException e6) {
            e6.printStackTrace();
            return false;
        }
    }
}
