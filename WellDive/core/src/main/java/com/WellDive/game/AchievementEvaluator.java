package com.WellDive.game;

import com.WellDive.ecs.components.HealthComponent;
import com.WellDive.ecs.components.PlayerComponent;
import com.WellDive.ecs.components.types.AchievementName;
import com.badlogic.gdx.utils.Array;

public final class AchievementEvaluator {
    private AchievementEvaluator() {
    }

    public static Array<AchievementName> evaluateLevelComplete(PlayerComponent player, HealthComponent health, double clearTimeSeconds) {
        Array<AchievementName> unlockedAchievements = new Array<>();

        addIfUnlocked(unlockedAchievements, AchievementName.ByAThread, isByAThread(health));

        return unlockedAchievements;
    }

    private static boolean isByAThread(HealthComponent health) {
        return health != null && health.hp == 1;
    }

    private static void addIfUnlocked(Array<AchievementName> achievements, AchievementName achievement, boolean unlocked) {
        if (unlocked) {
            achievements.add(achievement);
        }
    }
}
