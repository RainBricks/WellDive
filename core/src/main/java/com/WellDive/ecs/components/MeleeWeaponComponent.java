package com.WellDive.ecs.components;

import com.badlogic.ashley.core.Component;
import com.badlogic.gdx.maps.tiled.objects.TiledMapTileMapObject;

public class MeleeWeaponComponent implements Component {
    public TiledMapTileMapObject swordKeeTemplate;
    public float swordKeeSpeedX;
    public float swordKeeSpeedY;
    public float swordKeeMaxDist;
}
