package com.WellDive.ecs.components;

import com.badlogic.ashley.core.Component;

/**
 * Component for enemy-specific data and state.
 */
public class EnemyComponent implements Component {
    public enum DamageSource {
        UNKNOWN,
        STOMP,
        ATTACK
    }

    public float moveSpeed;
    public boolean alive = true;
    public int contactDamage = 1;
    public DamageSource lastDamageSource = DamageSource.UNKNOWN;
    public Runnable deathStrategy;
    public boolean disposeAfterDamage = false;
}
