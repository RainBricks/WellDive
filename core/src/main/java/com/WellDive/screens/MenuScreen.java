package com.WellDive.screens;

import com.WellDive.Main;
import com.WellDive.assets.GameAssets;
import com.WellDive.ecs.components.types.MapName;
import com.WellDive.ecs.components.types.PlayerName;
import com.WellDive.net.NetworkManager;
import com.WellDive.storage.UserDataManager;
import com.WellDive.ui.ItemSelectorWidget;
import com.WellDive.ui.UserInfoWidget;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Scaling;
import com.badlogic.gdx.utils.JsonReader;
import com.badlogic.gdx.utils.JsonValue;
import com.badlogic.gdx.utils.ObjectSet;
import com.WellDive.ui.ItemSelectorImageOption;
import com.WellDive.ui.ItemSelectorWidgetImage;

import java.util.Arrays;

public class MenuScreen extends BaseScreen {
    private static final float REFERENCE_WIDTH = 1080f;
    private static final float REFERENCE_HEIGHT = 1920f;

    private final Stage stage;
    private final Skin skin;

    private UserInfoWidget userInfoWidget;
    private Table rootTable;
    private TextButton startBtn;
    private TextButton lockedCloseBtn;
    private Label lockedTitleLabel;
    private Label lockedMessageLabel;
    private Stack lockedModalRoot;
    private Texture lockedDimTexture;
    private final ObjectSet<Integer> completedMapIds = new ObjectSet<>();

    // Status of selections
    private PlayerName selectedCharacter = PlayerName.FOXY; //default
    private MapName selectedMap = MapName.DOWNWELL; //default

    public MenuScreen(Main game) {
        super(game);
        this.stage = new Stage(viewport, game.getBatch());
        this.skin = GameAssets.getGameAssets().getUiSkin();

        initUI();
        loadCompletedMaps();
    }

