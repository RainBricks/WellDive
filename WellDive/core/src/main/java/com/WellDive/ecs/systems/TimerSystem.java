package com.WellDive.ecs.systems;

import com.WellDive.ecs.components.PlayerStatsComponent;
import com.badlogic.ashley.core.ComponentMapper;
import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.Family;
import com.badlogic.ashley.systems.IteratingSystem;

/**
 * System responsible for updating time-based states in PlayerStatsComponent.
 */
public class TimerSystem extends IteratingSystem {
    private final ComponentMapper<PlayerStatsComponent> sm = ComponentMapper.getFor(PlayerStatsComponent.class);

    public TimerSystem() {
        super(Family.all(PlayerStatsComponent.class).get());
    }

    @Override
    protected void processEntity(Entity entity, float deltaTime) {
        PlayerStatsComponent stats = sm.get(entity);

        // Update invincibility timer
        if (stats.invincibilityRemaining > 0) {
            stats.invincibilityRemaining -= deltaTime;
            if (stats.invincibilityRemaining < 0) stats.invincibilityRemaining = 0;
        }

        // Update fire cooldown timer
        if (stats.fireCooldownRemaining > 0) {
            stats.fireCooldownRemaining -= deltaTime;
            if (stats.fireCooldownRemaining < 0) stats.fireCooldownRemaining = 0;
        }

        // Update recoil timer
        if (stats.recoilTimeRemaining > 0) {
            stats.recoilTimeRemaining -= deltaTime;
            if (stats.recoilTimeRemaining < 0) stats.recoilTimeRemaining = 0;
        }
    }
}
