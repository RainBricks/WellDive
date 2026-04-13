package com.WellDive.util;

/** Gameplay constants that should stay consistent across screens and systems. */
public final class Constants {
    public static final String UI_SKIN_PATH = "ui/commodore-64/uiskin.json";
    public static final float CLEAR_RED = 0.08f;
    public static final float CLEAR_GREEN = 0.11f;
    public static final float CLEAR_BLUE = 0.16f;
    public static final int PLAYER_START_HEALTH = 100;
    public static final int ENEMY_START_HEALTH = 30;
    public static final float WORLD_GRAVITY_Y = -24f;
    public static final float PLAYER_MOVE_SPEED = 140f;
    public static final float PLAYER_WIDTH = 22f;
    public static final float PLAYER_HEIGHT = 30f;
    public static final float MAX_STEP_TIME = 1f / 30f;
    public static final int VELOCITY_ITERATIONS = 6;
    public static final int POSITION_ITERATIONS = 2;
    public static final float BUTTON_WIDTH = 110f;
    public static final float BUTTON_HEIGHT = 56f;
    public static final float BUTTON_MARGIN = 18f;

    private Constants() {
    }
}
