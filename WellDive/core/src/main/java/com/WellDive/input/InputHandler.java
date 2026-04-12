package com.WellDive.input;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;

/** Wraps high-level player input checks so screens can stay focused on flow. */
public class InputHandler {
    public boolean isConfirmJustPressed() {
        return Gdx.input.justTouched()
            || Gdx.input.isKeyJustPressed(Input.Keys.ENTER)
            || Gdx.input.isKeyJustPressed(Input.Keys.SPACE);
    }

    public boolean isBackJustPressed() {
        return Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)
            || Gdx.input.isKeyJustPressed(Input.Keys.BACK);
    }

    public boolean isMoveLeftPressed() {
        return Gdx.input.isKeyPressed(Input.Keys.LEFT)
            || Gdx.input.isKeyPressed(Input.Keys.A);
    }

    public boolean isMoveRightPressed() {
        return Gdx.input.isKeyPressed(Input.Keys.RIGHT)
            || Gdx.input.isKeyPressed(Input.Keys.D);
    }

    public boolean isTouching() {
        return Gdx.input.isTouched();
    }
}
