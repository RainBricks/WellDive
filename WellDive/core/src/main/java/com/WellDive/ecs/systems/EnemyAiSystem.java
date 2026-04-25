package com.WellDive.ecs.systems;

import com.WellDive.ecs.components.CollisionComponent;
import com.WellDive.ecs.components.EnemyComponent;
import com.WellDive.ecs.components.HitboxComponent;
import com.WellDive.ecs.components.TransformComponent;
import com.WellDive.ecs.components.VelocityComponent;
import com.WellDive.systems.CollisionSystem;
import com.WellDive.util.BoundsUtils;
import com.badlogic.ashley.core.ComponentMapper;
import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.Family;
import com.badlogic.ashley.systems.IteratingSystem;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.math.Rectangle;

import static com.WellDive.game.GameConfig.ANT_LEDGE_CHECK_DEPTH;
import static com.WellDive.game.GameConfig.ANT_LEDGE_CHECK_WIDTH;

/**
 * System responsible for enemy AI behavior, such as patrolling and ledge detection.
 */
public class EnemyAiSystem extends IteratingSystem {
    private static final String TAG = "EnemyAiSystem";
    private final ComponentMapper<TransformComponent> tm = ComponentMapper.getFor(TransformComponent.class);
    private final ComponentMapper<VelocityComponent> vm = ComponentMapper.getFor(VelocityComponent.class);
    private final ComponentMapper<EnemyComponent> em = ComponentMapper.getFor(EnemyComponent.class);
    private final ComponentMapper<HitboxComponent> hm = ComponentMapper.getFor(HitboxComponent.class);
    private final ComponentMapper<CollisionComponent> cm = ComponentMapper.getFor(CollisionComponent.class);

    private final CollisionSystem collisionSystem;

    public EnemyAiSystem(CollisionSystem collisionSystem) {
        super(Family.all(
            EnemyComponent.class,
            TransformComponent.class,
            VelocityComponent.class,
            CollisionComponent.class,
            HitboxComponent.class
        ).get());

        this.collisionSystem = collisionSystem;
        Gdx.app.log(TAG, "EnemyAiSystem initialized");
    }

    @Override
    protected void processEntity(Entity entity, float deltaTime) {
        EnemyComponent enemy = em.get(entity);
        if (!enemy.alive) return;

        TransformComponent transform = tm.get(entity);
        VelocityComponent velocity = vm.get(entity);

        // Calculate proposed movement based on current direction
        float direction = transform.facingLeft ? -1f : 1f;
        velocity.vx = direction * enemy.moveSpeed;

        // Proposed X position for the next frame to check for obstacles or ledges
        float proposedX = transform.x + velocity.vx * deltaTime;

        // 1. Check for wall collision or ledge
        HitboxComponent hitbox = hm.get(entity);
        if (shouldTurnAround(transform, hitbox, proposedX)) {
            transform.facingLeft = !transform.facingLeft;
            velocity.vx = 0; // Stop momentarily when turning
            Gdx.app.debug(TAG, "Enemy turned around at x=" + transform.x);
        }
    }

    /**
     * Determines if the enemy should turn around due to hitting a wall or reaching a ledge.
     */
    private boolean shouldTurnAround(TransformComponent transform, HitboxComponent hitbox, float proposedX) {
        // AI uses the body hitbox here because it represents the enemy's gameplay footprint.
        Rectangle bodyBounds = BoundsUtils.getWorldBounds(proposedX, transform.y, hitbox.bodyLocalBounds);

        // Wall check
        if (collisionSystem.collidesWithTerrain(bodyBounds)) {
            return true;
        }

        // Ledge check
        float probeX = transform.facingLeft ? bodyBounds.x - ANT_LEDGE_CHECK_WIDTH : bodyBounds.x + bodyBounds.width;
        Rectangle ledgeProbe = new Rectangle(
            probeX,
            bodyBounds.y - ANT_LEDGE_CHECK_DEPTH,
            ANT_LEDGE_CHECK_WIDTH,
            ANT_LEDGE_CHECK_DEPTH
        );

        return !collisionSystem.collidesWithTerrain(ledgeProbe);
    }
}
