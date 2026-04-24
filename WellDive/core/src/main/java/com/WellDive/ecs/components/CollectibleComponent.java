package com.WellDive.ecs.components;

import com.badlogic.ashley.core.Component;

/**
 * Component for collectible items like gems or coins.
 */
public class CollectibleComponent implements Component {
    public int value;
    public boolean collected = false;
}
