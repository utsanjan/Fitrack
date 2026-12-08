package com.easyfitness.DAO;

import android.content.Context;
import android.net.Uri;
import android.util.Log;
import androidx.documentfile.provider.DocumentFile;
import com.csvreader.CsvReader;
import com.csvreader.CsvWriter;
import com.easyfitness.DAO.bodymeasures.BodyMeasure;
import com.easyfitness.DAO.bodymeasures.BodyPart;
import com.easyfitness.DAO.bodymeasures.DAOBodyMeasure;
import com.easyfitness.DAO.cardio.DAOOldCardio;
import com.easyfitness.utils.DateConverter;
import java.io.File;
import java.io.InputStream;
import java.io.OutputStream;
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

    /** Timestamp shared by every file of one export. */
    private String stamp = new SimpleDateFormat("yyyy_MM_dd_H_m_s", Locale.US).format(new Date());

    private static String safeName(Profile profile) {
        return profile.getName().replaceAll("[\\\\/:*?\"<>|]", "_");
    }

    private CsvWriter newWriter(DocumentFile dir, String fileName) throws IOException {
        DocumentFile file = dir.createFile("text/csv", fileName);
        if (file == null) throw new IOException("Cannot create " + fileName);
        OutputStream out = this.mContext.getContentResolver().openOutputStream(file.getUri());
        if (out == null) throw new IOException("Cannot open " + fileName);
        return new CsvWriter(out, ',', Charset.forName("UTF-8"));
    }

    /**
     * Exports the profile into a new sub-folder of a folder the user picked with the system picker
     * (ACTION_OPEN_DOCUMENT_TREE). Returns the name of the created folder, or null on failure.
     */
    public String exportDatabase(Profile profile, Uri treeUri) {
        this.stamp = new SimpleDateFormat("yyyy_MM_dd_H_m_s", Locale.US).format(new Date());
        DocumentFile tree = DocumentFile.fromTreeUri(this.mContext, treeUri);
        if (tree == null || !tree.canWrite()) return null;
        String folderName = "Fitrack_" + this.stamp + "_" + safeName(profile);
        DocumentFile dir = tree.createDirectory(folderName);
        if (dir == null) return null;
        boolean ok = exportFontes(dir, profile)
                & exportCardio(dir, profile)
                & exportBodyMeasures(dir, profile)
                & exportExercise(dir, profile);
        return ok ? folderName : null;
    }

    public boolean exportFontes(DocumentFile dir, Profile profile) {
        try {
            CsvWriter csvWriter = newWriter(dir, "EF_" + safeName(profile) + "_BodyBuilding_" + this.stamp + ".csv");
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
                csvWriter.write(DateConverter.dateToDBDateStr(allBodyBuildingRecordsByProfileArray.get(i).getDate()));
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

    public boolean exportProfileWeight(DocumentFile dir, Profile profile) {
        try {
            CsvWriter csvWriter = newWriter(dir, "EF_" + safeName(profile) + "_ProfilWeight_" + this.stamp + ".csv");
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
                csvWriter.write(DateConverter.dateToDBDateStr(weightList.get(i).getDate()));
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

    public boolean exportBodyMeasures(DocumentFile dir, Profile profile) {
        try {
            CsvWriter csvWriter = newWriter(dir, "EF_" + safeName(profile) + "_BodyMeasures_" + this.stamp + ".csv");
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

    public boolean exportCardio(DocumentFile dir, Profile profile) {
        try {
            CsvWriter csvWriter = newWriter(dir, "EF_" + safeName(profile) + "_Cardio_" + this.stamp + ".csv");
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
                csvWriter.write(DateConverter.dateToDBDateStr(allCardioRecordsByProfile.get(i).getDate()));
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

    public boolean exportExercise(DocumentFile dir, Profile profile) {
        try {
            CsvWriter csvWriter = newWriter(dir, "EF_" + safeName(profile) + "_Exercises_" + this.stamp + ".csv");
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

    /** Outcome of an import: rows added, and rows skipped because they were already there. */
    public static final class ImportResult {
        public int imported;
        public int duplicates;
    }

    private static final int ROW_IMPORTED = 1;
    private static final int ROW_DUPLICATE = 0;
    private static final int ROW_IGNORED = -1;

    /**
     * Imports CSV files exported by the app (any of its files, in any order).
     * Exercise files are read first so that records can find their exercise's type.
     * Rows already in the database are skipped, so importing the same files twice is harmless.
     * Returns null if nothing could be read.
     */
    public ImportResult importDatabase(List<Uri> uris, Profile profile) {
        ImportResult result = new ImportResult();
        boolean anyRead = false;
        for (int pass = 0; pass < 2; pass++) {
            for (Uri uri : uris) {
                try (InputStream in = this.mContext.getContentResolver().openInputStream(uri)) {
                    if (in == null) continue;
                    CsvReader csvReader = new CsvReader(in, ',', Charset.forName("UTF-8"));
                    try {
                        if (!csvReader.readHeaders()) continue;
                        anyRead = true;
                        while (csvReader.readRecord()) {
                            String table = csvReader.get(TABLE_HEAD);
                            boolean isMachine = DAOMachine.TABLE_NAME.equals(table);
                            if ((pass == 0) != isMachine) continue;
                            try {
                                int outcome = importRow(csvReader, table, profile);
                                if (outcome == ROW_IMPORTED) result.imported++;
                                else if (outcome == ROW_DUPLICATE) result.duplicates++;
                            } catch (Exception e) {
                                Log.w("CVSManager", "Skipping bad row in " + uri, e);
                            }
                        }
                    } finally {
                        csvReader.close();
                    }
                } catch (IOException | RuntimeException e) {
                    Log.w("CVSManager", "Cannot read " + uri, e);
                }
            }
        }
        return anyRead ? result : null;
    }

    private boolean exists(String sql, String... args) {
        try (android.database.Cursor c = DatabaseHelper.getInstance(this.mContext).getReadableDatabase().rawQuery(sql, args)) {
            return c.moveToFirst() && c.getInt(0) > 0;
        }
    }

    private boolean measureExists(Date date, int bodyPart, float value, long profileId) {
        return exists("SELECT COUNT(*) FROM " + DAOBodyMeasure.TABLE_NAME + " WHERE date=? AND " + DAOBodyMeasure.BODYPART_KEY
                        + "=? AND ABS(" + DAOBodyMeasure.MEASURE + "-?)<0.001 AND profil_id=?",
                DateConverter.dateToDBDateStr(date), String.valueOf(bodyPart), String.valueOf(value), String.valueOf(profileId));
    }

    private boolean cardioExists(Date date, String exercise, float distance, long duration, Profile profile) {
        return exists("SELECT COUNT(*) FROM " + DAORecord.TABLE_NAME + " WHERE date=? AND machine=? AND profil_id=?"
                        + " AND ABS(IFNULL(distance,0)-?)<0.001 AND CAST(IFNULL(duration,0) AS INTEGER)=?",
                DateConverter.dateToDBDateStr(date), exercise, String.valueOf(profile.getId()),
                String.valueOf(distance), String.valueOf(duration));
    }

    private int importRow(CsvReader csv, String table, Profile profile) throws IOException, ParseException {
        // Dates are stored as GMT midnight (see DateConverter): parse them the same way.
        SimpleDateFormat dbDate = new SimpleDateFormat(DAOUtils.DATE_FORMAT, Locale.US);
        dbDate.setTimeZone(java.util.TimeZone.getTimeZone("GMT"));
        if (DAORecord.TABLE_NAME.equals(table)) {
            Date date = dbDate.parse(csv.get("date"));
            String exercise = csv.get(DAORecord.EXERCISE);
            DAOMachine daoMachine = new DAOMachine(this.mContext);
            Machine machine = daoMachine.getMachine(exercise);
            boolean cardio = machine != null ? machine.getType() != 0 : csv.getIndex("distance") >= 0;
            if (!cardio) {
                int sets = Integer.parseInt(csv.get(DAORecord.SERIE));
                int reps = Integer.parseInt(csv.get(DAORecord.REPETITION));
                float weight = Float.parseFloat(csv.get("poids"));
                if (exists("SELECT COUNT(*) FROM " + DAORecord.TABLE_NAME + " WHERE date=? AND machine=? AND profil_id=?"
                                + " AND serie=? AND repetition=? AND ABS(poids-?)<0.001",
                        DateConverter.dateToDBDateStr(date), exercise, String.valueOf(profile.getId()),
                        String.valueOf(sets), String.valueOf(reps), String.valueOf(weight))) {
                    return ROW_DUPLICATE;
                }
                DAOFonte daoFonte = new DAOFonte(this.mContext);
                daoFonte.open();
                String unit = csv.get("unit");
                daoFonte.addBodyBuildingRecord(date, exercise, sets, reps, weight, profile,
                        unit.isEmpty() ? 0 : Integer.parseInt(unit), csv.get("notes"), csv.get(DAORecord.TIME));
                daoFonte.close();
            } else {
                float distance = Float.parseFloat(csv.get("distance"));
                long duration = Long.parseLong(csv.get("duration"));
                if (cardioExists(date, exercise, distance, duration, profile)) return ROW_DUPLICATE;
                DAOCardio daoCardio = new DAOCardio(this.mContext);
                daoCardio.open();
                daoCardio.addCardioRecord(date, csv.get(DAORecord.TIME), exercise, distance, duration, profile);
                daoCardio.close();
            }
            return ROW_IMPORTED;
        } else if (DAOOldCardio.TABLE_NAME.equals(table)) {
            Date date = dbDate.parse(csv.get("date"));
            String exercise = csv.get(DAOOldCardio.EXERCICE);
            float distance = Float.parseFloat(csv.get("distance"));
            long duration = Long.parseLong(csv.get("duration"));
            if (cardioExists(date, exercise, distance, duration, profile)) return ROW_DUPLICATE;
            DAOCardio daoCardio = new DAOCardio(this.mContext);
            daoCardio.open();
            daoCardio.addCardioRecord(date, "", exercise, distance, duration, profile);
            daoCardio.close();
            return ROW_IMPORTED;
        } else if (DAOWeight.TABLE_NAME.equals(table)) {
            // Legacy weight table: weights now live in body measures (body part 19 = weight).
            Date date = dbDate.parse(csv.get("date"));
            float weight = Float.parseFloat(csv.get("poids"));
            if (measureExists(date, 19, weight, profile.getId())) return ROW_DUPLICATE;
            DAOBodyMeasure daoBodyMeasure = new DAOBodyMeasure(this.mContext);
            daoBodyMeasure.open();
            daoBodyMeasure.addBodyMeasure(date, 19, weight, profile.getId());
            daoBodyMeasure.close();
            return ROW_IMPORTED;
        } else if (DAOBodyMeasure.TABLE_NAME.equals(table)) {
            Date date = DateConverter.DBDateStrToDate(csv.get("date"));
            int bodyPart = Integer.parseInt(csv.get(DAOBodyMeasure.BODYPART_KEY));
            float value = Float.parseFloat(csv.get(DAOBodyMeasure.MEASURE));
            if (measureExists(date, bodyPart, value, profile.getId())) return ROW_DUPLICATE;
            DAOBodyMeasure daoBodyMeasure = new DAOBodyMeasure(this.mContext);
            daoBodyMeasure.open();
            daoBodyMeasure.addBodyMeasure(date, bodyPart, value, profile.getId());
            daoBodyMeasure.close();
            return ROW_IMPORTED;
        } else if (DAOMachine.TABLE_NAME.equals(table)) {
            DAOMachine daoMachine = new DAOMachine(this.mContext);
            String name = csv.get("name");
            if (daoMachine.getMachine(name) != null) return ROW_DUPLICATE;
            daoMachine.addMachine(name, csv.get(DAOMachine.DESCRIPTION), Integer.parseInt(csv.get("type")),
                    "", Boolean.parseBoolean(csv.get(DAOMachine.FAVORITES)));
            String bodyParts = csv.get(DAOMachine.BODYPARTS);
            if (!bodyParts.isEmpty()) {
                Machine added = daoMachine.getMachine(name);
                if (added != null) {
                    added.setBodyParts(bodyParts);
                    daoMachine.updateMachine(added);
                }
            }
            return ROW_IMPORTED;
        }
        return ROW_IGNORED;
    }
}
