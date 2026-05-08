package com.WellDive.screens;

import com.WellDive.Main;
import com.WellDive.ui.UserInfoWidget;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.ImageButton;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.ui.Value;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Scaling;

public class AchievementScreen extends BaseScreen {
    private static final float REFERENCE_WIDTH = 1080f;
    private static final float REFERENCE_HEIGHT = 1920f;

    private final Stage stage;
    private final Skin skin;

    private Label titleLabel;
    private TextButton backBtn;
    private UserInfoWidget userInfoWidget;

    public AchievementScreen(Main game) {
        super(game);
        this.stage = new Stage(viewport, game.getBatch());
        this.skin = game.getAssets().getUiSkin();

        initUI();
    }

    private void initUI() {
        Table rootTable = new Table();
        rootTable.setFillParent(true);

        Value padSmall = Value.percentHeight(0.02f, rootTable);
        Value backBtnSize = Value.percentWidth(0.1f, rootTable);
        Value headerPlaceholderWidth = Value.percentWidth(0.2f, rootTable);
        Value settingsBtnWidth = Value.percentWidth(0.1f, rootTable);
        Value settingsBtnHeight = Value.percentHeight(0.1f, rootTable);
        Value infoWidgetWidth = Value.percentWidth(0.45f, rootTable);
        Value infoWidgetHeight = Value.percentHeight(0.07f, rootTable);

        userInfoWidget = new UserInfoWidget(skin);

        Texture settingsTexture = game.getAssets().getSettingsIcon();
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

        rootTable.add(topTable).expandX().fillX().pad(padSmall).padTop(padSmall).row();
        rootTable.add(headerTable).expandX().fillX().pad(padSmall).row();
        rootTable.add().expand().row();

        stage.addActor(rootTable);
        updateFontScales();
    }

    private void updateFontScales() {
        float scale = getScreenScale();

        if (backBtn != null) {
            backBtn.getLabel().setFontScale(2.5f * scale);
        }
        if (titleLabel != null) {
            titleLabel.setFontScale(3.5f * scale);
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
        if (userInfoWidget != null) {
            userInfoWidget.dispose();
        }
    }
}
