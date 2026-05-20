package com.WellDive.systems;

import com.WellDive.game.map.TileHit;
import com.WellDive.util.BoundsUtils;
import com.badlogic.gdx.maps.tiled.TiledMapTileLayer;
import com.badlogic.gdx.math.Intersector;
import com.badlogic.gdx.math.Polygon;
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

    public boolean collidesWithTerrain(Polygon bounds) {
        Rectangle bbox = bounds.getBoundingRectangle();
        if (bbox.x < 0f || bbox.y < 0f
            || bbox.x + bbox.width > mapPixelWidth
            || bbox.y + bbox.height > mapPixelHeight) {
            return true;
        }

        return findTerrainHit(bounds, false) != null
            ||  findTerrainHitUnbreakable(bounds) != null;
    }


    public TileHit findTerrainHit(Polygon bounds, boolean ignoreOutside) {
        Rectangle bbox = bounds.getBoundingRectangle();

        if (!ignoreOutside && (
            bbox.x < 0f || bbox.y < 0f
                || bbox.x + bbox.width > mapPixelWidth
                || bbox.y + bbox.height > mapPixelHeight
        )) {
            return new TileHit(-1, -1);
        }


        int minCellX = Math.max(0, (int) Math.floor(bbox.x / tileWidth));
        int maxCellX = Math.min(breakableLayer.getWidth() - 1, (int) Math.floor((bbox.x + bbox.width - 0.001f) / tileWidth));
        int minCellY = Math.max(0, (int) Math.floor(bbox.y / tileHeight));
        int maxCellY = Math.min(breakableLayer.getHeight() - 1, (int) Math.floor((bbox.y + bbox.height - 0.001f) / tileHeight));

        for (int cellY = minCellY; cellY <= maxCellY; cellY++) {
            for (int cellX = minCellX; cellX <= maxCellX; cellX++) {
                TiledMapTileLayer.Cell cell = breakableLayer.getCell(cellX, cellY);
                if (cell == null || cell.getTile() == null) {
                    continue;
                }

                Polygon tileLocalPoly = BoundsUtils.getNamedLocalPolygon(cell.getTile(), tileWidth, tileHeight,"cb");
                Polygon tileWorldPoly = BoundsUtils.getWorldPolygon(cellX * tileWidth, cellY * tileHeight, tileLocalPoly);

                if (Intersector.overlapConvexPolygons(bounds, tileWorldPoly)) {
                    return new TileHit(cellX, cellY);
                }
            }
        }

        return null;
    }

    private TileHit findTerrainHitUnbreakable(Polygon bounds) {
        Rectangle bbox = bounds.getBoundingRectangle();

        if (
            bbox.x < 0f || bbox.y < 0f
                || bbox.x + bbox.width > mapPixelWidth
                || bbox.y + bbox.height > mapPixelHeight
        ) {
            return new TileHit(-1, -1);
        }


        int minCellX = Math.max(0, (int) Math.floor(bbox.x / tileWidth));
        int maxCellX = Math.min(unbreakableLayer.getWidth() - 1, (int) Math.floor((bbox.x + bbox.width - 0.001f) / tileWidth));
        int minCellY = Math.max(0, (int) Math.floor(bbox.y / tileHeight));
        int maxCellY = Math.min(unbreakableLayer.getHeight() - 1, (int) Math.floor((bbox.y + bbox.height - 0.001f) / tileHeight));

        for (int cellY = minCellY; cellY <= maxCellY; cellY++) {
            for (int cellX = minCellX; cellX <= maxCellX; cellX++) {
                TiledMapTileLayer.Cell cell = unbreakableLayer.getCell(cellX, cellY);
                if (cell == null || cell.getTile() == null) {
                    continue;
                }

                Polygon tileLocalPoly = BoundsUtils.getNamedLocalPolygon(cell.getTile(), tileWidth, tileHeight,"cb");
                Polygon tileWorldPoly = BoundsUtils.getWorldPolygon(cellX * tileWidth, cellY * tileHeight, tileLocalPoly);
                if (tileWorldPoly != null && Intersector.overlapConvexPolygons(bounds, tileWorldPoly)) {
                    return new TileHit(cellX, cellY);
                }
            }
        }

        return null;
    }
}
