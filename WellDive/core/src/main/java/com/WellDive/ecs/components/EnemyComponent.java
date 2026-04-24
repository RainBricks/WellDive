package com.WellDive.ecs.components;

import com.badlogic.ashley.core.Component;
import com.badlogic.gdx.math.Rectangle;

/**
 * Component for enemy-specific data and state.
 */
public class EnemyComponent implements Component {
    public float moveSpeed;
    public boolean alive = true;


    public int coinReward = 5;
    public int contactDamage = 1;


    // Collision bounds for different parts of the enemy
    public Rectangle bodyLocalBounds;
    public Rectangle topLocalBounds;
    public Rectangle hitLocalBounds;
}// TODO: These Rectangles should not exist here
