package com.WellDive.screens;

import com.WellDive.Main;
import com.WellDive.ui.UserInfoWidget;
import com.WellDive.util.Constants;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.Align;

public class SettingsScreen extends BaseScreen {
    private final Stage stage;
    private final Skin skin;

    private UserInfoWidget userInfoWidget;

    public SettingsScreen(Main game) {
        super(game);
        this.stage = new Stage(viewport, game.getBatch());

        AssetManager assetManager = game.getAssets().getAssetManager();
        this.skin = assetManager.get(Constants.LOGIN_UI_SKIN_PATH, Skin.class);

        initUI();
    }

    private void initUI() {
        Table rootTable = new Table();
        rootTable.setFillParent(true);

        // ==========================================
        // 响应式百分比参数定义 (基于 rootTable)
        // ==========================================
        Value padLarge = Value.percentHeight(0.06f, rootTable);
        Value padMedium = Value.percentHeight(0.03f, rootTable);
        Value padSmall = Value.percentHeight(0.015f, rootTable);

        Value btnWidth = Value.percentWidth(0.35f, rootTable);
        Value btnHeight = Value.percentHeight(0.08f, rootTable);

        Value sectionWidth = Value.percentWidth(0.85f, rootTable); // 中间内容区的总宽度

        // ==========================================
        // 1. 头部区域 (返回按钮 + 标题)
        // ==========================================
        Table headerTable = new Table();
        TextButton backBtn = new TextButton("< BACK", skin);
        backBtn.getLabel().setFontScale(2.5f);
        backBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                // 返回主菜单
                game.setScreen(new MenuScreen(game));
                dispose();
            }
        });

        Label titleLabel = new Label("SETTINGS", skin);
        titleLabel.setFontScale(3.5f);
        titleLabel.setAlignment(Align.center);

        // 返回按钮靠左，标题居中填满剩余空间，右边用一个空白占位保持绝对居中
        headerTable.add(backBtn).width(Value.percentWidth(0.2f, rootTable)).height(btnHeight).align(Align.left);
        headerTable.add(titleLabel).expandX().fillX().align(Align.center);
        headerTable.add().width(Value.percentWidth(0.2f, rootTable)); // 隐形占位符，保持对称

        // ==========================================
        // 2. 账号与头像设置区域
        // ==========================================
        Table accountTable = new Table();
        accountTable.align(Align.center);

        // 完美复用你之前写的用户信息组件！
        userInfoWidget = new UserInfoWidget(skin);

        TextButton changeAvatarBtn = new TextButton("CHANGE AVATAR", skin);
        changeAvatarBtn.getLabel().setFontScale(2.5f);
        changeAvatarBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                handleChangeAvatar();
            }
        });

        // 左边显示当前头像和名字，右边放修改按钮
        accountTable.add(userInfoWidget).expandX().align(Align.left).height(Value.percentHeight(0.12f, rootTable));
        accountTable.add(changeAvatarBtn).width(btnWidth).height(btnHeight).align(Align.right);

        // ==========================================
        // 3. 游戏通用设置区域 (音量和开关)
        // ==========================================
        Table generalTable = new Table();
        generalTable.align(Align.center);

        // --- 音量控制 (Slider) ---
        Label volumeLabel = new Label("MUSIC VOLUME", skin);
        volumeLabel.setFontScale(2.5f);
        // 参数: 最小值, 最大值, 步长, 是否垂直
        Slider volumeSlider = new Slider(0f, 100f, 1f, false, skin);
        volumeSlider.setValue(50f); // 默认 50%
        volumeSlider.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                Gdx.app.log("Settings", "Volume changed to: " + volumeSlider.getValue());
            }
        });

        // --- 震动开关 (CheckBox) ---
        CheckBox hapticCheckbox = new CheckBox(" ENABLE VIBRATION", skin);
        hapticCheckbox.getLabel().setFontScale(2.5f);
        hapticCheckbox.getImage().setScaling(com.badlogic.gdx.utils.Scaling.fit);
        hapticCheckbox.setChecked(true); // 默认开启

        generalTable.add(volumeLabel).align(Align.left).padBottom(padSmall).row();
        // Slider 占满整行宽度
        generalTable.add(volumeSlider).expandX().fillX().height(Value.percentHeight(0.05f, rootTable)).padBottom(padLarge).row();
        generalTable.add(hapticCheckbox).align(Align.left).height(Value.percentHeight(0.06f, rootTable)).row();

        // ==========================================
        // 4. 底部区域 (登出账号)
        // ==========================================
        Table footerTable = new Table();
        TextButton logoutBtn = new TextButton("LOGOUT", skin);
        logoutBtn.getLabel().setFontScale(2.5f);
        // 让登出按钮变红 (如果你的 skin 支持，或者用颜色叠加)
        logoutBtn.setColor(Color.valueOf("FF6B6B"));
        logoutBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                Gdx.app.log("Settings", "Logging out...");
                // 清理数据并返回登录页
                // UserDataManager.clear();
                // game.setScreen(new LoginScreen(game));
            }
        });

        footerTable.add(logoutBtn).width(btnWidth).height(btnHeight);

        // ==========================================
        // 最终大组装：把 4 个区块塞进 RootTable
        // ==========================================
        rootTable.add(headerTable).expandX().fillX().pad(padMedium).row();

        // 加一条灰色的分割线 (如果有的话)
        // rootTable.add(new Image(skin.newDrawable("white", Color.DARK_GRAY))).expandX().fillX().height(2).padBottom(padMedium).row();

        rootTable.add(accountTable).width(sectionWidth).padTop(padLarge).row();
        rootTable.add(generalTable).width(sectionWidth).padTop(padLarge).expandY().align(Align.top).row(); // expandY 把底部推下去
        rootTable.add(footerTable).padBottom(padLarge).row();

        stage.addActor(rootTable);
    }

    /**
     * 处理修改头像逻辑
     */
    private void handleChangeAvatar() {
        Gdx.app.log("Settings", "User clicked Change Avatar.");

        // 【⚠️ 重要提示】：
        // LibGDX 核心库不支持打开系统的“相册”或“文件管理器”。
        // 如果你要从玩家的手机相册里选图片，必须通过 Android 的原生 Intent（比如 ActivityResultLauncher）来实现。
        // 选择好图片后，将拿到的 FileHandle 传给我们之前写好的 NetworkManager.postAvatar() 进行上传。

        // TODO: 调用平台特定的文件选择器接口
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
