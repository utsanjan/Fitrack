package com.easyfitness.utils;

import android.app.Activity;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.media.ThumbnailUtils;
import android.net.Uri;
import android.util.Log;
import android.widget.ImageView;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.PickVisualMediaRequest;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.core.content.FileProvider;
import androidx.fragment.app.Fragment;
import com.easyfitness.R;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.theartofdev.edmodo.cropper.CropImage;
import com.theartofdev.edmodo.cropper.CropImageView;
import java.io.File;
import java.io.FileOutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * Photos for the profile and for exercises.
 *
 * Camera and gallery go through the system (TakePicture with a FileProvider URI, and the Photo Picker),
 * so no storage or camera permission is needed. The chosen image is then cropped and saved in the
 * app's private storage (files/images), whose absolute path is what the database keeps.
 */
public class ImageUtil {
    private static final String IMAGES_DIR = "images";

    public interface OnDeleteImageListener {
        void onDeleteImage(ImageUtil imageUtil);
    }

    public interface OnImageReadyListener {
        /** @param path absolute path of the cropped image, already thumbnailed. */
        void onImageReady(String path);
    }

    private ImageView imgView;
    private Fragment host;
    private OnDeleteImageListener mDeleteImageListener;
    private OnImageReadyListener mImageReadyListener;
    private ActivityResultLauncher<Uri> takePicture;
    private ActivityResultLauncher<PickVisualMediaRequest> pickMedia;
    private ActivityResultLauncher<android.content.Intent> crop;
    private Uri pendingCaptureUri;

    /** For the static-style helpers (thumbnails) only. */
    public ImageUtil() {
    }

