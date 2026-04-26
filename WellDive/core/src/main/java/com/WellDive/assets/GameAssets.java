package com.WellDive.assets;

import com.WellDive.util.Constants;
import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TmjMapLoader;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;

/** Central place for registering and loading shared game assets. */
public class GameAssets {
    private final AssetManager assetManager = new AssetManager();

    public void queueCommonAssets() {
        assetManager.load(Constants.LOGIN_UI_SKIN_PATH, Skin.class);
        assetManager.load(Constants.SETTINGS_ICON_PATH, Texture.class);
        assetManager.load(Constants.LEFT_HEART_PATH, Texture.class);
        assetManager.load(Constants.RIGHT_HEART_PATH, Texture.class);
        assetManager.load(Constants.JUMP_HEART_PATH, Texture.class);
    }

    public void finishLoading() {
        assetManager.finishLoading();
    }

    public Skin getUiSkin() {
        return assetManager.get(Constants.LOGIN_UI_SKIN_PATH, Skin.class);
    }

    public Texture getSettingsIcon() {
        return assetManager.get(Constants.SETTINGS_ICON_PATH, Texture.class);
    }

    public Texture getLeftHeartTexture() {
        return assetManager.get(Constants.LEFT_HEART_PATH, Texture.class);
    }

    public Texture getRightHeartTexture() {
        return assetManager.get(Constants.RIGHT_HEART_PATH, Texture.class);
    }

    public Texture getJumpHeartTexture() {
        return assetManager.get(Constants.JUMP_HEART_PATH, Texture.class);
    }

    /** Maps are mutable during gameplay, so each GameWorld gets a fresh instance. */
    public TiledMap loadMap(String path) {
        return new TmjMapLoader().load(path);
    }

    public void dispose() {
        assetManager.dispose();
    }
}
