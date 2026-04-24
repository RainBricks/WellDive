package com.WellDive.ecs.systems;

import com.WellDive.ecs.components.PlayerComponent;
import com.WellDive.ecs.components.WeaponComponent;
import com.badlogic.ashley.core.ComponentMapper;
import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.Family;
import com.badlogic.ashley.systems.IteratingSystem;

/**
 * System responsible for updating all time-based states across different components.
 */
public class TimerSystem extends IteratingSystem {
    private final ComponentMapper<PlayerComponent> pm = ComponentMapper.getFor(PlayerComponent.class);
    private final ComponentMapper<WeaponComponent> wm = ComponentMapper.getFor(WeaponComponent.class);

    public TimerSystem() {
        // Match entities that have either PlayerComponent OR WeaponComponent
        super(Family.one(PlayerComponent.class, WeaponComponent.class).get());
    }

    @Override
    protected void processEntity(Entity entity, float deltaTime) {
        // Update Player-specific timers
        if (pm.has(entity)) {
            PlayerComponent player = pm.get(entity);

            if (player.invincibilityRemaining > 0) {
                player.invincibilityRemaining -= deltaTime;
                if (player.invincibilityRemaining < 0) player.invincibilityRemaining = 0;
            }

            if (player.recoilTimeRemaining > 0) {
                player.recoilTimeRemaining -= deltaTime;
                if (player.recoilTimeRemaining < 0) player.recoilTimeRemaining = 0;
            }
        }

        // Update Weapon-specific timers (Universal for any entity with a weapon)
        if (wm.has(entity)) {
            WeaponComponent weapon = wm.get(entity);

            if (weapon.cooldownRemaining > 0) {
                weapon.cooldownRemaining -= deltaTime;
                if (weapon.cooldownRemaining < 0) weapon.cooldownRemaining = 0;
            }
        }
    }
}
