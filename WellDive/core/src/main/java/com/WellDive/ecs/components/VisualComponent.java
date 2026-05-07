package com.WellDive.ecs.components;

import com.badlogic.ashley.core.Component;
import com.badlogic.gdx.maps.tiled.objects.TiledMapTileMapObject;

public class VisualComponent implements Component {
    public TiledMapTileMapObject standRightTemplate;
    public TiledMapTileMapObject standLeftTemplate;
    public TiledMapTileMapObject walkLeftTemplate;
    public TiledMapTileMapObject walkRightTemplate;
    public TiledMapTileMapObject airTemplate;
    public TiledMapTileMapObject attackTemplate;
}
