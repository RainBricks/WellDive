package com.WellDive.util;

/** Gameplay constants that should stay consistent across screens and systems. */
public final class Constants {
    public static final String LOGIN_UI_SKIN_PATH = "ui/commodore-64/uiskin.json";
    public static final String LOCAL_AVATAR_PATH = "avatars";
    public static final String LOGIN_URL = "https://studev.groept.be/api/a25pt301/login";
    public static final String REGISTER_URL = "https://studev.groept.be/api/a25pt301/register";
    public static final String PING_URL = "https://studev.groept.be/api/a25pt301/ping";
    public static final String LOGOUT_URL = "https://studev.groept.be/api/a25pt301/logout";
    public static final String POST_AVATAR_URL = "https://a25pt301.studev.groept.be/upload.php";
    public static final String GET_AVATAR_URL = "https://a25pt301.studev.groept.be/images/avatar";
    public static final float PING_INTERVAL_SECONDS = 30f;
    public static final float CLEAR_RED = 0.08f;
    public static final float CLEAR_GREEN = 0.11f;
    public static final float CLEAR_BLUE = 0.16f;


    private Constants() {
    }
}
