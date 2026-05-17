package com.WellDive.screens;

import com.WellDive.Main;
import com.WellDive.assets.GameAssets;
import com.WellDive.ecs.components.types.AchievementName;
import com.WellDive.net.NetworkManager;
import com.WellDive.storage.UserDataManager;
import com.WellDive.ui.UserInfoWidget;
import com.WellDive.util.Constants;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.ImageButton;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Stack;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.ui.Value;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.JsonReader;
import com.badlogic.gdx.utils.JsonValue;
import com.badlogic.gdx.utils.ObjectSet;
import com.badlogic.gdx.utils.Scaling;

public class AchievementScreen extends BaseScreen {
    private static final float REFERENCE_WIDTH = 1080f;
    private static final float REFERENCE_HEIGHT = 1920f;

    private final Stage stage;
    private final Skin skin;

    private Label titleLabel;
    private TextButton backBtn;
    private TextButton modalCloseBtn;
    private UserInfoWidget userInfoWidget;
    private Table rootTable;
    private Table achievementRows;
    private ScrollPane achievementScrollPane;
    private Stack modalRoot;
    private Label descriptionLabel;
    private Texture modalDimTexture;
    private final Array<Label> achievementLabels = new Array<>();
    private final Array<Texture> achievementTextures = new Array<>();
    private final ObjectSet<AchievementName> unlockedAchievements = new ObjectSet<>();
    private final ObjectSet<AchievementName> downloadingAchievements = new ObjectSet<>();

    public AchievementScreen(Main game) {
        super(game);
        this.stage = new Stage(viewport, game.getBatch());
        this.skin = GameAssets.getGameAssets().getUiSkin();

        initUI();
        loadUnlockedAchievements();
    }

