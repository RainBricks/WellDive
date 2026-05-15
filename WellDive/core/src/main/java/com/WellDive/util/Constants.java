package com.WellDive.util;

import com.badlogic.gdx.graphics.Color;

/** Gameplay constants that should stay consistent across screens and systems. */
public final class Constants {
    // URLs
    public static final String LOGIN_URL = "https://studev.groept.be/api/a25pt301/login";
    public static final String REGISTER_URL = "https://studev.groept.be/api/a25pt301/register";
    public static final String PING_URL = "https://studev.groept.be/api/a25pt301/ping";
    public static final String LOGOUT_URL = "https://studev.groept.be/api/a25pt301/logout";
    public static final String STATISTICS_URL = "https://studev.groept.be/api/a25pt301/statistics";
    public static final String SUBMIT_LEVEL_RECORD_URL = "https://studev.groept.be/api/a25pt301/submit_level_record";
    public static final String UPDATE_USER_STATS_URL = "https://studev.groept.be/api/a25pt301/update_user_stats";
    public static final String LEADERBOARD_URL = "https://studev.groept.be/api/a25pt301/leaderboard";
    public static final String UNLOCK_ACHIEVEMENT_URL = "https://studev.groept.be/api/a25pt301/unlock_achievement";
    public static final String GET_USER_ACHIEVEMENTS_URL = "https://studev.groept.be/api/a25pt301/get_user_achievements";
    public static final String GET_COMPLETED_MAPS_URL = "https://studev.groept.be/api/a25pt301/get_completed_maps";
    public static final String POST_URL = "https://a25pt301.studev.groept.be/upload.php";
    public static final String GET_AVATAR_URL = "https://a25pt301.studev.groept.be/images/avatar";
    public static final String GET_ACHIEVEMENT_URL = "https://a25pt301.studev.groept.be/images/achievement";

    // UI asset paths
    public static final String LEFT_HEART_PATH = "images/touchcontrol/HeartLeft.png";
    public static final String RIGHT_HEART_PATH = "images/touchcontrol/HeartRight.png";
    public static final String JUMP_HEART_PATH = "images/touchcontrol/HeartUp.png";
    public static final String SETTINGS_ICON_PATH = "images/settings/settings.png";
    public static final String LOGIN_UI_SKIN_PATH = "ui/commodore-64/uiskin.json";
    public static final String LOCAL_AVATAR_PATH = "avatars";
    public static final String LOCAL_ACHIEVEMENT_PATH = "achievements";

    public static final String FOXY_PREVIEW_PATH = "ui/previews/foxy.png";
    public static final String NARUTO_PREVIEW_PATH = "ui/previews/naruto.png";
    public static final String MARIO_PLAYER_PREVIEW_PATH = "ui/previews/mario.png";

    public static final String DOWNWELL_MAP_PREVIEW_PATH = "ui/previews/downwellmap.png";
    public static final String MARIO_MAP_PREVIEW_PATH = "ui/previews/mariomap.png";
    public static final String MARIO_MAP2_PREVIEW_PATH = "ui/previews/mariomap2.png";
    public static final String KONOHA_MAP_PREVIEW_PATH = "ui/previews/konohamap.png";

    // HUD
    public static final float HUD_FONT_SCALE = 2.7f;
    public static final float HUD_TEXT_SHADOW_OFFSET = 3f;
    public static final float HUD_MIN_MARGIN_X = 52f;
    public static final float HUD_MARGIN_X_RATIO = 0.055f;
    public static final float HUD_MIN_TOP_MARGIN = 44f;
    public static final float HUD_TOP_MARGIN_RATIO = 0.035f;
    public static final float HUD_HORIZONTAL_GAP = 42f;

    // Touch controls
    public static final float BUTTON_MAX_HEIGHT = 232f;
    public static final float BUTTON_HEIGHT_RATIO = 0.27f;
    public static final float BUTTON_MIN_SIDE_PADDING = 68f;
    public static final float BUTTON_SIDE_PADDING_RATIO = 0.085f;
    public static final float BUTTON_MIN_BOTTOM_PADDING = 54f;
    public static final float BUTTON_BOTTOM_PADDING_RATIO = 0.055f;
    public static final float BUTTON_GAP = 24f;
    public static final int MAX_TOUCH_POINTERS = 10;

    // Camera / minimap
    public static final float WORLD_CAMERA_ZOOM = 0.15f;
    public static final float MINIMAP_MAX_WIDTH = 220f;
    public static final float MINIMAP_MAX_HEIGHT = 320f;
    public static final float MINIMAP_RIGHT_MARGIN = 28f;
    public static final float MINIMAP_TOP_MARGIN = 28f;
    public static final float MINIMAP_PADDING = 10f;
    public static final float MINIMAP_MIN_MARKER_RADIUS = 3f;
    public static final float MINIMAP_PLAYER_MARKER_RADIUS = 5f;

    // Minimap colors
    public static final Color MINIMAP_BACKGROUND_COLOR = new Color(0.07f, 0.09f, 0.12f, 1f);
    public static final Color MINIMAP_UNBREAKABLE_COLOR = new Color(0.88f, 0.9f, 0.95f, 1f);
    public static final Color MINIMAP_BREAKABLE_COLOR = new Color(0.55f, 0.6f, 0.68f, 1f);
    public static final Color MINIMAP_GEM_COLOR = new Color(0.86f, 0.49f, 0.95f, 1f);
    public static final Color MINIMAP_ANT_COLOR = new Color(0.96f, 0.35f, 0.22f, 1f);
    public static final Color MINIMAP_PLAYER_COLOR = new Color(0.28f, 0.9f, 1f, 1f);
    public static final Color MINIMAP_VIEWPORT_COLOR = new Color(1f, 0.92f, 0.42f, 1f);
    public static final Color MINIMAP_BORDER_COLOR = new Color(0.92f, 0.94f, 0.98f, 1f);

    // Heartbeat interval
    public static final float PING_INTERVAL_SECONDS = 30f;

    // General
    public static final float CLEAR_RED = 0.08f;
    public static final float CLEAR_GREEN = 0.11f;
    public static final float CLEAR_BLUE = 0.16f;

    private Constants() {
    }
}
