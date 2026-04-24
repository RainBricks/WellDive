package com.WellDive.ecs.components;

import com.badlogic.ashley.core.Component;

/**
 * Component for bullet-specific data.
 */
public class BulletComponent implements Component {
    public float distanceTravelled = 0f;
    public float maxDistance;
    public boolean fromPlayer = true;

    // Tracking for precise path collision
    public float lastX = -1;
    public float lastY = -1;
    public boolean firstFrame = true;
}
