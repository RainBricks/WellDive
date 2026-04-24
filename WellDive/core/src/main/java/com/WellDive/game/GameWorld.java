package com.WellDive.game;

import com.WellDive.ecs.components.*;
import com.WellDive.ecs.systems.*;
import com.WellDive.game.map.MapMetrics;
import com.WellDive.game.state.AntState;
import com.WellDive.game.state.GemState;
import com.WellDive.game.template.BulletTemplates;
import com.WellDive.game.template.PlayerTemplates;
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
    private final PlayerComponent playerStats;
    private final CollisionComponent playerCollision;

    private final RenderSystem renderSystem;

    private final float jumpLaunchSpeed;
    private final Array<Rectangle> minimapGemBounds = new Array<>();
    private final Array<Rectangle> minimapAntBounds = new Array<>();

    public GameWorld(TouchControl touchControl, SpriteBatch batch) {
        Gdx.app.log(TAG, "Initializing GameWorld");
        this.engine = new Engine();
        this.mapSystem = new MapSystem();

        MapMetrics mapMetrics = mapSystem.getMapMetrics();
        this.jumpLaunchSpeed = mapMetrics.jumpLaunchSpeed;

        CollisionSystem collisionSystem = new CollisionSystem(
            mapMetrics.tileWidth, mapMetrics.tileHeight,
            mapMetrics.mapPixelWidth, mapMetrics.mapPixelHeight,
            mapSystem.getBreakableLayer(), mapSystem.getUnbreakableLayer()
        );

        ObjectLoader objectLoader = new ObjectLoader();
        BulletTemplates bulletTemplates = objectLoader.loadBulletTemplate(mapSystem.getPlayerLayer());
        TiledMapTileMapObject bulletTemplateObj = new TiledMapTileMapObject(bulletTemplates.tile, false, false);

        // 1. Initialize Systems
        engine.addSystem(new PlayerControlSystem(touchControl, collisionSystem,
                                                 bulletTemplateObj, mapMetrics.bulletSpeed, mapMetrics.bulletMaxDistance));
        engine.addSystem(new EnemyAiSystem(collisionSystem));

        // Add TimerSystem to handle cooldowns and invincibility
        engine.addSystem(new TimerSystem());

        // Pass gravity and maxFallSpeed to PhysicsSystem
        engine.addSystem(new PhysicsSystem(collisionSystem, mapMetrics.gravityAcceleration, mapMetrics.maxFallSpeed));
        engine.addSystem(new BulletCollisionSystem(collisionSystem));

        renderSystem = new RenderSystem(batch);
        engine.addSystem(renderSystem);

        // 2. Create Player
        playerEntity = createPlayer(objectLoader, mapMetrics);
        playerStats = playerEntity.getComponent(PlayerComponent.class);
        playerCollision = playerEntity.getComponent(CollisionComponent.class);

        // Collection system needs player reference
        engine.addSystem(new CollectionSystem(playerEntity));

        engine.addEntity(playerEntity);
        Gdx.app.log(TAG, "Player entity created");

        // 3. Create Enemies (Ants) from map
        Array<AntState> loadedAnts = objectLoader.loadAnts(mapSystem.getEnemiesLayer());
        for (AntState ant : loadedAnts) {
            engine.addEntity(createEnemy(ant, mapMetrics.antMoveSpeed));
        }

        // 4. Create Collectibles (Gems) from Map
        Array<GemState> loadedGems = objectLoader.loadGems(mapSystem.getObjectsLayer());
        for (GemState gem : loadedGems) {
            engine.addEntity(createGem(gem));
        }

        mapSystem.hideObjectLayers();
        cameraSystem = new CameraSystem(mapMetrics.mapPixelWidth, mapMetrics.mapPixelHeight);
    }

    private Entity createPlayer(ObjectLoader objectLoader, MapMetrics mapMetrics) {
        PlayerTemplates templates = objectLoader.loadPlayerTemplates(mapSystem.getPlayerLayer());
        TiledMapTileMapObject startTemplate = templates.standRightTemplate;
        float pWidth = objectLoader.getObjectWidth(startTemplate);
        float pHeight = objectLoader.getObjectHeight(startTemplate);

        Entity entity = engine.createEntity();

        PlayerComponent stats = new PlayerComponent();
        objectLoader.initializePlayerState(startTemplate, stats);
        stats.hp = 10;
        entity.add(stats);

        TransformComponent tc = new TransformComponent();
        tc.x = startTemplate.getX();
        tc.y = startTemplate.getY();
        entity.add(tc);

        entity.add(new VelocityComponent());
        entity.add(new GravityComponent());

        JumpComponent jc = new JumpComponent();
        jc.jumpMaxHeight = mapMetrics.jumpMaxHeight;
        jc.jumpLaunchSpeed = mapMetrics.gravityAcceleration * MAX_JUMP_RISE_SECONDS;
        jc.jumpThrustAcceleration = mapMetrics.jumpThrustAcceleration;
        jc.maxJumpHoldTime = MAX_JUMP_HOLD_SECONDS;
        jc.jumpHoldRemaining = 0f;
        jc.jumpHoldSpeed = mapMetrics.tileHeight * JUMP_HOLD_SPEED_TILES;
        entity.add(jc);


        CollisionComponent cc = new CollisionComponent();
        cc.width = pWidth;
        cc.height = pHeight;
        cc.localBounds = BoundsUtils.getCombinedLocalBounds(startTemplate.getTile(), pWidth, pHeight);
        entity.add(cc);

        VisualComponent vc = new VisualComponent();
        vc.standRightTemplate = templates.standRightTemplate;
        vc.standLeftTemplate = templates.standLeftTemplate;
        vc.walkLeftTemplate = templates.walkLeftTemplate;
        vc.walkRightTemplate = templates.walkRightTemplate;
        vc.airTemplate = templates.airTemplate;
        entity.add(vc);

        return entity;
    }

    private Entity createEnemy(AntState ant, float moveSpeed) {
        Entity entity = engine.createEntity();

        EnemyComponent enemy = new EnemyComponent();
        enemy.moveSpeed = moveSpeed;
        enemy.bodyLocalBounds = ant.bodyLocalBounds;
        enemy.topLocalBounds = ant.topLocalBounds;
        enemy.hitLocalBounds = ant.hitLocalBounds;
        entity.add(enemy);

        TransformComponent tc = new TransformComponent();
        tc.x = ant.x;
        tc.y = ant.y;
        tc.facingLeft = ant.facingLeft;
        entity.add(tc);

        entity.add(new VelocityComponent());
        entity.add(new GravityComponent());

        CollisionComponent cc = new CollisionComponent();
        cc.width = ant.width;
        cc.height = ant.height;
        cc.localBounds = ant.bodyLocalBounds;
        entity.add(cc);

        VisualComponent vc = new VisualComponent();
        vc.standRightTemplate = new TiledMapTileMapObject(ant.tile, false, false);
        entity.add(vc);

        return entity;
    }

    private Entity createGem(GemState gem) {
        Entity entity = engine.createEntity();

        CollectibleComponent collectible = new CollectibleComponent();
        collectible.value = gem.value;
        collectible.localBounds = gem.localBounds;
        entity.add(collectible);

        TransformComponent tc = new TransformComponent();
        tc.x = gem.x;
        tc.y = gem.y;
        tc.facingLeft = gem.flipHorizontally;
        entity.add(tc);

        CollisionComponent cc = new CollisionComponent();
        cc.width = gem.width;
        cc.height = gem.height;
        cc.localBounds = gem.localBounds;
        entity.add(cc);

        VisualComponent vc = new VisualComponent();
        vc.standRightTemplate = new TiledMapTileMapObject(gem.tile, false, false);
        entity.add(vc);

        return entity;
    }

    public void update(float delta) {
        // Clean up: REMOVED manual timer decrement logic from here
        // as it is now handled by TimerSystem in the engine.

        // Core ECS Update
        engine.update(delta);

        resolveAntInteractions();
        cleanupEntities();
    }

    private void cleanupEntities() {
        // Cleanup dead enemies
        for (Entity enemyEntity : engine.getEntitiesFor(Family.all(EnemyComponent.class).get())) {
            if (!enemyEntity.getComponent(EnemyComponent.class).alive) {
                engine.removeEntity(enemyEntity);
            }
        }
        // Cleanup collected gems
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

    private void resolveAntInteractions() {
        VelocityComponent pvc = playerEntity.getComponent(VelocityComponent.class);
        Rectangle playerBounds = getPlayerBounds();

        Rectangle stompBounds = new Rectangle(
            playerBounds.x + GROUND_SENSOR_INSET,
            playerBounds.y - GROUND_SENSOR_HEIGHT,
            Math.max(1f, playerBounds.width - GROUND_SENSOR_INSET * 2f),
            GROUND_SENSOR_HEIGHT * 2f
        );

        for (Entity enemyEntity : engine.getEntitiesFor(Family.all(EnemyComponent.class, TransformComponent.class).get())) {
            EnemyComponent enemy = enemyEntity.getComponent(EnemyComponent.class);
            TransformComponent etc = enemyEntity.getComponent(TransformComponent.class);
            CollisionComponent ecc = enemyEntity.getComponent(CollisionComponent.class);

            if (!enemy.alive) continue;

            // Try Stomp
            Rectangle antTopBounds = BoundsUtils.getWorldBounds(etc.x, etc.y, ecc.width, enemy.topLocalBounds, etc.facingLeft);
            if (pvc.vy <= 0f && stompBounds.overlaps(antTopBounds)) {
                enemy.alive = false;
                playerStats.coins += 5;
                pvc.vy = jumpLaunchSpeed * PLAYER_STOMP_BOUNCE_FACTOR;
                return;
            }

            // Damage player
            if (playerStats.invincibilityRemaining <= 0f) {
                Rectangle antBodyBounds = BoundsUtils.getWorldBounds(etc.x, etc.y, ecc.width, enemy.bodyLocalBounds, etc.facingLeft);
                if (playerBounds.overlaps(antBodyBounds)) {
                    playerStats.hp = Math.max(0, playerStats.hp - 1);
                    playerStats.invincibilityRemaining = PLAYER_INVINCIBILITY_SECONDS;
                }
            }
        }
    }

    public void dispose() {
        mapSystem.dispose();
    }

    public PlayerComponent getPlayerStats() { return playerStats; }
    public MapSystem getMapSystem() { return mapSystem; }

    public Rectangle getPlayerBounds() {
        TransformComponent tc = playerEntity.getComponent(TransformComponent.class);
        return BoundsUtils.getWorldBounds(tc.x, tc.y, playerCollision.width, playerCollision.localBounds, tc.facingLeft);
    }

    public Array<Rectangle> getMinimapGemBounds() {
        minimapGemBounds.clear();
        for (Entity gemEntity : engine.getEntitiesFor(Family.all(CollectibleComponent.class, TransformComponent.class).get())) {
            CollectibleComponent gem = gemEntity.getComponent(CollectibleComponent.class);
            TransformComponent tc = gemEntity.getComponent(TransformComponent.class);
            CollisionComponent cc = gemEntity.getComponent(CollisionComponent.class);
            if (!gem.collected) {
                minimapGemBounds.add(BoundsUtils.getWorldBounds(tc.x, tc.y, cc.width, gem.localBounds, tc.facingLeft));
            }
        }
        return minimapGemBounds;
    }

    public Array<Rectangle> getMinimapAntBounds() {
        minimapAntBounds.clear();
        for (Entity enemyEntity : engine.getEntitiesFor(Family.all(EnemyComponent.class, TransformComponent.class).get())) {
            EnemyComponent enemy = enemyEntity.getComponent(EnemyComponent.class);
            TransformComponent tc = enemyEntity.getComponent(TransformComponent.class);
            CollisionComponent cc = enemyEntity.getComponent(CollisionComponent.class);
            if (enemy.alive) {
                minimapAntBounds.add(BoundsUtils.getWorldBounds(tc.x, tc.y, cc.width, enemy.bodyLocalBounds, tc.facingLeft));
            }
        }
        return minimapAntBounds;
    }
}
