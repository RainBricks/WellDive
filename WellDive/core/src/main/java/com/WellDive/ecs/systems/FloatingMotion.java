package com.WellDive.ecs.systems;

import static com.WellDive.game.GameConfig.MOTION_EPSILON;

import com.WellDive.ecs.components.FloatingMovementComponent;
import com.WellDive.ecs.components.VelocityComponent;
import com.badlogic.gdx.math.MathUtils;

final class FloatingMotion {
    private FloatingMotion() {
    }

    static void initialize(FloatingMovementComponent movement, VelocityComponent velocity) {
        movement.initialized = true;
        movement.speed = MathUtils.random(movement.minSpeed, movement.maxSpeed);
        movement.headingDegrees = MathUtils.random(0f, 360f);
        applyVelocity(velocity, movement);
    }

    static void applyVelocity(VelocityComponent velocity, FloatingMovementComponent movement) {
        velocity.vx = MathUtils.cosDeg(movement.headingDegrees) * movement.speed;
        velocity.vy = MathUtils.sinDeg(movement.headingDegrees) * movement.speed;
    }

    static float turnToward(float currentDegrees, float targetDegrees, float maxTurnDegrees) {
        float delta = shortestAngleDelta(currentDegrees, targetDegrees);
        float clampedDelta = MathUtils.clamp(delta, -maxTurnDegrees, maxTurnDegrees);
        return normalizeDegrees(currentDegrees + clampedDelta);
    }

    static void strengthenBounce(VelocityComponent velocity, FloatingMovementComponent movement) {
        float speed = (float) Math.sqrt(speedSquared(velocity));
        if (speed <= MOTION_EPSILON) {
            return;
        }

        float strengthenedSpeed = MathUtils.clamp(
            speed * movement.bounceSpeedMultiplier,
            movement.minSpeed,
            movement.bounceMaxSpeed
        );
        float scale = strengthenedSpeed / speed;
        velocity.vx *= scale;
        velocity.vy *= scale;

        syncFromVelocity(movement, velocity, strengthenedSpeed);
    }

    static float strengthenedSpeed(VelocityComponent velocity, FloatingMovementComponent movement) {
        float speed = (float) Math.sqrt(speedSquared(velocity));
        if (speed <= MOTION_EPSILON) {
            speed = Math.max(movement.speed, movement.minSpeed);
        }
        return MathUtils.clamp(
            speed * movement.bounceSpeedMultiplier,
            movement.minSpeed,
            movement.bounceMaxSpeed
        );
    }

    static void syncFromVelocity(FloatingMovementComponent movement, VelocityComponent velocity, float speed) {
        movement.initialized = true;
        movement.speed = speed;
        movement.headingDegrees = normalizeDegrees(
            (float) Math.atan2(velocity.vy, velocity.vx) * MathUtils.radiansToDegrees
        );
    }

    static float speedSquared(VelocityComponent velocity) {
        return velocity.vx * velocity.vx + velocity.vy * velocity.vy;
    }

    static float normalizeDegrees(float degrees) {
        float normalized = degrees % 360f;
        if (normalized < 0f) {
            normalized += 360f;
        }
        return normalized;
    }

    private static float shortestAngleDelta(float currentDegrees, float targetDegrees) {
        return normalizeDegrees(targetDegrees - currentDegrees + 180f) - 180f;
    }
}
