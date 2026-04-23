package com.WellDive.game.template;

import com.badlogic.gdx.maps.tiled.TiledMapTile;
import com.badlogic.gdx.math.Rectangle;

public final class BulletTemplates {
    public final TiledMapTile tile;
    public final float width;
    public final float height;
    public final Rectangle localBounds;

    public BulletTemplates(TiledMapTile tile, float width, float height, Rectangle localBounds) {
        this.tile = tile;
        this.width = width;
        this.height = height;
        this.localBounds = localBounds;
    }
}
