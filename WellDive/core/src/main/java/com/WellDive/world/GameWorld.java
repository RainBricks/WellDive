package com.WellDive.world;

import com.WellDive.entities.Bonus;
import com.WellDive.entities.FinishZone;
import com.WellDive.entities.Obstacle;
import com.WellDive.entities.Player;
import com.WellDive.game.GameConfig;
import com.WellDive.map.LevelDefinition;
import com.WellDive.map.LevelRepository;
import com.WellDive.map.ObstacleData;
import com.WellDive.physics.GameContactListener;
import com.WellDive.util.Constants;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Camera;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.Body;
import com.badlogic.gdx.physics.box2d.BodyDef;
import com.badlogic.gdx.physics.box2d.Box2DDebugRenderer;
import com.badlogic.gdx.physics.box2d.FixtureDef;
import com.badlogic.gdx.physics.box2d.PolygonShape;
import com.badlogic.gdx.physics.box2d.World;
import com.badlogic.gdx.utils.Array;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Owns the Box2D world, current level, and gameplay objects for the map. */
public class GameWorld {
    private final World world;
    private final Box2DDebugRenderer debugRenderer;
    private final LevelRepository levelRepository;
    private final GameContactListener contactListener;
    private final List<Body> mapBoundaryBodies = new ArrayList<>();
    private final List<Bonus> bonuses = new ArrayList<>();
    private final List<Obstacle> obstacles = new ArrayList<>();
    private final Array<Bonus> bonusesPendingRemoval = new Array<>();
    private final Array<Obstacle> obstaclesPendingRemoval = new Array<>();

    private Player player;
    private FinishZone finishZone;
    private int currentLevelIndex;
    private boolean levelCompleted;
    private float currentMapHeight = GameConfig.WORLD_HEIGHT;

    public GameWorld() {
        world = new World(new Vector2(0f, Constants.WORLD_GRAVITY_Y), true);
        debugRenderer = new Box2DDebugRenderer();
        levelRepository = new LevelRepository();
        contactListener = new GameContactListener(this);
        world.setContactListener(contactListener);
        createMapBoundaries(currentMapHeight);
        loadLevel(0);
    }

    public void applyPlayerInput(boolean leftPressed, boolean rightPressed) {
        if (player == null) {
            return;
        }

        if (leftPressed == rightPressed) {
            player.stopHorizontal();
            return;
        }

        if (leftPressed) {
            player.moveLeft();
        } else {
            player.moveRight();
        }
    }

    public void update(float delta) {
        float timeStep = Math.min(delta, Constants.MAX_STEP_TIME);
        world.step(timeStep, Constants.VELOCITY_ITERATIONS, Constants.POSITION_ITERATIONS);
        flushBonusCollectionQueue();
        flushObstacleRemovalQueue();
    }

    public void renderDebug(Camera camera) {
        debugRenderer.render(world, camera.combined);
    }

    public void loadLevel(int levelIndex) {
        clearCurrentLevel();
        currentLevelIndex = Math.max(0, Math.min(levelIndex, levelRepository.getLevelCount() - 1));
        levelCompleted = false;

        LevelDefinition levelDefinition = levelRepository.getLevel(currentLevelIndex);
        currentMapHeight = levelDefinition.getMapHeight();
        rebuildMapBoundaries();

        player = new Player(world, levelDefinition.getPlayerSpawn());
        finishZone = new FinishZone(world, levelDefinition.getFinishBounds());

        for (ObstacleData obstacleData : levelDefinition.getObstacles()) {
            obstacles.add(new Obstacle(world, obstacleData));
        }

        generateBonuses(levelDefinition);
    }

    public void advanceToNextLevel() {
        if (hasNextLevel()) {
            loadLevel(currentLevelIndex + 1);
        }
    }

    public boolean hasNextLevel() {
        return currentLevelIndex < levelRepository.getLevelCount() - 1;
    }

    public void queueObstacleRemoval(Obstacle obstacle) {
        if (obstacle == null || obstacle.isQueuedForRemoval()) {
            return;
        }

        obstacle.markQueuedForRemoval();
        obstaclesPendingRemoval.add(obstacle);
    }

    public void queueBonusCollection(Bonus bonus) {
        if (bonus == null || bonus.isQueuedForRemoval()) {
            return;
        }

        bonus.markQueuedForRemoval();
        bonusesPendingRemoval.add(bonus);
        System.out.println("Player touched a bonus. Reward effect TODO.");
        Gdx.app.log("Bonus", "Player touched a bonus. Reward effect TODO.");
    }

