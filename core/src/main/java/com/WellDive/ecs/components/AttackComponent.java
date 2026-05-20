package com.WellDive.ecs.components;

import com.WellDive.ecs.components.types.Attacker;
import com.badlogic.ashley.core.Component;
import com.badlogic.ashley.core.Entity;

import java.util.HashSet;
import java.util.Set;

/**
 * Component for bullet-specific data.
 */
public class AttackComponent implements Component {
    public Attacker owner = Attacker.PLAYER;
    public int damage = 1;
    public float maxDistance = 0f;
    public float distanceTravelled = 0f;
    public boolean destroyOnHit = true;
    public boolean ignoreTerrain = false;

    public Set<Entity> hitEntities = new HashSet<>();

}
