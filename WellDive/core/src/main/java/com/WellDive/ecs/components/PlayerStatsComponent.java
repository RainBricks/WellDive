package com.WellDive.ecs.components;

import com.WellDive.game.state.PlayerVisualState;
import com.badlogic.ashley.core.Component;

public class PlayerStatsComponent implements Component {
    public int hp;
    public int mp;
    public int maxMp;
    public int coins;
    public float invincibilityRemaining;
    public float fireCooldownRemaining;
    public float recoilTimeRemaining;
    public boolean airShotUnlocked;
    public PlayerVisualState visualState = PlayerVisualState.STAND_RIGHT;
}
