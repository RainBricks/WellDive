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
    private final ImagePicker imagePicker;

    public Main(ImagePicker imagePicker){
        super();
        this.imagePicker = imagePicker;
    }

    @Override
    public void create() {
        Box2D.init();
        batch = new SpriteBatch();
        font = new BitmapFont();
        setScreen(new LoginScreen(this));
    }

    public SpriteBatch getBatch() {
        return batch;
    }
    public ImagePicker getImagePicker() {
        return imagePicker;
    }


    @Override
    public void dispose() {
        super.dispose();
        GameAssets.getGameAssets().dispose();
        font.dispose();
        batch.dispose();
        HeartbeatManager.getHeartbeatManager().stop();
    }
}
