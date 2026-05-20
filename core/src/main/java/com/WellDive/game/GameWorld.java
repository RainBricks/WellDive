package com.WellDive.game;

import com.WellDive.assets.GameAssets;
import com.WellDive.ecs.components.*;
import com.WellDive.ecs.components.types.AchievementName;
import com.WellDive.ecs.components.types.PlayerName;
import com.WellDive.ecs.systems.*;
import com.WellDive.ecs.systems.weapon.WeaponSystem;
import com.WellDive.game.factory.AntFactory;
import com.WellDive.game.factory.BombFactory;
import com.WellDive.game.factory.BowserFactory;
import com.WellDive.game.factory.FireballFactory;
import com.WellDive.game.factory.GemFactory;
import com.WellDive.game.factory.PlayerFactory;
import com.WellDive.game.factory.params.BowserParams;
import com.WellDive.game.factory.params.PlayerParams;
import com.WellDive.game.map.MapMetrics;
import com.WellDive.ecs.components.types.MapName;
import com.WellDive.systems.*;
import com.WellDive.ui.PlayerUI;
import com.WellDive.util.BoundsUtils;
import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.Family;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.Array;

import static com.WellDive.util.Constants.*;

public class GameWorld {
    private static final String TAG = "GameWorld";

    private final Engine engine;
    private final MapSystem mapSystem;
    private final MapName mapName;
    private final CameraSystem cameraSystem;
    private final Entity playerEntity;
    private final RenderSystem renderSystem;
    private final Array<Rectangle> minimapGemBounds = new Array<>();
    private final Array<Rectangle> minimapAntBounds = new Array<>();
    private double runTimeSeconds;

    public GameWorld(PlayerUI touchControl, SpriteBatch batch, MapName mapName, PlayerName playerName) {
        Gdx.app.log(TAG, "Initializing GameWorld");
        this.engine = new Engine();
        this.mapName = mapName;
        this.mapSystem =  GameAssets.getGameAssets().loadMap(mapName);

        MapMetrics mapMetrics = mapSystem.getMapMetrics();

        CollisionSystem collisionSystem = new CollisionSystem(
            mapMetrics.tileWidth(), mapMetrics.tileHeight(),
            mapMetrics.mapPixelWidth(), mapMetrics.mapPixelHeight(),
            mapSystem.getBreakableLayer(), mapSystem.getUnbreakableLayer()
        );


        // Factory init
        PlayerFactory playerFactory = new PlayerFactory(engine, mapSystem);
        AntFactory antFactory = new AntFactory(engine, mapSystem);
        BowserFactory bowserFactory = new BowserFactory(engine, mapSystem);
        BombFactory bombFactory = new BombFactory(engine, mapSystem);
        FireballFactory fireballFactory = new FireballFactory(engine, mapSystem);
        GemFactory gemFactory = new GemFactory(engine, mapSystem);

        // System register
        engine.addSystem(new PlayerControlSystem(touchControl, collisionSystem));
        engine.addSystem(new WeaponSystem(touchControl));
        engine.addSystem(new EnemyAiSystem(collisionSystem));
        engine.addSystem(new TimerSystem());
        engine.addSystem(new PhysicsSystem(collisionSystem, mapMetrics.tileHeight() * GameConfig.GRAVITY_ACCELERATION_TILES, mapMetrics.tileHeight() * GameConfig.MAX_FALL_SPEED_TILES));
        engine.addSystem(new AttackSystem(collisionSystem,mapSystem.getBreakableLayer(),mapMetrics));
        engine.addSystem(new EnemyDeathSystem());

        renderSystem = new RenderSystem(batch);
        engine.addSystem(renderSystem);

        // Create entities

        // Create player
        playerEntity = playerFactory.create(new PlayerParams(GameAssets.getGameAssets().getPlayerTemplate(playerName), GameAssets.getGameAssets().loadPlayerPosition(mapSystem)));

        // Dependent system
        engine.addSystem(new BowserAISystem());
        engine.addSystem(new FloatingMovementSystem(playerEntity, collisionSystem));
        engine.addSystem(new FloatingCollisionSystem());
        engine.addSystem(new EnemyContactSystem(playerEntity, mapMetrics.tileHeight() * GameConfig.ENEMY_MOVE_SPEED_TILES));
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
        GameAssets.getGameAssets().getLoadedAnts().forEach(antFactory::create);

        // Bomb
        GameAssets.getGameAssets().getLoadedBombs().forEach(bombFactory::create);

        // Fireball
        GameAssets.getGameAssets().getLoadedFireballs().forEach(fireballFactory::create);

        // Bowser
        bowserFactory.create(new BowserParams(GameAssets.getGameAssets().getLoadedBowser(),this::finishLevel));


        // Create gems
        GameAssets.getGameAssets().getLoadedGems().forEach(gemFactory::create);

        // This line is used to hide all the entities like enemy, gems, they were on the map originally, just like drafts
        mapSystem.hideObjectLayers();
        cameraSystem = new CameraSystem(mapMetrics.mapPixelWidth(), mapMetrics.mapPixelHeight());
    }

    public void update(float delta) {
        if (isGameOver()) {
            return;
        }
        runTimeSeconds += delta;
        engine.update(delta);
    }

    private void finishLevel() {
        if (isGameOver()) {
            return;
        }

        PlayerComponent player = playerEntity.getComponent(PlayerComponent.class);
        GameOverComponent gameOver = new GameOverComponent();
        gameOver.finalScore = ScoreCalculator.calculateFinalScore(player, runTimeSeconds);
        gameOver.finalKills = player.kills;
        gameOver.levelComplete = true;
        gameOver.unlockedAchievements.addAll(
            AchievementEvaluator.evaluateLevelComplete(player, playerEntity.getComponent(HealthComponent.class), runTimeSeconds, mapName)
        );
        Gdx.app.log(TAG, "Level complete with HP=" + getPlayerHP() + ", achievements=" + gameOver.unlockedAchievements);
        playerEntity.add(gameOver);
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
    public int getPlayerHP() { return playerEntity.getComponent(HealthComponent.class).hp; }
    public int getPlayerMP() { return playerEntity.getComponent(ManaComponent.class).mp; }
    public int getPlayerCoins() {return playerEntity.getComponent(PlayerComponent.class).coins;}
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
        return ScoreCalculator.calculateFinalScore(playerEntity.getComponent(PlayerComponent.class), runTimeSeconds);
    }

    public int getFinalKills() {
        GameOverComponent gameOver = playerEntity.getComponent(GameOverComponent.class);
        return gameOver != null ? gameOver.finalKills : playerEntity.getComponent(PlayerComponent.class).kills;
    }

    public Array<AchievementName> getFinalAchievements() {
        GameOverComponent gameOver = playerEntity.getComponent(GameOverComponent.class);
        if (gameOver == null) {
            return new Array<>();
        }
        if (gameOver.levelComplete && gameOver.unlockedAchievements.size == 0) {
            gameOver.unlockedAchievements.addAll(
                AchievementEvaluator.evaluateLevelComplete(playerEntity.getComponent(PlayerComponent.class), playerEntity.getComponent(HealthComponent.class), runTimeSeconds, mapName)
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
}
