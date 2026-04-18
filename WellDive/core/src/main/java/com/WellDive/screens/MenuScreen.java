package com.WellDive.screens;

import com.WellDive.Main;
import com.WellDive.util.Constants;
import com.WellDive.ui.UserInfoWidget;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.Align;

public class MenuScreen extends BaseScreen {
    private final Stage stage;
    private final Skin skin;

    private UserInfoWidget userInfoWidget;

    // Status of selections
    private String selectedCharacter = "Default Char";
    private String selectedMap = "Default Map";

    public MenuScreen(Main game) {
        super(game);
        this.stage = new Stage(viewport, game.getBatch());

        AssetManager assetManager = game.getAssets().getAssetManager();
        this.skin = assetManager.get(Constants.LOGIN_UI_SKIN_PATH, Skin.class);

        initUI();
    }

    private void initUI() {
        Table rootTable = new Table();
        rootTable.setFillParent(true);

        // Top left, userinfo
        userInfoWidget = new UserInfoWidget(skin);
        rootTable.add(userInfoWidget).expandX().fillX().align(Align.topLeft).pad(30).padTop(50).row();

        Value sectionSpacing = Value.percentHeight(0.05f, rootTable);

        // Middle, character select
        Label charLabel = new Label("SELECT CHARACTER", skin);
        charLabel.setFontScale(2.5f);
        rootTable.add(charLabel).align(Align.left).padLeft(40).padTop(sectionSpacing).row();

        ScrollPane charScroll = createHorizontalScroll(new String[]{"Knight", "Explorer", "Diver", "Medic", "Engineer"}, true);
        rootTable.add(charScroll).expandX().fillX().height(150).padTop(10).row();

        // Middle, map select
        Label mapLabel = new Label("SELECT MAP", skin);
        mapLabel.setFontScale(2.5f);
        rootTable.add(mapLabel).align(Align.left).padLeft(40).padTop(30).row();

        ScrollPane mapScroll = createHorizontalScroll(new String[]{"Coral Reef", "Deep Abyss", "Shipwreck", "Arctic Shelf"}, false);
        rootTable.add(mapScroll).expandX().fillX().height(150).padTop(10).row();

        // Bottom, buttons
        Table buttonTable = new Table();
        TextButton startBtn = new TextButton("START", skin);
        TextButton statsBtn = new TextButton("STATISTICS", skin);

        startBtn.getLabel().setFontScale(3.5f);
        statsBtn.getLabel().setFontScale(3f);

        // Onclick of buttons
        startBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                Gdx.app.log("Game", "Starting with " + selectedCharacter + " on " + selectedMap);
                // game.setScreen(new GameScreen(game));
            }
        });

        buttonTable.add(startBtn).width(350).height(100).padRight(30);
        buttonTable.add(statsBtn).width(350).height(100);

        rootTable.add(buttonTable).expandY().bottom().padBottom(60).row();

        stage.addActor(rootTable);
    }


    private ScrollPane createHorizontalScroll(String[] items, final boolean isCharacter) {
        Table scrollContainer = new Table();
        scrollContainer.padLeft(40).padRight(40);

        ButtonGroup<TextButton> group = new ButtonGroup<>();
        group.setMaxCheckCount(1);
        group.setMinCheckCount(1);

        for (final String name : items) {
            final TextButton itemBtn = new TextButton(name, skin, "toggle");
            itemBtn.getLabel().setFontScale(2f);

            itemBtn.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    if (isCharacter) selectedCharacter = name;
                    else selectedMap = name;
                }
            });

            group.add(itemBtn);
            scrollContainer.add(itemBtn).width(200).height(120).padRight(20);
        }

        ScrollPane scrollPane = new ScrollPane(scrollContainer, skin);
        scrollPane.setScrollingDisabled(false, true); // No vertical roll
        scrollPane.setFlickScroll(true); // Enable finger swipe inertia
        scrollPane.setOverscroll(false, false); // Disable rebound effect

        return scrollPane;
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
