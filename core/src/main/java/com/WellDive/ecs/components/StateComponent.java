package com.WellDive.ecs.components;

import com.WellDive.game.state.VisualState;
import com.badlogic.ashley.core.Component;

/**
 * Component for tracking the current action state and transient state timers.
 */
public class StateComponent implements Component {
    public VisualState visualState = VisualState.IDLE;
}
