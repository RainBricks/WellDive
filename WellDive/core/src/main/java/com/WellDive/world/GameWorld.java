package com.WellDive.world;

import com.WellDive.entities.FinishZone;
import com.WellDive.entities.Obstacle;
import com.WellDive.entities.Player;
import com.WellDive.map.LevelDefinition;
import com.WellDive.map.LevelRepository;
import com.WellDive.physics.GameContactListener;
import com.WellDive.util.Constants;
import com.badlogic.gdx.graphics.Camera;
import com.badlogic.gdx.physics.box2d.Box2DDebugRenderer;
import com.badlogic.gdx.physics.box2d.World;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.math.Vector2;

import java.util.ArrayList;
import java.util.List;

/** Owns the Box2D world, current level, and gameplay objects for the map. */
public class GameWorld {
    private final World world;
    private final Box2DDebugRenderer debugRenderer;
    private final LevelRepository levelRepository;
    private final GameContactListener contactListener;
    private final List<Obstacle> obstacles = new ArrayList<>();
    private final Array<Obstacle> obstaclesPendingRemoval = new Array<>();

    private Player player;
    private FinishZone finishZone;
    private int currentLevelIndex;
    private boolean levelCompleted;

    public GameWorld() {
        world = new World(new Vector2(0f, Constants.WORLD_GRAVITY_Y), true);
        debugRenderer = new Box2DDebugRenderer();
        levelRepository = new LevelRepository();
        contactListener = new GameContactListener(this);
        world.setContactListener(contactListener);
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
        player = new Player(world, levelDefinition.getPlayerSpawn());
        finishZone = new FinishZone(world, levelDefinition.getFinishBounds());

        for (com.WellDive.map.ObstacleData obstacleData : levelDefinition.getObstacles()) {
            obstacles.add(new Obstacle(world, obstacleData));
        }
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

    public void dispose() {
        clearCurrentLevel();
        debugRenderer.dispose();
        world.dispose();
    }

    private void flushObstacleRemovalQueue() {
        for (Obstacle obstacle : obstaclesPendingRemoval) {
            world.destroyBody(obstacle.getBody());
            obstacles.remove(obstacle);
        }
        obstaclesPendingRemoval.clear();
    }

    private void clearCurrentLevel() {
        flushObstacleRemovalQueue();

        if (player != null) {
            world.destroyBody(player.getBody());
            player = null;
        }

        if (finishZone != null) {
            world.destroyBody(finishZone.getBody());
            finishZone = null;
        }

        for (Obstacle obstacle : obstacles) {
            world.destroyBody(obstacle.getBody());
        }
        obstacles.clear();
    }
}
