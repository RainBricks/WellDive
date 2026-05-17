package com.WellDive.ui;

import com.WellDive.storage.UserDataManager;
import com.WellDive.util.Constants;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Label.LabelStyle;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.scenes.scene2d.ui.Value;
import com.badlogic.gdx.utils.Scaling;
import com.badlogic.gdx.utils.viewport.ScreenViewport;

/** Scene2D overlay shown when the current run is over. */
public class EndScreenOverlay {
    private final Stage stage;
    private final Table root;
    private final Skin skin;
    private final Label titleLabel;
    private final Label currentScoreLabel;
    private final Label bestScoreLabel;
    private final Table leaderboardRows;
    private final Array<Texture> rowAvatarTextures = new Array<>();

    public EndScreenOverlay(SpriteBatch batch, Skin skin, Runnable restartAction, Runnable menuAction) {
        this.stage = new Stage(new ScreenViewport(), batch);
        this.skin = skin;

        root = new Table();
        root.setFillParent(true);
        root.setVisible(false);

        Image dim = new Image(skin.getDrawable("dialogDim"));
        dim.setFillParent(true);
        dim.setTouchable(Touchable.disabled);
        stage.addActor(dim);
        stage.addActor(root);

        Table panel = new Table();
        panel.setBackground(skin.getDrawable("window"));
        panel.pad(30f, 34f, 30f, 34f);

        LabelStyle titleStyle = new LabelStyle(skin.get(LabelStyle.class));
        titleStyle.fontColor = Color.GREEN;
        titleLabel = new Label("", titleStyle);
        titleLabel.setAlignment(Align.center);
        titleLabel.setFontScale(3.2f);

        Label leaderboardLabel = new Label("LEADERBOARD", skin);
        leaderboardLabel.setAlignment(Align.center);
        leaderboardLabel.setFontScale(2.8f);

        Table scoreSummaryBox = new Table();
        scoreSummaryBox.setBackground(skin.getDrawable("button"));
        scoreSummaryBox.pad(8f, 14f, 8f, 14f);
        currentScoreLabel = createSummaryLabel("SCORE 0");
        bestScoreLabel = createSummaryLabel("BEST ...");
        scoreSummaryBox.add(currentScoreLabel).expandX().fillX().row();
        scoreSummaryBox.add(bestScoreLabel).expandX().fillX();

        Table headerRow = new Table();
        headerRow.add(createHeaderLabel("#", skin, Align.center)).width(Value.percentWidth(0.12f, headerRow));
        headerRow.add(createHeaderLabel("PLAYER", skin, Align.left)).expandX().fillX();
        headerRow.add(createHeaderLabel("SCORE", skin, Align.right)).width(Value.percentWidth(0.26f, headerRow));

        leaderboardRows = new Table();
        leaderboardRows.top();

        Table leaderboardBox = new Table();
        leaderboardBox.setBackground(skin.getDrawable("button"));
        leaderboardBox.pad(8f, 14f, 10f, 14f);
        leaderboardBox.add(leaderboardLabel)
            .expandX()
            .fillX()
            .height(34f)
            .padBottom(14f)
            .row();
        leaderboardBox.add(headerRow)
            .expandX()
            .fillX()
            .height(28f)
            .padBottom(4f)
            .row();
        leaderboardBox.add(leaderboardRows)
            .expandX()
            .fillX()
            .height(Value.percentHeight(0.78f, leaderboardBox))
            .row();

        TextButton restartButton = new TextButton("RESTART", skin);
        restartButton.getLabel().setFontScale(2.8f);
        restartButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                restartAction.run();
            }
        });

        TextButton menuButton = new TextButton("MENU", skin);
        menuButton.getLabel().setFontScale(2.8f);
        menuButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                menuAction.run();
            }
        });

        Table buttonRow = new Table();
        buttonRow.add(restartButton)
            .expandX()
            .fillX()
            .height(58f)
            .padRight(12f);
        buttonRow.add(menuButton)
            .expandX()
            .fillX()
            .height(58f)
            .padLeft(12f);

        panel.add(scoreSummaryBox)
            .expandX()
            .fillX()
            .height(Value.percentHeight(0.13f, panel))
            .padBottom(12f)
            .row();
        panel.add(leaderboardBox)
            .expandX()
            .fillX()
            .height(Value.percentHeight(0.66f, panel))
            .padBottom(18f)
            .row();
        panel.add(buttonRow)
            .expandX()
            .fillX()
            .padLeft(28f)
            .padRight(28f)
            .maxWidth(560f)
            .height(58f)
            .maxHeight(82f)
            .row();

        root.add(titleLabel).expandX().fillX().padBottom(2f).row();
        root.add(panel)
            .width(Value.percentWidth(0.8f, root))
            .minWidth(320f)
            .maxWidth(1100f)
            .height(Value.percentHeight(0.68f, root))
            .minHeight(520f)
            .maxHeight(1200f);
    }

    public void show(int score, boolean levelComplete) {
        titleLabel.setText(levelComplete ? "LEVEL COMPLETE" : "GAME OVER");
        currentScoreLabel.setText("SCORE " + score);
        bestScoreLabel.setText("BEST ...");
        showLocalEntry(score);
        root.setVisible(true);
    }

    public void showLeaderboard(Array<LeaderboardEntry> entries) {
        clearLeaderboardRows();

        if (entries == null || entries.size == 0) {
            addStatusRow("NO RECORDS");
            return;
        }

        for (int i = 0; i < entries.size; i++) {
            addLeaderboardRow(i + 1, entries.get(i).userName, entries.get(i).userEmail, entries.get(i).score);
        }
        updateBestScore(entries);
    }

    public void showLeaderboardStatus(String text) {
        clearLeaderboardRows();
        addStatusRow(text);
    }

    public boolean isVisible() {
        return root.isVisible();
    }

    public Stage getStage() {
        return stage;
    }

    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
    }

    public void act(float delta) {
        if (root.isVisible()) {
            stage.act(delta);
        }
    }

    public void draw() {
        if (root.isVisible()) {
            stage.draw();
        }
    }

    public void dispose() {
        stage.dispose();
        disposeRowAvatarTextures();
    }

    private Label createHeaderLabel(String text, Skin skin, int alignment) {
        Label label = new Label(text, skin);
        label.setAlignment(alignment);
        label.setColor(Color.LIGHT_GRAY);
        label.setFontScale(1.75f);
        return label;
    }

    private Label createSummaryLabel(String text) {
        Label label = new Label(text, skin);
        label.setAlignment(Align.center);
        label.setFontScale(2.8f);
        return label;
    }

    private String getPlayerName() {
        String username = UserDataManager.getUserDataManager().getUserName();
        return username == null || username.isEmpty() ? "Guest" : username;
    }

    private void showLocalEntry(int score) {
        clearLeaderboardRows();
        addLeaderboardRow(1, getPlayerName(), UserDataManager.getUserDataManager().getEmail(), score);
    }

    private void updateBestScore(Array<LeaderboardEntry> entries) {
        String currentEmail = UserDataManager.getUserDataManager().getEmail();
        if (isBlank(currentEmail)) {
            bestScoreLabel.setText("BEST N/A");
            return;
        }

        for (LeaderboardEntry entry : entries) {
            if (currentEmail.equalsIgnoreCase(entry.userEmail)) {
                bestScoreLabel.setText("BEST " + entry.score);
                return;
            }
        }
        bestScoreLabel.setText("BEST N/A");
    }

    private void addLeaderboardRow(int rank, String playerName, String userEmail, int score) {
        Table row = new Table();
        row.pad(3f, 0f, 3f, 0f);

        Label rankLabel = new Label(String.valueOf(rank), skin);
        rankLabel.setAlignment(Align.center);
        rankLabel.setFontScale(2.15f);

        Texture avatarTexture = loadAvatarTexture(userEmail);
        rowAvatarTextures.add(avatarTexture);
        Image avatarImage = new Image(new TextureRegionDrawable(new TextureRegion(avatarTexture)));
        avatarImage.setScaling(Scaling.fit);

        Label playerNameLabel = new Label(isBlank(playerName) ? "Guest" : playerName, skin);
        playerNameLabel.setAlignment(Align.left);
        playerNameLabel.setFontScale(2f);
        playerNameLabel.setEllipsis(true);

        Table playerCell = new Table();
        playerCell.add(avatarImage).width(44f).height(44f).padRight(12f);
        playerCell.add(playerNameLabel).expandX().fillX();

        Label scoreLabel = new Label(String.valueOf(score), skin);
        scoreLabel.setAlignment(Align.right);
        scoreLabel.setFontScale(2f);

        row.add(rankLabel).width(Value.percentWidth(0.12f, row));
        row.add(playerCell).expandX().fillX();
        row.add(scoreLabel).width(Value.percentWidth(0.26f, row)).padLeft(8f);

        leaderboardRows.add(row).expandX().fillX().height(40f).row();
    }

    private void addStatusRow(String text) {
        Label statusLabel = new Label(text, skin);
        statusLabel.setAlignment(Align.center);
        statusLabel.setFontScale(2f);
        leaderboardRows.add(statusLabel).expandX().fillX().height(48f).row();
    }

    private void clearLeaderboardRows() {
        leaderboardRows.clearChildren();
        disposeRowAvatarTextures();
    }

    private void disposeRowAvatarTextures() {
        for (Texture texture : rowAvatarTextures) {
            texture.dispose();
        }
        rowAvatarTextures.clear();
    }

    private Texture loadAvatarTexture(String userEmail) {
        String avatarName = getAvatarName(userEmail);
        if (avatarName != null && !avatarName.isEmpty()) {
            FileHandle avatarFile = Gdx.files.local(Constants.LOCAL_AVATAR_PATH + "/" + avatarName);
            if (avatarFile.exists()) {
                try {
                    return new Texture(avatarFile);
                } catch (Exception e) {
                    Gdx.app.error("EndScreenOverlay", "Local avatar is broken, using default avatar", e);
                }
            }
        }
        return createDefaultAvatar();
    }

    public static String getAvatarName(String userEmail) {
        if (userEmail == null || userEmail.isEmpty()) {
            return "";
        }
        return userEmail.replaceAll("[^a-zA-Z0-9]", "_") + ".jpg";
    }

    private boolean isBlank(String text) {
        return text == null || text.trim().isEmpty();
    }

    private Texture createDefaultAvatar() {
        Pixmap pixmap = new Pixmap(80, 80, Pixmap.Format.RGBA8888);
        pixmap.setColor(Color.DARK_GRAY);
        pixmap.fill();
        pixmap.setColor(Color.LIGHT_GRAY);
        pixmap.fillCircle(40, 31, 15);
        pixmap.fillCircle(40, 78, 30);
        Texture texture = new Texture(pixmap);
        pixmap.dispose();
        return texture;
    }

    public static class LeaderboardEntry {
        public final String userName;
        public final String userEmail;
        public final int score;

        public LeaderboardEntry(String userName, String userEmail, int score) {
            this.userName = userName;
            this.userEmail = userEmail;
            this.score = score;
        }
    }
}
