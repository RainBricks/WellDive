package com.WellDive.screens;

import com.WellDive.Main;
import com.WellDive.assets.GameAssets;
import com.WellDive.net.HeartbeatManager;
import com.WellDive.net.NetworkManager;
import com.WellDive.platform.ImagePickerCallback;
import com.WellDive.storage.UserDataManager;
import com.WellDive.ui.UserInfoWidget;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Scaling;

public class SettingsScreen extends BaseScreen {
    private static final float REFERENCE_WIDTH = 1080f;
    private static final float REFERENCE_HEIGHT = 1920f;

    private final Stage stage;
    private final Skin skin;

    private UserInfoWidget userInfoWidget;
    private TextButton backBtn;
    private TextButton changeAvatarBtn;
    private TextButton logoutBtn;
    private Label titleLabel;
    private Label accountLabel;
    private Label preferencesLabel;
    private Label volumeLabel;
    private CheckBox hapticCheckbox;

    public SettingsScreen(Main game) {
        super(game);
        this.stage = new Stage(viewport, game.getBatch());
        this.skin = GameAssets.getGameAssets().getUiSkin();

        initUI();
    }

    private void initUI() {
        Table rootTable = new Table();
        rootTable.setFillParent(true);

        Value padLarge = Value.percentHeight(0.045f, rootTable);
        Value padMedium = Value.percentHeight(0.024f, rootTable);
        Value padSmall = Value.percentHeight(0.015f, rootTable);

        Value sectionWidth = Value.percentWidth(0.85f, rootTable);
        Value btnWidth = Value.percentWidth(0.58f, rootTable);
        Value btnHeight = Value.percentHeight(0.068f, rootTable);

        Value backBtnSize = Value.percentWidth(0.1f, rootTable);
        Value headerPlaceholderWidth = Value.percentWidth(0.2f, rootTable);

        Value userInfoHeight = Value.percentHeight(0.11f, rootTable);
        Value panelPad = Value.percentWidth(0.045f, rootTable);
        Value sliderHeight = Value.percentHeight(0.06f, rootTable);
        Value checkboxRowHeight = Value.percentHeight(0.06f, rootTable);
        Value checkboxImgSize = Value.percentHeight(0.032f, rootTable);
        Value checkboxImgPad = Value.percentWidth(0.02f, rootTable);

        Table headerTable = new Table();
        backBtn = new TextButton("<", skin);
        backBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.setScreen(new MenuScreen(game));
                dispose();
            }
        });

        titleLabel = new Label("SETTINGS", skin);
        titleLabel.setAlignment(Align.center);

        headerTable.add(backBtn).width(backBtnSize).height(backBtnSize).align(Align.left);
        headerTable.add(titleLabel).expandX().fillX().align(Align.center);
        headerTable.add().width(headerPlaceholderWidth);

        accountLabel = createSectionTitle("ACCOUNT");
        Table accountTable = new Table();
        accountTable.setBackground(skin.getDrawable("window"));
        accountTable.pad(panelPad);
        accountTable.top();

        userInfoWidget = new UserInfoWidget(skin);

        changeAvatarBtn = new TextButton("CHANGE AVATAR", skin);
        changeAvatarBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                handleChangeAvatar();
            }
        });

        accountTable.add(accountLabel).expandX().fillX().align(Align.left).padBottom(padMedium).row();
        accountTable.add(userInfoWidget).expandX().fillX().height(userInfoHeight).padBottom(padMedium).row();
        accountTable.add(changeAvatarBtn).width(btnWidth).height(btnHeight).align(Align.center).row();

        preferencesLabel = createSectionTitle("PREFERENCES");
        Table generalTable = new Table();
        generalTable.setBackground(skin.getDrawable("window"));
        generalTable.pad(panelPad);
        generalTable.top();

        volumeLabel = new Label("MUSIC VOLUME", skin);
        Slider volumeSlider = new Slider(0f, 100f, 1f, false, skin);

        Slider.SliderStyle style = volumeSlider.getStyle();

        style.knob.setMinWidth(60f);
        style.knob.setMinHeight(60f);

        if (style.knobDown != null) {
            style.knobDown.setMinWidth(60f);
            style.knobDown.setMinHeight(60f);
        }

        volumeSlider.setValue(UserDataManager.getUserDataManager().getVolume() * 100);
        volumeSlider.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                UserDataManager.getUserDataManager().setVolume(volumeSlider.getValue()/100);
                Gdx.app.log("SettingsScreen", "Volume changed to: " + volumeSlider.getValue());
            }
        });

        hapticCheckbox = new CheckBox(" ENABLE VIBRATION", skin);
        hapticCheckbox.getImage().setScaling(Scaling.fit);
        hapticCheckbox.getImageCell().size(checkboxImgSize, checkboxImgSize).padRight(checkboxImgPad);
        hapticCheckbox.setChecked(UserDataManager.getUserDataManager().isVibration());
        hapticCheckbox.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                UserDataManager.getUserDataManager().setVibration(hapticCheckbox.isChecked());
                Gdx.app.log("SettingsScreen", "Vibration changed to: " + hapticCheckbox.isChecked());
            }
        });


        generalTable.add(preferencesLabel).expandX().fillX().align(Align.left).padBottom(padMedium).row();
        generalTable.add(volumeLabel).align(Align.left).padBottom(padSmall).row();
        generalTable.add(volumeSlider).expandX().fillX().height(sliderHeight).padBottom(padMedium).row();
        generalTable.add(hapticCheckbox).align(Align.left).height(checkboxRowHeight).row();

        Table footerTable = new Table();
        logoutBtn = new TextButton("LOGOUT", skin);
        logoutBtn.setColor(Color.valueOf("FF6B6B"));
        logoutBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                handleLogout();
            }
        });

        footerTable.add(logoutBtn).width(btnWidth).height(btnHeight);

        rootTable.add(headerTable).expandX().fillX().pad(padMedium).row();

        rootTable.add(accountTable).width(sectionWidth).padTop(padMedium).row();
        rootTable.add(generalTable).width(sectionWidth).padTop(padMedium).expandY().align(Align.top).row();
        rootTable.add(footerTable).padBottom(padLarge).row();

        stage.addActor(rootTable);
        updateFontScales();
    }

    private Label createSectionTitle(String text) {
        Label label = new Label(text, skin);
        label.setAlignment(Align.left);
        label.setColor(Color.LIGHT_GRAY);
        return label;
    }

    private void updateFontScales() {
        float scale = getScreenScale();

        if (backBtn != null) backBtn.getLabel().setFontScale(2.4f * scale);
        if (titleLabel != null) titleLabel.setFontScale(3.3f * scale);
        if (accountLabel != null) accountLabel.setFontScale(2.0f * scale);
        if (preferencesLabel != null) preferencesLabel.setFontScale(2.0f * scale);
        if (volumeLabel != null) volumeLabel.setFontScale(2.3f * scale);
        if (hapticCheckbox != null) hapticCheckbox.getLabel().setFontScale(2.1f * scale);
        if (changeAvatarBtn != null) changeAvatarBtn.getLabel().setFontScale(2.1f * scale);
        if (logoutBtn != null) logoutBtn.getLabel().setFontScale(2.2f * scale);
    }

    private float getScreenScale() {
        float widthScale = Math.max(1f, Gdx.graphics.getWidth()) / REFERENCE_WIDTH;
        float heightScale = Math.max(1f, Gdx.graphics.getHeight()) / REFERENCE_HEIGHT;
        return MathUtils.clamp(Math.min(widthScale, heightScale), 0.55f, 1f);
    }

    private void handleChangeAvatar() {
        Gdx.app.log("SettingsScreen", "User clicked Change Avatar.");
        this.game.getImagePicker().pickImage(new ImagePickerCallback() {
            @Override
            public void onImagePicked(String absoluteFilePath) {
                NetworkManager.postAvatar(UserDataManager.getUserDataManager().getAvatarName(), absoluteFilePath, new NetworkManager.NetworkCallback() {
                    @Override
                    public void onSuccess(String response) {
                        Gdx.app.log("SettingsScreen", "Avatar changed!" + response);
                        userInfoWidget.updateAvatar();
                    }

                    @Override
                    public void onFailure(String errorMessage) {
                        Gdx.app.error("SettingsScreen", "Avatar change failed: " + errorMessage);
                    }
                });
            }

            @Override
            public void onCanceled() {
                Gdx.app.log("SettingsScreen", "User cancelled changing avatar");
            }
        });
    }

    private void handleLogout() {
        Gdx.app.log("SettingsScreen", "Logging out...");
        NetworkManager.logout(UserDataManager.getUserDataManager().getEmail(), new NetworkManager.NetworkCallback() {
            @Override
            public void onSuccess(String response) {
                Gdx.app.log("SettingsScreen", "Logged out");
                // Stop auto heartbeat
                HeartbeatManager.getHeartbeatManager().stop();
                // Clear info stored locally
                UserDataManager.getUserDataManager().clearLoginInfo();
                // Go back to LoginScreen
                game.setScreen(new LoginScreen(game));
                dispose();
            }

            @Override
            public void onFailure(String errorMessage) {
                Gdx.app.error("SettingsScreen", "Failed logging out: " + errorMessage);
                // TODO: Add a status label here
            }
        });
    }

    @Override
    public void show() {
        InputMultiplexer multiplexer = new InputMultiplexer();
        multiplexer.addProcessor(stage);
        multiplexer.addProcessor(new InputAdapter() {
            @Override
            public boolean keyDown(int keycode) {
                if (keycode == Input.Keys.BACK || keycode == Input.Keys.ESCAPE) {
                    game.setScreen(new MenuScreen(game));
                    dispose();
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
