package com.WellDive;

import com.WellDive.assets.GameAssets;
import com.WellDive.net.HeartbeatManager;
import com.WellDive.platform.ImagePicker;
import com.WellDive.screens.LoginScreen;
import com.badlogic.gdx.Game;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.physics.box2d.Box2D;

/** Shared application entry point for all platforms. */
public class Main extends Game {
    private SpriteBatch batch;
    private BitmapFont font;
    private GameAssets assets;
    private final ImagePicker imagePicker;
    private final HeartbeatManager heartbeatManager;

    public Main(ImagePicker imagePicker){
        super();
        this.imagePicker = imagePicker;
        heartbeatManager = new HeartbeatManager();
    }

    @Override
    public void create() {
        Box2D.init();
        batch = new SpriteBatch();
        font = new BitmapFont();
        assets = new GameAssets();
        assets.loadTemplates();
        assets.queueCommonAssets();
        assets.finishLoading();
        setScreen(new LoginScreen(this));
    }

    public SpriteBatch getBatch() {
        return batch;
    }

    public BitmapFont getFont() {
        return font;
    }

    public GameAssets getAssets() {
        return assets;
    }
    public ImagePicker getImagePicker() {
        return imagePicker;
    }

    public HeartbeatManager getHeartbeatManager() {
        return heartbeatManager;
    }

    @Override
    public void dispose() {
        super.dispose();
        assets.dispose();
        font.dispose();
        batch.dispose();
        if(heartbeatManager != null){
            heartbeatManager.stop();
        }
    }
}
