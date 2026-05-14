package com.WellDive.game;

import com.WellDive.assets.GameAssets;
import com.WellDive.ecs.components.*;
import com.WellDive.ecs.components.types.AchievementName;
import com.WellDive.ecs.components.types.PlayerName;
import com.WellDive.ecs.systems.*;
import com.WellDive.game.map.MapMetrics;
import com.WellDive.ecs.components.types.MapName;
import com.WellDive.systems.*;
import com.WellDive.ui.TouchControl;
import com.WellDive.util.BoundsUtils;
import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.Family;
import com.badlogic.ashley.utils.ImmutableArray;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.Array;

import static com.WellDive.game.GameConfig.LEVEL_END_ZONE_HEIGHT_TILES;
import static com.WellDive.game.GameConfig.LEVEL_END_ZONE_WIDTH_TILES;
import static com.WellDive.util.Constants.*;

public class GameWorld {
    private static final String TAG = "GameWorld";
    private static final Family BOWSER_FAMILY = Family.all(BowserComponent.class, EnemyComponent.class).get();
    private static final float BOTTOM_TILE_TOUCH_EPSILON = 1f;

    private final Engine engine;
    private final MapSystem mapSystem;
    private final CameraSystem cameraSystem;
    private final Entity playerEntity;
    private final RenderSystem renderSystem;
    private final Rectangle levelEndZone;
    private final boolean completeOnBowserDefeat;
    private final boolean completeOnBottomTiles;
    private final boolean completeOnTaggedQuitZones;
    private final float bottomTileCompletionY;
    private final Array<Rectangle> minimapGemBounds = new Array<>();
    private final Array<Rectangle> minimapAntBounds = new Array<>();
    private double runTimeSeconds;

    public GameWorld(GameAssets assets, TouchControl touchControl, SpriteBatch batch, MapName mapName, PlayerName playerName) {
        Gdx.app.log(TAG, "Initializing GameWorld");
        this.engine = new Engine();
        this.mapSystem = assets.loadMap(mapName);
        this.completeOnBowserDefeat = mapName == MapName.MARIO2;
        this.completeOnBottomTiles = mapName == MapName.MARIO;

        MapMetrics mapMetrics = mapSystem.getMapMetrics();
        this.bottomTileCompletionY = mapMetrics.tileHeight + BOTTOM_TILE_TOUCH_EPSILON;
        this.completeOnTaggedQuitZones = QuitZoneSystem.hasQuitZones(
            mapSystem.getBreakableLayer(),
            mapSystem.getUnbreakableLayer()
        );

        CollisionSystem collisionSystem = new CollisionSystem(
            mapMetrics.tileWidth, mapMetrics.tileHeight,
            mapMetrics.mapPixelWidth, mapMetrics.mapPixelHeight,
            mapSystem.getBreakableLayer(), mapSystem.getUnbreakableLayer()
        );

        EntityFactory entityFactory = new EntityFactory(engine, mapSystem);

        levelEndZone = new Rectangle(
            0f,
            0f,
            mapMetrics.tileWidth * LEVEL_END_ZONE_WIDTH_TILES,
            mapMetrics.tileHeight * LEVEL_END_ZONE_HEIGHT_TILES
        );

        // System register
        engine.addSystem(new PlayerControlSystem(touchControl, collisionSystem));
        engine.addSystem(new WeaponSystem());
        engine.addSystem(new EnemyAiSystem(collisionSystem));
        engine.addSystem(new TimerSystem());
        engine.addSystem(new PhysicsSystem(collisionSystem, mapMetrics.gravityAcceleration, mapMetrics.maxFallSpeed));
        engine.addSystem(new BulletCollisionSystem(collisionSystem));
        engine.addSystem(new EnemyDeathSystem());
        engine.addSystem(new BowserAISystem());

        renderSystem = new RenderSystem(batch);
        engine.addSystem(renderSystem);

        // Create entities

        // Create player
        playerEntity = entityFactory.createPlayer(assets.getPlayerTemplate(playerName),assets.loadPlayerPosition(mapSystem));

        // Dependent system
        engine.addSystem(new EnemyContactSystem(playerEntity, mapMetrics.jumpLaunchSpeed));
        engine.addSystem(new CollectionSystem(playerEntity));
        engine.addSystem(new GameOverSystem());
        engine.addSystem(new QuitZoneSystem(
            playerEntity,
            this::finishLevel,
            mapSystem.getBreakableLayer(),
            mapSystem.getUnbreakableLayer()
        ));

        Gdx.app.log(TAG, "Player successfully initialized");

        // Create enemies
        // Ant
        assets.getLoadedAnts().forEach(entityFactory::createAnt);

        // Bomb
        assets.getLoadedBombs().forEach(entityFactory::createBomb);

        // Fireball
        assets.getLoadedFireballs().forEach(entityFactory::createFireball);

        // Bowser
        entityFactory.createBowser(assets.getLoadedBowser());


        // Create gems
        assets.getLoadedGems().forEach(entityFactory::createGem);

        // This line is used to hide all the entities like enemy, gems, they were on the map originally, just like drafts
        mapSystem.hideObjectLayers();
        cameraSystem = new CameraSystem(mapMetrics.mapPixelWidth, mapMetrics.mapPixelHeight);
    }

