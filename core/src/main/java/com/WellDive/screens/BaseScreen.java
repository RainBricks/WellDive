package com.WellDive.screens;

import com.WellDive.Main;
import com.WellDive.util.Constants;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.ScreenViewport;

public abstract class BaseScreen extends ScreenAdapter {
    protected final Main game;
    protected final ScreenViewport viewport;

    protected BaseScreen(Main game) {
        this.game = game;
        this.viewport = new ScreenViewport();
    }

    @Override
    public final void render(float delta) {
        beginFrame();

        updateAndDraw(delta);
    }

    private void beginFrame() {
        ScreenUtils.clear(Constants.CLEAR_RED, Constants.CLEAR_GREEN, Constants.CLEAR_BLUE, 1f);
        viewport.apply();
        game.getBatch().setProjectionMatrix(viewport.getCamera().combined);
    }

    // For children classes
    protected abstract void updateAndDraw(float delta);


    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
    }
}
