package com.WellDive.game.map;

public final class MapMetrics {
    public final float tileWidth;
    public final float tileHeight;
    public final float mapPixelWidth;
    public final float mapPixelHeight;
    public final float jumpMaxHeight;
    public final float gravityAcceleration;
    public final float jumpLaunchSpeed;
    public final float jumpThrustAcceleration;
    public final float maxFallSpeed;
    public final float bulletSpeed;
    public final float bulletMaxDistance;
    public final float enemyMoveSpeed;

    public MapMetrics(
        float tileWidth,
        float tileHeight,
        float mapPixelWidth,
        float mapPixelHeight,
        float jumpMaxHeight,
        float gravityAcceleration,
        float jumpLaunchSpeed,
        float jumpThrustAcceleration,
        float maxFallSpeed,
        float bulletSpeed,
        float bulletMaxDistance,
        float enemyMoveSpeed
    ) {
        this.tileWidth = tileWidth;
        this.tileHeight = tileHeight;
        this.mapPixelWidth = mapPixelWidth;
        this.mapPixelHeight = mapPixelHeight;
        this.jumpMaxHeight = jumpMaxHeight;
        this.gravityAcceleration = gravityAcceleration;
        this.jumpLaunchSpeed = jumpLaunchSpeed;
        this.jumpThrustAcceleration = jumpThrustAcceleration;
        this.maxFallSpeed = maxFallSpeed;
        this.bulletSpeed = bulletSpeed;
        this.bulletMaxDistance = bulletMaxDistance;
        this.enemyMoveSpeed = enemyMoveSpeed;
    }
}
