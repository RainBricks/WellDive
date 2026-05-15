package com.WellDive.ecs.systems;

import static com.WellDive.game.GameConfig.MOTION_EPSILON;
import static com.WellDive.game.GameConfig.MOTION_STEP;

import com.WellDive.ecs.components.CollisionComponent;
import com.WellDive.ecs.components.FloatingMovementComponent;
import com.WellDive.ecs.components.TransformComponent;
import com.WellDive.ecs.components.VelocityComponent;
import com.WellDive.systems.CollisionSystem;
import com.WellDive.util.BoundsUtils;
import com.badlogic.ashley.core.ComponentMapper;
import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.Family;
import com.badlogic.ashley.systems.IteratingSystem;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Polygon;

public class FloatingMovementSystem extends IteratingSystem {
    private final ComponentMapper<FloatingMovementComponent> fm = ComponentMapper.getFor(FloatingMovementComponent.class);
    private final ComponentMapper<TransformComponent> tm = ComponentMapper.getFor(TransformComponent.class);
    private final ComponentMapper<CollisionComponent> cm = ComponentMapper.getFor(CollisionComponent.class);
    private final ComponentMapper<VelocityComponent> vm = ComponentMapper.getFor(VelocityComponent.class);
    private final Entity playerEntity;
    private final CollisionSystem collisionSystem;

    public FloatingMovementSystem(Entity playerEntity, CollisionSystem collisionSystem) {
        super(Family.all(
            FloatingMovementComponent.class,
            TransformComponent.class,
            CollisionComponent.class,
            VelocityComponent.class
        ).get());
        this.playerEntity = playerEntity;
        this.collisionSystem = collisionSystem;
    }

    @Override
    protected void processEntity(Entity floatingEntity, float deltaTime) {
        FloatingMovementComponent movement = fm.get(floatingEntity);
        VelocityComponent velocity = vm.get(floatingEntity);

        if (!movement.active) {
            velocity.vx = 0f;
            velocity.vy = 0f;
            return;
        }

        if (!movement.initialized) {
            FloatingMotion.initialize(movement, velocity);
        }

        if (movement.homing) {
            updateHoming(floatingEntity, movement, velocity, deltaTime);
        } else {
            FloatingMotion.applyVelocity(velocity, movement);
        }

        moveWithTerrainBounce(floatingEntity, movement, velocity, deltaTime);
    }

    private void updateHoming(
        Entity floatingEntity,
        FloatingMovementComponent movement,
        VelocityComponent velocity,
        float deltaTime
    ) {
        TransformComponent playerTransform = tm.get(playerEntity);
        CollisionComponent playerCollision = cm.get(playerEntity);
        if (playerTransform == null || playerCollision == null) {
            return;
        }

        TransformComponent floatingTransform = tm.get(floatingEntity);
        CollisionComponent floatingCollision = cm.get(floatingEntity);

        float playerCenterX = playerTransform.x + playerCollision.width * 0.5f;
        float playerCenterY = playerTransform.y + playerCollision.height * 0.5f;
        float floatingCenterX = floatingTransform.x + floatingCollision.width * 0.5f;
        float floatingCenterY = floatingTransform.y + floatingCollision.height * 0.5f;
        float dx = playerCenterX - floatingCenterX;
        float dy = playerCenterY - floatingCenterY;

        if (dx * dx + dy * dy <= MOTION_EPSILON) {
            return;
        }

        float targetHeadingDegrees = (float) Math.atan2(dy, dx) * MathUtils.radiansToDegrees;
        float maxTurnDegrees = movement.maxTurnDegreesPerSecond * deltaTime;
        movement.headingDegrees = FloatingMotion.turnToward(
            movement.headingDegrees,
            targetHeadingDegrees,
            maxTurnDegrees
        );
        FloatingMotion.applyVelocity(velocity, movement);
    }

    private void moveWithTerrainBounce(
        Entity floatingEntity,
        FloatingMovementComponent movement,
        VelocityComponent velocity,
        float deltaTime
    ) {
        TransformComponent transform = tm.get(floatingEntity);
        CollisionComponent collision = cm.get(floatingEntity);
        boolean bouncedX = moveHorizontally(transform, velocity, collision, deltaTime);
        boolean bouncedY = moveVertically(transform, velocity, collision, deltaTime);

        if (bouncedX || bouncedY) {
            FloatingMotion.strengthenBounce(velocity, movement);
        }
    }

    private boolean moveHorizontally(
        TransformComponent transform,
        VelocityComponent velocity,
        CollisionComponent collision,
        float deltaTime
    ) {
        float remaining = velocity.vx * deltaTime;

        while (!MathUtils.isZero(remaining, MOTION_EPSILON)) {
            float step = MathUtils.clamp(remaining, -MOTION_STEP, MOTION_STEP);
            Polygon nextPolygon = BoundsUtils.getWorldPolygon(
                transform.x + step,
                transform.y,
                collision.localPolygon
            );

            if (collisionSystem.collidesWithTerrain(nextPolygon)) {
                velocity.vx = -velocity.vx;
                return true;
            }

            transform.x += step;
            remaining -= step;
        }

        return false;
    }

    private boolean moveVertically(
        TransformComponent transform,
        VelocityComponent velocity,
        CollisionComponent collision,
        float deltaTime
    ) {
        float remaining = velocity.vy * deltaTime;

        while (!MathUtils.isZero(remaining, MOTION_EPSILON)) {
            float step = MathUtils.clamp(remaining, -MOTION_STEP, MOTION_STEP);
            Polygon nextPolygon = BoundsUtils.getWorldPolygon(
                transform.x,
                transform.y + step,
                collision.localPolygon
            );

            if (collisionSystem.collidesWithTerrain(nextPolygon)) {
                velocity.vy = -velocity.vy;
                return true;
            }

            transform.y += step;
            remaining -= step;
        }

        return false;
    }
}
