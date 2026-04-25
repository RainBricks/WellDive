package com.WellDive.ecs.components;

import com.badlogic.ashley.core.Component;

/**
 * Component for enemy-specific data and state.
 */
public class EnemyComponent implements Component {
    public float moveSpeed;
    public boolean alive = true;


    public int coinReward = 5;
    public int contactDamage = 1;

}
