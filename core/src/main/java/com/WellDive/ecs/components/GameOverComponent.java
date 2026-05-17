package com.WellDive.ecs.components;

import com.WellDive.ecs.components.types.AchievementName;
import com.badlogic.ashley.core.Component;
import com.badlogic.gdx.utils.Array;

/** Marker component added to the player once the run has ended. */
public class GameOverComponent implements Component {
    public int finalScore;
    public int finalKills;
    public boolean levelComplete;
    public final Array<AchievementName> unlockedAchievements = new Array<>();
}
