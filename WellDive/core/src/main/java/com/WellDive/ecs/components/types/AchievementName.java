package com.WellDive.ecs.components.types;

public enum AchievementName {
    ApexPredator("Apex Predator", "Apex_Predator.png", "Defeat 500 enemies in total."),
    ByAThread("By a Thread", "By_a_Thread.png", "Clear a zone with only 1 HP remaining."),
    DefyingGravity("Defying Gravity", "Defying_Gravity.png", "Pass one zone without touching the barrier."),
    FrequentFlyer("Frequent Flyer", "Frequent_Flyer.png", "Die a total of 100 times."),
    HangTimeMaster("Hang Time Master", "Hang_Time_Master.png", "Stay airborne continuously for more than 10 seconds."),
    JourneyToTheCore("Journey to the Core!", "Journey_to_the_Core.png", "Successfully beat the game."),
    LoadedWithLoot("Loaded with Loot", "Loaded_with_Loot.png", "Collect over 15 gems in a single run."),
    NoviceAcrobat("Novice Acrobat", "Novice_Acrobat.png", "Kill 2 enemies consecutively without touching the ground."),
    Pacifist("Pacifist", "Pacifist.png", "Complete an entire level without killing any enemies."),
    RookieSlayer("Rookie Slayer", "Rookie_Slayer.png", "Defeat 100 enemies in total."),
    SerialStomper("Serial Stomper", "Serial_Stomper.png", "Kill 10 enemies consecutively by stomping on them, without firing your weapon."),
    SoClose("So Close!", "So_Close.png", "Die during a Boss fight when the Boss has less than or equal to 10% HP remaining."),
    SpeedDiver("Speed Diver", "Speed_Diver.png", "Clear map3 in under 2 minutes."),
    ThatWasFast("That Was Fast...", "That_Was_Fast.png", "Die within 30 seconds of starting a run."),
    Untouchable("Untouchable", "Untouchable.png", "Clear a zone without taking any damage.");


    private final String displayName;
    private final String imageFileName;
    private final String description;

    AchievementName(String displayName, String imageFileName, String description) {
        this.displayName = displayName;
        this.imageFileName = imageFileName;
        this.description = description;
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

    public String getDescription() {
        return description;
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
