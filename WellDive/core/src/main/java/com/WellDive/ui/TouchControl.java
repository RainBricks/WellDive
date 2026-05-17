package com.WellDive.ui;

import com.WellDive.assets.GameAssets;
import com.WellDive.input.PlayerInputState;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.ImageButton;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.Value;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.viewport.ScreenViewport;

public class TouchControl {
    private final Stage stage;
    private final PlayerInputState inputState = new PlayerInputState();
    private boolean jumpPressedLastFrame;

    private static final float BTN_PRESSED_SCALE = 0.85f;
    private static final float BTN_NORMAL_SCALE = 1.0f;
    private static final float ANIM_DOWN_DUR = 0.05f;
    private static final float ANIM_UP_DUR = 0.1f;

    public TouchControl() {
        this.stage = new Stage(new ScreenViewport());

        Texture leftTexture = GameAssets.getGameAssets().getLeftHeartTexture();
        Texture rightTexture = GameAssets.getGameAssets().getRightHeartTexture();
        Texture jumpTexture = GameAssets.getGameAssets().getJumpHeartTexture();

        ImageButton leftButton = createButton(leftTexture);
        ImageButton rightButton = createButton(rightTexture);
        ImageButton jumpButton = createButton(jumpTexture);

        // Add Listeners
        leftButton.addListener(new InputListener() {
            @Override
            public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
                inputState.moveLeftPressed = true;
                leftButton.setOrigin(Align.center);
                leftButton.addAction(Actions.scaleTo(BTN_PRESSED_SCALE, BTN_PRESSED_SCALE, ANIM_DOWN_DUR));
                return true;
            }
            @Override
            public void touchUp(InputEvent event, float x, float y, int pointer, int button) {
                inputState.moveLeftPressed = false;
                leftButton.addAction(Actions.scaleTo(BTN_NORMAL_SCALE, BTN_NORMAL_SCALE, ANIM_UP_DUR));
            }
        });

        rightButton.addListener(new InputListener() {
            @Override
            public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
                inputState.moveRightPressed = true;
                rightButton.setOrigin(Align.center);
                rightButton.addAction(Actions.scaleTo(BTN_PRESSED_SCALE, BTN_PRESSED_SCALE, ANIM_DOWN_DUR));
                return true;
            }
            @Override
            public void touchUp(InputEvent event, float x, float y, int pointer, int button) {
                inputState.moveRightPressed = false;
                rightButton.addAction(Actions.scaleTo(BTN_NORMAL_SCALE, BTN_NORMAL_SCALE, ANIM_UP_DUR));
            }
        });

        jumpButton.addListener(new InputListener() {
            @Override
            public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
                inputState.jumpPressed = true;
                jumpButton.setOrigin(Align.center);
                jumpButton.addAction(Actions.scaleTo(BTN_PRESSED_SCALE, BTN_PRESSED_SCALE, ANIM_DOWN_DUR));
                return true;
            }
            @Override
            public void touchUp(InputEvent event, float x, float y, int pointer, int button) {
                inputState.jumpPressed = false;
                jumpButton.addAction(Actions.scaleTo(BTN_NORMAL_SCALE, BTN_NORMAL_SCALE, ANIM_UP_DUR));
            }
        });

        Table table = new Table();
        table.setFillParent(true);

        Value btnHeight = Value.percentHeight(0.15f, table);
        Value btnWidth = Value.percentWidth(0.15f, table);
        Value jumpBtnHeight = Value.percentHeight(0.18f, table);
        Value jumpBtnWidth = Value.percentWidth(0.18f, table);

        Value gapX = Value.percentWidth(0.06f, table);
        Value padSide = Value.percentWidth(0.08f, table);
        Value padBottom = Value.percentHeight(0.03f, table);

        // Left and Right buttons on the left
        Table leftGroup = new Table();

        leftGroup.add(leftButton).height(btnHeight).width(btnWidth).padRight(gapX).fill();
        leftGroup.add(rightButton).height(btnHeight).width(btnWidth).fill();

        table.bottom().left();

        table.add(leftGroup).padLeft(padSide).padBottom(padBottom).fill();

        // Jump button on the right
        table.add().expandX(); // Spacer

        table.add(jumpButton).height(jumpBtnHeight).width(jumpBtnWidth).padRight(padSide).padBottom(padBottom).fill();

        stage.addActor(table);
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

    public void draw() {
        stage.act();
        stage.draw();
    }

    public Stage getStage() {
        return stage;
    }

    public boolean isMoveLeftPressed() {
        return inputState.moveLeftPressed;
    }

    public boolean isMoveRightPressed() {
        return inputState.moveRightPressed;
    }

    public boolean isJumpPressed() {
        return inputState.jumpPressed;
    }

    public boolean isJumpJustPressed() {
        return inputState.jumpJustPressed;
    }

    public void dispose() {
        stage.dispose();
    }
}
