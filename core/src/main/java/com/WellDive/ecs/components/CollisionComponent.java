package com.WellDive.ecs.components;

import com.badlogic.ashley.core.Component;
import com.badlogic.gdx.math.Polygon;

public class CollisionComponent implements Component {
    public float width;
    public float height;
    public Polygon localPolygon;
}
