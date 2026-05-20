package com.WellDive.game.map;

public record MapMetrics(float tileWidth, float tileHeight, float mapPixelWidth,
                         float mapPixelHeight, float jumpMaxHeight, float gravityAcceleration,
                         float jumpLaunchSpeed, float jumpThrustAcceleration, float maxFallSpeed,
                         float bulletSpeed, float bulletMaxDistance, float enemyMoveSpeed) {
}
