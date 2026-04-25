package com.WellDive.game;

import com.WellDive.ecs.components.*;
import com.WellDive.ecs.systems.*;
import com.WellDive.game.map.MapMetrics;
import com.WellDive.game.state.GemState;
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

    // Explicit references to granular components for UI/External access
    private final HealthComponent playerHealth;
    private final ManaComponent playerMana;
    private final PlayerComponent player;
    private final CollisionComponent playerCollision;

    private final RenderSystem renderSystem;
    private final Array<Rectangle> minimapGemBounds = new Array<>();
    private final Array<Rectangle> minimapAntBounds = new Array<>();

    public GameWorld(TouchControl touchControl, SpriteBatch batch) {
        Gdx.app.log(TAG, "Initializing GameWorld (Granular ECS Mode)");
        this.engine = new Engine();
        this.mapSystem = new MapSystem();

        MapMetrics mapMetrics = mapSystem.getMapMetrics();

        CollisionSystem collisionSystem = new CollisionSystem(
            mapMetrics.tileWidth, mapMetrics.tileHeight,
            mapMetrics.mapPixelWidth, mapMetrics.mapPixelHeight,
            mapSystem.getBreakableLayer(), mapSystem.getUnbreakableLayer()
        );

        ObjectLoader objectLoader = new ObjectLoader();

        // Systems Registration
        engine.addSystem(new PlayerControlSystem(touchControl, collisionSystem));
        engine.addSystem(new WeaponSystem());
        engine.addSystem(new EnemyAiSystem(collisionSystem));
        engine.addSystem(new TimerSystem());
        engine.addSystem(new PhysicsSystem(collisionSystem, mapMetrics.gravityAcceleration, mapMetrics.maxFallSpeed));
        engine.addSystem(new BulletCollisionSystem(collisionSystem));
        engine.addSystem(new EnemyDeathSystem());

        renderSystem = new RenderSystem(batch);
        engine.addSystem(renderSystem);

        // Create Player
        playerEntity = createPlayer(objectLoader, mapMetrics);

        // Store player components
        playerHealth = playerEntity.getComponent(HealthComponent.class);
        playerMana = playerEntity.getComponent(ManaComponent.class);
        player = playerEntity.getComponent(PlayerComponent.class);
        playerCollision = playerEntity.getComponent(CollisionComponent.class);

        // Dependent Systems
        engine.addSystem(new EnemyContactSystem(playerEntity, mapMetrics.jumpLaunchSpeed));
        engine.addSystem(new CollectionSystem(playerEntity));

        engine.addEntity(playerEntity);
        Gdx.app.log(TAG, "Player successfully initialized with granular components");

        // Map Population
        Array<TiledMapTileMapObject> loadedAnts = objectLoader.loadEnemies(ANT_OBJECT_NAME,mapSystem.getEnemiesLayer());
        for (TiledMapTileMapObject ant : loadedAnts) {
            engine.addEntity(createEnemy(objectLoader, mapMetrics.antMoveSpeed, ant));
        }

        // TODO: Change this logic, we don't need GemState
        Array<GemState> loadedGems = objectLoader.loadGems(mapSystem.getObjectsLayer());
        for (GemState gem : loadedGems) {
            engine.addEntity(createGem(gem));
        }

        mapSystem.hideObjectLayers();
        cameraSystem = new CameraSystem(mapMetrics.mapPixelWidth, mapMetrics.mapPixelHeight);
    }

    private Entity createPlayer(ObjectLoader objectLoader, MapMetrics mapMetrics) {
        VisualComponent vc = objectLoader.loadPlayerVisualComponent(mapSystem.getPlayerLayer());
        TiledMapTileMapObject startTemplate = vc.standRightTemplate;
        float pWidth = objectLoader.getObjectWidth(startTemplate);
        float pHeight = objectLoader.getObjectHeight(startTemplate);

        Entity entity = engine.createEntity();

        // Add the visual component given by objectLoader
        entity.add(vc);

        // Separate logical components
        HealthComponent hc = new HealthComponent();
        ManaComponent mc = new ManaComponent();
        PlayerComponent pc = new PlayerComponent();
        StateComponent sc = new StateComponent();

        objectLoader.initializePlayerState(startTemplate, hc, mc, pc, sc);

        entity.add(hc);
        entity.add(mc);
        entity.add(pc);
        entity.add(sc);

        TransformComponent tc = new TransformComponent();
        tc.x = startTemplate.getX();
        tc.y = startTemplate.getY();
        tc.facingLeft = false;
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

        WeaponComponent wc = new WeaponComponent();
        wc.attackInterval = FIRE_INTERVAL_SECONDS;
        wc.recoilForce = PLAYER_RECOIL_UPWARD_FORCE;
        entity.add(wc);

        FirearmComponent fc = new FirearmComponent();
        fc.bulletTemplate = objectLoader.loadBulletTemplate(mapSystem.getPlayerLayer());
        fc.bulletSpeed = mapMetrics.bulletSpeed;
        fc.bulletMaxDist = mapMetrics.bulletMaxDistance;
        entity.add(fc);

        return entity;
    }

    private Entity createEnemy(ObjectLoader objectLoader, float moveSpeed, TiledMapTileMapObject enemyTemplate) {
        Entity entity = engine.createEntity();

        CollisionComponent cc = new CollisionComponent();
        cc.width = objectLoader.getObjectWidth(enemyTemplate);
        cc.height = objectLoader.getObjectHeight(enemyTemplate);
        cc.localBounds = BoundsUtils.getNamedLocalBounds(enemyTemplate.getTile(), cc.width, cc.height, "bottom");
        entity.add(cc);

        EnemyComponent enemy = new EnemyComponent();
        enemy.moveSpeed = moveSpeed;
        entity.add(enemy);

        // CollisionComponent keeps the terrain/physics bounds, while HitboxComponent
        // stores gameplay areas for contact damage, stomps, and bullet hits.
        HitboxComponent hitbox = new HitboxComponent();
        hitbox.bodyLocalBounds = BoundsUtils.getCombinedLocalBounds(enemyTemplate.getTile(), cc.width, cc.height);
        hitbox.topLocalBounds = BoundsUtils.getNamedLocalBounds(enemyTemplate.getTile(), cc.width, cc.height, "top");
        hitbox.hitLocalBounds = BoundsUtils.union(hitbox.bodyLocalBounds, hitbox.topLocalBounds);
        entity.add(hitbox);

        TransformComponent tc = new TransformComponent();
        tc.x = enemyTemplate.getX();
        tc.y = enemyTemplate.getY();
        tc.facingLeft = enemyTemplate.isFlipHorizontally();
        entity.add(tc);

        entity.add(new VelocityComponent());
        entity.add(new GravityComponent());

        VisualComponent vc = new VisualComponent();
        vc.standRightTemplate = new TiledMapTileMapObject(enemyTemplate.getTile(), false, false);
        entity.add(vc);

        HealthComponent hc = new HealthComponent();
        hc.hp = 1;
        hc.maxHp = 1;
        entity.add(hc);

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
    public HealthComponent getPlayerHealth() { return playerHealth; }
    public ManaComponent getPlayerMana() { return playerMana; }
    public PlayerComponent getPlayer() { return player; }
    public MapSystem getMapSystem() { return mapSystem; }

    public Rectangle getPlayerBounds() {
        TransformComponent tc = playerEntity.getComponent(TransformComponent.class);
        return BoundsUtils.getWorldBounds(tc.x, tc.y, playerCollision.localBounds);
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
        for (Entity enemyEntity : engine.getEntitiesFor(Family.all(EnemyComponent.class, TransformComponent.class, HitboxComponent.class).get())) {
            EnemyComponent enemy = enemyEntity.getComponent(EnemyComponent.class);
            HitboxComponent hitbox = enemyEntity.getComponent(HitboxComponent.class);
            TransformComponent tc = enemyEntity.getComponent(TransformComponent.class);
            if (enemy.alive) {
                minimapAntBounds.add(BoundsUtils.getWorldBounds(tc.x, tc.y, hitbox.bodyLocalBounds));
            }
        }
        return minimapAntBounds;
    }
}