    private void initUI() {
        rootTable = new Table();
        rootTable.setFillParent(true);

        // Top left
        userInfoWidget = new UserInfoWidget(skin);

        // Middle, Character select
        PlayerName[] playerNames = PlayerName.values();
        @SuppressWarnings("unchecked")
        ItemSelectorImageOption<PlayerName>[] playerOptions = new ItemSelectorImageOption[playerNames.length];

        for (int i = 0; i < playerNames.length; i++) {
            PlayerName playerName = playerNames[i];
            Texture texture = GameAssets.getGameAssets().getPlayerPreview(playerName);

            playerOptions[i] = new ItemSelectorImageOption<>(
                playerName,
                playerName.name(),
                new TextureRegionDrawable(new TextureRegion(texture))
            );
        }

        ItemSelectorWidgetImage<PlayerName> charSelector = new ItemSelectorWidgetImage<>(
            "SELECT CHARACTER",
            playerOptions,
            skin,
            selectedPlayer -> selectedCharacter = selectedPlayer
        );

        // Middle, Map select
        MapName[] mapNames = MapName.values();
        Arrays.sort(mapNames, (first, second) -> Integer.compare(first.getMapId(), second.getMapId()));
        @SuppressWarnings("unchecked")
        ItemSelectorImageOption<MapName>[] mapOptions = new ItemSelectorImageOption[mapNames.length];

        for (int i = 0; i < mapNames.length; i++) {
            MapName mapName = mapNames[i];
            Texture texture = GameAssets.getGameAssets().getMapPreview(mapName);

            mapOptions[i] = new ItemSelectorImageOption<>(
                mapName,
                mapName.name(),
                new TextureRegionDrawable(new TextureRegion(texture))
            );
        }

        ItemSelectorWidgetImage<MapName> mapSelector = new ItemSelectorWidgetImage<>(
            "SELECT MAP",
            mapOptions,
            skin,
            selectedMapValue -> {
                selectedMap = selectedMapValue;
                updateStartButtonState();
            }
        );

        // Bottom, buttons
        Texture settingsTexture = GameAssets.getGameAssets().getSettingsIcon();
        TextureRegionDrawable settingsDrawable = new TextureRegionDrawable(new TextureRegion(settingsTexture));

        ImageButton settingsBtn = new ImageButton(settingsDrawable);

        settingsBtn.getImage().setScaling(Scaling.fit);
        settingsBtn.getImageCell().expand().fill();


        startBtn = new TextButton("START", skin);
        TextButton statsBtn = new TextButton("STATISTICS", skin);
        TextButton achievementsBtn = new TextButton("ACHIEVEMENTS", skin);

        startBtn.getLabel().setFontScale(3f);
        statsBtn.getLabel().setFontScale(3f);
        achievementsBtn.getLabel().setFontScale(3f);

        // Onclick of buttons
        settingsBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y){
                handleSettings();
            }
        });

        startBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                handleStart();
            }
        });

        statsBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                handleStatistics();
            }
        });

        achievementsBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                handleAchievements();
            }
        });

        // Layout variables
        Value padLarge = Value.percentHeight(0.08f, rootTable);
        Value padMedium = Value.percentHeight(0.05f, rootTable);
        Value padSmall = Value.percentHeight(0.015f, rootTable);

        Value btnWidth = Value.percentWidth(0.45f, rootTable);
        Value btnHeight = Value.percentHeight(0.07f, rootTable);

        Value settingsBtnWidth = Value.percentWidth(0.1f, rootTable);
        Value settingsBtnHeight = Value.percentHeight(0.1f, rootTable);

        Value selectorWidgetWidth = Value.percentWidth(0.75f, rootTable);
        Value selectorWidgetHeight = Value.percentHeight(0.22f, rootTable);

        Value infoWidgetWidth = Value.percentWidth(0.45f, rootTable);
        Value infoWidgetHeight = Value.percentHeight(0.07f, rootTable);

        // Put userinfo widget and settings button into a subtable
        Table topTable = new Table();
        topTable.add(userInfoWidget).expandX().align(Align.left).width(infoWidgetWidth).height(infoWidgetHeight);
        topTable.add(settingsBtn).align(Align.right).width(settingsBtnWidth).height(settingsBtnHeight).row();

        // Put all selectors into a subTable
        Table selectorTable = new Table();

        selectorTable.add(charSelector).width(selectorWidgetWidth).height(selectorWidgetHeight).row();
        selectorTable.add(mapSelector).width(selectorWidgetWidth).height(selectorWidgetHeight).padTop(padMedium).row();

        // Put buttons into a subTable
        Table buttonTable = new Table();

        buttonTable.add(startBtn).padBottom(padSmall).width(btnWidth).height(btnHeight).row();
        buttonTable.add(statsBtn).padBottom(padSmall).width(btnWidth).height(btnHeight).row();
        buttonTable.add(achievementsBtn).padBottom(padLarge).width(btnWidth).height(btnHeight).row();

        // Add all components
        rootTable.add(topTable).expandX().fillX().pad(padSmall).padTop(padSmall).row();

        rootTable.add(selectorTable).expandY().align(Align.center).row();

        rootTable.add(buttonTable).align(Align.bottom).row();

        stage.addActor(rootTable);
        initLockedPopup();
        updateStartButtonState();
        updateLockedPopupFontScales();
    }

    private void initLockedPopup() {
        lockedDimTexture = createColorTexture(new Color(0f, 0f, 0f, 0.58f));

        Image dim = new Image(new TextureRegionDrawable(new TextureRegion(lockedDimTexture)));
        dim.setTouchable(Touchable.enabled);

        Table popup = new Table();
        popup.setBackground(skin.getDrawable("window"));
        popup.pad(18f, 22f, 24f, 22f);

        lockedCloseBtn = new TextButton("X", skin);
        lockedCloseBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                hideLockedPopup();
            }
        });

        lockedTitleLabel = new Label("LOCKED", skin);
        lockedTitleLabel.setAlignment(Align.center);

        lockedMessageLabel = new Label("", skin);
        lockedMessageLabel.setWrap(true);
        lockedMessageLabel.setAlignment(Align.center);

        popup.add(lockedCloseBtn).width(72f).height(60f).align(Align.left);
        popup.add(lockedTitleLabel).expandX().fillX().center();
        popup.add().width(72f).row();
        popup.add(lockedMessageLabel).colspan(3).expand().fill().padTop(18f);

        Table popupCenter = new Table();
        popupCenter.setFillParent(true);
        popupCenter.add(popup)
            .width(Value.percentWidth(0.78f, popupCenter))
            .height(Value.percentHeight(0.33f, popupCenter))
            .align(Align.center);

        lockedModalRoot = new Stack();
        lockedModalRoot.setFillParent(true);
        lockedModalRoot.add(dim);
        lockedModalRoot.add(popupCenter);
        lockedModalRoot.setVisible(false);
        lockedModalRoot.setTouchable(Touchable.disabled);

        stage.addActor(lockedModalRoot);
    }

    private void handleSettings() {
        Gdx.app.log("Menu", "Go to settings screen");
        game.setScreen(new SettingsScreen(game));
        dispose();
    }

    private void handleStart() {
        if (!isMapUnlocked(selectedMap)) {
            showLockedPopup();
            return;
        }

        Gdx.app.log("Menu", "Starting game with " + selectedCharacter + " on " + selectedMap);
        game.setScreen(new GameScreen(game, selectedMap, selectedCharacter));
        dispose();
    }

    private void handleStatistics() {
        Gdx.app.log("Menu", "Go to Statistics");
        game.setScreen(new StatisticsScreen(game));
        dispose();
    }

    private void handleAchievements() {
        Gdx.app.log("Menu", "Go to Achievements");
        game.setScreen(new AchievementScreen(game));
        dispose();
    }

    private void loadCompletedMaps() {
        String email = UserDataManager.getUserDataManager().getEmail();
        if (email == null || email.isEmpty()) {
            updateStartButtonState();
            return;
        }

        NetworkManager.getCompletedMaps(email, new NetworkManager.NetworkCallback() {
            @Override
            public void onSuccess(String response) {
                try {
                    completedMapIds.clear();
                    parseCompletedMaps(response);
                    updateStartButtonState();
                } catch (Exception e) {
                    Gdx.app.error("Menu", "Failed to parse completed maps: " + response, e);
                }
            }

            @Override
            public void onFailure(String errorMessage) {
                Gdx.app.error("Menu", "Failed to load completed maps: " + errorMessage);
                updateStartButtonState();
            }
        });
    }

    private void parseCompletedMaps(String response) {
        if (response == null || response.trim().isEmpty()) {
            return;
        }

        JsonValue root = new JsonReader().parse(response);
        if (root.isArray()) {
            for (JsonValue row = root.child; row != null; row = row.next) {
                addCompletedMap(row);
            }
        } else {
            addCompletedMap(root);
        }
    }

    private void addCompletedMap(JsonValue row) {
        JsonValue mapId = row.get("map_id");
        if (mapId != null && !mapId.isNull()) {
            completedMapIds.add(mapId.asInt());
        }
    }

    private boolean isMapUnlocked(MapName mapName) {
        if (mapName == null || mapName.getMapId() <= 1) {
            return true;
        }
        return completedMapIds.contains(mapName.getMapId() - 1);
    }

    private void updateStartButtonState() {
        if (startBtn == null) {
            return;
        }

        boolean unlocked = isMapUnlocked(selectedMap);
        startBtn.setColor(unlocked ? Color.WHITE : Color.DARK_GRAY);
        startBtn.getLabel().setColor(unlocked ? Color.WHITE : Color.LIGHT_GRAY);
    }

    private void showLockedPopup() {
        if (lockedModalRoot == null) {
            return;
        }

        lockedMessageLabel.setText("Complete map " + (selectedMap.getMapId() - 1) + " first.");
        lockedModalRoot.setVisible(true);
        lockedModalRoot.setTouchable(Touchable.enabled);
        rootTable.setColor(0.72f, 0.72f, 0.72f, 1f);
        updateLockedPopupFontScales();
    }

    private void hideLockedPopup() {
        if (lockedModalRoot == null) {
            return;
        }

        lockedModalRoot.setVisible(false);
        lockedModalRoot.setTouchable(Touchable.disabled);
        rootTable.setColor(Color.WHITE);
    }

    private boolean isLockedPopupVisible() {
        return lockedModalRoot != null && lockedModalRoot.isVisible();
    }

    private Texture createColorTexture(Color color) {
        Pixmap pixmap = new Pixmap(2, 2, Pixmap.Format.RGBA8888);
        pixmap.setColor(color);
        pixmap.fill();
        Texture texture = new Texture(pixmap);
        pixmap.dispose();
        return texture;
    }

    private void updateLockedPopupFontScales() {
        float scale = getScreenScale();

        if (lockedCloseBtn != null) {
            lockedCloseBtn.getLabel().setFontScale(1.8f * scale);
        }
        if (lockedTitleLabel != null) {
            lockedTitleLabel.setFontScale(2.6f * scale);
        }
        if (lockedMessageLabel != null) {
            lockedMessageLabel.setFontScale(2.1f * scale);
        }
    }

    private float getScreenScale() {
        float widthScale = Math.max(1f, Gdx.graphics.getWidth()) / REFERENCE_WIDTH;
        float heightScale = Math.max(1f, Gdx.graphics.getHeight()) / REFERENCE_HEIGHT;
        return MathUtils.clamp(Math.min(widthScale, heightScale), 0.55f, 1f);
    }

    @Override
    public void show() {
        InputMultiplexer multiplexer = new InputMultiplexer();
        multiplexer.addProcessor(stage);
        multiplexer.addProcessor(new InputAdapter() {
            @Override
            public boolean keyDown(int keycode) {
                if (keycode == Input.Keys.BACK || keycode == Input.Keys.ESCAPE) {
                    if (isLockedPopupVisible()) {
                        hideLockedPopup();
                        return true;
                    }
                    Gdx.app.exit(); // TODO: Now we'll just quit the App, any better ideas?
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
        updateLockedPopupFontScales();
    }

    @Override
    public void hide() {
        Gdx.input.setInputProcessor(null);
    }

    @Override
    public void dispose() {
        stage.dispose();
        if (userInfoWidget != null) userInfoWidget.dispose();
        if (lockedDimTexture != null) lockedDimTexture.dispose();
    }
}
