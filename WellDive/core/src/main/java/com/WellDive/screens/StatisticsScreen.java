package com.WellDive.screens;

import com.WellDive.Main;
import com.WellDive.net.NetworkManager;
import com.WellDive.storage.UserDataManager;
import com.WellDive.util.Constants;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.ui.Value;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.JsonReader;
import com.badlogic.gdx.utils.JsonValue;

public class StatisticsScreen extends BaseScreen {
    private final Stage stage;
    private final Skin skin;

    private Label lastLevelValue;
    private Label totalKillsValue;
    private Label highestScoreValue;
    private Label updatedAtValue;
    private Label statusLabel;

    public StatisticsScreen(Main game) {
        super(game);
        this.stage = new Stage(viewport, game.getBatch());

        this.skin = game.getAssets().getUiSkin();

        initUI();
        loadStatistics();
    }

    private void initUI() {
        Table rootTable = new Table();
        rootTable.setFillParent(true);

        Value padLarge = Value.percentHeight(0.08f, rootTable);
        Value padMedium = Value.percentHeight(0.04f, rootTable);
        Value padSmall = Value.percentHeight(0.02f, rootTable);
        Value contentWidth = Value.percentWidth(0.8f, rootTable);
        Value backBtnSize = Value.percentWidth(0.1f, rootTable);
        Value headerPlaceholderWidth = Value.percentWidth(0.2f, rootTable);

        Table headerTable = new Table();
        TextButton backBtn = new TextButton("<", skin);
        backBtn.getLabel().setFontScale(2.5f);
        backBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                goBackToMenu();
            }
        });

        Label titleLabel = new Label("STATISTICS", skin);
        titleLabel.setFontScale(3.5f);
        titleLabel.setAlignment(Align.center);

        headerTable.add(backBtn).width(backBtnSize).height(backBtnSize).align(Align.left);
        headerTable.add(titleLabel).expandX().fillX().align(Align.center);
        headerTable.add().width(headerPlaceholderWidth);

        Table statsTable = new Table();
        statsTable.defaults().padBottom(padMedium);

        Label lastLevelLabel = createStatLabel("LAST LEVEL");
        lastLevelValue = createStatValue("...");
        Label totalKillsLabel = createStatLabel("TOTAL KILLS");
        totalKillsValue = createStatValue("...");
        Label highestScoreLabel = createStatLabel("HIGH SCORE");
        highestScoreValue = createStatValue("...");
        Label updatedAtLabel = createStatLabel("UPDATED AT");
        updatedAtValue = createStatValue("...");

        statsTable.add(lastLevelLabel).align(Align.left).expandX().fillX();
        statsTable.add(lastLevelValue).align(Align.right).row();
        statsTable.add(totalKillsLabel).align(Align.left).expandX().fillX();
        statsTable.add(totalKillsValue).align(Align.right).row();
        statsTable.add(highestScoreLabel).align(Align.left).expandX().fillX();
        statsTable.add(highestScoreValue).align(Align.right).row();
        statsTable.add(updatedAtLabel).align(Align.left).expandX().fillX();
        statsTable.add(updatedAtValue).align(Align.right).row();

        statusLabel = new Label("LOADING...", skin);
        statusLabel.setFontScale(2f);
        statusLabel.setColor(Color.WHITE);
        statusLabel.setAlignment(Align.center);

        rootTable.add(headerTable).expandX().fillX().pad(padSmall).row();
        rootTable.add(statsTable).width(contentWidth).padTop(padLarge).expandY().align(Align.top).row();
        rootTable.add(statusLabel).width(contentWidth).padBottom(padLarge).row();

        stage.addActor(rootTable);
    }

    private Label createStatLabel(String text) {
        Label label = new Label(text, skin);
        label.setFontScale(2.5f);
        return label;
    }

    private Label createStatValue(String text) {
        Label label = new Label(text, skin);
        label.setFontScale(2.5f);
        label.setAlignment(Align.right);
        return label;
    }

    private void loadStatistics() {
        NetworkManager.statistics(UserDataManager.getEmail(), new NetworkManager.NetworkCallback() {
            @Override
            public void onSuccess(String response) {
                try {
                    JsonValue data = parseFirstRow(response);
                    if (data == null) {
                        throw new IllegalStateException("Empty statistics response");
                    }

                    lastLevelValue.setText(getText(data, "last_level_id", "0"));
                    totalKillsValue.setText(getText(data, "total_kills", "0"));
                    highestScoreValue.setText(getText(data, "highest_score", "0"));
                    updatedAtValue.setText(getText(data, "updated_at", "N/A"));

                    statusLabel.setText("");
                } catch (Exception e) {
                    Gdx.app.error("StatisticsScreen", "Error parsing statistics response: " + response, e);
                    statusLabel.setText("SERVER ERROR: INVALID DATA");
                    statusLabel.setColor(Color.RED);
                }
            }

            @Override
            public void onFailure(String errorMessage) {
                statusLabel.setText("NETWORK ERROR");
                statusLabel.setColor(Color.RED);
            }
        });
    }

    private JsonValue parseFirstRow(String response) {
        if (response == null || response.trim().isEmpty()) {
            return null;
        }

        JsonValue root = new JsonReader().parse(response);
        return root.isArray() ? root.get(0) : root;
    }

    private String getText(JsonValue data, String fieldName, String defaultValue) {
        JsonValue value = data.get(fieldName);
        if (value == null || value.isNull()) {
            return defaultValue;
        }
        return value.asString();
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
    public void hide() {
        Gdx.input.setInputProcessor(null);
    }

    @Override
    public void dispose() {
        stage.dispose();
    }
}
