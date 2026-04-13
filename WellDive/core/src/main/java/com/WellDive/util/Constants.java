package com.WellDive.util;

/** Gameplay constants that should stay consistent across screens and systems. */
public final class Constants {
    public static final String UI_SKIN_PATH = "ui/commodore-64/uiskin.json";
    public static final String MAP_JSON_PATH = "map.json";
    public static final float CLEAR_RED = 0.08f;
    public static final float CLEAR_GREEN = 0.11f;
    public static final float CLEAR_BLUE = 0.16f;
    public static final int PLAYER_START_HEALTH = 100;
    public static final int ENEMY_START_HEALTH = 30;
    public static final float WORLD_GRAVITY_Y = -24f;
    public static final float PLAYER_MOVE_SPEED = 420f;
    public static final float PLAYER_WIDTH = 72f;
    public static final float PLAYER_HEIGHT = 108f;
    public static final float BONUS_RADIUS = 28f;
    public static final float BONUS_PLATFORM_OFFSET = 72f;
    public static final float BONUS_VERTICAL_SPAN_IN_SCREENS = 1.5f;
    public static final float MAX_STEP_TIME = 1f / 30f;
    public static final int VELOCITY_ITERATIONS = 6;
    public static final int POSITION_ITERATIONS = 2;
    public static final float BUTTON_WIDTH = 240f;
    public static final float BUTTON_HEIGHT = 140f;
    public static final float BUTTON_MARGIN = 36f;
    public static final float MAP_BOUNDARY_THICKNESS = 24f;
    public static final float BREAKABLE_MIN_IMPACT_SPEED = 18f;
    public static final float BREAKABLE_TOP_IMPACT_TOLERANCE = 20f;

    private Constants() {
    }
}
