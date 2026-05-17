package com.WellDive.screens;

import com.WellDive.Main;
import com.WellDive.assets.GameAssets;
import com.WellDive.ecs.components.types.MapName;
import com.WellDive.ecs.components.types.PlayerName;
import com.WellDive.ui.ItemSelectorWidget;
import com.WellDive.ui.UserInfoWidget;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Scaling;
import com.WellDive.ui.ItemSelectorImageOption;
import com.WellDive.ui.ItemSelectorWidgetImage;

public class MenuScreen extends BaseScreen {
    private final Stage stage;
    private final Skin skin;

    private UserInfoWidget userInfoWidget;

    // Status of selections
    private PlayerName selectedCharacter = PlayerName.FOXY; //default
    private MapName selectedMap = MapName.DOWNWELL; //default

    public MenuScreen(Main game) {
        super(game);
        this.stage = new Stage(viewport, game.getBatch());
        this.skin = GameAssets.getGameAssets().getUiSkin();

        initUI();
    }

    private void initUI() {
        Table rootTable = new Table();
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
            selectedMapValue -> selectedMap = selectedMapValue
        );

        // Bottom, buttons
        Texture settingsTexture = GameAssets.getGameAssets().getSettingsIcon();
        TextureRegionDrawable settingsDrawable = new TextureRegionDrawable(new TextureRegion(settingsTexture));

        ImageButton settingsBtn = new ImageButton(settingsDrawable);

        settingsBtn.getImage().setScaling(Scaling.fit);
        settingsBtn.getImageCell().expand().fill();


        TextButton startBtn = new TextButton("START", skin);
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
    }

    private void handleSettings() {
        Gdx.app.log("Menu", "Go to settings screen");
        game.setScreen(new SettingsScreen(game));
        dispose();
    }

    private void handleStart() {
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

    @Override
    public void show() {
        InputMultiplexer multiplexer = new InputMultiplexer();
        multiplexer.addProcessor(stage);
        multiplexer.addProcessor(new InputAdapter() {
            @Override
            public boolean keyDown(int keycode) {
                if (keycode == Input.Keys.BACK || keycode == Input.Keys.ESCAPE) {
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
    public void hide() {
        Gdx.input.setInputProcessor(null);
    }

    @Override
    public void dispose() {
        stage.dispose();
        if (userInfoWidget != null) userInfoWidget.dispose();
    }
}