    /**
     * Must be created before the fragment is started, i.e. from a field initializer or onCreate,
     * because it registers activity-result launchers.
     */
    public ImageUtil(Fragment fragment) {
        this.host = fragment;
        this.takePicture = fragment.registerForActivityResult(new ActivityResultContracts.TakePicture(), ok -> {
            if (Boolean.TRUE.equals(ok) && pendingCaptureUri != null) startCrop(pendingCaptureUri);
        });
        this.pickMedia = fragment.registerForActivityResult(new ActivityResultContracts.PickVisualMedia(), uri -> {
            if (uri != null) startCrop(uri);
        });
        this.crop = fragment.registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
            if (result.getResultCode() != Activity.RESULT_OK) return;
            CropImage.ActivityResult cropResult = CropImage.getActivityResult(result.getData());
            if (cropResult == null || cropResult.getUri() == null || cropResult.getUri().getPath() == null) return;
            String path = cropResult.getUri().getPath();
            saveThumb(path);
            if (imgView != null) setPic(imgView, path);
            if (mImageReadyListener != null) mImageReadyListener.onImageReady(path);
        });
    }

    public static File imagesDir(Context context) {
        File dir = new File(context.getFilesDir(), IMAGES_DIR);
        if (!dir.exists()) dir.mkdirs();
        return dir;
    }

    /** Deletes an image (and its thumbnail) if it is one of ours, i.e. inside {@link #imagesDir}. */
    public static void deleteOwnedImage(Context context, String path) {
        if (context == null || path == null || path.isEmpty()) return;
        File file = new File(path);
        try {
            if (!file.getCanonicalPath().startsWith(imagesDir(context).getCanonicalPath() + File.separator)) return;
        } catch (java.io.IOException e) {
            return;
        }
        file.delete();
        String name = file.getName();
        int dot = name.lastIndexOf('.');
        new File(file.getParentFile(), ".thumb/" + (dot > 0 ? name.substring(0, dot) : name) + "_TH.jpg").delete();
    }

    /**
     * Deletes images in {@link #imagesDir} that no profile or exercise refers to any more
     * (replaced, removed, discarded edits, deleted exercises or profiles), and their thumbnails.
     * Run at startup, when no edit is in progress.
     */
    public static void deleteUnusedImages(Context context) {
        File dir = imagesDir(context);
        File[] files = dir.listFiles();
        if (files == null) return;
        java.util.Set<String> used = new java.util.HashSet<>();
        android.database.sqlite.SQLiteDatabase db = com.easyfitness.DAO.DatabaseHelper.getInstance(context).getReadableDatabase();
        for (String sql : new String[]{"SELECT photo FROM EFprofil", "SELECT picture FROM EFmachines"}) {
            try (android.database.Cursor c = db.rawQuery(sql, null)) {
                while (c.moveToNext()) {
                    if (!c.isNull(0)) used.add(new File(c.getString(0)).getName());
                }
            } catch (RuntimeException e) {
                Log.w("ImageUtil", "Cannot list used images", e);
                return; // never delete when unsure
            }
        }
        for (File f : files) {
            if (f.isFile() && !used.contains(f.getName())) f.delete();
        }
        File[] thumbs = new File(dir, ".thumb").listFiles();
        if (thumbs == null) return;
        for (File t : thumbs) {
            String name = t.getName();
            String base = name.endsWith("_TH.jpg") ? name.substring(0, name.length() - "_TH.jpg".length()) : name;
            if (!new File(dir, base + ".jpg").exists()) t.delete();
        }
    }

    private void startCrop(Uri source) {
        Context ctx = host.getContext();
        if (ctx == null) return;
        String name = "IMG_" + new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(new Date()) + ".jpg";
        Uri output = Uri.fromFile(new File(imagesDir(ctx), name));
        crop.launch(CropImage.activity(source)
                .setGuidelines(CropImageView.Guidelines.ON)
                .setOutputUri(output)
                .setOutputCompressFormat(Bitmap.CompressFormat.JPEG)
                .setOutputCompressQuality(90)
                .setRequestedSize(1600, 1600, CropImageView.RequestSizeOptions.RESIZE_INSIDE)
                .setActivityTitle(ctx.getString(R.string.crop_image_activity_title))
                .getIntent(ctx));
    }

    private void launchCamera() {
        Context ctx = host.requireContext();
        File dir = new File(ctx.getCacheDir(), "camera");
        if (!dir.exists()) dir.mkdirs();
        File capture = new File(dir, "capture.jpg");
        pendingCaptureUri = FileProvider.getUriForFile(ctx, ctx.getPackageName() + ".provider", capture);
        try {
            takePicture.launch(pendingCaptureUri);
        } catch (android.content.ActivityNotFoundException e) {
            AppToast.errorToast(host.getActivity(), ctx.getString(R.string.no_camera_app), 0, AppToast.LENGTH_LONG);
        }
    }

    private void launchGallery() {
        pickMedia.launch(new PickVisualMediaRequest.Builder()
                .setMediaType(ActivityResultContracts.PickVisualMedia.ImageOnly.INSTANCE)
                .build());
    }

    public static void setThumb(ImageView imageView, String str) {
        if (str == null || str.isEmpty()) return;
        try {
            File file = new File(str);
            if (!file.exists() || file.isDirectory()) return;
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inJustDecodeBounds = true;
            BitmapFactory.decodeFile(str, options);
            options.inJustDecodeBounds = false;
            options.inSampleSize = Math.max(1, options.outWidth / 128);
            Bitmap bitmap = BitmapFactory.decodeFile(str, options);
            if (bitmap == null) return;
            imageView.setImageBitmap(ExifUtil.rotateBitmap(str, bitmap));
            imageView.setScaleType(ImageView.ScaleType.CENTER_CROP);
        } catch (Exception e) {
            Log.w("ImageUtil", "setThumb", e);
        }
    }

    public static String saveThumb(String str) {
        if (str == null || str.isEmpty() || !new File(str).exists()) return null;
        try {
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inJustDecodeBounds = true;
            BitmapFactory.decodeFile(str, options);
            if (options.outWidth <= 0 || options.outHeight <= 0) return null;
            float ratio = (float) options.outWidth / options.outHeight;
            options.inJustDecodeBounds = false;
            options.inSampleSize = Math.max(1, Math.min(options.outWidth, options.outHeight) / 256);
            Bitmap decoded = BitmapFactory.decodeFile(str, options);
            if (decoded == null) return null;
            Bitmap thumb = ThumbnailUtils.extractThumbnail(ExifUtil.rotateBitmap(str, decoded), 128, Math.max(1, (int) (128.0f / ratio)));
            String name = str.substring(str.lastIndexOf('/') + 1, str.lastIndexOf('.'));
            File thumbDir = new File(str.substring(0, str.lastIndexOf('/')) + "/.thumb/");
            if (!thumbDir.exists()) thumbDir.mkdirs();
            String thumbPath = thumbDir.getPath() + "/" + name + "_TH.jpg";
            try (FileOutputStream out = new FileOutputStream(thumbPath)) {
                thumb.compress(Bitmap.CompressFormat.JPEG, 80, out);
            }
            return thumbPath;
        } catch (Exception e) {
            Log.e("ImageUtil", "saveThumb", e);
            return null;
        }
    }

    public static void setPic(ImageView imageView, String str) {
        if (str == null || str.isEmpty()) return;
        try {
            File file = new File(str);
            if (!file.exists() || file.isDirectory()) return;
            int width = imageView.getWidth();
            if (width == 0) width = imageView.getMeasuredWidth();
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inJustDecodeBounds = true;
            BitmapFactory.decodeFile(str, options);
            options.inJustDecodeBounds = false;
            options.inSampleSize = width > 0 ? Math.max(1, options.outWidth / width) : 1;
            Bitmap bitmap = BitmapFactory.decodeFile(str, options);
            if (bitmap == null) return;
            imageView.setImageBitmap(ExifUtil.rotateBitmap(str, bitmap));
            imageView.setAdjustViewBounds(true);
            imageView.setScaleType(ImageView.ScaleType.CENTER_CROP);
        } catch (Exception e) {
            Log.w("ImageUtil", "setPic", e);
        }
    }

    public ImageView getView() {
        return this.imgView;
    }

    public void setView(ImageView imageView) {
        this.imgView = imageView;
    }

    public String getThumbPath(String str) {
        if (str == null || str.isEmpty() || str.lastIndexOf('.') < 0 || str.lastIndexOf('/') < 0) return null;
        String name = str.substring(str.lastIndexOf('/') + 1, str.lastIndexOf('.'));
        if (name.endsWith("_TH")) return str;
        String thumbPath = str.substring(0, str.lastIndexOf('/')) + "/.thumb/" + name + "_TH.jpg";
        return new File(thumbPath).exists() ? thumbPath : saveThumb(str);
    }

    public void setOnDeleteImageListener(OnDeleteImageListener onDeleteImageListener) {
        this.mDeleteImageListener = onDeleteImageListener;
    }

    public void setOnImageReadyListener(OnImageReadyListener listener) {
        this.mImageReadyListener = listener;
    }

    /** Camera / Gallery / Remove. "Remove" is only offered when {@code hasImage}. */
    public void CreatePhotoSourceDialog(boolean hasImage) {
        Context ctx = host.requireContext();
        CharSequence[] items = hasImage
                ? new CharSequence[]{ctx.getString(R.string.camera), ctx.getString(R.string.gallery), ctx.getString(R.string.remove_image)}
                : new CharSequence[]{ctx.getString(R.string.camera), ctx.getString(R.string.gallery)};
        new MaterialAlertDialogBuilder(ctx)
                .setTitle(R.string.change_photo)
                .setItems(items, (dialog, which) -> {
                    if (which == 0) {
                        launchCamera();
                    } else if (which == 1) {
                        launchGallery();
                    } else if (which == 2 && mDeleteImageListener != null) {
                        mDeleteImageListener.onDeleteImage(this);
                    }
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }
}
