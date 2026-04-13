package com.WellDive.screens;

import com.WellDive.Main;
import com.WellDive.game.GameConfig;
import com.WellDive.util.Constants;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;

public abstract class BaseScreen extends ScreenAdapter {
    protected final Main game;
    protected final Viewport viewport;

    protected BaseScreen(Main game) {
        this.game = game;
        this.viewport = new FitViewport(GameConfig.WORLD_WIDTH, GameConfig.WORLD_HEIGHT);
    }

    protected void beginFrame() {
        ScreenUtils.clear(
            Constants.CLEAR_RED,
            Constants.CLEAR_GREEN,
            Constants.CLEAR_BLUE,
            1f
        );
        viewport.apply();
        game.getBatch().setProjectionMatrix(viewport.getCamera().combined);
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
    }
}
