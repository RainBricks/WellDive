package com.WellDive.screens;

import com.WellDive.Main;
import com.WellDive.assets.GameAssets;
import com.WellDive.ecs.components.types.MapName;
import com.WellDive.ecs.components.types.PlayerName;
import com.WellDive.game.GameWorld;
import com.WellDive.net.NetworkManager;
import com.WellDive.storage.UserDataManager;
import com.WellDive.ui.Hud;
import com.WellDive.ui.TouchControl;
import com.WellDive.ui.MinimapRenderer;
import com.WellDive.ui.PauseScreenOverlay;
import com.WellDive.ui.SettlementComponent;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;

public class GameScreen extends BaseScreen {

    private final TouchControl touchControl;
    private final Hud hud = new Hud();
    private final OrthographicCamera uiCamera = new OrthographicCamera();
    private final MinimapRenderer minimapRenderer = new MinimapRenderer();

    private final GameWorld world;
    private final PauseScreenOverlay pauseScreenOverlay;
    private final SettlementComponent settlementComponent;

    private boolean paused;
    private boolean isSettlementTriggered;

    private final MapName mapName;
    private final PlayerName playerName;

    public GameScreen(Main game, MapName mapName, PlayerName playerName) {
        super(game);
        this.mapName = mapName;
        this.playerName = playerName;

        this.touchControl = new TouchControl();
        this.world = new GameWorld(touchControl, game.getBatch(), mapName, playerName);
        Skin skin = GameAssets.getGameAssets().getUiSkin();

        this.settlementComponent = new SettlementComponent(game, this::restartGame, this::returnToMainMenu);

        this.pauseScreenOverlay = new PauseScreenOverlay(
            game.getBatch(), skin,
            this::showPauseScreen, this::hidePauseScreen,
            this::restartGame, this::returnToMainMenu
        );
    }

    private void restartGame() {
        dispose();
        game.setScreen(new GameScreen(game, mapName, playerName));
    }

    private void returnToMainMenu() {
        game.setScreen(new MenuScreen(game));
        dispose();
    }

    private void showPauseScreen() {
        GameAssets.getGameAssets().getGameBackgroundMusic().pause();
        if (world.isGameOver()) return;
        paused = true;
        pauseScreenOverlay.show();
    }

    private void hidePauseScreen() {
        GameAssets.getGameAssets().getGameBackgroundMusic().play();
        paused = false;
        pauseScreenOverlay.hide();
    }

    @Override
    public void render(float delta) {
        if (!paused && !world.isGameOver()) {
            updateGameState(delta);
        }

        beginFrame();

        world.render((OrthographicCamera) viewport.getCamera());

        drawUi();

        pauseScreenOverlay.setPauseButtonVisible(!world.isGameOver());
        pauseScreenOverlay.act(delta);
        pauseScreenOverlay.draw();

        if (world.isGameOver()) {
            if (!isSettlementTriggered) {
                triggerSettlement();
            }
            settlementComponent.render(delta);
        }
    }

    private void triggerSettlement() {
        isSettlementTriggered = true;

        settlementComponent.showLoading(world.getFinalScore(), world.isLevelComplete());

        String email = UserDataManager.getUserDataManager().getEmail();
        if (email == null || email.isEmpty()) {
            settlementComponent.showError("LOGIN REQUIRED");
            return;
        }

        NetworkManager.RunStatisticsData data = new NetworkManager.RunStatisticsData();
        data.email = email;
        data.mapId = mapName.getMapId();
        data.clearTime = world.getFinalClearTime();
        data.finalScore = world.getFinalScore();
        data.finalKills = world.getFinalKills();
        data.levelComplete = world.isLevelComplete();
        data.achievements = world.getFinalAchievements();

        NetworkManager.submitFullRunData(data, (isSuccess, leaderboardJson, errorMessage) -> {
            if (isSuccess) {
                settlementComponent.processAndShowLeaderboard(leaderboardJson);
            } else {
                settlementComponent.showError(errorMessage);
            }
        });
    }

    private void updateGameState(float delta) {
        touchControl.update();
        world.update(delta);
    }

    @Override
    public void show() {
        resize(Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        InputMultiplexer multiplexer = new InputMultiplexer();

        multiplexer.addProcessor(settlementComponent.getStage());
        multiplexer.addProcessor(pauseScreenOverlay.getStage());
        multiplexer.addProcessor(touchControl.getStage());
        multiplexer.addProcessor(new InputAdapter() {
            @Override
            public boolean keyDown(int keycode) {
                if (keycode == Input.Keys.BACK || keycode == Input.Keys.ESCAPE) {
                    if (paused) hidePauseScreen();
                    else showPauseScreen();
                    return true;
                }
                return false;
            }
        });

        Gdx.input.setInputProcessor(multiplexer);
        Gdx.input.setCatchKey(Input.Keys.BACK, true);

        GameAssets.getGameAssets().getGameBackgroundMusic().setVolume(UserDataManager.getUserDataManager().getVolume());
        GameAssets.getGameAssets().getGameBackgroundMusic().play();
    }

    @Override
    public void resize(int width, int height) {
        super.resize(width, height);
        uiCamera.setToOrtho(false, width, height);
        uiCamera.update();
        touchControl.resize(width, height);
        pauseScreenOverlay.resize(width, height);
        settlementComponent.resize(width, height);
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
        settlementComponent.dispose();
        hud.dispose();
        minimapRenderer.dispose();
        touchControl.dispose();
        world.dispose();
        GameAssets.getGameAssets().getGameBackgroundMusic().stop();
    }

    private void drawUi() {
        game.getBatch().setProjectionMatrix(uiCamera.combined);
        game.getBatch().begin();
        hud.draw(
            game.getBatch(),
            uiCamera.viewportWidth, uiCamera.viewportHeight,
            world.getPlayerHealth().hp, world.getPlayerMana().mp, world.getPlayer().coins
        );
        game.getBatch().end();

        if (!paused && !world.isGameOver()) {
            touchControl.draw();
            minimapRenderer.draw(
                uiCamera, (OrthographicCamera) viewport.getCamera(),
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
