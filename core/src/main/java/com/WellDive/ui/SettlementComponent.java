package com.WellDive.ui;

import com.WellDive.Main;
import com.WellDive.assets.GameAssets;
import com.WellDive.net.NetworkManager;
import com.WellDive.util.Constants;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.JsonReader;
import com.badlogic.gdx.utils.JsonValue;

public class SettlementComponent {

    private final EndScreenOverlay overlay;
    private boolean isShown;

    public SettlementComponent(Main game, Runnable onRestart, Runnable onMainMenu) {
        Skin skin = GameAssets.getGameAssets().getUiSkin();
        this.overlay = new EndScreenOverlay(game.getBatch(), skin, onRestart, onMainMenu);
    }

    public void showLoading(int finalScore, boolean isComplete) {
        if (!isShown) {
            overlay.show(finalScore, isComplete);
            isShown = true;
        }
        overlay.showLeaderboardStatus("UPLOADING...");
    }

    public void showError(String errorMessage) {
        overlay.showLeaderboardStatus(errorMessage);
    }

    public void processAndShowLeaderboard(String leaderboardJson) {
        try {
            Array<EndScreenOverlay.LeaderboardEntry> entries = parseLeaderboard(leaderboardJson);
            overlay.showLeaderboard(entries);
            downloadMissingLeaderboardAvatars(entries);
        } catch (Exception e) {
            Gdx.app.error("SettlementComponent", "Failed to parse leaderboard", e);
            showError("SERVER DATA ERROR");
        }
    }


    public void render(float delta) {
        if (isShown) {
            overlay.act(delta);
            overlay.draw();
        }
    }

    public void resize(int width, int height) {
        overlay.resize(width, height);
    }

    public void dispose() {
        overlay.dispose();
    }

    public Stage getStage() {
        return overlay.getStage();
    }

    public boolean isVisible() {
        return overlay.isVisible();
    }


    private Array<EndScreenOverlay.LeaderboardEntry> parseLeaderboard(String response) {
        Array<EndScreenOverlay.LeaderboardEntry> entries = new Array<>();
        if (response == null || response.trim().isEmpty()) return entries;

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
        return (value == null || value.isNull()) ? defaultValue : value.asString();
    }

    private int getInt(JsonValue data, String fieldName, int defaultValue) {
        JsonValue value = data.get(fieldName);
        return (value == null || value.isNull()) ? defaultValue : value.asInt();
    }

    private void downloadMissingLeaderboardAvatars(Array<EndScreenOverlay.LeaderboardEntry> entries) {
        for (EndScreenOverlay.LeaderboardEntry entry : entries) {
            String avatarName = EndScreenOverlay.getAvatarName(entry.userEmail);
            if (avatarName.isEmpty()) continue;

            FileHandle avatarFile = Gdx.files.local(Constants.LOCAL_AVATAR_PATH + "/" + avatarName);
            if (avatarFile.exists()) continue;

            NetworkManager.downloadAvatar(avatarName, new NetworkManager.NetworkCallback() {
                @Override
                public void onSuccess(String response) {
                    overlay.showLeaderboard(entries);
                }
                @Override
                public void onFailure(String errorMessage) {
                    Gdx.app.error("SettlementComponent", "Avatar download failed" + errorMessage);
                }
            });
        }
    }
}
