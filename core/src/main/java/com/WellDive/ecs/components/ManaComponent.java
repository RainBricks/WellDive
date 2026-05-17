package com.WellDive.ecs.components;

import com.badlogic.ashley.core.Component;

/**
 * Component for entities with mana or energy resources.
 */
public class ManaComponent implements Component {
    public int mp;
    public int maxMp;
}
