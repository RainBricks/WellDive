package com.WellDive.ecs.components;

import com.badlogic.ashley.core.Component;

public class BowserComponent implements Component {
    public float skillCycleTimer = 10f; // Counts down to 0
    public float skillActiveTimer = 0f;  // Counts up to 4 when skill is active
    public float wanderTimer = 0f;  //
}
