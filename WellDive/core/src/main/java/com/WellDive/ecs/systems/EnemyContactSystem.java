package com.WellDive.ecs.systems;

import com.WellDive.ecs.components.*;
import com.WellDive.game.GameConfig;
import com.WellDive.storage.UserDataManager;
import com.WellDive.util.BoundsUtils;
import com.badlogic.ashley.core.ComponentMapper;
import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.Family;
import com.badlogic.ashley.systems.IteratingSystem;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.math.Intersector;
import com.badlogic.gdx.math.Polygon;
import com.badlogic.gdx.math.Rectangle;

import static com.WellDive.game.GameConfig.*;

/**
 * Handles direct contact between the player and enemies.
 */
public class EnemyContactSystem extends IteratingSystem {
    private final ComponentMapper<EnemyComponent> em = ComponentMapper.getFor(EnemyComponent.class);
    private final ComponentMapper<HitboxComponent> hitboxMapper = ComponentMapper.getFor(HitboxComponent.class);
    private final ComponentMapper<TransformComponent> tm = ComponentMapper.getFor(TransformComponent.class);
    private final ComponentMapper<HitboxComponent> him = ComponentMapper.getFor(HitboxComponent.class);
    private final ComponentMapper<VelocityComponent> vm = ComponentMapper.getFor(VelocityComponent.class);
    private final ComponentMapper<HealthComponent> hm = ComponentMapper.getFor(HealthComponent.class);

    private final Entity playerEntity;
    private final float jumpLaunchSpeed;
    private boolean stompResolvedThisFrame;

    public EnemyContactSystem(Entity playerEntity, float jumpLaunchSpeed) {
        super(Family.all(
            EnemyComponent.class,
            TransformComponent.class,
            CollisionComponent.class,
            HitboxComponent.class
        ).get());
        this.playerEntity = playerEntity;
        this.jumpLaunchSpeed = jumpLaunchSpeed;
    }

    @Override
    public void update(float deltaTime) {
        stompResolvedThisFrame = false;
        super.update(deltaTime);
    }

    @Override
    protected void processEntity(Entity enemyEntity, float deltaTime) {
        if (stompResolvedThisFrame) return;

        EnemyComponent enemy = em.get(enemyEntity);
        HealthComponent eh = hm.get(enemyEntity);
        if (!enemy.alive) return;

        TransformComponent pt = tm.get(playerEntity);
        HitboxComponent phi = him.get(playerEntity);
        VelocityComponent pv = vm.get(playerEntity);
        HealthComponent ph = hm.get(playerEntity);
        PlayerComponent player = playerEntity.getComponent(PlayerComponent.class);

        Polygon playerHitPoly = BoundsUtils.getWorldPolygon(pt.x, pt.y, phi.hitLocalPolygon);
        Rectangle playerBounds = playerHitPoly.getBoundingRectangle();

        Polygon stompPoly = BoundsUtils.createRectanglePolygon(
            playerBounds.x + GROUND_SENSOR_INSET,
            playerBounds.y - GROUND_SENSOR_HEIGHT,
            Math.max(1f, playerBounds.width - GROUND_SENSOR_INSET * 2f),
            GROUND_SENSOR_HEIGHT * 2f
        );

        TransformComponent et = tm.get(enemyEntity);
        HitboxComponent hitbox = hitboxMapper.get(enemyEntity);

        // Only when the enemy has a health component and a top bound, it can be damaged by stepping on it
        if (eh != null && hitbox.topLocalPolygon != null) {
            Polygon enemyTopPoly = BoundsUtils.getWorldPolygon(et.x, et.y, hitbox.topLocalPolygon);

            // Stomp checks only the enemy's top hitbox, so side contact still damages the player.
            if (pv.vy <= 0f && Intersector.overlapConvexPolygons(stompPoly, enemyTopPoly)) {
                enemy.lastDamageSource = EnemyComponent.DamageSource.STOMP;
                eh.hp -= 1;
                pv.vy = jumpLaunchSpeed * PLAYER_STOMP_BOUNCE_FACTOR;
                stompResolvedThisFrame = true;

                HitBlinkComponent hbc = enemyEntity.getComponent(HitBlinkComponent.class);
                if(hbc != null)hbc.blinkTimer = GameConfig.HIT_BLINK_TIME;

                // Vibrate
                if(UserDataManager.getUserDataManager().isVibration()){
                    Gdx.input.vibrate(100);
                }

                return;
            }
        }

        // Damage Logic
        if (ph.invincibilityRemaining > 0f) return;

        // As long as it is an enemy, it can damage player
        Polygon enemyBodyPoly = BoundsUtils.getWorldPolygon(et.x, et.y, hitbox.bodyLocalPolygon);

        VelocityComponent ev = vm.get(enemyEntity);
        if (Intersector.overlapConvexPolygons(playerHitPoly, enemyBodyPoly)) {
            ph.hp = Math.max(0, ph.hp - enemy.contactDamage);
            if (player != null && enemy.contactDamage > 0) {
                player.tookDamage = true;
            }
            ph.invincibilityRemaining = PLAYER_INVINCIBILITY_SECONDS;

            // Center positions for knockback calculation
            Rectangle enemyBodyBounds = enemyBodyPoly.getBoundingRectangle();
            float playerCenterX = playerBounds.x + playerBounds.width / 2f;
            float enemyCenterX = enemyBodyBounds.x + enemyBodyBounds.width / 2f;
            float playerCenterY = playerBounds.y + playerBounds.height / 2f;
            float enemyCenterY = enemyBodyBounds.y + enemyBodyBounds.height / 2f;

            // Horizontal knockback
            float knockbackDirX = (playerCenterX < enemyCenterX) ? -1f : 1f;
            float horizontalKnockback = 150f;
            pv.vx = (knockbackDirX * horizontalKnockback) + ev.vx * 0.5f;

            // Vertical knockback
            float knockbackDirY = (playerCenterY < enemyCenterY) ? -1f : 1f;
            float verticalKnockback = 120f;
            pv.vy = (knockbackDirY * verticalKnockback) + ev.vy * 0.5f;

            if(enemy.disposeAfterDamage){
                getEngine().removeEntity(enemyEntity);
            }

            // Vibration
            if(UserDataManager.getUserDataManager().isVibration()){
                Gdx.input.vibrate(100);
            }
        }
    }
}
