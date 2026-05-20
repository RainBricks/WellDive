package com.WellDive.ecs.components;

import com.WellDive.ecs.components.types.Attacker;
import com.badlogic.ashley.core.Component;

/**
 * Component to identify the player entity.
 */
public class PlayerComponent implements Component {
    public int coins;
    public int kills;
    public int stompKills;
    public int shotKills;
    public int stompKillStreak;
    public int maxStompKillStreak;
    public int blocksDestroyed;
    public int gemsCollected;
    public boolean tookDamage;
    public int airborneKillStreak;
    public int maxAirborneKillStreak;
    public float airborneTime;
    public float maxAirborneTime;
    public boolean grounded;
    public boolean defyingGravityTrackingStarted;
    public boolean touchedBarrier;
    public boolean airAttackUnlocked;
}
