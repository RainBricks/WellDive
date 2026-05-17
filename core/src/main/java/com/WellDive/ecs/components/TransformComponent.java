package com.WellDive.ecs.components;

import com.WellDive.ecs.components.types.Direction;
import com.badlogic.ashley.core.Component;

public class TransformComponent implements Component {
    public float x;
    public float y;
    public Direction facing = Direction.RIGHT;

    public boolean isFacingLeft() {
        return facing == Direction.LEFT;
    }

    public void setFacingLeft(boolean facingLeft) {
        facing = facingLeft ? Direction.LEFT : Direction.RIGHT;
    }

    public void turnAround() {
        facing = isFacingLeft() ? Direction.RIGHT : Direction.LEFT;
    }
}
