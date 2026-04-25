package com.WellDive.ecs.components;

import com.badlogic.ashley.core.Component;
import com.badlogic.gdx.math.Rectangle;

/**
 * Gameplay hitboxes used for attacks, stomps, and contact checks.
 * Physical terrain movement still belongs to CollisionComponent.
 */
public class HitboxComponent implements Component {
    /** Main contact area used for body damage and AI footprint checks. */
    public Rectangle bodyLocalBounds;

    /** Small top area that lets the player stomp the enemy. */
    public Rectangle topLocalBounds;

    /** Area that can be damaged by bullets or other attacks. */
    public Rectangle hitLocalBounds;
}
