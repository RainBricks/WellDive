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

        // 1. Systems Registration
        engine.addSystem(new PlayerControlSystem(touchControl, collisionSystem));
        engine.addSystem(new WeaponSystem());
        engine.addSystem(new EnemyAiSystem(collisionSystem));
        engine.addSystem(new TimerSystem());
        engine.addSystem(new PhysicsSystem(collisionSystem, mapMetrics.gravityAcceleration, mapMetrics.maxFallSpeed));
        engine.addSystem(new BulletCollisionSystem(collisionSystem));

        renderSystem = new RenderSystem(batch);
        engine.addSystem(renderSystem);

        // 2. Create Granular Player
        playerEntity = createPlayer(objectLoader, mapMetrics);

        // Cache references AFTER creation
        playerHealth = playerEntity.getComponent(HealthComponent.class);
        playerMana = playerEntity.getComponent(ManaComponent.class);
        player = playerEntity.getComponent(PlayerComponent.class);
        playerCollision = playerEntity.getComponent(CollisionComponent.class);

        // 3. Dependent Systems
        engine.addSystem(new EnemyContactSystem(playerEntity, mapMetrics.jumpLaunchSpeed));
        engine.addSystem(new CollectionSystem(playerEntity));

        engine.addEntity(playerEntity);
        Gdx.app.log(TAG, "Player successfully initialized with granular components");

        // 4. Map Population
        Array<AntState> loadedAnts = objectLoader.loadAnts(mapSystem.getEnemiesLayer());
        for (AntState ant : loadedAnts) {
            engine.addEntity(createEnemy(ant, mapMetrics.antMoveSpeed));
        }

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

        // Separate logical components
        HealthComponent hc = new HealthComponent();
        ManaComponent mc = new ManaComponent();
        PlayerComponent pc = new PlayerComponent();
        StateComponent sc = new StateComponent();

        objectLoader.initializePlayerState(startTemplate, hc, mc, pc, sc);

        entity.add(new PlayerComponent()); // Tag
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

        VisualComponent vc = new VisualComponent();
        vc.standRightTemplate = templates.standRightTemplate;
        vc.standLeftTemplate = templates.standLeftTemplate;
        vc.walkLeftTemplate = templates.walkLeftTemplate;
        vc.walkRightTemplate = templates.walkRightTemplate;
        vc.airTemplate = templates.airTemplate;
        entity.add(vc);

        WeaponComponent wc = new WeaponComponent();
        wc.attackInterval = FIRE_INTERVAL_SECONDS;
        wc.recoilForce = PLAYER_RECOIL_UPWARD_FORCE;
        entity.add(wc);

        FirearmComponent fc = new FirearmComponent();
        BulletTemplates bulletTemplates = objectLoader.loadBulletTemplate(mapSystem.getPlayerLayer());
        fc.bulletTemplate = new TiledMapTileMapObject(bulletTemplates.tile, false, false);
        fc.bulletSpeed = mapMetrics.bulletSpeed;
        fc.bulletMaxDist = mapMetrics.bulletMaxDistance;
        entity.add(fc);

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
        for (Entity enemyEntity : engine.getEntitiesFor(Family.all(EnemyComponent.class, TransformComponent.class).get())) {
            EnemyComponent enemy = enemyEntity.getComponent(EnemyComponent.class);
            TransformComponent tc = enemyEntity.getComponent(TransformComponent.class);
            if (enemy.alive) {
                minimapAntBounds.add(BoundsUtils.getWorldBounds(tc.x, tc.y, enemy.bodyLocalBounds));
            }
        }
        return minimapAntBounds;
    }
}
