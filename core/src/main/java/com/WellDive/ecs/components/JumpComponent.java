package com.WellDive.ecs.components;

import com.badlogic.ashley.core.Component;

public class JumpComponent implements Component {
    public boolean isJumping;
    public float jumpStartY;
    public float jumpMaxHeight;
    public float jumpLaunchSpeed;
    public float jumpThrustAcceleration;

    public float maxJumpHoldTime;
    public float jumpHoldRemaining;
    public float jumpHoldSpeed;
}

