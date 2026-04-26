package com.WellDive.screens;

import com.WellDive.Main;
import com.WellDive.input.InputHandler;
import com.WellDive.game.GameWorld;
import com.WellDive.ui.EndScreenOverlay;
import com.WellDive.ui.Hud;
import com.WellDive.ui.TouchControl;
import com.WellDive.ui.MinimapRenderer;
import com.WellDive.ui.PauseScreenOverlay;
import com.WellDive.util.Constants;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputMultiplexer;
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
    private final PauseScreenOverlay pauseScreenOverlay;
    private boolean paused;

    public GameScreen(Main game) {
        super(game);
        this.world = new GameWorld(touchControl, game.getBatch());
        AssetManager assetManager = game.getAssets().getAssetManager();
        Skin skin = assetManager.get(Constants.LOGIN_UI_SKIN_PATH, Skin.class);
        this.endScreenOverlay = new EndScreenOverlay(game.getBatch(), skin, this::restartGame);
        this.pauseScreenOverlay = new PauseScreenOverlay(
            game.getBatch(),
            skin,
            this::showPauseScreen,
            this::hidePauseScreen,
            this::restartGame,
            this::returnToMainMenu
        );
    }

    private void restartGame() {
        game.setScreen(new GameScreen(game));
        dispose();
    }

    private void returnToMainMenu() {
        game.setScreen(new MenuScreen(game));
        dispose();
    }

    private void showPauseScreen() {
        if (world.isGameOver()) {
            return;
        }
        paused = true;
        pauseScreenOverlay.show();
    }

    private void hidePauseScreen() {
        paused = false;
        pauseScreenOverlay.hide();
    }

    @Override
    public void render(float delta) {
        if (!paused && !world.isGameOver()) {
            updateGameState(delta);
        }

        if (inputHandler.isBackJustPressed()) {
            if (paused) {
                hidePauseScreen();
            } else {
                showPauseScreen();
            }
        }

        beginFrame();

        // Render the game world
        world.render((OrthographicCamera) viewport.getCamera());

        // Render UI on top
        drawUi();

        pauseScreenOverlay.setPauseButtonVisible(!world.isGameOver());
        pauseScreenOverlay.act(delta);
        pauseScreenOverlay.draw();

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
        InputMultiplexer multiplexer = new InputMultiplexer();
        multiplexer.addProcessor(endScreenOverlay.getStage());
        multiplexer.addProcessor(pauseScreenOverlay.getStage());
        Gdx.input.setInputProcessor(multiplexer);
        Gdx.input.setCatchKey(Input.Keys.BACK, true);
    }

    @Override
    public void resize(int width, int height) {
        super.resize(width, height);
        uiCamera.setToOrtho(false, width, height);
        uiCamera.update();
        touchControl.resize(width, height);
        endScreenOverlay.resize(width, height);
        pauseScreenOverlay.resize(width, height);
    }

    @Override
    public void pause() {
        showPauseScreen();
    }

    @Override
    public void hide() {
        Gdx.input.setInputProcessor(null);
    }

    @Override
    public void dispose() {
        super.dispose();
        pauseScreenOverlay.dispose();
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
        if (!paused && !world.isGameOver()) {
            touchControl.draw(game.getBatch());
        }
        game.getBatch().end();

        // Draw Minimap
        if (!paused && !world.isGameOver()) {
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
