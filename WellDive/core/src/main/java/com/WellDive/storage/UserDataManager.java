package com.WellDive.storage;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Preferences;

public class UserDataManager {
    private static final String PREF_NAME = "WellDive_UserData";

    private static Preferences getPrefs() {
        return Gdx.app.getPreferences(PREF_NAME);
    }

    // Save all login information
    public static void saveLoginInfo(String userName, String email, String password, String avatarName, boolean saveUser, boolean savePass) {
        Preferences prefs = getPrefs();

        // UserName
        prefs.putString("userName", userName);

        // Email
        if (saveUser) {
            prefs.putString("email", email);
        } else {
            prefs.remove("email");
        }
        prefs.putBoolean("saveUser", saveUser);

        // Password
        if (savePass) {
            prefs.putString("password", password);
        } else {
            prefs.remove("password");
        }
        prefs.putBoolean("savePass", savePass);

        // Avatar
        prefs.putString("avatarName", avatarName);

        prefs.flush();
        Gdx.app.log("UserDataManager", "Login info successfully saved");
    }

    public static void setVibration(boolean vibration) {
        Preferences prefs = getPrefs();
        prefs.putBoolean("vibration", vibration);
        prefs.flush();
        Gdx.app.log("UserDataManager", "Vibration successfully saved");
    }

    public static void setVolume(float volume) {
        Preferences prefs = getPrefs();
        prefs.putFloat("volume", volume);
        prefs.flush();
        Gdx.app.log("UserDataManager", "Volume successfully saved");
    }

    public static void clearLoginInfo() {
        Preferences prefs = getPrefs();

        // UserName
        prefs.remove("userName");

        // Email
        if (!isSaveUser()) {
            prefs.remove("email");
        }

        // Password
        if (!isSavePass()) {
            prefs.remove("password");
        }

        // Avatar
        prefs.remove("avatarName");

        prefs.flush();
        Gdx.app.log("UserDataManager", "Login info successfully cleared");

    }

    public static String getAvatarName() { return getPrefs().getString("avatarName","");}
    public static String getUserName() { return getPrefs().getString("userName","");}
    public static String getEmail() { return getPrefs().getString("email", ""); }
    public static String getPassword() { return getPrefs().getString("password", ""); }
    public static float getVolume() { return getPrefs().getFloat("volume", 0.5f); }
    public static boolean isSaveUser() { return getPrefs().getBoolean("saveUser", false); }
    public static boolean isSavePass() { return getPrefs().getBoolean("savePass", false); }
    public static boolean isVibration() { return getPrefs().getBoolean("vibration", true); }

    public static int incrementDeathCount() {
        Preferences prefs = getPrefs();
        String key = getDeathCountKey();
        int deathCount = prefs.getInteger(key, 0) + 1;
        prefs.putInteger(key, deathCount);
        prefs.flush();
        return deathCount;
    }

    private static String getDeathCountKey() {
        String email = getEmail();
        if (email == null || email.isEmpty()) {
            return "deathCount";
        }
        return "deathCount_" + email.replaceAll("[^A-Za-z0-9]", "_");
    }
}
