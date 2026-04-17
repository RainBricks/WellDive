package com.WellDive.systems;

import com.WellDive.game.map.TileHit;
import com.WellDive.game.state.BulletState;
import com.WellDive.util.BoundsUtils;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.maps.tiled.TiledMapTile;
import com.badlogic.gdx.maps.tiled.TiledMapTileLayer;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.Array;

public class BulletSystem {

    public interface BulletImpactHandler {
        boolean handleAntHit(Rectangle bulletBounds);
        void handleBreakableTileHit(TileHit tileHit);
    }

    private final Array<BulletState> bullets = new Array<>();

    private final TiledMapTile bulletTile;
    private final float bulletWidth;
    private final float bulletHeight;
    private final Rectangle bulletLocalBounds;
    private final float bulletSpeed;
    private final float bulletMaxDistance;
    private final int maxActiveBullets;

    private final TiledMapTileLayer breakableLayer;
    private final TiledMapTileLayer unbreakableLayer;
    private final CollisionSystem collisionSystem;

    public BulletSystem(
        TiledMapTile bulletTile,
        float bulletWidth,
        float bulletHeight,
        Rectangle bulletLocalBounds,
        float bulletSpeed,
        float bulletMaxDistance,
        int maxActiveBullets,
        TiledMapTileLayer breakableLayer,
        TiledMapTileLayer unbreakableLayer,
        CollisionSystem collisionSystem
    ) {
        this.bulletTile = bulletTile;
        this.bulletWidth = bulletWidth;
        this.bulletHeight = bulletHeight;
        this.bulletLocalBounds = bulletLocalBounds;
        this.bulletSpeed = bulletSpeed;
        this.bulletMaxDistance = bulletMaxDistance;
        this.maxActiveBullets = maxActiveBullets;
        this.breakableLayer = breakableLayer;
        this.unbreakableLayer = unbreakableLayer;
        this.collisionSystem = collisionSystem;
    }

    public boolean canSpawn() {
        return bullets.size < maxActiveBullets;
    }

    public boolean spawnFromPlayer(Rectangle playerBounds, float spawnOffset) {
        if (!canSpawn()) {
            return false;
        }

        float bulletBoundsX = playerBounds.x + playerBounds.width * 0.5f - bulletLocalBounds.width * 0.5f;
        float bulletBoundsY = playerBounds.y - bulletLocalBounds.height - spawnOffset;

        BulletState bullet = new BulletState();
        bullet.tile = bulletTile;
        bullet.width = bulletWidth;
        bullet.height = bulletHeight;
        bullet.x = bulletBoundsX - bulletLocalBounds.x;
        bullet.y = bulletBoundsY - bulletLocalBounds.y;
        bullet.distanceTravelled = 0f;

        bullets.add(bullet);
        return true;
    }

    public void update(float delta, float motionStep, BulletImpactHandler impactHandler) {
        for (int i = bullets.size - 1; i >= 0; i--) {
            BulletState bullet = bullets.get(i);
            if (!updateBullet(bullet, delta, motionStep, impactHandler)) {
                bullets.removeIndex(i);
            }
        }
    }

    private boolean updateBullet(
        BulletState bullet,
        float delta,
        float motionStep,
        BulletImpactHandler impactHandler
    ) {
        float remainingDistance = bulletSpeed * delta;

        while (remainingDistance > 0f) {
            float step = Math.min(motionStep, remainingDistance);
            bullet.y -= step;
            bullet.distanceTravelled += step;
            remainingDistance -= step;

            if (shouldRemoveBullet(bullet)) {
                return false;
            }

            if (!resolveBulletHit(getBulletBounds(bullet), impactHandler)) {
                return false;
            }
        }

        return true;
    }

    private boolean shouldRemoveBullet(BulletState bullet) {
        Rectangle bulletBounds = getBulletBounds(bullet);
        return bullet.distanceTravelled >= bulletMaxDistance || bulletBounds.y + bulletBounds.height < 0f;
    }

    private boolean resolveBulletHit(Rectangle bulletBounds, BulletImpactHandler impactHandler) {
        if (impactHandler.handleAntHit(bulletBounds)) {
            return false;
        }

        TileHit breakableHit = collisionSystem.findTerrainHit(bulletBounds, breakableLayer, false);
        if (breakableHit != null) {
            impactHandler.handleBreakableTileHit(breakableHit);
            return false;
        }

        return collisionSystem.findTerrainHit(bulletBounds, unbreakableLayer, false) == null;
    }

    private Rectangle getBulletBounds(BulletState bullet) {
        return BoundsUtils.getWorldBounds(
            bullet.x,
            bullet.y,
            bullet.width,
            bulletLocalBounds,
            false
        );
    }

    public void draw(SpriteBatch batch) {
        for (BulletState bullet : bullets) {
            batch.draw(
                bullet.tile.getTextureRegion(),
                bullet.x,
                bullet.y,
                bullet.width,
                bullet.height
            );
        }
    }
}