    public void markLevelCompleted() {
        levelCompleted = true;
    }

    public boolean isLevelCompleted() {
        return levelCompleted;
    }

    public int getCurrentLevelNumber() {
        return currentLevelIndex + 1;
    }

    public Player getPlayer() {
        return player;
    }

    public List<Bonus> getBonuses() {
        return Collections.unmodifiableList(bonuses);
    }

    public void dispose() {
        clearCurrentLevel();
        clearMapBoundaries();
        debugRenderer.dispose();
        world.dispose();
    }

    private void createMapBoundaries(float mapHeight) {
        float thickness = Constants.MAP_BOUNDARY_THICKNESS;
        float worldWidth = GameConfig.WORLD_WIDTH;
        float worldHeight = mapHeight;

        mapBoundaryBodies.add(createBoundaryWall(
            -thickness * 0.5f,
            worldHeight * 0.5f,
            thickness,
            worldHeight + thickness * 2f
        ));
        mapBoundaryBodies.add(createBoundaryWall(
            worldWidth + thickness * 0.5f,
            worldHeight * 0.5f,
            thickness,
            worldHeight + thickness * 2f
        ));
        mapBoundaryBodies.add(createBoundaryWall(
            worldWidth * 0.5f,
            worldHeight + thickness * 0.5f,
            worldWidth + thickness * 2f,
            thickness
        ));
    }

    private void rebuildMapBoundaries() {
        clearMapBoundaries();
        createMapBoundaries(currentMapHeight);
    }

    private Body createBoundaryWall(float centerX, float centerY, float width, float height) {
        BodyDef bodyDef = new BodyDef();
        bodyDef.type = BodyDef.BodyType.StaticBody;
        bodyDef.position.set(centerX, centerY);

        Body boundaryBody = world.createBody(bodyDef);

        PolygonShape shape = new PolygonShape();
        shape.setAsBox(width * 0.5f, height * 0.5f);

        FixtureDef fixtureDef = new FixtureDef();
        fixtureDef.shape = shape;
        fixtureDef.friction = 0.8f;
        boundaryBody.createFixture(fixtureDef);

        shape.dispose();
        return boundaryBody;
    }

    private void clearMapBoundaries() {
        for (Body boundaryBody : mapBoundaryBodies) {
            world.destroyBody(boundaryBody);
        }
        mapBoundaryBodies.clear();
    }

    private void generateBonuses(LevelDefinition levelDefinition) {
        List<ObstacleData> platforms = levelDefinition.getObstacles();
        if (platforms.isEmpty()) {
            return;
        }

        int bonusCount = Math.max(
            1,
            MathUtils.ceil(levelDefinition.getMapHeight() / (GameConfig.WORLD_HEIGHT * Constants.BONUS_VERTICAL_SPAN_IN_SCREENS))
        );

        for (int i = 0; i < bonusCount; i++) {
            ObstacleData platform = platforms.get(MathUtils.random(platforms.size() - 1));
            float minX = platform.getX() - platform.getWidth() * 0.5f + Constants.BONUS_RADIUS;
            float maxX = platform.getX() + platform.getWidth() * 0.5f - Constants.BONUS_RADIUS;
            float bonusX = minX < maxX ? MathUtils.random(minX, maxX) : platform.getX();
            float bonusY = platform.getY() + platform.getHeight() * 0.5f + Constants.BONUS_PLATFORM_OFFSET;
            bonuses.add(new Bonus(world, new Vector2(bonusX, bonusY)));
        }
    }

    private void flushBonusCollectionQueue() {
        for (Bonus bonus : bonusesPendingRemoval) {
            world.destroyBody(bonus.getBody());
            bonuses.remove(bonus);
        }
        bonusesPendingRemoval.clear();
    }

    private void flushObstacleRemovalQueue() {
        for (Obstacle obstacle : obstaclesPendingRemoval) {
            world.destroyBody(obstacle.getBody());
            obstacles.remove(obstacle);
        }
        obstaclesPendingRemoval.clear();
    }

    private void clearCurrentLevel() {
        flushBonusCollectionQueue();
        flushObstacleRemovalQueue();

        if (player != null) {
            world.destroyBody(player.getBody());
            player = null;
        }

        if (finishZone != null) {
            world.destroyBody(finishZone.getBody());
            finishZone = null;
        }

        for (Bonus bonus : bonuses) {
            world.destroyBody(bonus.getBody());
        }
        bonuses.clear();

        for (Obstacle obstacle : obstacles) {
            world.destroyBody(obstacle.getBody());
        }
        obstacles.clear();
    }
}
