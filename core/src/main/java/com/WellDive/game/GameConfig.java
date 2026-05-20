package com.WellDive.game;

/** Shared configuration values used by launchers and gameplay code. */
public final class GameConfig {
    public static final String TITLE = "WellDive";
    // Map / layer / object names
    public static final String PLAYER_PATH = "maps/downwell/player.tmj";
    public static final String MAP1_PATH = "maps/downwell/downwell.tmj";
    public static final String MAP2_PATH = "maps/mario/mario.tmj";
    public static final String MAP3_PATH = "maps/mario/mario2.tmj";
    public static final String MAP4_PATH = "maps/konoha/konoha.tmj";
    public static final String BREAKABLE_LAYER_NAME = "breakable";
    public static final String UNBREAKABLE_LAYER_NAME = "unbreakable";
    public static final String OBJECTS_LAYER_NAME = "objects";
    public static final String ENEMIES_LAYER_NAME = "enemies";
    public static final String PLAYER_LAYER_NAME = "player";
    public static final String PLAYER_STAND_RIGHT_OBJECT_NAME = "StandRight";
    public static final String PLAYER_WALK_RIGHT_OBJECT_NAME = "WalkRight";
    public static final String PLAYER_IN_AIR_OBJECT_NAME = "InAir";
    public static final String BULLET_TEMPLATE_NAME = "bullet_template";
    public static final String SWORD_KEE_TEMPLATE_NAME = "sword_kee_template";


    // Gameplay tuning
    public static final float MAX_JUMP_HOLD_SECONDS = 0.2f;
    public static final float JUMP_HOLD_SPEED_TILES = 5f;
    public static final float PLAYER_MOVE_SPEED = 120f;
    public static final float ENEMY_MOVE_SPEED_TILES = 2f;
    public static final float JUMP_HEIGHT_TILES = 3f;
    public static final float GRAVITY_ACCELERATION_TILES = 24f;
    public static final float JUMP_LAUNCH_SPEED_TILES = 6f;
    public static final float JUMP_THRUST_ACCELERATION_TILES = 32f;
    public static final float MAX_FALL_SPEED_TILES = 900f;
    public static final float BULLET_SPEED_TILES = 12f;
    public static final float BULLET_MAX_DISTANCE_TILES = 5f;
    public static final float SWORD_KEE_SPEED_TILES = 2f;
    public static final float SWORD_KEE_MAX_DISTANCE_TILES = 1.5f;
    public static final float FIRE_INTERVAL_SECONDS = 0.12f;
    public static final float PLAYER_INVINCIBILITY_SECONDS = 1f;
    public static final float PLAYER_RECOIL_UPWARD_FORCE = 120f; // Force applied when firing downwards
    public static final float FLOATING_MIN_SPEED = 90f;
    public static final float FLOATING_MAX_SPEED = 150f;
    public static final float FLOATING_MAX_TURN_DEGREES_PER_SECOND = 90f;
    public static final float FLOATING_BOUNCE_SPEED_MULTIPLIER = 1.35f;
    public static final float FLOATING_BOUNCE_MAX_SPEED = 220f;
    public static final float FLOATING_COLLISION_SEPARATION = 0.5f;

    // Rendering

    // Motion / collision / gameplay helpers
    public static final float HIT_BLINK_TIME = 0.2f;
    public static final float MOTION_STEP = 1f;
    public static final float MOTION_EPSILON = 0.0001f;
    public static final float GROUND_SENSOR_HEIGHT = 2f;
    public static final float GROUND_SENSOR_INSET = 2f;
    public static final float ANT_LEDGE_CHECK_DEPTH = 4f;
    public static final float ANT_LEDGE_CHECK_WIDTH = 3f;
    public static final float BULLET_SPAWN_OFFSET = 2f;
    public static final float PLAYER_STOMP_BOUNCE_FACTOR = 0.45f;
    public static final float INVINCIBILITY_BLINK_RATE = 12f;


    // Score formula
    public static final int SCORE_BASE = 3000;
    public static final int SCORE_GEM = 300;
    public static final int SCORE_STOMP_KILL = 1200;
    public static final int SCORE_SHOT_KILL = 800;
    public static final int SCORE_BLOCK_DESTROYED = 100;
    public static final int SCORE_MIN_TIME_BONUS = 500;
    public static final int SCORE_MAX_TIME_BONUS = 5500;
    public static final float SCORE_TARGET_CLEAR_SECONDS = 90f;
    private GameConfig() {
    }
}
