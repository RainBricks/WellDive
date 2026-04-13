package com.WellDive.map;

import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Immutable data for one preset map layout. */
public class LevelDefinition {
    private final float mapHeight;
    private final Vector2 playerSpawn;
    private final Rectangle finishBounds;
    private final List<ObstacleData> obstacles;

    public LevelDefinition(float mapHeight, Vector2 playerSpawn, Rectangle finishBounds, List<ObstacleData> obstacles) {
        this.mapHeight = mapHeight;
        this.playerSpawn = new Vector2(playerSpawn);
        this.finishBounds = new Rectangle(finishBounds);
        this.obstacles = Collections.unmodifiableList(new ArrayList<>(obstacles));
    }

    public float getMapHeight() {
        return mapHeight;
    }

    public Vector2 getPlayerSpawn() {
        return new Vector2(playerSpawn);
    }

    public Rectangle getFinishBounds() {
        return new Rectangle(finishBounds);
    }

    public List<ObstacleData> getObstacles() {
        return obstacles;
    }
}
