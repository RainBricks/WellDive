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
import com.badlogic.gdx.scenes.scene2d.ui.Value;
import com.badlogic.gdx.utils.Scaling;
import com.badlogic.gdx.utils.viewport.ScreenViewport;

/** Scene2D overlay shown when the current run is over. */
public class EndScreenOverlay {
    private final Stage stage;
    private final Table root;
    private final Label titleLabel;
    private final Label scoreLabel;
    private final Label playerNameLabel;
    private final Texture avatarTexture;

    public EndScreenOverlay(SpriteBatch batch, Skin skin, Runnable restartAction, Runnable menuAction) {
        this.stage = new Stage(new ScreenViewport(), batch);
        this.avatarTexture = loadAvatarTexture();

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
        panel.pad(28f, 32f, 28f, 32f);

        LabelStyle titleStyle = new LabelStyle(skin.get(LabelStyle.class));
        titleStyle.fontColor = Color.GREEN;
        titleLabel = new Label("", titleStyle);
        titleLabel.setAlignment(Align.center);
        titleLabel.setFontScale(3.2f);

        Label leaderboardLabel = new Label("LEADERBOARD", skin);
        leaderboardLabel.setAlignment(Align.center);
        leaderboardLabel.setFontScale(2.1f);

        Table headerRow = new Table();
        headerRow.add(createHeaderLabel("#", skin, Align.center)).width(Value.percentWidth(0.12f, headerRow));
        headerRow.add(createHeaderLabel("PLAYER", skin, Align.left)).expandX().fillX();
        headerRow.add(createHeaderLabel("SCORE", skin, Align.right)).width(Value.percentWidth(0.26f, headerRow));

        Table playerRow = new Table();
        playerRow.pad(4f, 0f, 4f, 0f);

        Label rankLabel = new Label("1", skin);
        rankLabel.setAlignment(Align.center);
        rankLabel.setFontScale(2.2f);

        Image avatarImage = new Image(new TextureRegionDrawable(new TextureRegion(avatarTexture)));
        avatarImage.setScaling(Scaling.fit);

        playerNameLabel = new Label(getPlayerName(), skin);
        playerNameLabel.setAlignment(Align.left);
        playerNameLabel.setFontScale(1.7f);
        playerNameLabel.setEllipsis(true);

        Table playerCell = new Table();
        playerCell.add(avatarImage)
            .width(42f)
            .height(42f)
            .padRight(10f);
        playerCell.add(playerNameLabel).expandX().fillX();

        scoreLabel = new Label("", skin);
        scoreLabel.setAlignment(Align.right);
        scoreLabel.setFontScale(1.8f);

        playerRow.add(rankLabel).width(Value.percentWidth(0.12f, playerRow));
        playerRow.add(playerCell).expandX().fillX();
        playerRow.add(scoreLabel).width(Value.percentWidth(0.26f, playerRow)).padLeft(8f);

        TextButton restartButton = new TextButton("RESTART", skin);
        restartButton.getLabel().setFontScale(2.2f);
        restartButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                restartAction.run();
            }
        });

        TextButton menuButton = new TextButton("MENU", skin);
        menuButton.getLabel().setFontScale(2.2f);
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

        panel.add(leaderboardLabel)
            .expandX()
            .fillX()
            .height(Value.percentHeight(0.16f, panel))
            .row();
        panel.add(headerRow)
            .expandX()
            .fillX()
            .height(Value.percentHeight(0.14f, panel))
            .padBottom(4f)
            .row();
        panel.add(playerRow)
            .expandX()
            .fillX()
            .height(Value.percentHeight(0.31f, panel))
            .padBottom(16f)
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
            .width(Value.percentWidth(0.88f, root))
            .maxWidth(760f)
            .height(Value.percentHeight(0.46f, root))
            .maxHeight(430f);
    }

    public void show(int score, boolean levelComplete) {
        titleLabel.setText(levelComplete ? "LEVEL COMPLETE" : "GAME OVER");
        playerNameLabel.setText(getPlayerName());
        scoreLabel.setText(String.valueOf(score));
        root.setVisible(true);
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
        avatarTexture.dispose();
    }

    private Label createHeaderLabel(String text, Skin skin, int alignment) {
        Label label = new Label(text, skin);
        label.setAlignment(alignment);
        label.setColor(Color.LIGHT_GRAY);
        label.setFontScale(1.3f);
        return label;
    }

    private String getPlayerName() {
        String username = UserDataManager.getUserName();
        return username == null || username.isEmpty() ? "Guest" : username;
    }

    private Texture loadAvatarTexture() {
        String avatarName = UserDataManager.getAvatarName();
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
}
