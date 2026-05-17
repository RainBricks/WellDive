package com.WellDive.ui;

import static com.WellDive.util.Constants.*;

import com.WellDive.assets.GameAssets;
import com.WellDive.input.PlayerInputState;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;

public class TouchControl {
    private final Texture leftButtonTexture;
    private final Texture rightButtonTexture;
    private final Texture jumpButtonTexture;

    private final Rectangle leftButtonBounds = new Rectangle();
    private final Rectangle rightButtonBounds = new Rectangle();
    private final Rectangle jumpButtonBounds = new Rectangle();

    private final PlayerInputState inputState = new PlayerInputState();
    private boolean jumpPressedLastFrame;

    public TouchControl() {
        leftButtonTexture = GameAssets.getGameAssets().getLeftHeartTexture();
        rightButtonTexture = GameAssets.getGameAssets().getRightHeartTexture();
        jumpButtonTexture = GameAssets.getGameAssets().getJumpHeartTexture();
    }

    public void update() {
        inputState.clear();

        float screenHeight = Gdx.graphics.getHeight();
        for (int pointer = 0; pointer < MAX_TOUCH_POINTERS; pointer++) {
            if (!Gdx.input.isTouched(pointer)) {
                continue;
            }

            float touchX = Gdx.input.getX(pointer);
            float touchY = screenHeight - Gdx.input.getY(pointer);

            if (leftButtonBounds.contains(touchX, touchY)) {
                inputState.moveLeftPressed = true;
            } else if (rightButtonBounds.contains(touchX, touchY)) {
                inputState.moveRightPressed = true;
            } else if (jumpButtonBounds.contains(touchX, touchY)) {
                inputState.jumpPressed = true;
            }
        }

        inputState.jumpJustPressed = inputState.jumpPressed && !jumpPressedLastFrame;
        jumpPressedLastFrame = inputState.jumpPressed;
    }

    public void resize(int screenWidth, int screenHeight) {
        float buttonHeight = Math.min(BUTTON_MAX_HEIGHT, screenHeight * BUTTON_HEIGHT_RATIO);
        float leftWidth = scaleWidth(leftButtonTexture, buttonHeight);
        float rightWidth = scaleWidth(rightButtonTexture, buttonHeight);
        float jumpWidth = scaleWidth(jumpButtonTexture, buttonHeight);
        float sidePadding = Math.max(BUTTON_MIN_SIDE_PADDING, screenWidth * BUTTON_SIDE_PADDING_RATIO);
        float bottomPadding = Math.max(BUTTON_MIN_BOTTOM_PADDING, screenHeight * BUTTON_BOTTOM_PADDING_RATIO);

        leftButtonBounds.set(sidePadding, bottomPadding, leftWidth, buttonHeight);
        rightButtonBounds.set(leftButtonBounds.x + leftWidth + BUTTON_GAP, bottomPadding, rightWidth, buttonHeight);
        jumpButtonBounds.set(screenWidth - jumpWidth - sidePadding, bottomPadding, jumpWidth, buttonHeight);
    }

    private float scaleWidth(Texture texture, float targetHeight) {
        return texture.getWidth() * (targetHeight / texture.getHeight());
    }

    public void draw(SpriteBatch batch) {
        batch.draw(leftButtonTexture, leftButtonBounds.x, leftButtonBounds.y, leftButtonBounds.width, leftButtonBounds.height);
        batch.draw(rightButtonTexture, rightButtonBounds.x, rightButtonBounds.y, rightButtonBounds.width, rightButtonBounds.height);
        batch.draw(jumpButtonTexture, jumpButtonBounds.x, jumpButtonBounds.y, jumpButtonBounds.width, jumpButtonBounds.height);
    }

    public PlayerInputState getInputState() {
        return inputState;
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
        // Textures are owned and disposed by GameAssets.
    }
}
