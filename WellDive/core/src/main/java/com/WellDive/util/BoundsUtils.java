package com.WellDive.util;

import com.badlogic.gdx.maps.MapObject;
import com.badlogic.gdx.maps.objects.EllipseMapObject;
import com.badlogic.gdx.maps.objects.PolygonMapObject;
import com.badlogic.gdx.maps.objects.RectangleMapObject;
import com.badlogic.gdx.maps.tiled.TiledMapTile;
import com.badlogic.gdx.maps.tiled.objects.TiledMapTileMapObject;
import com.badlogic.gdx.maps.tiled.tiles.AnimatedTiledMapTile;
import com.badlogic.gdx.maps.tiled.tiles.StaticTiledMapTile;
import com.badlogic.gdx.math.Polygon;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.Array;

public final class BoundsUtils {
    private BoundsUtils() {
    }

    /** Polygon boundary */
    public static Polygon getCombinedLocalPolygon(TiledMapTile tile, float objectWidth, float objectHeight) {
        Array<Polygon> localPolygons = new Array<>();

        // Try to get the collision box named "cb" first
        collectLocalPolygons(tile, objectWidth, objectHeight, "cb", localPolygons);

        // If not found
        if (localPolygons.size == 0) {
            collectLocalPolygons(tile, objectWidth, objectHeight, null, localPolygons);
        }

        if (localPolygons.size == 0) {
            // If still not found, return a rectangle with the same size as the object
            return createRectanglePolygon(0, 0, objectWidth, objectHeight);
        }

        return localPolygons.first();
    }

    /** Bounds has names */
    public static Polygon getNamedLocalPolygon(TiledMapTile tile, float objectWidth, float objectHeight, String name) {
        Array<Polygon> localPolygons = new Array<>();
        collectLocalPolygons(tile, objectWidth, objectHeight, name, localPolygons);

        if (localPolygons.size == 0) return null;
        return localPolygons.first();
    }

    /** Local to world */
    public static Polygon getWorldPolygon(float objectX, float objectY, Polygon localPolygon) {
        if (localPolygon == null) return null;
        Polygon worldPolygon = new Polygon(localPolygon.getVertices());
        worldPolygon.setPosition(objectX, objectY);
        return worldPolygon;
    }

    /** Combine two bounds */
    public static Polygon getBoundingBoxPolygon(Polygon p1, Polygon p2) {
        Rectangle r1 = p1.getBoundingRectangle();
        Rectangle r2 = p2.getBoundingRectangle();
        float minX = Math.min(r1.x, r2.x);
        float minY = Math.min(r1.y, r2.y);
        float maxX = Math.max(r1.x + r1.width, r2.x + r2.width);
        float maxY = Math.max(r1.y + r1.height, r2.y + r2.height);
        return createRectanglePolygon(minX, minY, maxX - minX, maxY - minY);
    }

    public static Polygon createRectanglePolygon(float x, float y, float w, float h) {
        return new Polygon(new float[]{
            x, y,
            x + w, y,
            x + w, y + h,
            x, y + h
        });
    }

    /**
        Flip polygon
     */
    public static Polygon flipPolygonHorizontally(Polygon original, float spriteWidth) {
        float[] vertices = original.getVertices();
        float[] flippedVertices = new float[vertices.length];

        int j = 0;
        for (int i = vertices.length - 2; i >= 0; i -= 2) {
            float x = vertices[i];
            float y = vertices[i + 1];

            flippedVertices[j] = spriteWidth - x;
            flippedVertices[j + 1] = y;

            j += 2;
        }

        return new Polygon(flippedVertices);
    }

    public static float getObjectWidth(TiledMapTileMapObject object) {
        return getFloatProperty(object, "width", object.getTile().getTextureRegion().getRegionWidth());
    }

    public static float getObjectHeight(TiledMapTileMapObject object) {
        return getFloatProperty(object, "height", object.getTile().getTextureRegion().getRegionHeight());
    }

    private static float getFloatProperty(MapObject object, String key, float fallback) {
        Object value = object.getProperties().get(key);
        return value instanceof Number ? ((Number) value).floatValue() : fallback;
    }

    public static int getIntProperty(MapObject object, String propertyName, int fallback) {
        Object value = object.getProperties().get(propertyName);
        return value instanceof Number ? ((Number) value).intValue() : fallback;
    }

    private static void collectLocalPolygons(TiledMapTile tile, float objW, float objH, String name, Array<Polygon> out) {
        if (tile instanceof AnimatedTiledMapTile) {
            for (StaticTiledMapTile frame : ((AnimatedTiledMapTile) tile).getFrameTiles()) {
                collectLocalPolygons(frame, objW, objH, name, out);
            }
            return;
        }

        if (tile == null || tile.getTextureRegion() == null) return;

        float regW = tile.getTextureRegion().getRegionWidth();
        float regH = tile.getTextureRegion().getRegionHeight();
        float scaleX = regW == 0f ? 1f : objW / regW;
        float scaleY = regH == 0f ? 1f : objH / regH;

        for (MapObject obj : tile.getObjects()) {
            if (name != null && !name.equalsIgnoreCase(obj.getName())) continue;
            Polygon p = toScaledLocalPolygon(obj, scaleX, scaleY);
            if (p != null) out.add(p);
        }
    }

    private static Polygon toScaledLocalPolygon(MapObject obj, float sx, float sy) {
        if (obj instanceof RectangleMapObject) {
            Rectangle r = ((RectangleMapObject) obj).getRectangle();
            return createRectanglePolygon(r.x * sx, r.y * sy, r.width * sx, r.height * sy);
        }

        if (obj instanceof PolygonMapObject) {
            Polygon p = ((PolygonMapObject) obj).getPolygon();
            float[] originVertices = p.getVertices();
            float[] scaledVertices = new float[originVertices.length];
            for (int i = 0; i < originVertices.length; i += 2) {
                scaledVertices[i] = (p.getX() + originVertices[i]) * sx;
                scaledVertices[i + 1] = (p.getY() + originVertices[i + 1]) * sy;
            }
            return new Polygon(scaledVertices);
        }

        if (obj instanceof EllipseMapObject) {
            com.badlogic.gdx.math.Ellipse e = ((EllipseMapObject) obj).getEllipse();
            return createRectanglePolygon(e.x * sx, e.y * sy, e.width * sx, e.height * sy);
        }
        return null;
    }
}
