package com.WellDive.ecs.systems;

import com.WellDive.ecs.components.CollisionComponent;
import com.WellDive.ecs.components.EnemyComponent;
import com.WellDive.ecs.components.GravityComponent;
import com.WellDive.ecs.components.RegularAIComponent;
import com.WellDive.ecs.components.TransformComponent;
import com.WellDive.ecs.components.VelocityComponent;
import com.WellDive.systems.CollisionSystem;
import com.WellDive.util.BoundsUtils;
import com.badlogic.ashley.core.ComponentMapper;
import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.Family;
import com.badlogic.ashley.systems.IteratingSystem;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.math.Polygon;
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
    private final ComponentMapper<CollisionComponent> cm = ComponentMapper.getFor(CollisionComponent.class);

    private final CollisionSystem collisionSystem;

    public EnemyAiSystem(CollisionSystem collisionSystem) {
        super(Family.all(
            EnemyComponent.class,
            TransformComponent.class,
            VelocityComponent.class,
            CollisionComponent.class,
            RegularAIComponent.class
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
        float direction = transform.isFacingLeft() ? -1f : 1f;
        velocity.vx = direction * enemy.moveSpeed;

        // Proposed X position for the next frame to check for obstacles or ledges
        float proposedX = transform.x + velocity.vx * deltaTime;

        // Check for wall collision or ledge
        CollisionComponent collision = cm.get(entity);
        Polygon bodyPoly = BoundsUtils.getWorldPolygon(proposedX, transform.y, collision.localPolygon);
        Rectangle bodyBbox = bodyPoly.getBoundingRectangle();

        float probeX = transform.isFacingLeft() ? bodyBbox.x - ANT_LEDGE_CHECK_WIDTH : bodyBbox.x + bodyBbox.width;
        Polygon ledgeProbe = BoundsUtils.createRectanglePolygon(
            probeX,
            bodyBbox.y - ANT_LEDGE_CHECK_DEPTH,
            ANT_LEDGE_CHECK_WIDTH,
            ANT_LEDGE_CHECK_DEPTH
        );

        if (collisionSystem.collidesWithTerrain(bodyPoly)// Wall check
            ||
            // Ledge check (only happens when the enemy is affected by gravity)
            (!collisionSystem.collidesWithTerrain(ledgeProbe) && entity.getComponent(GravityComponent.class) != null)
            ) {
            transform.turnAround();
            velocity.vx = 0; // Stop momentarily when turning
            Gdx.app.debug(TAG, "Enemy turned around at x=" + transform.x);
        }
    }

}
