package com.WellDive.ecs.components;

import com.badlogic.ashley.core.Component;
import com.badlogic.gdx.math.Rectangle;

public class CollisionComponent implements Component {
    public float width;
    public float height;
    public Rectangle localBounds;
}
