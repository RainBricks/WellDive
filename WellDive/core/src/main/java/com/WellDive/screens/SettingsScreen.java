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
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Scaling;

public class SettingsScreen extends BaseScreen {
    private final Stage stage;
    private final Skin skin;

    private UserInfoWidget userInfoWidget;

    public SettingsScreen(Main game) {
        super(game);
        this.stage = new Stage(viewport, game.getBatch());
        this.skin = GameAssets.getGameAssets().getUiSkin();

        initUI();
    }

    private void initUI() {
        Table rootTable = new Table();
        rootTable.setFillParent(true);

        // Layout Variables
        // Paddings
        Value padLarge = Value.percentHeight(0.06f, rootTable);
        Value padMedium = Value.percentHeight(0.03f, rootTable);
        Value padSmall = Value.percentHeight(0.015f, rootTable);

        // General Dimensions
        Value sectionWidth = Value.percentWidth(0.85f, rootTable);
        Value btnWidth = Value.percentWidth(0.45f, rootTable);
        Value btnHeight = Value.percentHeight(0.08f, rootTable);

        // Header
        Value backBtnSize = Value.percentWidth(0.1f, rootTable);
        Value headerPlaceholderWidth = Value.percentWidth(0.2f, rootTable);

        // Account
        Value userInfoHeight = Value.percentHeight(0.12f, rootTable);

        // General Settings
        Value sliderHeight = Value.percentHeight(0.05f, rootTable);
        Value checkboxRowHeight = Value.percentHeight(0.06f, rootTable);
        Value checkboxImgSize = Value.percentHeight(0.03f, rootTable);
        Value checkboxImgPad = Value.percentWidth(0.02f, rootTable);


        // Header
        Table headerTable = new Table();
        TextButton backBtn = new TextButton("<", skin);
        backBtn.getLabel().setFontScale(2.5f);
        backBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.setScreen(new MenuScreen(game));
                dispose();
            }
        });

        Label titleLabel = new Label("SETTINGS", skin);
        titleLabel.setFontScale(3.5f);
        titleLabel.setAlignment(Align.center);

        headerTable.add(backBtn).width(backBtnSize).height(backBtnSize).align(Align.left);
        headerTable.add(titleLabel).expandX().fillX().align(Align.center);
        headerTable.add().width(headerPlaceholderWidth);

        // Account
        Table accountTable = new Table();
        accountTable.align(Align.center);

        userInfoWidget = new UserInfoWidget(skin);

        TextButton changeAvatarBtn = new TextButton("CHANGE AVATAR", skin);
        changeAvatarBtn.getLabel().setFontScale(2.5f);
        changeAvatarBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                handleChangeAvatar();
            }
        });

        accountTable.add(userInfoWidget).expandX().fillX().align(Align.left).height(userInfoHeight).row();
        accountTable.add(changeAvatarBtn).width(btnWidth).height(btnHeight).align(Align.center);

        // General Settings
        Table generalTable = new Table();
        generalTable.align(Align.center);

        // Volume
        Label volumeLabel = new Label("MUSIC VOLUME", skin);
        volumeLabel.setFontScale(2.5f);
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

        // Vibration
        CheckBox hapticCheckbox = new CheckBox(" ENABLE VIBRATION", skin);
        hapticCheckbox.getLabel().setFontScale(2.5f);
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


        generalTable.add(volumeLabel).align(Align.left).padBottom(padSmall).row();
        generalTable.add(volumeSlider).expandX().fillX().height(sliderHeight).padBottom(padLarge).row();
        generalTable.add(hapticCheckbox).align(Align.left).height(checkboxRowHeight).row();

        // Footer
        Table footerTable = new Table();
        TextButton logoutBtn = new TextButton("LOGOUT", skin);
        logoutBtn.getLabel().setFontScale(2.5f);
        logoutBtn.setColor(Color.valueOf("FF6B6B"));
        logoutBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                handleLogout();
            }
        });

        footerTable.add(logoutBtn).width(btnWidth).height(btnHeight);

        rootTable.add(headerTable).expandX().fillX().pad(padMedium).row();

        rootTable.add(accountTable).width(sectionWidth).padTop(padLarge).row();
        rootTable.add(generalTable).width(sectionWidth).padTop(padLarge).expandY().align(Align.top).row();
        rootTable.add(footerTable).padBottom(padLarge).row();

        stage.addActor(rootTable);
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
