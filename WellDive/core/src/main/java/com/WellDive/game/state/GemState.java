package com.WellDive.game.state;

import com.badlogic.gdx.maps.tiled.TiledMapTile;
import com.badlogic.gdx.math.Rectangle;

public final class GemState {

    public TiledMapTile tile;
    public Rectangle localBounds;
    public float x;
    public float y;
    public float width;
    public float height;
    public int value;
    public boolean flipHorizontally;
    public boolean flipVertically;
    public boolean collected;

}
