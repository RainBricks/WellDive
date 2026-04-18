package com.WellDive.systems;

import static com.WellDive.game.GameConfig.*;

import com.WellDive.game.map.MapMetrics;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.maps.MapLayer;
import com.badlogic.gdx.maps.MapProperties;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TiledMapTileLayer;
import com.badlogic.gdx.maps.tiled.TmjMapLoader;
import com.badlogic.gdx.maps.tiled.renderers.OrthogonalTiledMapRenderer;
import com.badlogic.gdx.maps.tiled.tiles.AnimatedTiledMapTile;

public class MapSystem {
    private final TiledMap map;
    private final OrthogonalTiledMapRenderer mapRenderer;
    private final MapMetrics mapMetrics;

    private final TiledMapTileLayer breakableLayer;
    private final TiledMapTileLayer unbreakableLayer;
    private final MapLayer objectsLayer;
    private final MapLayer enemiesLayer;
    private final MapLayer playerLayer;

    public MapSystem() {
        map = new TmjMapLoader().load(MAP_PATH);
        mapRenderer = new OrthogonalTiledMapRenderer(map);

        mapMetrics = readMapMetrics();

        breakableLayer = requireTileLayer(BREAKABLE_LAYER_NAME);
        unbreakableLayer = requireTileLayer(UNBREAKABLE_LAYER_NAME);
        objectsLayer = requireLayer(OBJECTS_LAYER_NAME);
        enemiesLayer = requireLayer(ENEMIES_LAYER_NAME);
        playerLayer = findPlayerLayer();
    }

    public void render(OrthographicCamera worldCamera) {
        AnimatedTiledMapTile.updateAnimationBaseTime();
        mapRenderer.setView(worldCamera);
        mapRenderer.render();
    }

    public void hideObjectLayers() {
        objectsLayer.setVisible(false);
        enemiesLayer.setVisible(false);
        playerLayer.setVisible(false);
    }

    public void dispose() {
        mapRenderer.dispose();
        map.dispose();
    }

    public MapMetrics getMapMetrics() {
        return mapMetrics;
    }

    public TiledMapTileLayer getBreakableLayer() {
        return breakableLayer;
    }

    public TiledMapTileLayer getUnbreakableLayer() {
        return unbreakableLayer;
    }

    public MapLayer getObjectsLayer() {
        return objectsLayer;
    }

    public MapLayer getEnemiesLayer() {
        return enemiesLayer;
    }

    public MapLayer getPlayerLayer() {
        return playerLayer;
    }

    public TiledMap getMap() {
        return map;
    }

    private MapMetrics readMapMetrics() {
        MapProperties mapProperties = map.getProperties();

        float resolvedTileWidth = getFloat(mapProperties, "tilewidth", 48f);
        float resolvedTileHeight = getFloat(mapProperties, "tileheight", 48f);
        float resolvedMapPixelWidth = getFloat(mapProperties, "width", 0f) * resolvedTileWidth;
        float resolvedMapPixelHeight = getFloat(mapProperties, "height", 0f) * resolvedTileHeight;

        return new MapMetrics(
            resolvedTileWidth,
            resolvedTileHeight,
            resolvedMapPixelWidth,
            resolvedMapPixelHeight,
            resolvedTileHeight * JUMP_HEIGHT_TILES,
            resolvedTileHeight * GRAVITY_ACCELERATION_TILES,
            resolvedTileHeight * JUMP_LAUNCH_SPEED_TILES,
            resolvedTileHeight * JUMP_THRUST_ACCELERATION_TILES,
            resolvedTileHeight * MAX_FALL_SPEED_TILES,
            resolvedTileHeight * BULLET_SPEED_TILES,
            resolvedTileHeight * BULLET_MAX_DISTANCE_TILES,
            resolvedTileWidth * ANT_MOVE_SPEED_TILES
        );
    }

    private TiledMapTileLayer requireTileLayer(String layerName) {
        MapLayer layer = requireLayer(layerName);
        if (!(layer instanceof TiledMapTileLayer)) {
            throw new IllegalStateException("Layer is not a tile layer: " + layerName);
        }
        return (TiledMapTileLayer) layer;
    }

    private MapLayer requireLayer(String layerName) {
        MapLayer layer = map.getLayers().get(layerName);
        if (layer == null) {
            throw new IllegalStateException("Missing layer: " + layerName);
        }
        return layer;
    }

    private MapLayer findPlayerLayer() {
        MapLayer layer = map.getLayers().get(PLAYER_LAYER_NAME);
        if (layer != null) {
            return layer;
        }

        layer = map.getLayers().get(FALLBACK_PLAYER_LAYER_NAME);
        if (layer != null) {
            return layer;
        }

        throw new IllegalStateException("Missing player layer: " + PLAYER_LAYER_NAME);
    }

    private float getFloat(MapProperties properties, String key, float fallback) {
        Object value = properties.get(key);
        return value instanceof Number ? ((Number) value).floatValue() : fallback;
    }
}
