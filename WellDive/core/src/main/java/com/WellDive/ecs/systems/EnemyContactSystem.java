package com.WellDive.ecs.systems;

import com.WellDive.ecs.components.CollisionComponent;
import com.WellDive.ecs.components.EnemyComponent;
import com.WellDive.ecs.components.PlayerComponent;
import com.WellDive.ecs.components.TransformComponent;
import com.WellDive.ecs.components.VelocityComponent;
import com.WellDive.util.BoundsUtils;
import com.badlogic.ashley.core.ComponentMapper;
import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.Family;
import com.badlogic.ashley.systems.IteratingSystem;
import com.badlogic.gdx.math.Rectangle;

import static com.WellDive.game.GameConfig.GROUND_SENSOR_HEIGHT;
import static com.WellDive.game.GameConfig.GROUND_SENSOR_INSET;
import static com.WellDive.game.GameConfig.PLAYER_INVINCIBILITY_SECONDS;
import static com.WellDive.game.GameConfig.PLAYER_STOMP_BOUNCE_FACTOR;

/**
 * Handles direct contact between the player and enemies, including stomps and touch damage.
 */
public class EnemyContactSystem extends IteratingSystem {
    private final ComponentMapper<EnemyComponent> em = ComponentMapper.getFor(EnemyComponent.class);
    private final ComponentMapper<TransformComponent> tm = ComponentMapper.getFor(TransformComponent.class);
    private final ComponentMapper<CollisionComponent> cm = ComponentMapper.getFor(CollisionComponent.class);
    private final ComponentMapper<VelocityComponent> vm = ComponentMapper.getFor(VelocityComponent.class);
    private final ComponentMapper<PlayerComponent> pm = ComponentMapper.getFor(PlayerComponent.class);

    private final Entity playerEntity;
    private final float jumpLaunchSpeed;
    private boolean stompResolvedThisFrame;

    public EnemyContactSystem(Entity playerEntity, float jumpLaunchSpeed) {
        super(Family.all(EnemyComponent.class, TransformComponent.class, CollisionComponent.class).get());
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
        if (stompResolvedThisFrame) {
            return;
        }

        EnemyComponent enemy = em.get(enemyEntity);
        if (!enemy.alive) {
            return;
        }

        TransformComponent playerTransform = tm.get(playerEntity);
        CollisionComponent playerCollision = cm.get(playerEntity);
        VelocityComponent playerVelocity = vm.get(playerEntity);
        PlayerComponent playerStats = pm.get(playerEntity);

        Rectangle playerBounds = BoundsUtils.getWorldBounds(
            playerTransform.x,
            playerTransform.y,
            playerCollision.width,
            playerCollision.localBounds,
            playerTransform.facingLeft
        );

        Rectangle stompBounds = new Rectangle(
            playerBounds.x + GROUND_SENSOR_INSET,
            playerBounds.y - GROUND_SENSOR_HEIGHT,
            Math.max(1f, playerBounds.width - GROUND_SENSOR_INSET * 2f),
            GROUND_SENSOR_HEIGHT * 2f
        );

        TransformComponent enemyTransform = tm.get(enemyEntity);
        CollisionComponent enemyCollision = cm.get(enemyEntity);

        Rectangle enemyTopBounds = BoundsUtils.getWorldBounds(
            enemyTransform.x,
            enemyTransform.y,
            enemyCollision.width,
            enemy.topLocalBounds,
            enemyTransform.facingLeft
        );

        if (playerVelocity.vy <= 0f && stompBounds.overlaps(enemyTopBounds)) {
            enemy.alive = false;
            playerStats.coins += 5;
            playerVelocity.vy = jumpLaunchSpeed * PLAYER_STOMP_BOUNCE_FACTOR;
            stompResolvedThisFrame = true;
            return;
        }

        if (playerStats.invincibilityRemaining > 0f) {
            return;
        }

        Rectangle enemyBodyBounds = BoundsUtils.getWorldBounds(
            enemyTransform.x,
            enemyTransform.y,
            enemyCollision.width,
            enemy.bodyLocalBounds,
            enemyTransform.facingLeft
        );

        if (playerBounds.overlaps(enemyBodyBounds)) {
            playerStats.hp = Math.max(0, playerStats.hp - 1);
            playerStats.invincibilityRemaining = PLAYER_INVINCIBILITY_SECONDS;
        }
    }
}
