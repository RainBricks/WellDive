package com.WellDive.android;

import android.content.Intent;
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
                    String filePath = copyUriToCache(uri);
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

    private String copyUriToCache(Uri uri) throws Exception {
        InputStream inputStream = launcher.getContentResolver().openInputStream(uri);
        if (inputStream == null) throw new Exception("Can't open InputStream");

        File tempFile = new File(launcher.getCacheDir(), "upload_temp_image_" + System.currentTimeMillis() + ".png");
        FileOutputStream outputStream = new FileOutputStream(tempFile);

        byte[] buffer = new byte[1024];
        int bytesRead;
        while ((bytesRead = inputStream.read(buffer)) != -1) {
            outputStream.write(buffer, 0, bytesRead);
        }
        inputStream.close();
        outputStream.close();

        return tempFile.getAbsolutePath();
    }
}
