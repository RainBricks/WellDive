package com.WellDive.ecs.systems;

import com.WellDive.game.GameConfig;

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
import com.badlogic.gdx.maps.MapLayer;
import com.badlogic.gdx.maps.tiled.TiledMapTileLayer;
import com.badlogic.gdx.math.Intersector;
import com.badlogic.gdx.math.Polygon;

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
    private final TiledMapTileLayer breakableLayer;
    private final Family enemyFamily;

    private final Polygon currentBulletWorldPoly = new Polygon();

    public BulletCollisionSystem(CollisionSystem collisionSystem, TiledMapTileLayer breakableLayer) {
        super(Family.all(BulletComponent.class, TransformComponent.class, CollisionComponent.class, VelocityComponent.class).get());
        this.collisionSystem = collisionSystem;
        this.breakableLayer = breakableLayer;
        this.enemyFamily = Family.all(EnemyComponent.class, TransformComponent.class, HitboxComponent.class, HealthComponent.class).get();
    }

    @Override
    protected void processEntity(Entity bulletEntity, float deltaTime) {
        BulletComponent bullet = bm.get(bulletEntity);
        TransformComponent transform = tm.get(bulletEntity);
        CollisionComponent collision = cm.get(bulletEntity);
        VelocityComponent velocity = vm.get(bulletEntity);

        transform.x += velocity.vx * deltaTime;
        transform.y += velocity.vy * deltaTime;

        float stepDist = (float) Math.sqrt(velocity.vx * velocity.vx + velocity.vy * velocity.vy) * deltaTime;
        bullet.distanceTravelled += stepDist;

        if (bullet.distanceTravelled >= bullet.maxDistance) {
            getEngine().removeEntity(bulletEntity);
            return;
        }


        currentBulletWorldPoly.setVertices(collision.localPolygon.getVertices());
        currentBulletWorldPoly.setPosition(transform.x, transform.y);

        // Collision with enemy

        if (bullet.owner == BulletOwner.PLAYER) {
            ImmutableArray<Entity> enemies = getEngine().getEntitiesFor(enemyFamily);
            for (int i = 0; i < enemies.size(); ++i) {
                Entity enemyEntity = enemies.get(i);
                EnemyComponent enemy = enemyEntity.getComponent(EnemyComponent.class);

                if (!enemy.alive) continue;

                TransformComponent etc = tm.get(enemyEntity);
                HitboxComponent hitbox = enemyEntity.getComponent(HitboxComponent.class);

                Polygon enemyHitPoly = BoundsUtils.getWorldPolygon(etc.x, etc.y, hitbox.hitLocalPolygon);

                if (Intersector.overlapConvexPolygons(currentBulletWorldPoly, enemyHitPoly)) {
                    HealthComponent eh = hm.get(enemyEntity);
                    HitBlinkComponent hbc = enemyEntity.getComponent(HitBlinkComponent.class);
                    enemy.lastDamageSource = EnemyComponent.DamageSource.SHOT;
                    eh.hp -= 1;
                    if(hbc != null)hbc.blinkTimer = GameConfig.HIT_BLINK_TIME;
                    getEngine().removeEntity(bulletEntity);
                    return;
                }
            }
        }

        // Collision with terrain

        TileHit breakableHit = collisionSystem.findTerrainHit(currentBulletWorldPoly, false);
        if (breakableHit != null && breakableHit.cellX() >= 0) {
            breakableLayer.setCell(breakableHit.cellX(), breakableHit.cellY(), null);

            if (bullet.owner == BulletOwner.PLAYER) {
                recordDestroyedBlock();
            }

            getEngine().removeEntity(bulletEntity);
            return;
        }

        if (collisionSystem.collidesWithTerrain(currentBulletWorldPoly)) {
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
