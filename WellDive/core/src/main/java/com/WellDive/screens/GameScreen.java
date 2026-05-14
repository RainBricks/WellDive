package com.WellDive.screens;

import com.WellDive.Main;
import com.WellDive.ecs.components.types.AchievementName;
import com.WellDive.ecs.components.types.MapName;
import com.WellDive.ecs.components.types.PlayerName;
import com.WellDive.input.InputHandler;
import com.WellDive.game.GameWorld;
import com.WellDive.net.NetworkManager;
import com.WellDive.storage.UserDataManager;
import com.WellDive.util.Constants;
import com.WellDive.ui.EndScreenOverlay;
import com.WellDive.ui.Hud;
import com.WellDive.ui.TouchControl;
import com.WellDive.ui.MinimapRenderer;
import com.WellDive.ui.PauseScreenOverlay;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.JsonReader;
import com.badlogic.gdx.utils.JsonValue;

public class GameScreen extends BaseScreen {

    private final InputHandler inputHandler = new InputHandler();
    private final TouchControl touchControl;
    private final Hud hud = new Hud();
    private final OrthographicCamera uiCamera = new OrthographicCamera();
    private final MinimapRenderer minimapRenderer = new MinimapRenderer();

    private final GameWorld world;
    private final EndScreenOverlay endScreenOverlay;
    private final PauseScreenOverlay pauseScreenOverlay;
    private boolean paused;
    private boolean runStatisticsSubmitted;
    private final MapName mapName;
    private final PlayerName playerName;

    public GameScreen(Main game, MapName mapName, PlayerName playerName) {
        super(game);
        this.mapName = mapName;
        this.playerName = playerName;

        this.touchControl = new TouchControl(game.getAssets());
        this.world = new GameWorld(game.getAssets(), touchControl, game.getBatch(), mapName, playerName);
        Skin skin = game.getAssets().getUiSkin();
        this.endScreenOverlay = new EndScreenOverlay(game.getBatch(), skin, this::restartGame, this::returnToMainMenu);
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
        game.setScreen(new GameScreen(game, mapName, playerName));
        dispose();
    }

    private void returnToMainMenu() {
        game.setScreen(new MenuScreen(game));
        dispose();
    }

    private void showPauseScreen() {
        game.getAssets().getGameBackgroundMusic().pause();
        if (world.isGameOver()) {
            return;
        }
        paused = true;
        pauseScreenOverlay.show();
    }

