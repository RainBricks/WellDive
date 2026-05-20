package com.WellDive.ui;

import com.WellDive.assets.GameAssets;
import com.WellDive.ecs.components.types.WeaponType;
import com.WellDive.input.PlayerInputState;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.ImageButton;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.Value;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.viewport.ScreenViewport;

public class PlayerUI {
    private final Stage stage;
    private final PlayerInputState inputState = new PlayerInputState();
    private boolean jumpPressedLastFrame;
    private WeaponType weaponType = WeaponType.FIREARM;

    private static final float BTN_PRESSED_SCALE = 0.85f;
    private static final float BTN_NORMAL_SCALE = 1.0f;
    private static final float ANIM_DOWN_DUR = 0.05f;
    private static final float ANIM_UP_DUR = 0.1f;

    private final BitmapFont hudFont;
    private final Label hpLabel;
    private final Label mpLabel;
    private final Label coinsLabel;

    public PlayerUI() {
        this.stage = new Stage(new ScreenViewport());

        // HUD
        hudFont = new BitmapFont();
        hudFont.getData().setScale(3f);
        hudFont.setUseIntegerPositions(false);

        Label.LabelStyle hpStyle = new Label.LabelStyle(hudFont, Color.SCARLET);
        Label.LabelStyle mpStyle = new Label.LabelStyle(hudFont, Color.CYAN);
        Label.LabelStyle coinStyle = new Label.LabelStyle(hudFont, Color.GOLD);

        hpLabel = new Label("HP 0", hpStyle);
        mpLabel = new Label("MP 0", mpStyle);
        coinsLabel = new Label("COINS 0", coinStyle);

        Table hudTable = new Table();
        hudTable.setFillParent(true);
        hudTable.top().left();

        Value padTop = Value.percentHeight(0.05f, hudTable);
        Value padLeft = Value.percentWidth(0.04f, hudTable);
        Value hudGapX = Value.percentWidth(0.03f, hudTable);

        hudTable.add(hpLabel).padTop(padTop).padLeft(padLeft).padRight(hudGapX);
        hudTable.add(mpLabel).padTop(padTop).padRight(hudGapX);
        hudTable.add(coinsLabel).padTop(padTop);

        // Touch control buttons
        Texture leftTexture = GameAssets.getGameAssets().getLeftHeartTexture();
        Texture rightTexture = GameAssets.getGameAssets().getRightHeartTexture();
        Texture jumpTexture = GameAssets.getGameAssets().getJumpHeartTexture();
        Texture weaponSwitchTexture = GameAssets.getGameAssets().getWeaponSwitchTexture();

        ImageButton leftButton = createButton(leftTexture);
        ImageButton rightButton = createButton(rightTexture);
        ImageButton jumpButton = createButton(jumpTexture);
        ImageButton weaponSwitchButton = createButton(weaponSwitchTexture);


        setupButtonListener(leftButton, () -> inputState.moveLeftPressed = true, () -> inputState.moveLeftPressed = false);
        setupButtonListener(rightButton, () -> inputState.moveRightPressed = true, () -> inputState.moveRightPressed = false);
        setupButtonListener(jumpButton, () -> inputState.jumpPressed = true, () -> inputState.jumpPressed = false);
        setupButtonListener(weaponSwitchButton, () -> {}, () -> {});
        weaponSwitchButton.addListener(new ClickListener(){
            @Override
            public void clicked(InputEvent event, float x, float y) {
                weaponType = WeaponType.next(weaponType);
            }
        });

        Table controlTable = new Table();
        controlTable.setFillParent(true);
        controlTable.bottom().left();

        Value btnHeight = Value.percentHeight(0.15f, controlTable);
        Value btnWidth = Value.percentWidth(0.15f, controlTable);
        Value jumpBtnHeight = Value.percentHeight(0.18f, controlTable);
        Value jumpBtnWidth = Value.percentWidth(0.18f, controlTable);
        Value weaponButtonHeight = Value.percentHeight(0.1f, controlTable);
        Value weaponButtonWidth = Value.percentWidth(0.1f, controlTable);

        Value gapX = Value.percentWidth(0.03f, controlTable);
        Value padSide = Value.percentWidth(0.04f, controlTable);
        Value padBottom = Value.percentHeight(0.06f, controlTable);

        Table leftGroup = new Table();
        leftGroup.add(leftButton).height(btnHeight).width(btnWidth).padRight(gapX).fill();
        leftGroup.add(rightButton).height(btnHeight).width(btnWidth).fill();

        controlTable.add(leftGroup).padLeft(padSide).padBottom(padBottom).fill();
        controlTable.add().expandX();
        controlTable.add(weaponSwitchButton).height(weaponButtonHeight).width(weaponButtonWidth).padRight(padSide).padBottom(padBottom).fill();
        controlTable.add(jumpButton).height(jumpBtnHeight).width(jumpBtnWidth).padRight(padSide).padBottom(padBottom).fill();

        stage.addActor(hudTable);
        stage.addActor(controlTable);
    }

    private void setupButtonListener(ImageButton button, Runnable onDown, Runnable onUp) {
        button.addListener(new InputListener() {
            @Override
            public boolean touchDown(InputEvent event, float x, float y, int pointer, int buttonKey) {
                onDown.run();
                button.setOrigin(Align.center);
                button.addAction(Actions.scaleTo(BTN_PRESSED_SCALE, BTN_PRESSED_SCALE, ANIM_DOWN_DUR));
                return true;
            }
            @Override
            public void touchUp(InputEvent event, float x, float y, int pointer, int buttonKey) {
                onUp.run();
                button.addAction(Actions.scaleTo(BTN_NORMAL_SCALE, BTN_NORMAL_SCALE, ANIM_UP_DUR));
            }
        });
    }

    private ImageButton createButton(Texture texture) {
        ImageButton.ImageButtonStyle style = new ImageButton.ImageButtonStyle();
        style.imageUp = new TextureRegionDrawable(texture);

        ImageButton button = new ImageButton(style);
        button.getImage().setScaling(com.badlogic.gdx.utils.Scaling.fit);
        button.getImageCell().expand().fill();
        button.setTransform(true);
        return button;
    }

    public void update() {
        inputState.jumpJustPressed = inputState.jumpPressed && !jumpPressedLastFrame;
        jumpPressedLastFrame = inputState.jumpPressed;
    }

    public void resize(int screenWidth, int screenHeight) {
        stage.getViewport().update(screenWidth, screenHeight, true);
    }

    public void draw(int hp, int mp, int coins) {
        hpLabel.setText("HP " + hp);
        mpLabel.setText("MP " + mp);
        coinsLabel.setText("COINS " + coins);
        stage.act();
        stage.draw();
    }

    public Stage getStage() { return stage; }
    public boolean isMoveLeftPressed() { return inputState.moveLeftPressed; }
    public boolean isMoveRightPressed() { return inputState.moveRightPressed; }
    public boolean isJumpPressed() { return inputState.jumpPressed; }
    public boolean isJumpJustPressed() { return inputState.jumpJustPressed; }
    public WeaponType getWeaponType() {return weaponType;}

    public void dispose() {
        stage.dispose();
        hudFont.dispose();
    }
}
