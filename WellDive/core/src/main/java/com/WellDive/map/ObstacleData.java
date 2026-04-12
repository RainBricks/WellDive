package com.WellDive.map;

import com.WellDive.physics.ObstacleType;

/** Immutable rectangle data used to spawn obstacles inside a preset level. */
public class ObstacleData {
    private final float x;
    private final float y;
    private final float width;
    private final float height;
    private final ObstacleType type;

    public ObstacleData(float x, float y, float width, float height, ObstacleType type) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.type = type;
    }

    public float getX() {
        return x;
    }

    public float getY() {
        return y;
    }

    public float getWidth() {
        return width;
    }

    public float getHeight() {
        return height;
    }

    public ObstacleType getType() {
        return type;
    }
}
