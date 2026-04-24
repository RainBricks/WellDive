package com.WellDive.ecs.systems;

import com.WellDive.ecs.components.CollisionComponent;
import com.WellDive.ecs.components.GravityComponent;
import com.WellDive.ecs.components.TransformComponent;
import com.WellDive.ecs.components.VelocityComponent;
import com.WellDive.systems.CollisionSystem;
import com.WellDive.util.BoundsUtils;
import com.badlogic.ashley.core.ComponentMapper;
import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.Family;
import com.badlogic.ashley.systems.IteratingSystem;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;

import static com.WellDive.game.GameConfig.*;

public class PhysicsSystem extends IteratingSystem {
    private final ComponentMapper<TransformComponent> tm = ComponentMapper.getFor(TransformComponent.class);
    private final ComponentMapper<VelocityComponent> vm = ComponentMapper.getFor(VelocityComponent.class);
    private final ComponentMapper<CollisionComponent> cm = ComponentMapper.getFor(CollisionComponent.class);
    private final ComponentMapper<GravityComponent> gm = ComponentMapper.getFor(GravityComponent.class);

    private final CollisionSystem collisionSystem;
    private float gravity;
    private float maxFallSpeed;

    public PhysicsSystem(CollisionSystem collisionSystem, float gravity, float maxFallSpeed) {
        super(Family.all(TransformComponent.class, VelocityComponent.class, CollisionComponent.class).get());
        this.collisionSystem = collisionSystem;
        this.gravity = gravity;
        this.maxFallSpeed = maxFallSpeed;
    }

    @Override
    protected void processEntity(Entity entity, float deltaTime) {
        TransformComponent transform = tm.get(entity);
        VelocityComponent velocity = vm.get(entity);
        CollisionComponent collision = cm.get(entity);

        // Apply gravity only if entity has GravityComponent
        if (gm.has(entity)) {
            velocity.vy -= gravity * deltaTime;
            if (velocity.vy < -maxFallSpeed) {
                velocity.vy = -maxFallSpeed;
            }
        }

        // Horizontal movement
        moveHorizontally(transform, velocity.vx * deltaTime, collision);

        // Vertical movement
        moveVertically(transform, velocity, collision, deltaTime);
    }

    private void moveHorizontally(TransformComponent transform, float distance, CollisionComponent collision) {
        float remaining = distance;
        while (!MathUtils.isZero(remaining, MOTION_EPSILON)) {
            float step = MathUtils.clamp(remaining, -MOTION_STEP, MOTION_STEP);
            Rectangle nextBounds = BoundsUtils.getWorldBounds(
                transform.x + step,
                transform.y,
                collision.width,
                collision.localBounds,
                transform.facingLeft
            );

            if (collisionSystem.collidesWithTerrain(nextBounds)) {
                break;
            }

            transform.x += step;
            remaining -= step;
        }
    }

    private void moveVertically(TransformComponent transform, VelocityComponent velocity, CollisionComponent collision, float deltaTime) {
        float distance = velocity.vy * deltaTime;
        float remaining = distance;

        while (!MathUtils.isZero(remaining, MOTION_EPSILON)) {
            float step = MathUtils.clamp(remaining, -MOTION_STEP, MOTION_STEP);
            Rectangle nextBounds = BoundsUtils.getWorldBounds(
                transform.x,
                transform.y + step,
                collision.width,
                collision.localBounds,
                transform.facingLeft
            );

            if (collisionSystem.collidesWithTerrain(nextBounds)) {
                velocity.vy = 0; // Stop vertical movement on collision
                break;
            }

            transform.y += step;
            remaining -= step;
        }
    }
}
