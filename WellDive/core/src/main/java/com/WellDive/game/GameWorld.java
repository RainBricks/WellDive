package com.WellDive.game;

import com.WellDive.ecs.components.*;
import com.WellDive.ecs.systems.*;
import com.WellDive.game.map.MapMetrics;
import com.WellDive.systems.*;
import com.WellDive.ui.TouchControl;
import com.WellDive.util.BoundsUtils;
import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.Family;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.maps.tiled.objects.TiledMapTileMapObject;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.Array;

import static com.WellDive.game.GameConfig.*;
import static com.WellDive.util.Constants.*;

public class GameWorld {
    private static final String TAG = "GameWorld";

    private final Engine engine;
    private final MapSystem mapSystem;
    private final CameraSystem cameraSystem;
    private final Entity playerEntity;
    private final RenderSystem renderSystem;
    private final Array<Rectangle> minimapGemBounds = new Array<>();
    private final Array<Rectangle> minimapAntBounds = new Array<>();

    public GameWorld(TouchControl touchControl, SpriteBatch batch) {
        Gdx.app.log(TAG, "Initializing GameWorld");
        this.engine = new Engine();
        this.mapSystem = new MapSystem(MAP_PATH);

        MapMetrics mapMetrics = mapSystem.getMapMetrics();

        CollisionSystem collisionSystem = new CollisionSystem(
            mapMetrics.tileWidth, mapMetrics.tileHeight,
            mapMetrics.mapPixelWidth, mapMetrics.mapPixelHeight,
            mapSystem.getBreakableLayer(), mapSystem.getUnbreakableLayer()
        );

        ObjectLoader objectLoader = new ObjectLoader();

        EntityFactory entityFactory = new EntityFactory(engine, objectLoader, mapSystem);

        // System register
        engine.addSystem(new PlayerControlSystem(touchControl, collisionSystem));
        engine.addSystem(new WeaponSystem());
        engine.addSystem(new EnemyAiSystem(collisionSystem));
        engine.addSystem(new TimerSystem());
        engine.addSystem(new PhysicsSystem(collisionSystem, mapMetrics.gravityAcceleration, mapMetrics.maxFallSpeed));
        engine.addSystem(new BulletCollisionSystem(collisionSystem));
        renderSystem = new RenderSystem(batch);
        engine.addSystem(renderSystem);

        // Create entities

        // Create player
        playerEntity = entityFactory.createPlayer();

        // Dependent system
        engine.addSystem(new EnemyContactSystem(playerEntity, mapMetrics.jumpLaunchSpeed));
        engine.addSystem(new CollectionSystem(playerEntity));

        Gdx.app.log(TAG, "Player successfully initialized");

        // Create enemies
        Array<TiledMapTileMapObject> loadedAnts = objectLoader.getObjects(mapSystem.getEnemiesLayer(), ANT_OBJECT_NAME, "enemy");
        for (TiledMapTileMapObject ant : loadedAnts) {
            entityFactory.createAnt(ant);// Entities are added inside factory
        }

        // Create gems
        Array<TiledMapTileMapObject> loadedGems = objectLoader.getObjects(mapSystem.getObjectsLayer(), GEM_OBJECT_NAME, "gem");
        for (TiledMapTileMapObject gem : loadedGems) {
            entityFactory.createGem(gem);
        }

        mapSystem.hideObjectLayers();
        cameraSystem = new CameraSystem(mapMetrics.mapPixelWidth, mapMetrics.mapPixelHeight);
    }

    public void update(float delta) {
        engine.update(delta);
        cleanupEntities();
    }

    private void cleanupEntities() {
        for (Entity enemyEntity : engine.getEntitiesFor(Family.all(EnemyComponent.class).get())) {
            if (!enemyEntity.getComponent(EnemyComponent.class).alive) {
                engine.removeEntity(enemyEntity);
            }
        }
        for (Entity gemEntity : engine.getEntitiesFor(Family.all(CollectibleComponent.class).get())) {
            if (gemEntity.getComponent(CollectibleComponent.class).collected) {
                engine.removeEntity(gemEntity);
            }
        }
    }

    public void render(OrthographicCamera camera) {
        Rectangle playerBounds = getPlayerBounds();
        cameraSystem.update(camera, playerBounds, WORLD_CAMERA_ZOOM);
        mapSystem.render(camera);
        renderSystem.render(camera);
    }

    public void dispose() {
        mapSystem.dispose();
    }

    // Getters
    public HealthComponent getPlayerHealth() { return playerEntity.getComponent(HealthComponent.class); }
    public ManaComponent getPlayerMana() { return playerEntity.getComponent(ManaComponent.class); }
    public PlayerComponent getPlayer() { return playerEntity.getComponent(PlayerComponent.class); }
    public MapSystem getMapSystem() { return mapSystem; }

    public Rectangle getPlayerBounds() {
        TransformComponent tc = playerEntity.getComponent(TransformComponent.class);
        return BoundsUtils.getWorldBounds(tc.x, tc.y, playerEntity.getComponent(CollisionComponent.class).localBounds);
    }

    public Array<Rectangle> getMinimapGemBounds() {
        minimapGemBounds.clear();
        for (Entity gemEntity : engine.getEntitiesFor(Family.all(CollectibleComponent.class, TransformComponent.class).get())) {
            CollectibleComponent gem = gemEntity.getComponent(CollectibleComponent.class);
            TransformComponent tc = gemEntity.getComponent(TransformComponent.class);
            if (!gem.collected) {
                minimapGemBounds.add(BoundsUtils.getWorldBounds(tc.x, tc.y, gem.localBounds));
            }
        }
        return minimapGemBounds;
    }

    public Array<Rectangle> getMinimapAntBounds() {
        minimapAntBounds.clear();
        for (Entity enemyEntity : engine.getEntitiesFor(Family.all(EnemyComponent.class, CollisionComponent.class, TransformComponent.class).get())) {
            EnemyComponent ec = enemyEntity.getComponent(EnemyComponent.class);
            CollisionComponent cc = enemyEntity.getComponent(CollisionComponent.class);
            TransformComponent tc = enemyEntity.getComponent(TransformComponent.class);
            if (ec.alive) {
                minimapAntBounds.add(BoundsUtils.getWorldBounds(tc.x, tc.y, cc.localBounds));
            }
        }
        return minimapAntBounds;
    }
}
