package com.WellDive.game;

import com.WellDive.ecs.components.HealthComponent;
import com.WellDive.ecs.components.PlayerComponent;
import com.WellDive.ecs.components.types.AchievementName;
import com.WellDive.ecs.components.types.MapName;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.JsonReader;
import com.badlogic.gdx.utils.JsonValue;
import com.badlogic.gdx.utils.ObjectSet;

public final class AchievementEvaluator {
    private AchievementEvaluator() {
    }

    public static Array<AchievementName> evaluateLevelComplete(PlayerComponent player, HealthComponent health, double clearTimeSeconds, MapName mapName) {
        Array<AchievementName> unlockedAchievements = new Array<>();

        addIfUnlocked(unlockedAchievements, AchievementName.ByAThread, isByAThread(health));
        addIfUnlocked(unlockedAchievements, AchievementName.NoviceAcrobat, isNoviceAcrobat(player));
        addIfUnlocked(unlockedAchievements, AchievementName.DefyingGravity, isDefyingGravity(player));
        addIfUnlocked(unlockedAchievements, AchievementName.HangTimeMaster, isHangTimeMaster(player));
        addIfUnlocked(unlockedAchievements, AchievementName.SerialStomper, isSerialStomper(player));
        addIfUnlocked(unlockedAchievements, AchievementName.SpeedDiver, isSpeedDiver(clearTimeSeconds, mapName));
        addIfUnlocked(unlockedAchievements, AchievementName.LoadedWithLoot, isLoadedWithLoot(player));
        addIfUnlocked(unlockedAchievements, AchievementName.Pacifist, isPacifist(player));
        addIfUnlocked(unlockedAchievements, AchievementName.Untouchable, isUntouchable(player));
        addIfUnlocked(unlockedAchievements, AchievementName.RookieSlayer, isRookieSlayer(player));
        addIfUnlocked(unlockedAchievements, AchievementName.ApexPredator, isApexPredator(player));
        return unlockedAchievements;
    }

    public static Array<AchievementName> evaluateRunFailed(PlayerComponent player, double clearTimeSeconds, int totalDeaths, HealthComponent bossHealth) {
        Array<AchievementName> unlockedAchievements = new Array<>();

        addIfUnlocked(unlockedAchievements, AchievementName.ThatWasFast, isThatWasFast(clearTimeSeconds));
        addIfUnlocked(unlockedAchievements, AchievementName.FrequentFlyer, isFrequentFlyer(totalDeaths));
        addIfUnlocked(unlockedAchievements, AchievementName.SoClose, isSoClose(bossHealth));
        return unlockedAchievements;
    }

    public static Array<AchievementName> evaluateCompletedMaps(String completedMapsResponse) {
        Array<AchievementName> unlockedAchievements = new Array<>();

        addIfUnlocked(unlockedAchievements, AchievementName.JourneyToTheCore, isJourneyToTheCore(completedMapsResponse));
        return unlockedAchievements;
    }

    private static boolean isJourneyToTheCore(String completedMapsResponse) {
        if (completedMapsResponse == null || completedMapsResponse.trim().isEmpty()) {
            return false;
        }

        ObjectSet<Integer> completedMapIds = new ObjectSet<>();
        JsonValue root = new JsonReader().parse(completedMapsResponse);
        if (root.isArray()) {
            for (JsonValue row = root.child; row != null; row = row.next) {
                addCompletedMapId(completedMapIds, row);
            }
        } else {
            addCompletedMapId(completedMapIds, root);
        }

        for (MapName mapName : MapName.values()) {
            if (!completedMapIds.contains(mapName.getMapId())) {
                return false;
            }
        }
        return true;
    }
    private static boolean isByAThread(HealthComponent health) {
        return health != null && health.hp == 1;
    }
    private static boolean isNoviceAcrobat(PlayerComponent player) {
        return player != null && player.maxAirborneKillStreak >= 2;
    }
    private static boolean isDefyingGravity(PlayerComponent player) {
        return player != null && !player.touchedBarrier;
    }
    private static boolean isHangTimeMaster(PlayerComponent player) {
        return player != null && player.maxAirborneTime > 10f;
    }
    private static boolean isSerialStomper(PlayerComponent player) {
        return player != null && player.maxStompKillStreak >= 10;
    }
    private static boolean isSpeedDiver(double clearTimeSeconds, MapName mapName) {
        return mapName != null && mapName.getMapId() == 3 && clearTimeSeconds < 120;
    }
    private static boolean isLoadedWithLoot(PlayerComponent player) {
        return player != null && player.gemsCollected > 15;
    }
    private static boolean isPacifist(PlayerComponent player) {
        return player != null && player.kills == 0;
    }
    private static boolean isUntouchable(PlayerComponent player) {
        return player != null && !player.tookDamage;
    }
    private static boolean isThatWasFast(double clearTimeSeconds) {
        return clearTimeSeconds <= 30;
    }
    private static boolean isFrequentFlyer(int totalDeaths) {
        return totalDeaths >= 100;
    }
    private static boolean isSoClose(HealthComponent bossHealth) {
        return bossHealth != null && bossHealth.maxHp > 0 && bossHealth.hp > 0 && bossHealth.hp <= bossHealth.maxHp * 0.1f;
    }
    private static boolean isRookieSlayer(PlayerComponent player){
        return player !=null && player.kills > 100;
    }
    private static boolean isApexPredator(PlayerComponent player){
        return player !=null && player.kills > 500;
    }

    private static void addCompletedMapId(ObjectSet<Integer> completedMapIds, JsonValue row) {
        JsonValue mapIdValue = row.get("map_id");
        if (mapIdValue != null && !mapIdValue.isNull()) {
            completedMapIds.add(mapIdValue.asInt());
        }
    }

    private static void addIfUnlocked(Array<AchievementName> achievements, AchievementName achievement, boolean unlocked) {
        if (unlocked) {
            achievements.add(achievement);
        }
    }
}
