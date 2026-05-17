package com.WellDive.ecs.components;

import com.badlogic.ashley.core.Component;

/**
 * Component for entities with health and damage vulnerability states.
 */
public class HealthComponent implements Component {
    public int hp;
    public int maxHp;
    public float invincibilityRemaining;
    public boolean isHealthVisible = false;
}
