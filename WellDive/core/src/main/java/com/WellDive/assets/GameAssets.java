package com.WellDive.assets;

import com.badlogic.gdx.assets.AssetManager;

/** Central place for registering and loading shared game assets. */
public class GameAssets {
    private final AssetManager assetManager = new AssetManager();

    public void queueCommonAssets() {
        // Register textures, sounds, music, skins, and maps here.
    }

    public void finishLoading() {
        assetManager.finishLoading();
    }

    public AssetManager getAssetManager() {
        return assetManager;
    }

    public void dispose() {
        assetManager.dispose();
    }
}
