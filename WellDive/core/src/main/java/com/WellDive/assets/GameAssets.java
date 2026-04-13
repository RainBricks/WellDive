package com.WellDive.assets;

import com.WellDive.util.Constants;
import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;

/** Central place for registering and loading shared game assets. */
public class GameAssets {
    private final AssetManager assetManager = new AssetManager();

    public void queueCommonAssets() {
        // Register textures, sounds, music, skins, and maps here.
        assetManager.load(Constants.UI_SKIN_PATH, Skin.class);
    }

    public void finishLoading() {
        assetManager.finishLoading();
    }

    public AssetManager getAssetManager() {
        return assetManager;
    }

    public Skin getUiSkin() {
        return assetManager.get(Constants.UI_SKIN_PATH, Skin.class);
    }

    public void dispose() {
        assetManager.dispose();
    }
}
