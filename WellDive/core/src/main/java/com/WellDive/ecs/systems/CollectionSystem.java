package com.WellDive.ecs.systems;

import com.WellDive.ecs.components.CoinComponent;
import com.WellDive.ecs.components.CollectibleComponent;
import com.WellDive.ecs.components.PlayerComponent;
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
    private final ComponentMapper<PlayerComponent> pm = ComponentMapper.getFor(PlayerComponent.class);
    private final ComponentMapper<CoinComponent> coim = ComponentMapper.getFor(CoinComponent.class);

    private final Entity playerEntity;

    public CollectionSystem(Entity playerEntity) {
        super(Family.all(CollectibleComponent.class, TransformComponent.class, CollisionComponent.class, CoinComponent.class).get());
        this.playerEntity = playerEntity;
        Gdx.app.log(TAG, "CollectionSystem initialized");
    }

    @Override
    protected void processEntity(Entity collectibleEntity, float deltaTime) {
        CollectibleComponent collectible = colm.get(collectibleEntity);
        if (collectible.collected) return;

        TransformComponent playerTransform = tm.get(playerEntity);
        CollisionComponent playerCollision = clm.get(playerEntity);
        PlayerComponent player = pm.get(playerEntity);
        CoinComponent coin = coim.get(collectibleEntity);

        // Calculate player bounds
        Rectangle playerBounds = BoundsUtils.getWorldBounds(
            playerTransform.x,
            playerTransform.y,
            playerCollision.localBounds
        );

        // Calculate collectible bounds
        TransformComponent collectTransform = tm.get(collectibleEntity);
        CollisionComponent collectCollision = clm.get(collectibleEntity);
        // TODO: Why this is never used!

        Rectangle collectBounds = BoundsUtils.getWorldBounds(
            collectTransform.x,
            collectTransform.y,
            collectCollision.localBounds
        );

        if (playerBounds.overlaps(collectBounds)) {
            Gdx.app.log(TAG, "Item collected! Value: " + coin.value);
            collectible.collected = true;
            if (player != null) {
                player.coins += coin.value;
                player.gemsCollected++;
            }
        }
    }
}
