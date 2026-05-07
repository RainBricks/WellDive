package com.WellDive.ecs.components;

import com.badlogic.ashley.core.Component;

/**
 * Component to identify the player entity.
 */
public class PlayerComponent implements Component {
    public int coins;
    public int kills;
    public int stompKills;
    public int shotKills;
    public int blocksDestroyed;
    public int gemsCollected;
    public boolean airAttackUnlocked;
}
