package com.WellDive.assets;

import com.WellDive.game.GameConfig;
import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;

/** Central place for registering and loading shared game assets. */
public class GameAssets {
    private final AssetManager assetManager = new AssetManager();

    public void queueCommonAssets() {
        // Register textures, sounds, music, skins, and maps here.
        assetManager.load(GameConfig.SKIN_PATH, Skin.class);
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
