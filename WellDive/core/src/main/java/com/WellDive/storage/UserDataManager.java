package com.WellDive.storage;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Preferences;

public class UserDataManager {
    private static final String PREF_NAME = "WellDive_UserData";

    private static Preferences getPrefs() {
        return Gdx.app.getPreferences(PREF_NAME);
    }

    // Save all login information
    public static void saveLoginInfo(String userName,String email, String password, boolean saveUser, boolean savePass) {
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

        prefs.flush();
    }

    public static String getUserName() { return getPrefs().getString("userName","");}
    public static String getEmail() { return getPrefs().getString("email", ""); }
    public static String getPassword() { return getPrefs().getString("password", ""); }
    public static boolean isSaveUser() { return getPrefs().getBoolean("saveUser", false); }
    public static boolean isSavePass() { return getPrefs().getBoolean("savePass", false); }
}
