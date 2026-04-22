package com.WellDive.android;

import android.content.Intent;
import android.os.Bundle;

import com.badlogic.gdx.backends.android.AndroidApplication;
import com.badlogic.gdx.backends.android.AndroidApplicationConfiguration;
import com.WellDive.Main;

/** Launches the Android application. */
public class AndroidLauncher extends AndroidApplication {

    private AndroidImagePicker imagePicker;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        AndroidApplicationConfiguration configuration = new AndroidApplicationConfiguration();

        imagePicker = new AndroidImagePicker(this);

        configuration.useImmersiveMode = true; // Recommended, but not required.

        initialize(new Main(imagePicker), configuration);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (imagePicker != null) {
            imagePicker.handleActivityResult(requestCode, resultCode, data);
        }
    }
}
