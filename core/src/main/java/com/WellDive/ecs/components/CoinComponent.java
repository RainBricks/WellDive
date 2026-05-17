package com.WellDive.ecs.components;

import com.badlogic.ashley.core.Component;

/*
 * Component for entities that grant coins when consumed, collected, or destroyed.
 */
public class CoinComponent implements Component {
    public int value;
}
