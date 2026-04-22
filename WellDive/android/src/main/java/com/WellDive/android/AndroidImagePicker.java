package com.WellDive.android;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;

import com.badlogic.gdx.Gdx;
import com.WellDive.platform.ImagePicker;
import com.WellDive.platform.ImagePickerCallback;

public class AndroidImagePicker implements ImagePicker {

    public static final int PICK_IMAGE_REQUEST_CODE = 1001;

    private final AndroidLauncher launcher;
    private ImagePickerCallback currentCallback;

    public AndroidImagePicker(AndroidLauncher launcher) {
        this.launcher = launcher;
    }

    @Override
    public void pickImage(ImagePickerCallback callback) {
        this.currentCallback = callback;
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.setType("image/*");
        launcher.startActivityForResult(Intent.createChooser(intent, "Select a picture"), PICK_IMAGE_REQUEST_CODE);
    }

    public void handleActivityResult(int requestCode, int resultCode, Intent data) {
        if (requestCode == PICK_IMAGE_REQUEST_CODE) {
            if (resultCode == AndroidLauncher.RESULT_OK && data != null && data.getData() != null) {
                Uri uri = data.getData();
                try {
                    String filePath = compressAndSaveImage(uri);
                    Gdx.app.postRunnable(() -> {
                        if (currentCallback != null) currentCallback.onImagePicked(filePath);
                    });
                } catch (Exception e) {
                    System.out.println("AndroidImagePicker: " + e);
                    notifyCancel();
                }
            } else {
                notifyCancel();
            }
        }
    }

    private void notifyCancel() {
        Gdx.app.postRunnable(() -> {
            if (currentCallback != null) currentCallback.onCanceled();
        });
    }

    private String compressAndSaveImage(Uri uri) throws Exception {
        // Read file into memory
        InputStream input = launcher.getContentResolver().openInputStream(uri);
        if (input == null) throw new Exception("Can't open InputStream");

        Bitmap originalBitmap = BitmapFactory.decodeStream(input);
        input.close();

        if (originalBitmap == null) throw new Exception("Can't resolve picture");

        // Don't preserve Ratio, give a fixed ratio instead
        int targetWidth = 800;
        int targetHeight = 800;

        Bitmap finalBitmap = Bitmap.createScaledBitmap(originalBitmap, targetWidth, targetHeight, true);

        // Release file
        if (finalBitmap != originalBitmap) {
            originalBitmap.recycle();
        }

        File tempFile = new File(launcher.getCacheDir(), "compressed_avatar_" + System.currentTimeMillis() + ".jpg");
        FileOutputStream outputStream = new FileOutputStream(tempFile);

        finalBitmap.compress(Bitmap.CompressFormat.JPEG, 80, outputStream);

        outputStream.flush();
        outputStream.close();

        finalBitmap.recycle();

        return tempFile.getAbsolutePath();
    }
}
