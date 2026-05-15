package com.WellDive.ecs.components;

import static com.WellDive.game.GameConfig.FLOATING_BOUNCE_MAX_SPEED;
import static com.WellDive.game.GameConfig.FLOATING_BOUNCE_SPEED_MULTIPLIER;
import static com.WellDive.game.GameConfig.FLOATING_COLLISION_SEPARATION;
import static com.WellDive.game.GameConfig.FLOATING_MAX_SPEED;
import static com.WellDive.game.GameConfig.FLOATING_MAX_TURN_DEGREES_PER_SECOND;
import static com.WellDive.game.GameConfig.FLOATING_MIN_SPEED;

import com.badlogic.ashley.core.Component;

public class FloatingMovementComponent implements Component {
    public boolean active;
    public boolean homing;
    public boolean initialized;
    public float speed;
    public float headingDegrees;
    public float minSpeed = FLOATING_MIN_SPEED;
    public float maxSpeed = FLOATING_MAX_SPEED;
    public float maxTurnDegreesPerSecond = FLOATING_MAX_TURN_DEGREES_PER_SECOND;
    public float bounceSpeedMultiplier = FLOATING_BOUNCE_SPEED_MULTIPLIER;
    public float bounceMaxSpeed = FLOATING_BOUNCE_MAX_SPEED;
    public float collisionSeparation = FLOATING_COLLISION_SEPARATION;
}
