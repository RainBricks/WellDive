package com.WellDive.ecs.systems.weapon;

import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.Entity;

public interface AttackStrategy {
    void execute(Entity shooter, Engine engine);
}