    public void update(float delta) {
        if (isGameOver()) {
            return;
        }
        runTimeSeconds += delta;
        engine.update(delta);
        checkCompletionCondition();
        cleanupEntities();
    }

    private void checkCompletionCondition() {
        if (isGameOver()) {
            return;
        }

        if (completeOnBowserDefeat) {
            checkBowserDefeated();
            return;
        }

        if (completeOnTaggedQuitZones) {
            return;
        }

        if (completeOnBottomTiles) {
            checkBottomTilesReached();
            return;
        }

        checkLevelEndZone();
    }

    private void checkLevelEndZone() {
        if (isGameOver()) {
            return;
        }

        if (getPlayerBounds().overlaps(levelEndZone)) {
            finishLevel();
        }
    }

    private void checkBottomTilesReached() {
        if (isGameOver()) {
            return;
        }

        Rectangle playerBounds = getPlayerBounds();
        if (playerBounds.y <= bottomTileCompletionY) {
            finishLevel();
        }
    }

    private void checkBowserDefeated() {
        if (isGameOver()) {
            return;
        }

        ImmutableArray<Entity> bowserEntities = engine.getEntitiesFor(BOWSER_FAMILY);
        if (bowserEntities.size() == 0) {
            return;
        }

        for (int i = 0; i < bowserEntities.size(); i++) {
            EnemyComponent enemy = bowserEntities.get(i).getComponent(EnemyComponent.class);
            if (enemy.alive) {
                return;
            }
        }

        finishLevel();
    }

    private void finishLevel() {
        if (isGameOver()) {
            return;
        }

        PlayerComponent player = getPlayer();
        GameOverComponent gameOver = new GameOverComponent();
        gameOver.finalScore = ScoreCalculator.calculateFinalScore(player, runTimeSeconds);
        gameOver.finalKills = player.kills;
        gameOver.levelComplete = true;
        gameOver.unlockedAchievements.addAll(
            AchievementEvaluator.evaluateLevelComplete(player, getPlayerHealth(), runTimeSeconds)
        );
        Gdx.app.log(TAG, "Level complete with HP=" + getPlayerHealth().hp + ", achievements=" + gameOver.unlockedAchievements);
        playerEntity.add(gameOver);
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
    public boolean isGameOver() { return playerEntity.getComponent(GameOverComponent.class) != null; }
    public boolean isLevelComplete() {
        GameOverComponent gameOver = playerEntity.getComponent(GameOverComponent.class);
        return gameOver != null && gameOver.levelComplete;
    }
    public int getFinalScore() {
        GameOverComponent gameOver = playerEntity.getComponent(GameOverComponent.class);
        if (gameOver != null) {
            return gameOver.finalScore;
        }
        return ScoreCalculator.calculateFinalScore(getPlayer(), runTimeSeconds);
    }

    public int getFinalKills() {
        GameOverComponent gameOver = playerEntity.getComponent(GameOverComponent.class);
        return gameOver != null ? gameOver.finalKills : getPlayer().kills;
    }

    public Array<AchievementName> getFinalAchievements() {
        GameOverComponent gameOver = playerEntity.getComponent(GameOverComponent.class);
        if (gameOver == null || !gameOver.levelComplete) {
            return new Array<>();
        }
        if (gameOver.unlockedAchievements.size == 0) {
            gameOver.unlockedAchievements.addAll(
                AchievementEvaluator.evaluateLevelComplete(getPlayer(), getPlayerHealth(), runTimeSeconds)
            );
        }
        return gameOver.unlockedAchievements;
    }

    public double getFinalClearTime() {
        return runTimeSeconds;
    }

    public Rectangle getPlayerBounds() {
        TransformComponent tc = playerEntity.getComponent(TransformComponent.class);
        com.badlogic.gdx.math.Polygon playerPoly = BoundsUtils.getWorldPolygon(
            tc.x,
            tc.y,
            playerEntity.getComponent(CollisionComponent.class).localPolygon
        );
        return playerPoly.getBoundingRectangle();
    }

    public Array<Rectangle> getMinimapGemBounds() {
        minimapGemBounds.clear();
        for (Entity gemEntity : engine.getEntitiesFor(Family.all(CollectibleComponent.class, TransformComponent.class, CollisionComponent.class).get())) {
            CollectibleComponent gem = gemEntity.getComponent(CollectibleComponent.class);
            TransformComponent tc = gemEntity.getComponent(TransformComponent.class);
            CollisionComponent cc = gemEntity.getComponent(CollisionComponent.class);
            if (!gem.collected) {
                com.badlogic.gdx.math.Polygon worldPoly = BoundsUtils.getWorldPolygon(tc.x, tc.y, cc.localPolygon);
                minimapGemBounds.add(worldPoly.getBoundingRectangle());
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
                com.badlogic.gdx.math.Polygon worldPoly = BoundsUtils.getWorldPolygon(tc.x, tc.y, hitbox.bodyLocalPolygon);
                minimapAntBounds.add(worldPoly.getBoundingRectangle());
            }
        }
        return minimapAntBounds;
    }

    public Rectangle getLevelEndZoneBounds() {
        return levelEndZone;
    }
}
