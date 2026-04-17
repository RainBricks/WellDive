package com.WellDive.game.template;

import com.badlogic.gdx.maps.tiled.objects.TiledMapTileMapObject;

public final class PlayerTemplates {

    public final TiledMapTileMapObject standRightTemplate;
    public final TiledMapTileMapObject standLeftTemplate;
    public final TiledMapTileMapObject walkLeftTemplate;
    public final TiledMapTileMapObject walkRightTemplate;
    public final TiledMapTileMapObject airTemplate;

    public PlayerTemplates(
        TiledMapTileMapObject standRightTemplate,
        TiledMapTileMapObject standLeftTemplate,
        TiledMapTileMapObject walkLeftTemplate,
        TiledMapTileMapObject walkRightTemplate,
        TiledMapTileMapObject airTemplate
    ) {
        this.standRightTemplate = standRightTemplate;
        this.standLeftTemplate = standLeftTemplate;
        this.walkLeftTemplate = walkLeftTemplate;
        this.walkRightTemplate = walkRightTemplate;
        this.airTemplate = airTemplate;
    }

}
