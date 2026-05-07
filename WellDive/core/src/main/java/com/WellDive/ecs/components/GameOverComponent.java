package com.WellDive.ecs.components;

import com.badlogic.ashley.core.Component;

/** Marker component added to the player once the run has ended. */
public class GameOverComponent implements Component {
    public int finalScore;
    public int finalKills;
    public boolean levelComplete;
}
