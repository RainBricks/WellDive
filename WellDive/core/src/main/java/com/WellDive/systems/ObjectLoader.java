package com.WellDive.systems;

import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.maps.MapLayer;
import com.badlogic.gdx.maps.MapObject;
import com.badlogic.gdx.maps.tiled.TiledMapTile;
import com.badlogic.gdx.maps.tiled.objects.TiledMapTileMapObject;
import com.badlogic.gdx.maps.tiled.tiles.AnimatedTiledMapTile;
import com.badlogic.gdx.maps.tiled.tiles.StaticTiledMapTile;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.IntArray;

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

        TiledMapTile flippedTile = createFlippedTile(original.getTile());

        TiledMapTileMapObject flippedObject = new TiledMapTileMapObject(flippedTile, true, false);
        flippedObject.setName(original.getName() + "_Left");
        flippedObject.setX(original.getX());
        flippedObject.setY(original.getY());
        flippedObject.getProperties().putAll(original.getProperties());
        return flippedObject;
    }

    private TiledMapTile createFlippedTile(TiledMapTile originalTile) {
        if (originalTile instanceof AnimatedTiledMapTile animatedTile) {
            StaticTiledMapTile[] originalFrames = animatedTile.getFrameTiles();
            Array<StaticTiledMapTile> flippedFrames = new Array<>(originalFrames.length);

            // Keep animated templates animated by flipping every frame, not just the current frame.
            for (StaticTiledMapTile frameTile : originalFrames) {
                flippedFrames.add(createFlippedStaticTile(frameTile));
            }

            AnimatedTiledMapTile flippedAnimatedTile = new AnimatedTiledMapTile(
                new IntArray(animatedTile.getAnimationIntervals()),
                flippedFrames
            );
            copyTileMetadata(originalTile, flippedAnimatedTile);
            return flippedAnimatedTile;
        }

        return createFlippedStaticTile(originalTile);
    }

    private StaticTiledMapTile createFlippedStaticTile(TiledMapTile originalTile) {
        TextureRegion flippedRegion = new TextureRegion(originalTile.getTextureRegion());
        flippedRegion.flip(true, false);

        StaticTiledMapTile flippedTile = new StaticTiledMapTile(flippedRegion);
        copyTileMetadata(originalTile, flippedTile);
        return flippedTile;
    }

    private void copyTileMetadata(TiledMapTile source, TiledMapTile target) {
        target.setId(source.getId());
        target.setBlendMode(source.getBlendMode());
        if (!(target instanceof AnimatedTiledMapTile)) {
            target.setOffsetX(source.getOffsetX());
            target.setOffsetY(source.getOffsetY());
        }
        target.getProperties().putAll(source.getProperties());
    }
}
