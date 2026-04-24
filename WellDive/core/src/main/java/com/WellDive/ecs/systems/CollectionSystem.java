package com.WellDive.ecs.systems;

import com.WellDive.ecs.components.CollectibleComponent;
import com.WellDive.ecs.components.PlayerComponent;
import com.WellDive.ecs.components.PlayerStatsComponent;
import com.WellDive.ecs.components.TransformComponent;
import com.WellDive.ecs.components.CollisionComponent;
import com.WellDive.util.BoundsUtils;
import com.badlogic.ashley.core.ComponentMapper;
import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.Family;
import com.badlogic.ashley.systems.IteratingSystem;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.math.Rectangle;

/**
 * System responsible for detecting collisions between the player and collectible items.
 */
public class CollectionSystem extends IteratingSystem {
    private static final String TAG = "CollectionSystem";

    private final ComponentMapper<TransformComponent> tm = ComponentMapper.getFor(TransformComponent.class);
    private final ComponentMapper<CollectibleComponent> colm = ComponentMapper.getFor(CollectibleComponent.class);
    private final ComponentMapper<CollisionComponent> clm = ComponentMapper.getFor(CollisionComponent.class);

    private final Entity playerEntity;
    private final ComponentMapper<PlayerStatsComponent> sm = ComponentMapper.getFor(PlayerStatsComponent.class);

    public CollectionSystem(Entity playerEntity) {
        super(Family.all(CollectibleComponent.class, TransformComponent.class, CollisionComponent.class).get());
        this.playerEntity = playerEntity;
        Gdx.app.log(TAG, "CollectionSystem initialized");
    }

    @Override
    protected void processEntity(Entity collectibleEntity, float deltaTime) {
        CollectibleComponent collectible = colm.get(collectibleEntity);
        if (collectible.collected) return;

        TransformComponent playerTransform = tm.get(playerEntity);
        CollisionComponent playerCollision = clm.get(playerEntity);
        PlayerStatsComponent playerStats = sm.get(playerEntity);

        // Calculate player bounds
        Rectangle playerBounds = BoundsUtils.getWorldBounds(
            playerTransform.x,
            playerTransform.y,
            playerCollision.width,
            playerCollision.localBounds,
            playerTransform.facingLeft
        );

        // Calculate collectible bounds
        TransformComponent collectTransform = tm.get(collectibleEntity);
        CollisionComponent collectCollision = clm.get(collectibleEntity);

        Rectangle collectBounds = BoundsUtils.getWorldBounds(
            collectTransform.x,
            collectTransform.y,
            collectCollision.width,
            collectible.localBounds,
            collectTransform.facingLeft
        );

        if (playerBounds.overlaps(collectBounds)) {
            Gdx.app.log(TAG, "Item collected! Value: " + collectible.value);
            collectible.collected = true;
            playerStats.coins += collectible.value;

            // Mark for removal from engine (handled in GameWorld update or by adding a removal system)
        }
    }
}
