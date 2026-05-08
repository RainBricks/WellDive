package com.WellDive.ecs.components.types;

public enum AchievementName {
    ApexPredator("Apex_Predator.png"),
    ByAThread("By_a_Thread.png"),
    DefyingGravity("Defying_Gravity.png"),
    FrequentFlyer("Frequent_Flyer.png"),
    HangTimeMaster("Hang_Time_Master.png"),
    IntoTheAbyss("Into_the_Abyss.png"),
    JourneyToTheCore("Journey_to_the_Core.png"),
    LoadedWithLoot("Loaded_with_Loot.png"),
    NoviceAcrobat("Novice_Acrobat.png"),
    Pacifist("Pacifist.png"),
    PiercingStrike("Piercing_Strike.png"),
    RookieSlayer("Rookie_Slayer.png"),
    SerialStomper("Serial_Stomper.png"),
    SoClose("So_Close.png"),
    SpeedDiver("Speed_Diver.png"),
    ThatWasFast("That_Was_Fast.png"),
    Untouchable("Untouchable.png"),
    WeaponEnthusiast("Weapon_Enthusiast.png"),
    WindowShopper("Window_Shopper.png");

    private final String imageFileName;

    AchievementName(String imageFileName) {
        this.imageFileName = imageFileName;
    }

    public String getImageFileName() {
        return imageFileName;
    }
}
