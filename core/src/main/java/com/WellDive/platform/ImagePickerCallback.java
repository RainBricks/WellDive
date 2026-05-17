package com.WellDive.platform;

public interface ImagePickerCallback {
    void onImagePicked(String absoluteFilePath);
    void onCanceled();
}
