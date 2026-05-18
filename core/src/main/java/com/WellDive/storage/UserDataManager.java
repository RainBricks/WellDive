package com.WellDive.storage;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Preferences;

public class UserDataManager {

    private static UserDataManager userDataManager;
    private final Preferences preferences;

    private UserDataManager() {
        preferences = Gdx.app.getPreferences("WellDive_UserData");
    }

    public static UserDataManager getUserDataManager(){
        if(userDataManager == null){
            userDataManager = new UserDataManager();
        }
        return userDataManager;
    }

    // Save all login information
    public void saveLoginInfo(String userName, String email, String password, String avatarName, boolean saveUser, boolean savePass) {

        // UserName
        preferences.putString("userName", userName);

        // Email
        if (saveUser) {
            preferences.putString("email", email);
        } else {
            preferences.remove("email");
        }
        preferences.putBoolean("saveUser", saveUser);

        // Password
        if (savePass) {
            preferences.putString("password", password);
        } else {
            preferences.remove("password");
        }
        preferences.putBoolean("savePass", savePass);

        // Avatar
        preferences.putString("avatarName", avatarName);

        preferences.flush();
        Gdx.app.log("UserDataManager", "Login info successfully saved");
    }

    public void setVibration(boolean vibration) {
        preferences.putBoolean("vibration", vibration);
        preferences.flush();
        Gdx.app.log("UserDataManager", "Vibration successfully saved");
    }

    public void setVolume(float volume) {
        preferences.putFloat("volume", volume);
        preferences.flush();
        Gdx.app.log("UserDataManager", "Volume successfully saved");
    }

    public void clearLoginInfo() {

        // UserName
        preferences.remove("userName");

        // Email
        if (!isSaveUser()) {
            preferences.remove("email");
        }

        // Password
        if (!isSavePass()) {
            preferences.remove("password");
        }

        // Avatar
        preferences.remove("avatarName");

        // Prefs
        preferences.remove("volume");

        // Vibration
        preferences.remove("vibration");

        preferences.flush();
        Gdx.app.log("UserDataManager", "Login info successfully cleared");

    }

    public String getAvatarName() { return preferences.getString("avatarName","");}
    public String getUserName() { return preferences.getString("userName","");}
    public String getEmail() { return preferences.getString("email", ""); }
    public String getPassword() { return preferences.getString("password", ""); }
    public float getVolume() { return preferences.getFloat("volume", 0.5f); }
    public boolean isSaveUser() { return preferences.getBoolean("saveUser", false); }
    public boolean isSavePass() { return preferences.getBoolean("savePass", false); }
    public boolean isVibration() { return preferences.getBoolean("vibration", true); }

    public int incrementDeathCount() {
        String key = getDeathCountKey();
        int deathCount = preferences.getInteger(key, 0) + 1;
        preferences.putInteger(key, deathCount);
        preferences.flush();
        return deathCount;
    }

    private String getDeathCountKey() {
        String email = getEmail();
        if (email == null || email.isEmpty()) {
            return "deathCount";
        }
        return "deathCount_" + email.replaceAll("[^A-Za-z0-9]", "_");
    }
}
