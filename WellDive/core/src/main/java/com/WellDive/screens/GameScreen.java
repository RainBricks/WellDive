package com.WellDive.screens;

import com.WellDive.Main;
import com.WellDive.input.InputHandler;
import com.WellDive.game.GameWorld;
import com.WellDive.ui.Hud;
import com.WellDive.ui.TouchControl;
import com.WellDive.ui.MinimapRenderer;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.OrthographicCamera;

public class GameScreen extends BaseScreen {

    private final InputHandler inputHandler = new InputHandler();
    private final TouchControl touchControl = new TouchControl();
    private final Hud hud = new Hud();
    private final OrthographicCamera uiCamera = new OrthographicCamera();
    private final MinimapRenderer minimapRenderer = new MinimapRenderer();

    private final GameWorld world;

    public GameScreen(Main game) {
        super(game);
        this.world = new GameWorld(touchControl, game.getBatch());
    }

    private boolean shouldRestart() {
        return world.getPlayerStats().hp <= 0;
    }

    @Override
    public void render(float delta) {
        updateGameState(delta);

        if (shouldRestart()) {
            game.setScreen(new GameScreen(game));
            return;
        }

        if (inputHandler.isBackJustPressed()) {
            game.setScreen(new MenuScreen(game));
            return;
        }

        beginFrame();

        // Render the game world
        world.render((OrthographicCamera) viewport.getCamera());

        // Render UI on top
        drawUi();
    }

    private void updateGameState(float delta) {
        touchControl.update();
        world.update(delta);
    }

    @Override
    public void show() {
        resize(Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
    }

    @Override
    public void resize(int width, int height) {
        super.resize(width, height);
        uiCamera.setToOrtho(false, width, height);
        uiCamera.update();
        touchControl.resize(width, height);
    }

    @Override
    public void dispose() {
        super.dispose();
        hud.dispose();
        minimapRenderer.dispose();
        touchControl.dispose();
        world.dispose();
    }

    private void drawUi() {
        // Draw HUD and Touch Controls
        game.getBatch().setProjectionMatrix(uiCamera.combined);
        game.getBatch().begin();
        hud.draw(
            game.getBatch(),
            uiCamera.viewportWidth,
            uiCamera.viewportHeight,
            world.getPlayerStats().hp,
            world.getPlayerStats().mp,
            world.getPlayerStats().coins
        );
        touchControl.draw(game.getBatch());
        game.getBatch().end();

        // Draw Minimap
        minimapRenderer.draw(
            uiCamera,
            (OrthographicCamera) viewport.getCamera(),
            world.getMapSystem().getMapMetrics().mapPixelWidth,
            world.getMapSystem().getMapMetrics().mapPixelHeight,
            world.getMapSystem().getUnbreakableLayer(),
            world.getMapSystem().getBreakableLayer(),
            world.getPlayerBounds(),
            world.getMinimapGemBounds(),
            world.getMinimapAntBounds()
        );
    }
}
