package com.WellDive.ecs.systems;

import com.WellDive.ecs.components.*;
import com.WellDive.game.map.TileHit;
import com.WellDive.systems.CollisionSystem;
import com.WellDive.util.BoundsUtils;
import com.badlogic.ashley.core.ComponentMapper;
import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.Family;
import com.badlogic.ashley.systems.IteratingSystem;
import com.badlogic.ashley.utils.ImmutableArray;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.math.Rectangle;

/**
 * System responsible for bullet collisions with enemies and terrain.
 */
public class BulletCollisionSystem extends IteratingSystem {
    private static final String TAG = "BulletCollisionSystem";

    private final ComponentMapper<TransformComponent> tm = ComponentMapper.getFor(TransformComponent.class);
    private final ComponentMapper<BulletComponent> bm = ComponentMapper.getFor(BulletComponent.class);
    private final ComponentMapper<CollisionComponent> cm = ComponentMapper.getFor(CollisionComponent.class);
    private final ComponentMapper<VelocityComponent> vm = ComponentMapper.getFor(VelocityComponent.class);
    private final ComponentMapper<PlayerStatsComponent> psm = ComponentMapper.getFor(PlayerStatsComponent.class);

    private final CollisionSystem collisionSystem;
    private final Family enemyFamily;
    private final Family playerFamily;

    private final Rectangle bulletPathBounds = new Rectangle();

    public BulletCollisionSystem(CollisionSystem collisionSystem) {
        super(Family.all(BulletComponent.class, TransformComponent.class, CollisionComponent.class, VelocityComponent.class).get());
        this.collisionSystem = collisionSystem;
        this.enemyFamily = Family.all(EnemyComponent.class, TransformComponent.class, CollisionComponent.class).get();
        this.playerFamily = Family.all(PlayerComponent.class, PlayerStatsComponent.class).get();
    }

    @Override
    protected void processEntity(Entity bulletEntity, float deltaTime) {
        BulletComponent bullet = bm.get(bulletEntity);
        TransformComponent transform = tm.get(bulletEntity);
        CollisionComponent collision = cm.get(bulletEntity);
        VelocityComponent velocity = vm.get(bulletEntity);

        // 1. Update distance
        float vx = velocity.vx;
        float vy = velocity.vy;
        float stepDist = (float) Math.sqrt(vx * vx + vy * vy) * deltaTime;
        bullet.distanceTravelled += stepDist;

        // 2. Tracking and Path Computation
        if (bullet.firstFrame) {
            bullet.lastX = transform.x;
            bullet.lastY = transform.y;
            bullet.firstFrame = false;
        }

        // We use a bounds that covers the current position AND the previous position
        float minX = Math.min(transform.x, bullet.lastX);
        float minY = Math.min(transform.y, bullet.lastY);
        float maxX = Math.max(transform.x + collision.width, bullet.lastX + collision.width);
        float maxY = Math.max(transform.y + collision.height, bullet.lastY + collision.height);

        bulletPathBounds.set(minX, minY, maxX - minX, maxY - minY);

        // Add a small 2px padding to the check area to ensure we catch nearby tiles
        bulletPathBounds.x -= 1f;
        bulletPathBounds.y -= 1f;
        bulletPathBounds.width += 2f;
        bulletPathBounds.height += 2f;

        // Update tracking for next frame
        bullet.lastX = transform.x;
        bullet.lastY = transform.y;

        // 3. Range check
        if (bullet.distanceTravelled >= bullet.maxDistance) {
            getEngine().removeEntity(bulletEntity);
            return;
        }

        // 4. Enemy collision
        if (bullet.fromPlayer) {
            ImmutableArray<Entity> enemies = getEngine().getEntitiesFor(enemyFamily);
            for (int i = 0; i < enemies.size(); ++i) {
                Entity enemyEntity = enemies.get(i);
                EnemyComponent enemy = enemyEntity.getComponent(EnemyComponent.class);
                if (!enemy.alive) continue;

                TransformComponent etc = tm.get(enemyEntity);
                CollisionComponent ecc = cm.get(enemyEntity);
                Rectangle enemyHitBounds = BoundsUtils.getWorldBounds(etc.x, etc.y, ecc.width, enemy.hitLocalBounds, etc.facingLeft);

                if (bulletPathBounds.overlaps(enemyHitBounds)) {
                    enemy.alive = false;
                    awardCoins(5);
                    getEngine().removeEntity(bulletEntity);
                    return;
                }
            }
        }

        // 5. Breakable Terrain check
        TileHit breakableHit = collisionSystem.findTerrainHit(bulletPathBounds, collisionSystem.getBreakableLayer(), false);
        if (breakableHit != null && breakableHit.cellX >= 0) {
            collisionSystem.getBreakableLayer().setCell(breakableHit.cellX, breakableHit.cellY, null);
            getEngine().removeEntity(bulletEntity);
            Gdx.app.log(TAG, "Bullet destroyed breakable tile");
            return;
        }

        // 6. Solid Terrain check
        if (collisionSystem.collidesWithTerrain(bulletPathBounds)) {
            getEngine().removeEntity(bulletEntity);
            Gdx.app.log(TAG, "Bullet hit solid wall");
        }
    }

    private void awardCoins(int amount) {
        ImmutableArray<Entity> players = getEngine().getEntitiesFor(playerFamily);
        if (players.size() > 0) {
            PlayerStatsComponent stats = psm.get(players.get(0));
            stats.coins += amount;
        }
    }
}
