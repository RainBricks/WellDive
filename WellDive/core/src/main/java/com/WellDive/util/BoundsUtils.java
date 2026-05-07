package com.WellDive.util;

import com.badlogic.gdx.maps.MapObject;
import com.badlogic.gdx.maps.objects.EllipseMapObject;
import com.badlogic.gdx.maps.objects.RectangleMapObject;
import com.badlogic.gdx.maps.tiled.TiledMapTile;
import com.badlogic.gdx.maps.tiled.objects.TiledMapTileMapObject;
import com.badlogic.gdx.maps.tiled.tiles.AnimatedTiledMapTile;
import com.badlogic.gdx.maps.tiled.tiles.StaticTiledMapTile;
import com.badlogic.gdx.math.Ellipse;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.Array;

public final class BoundsUtils {
    private BoundsUtils() {
    }

    public static Rectangle getCombinedLocalBounds(TiledMapTile tile, float objectWidth, float objectHeight) {
        Array<Rectangle> localBounds = new Array<>();
        collectLocalBounds(tile, objectWidth, objectHeight, null, localBounds);

        if (localBounds.size == 0) {
            return new Rectangle(0f, 0f, objectWidth, objectHeight);
        }

        return combine(localBounds);
    }

    public static Rectangle getNamedLocalBounds(
        TiledMapTile tile,
        float objectWidth,
        float objectHeight,
        String objectName
    ) {
        Array<Rectangle> localBounds = new Array<>();
        collectLocalBounds(tile, objectWidth, objectHeight, objectName, localBounds);

        if (localBounds.size == 0) {
            return null;
        }

        return combine(localBounds);
    }

    /**
     * Calculates the world-space bounds of an object.
     * Note: Directional flipping is assumed to be handled at the data/template level
     * (e.g., ObjectLoader providing pre-flipped tiles and local bounds).
     */
    public static Rectangle getWorldBounds(
        float objectX,
        float objectY,
        Rectangle localBounds
    ) {
        // Since templates for different states (left/right) already have their
        // respective localBounds calculated, we don't need additional mirroring here.
        return new Rectangle(
            objectX + localBounds.x,
            objectY + localBounds.y,
            localBounds.width,
            localBounds.height
        );
    }

    public static Rectangle union(Rectangle first, Rectangle second) {
        float minX = Math.min(first.x, second.x);
        float minY = Math.min(first.y, second.y);
        float maxX = Math.max(first.x + first.width, second.x + second.width);
        float maxY = Math.max(first.y + first.height, second.y + second.height);

        return new Rectangle(minX, minY, maxX - minX, maxY - minY);
    }

    public static Rectangle copy(Rectangle rectangle) {
        return new Rectangle(rectangle.x, rectangle.y, rectangle.width, rectangle.height);
    }

    public static Rectangle combine(Array<Rectangle> bounds) {
        if (bounds.size == 0) {
            return new Rectangle();
        }

        Rectangle combined = copy(bounds.first());
        for (int i = 1; i < bounds.size; i++) {
            combined = union(combined, bounds.get(i));
        }

        return combined;
    }

    public static float getObjectWidth(TiledMapTileMapObject object) {
        return getFloatProperty(object, "width", object.getTile().getTextureRegion().getRegionWidth());
    }

    public static float getObjectHeight(TiledMapTileMapObject object) {
        return getFloatProperty(object, "height", object.getTile().getTextureRegion().getRegionHeight());
    }

    public static int getIntProperty(MapObject object, String propertyName, int fallback) {
        Object value = object.getProperties().get(propertyName);
        return value instanceof Number ? ((Number) value).intValue() : fallback;
    }

    private static float getFloatProperty(MapObject object, String key, float fallback) {
        Object value = object.getProperties().get(key);
        return value instanceof Number ? ((Number) value).floatValue() : fallback;
    }

    private static void collectLocalBounds(
        TiledMapTile tile,
        float objectWidth,
        float objectHeight,
        String objectName,
        Array<Rectangle> out
    ) {
        if (tile instanceof AnimatedTiledMapTile) {
            StaticTiledMapTile[] frameTiles = ((AnimatedTiledMapTile) tile).getFrameTiles();
            for (StaticTiledMapTile frameTile : frameTiles) {
                collectLocalBounds(frameTile, objectWidth, objectHeight, objectName, out);
            }
            return;
        }

        if (tile == null || tile.getTextureRegion() == null) {
            return;
        }

        float regionWidth = tile.getTextureRegion().getRegionWidth();
        float regionHeight = tile.getTextureRegion().getRegionHeight();
        float scaleX = regionWidth == 0f ? 1f : objectWidth / regionWidth;
        float scaleY = regionHeight == 0f ? 1f : objectHeight / regionHeight;

        for (MapObject collisionObject : tile.getObjects()) {
            if (objectName != null && !objectName.equalsIgnoreCase(collisionObject.getName())) {
                continue;
            }

            Rectangle scaledBounds = toScaledLocalBounds(collisionObject, scaleX, scaleY);
            if (scaledBounds != null) {
                out.add(scaledBounds);
            }
        }
    }

    private static Rectangle toScaledLocalBounds(MapObject collisionObject, float scaleX, float scaleY) {
        if (collisionObject instanceof RectangleMapObject) {
            Rectangle rectangle = ((RectangleMapObject) collisionObject).getRectangle();
            return new Rectangle(
                rectangle.x * scaleX,
                rectangle.y * scaleY,
                rectangle.width * scaleX,
                rectangle.height * scaleY
            );
        }

        if (collisionObject instanceof EllipseMapObject) {
            Ellipse ellipse = ((EllipseMapObject) collisionObject).getEllipse();
            return new Rectangle(
                ellipse.x * scaleX,
                ellipse.y * scaleY,
                ellipse.width * scaleX,
                ellipse.height * scaleY
            );
        }

        return null;
    }
}
