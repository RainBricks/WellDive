package com.WellDive.ui;

import static com.WellDive.util.Constants.*;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.maps.tiled.TiledMapTileLayer;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.Array;

public class MinimapRenderer {
    private final ShapeRenderer shapeRenderer = new ShapeRenderer();

    public void draw(
        OrthographicCamera uiCamera,
        OrthographicCamera worldCamera,
        float mapPixelWidth,
        float mapPixelHeight,
        TiledMapTileLayer unbreakableLayer,
        TiledMapTileLayer breakableLayer,
        Rectangle playerBounds,
        Array<Rectangle> gemBounds,
        Array<Rectangle> antBounds
    ) {
        if (mapPixelWidth <= 0f || mapPixelHeight <= 0f) {
            return;
        }

        Rectangle minimapBounds = calculateMinimapBounds(
            uiCamera.viewportWidth,
            uiCamera.viewportHeight,
            mapPixelWidth,
            mapPixelHeight
        );
        Rectangle contentBounds = getMinimapContentBounds(minimapBounds, mapPixelWidth, mapPixelHeight);

        shapeRenderer.setProjectionMatrix(uiCamera.combined);

        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(MINIMAP_BACKGROUND_COLOR);
        shapeRenderer.rect(minimapBounds.x, minimapBounds.y, minimapBounds.width, minimapBounds.height);

        drawMinimapLayer(unbreakableLayer, contentBounds, MINIMAP_UNBREAKABLE_COLOR);
        drawMinimapLayer(breakableLayer, contentBounds, MINIMAP_BREAKABLE_COLOR);
        drawMinimapMarkers(contentBounds, mapPixelWidth, mapPixelHeight, playerBounds, gemBounds, antBounds);
        shapeRenderer.end();

        shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
        shapeRenderer.setColor(MINIMAP_BORDER_COLOR);
        shapeRenderer.rect(minimapBounds.x, minimapBounds.y, minimapBounds.width, minimapBounds.height);
        drawMinimapViewport(contentBounds, mapPixelWidth, mapPixelHeight, worldCamera);
        shapeRenderer.end();
    }

    private Rectangle calculateMinimapBounds(
        float uiViewportWidth,
        float uiViewportHeight,
        float mapPixelWidth,
        float mapPixelHeight
    ) {
        float mapAspect = mapPixelWidth / mapPixelHeight;
        float width = Math.min(MINIMAP_MAX_WIDTH, uiViewportWidth * 0.23f);
        float height = width / mapAspect;

        if (height > MINIMAP_MAX_HEIGHT) {
            height = MINIMAP_MAX_HEIGHT;
            width = height * mapAspect;
        }

        float x = uiViewportWidth - width - MINIMAP_RIGHT_MARGIN;
        float y = uiViewportHeight - height - MINIMAP_TOP_MARGIN;
        return new Rectangle(x, y, width, height);
    }

    private Rectangle getMinimapContentBounds(Rectangle minimapBounds, float mapPixelWidth, float mapPixelHeight) {
        float usableWidth = minimapBounds.width - MINIMAP_PADDING * 2f;
        float usableHeight = minimapBounds.height - MINIMAP_PADDING * 2f;
        float scale = Math.min(usableWidth / mapPixelWidth, usableHeight / mapPixelHeight);

        float contentWidth = mapPixelWidth * scale;
        float contentHeight = mapPixelHeight * scale;
        float contentX = minimapBounds.x + (minimapBounds.width - contentWidth) * 0.5f;
        float contentY = minimapBounds.y + (minimapBounds.height - contentHeight) * 0.5f;

        return new Rectangle(contentX, contentY, contentWidth, contentHeight);
    }

    private void drawMinimapLayer(TiledMapTileLayer layer, Rectangle contentBounds, Color color) {
        shapeRenderer.setColor(color);

        float cellWidth = contentBounds.width / layer.getWidth();
        float cellHeight = contentBounds.height / layer.getHeight();

        for (int cellY = 0; cellY < layer.getHeight(); cellY++) {
            for (int cellX = 0; cellX < layer.getWidth(); cellX++) {
                TiledMapTileLayer.Cell cell = layer.getCell(cellX, cellY);
                if (cell == null || cell.getTile() == null) {
                    continue;
                }

                shapeRenderer.rect(
                    contentBounds.x + cellX * cellWidth,
                    contentBounds.y + cellY * cellHeight,
                    cellWidth,
                    cellHeight
                );
            }
        }
    }

