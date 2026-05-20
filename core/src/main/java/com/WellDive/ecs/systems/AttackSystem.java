package com.WellDive.ecs.systems;

import com.WellDive.game.GameConfig;

import com.WellDive.ecs.components.*;
import com.WellDive.ecs.components.types.Attacker;
import com.WellDive.game.map.MapMetrics;
import com.WellDive.game.map.TileHit;
import com.WellDive.systems.CollisionSystem;
import com.WellDive.util.BoundsUtils;
import com.badlogic.ashley.core.ComponentMapper;
import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.Family;
import com.badlogic.ashley.systems.IteratingSystem;
import com.badlogic.ashley.utils.ImmutableArray;
import com.badlogic.gdx.maps.tiled.TiledMapTileLayer;
import com.badlogic.gdx.math.Intersector;
import com.badlogic.gdx.math.Polygon;

/**
 * System responsible for bullet collisions with enemies and terrain.
 */
public class AttackSystem extends IteratingSystem {

    private final ComponentMapper<TransformComponent> tm = ComponentMapper.getFor(TransformComponent.class);
    private final ComponentMapper<AttackComponent> am = ComponentMapper.getFor(AttackComponent.class);
    private final ComponentMapper<CollisionComponent> cm = ComponentMapper.getFor(CollisionComponent.class);
    private final ComponentMapper<VelocityComponent> vm = ComponentMapper.getFor(VelocityComponent.class);
    private final ComponentMapper<HealthComponent> hm = ComponentMapper.getFor(HealthComponent.class);

    private final CollisionSystem collisionSystem;
    private final TiledMapTileLayer breakableLayer;
    private final Family enemyFamily;

    private final Polygon currentBulletWorldPoly = new Polygon();
    private final MapMetrics mapMetrics;

    public AttackSystem(CollisionSystem collisionSystem, TiledMapTileLayer breakableLayer, MapMetrics mapMetrics) {
        super(Family.all(AttackComponent.class, TransformComponent.class, CollisionComponent.class, VelocityComponent.class).get());
        this.mapMetrics = mapMetrics;
        this.collisionSystem = collisionSystem;
        this.breakableLayer = breakableLayer;
        this.enemyFamily = Family.all(EnemyComponent.class, TransformComponent.class, HitboxComponent.class, HealthComponent.class).get();
    }

    @Override
    protected void processEntity(Entity attackEntity, float deltaTime) {
        AttackComponent attack = am.get(attackEntity);
        TransformComponent transform = tm.get(attackEntity);
        CollisionComponent collision = cm.get(attackEntity);
        VelocityComponent velocity = vm.get(attackEntity);

        // Move logic
        transform.x += velocity.vx * deltaTime;
        transform.y += velocity.vy * deltaTime;

        // Overbound check
        if(transform.x < -mapMetrics.tileWidth()/2
        || transform.y < 0
        || transform.y > mapMetrics.mapPixelHeight()
        || transform.x > mapMetrics.mapPixelWidth()) {
            getEngine().removeEntity(attackEntity);
            return;
        }


        float stepDist = (float) Math.sqrt(velocity.vx * velocity.vx + velocity.vy * velocity.vy) * deltaTime;
        attack.distanceTravelled += stepDist;

        if (attack.distanceTravelled >= attack.maxDistance) {
            getEngine().removeEntity(attackEntity);
            return;
        }

        currentBulletWorldPoly.setVertices(collision.localPolygon.getVertices());
        currentBulletWorldPoly.setPosition(transform.x, transform.y);

        // Collision with enemy
        if (attack.owner == Attacker.PLAYER) {
            ImmutableArray<Entity> enemies = getEngine().getEntitiesFor(enemyFamily);
            for (int i = 0; i < enemies.size(); ++i) {
                Entity enemyEntity = enemies.get(i);
                EnemyComponent enemy = enemyEntity.getComponent(EnemyComponent.class);

                // If enemy is dead or already hit, skip
                if (!enemy.alive || attack.hitEntities.contains(enemyEntity)) continue;

                TransformComponent etc = tm.get(enemyEntity);
                HitboxComponent hitbox = enemyEntity.getComponent(HitboxComponent.class);
                Polygon enemyHitPoly = BoundsUtils.getWorldPolygon(etc.x, etc.y, hitbox.hitLocalPolygon);

                if (Intersector.overlapConvexPolygons(currentBulletWorldPoly, enemyHitPoly)) {
                    HealthComponent eh = hm.get(enemyEntity);
                    HitBlinkComponent hbc = enemyEntity.getComponent(HitBlinkComponent.class);

                    // Record damage source
                    enemy.lastDamageSource = EnemyComponent.DamageSource.ATTACK;;
                    eh.hp -= attack.damage;

                    if(hbc != null) hbc.blinkTimer = GameConfig.HIT_BLINK_TIME;

                    // Record attacked enemy to avoid multiple hits
                    attack.hitEntities.add(enemyEntity);

                    if (attack.destroyOnHit) {
                        getEngine().removeEntity(attackEntity);
                        return;
                    }
                }
            }
        }

        // Terrain check

        TileHit breakableHit = collisionSystem.findTerrainHit(currentBulletWorldPoly, false);
        // Keep finding breakable tiles until no more are found
        while(breakableHit != null) {
            if (breakableHit.cellX() >= 0) {
                breakableLayer.setCell(breakableHit.cellX(), breakableHit.cellY(), null);
                if (attack.owner == Attacker.PLAYER) {
                    recordDestroyedBlock();
                }
                if (!attack.ignoreTerrain) getEngine().removeEntity(attackEntity);
            }
            breakableHit = collisionSystem.findTerrainHit(currentBulletWorldPoly, false);
        }


        if (!attack.ignoreTerrain && collisionSystem.collidesWithTerrain(currentBulletWorldPoly)) {
            getEngine().removeEntity(attackEntity);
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
