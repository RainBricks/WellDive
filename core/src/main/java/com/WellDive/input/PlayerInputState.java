package com.WellDive.input;

public class PlayerInputState {
    public boolean moveLeftPressed;
    public boolean moveRightPressed;
    public boolean jumpPressed;
    public boolean jumpJustPressed;

    public void clear() {
        moveLeftPressed = false;
        moveRightPressed = false;
        jumpPressed = false;
        jumpJustPressed = false;
    }
}
