package com.WellDive.ecs.systems;

import com.WellDive.ecs.components.*;
import com.WellDive.ecs.components.types.BulletOwner;
import com.WellDive.game.map.TileHit;
import com.WellDive.systems.CollisionSystem;
import com.WellDive.util.BoundsUtils;
import com.badlogic.ashley.core.ComponentMapper;
import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.Family;
import com.badlogic.ashley.systems.IteratingSystem;
import com.badlogic.ashley.utils.ImmutableArray;
import com.badlogic.gdx.math.Intersector;
import com.badlogic.gdx.math.Polygon;
import com.badlogic.gdx.math.Rectangle;

/**
 * System responsible for bullet collisions with enemies and terrain.
 */
public class BulletCollisionSystem extends IteratingSystem {

    private final ComponentMapper<TransformComponent> tm = ComponentMapper.getFor(TransformComponent.class);
    private final ComponentMapper<BulletComponent> bm = ComponentMapper.getFor(BulletComponent.class);
    private final ComponentMapper<CollisionComponent> cm = ComponentMapper.getFor(CollisionComponent.class);
    private final ComponentMapper<VelocityComponent> vm = ComponentMapper.getFor(VelocityComponent.class);
    private final ComponentMapper<HealthComponent> hm = ComponentMapper.getFor(HealthComponent.class);

    private final CollisionSystem collisionSystem;
    private final Family enemyFamily;

    private final Rectangle bulletPathBounds = new Rectangle();

    public BulletCollisionSystem(CollisionSystem collisionSystem) {
        super(Family.all(BulletComponent.class, TransformComponent.class, CollisionComponent.class, VelocityComponent.class).get());
        this.collisionSystem = collisionSystem;
        this.enemyFamily = Family.all(EnemyComponent.class, TransformComponent.class, HitboxComponent.class, HealthComponent.class).get();
    }

    @Override
    protected void processEntity(Entity bulletEntity, float deltaTime) {
        BulletComponent bullet = bm.get(bulletEntity);
        TransformComponent transform = tm.get(bulletEntity);
        CollisionComponent collision = cm.get(bulletEntity);
        VelocityComponent velocity = vm.get(bulletEntity);

        // Update distance
        float vx = velocity.vx;
        float vy = velocity.vy;
        float stepDist = (float) Math.sqrt(vx * vx + vy * vy) * deltaTime;
        bullet.distanceTravelled += stepDist;

        if (bullet.firstFrame) {
            bullet.lastX = transform.x;
            bullet.lastY = transform.y;
            bullet.firstFrame = false;
        }

        float minX = Math.min(transform.x, bullet.lastX);
        float minY = Math.min(transform.y, bullet.lastY);
        float maxX = Math.max(transform.x + collision.width, bullet.lastX + collision.width);
        float maxY = Math.max(transform.y + collision.height, bullet.lastY + collision.height);

        bulletPathBounds.set(minX, minY, maxX - minX, maxY - minY);
        bulletPathBounds.x -= 1f; bulletPathBounds.y -= 1f;
        bulletPathBounds.width += 2f; bulletPathBounds.height += 2f;

        // Convert the swept rectangle to a polygon for collision checks
        Polygon bulletPathPoly = BoundsUtils.createRectanglePolygon(
            bulletPathBounds.x, bulletPathBounds.y, bulletPathBounds.width, bulletPathBounds.height
        );

        bullet.lastX = transform.x;
        bullet.lastY = transform.y;

        if (bullet.distanceTravelled >= bullet.maxDistance) {
            getEngine().removeEntity(bulletEntity);
            return;
        }

        // Use the swept bullet path so fast bullets do not skip through thin hitboxes between frames.
        if (bullet.owner == BulletOwner.PLAYER) {
            ImmutableArray<Entity> enemies = getEngine().getEntitiesFor(enemyFamily);
            for (int i = 0; i < enemies.size(); ++i) {
                Entity enemyEntity = enemies.get(i);
                EnemyComponent enemy = enemyEntity.getComponent(EnemyComponent.class);
                if (!enemy.alive) continue;

                TransformComponent etc = tm.get(enemyEntity);
                HitboxComponent hitbox = enemyEntity.getComponent(HitboxComponent.class);
                Polygon enemyHitPoly = BoundsUtils.getWorldPolygon(etc.x, etc.y, hitbox.hitLocalPolygon);

                if (Intersector.overlapConvexPolygons(bulletPathPoly, enemyHitPoly)) {
                    HealthComponent eh = hm.get(enemyEntity);
                    enemy.lastDamageSource = EnemyComponent.DamageSource.SHOT;
                    eh.hp -= 1;
                    getEngine().removeEntity(bulletEntity);
                    return;
                }
            }
        }

        // 5. Breakable Terrain check
        TileHit breakableHit = collisionSystem.findTerrainHit(bulletPathPoly, collisionSystem.getBreakableLayer(), false);
        if (breakableHit != null && breakableHit.cellX >= 0) {
            collisionSystem.getBreakableLayer().setCell(breakableHit.cellX, breakableHit.cellY, null);
            if (bullet.owner == BulletOwner.PLAYER) {
                recordDestroyedBlock();
            }
            getEngine().removeEntity(bulletEntity);
            return;
        }

        // 6. Solid Terrain check
        if (collisionSystem.collidesWithTerrain(bulletPathPoly)) {
            getEngine().removeEntity(bulletEntity);
        }
    }

    private void recordDestroyedBlock() {
        ImmutableArray<Entity> players = getEngine().getEntitiesFor(Family.all(PlayerComponent.class).get());
        if (players.size() > 0) {
            PlayerComponent player = players.first().getComponent(PlayerComponent.class);
            player.blocksDestroyed++;
        }
    }
}