    private void drawMinimapMarkers(
        Rectangle contentBounds,
        float mapPixelWidth,
        float mapPixelHeight,
        Rectangle playerBounds,
        Array<Rectangle> gemBounds,
        Array<Rectangle> antBounds
    ) {
        drawMinimapGemMarkers(contentBounds, mapPixelWidth, mapPixelHeight, gemBounds);
        drawMinimapAntMarkers(contentBounds, mapPixelWidth, mapPixelHeight, antBounds);
        drawMinimapPlayerMarker(contentBounds, mapPixelWidth, mapPixelHeight, playerBounds);
    }

    private void drawMinimapGemMarkers(
        Rectangle contentBounds,
        float mapPixelWidth,
        float mapPixelHeight,
        Array<Rectangle> gemBounds
    ) {
        shapeRenderer.setColor(MINIMAP_GEM_COLOR);
        for (Rectangle gemBound : gemBounds) {
            drawMinimapCircle(
                contentBounds,
                mapPixelWidth,
                mapPixelHeight,
                getBoundsCenterX(gemBound),
                getBoundsCenterY(gemBound),
                MINIMAP_MIN_MARKER_RADIUS
            );
        }
    }

    private void drawMinimapAntMarkers(
        Rectangle contentBounds,
        float mapPixelWidth,
        float mapPixelHeight,
        Array<Rectangle> antBounds
    ) {
        shapeRenderer.setColor(MINIMAP_ANT_COLOR);
        for (Rectangle antBound : antBounds) {
            drawMinimapCircle(
                contentBounds,
                mapPixelWidth,
                mapPixelHeight,
                getBoundsCenterX(antBound),
                getBoundsCenterY(antBound),
                MINIMAP_MIN_MARKER_RADIUS
            );
        }
    }

    private void drawMinimapPlayerMarker(
        Rectangle contentBounds,
        float mapPixelWidth,
        float mapPixelHeight,
        Rectangle playerBounds
    ) {
        shapeRenderer.setColor(MINIMAP_PLAYER_COLOR);
        drawMinimapCircle(
            contentBounds,
            mapPixelWidth,
            mapPixelHeight,
            getBoundsCenterX(playerBounds),
            getBoundsCenterY(playerBounds),
            MINIMAP_PLAYER_MARKER_RADIUS
        );
    }

    private void drawMinimapViewport(
        Rectangle contentBounds,
        float mapPixelWidth,
        float mapPixelHeight,
        OrthographicCamera worldCamera
    ) {
        float viewWidth = worldCamera.viewportWidth * worldCamera.zoom;
        float viewHeight = worldCamera.viewportHeight * worldCamera.zoom;
        float viewX = worldCamera.position.x - viewWidth * 0.5f;
        float viewY = worldCamera.position.y - viewHeight * 0.5f;

        Rectangle viewportRect = worldToMinimapRect(
            contentBounds,
            mapPixelWidth,
            mapPixelHeight,
            viewX,
            viewY,
            viewWidth,
            viewHeight
        );

        shapeRenderer.setColor(MINIMAP_VIEWPORT_COLOR);
        shapeRenderer.rect(viewportRect.x, viewportRect.y, viewportRect.width, viewportRect.height);
    }

    private Rectangle worldToMinimapRect(
        Rectangle contentBounds,
        float mapPixelWidth,
        float mapPixelHeight,
        float worldX,
        float worldY,
        float worldWidth,
        float worldHeight
    ) {
        float scaleX = contentBounds.width / mapPixelWidth;
        float scaleY = contentBounds.height / mapPixelHeight;

        return new Rectangle(
            contentBounds.x + worldX * scaleX,
            contentBounds.y + worldY * scaleY,
            worldWidth * scaleX,
            worldHeight * scaleY
        );
    }

    private void drawMinimapCircle(
        Rectangle contentBounds,
        float mapPixelWidth,
        float mapPixelHeight,
        float worldX,
        float worldY,
        float radius
    ) {
        float minimapX = contentBounds.x + worldX * (contentBounds.width / mapPixelWidth);
        float minimapY = contentBounds.y + worldY * (contentBounds.height / mapPixelHeight);
        shapeRenderer.circle(minimapX, minimapY, radius, 10);
    }

    private float getBoundsCenterX(Rectangle bounds) {
        return bounds.x + bounds.width * 0.5f;
    }

    private float getBoundsCenterY(Rectangle bounds) {
        return bounds.y + bounds.height * 0.5f;
    }

    public void dispose() {
        shapeRenderer.dispose();
    }
}
