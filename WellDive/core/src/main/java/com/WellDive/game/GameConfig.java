package com.WellDive.game;

/** Shared configuration values used by launchers and gameplay code. */
public final class GameConfig {
    public static final String TITLE = "WellDive";
    public static final int WORLD_WIDTH = 640;
    public static final int WORLD_HEIGHT = 480;

    // Map / layer / object names
    public static final int MAP_ID = 1;
    public static final String PLAYER_PATH = "maps/downwell/downwell.tmj";
    public static final String MAP1_PATH = "maps/downwell/downwell.tmj";
    public static final String MAP2_PATH = "maps/mario/mario.tmj";
    public static final String MAP3_PATH = "maps/mario/mario2.tmj";
    public static final String BREAKABLE_LAYER_NAME = "breakable";
    public static final String UNBREAKABLE_LAYER_NAME = "unbreakable";
    public static final String OBJECTS_LAYER_NAME = "objects";
    public static final String ENEMIES_LAYER_NAME = "enemies";
    public static final String PLAYER_LAYER_NAME = "player";
    public static final String PLAYER_STAND_RIGHT_OBJECT_NAME = "StandRight";
    public static final String PLAYER_STAND_LEFT_OBJECT_NAME = "StandLeft";
    public static final String PLAYER_WALK_LEFT_OBJECT_NAME = "WalkLeft";
    public static final String PLAYER_WALK_RIGHT_OBJECT_NAME = "WalkRight";
    public static final String PLAYER_IN_AIR_OBJECT_NAME = "InAir";
    public static final String BULLET_TEMPLATE_NAME = "bullet_template";
    public static final String GEM_OBJECT_NAME = "gem";
    public static final String ANT_OBJECT_NAME = "ant";

    // Gameplay tuning
    public static final float MAX_JUMP_HOLD_SECONDS = 0.5f;
    public static final float JUMP_HOLD_SPEED_TILES = 5f;
    public static final float MAX_JUMP_RISE_SECONDS = 0.5f;
    public static final float PLAYER_MOVE_SPEED = 180f;
    public static final float ANT_MOVE_SPEED_TILES = 2f;
    public static final float JUMP_HEIGHT_TILES = 3f;
    public static final float GRAVITY_ACCELERATION_TILES = 24f;
    public static final float JUMP_LAUNCH_SPEED_TILES = 9f;
    public static final float JUMP_THRUST_ACCELERATION_TILES = 36f;
    public static final float MAX_FALL_SPEED_TILES = 900f;
    public static final float BULLET_SPEED_TILES = 12f;
    public static final float BULLET_MAX_DISTANCE_TILES = 5f;
    public static final float FIRE_INTERVAL_SECONDS = 0.12f;
    public static final float FIRE_RECOIL_DURATION = 0.5f;
    public static final float PLAYER_INVINCIBILITY_SECONDS = 3f;
    public static final float PLAYER_RECOIL_UPWARD_FORCE = 250f; // Force applied when firing downwards

    // Rendering

    // Motion / collision / gameplay helpers
    public static final float MOTION_STEP = 1f;
    public static final float MOTION_EPSILON = 0.0001f;
    public static final float VISUAL_DIRECTION_THRESHOLD = 0.01f;
    public static final float GROUND_SENSOR_HEIGHT = 2f;
    public static final float GROUND_SENSOR_INSET = 2f;
    public static final float ANT_LEDGE_CHECK_DEPTH = 4f;
    public static final float ANT_LEDGE_CHECK_WIDTH = 3f;
    public static final float BULLET_SPAWN_OFFSET = 2f;
    public static final float PLAYER_STOMP_BOUNCE_FACTOR = 0.45f;
    public static final float INVINCIBILITY_BLINK_RATE = 12f;

    // Limits
    public static final int MAX_ACTIVE_BULLETS = 6;
    private GameConfig() {
    }
}
