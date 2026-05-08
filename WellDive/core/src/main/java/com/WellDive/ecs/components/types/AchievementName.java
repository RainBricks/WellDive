package com.WellDive.ecs.components.types;

public enum AchievementName {
    ApexPredator("Apex Predator", "Apex_Predator.png"),
    ByAThread("By a Thread", "By_a_Thread.png"),
    DefyingGravity("Defying Gravity", "Defying_Gravity.png"),
    FrequentFlyer("Frequent Flyer", "Frequent_Flyer.png"),
    HangTimeMaster("Hang Time Master", "Hang_Time_Master.png"),
    IntoTheAbyss("Into the Abyss", "Into_the_Abyss.png"),
    JourneyToTheCore("Journey to the Core", "Journey_to_the_Core.png"),
    LoadedWithLoot("Loaded with Loot", "Loaded_with_Loot.png"),
    NoviceAcrobat("Novice Acrobat", "Novice_Acrobat.png"),
    Pacifist("Pacifist", "Pacifist.png"),
    PiercingStrike("Piercing Strike", "Piercing_Strike.png"),
    RookieSlayer("Rookie Slayer", "Rookie_Slayer.png"),
    SerialStomper("Serial Stomper", "Serial_Stomper.png"),
    SoClose("So Close", "So_Close.png"),
    SpeedDiver("Speed Diver", "Speed_Diver.png"),
    ThatWasFast("That Was Fast", "That_Was_Fast.png"),
    Untouchable("Untouchable", "Untouchable.png"),
    WeaponEnthusiast("Weapon Enthusiast", "Weapon_Enthusiast.png"),
    WindowShopper("Window Shopper", "Window_Shopper.png");

    private final String displayName;
    private final String imageFileName;

    AchievementName(String displayName, String imageFileName) {
        this.displayName = displayName;
        this.imageFileName = imageFileName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getStorageName() {
        return name();
    }

    public String getImageFileName() {
        return imageFileName;
    }

    public static AchievementName fromStoredValue(String value) {
        for (AchievementName achievement : values()) {
            if (achievement.name().equals(value) || achievement.getStorageName().equals(value)) {
                return achievement;
            }
        }
        throw new IllegalArgumentException("Unknown achievement: " + value);
    }
}
