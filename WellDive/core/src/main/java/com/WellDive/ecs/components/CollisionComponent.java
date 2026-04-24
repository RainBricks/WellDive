package com.WellDive.ecs.components;

import com.badlogic.ashley.core.Component;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.ObjectMap;

public class CollisionComponent implements Component {
    public float width;
    public float height;
    public Rectangle localBounds;
    public final ObjectMap<String, Rectangle> namedBounds = new ObjectMap<>();
}
