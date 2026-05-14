package com.WellDive.ecs.systems;

import com.WellDive.ecs.components.*;
import com.badlogic.ashley.core.ComponentMapper;
import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.Family;
import com.badlogic.ashley.systems.IteratingSystem;

/**
 * System responsible for updating all time-based states across different components.
 */
public class TimerSystem extends IteratingSystem {
    private final ComponentMapper<HealthComponent> hm = ComponentMapper.getFor(HealthComponent.class);
    private final ComponentMapper<WeaponComponent> wm = ComponentMapper.getFor(WeaponComponent.class);
    private final ComponentMapper<HitBlinkComponent> hbm = ComponentMapper.getFor(HitBlinkComponent.class);

    public TimerSystem() {
        // Match entities that have any of these time-based components
        super(Family.one(HealthComponent.class, WeaponComponent.class).get());
    }

    @Override
    protected void processEntity(Entity entity, float deltaTime) {
        // Update Health-related timers (like invincibility)
        if (hm.has(entity)) {
            HealthComponent health = hm.get(entity);
            if (health.invincibilityRemaining > 0) {
                health.invincibilityRemaining -= deltaTime;
                if (health.invincibilityRemaining < 0) health.invincibilityRemaining = 0;
            }
        }

        // Update Weapon-related timers
        if (wm.has(entity)) {
            WeaponComponent weapon = wm.get(entity);
            if (weapon.cooldownRemaining > 0) {
                weapon.cooldownRemaining -= deltaTime;
                if (weapon.cooldownRemaining < 0) weapon.cooldownRemaining = 0;
            }
            if (weapon.recoilTimeRemaining > 0) {
                weapon.recoilTimeRemaining -= deltaTime;
                if (weapon.recoilTimeRemaining < 0) weapon.recoilTimeRemaining = 0;
            }
        }

        // Update hit blink timers
        if(hbm.has(entity)){
            HitBlinkComponent hitBlink = hbm.get(entity);
            if(hitBlink.blinkTimer > 0){
                hitBlink.blinkTimer -= deltaTime;
                if(hitBlink.blinkTimer < 0) hitBlink.blinkTimer = 0;
            }
        }
    }
}
