package com.WellDive.ecs.components;

import com.badlogic.ashley.core.Component;
import com.badlogic.gdx.math.Rectangle;

/**
 * Component for collectible items like gems or coins.
 */
public class CollectibleComponent implements Component {
    public int value;
    public boolean collected = false;
    public Rectangle localBounds;
}
