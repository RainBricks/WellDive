package com.WellDive.ui;

import com.WellDive.game.GameConfig;
import com.WellDive.input.InputHandler;
import com.WellDive.util.Constants;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.viewport.ScreenViewport;

public class Hud {
    private final Rectangle leftButtonBounds = new Rectangle();
    private final Rectangle rightButtonBounds = new Rectangle();
    private final Vector2 touchPoint = new Vector2();
    private boolean leftPressed;
    private boolean rightPressed;

    public void update(InputHandler inputHandler, ScreenViewport viewport) {
        layoutButtons(viewport);

        leftPressed = inputHandler.isMoveLeftPressed();
        rightPressed = inputHandler.isMoveRightPressed();

        if (!inputHandler.isTouching()) {
            return;
        }

        touchPoint.set(Gdx.input.getX(), Gdx.input.getY());
        viewport.unproject(touchPoint);

        if (leftButtonBounds.contains(touchPoint)) {
            leftPressed = true;
        }
        if (rightButtonBounds.contains(touchPoint)) {
            rightPressed = true;
        }
    }

    public void render(SpriteBatch batch, BitmapFont font) {
        font.draw(batch, leftPressed ? "[LEFT *]" : "[LEFT]", leftButtonBounds.x + 18f, leftButtonBounds.y + 38f);
        font.draw(batch, rightPressed ? "[RIGHT *]" : "[RIGHT]", rightButtonBounds.x + 10f, rightButtonBounds.y + 38f);
        font.draw(batch, "Keyboard: A/D or Left/Right. Touch: bottom buttons.", 20f, GameConfig.WORLD_HEIGHT - 20f);
    }

    public boolean isLeftPressed() {
        return leftPressed;
    }

    public boolean isRightPressed() {
        return rightPressed;
    }

    private void layoutButtons(ScreenViewport viewport) {
        float worldWidth = Math.max(viewport.getWorldWidth(), GameConfig.WORLD_WIDTH);
        leftButtonBounds.set(
            Constants.BUTTON_MARGIN,
            Constants.BUTTON_MARGIN,
            Constants.BUTTON_WIDTH,
            Constants.BUTTON_HEIGHT
        );
        rightButtonBounds.set(
            worldWidth - Constants.BUTTON_MARGIN - Constants.BUTTON_WIDTH,
            Constants.BUTTON_MARGIN,
            Constants.BUTTON_WIDTH,
            Constants.BUTTON_HEIGHT
        );
    }
}
