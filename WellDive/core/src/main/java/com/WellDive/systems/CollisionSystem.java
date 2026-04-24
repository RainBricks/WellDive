package com.WellDive.systems;

import com.WellDive.game.map.TileHit;
import com.WellDive.util.BoundsUtils;
import com.badlogic.gdx.maps.tiled.TiledMapTileLayer;
import com.badlogic.gdx.math.Rectangle;

public class CollisionSystem {
    private final float tileWidth;
    private final float tileHeight;
    private final float mapPixelWidth;
    private final float mapPixelHeight;
    private final TiledMapTileLayer breakableLayer;
    private final TiledMapTileLayer unbreakableLayer;

    public CollisionSystem(
        float tileWidth,
        float tileHeight,
        float mapPixelWidth,
        float mapPixelHeight,
        TiledMapTileLayer breakableLayer,
        TiledMapTileLayer unbreakableLayer
    ) {
        this.tileWidth = tileWidth;
        this.tileHeight = tileHeight;
        this.mapPixelWidth = mapPixelWidth;
        this.mapPixelHeight = mapPixelHeight;
        this.breakableLayer = breakableLayer;
        this.unbreakableLayer = unbreakableLayer;
    }

    public TiledMapTileLayer getBreakableLayer() {
        return breakableLayer;
    }

    public TiledMapTileLayer getUnbreakableLayer() {
        return unbreakableLayer;
    }

    public boolean collidesWithTerrain(Rectangle bounds) {
        if (bounds.x < 0f || bounds.y < 0f
            || bounds.x + bounds.width > mapPixelWidth
            || bounds.y + bounds.height > mapPixelHeight) {
            return true;
        }

        return findTerrainHit(bounds, breakableLayer, false) != null
            || findTerrainHit(bounds, unbreakableLayer, false) != null;
    }

    public TileHit findTerrainHit(Rectangle bounds, TiledMapTileLayer layer, boolean ignoreOutside) {
        if (!ignoreOutside && (
            bounds.x < 0f || bounds.y < 0f
                || bounds.x + bounds.width > mapPixelWidth
                || bounds.y + bounds.height > mapPixelHeight
        )) {
            return new TileHit(-1, -1);
        }

        int minCellX = Math.max(0, (int) Math.floor(bounds.x / tileWidth));
        int maxCellX = Math.min(layer.getWidth() - 1, (int) Math.floor((bounds.x + bounds.width - 0.001f) / tileWidth));
        int minCellY = Math.max(0, (int) Math.floor(bounds.y / tileHeight));
        int maxCellY = Math.min(layer.getHeight() - 1, (int) Math.floor((bounds.y + bounds.height - 0.001f) / tileHeight));

        for (int cellY = minCellY; cellY <= maxCellY; cellY++) {
            for (int cellX = minCellX; cellX <= maxCellX; cellX++) {
                TiledMapTileLayer.Cell cell = layer.getCell(cellX, cellY);
                if (cell == null || cell.getTile() == null) {
                    continue;
                }

                Rectangle tileBounds = BoundsUtils.getCombinedLocalBounds(cell.getTile(), tileWidth, tileHeight);
                Rectangle worldBounds = new Rectangle(
                    cellX * tileWidth + tileBounds.x,
                    cellY * tileHeight + tileBounds.y,
                    tileBounds.width,
                    tileBounds.height
                );

                if (worldBounds.overlaps(bounds)) {
                    return new TileHit(cellX, cellY);
                }
            }
        }

        return null;
    }
}
