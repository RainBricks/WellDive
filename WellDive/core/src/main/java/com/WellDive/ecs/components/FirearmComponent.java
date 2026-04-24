package com.WellDive.ecs.components;

import com.badlogic.ashley.core.Component;
import com.badlogic.gdx.maps.tiled.objects.TiledMapTileMapObject;

/**
 * Component for firearm-specific properties (Ranged weapons).
 */
public class FirearmComponent implements Component {
    public TiledMapTileMapObject bulletTemplate;
    public float bulletSpeed;
    public float bulletMaxDist;
}
