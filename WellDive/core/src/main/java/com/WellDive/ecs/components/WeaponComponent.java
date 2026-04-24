package com.WellDive.ecs.components;

import com.badlogic.ashley.core.Component;

/**
 * Common component for all types of weapons (melee, firearms, etc.)
 */
public class WeaponComponent implements Component {
    // Shared properties
    public float attackInterval;
    public float recoilForce;
    public float recoilTimeRemaining;

    // Shared state
    public float cooldownRemaining;
    public boolean wantsToAttack = false;
}
