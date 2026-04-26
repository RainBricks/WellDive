package com.WellDive.screens;

import com.WellDive.Main;
import com.WellDive.input.InputHandler;
import com.WellDive.game.GameWorld;
import com.WellDive.ui.EndScreenOverlay;
import com.WellDive.ui.Hud;
import com.WellDive.ui.TouchControl;
import com.WellDive.ui.MinimapRenderer;
import com.WellDive.util.Constants;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;

public class GameScreen extends BaseScreen {

    private final InputHandler inputHandler = new InputHandler();
    private final TouchControl touchControl = new TouchControl();
    private final Hud hud = new Hud();
    private final OrthographicCamera uiCamera = new OrthographicCamera();
    private final MinimapRenderer minimapRenderer = new MinimapRenderer();

    private final GameWorld world;
    private final EndScreenOverlay endScreenOverlay;

    public GameScreen(Main game) {
        super(game);
        this.world = new GameWorld(touchControl, game.getBatch());
        AssetManager assetManager = game.getAssets().getAssetManager();
        Skin skin = assetManager.get(Constants.LOGIN_UI_SKIN_PATH, Skin.class);
        this.endScreenOverlay = new EndScreenOverlay(game.getBatch(), skin, this::restartGame);
    }

    private void restartGame() {
        game.setScreen(new GameScreen(game));
        dispose();
    }

    @Override
    public void render(float delta) {
        if (!world.isGameOver()) {
            updateGameState(delta);
        }

        if (inputHandler.isBackJustPressed()) {
            game.setScreen(new MenuScreen(game));
            dispose();
            return;
        }

        beginFrame();

        // Render the game world
        world.render((OrthographicCamera) viewport.getCamera());

        // Render UI on top
        drawUi();

        if (world.isGameOver()) {
            if (!endScreenOverlay.isVisible()) {
                endScreenOverlay.show(world.getFinalScore());
            }
            endScreenOverlay.act(delta);
            endScreenOverlay.draw();
        }
    }

    private void updateGameState(float delta) {
        touchControl.update();
        world.update(delta);
    }

    @Override
    public void show() {
        resize(Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        Gdx.input.setInputProcessor(endScreenOverlay.getStage());
        Gdx.input.setCatchKey(Input.Keys.BACK, true);
    }

    @Override
    public void resize(int width, int height) {
        super.resize(width, height);
        uiCamera.setToOrtho(false, width, height);
        uiCamera.update();
        touchControl.resize(width, height);
        endScreenOverlay.resize(width, height);
    }

    @Override
    public void hide() {
        Gdx.input.setInputProcessor(null);
    }

    @Override
    public void dispose() {
        super.dispose();
        endScreenOverlay.dispose();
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
            world.getPlayerHealth().hp,
            world.getPlayerMana().mp,
            world.getPlayer().coins
        );
        if (!world.isGameOver()) {
            touchControl.draw(game.getBatch());
        }
        game.getBatch().end();

        // Draw Minimap
        if (!world.isGameOver()) {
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
}
