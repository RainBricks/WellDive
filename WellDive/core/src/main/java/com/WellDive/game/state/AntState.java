package com.WellDive.game.state;

import com.badlogic.gdx.maps.tiled.TiledMapTile;
import com.badlogic.gdx.math.Rectangle;

public final class AntState {
    public TiledMapTile tile;
    public Rectangle bodyLocalBounds;
    public Rectangle topLocalBounds;
    public Rectangle hitLocalBounds;
    public float x;
    public float y;
    public float width;
    public float height;
    public boolean facingLeft;
    public boolean alive = true;

}
