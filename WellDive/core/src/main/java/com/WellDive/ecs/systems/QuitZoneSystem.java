package com.WellDive.ecs.systems;

import com.WellDive.ecs.components.CollisionComponent;
import com.WellDive.ecs.components.TransformComponent;
import com.WellDive.util.BoundsUtils;
import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.EntitySystem;
import com.badlogic.gdx.maps.MapProperties;
import com.badlogic.gdx.maps.tiled.TiledMapTile;
import com.badlogic.gdx.maps.tiled.TiledMapTileLayer;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.Array;

/** Completes the level when the player's feet touch any terrain tile marked as quitZone. */
public class QuitZoneSystem extends EntitySystem {
    private static final String QUIT_ZONE_NAME = "quitZone";
    private static final float FOOT_SENSOR_DEPTH = 3f;
    private static final float FOOT_SENSOR_INSET = 2f;

    private final Entity playerEntity;
    private final Runnable finishLevelAction;
    private final Array<TiledMapTileLayer> terrainLayers = new Array<>();

    public QuitZoneSystem(
        Entity playerEntity,
        Runnable finishLevelAction,
        TiledMapTileLayer... terrainLayers
    ) {
        this.playerEntity = playerEntity;
        this.finishLevelAction = finishLevelAction;
        collectLayers(this.terrainLayers, terrainLayers);
    }

    public static boolean hasQuitZones(TiledMapTileLayer... terrainLayers) {
        Array<TiledMapTileLayer> layers = new Array<>();
        collectLayers(layers, terrainLayers);
        for (TiledMapTileLayer layer : layers) {
            if (hasQuitZoneTile(layer)) return true;
        }
        return false;
    }

    @Override
    public void update(float deltaTime) {
        if (terrainLayers.size == 0) {
            return;
        }

        Rectangle footSensor = getPlayerFootSensor();
        if (footSensor == null) {
            return;
        }

        for (TiledMapTileLayer layer : terrainLayers) {
            if (overlapsQuitZoneTile(footSensor, layer)) {
                finishLevelAction.run();
                return;
            }
        }
    }

    private Rectangle getPlayerFootSensor() {
        TransformComponent transform = playerEntity.getComponent(TransformComponent.class);
        CollisionComponent collision = playerEntity.getComponent(CollisionComponent.class);
        if (transform == null || collision == null || collision.localPolygon == null) {
            return null;
        }

        Rectangle playerBounds = BoundsUtils
            .getWorldPolygon(transform.x, transform.y, collision.localPolygon)
            .getBoundingRectangle();
        float inset = Math.min(FOOT_SENSOR_INSET, playerBounds.width * 0.25f);
        return new Rectangle(
            playerBounds.x + inset,
            playerBounds.y - FOOT_SENSOR_DEPTH,
            Math.max(1f, playerBounds.width - inset * 2f),
            FOOT_SENSOR_DEPTH * 2f
        );
    }

    private static boolean overlapsQuitZoneTile(Rectangle sensor, TiledMapTileLayer layer) {
        float tileWidth = layer.getTileWidth();
        float tileHeight = layer.getTileHeight();
        int minCellX = Math.max(0, (int) Math.floor(sensor.x / tileWidth));
        int maxCellX = Math.min(layer.getWidth() - 1, (int) Math.floor((sensor.x + sensor.width - 0.001f) / tileWidth));
        int minCellY = Math.max(0, (int) Math.floor(sensor.y / tileHeight));
        int maxCellY = Math.min(layer.getHeight() - 1, (int) Math.floor((sensor.y + sensor.height - 0.001f) / tileHeight));

        for (int cellY = minCellY; cellY <= maxCellY; cellY++) {
            for (int cellX = minCellX; cellX <= maxCellX; cellX++) {
                TiledMapTileLayer.Cell cell = layer.getCell(cellX, cellY);
                if (cell == null || !isQuitZoneTile(cell.getTile())) {
                    continue;
                }

                Rectangle tileBounds = new Rectangle(
                    cellX * tileWidth,
                    cellY * tileHeight,
                    tileWidth,
                    tileHeight
                );
                if (sensor.overlaps(tileBounds)) {
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean hasQuitZoneTile(TiledMapTileLayer layer) {
        for (int cellY = 0; cellY < layer.getHeight(); cellY++) {
            for (int cellX = 0; cellX < layer.getWidth(); cellX++) {
                TiledMapTileLayer.Cell cell = layer.getCell(cellX, cellY);
                if (cell != null && isQuitZoneTile(cell.getTile())) {
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean isQuitZoneTile(TiledMapTile tile) {
        if (tile == null) {
            return false;
        }

        MapProperties properties = tile.getProperties();
        return isQuitZoneMarker(properties.get("class", String.class))
            || isQuitZoneMarker(properties.get("type", String.class))
            || isQuitZoneMarker(properties.get("tag", String.class))
            || isQuitZoneMarker(properties.get("name", String.class))
            || isQuitZoneFlag(properties.get(QUIT_ZONE_NAME));
    }

    private static void collectLayers(Array<TiledMapTileLayer> out, TiledMapTileLayer... terrainLayers) {
        if (terrainLayers == null) {
            return;
        }

        for (TiledMapTileLayer layer : terrainLayers) {
            if (layer != null) {
                out.add(layer);
            }
        }
    }

    private static boolean isQuitZoneMarker(String value) {
        return value != null && QUIT_ZONE_NAME.equalsIgnoreCase(value);
    }

    private static boolean isQuitZoneFlag(Object value) {
        return value instanceof Boolean && (Boolean) value
            || value instanceof String && Boolean.parseBoolean((String) value);
    }
}
