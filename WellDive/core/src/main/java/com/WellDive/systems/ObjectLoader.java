package com.WellDive.systems;

import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.maps.MapLayer;
import com.badlogic.gdx.maps.MapObject;
import com.badlogic.gdx.maps.tiled.objects.TiledMapTileMapObject;
import com.badlogic.gdx.maps.tiled.tiles.StaticTiledMapTile;
import com.badlogic.gdx.utils.Array;

public class ObjectLoader {

    public TiledMapTileMapObject getMapObject(MapLayer layer, String name) {
        for (MapObject mapObject : layer.getObjects()) {
            if (mapObject instanceof TiledMapTileMapObject && name.equals(mapObject.getName())) {
                return (TiledMapTileMapObject) mapObject;
            }
        }
        throw new IllegalStateException("Missing map object: " + name);
    }

    public Array<TiledMapTileMapObject> getObjects(MapLayer layer, String targetName, String targetType) {
        Array<TiledMapTileMapObject> results = new Array<>();
        for (MapObject mapObject : layer.getObjects()) {
            if (!(mapObject instanceof TiledMapTileMapObject object)) continue;
            if (!object.isVisible() || object.getTile() == null) continue;

            String name = object.getName();
            String type = object.getProperties().get("type", String.class);

            if (targetName.equals(name) || targetType.equals(type)) {
                results.add(object);
            }
        }
        return results;
    }

    public float getObjectWidth(TiledMapTileMapObject object) {
        return getFloatProperty(object, "width", object.getTile().getTextureRegion().getRegionWidth());
    }

    public float getObjectHeight(TiledMapTileMapObject object) {
        return getFloatProperty(object, "height", object.getTile().getTextureRegion().getRegionHeight());
    }

    public int getIntProperty(MapObject object, String propertyName, int fallback) {
        Object value = object.getProperties().get(propertyName);
        return value instanceof Number ? ((Number) value).intValue() : fallback;
    }

    public float getFloatProperty(MapObject object, String key, float fallback) {
        Object value = object.getProperties().get(key);
        return value instanceof Number ? ((Number) value).floatValue() : fallback;
    }

    public TiledMapTileMapObject createFlippedTemplate(TiledMapTileMapObject original) {
        if (original == null) return null;
        TextureRegion originalRegion = original.getTile().getTextureRegion();
        TextureRegion flippedRegion = new TextureRegion(originalRegion);
        flippedRegion.flip(true, false);

        StaticTiledMapTile flippedTile = new StaticTiledMapTile(flippedRegion);
        flippedTile.setId(original.getTile().getId());
        flippedTile.getProperties().putAll(original.getTile().getProperties());

        TiledMapTileMapObject flippedObject = new TiledMapTileMapObject(flippedTile, true, false);
        flippedObject.setName(original.getName() + "_Left");
        flippedObject.setX(original.getX());
        flippedObject.setY(original.getY());
        flippedObject.getProperties().putAll(original.getProperties());
        return flippedObject;
    }
}