    private void initUI() {
        rootTable = new Table();
        rootTable.setFillParent(true);

        Value padSmall = Value.percentHeight(0.02f, rootTable);
        Value backBtnSize = Value.percentWidth(0.1f, rootTable);
        Value headerPlaceholderWidth = Value.percentWidth(0.2f, rootTable);
        Value settingsBtnWidth = Value.percentWidth(0.1f, rootTable);
        Value settingsBtnHeight = Value.percentHeight(0.1f, rootTable);
        Value infoWidgetWidth = Value.percentWidth(0.45f, rootTable);
        Value infoWidgetHeight = Value.percentHeight(0.07f, rootTable);
        Value contentWidth = Value.percentWidth(0.82f, rootTable);
        Value contentHeight = Value.percentHeight(0.72f, rootTable);

        userInfoWidget = new UserInfoWidget(skin);

        Texture settingsTexture = GameAssets.getGameAssets().getSettingsIcon();
        TextureRegionDrawable settingsDrawable = new TextureRegionDrawable(new TextureRegion(settingsTexture));
        ImageButton settingsBtn = new ImageButton(settingsDrawable);
        settingsBtn.getImage().setScaling(Scaling.fit);
        settingsBtn.getImageCell().expand().fill();
        settingsBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.setScreen(new SettingsScreen(game));
                dispose();
            }
        });

        Table topTable = new Table();
        topTable.add(userInfoWidget).expandX().align(Align.left).width(infoWidgetWidth).height(infoWidgetHeight);
        topTable.add(settingsBtn).align(Align.right).width(settingsBtnWidth).height(settingsBtnHeight).row();

        Table headerTable = new Table();
        backBtn = new TextButton("<", skin);
        backBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                goBackToMenu();
            }
        });

        titleLabel = new Label("ACHIEVEMENTS", skin);
        titleLabel.setAlignment(Align.center);

        headerTable.add(backBtn).width(backBtnSize).height(backBtnSize).align(Align.left);
        headerTable.add(titleLabel).expandX().fillX().align(Align.center);
        headerTable.add().width(headerPlaceholderWidth);

        achievementRows = new Table();
        achievementRows.top();

        achievementScrollPane = new ScrollPane(achievementRows, skin);
        achievementScrollPane.setScrollingDisabled(true, false);
        achievementScrollPane.setFadeScrollBars(false);
        achievementScrollPane.setOverscroll(false, true);

        Table achievementBox = new Table();
        achievementBox.setBackground(skin.getDrawable("button"));
        achievementBox.pad(18f, 20f, 18f, 20f);
        achievementBox.add(achievementScrollPane).expand().fill();

        rootTable.add(topTable).expandX().fillX().pad(padSmall).padTop(padSmall).row();
        rootTable.add(headerTable).expandX().fillX().pad(padSmall).row();
        rootTable.add(achievementBox)
            .width(contentWidth)
            .height(contentHeight)
            .expand()
            .align(Align.top)
            .padTop(padSmall)
            .padBottom(padSmall)
            .row();

        stage.addActor(rootTable);
        initDescriptionModal();
        refreshAchievementRows();
        updateFontScales();
    }

    private void initDescriptionModal() {
        modalDimTexture = createColorTexture(new Color(0f, 0f, 0f, 0.58f));

        Image dim = new Image(new TextureRegionDrawable(new TextureRegion(modalDimTexture)));
        dim.setTouchable(Touchable.enabled);

        Table popup = new Table();
        popup.setBackground(skin.getDrawable("window"));
        popup.pad(18f, 22f, 24f, 22f);

        modalCloseBtn = new TextButton("X", skin);
        modalCloseBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                hideDescriptionModal();
            }
        });

        descriptionLabel = new Label("", skin);
        descriptionLabel.setWrap(true);
        descriptionLabel.setAlignment(Align.center);

        popup.add(modalCloseBtn).width(72f).height(60f).align(Align.left);
        popup.add().expandX().row();
        popup.add(descriptionLabel).colspan(2).expand().fill().padTop(18f);

        Table popupCenter = new Table();
        popupCenter.setFillParent(true);
        popupCenter.add(popup)
            .width(Value.percentWidth(0.78f, popupCenter))
            .height(Value.percentHeight(0.33f, popupCenter))
            .align(Align.center);

        modalRoot = new Stack();
        modalRoot.setFillParent(true);
        modalRoot.add(dim);
        modalRoot.add(popupCenter);
        modalRoot.setVisible(false);
        modalRoot.setTouchable(Touchable.disabled);

        stage.addActor(modalRoot);
    }

    private void refreshAchievementRows() {
        achievementRows.clearChildren();
        disposeAchievementTextures();
        achievementLabels.clear();

        for (AchievementName achievement : AchievementName.values()) {
            addAchievementRow(achievement);
        }

        if (achievementScrollPane != null) {
            achievementScrollPane.layout();
            achievementScrollPane.setScrollY(0f);
        }
    }

    private void addAchievementRow(AchievementName achievement) {
        boolean unlocked = unlockedAchievements.contains(achievement);

        Table row = new Table();
        row.setBackground(skin.getDrawable("window"));
        row.pad(10f, 14f, 10f, 14f);

        Texture texture = loadAchievementTexture(achievement);
        achievementTextures.add(texture);
        Image achievementImage = new Image(new TextureRegionDrawable(new TextureRegion(texture)));
        achievementImage.setScaling(Scaling.fit);
        achievementImage.setColor(unlocked ? Color.WHITE : new Color(0.4f, 0.4f, 0.4f, 1f));

        Label nameLabel = new Label(unlocked ? achievement.getDisplayName() : "???", skin);
        nameLabel.setAlignment(Align.left);
        nameLabel.setEllipsis(true);
        achievementLabels.add(nameLabel);

        row.add(achievementImage).width(96f).height(96f).padRight(24f);
        row.add(nameLabel).expandX().fillX();
        row.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                showDescriptionModal(achievement);
            }
        });

        achievementRows.add(row).expandX().fillX().height(124f).padBottom(12f).row();
    }

    private void showDescriptionModal(AchievementName achievement) {
        if (descriptionLabel == null || modalRoot == null) {
            return;
        }

        String description = achievement.getDescription();
        descriptionLabel.setText(description == null || description.isEmpty() ? "No description yet." : description);
        modalRoot.setVisible(true);
        modalRoot.setTouchable(Touchable.enabled);
        rootTable.setColor(0.72f, 0.72f, 0.72f, 1f);
        updateFontScales();
    }

    private void hideDescriptionModal() {
        if (modalRoot == null) {
            return;
        }

        modalRoot.setVisible(false);
        modalRoot.setTouchable(Touchable.disabled);
        rootTable.setColor(Color.WHITE);
    }

    private Texture loadAchievementTexture(AchievementName achievement) {
        FileHandle achievementFile = Gdx.files.local(Constants.LOCAL_ACHIEVEMENT_PATH + "/" + achievement.getImageFileName());
        if (achievementFile.exists()) {
            try {
                return new Texture(achievementFile);
            } catch (Exception e) {
                Gdx.app.error("AchievementScreen", "Local achievement image is broken: " + achievement.getImageFileName(), e);
            }
        }

        downloadAchievementImage(achievement);
        return createPlaceholderTexture();
    }

    private void downloadAchievementImage(AchievementName achievement) {
        if (downloadingAchievements.contains(achievement)) {
            return;
        }
        downloadingAchievements.add(achievement);

        NetworkManager.downloadAchievement(achievement.getImageFileName(), new NetworkManager.NetworkCallback() {
            @Override
            public void onSuccess(String response) {
                downloadingAchievements.remove(achievement);
                refreshAchievementRows();
            }

            @Override
            public void onFailure(String errorMessage) {
                downloadingAchievements.remove(achievement);
                Gdx.app.error("AchievementScreen", "Failed to download achievement image: " + achievement.getImageFileName() + ", " + errorMessage);
            }
        });
    }

    private void loadUnlockedAchievements() {
        String email = UserDataManager.getUserDataManager().getEmail();
        if (email == null || email.isEmpty()) {
            Gdx.app.error("AchievementScreen", "Cannot load achievements: missing user email");
            return;
        }

        NetworkManager.getUserAchievements(email, new NetworkManager.NetworkCallback() {
            @Override
            public void onSuccess(String response) {
                try {
                    unlockedAchievements.clear();
                    parseUnlockedAchievements(response);
                    refreshAchievementRows();
                    updateFontScales();
                } catch (Exception e) {
                    Gdx.app.error("AchievementScreen", "Error parsing achievements response: " + response, e);
                }
            }

            @Override
            public void onFailure(String errorMessage) {
                Gdx.app.error("AchievementScreen", "Failed to fetch achievements: " + errorMessage);
            }
        });
    }

    private void parseUnlockedAchievements(String response) {
        if (response == null || response.trim().isEmpty()) {
            return;
        }

        JsonValue root = new JsonReader().parse(response);
        if (root.isArray()) {
            for (JsonValue row = root.child; row != null; row = row.next) {
                addUnlockedAchievement(row);
            }
        } else {
            addUnlockedAchievement(root);
        }
    }

    private void addUnlockedAchievement(JsonValue row) {
        JsonValue value = row.get("achievement");
        if (value == null || value.isNull()) {
            return;
        }

        try {
            unlockedAchievements.add(AchievementName.fromStoredValue(value.asString()));
        } catch (IllegalArgumentException e) {
            Gdx.app.error("AchievementScreen", "Unknown achievement from server: " + value.asString());
        }
    }

    private Texture createPlaceholderTexture() {
        Pixmap pixmap = new Pixmap(96, 96, Pixmap.Format.RGBA8888);
        pixmap.setColor(Color.DARK_GRAY);
        pixmap.fill();
        pixmap.setColor(Color.LIGHT_GRAY);
        pixmap.drawRectangle(10, 10, 76, 76);
        pixmap.drawLine(22, 62, 44, 36);
        pixmap.drawLine(44, 36, 74, 58);
        Texture texture = new Texture(pixmap);
        pixmap.dispose();
        return texture;
    }

    private Texture createColorTexture(Color color) {
        Pixmap pixmap = new Pixmap(2, 2, Pixmap.Format.RGBA8888);
        pixmap.setColor(color);
        pixmap.fill();
        Texture texture = new Texture(pixmap);
        pixmap.dispose();
        return texture;
    }

    private void updateFontScales() {
        float scale = getScreenScale();

        if (backBtn != null) {
            backBtn.getLabel().setFontScale(2.5f * scale);
        }
        if (titleLabel != null) {
            titleLabel.setFontScale(3.5f * scale);
        }
        if (modalCloseBtn != null) {
            modalCloseBtn.getLabel().setFontScale(1.8f * scale);
        }
        if (descriptionLabel != null) {
            descriptionLabel.setFontScale(2.1f * scale);
        }
        for (Label label : achievementLabels) {
            label.setFontScale(2.4f * scale);
        }
    }

    private float getScreenScale() {
        float widthScale = Math.max(1f, Gdx.graphics.getWidth()) / REFERENCE_WIDTH;
        float heightScale = Math.max(1f, Gdx.graphics.getHeight()) / REFERENCE_HEIGHT;
        return MathUtils.clamp(Math.min(widthScale, heightScale), 0.55f, 1f);
    }

    private void goBackToMenu() {
        game.setScreen(new MenuScreen(game));
        dispose();
    }

    @Override
    public void show() {
        InputMultiplexer multiplexer = new InputMultiplexer();
        multiplexer.addProcessor(stage);
        multiplexer.addProcessor(new InputAdapter() {
            @Override
            public boolean keyDown(int keycode) {
                if (keycode == Input.Keys.BACK || keycode == Input.Keys.ESCAPE) {
                    goBackToMenu();
                    return true;
                }
                return false;
            }
        });
        Gdx.input.setInputProcessor(multiplexer);
        Gdx.input.setCatchKey(Input.Keys.BACK, true);
    }

    @Override
    public void render(float delta) {
        super.beginFrame();
        stage.act(delta);
        stage.draw();
    }

    @Override
    public void resize(int width, int height) {
        super.resize(width, height);
        updateFontScales();
    }

    @Override
    public void hide() {
        Gdx.input.setInputProcessor(null);
    }

    @Override
    public void dispose() {
        stage.dispose();
        disposeAchievementTextures();
        if (userInfoWidget != null) {
            userInfoWidget.dispose();
        }
        if (modalDimTexture != null) {
            modalDimTexture.dispose();
        }
    }

    private void disposeAchievementTextures() {
        for (Texture texture : achievementTextures) {
            texture.dispose();
        }
        achievementTextures.clear();
    }
}
