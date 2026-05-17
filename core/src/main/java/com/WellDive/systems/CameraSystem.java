package com.WellDive.systems;

import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;

public class CameraSystem {
    private final float mapPixelWidth;
    private final float mapPixelHeight;

    public CameraSystem(float mapPixelWidth, float mapPixelHeight) {
        this.mapPixelWidth = mapPixelWidth;
        this.mapPixelHeight = mapPixelHeight;
    }

    public void update(OrthographicCamera camera, Rectangle focusBounds, float zoom) {
        camera.zoom = zoom;

        float targetX = focusBounds.x + focusBounds.width * 0.5f;
        float targetY = focusBounds.y + focusBounds.height * 0.5f;

        float halfWidth = camera.viewportWidth * camera.zoom * 0.5f;
        float halfHeight = camera.viewportHeight * camera.zoom * 0.5f;

        float clampedX = clampToWorld(targetX, halfWidth, mapPixelWidth - halfWidth);
        float clampedY = clampToWorld(targetY, halfHeight, mapPixelHeight - halfHeight);

        camera.position.set(clampedX, clampedY, 0f);
        camera.update();
    }

    private float clampToWorld(float value, float min, float max) {
        if (max < min) {
            return (min + max) * 0.5f;
        }
        return MathUtils.clamp(value, min, max);
    }
}