    private void hidePauseScreen() {
        game.getAssets().getGameBackgroundMusic().play();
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
                endScreenOverlay.show(world.getFinalScore(), world.isLevelComplete());
                submitRunStatistics();
            }
            endScreenOverlay.act(delta);
            endScreenOverlay.draw();
        }
    }

    private void updateGameState(float delta) {
        touchControl.update();
        world.update(delta);
    }

    private void submitRunStatistics() {
        if (runStatisticsSubmitted) {
            return;
        }
        runStatisticsSubmitted = true;

        try {
            String email = UserDataManager.getEmail();
            if (email == null || email.isEmpty()) {
                Gdx.app.error("GameScreen", "Cannot submit run statistics: missing user email");
                endScreenOverlay.showLeaderboardStatus("LOGIN REQUIRED");
                return;
            }

            int finalScore = world.getFinalScore();
            int finalKills = world.getFinalKills();
            int mapId = mapName.getMapId();
            double clearTime = world.getFinalClearTime();

            System.out.println("[DEBUG] Uploading run statistics");
            System.out.println("[DEBUG] email=" + email);
            System.out.println("[DEBUG] mapId=" + mapId);
            System.out.println("[DEBUG] clearTime=" + clearTime);
            System.out.println("[DEBUG] finalScore=" + finalScore);
            System.out.println("[DEBUG] finalKills=" + finalKills);

            NetworkManager.submitLevelRecord(email, mapId, clearTime, finalScore, new NetworkManager.NetworkCallback() {
                @Override
                public void onSuccess(String response) {
                    Gdx.app.log("GameScreen", "Level record submitted: " + response);
                    fetchLeaderboard(mapId);
                }

                @Override
                public void onFailure(String errorMessage) {
                    Gdx.app.error("GameScreen", "Failed to submit level record: " + errorMessage);
                    endScreenOverlay.showLeaderboardStatus("UPLOAD FAILED");
                }
            });

            NetworkManager.updateUserStats(email, mapId, finalKills, new NetworkManager.NetworkCallback() {
                @Override
                public void onSuccess(String response) {
                    Gdx.app.log("GameScreen", "User stats updated: " + response);
                }

                @Override
                public void onFailure(String errorMessage) {
                    Gdx.app.error("GameScreen", "Failed to update user stats: " + errorMessage);
                }
            });

            submitUnlockedAchievements(email);
        } catch (Exception e) {
            Gdx.app.error("GameScreen", "Unexpected error while submitting run statistics", e);
        }
    }

    private void submitUnlockedAchievements(String email) {
        Array<AchievementName> achievements = world.getFinalAchievements();
        Gdx.app.log("GameScreen", "Submitting achievements: " + achievements);

        for (AchievementName achievement : achievements) {
            NetworkManager.unlockAchievement(email, achievement.getStorageName(), new NetworkManager.NetworkCallback() {
                @Override
                public void onSuccess(String response) {
                    Gdx.app.log("GameScreen", "Achievement unlocked: " + achievement.getStorageName() + ", " + response);
                }

                @Override
                public void onFailure(String errorMessage) {
                    Gdx.app.error("GameScreen", "Failed to unlock achievement: " + achievement.getStorageName() + ", " + errorMessage);
                }
            });
        }
    }

    private void fetchLeaderboard(int mapId) {
        endScreenOverlay.showLeaderboardStatus("LOADING...");
        NetworkManager.leaderboard(mapId, new NetworkManager.NetworkCallback() {
            @Override
            public void onSuccess(String response) {
                try {
                    Array<EndScreenOverlay.LeaderboardEntry> entries = parseLeaderboard(response);
                    endScreenOverlay.showLeaderboard(entries);
                    downloadMissingLeaderboardAvatars(entries);
                } catch (Exception e) {
                    Gdx.app.error("GameScreen", "Error parsing leaderboard response: " + response, e);
                    endScreenOverlay.showLeaderboardStatus("SERVER ERROR");
                }
            }

            @Override
            public void onFailure(String errorMessage) {
                Gdx.app.error("GameScreen", "Failed to fetch leaderboard: " + errorMessage);
                endScreenOverlay.showLeaderboardStatus("NETWORK ERROR");
            }
        });
    }

    private Array<EndScreenOverlay.LeaderboardEntry> parseLeaderboard(String response) {
        Array<EndScreenOverlay.LeaderboardEntry> entries = new Array<>();
        if (response == null || response.trim().isEmpty()) {
            return entries;
        }

        JsonValue root = new JsonReader().parse(response);
        if (root.isArray()) {
            for (JsonValue row = root.child; row != null; row = row.next) {
                entries.add(parseLeaderboardEntry(row));
            }
        } else {
            entries.add(parseLeaderboardEntry(root));
        }
        return entries;
    }

    private EndScreenOverlay.LeaderboardEntry parseLeaderboardEntry(JsonValue row) {
        String userName = getText(row, "user_name", "Guest");
        String userEmail = getText(row, "user_email", "");
        int score = getInt(row, "score", 0);
        return new EndScreenOverlay.LeaderboardEntry(userName, userEmail, score);
    }

    private String getText(JsonValue data, String fieldName, String defaultValue) {
        JsonValue value = data.get(fieldName);
        if (value == null || value.isNull()) {
            return defaultValue;
        }
        return value.asString();
    }

    private int getInt(JsonValue data, String fieldName, int defaultValue) {
        JsonValue value = data.get(fieldName);
        if (value == null || value.isNull()) {
            return defaultValue;
        }
        return value.asInt();
    }

    private void downloadMissingLeaderboardAvatars(Array<EndScreenOverlay.LeaderboardEntry> entries) {
        for (EndScreenOverlay.LeaderboardEntry entry : entries) {
            String avatarName = EndScreenOverlay.getAvatarName(entry.userEmail);
            if (avatarName.isEmpty()) {
                continue;
            }

            FileHandle avatarFile = Gdx.files.local(Constants.LOCAL_AVATAR_PATH + "/" + avatarName);
            if (avatarFile.exists()) {
                continue;
            }

            NetworkManager.downloadAvatar(avatarName, new NetworkManager.NetworkCallback() {
                @Override
                public void onSuccess(String response) {
                    endScreenOverlay.showLeaderboard(entries);
                }

                @Override
                public void onFailure(String errorMessage) {
                    Gdx.app.error("GameScreen", "Failed to download leaderboard avatar: " + errorMessage);
                }
            });
        }
    }

    @Override
    public void show() {
        resize(Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        InputMultiplexer multiplexer = new InputMultiplexer();
        multiplexer.addProcessor(endScreenOverlay.getStage());
        multiplexer.addProcessor(pauseScreenOverlay.getStage());
        Gdx.input.setInputProcessor(multiplexer);
        Gdx.input.setCatchKey(Input.Keys.BACK, true);

        // BGM
        game.getAssets().getGameBackgroundMusic().setVolume(UserDataManager.getVolume());
        game.getAssets().getGameBackgroundMusic().play();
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
        game.getAssets().getGameBackgroundMusic().stop();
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
