package com.WellDive.ecs.systems;

import static com.WellDive.game.GameConfig.FIREBALL_SPEED;

import com.WellDive.ecs.components.BowserComponent;
import com.WellDive.ecs.components.FireballComponent;
import com.WellDive.ecs.components.StateComponent;
import com.WellDive.ecs.components.VelocityComponent;
import com.WellDive.game.state.VisualState;
import com.badlogic.ashley.core.ComponentMapper;
import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.Family;
import com.badlogic.ashley.systems.IteratingSystem;

public class BowserAISystem extends IteratingSystem {

    private final ComponentMapper<BowserComponent> bm = ComponentMapper.getFor(BowserComponent.class);
    private final ComponentMapper<StateComponent> sm = ComponentMapper.getFor(StateComponent.class);
    private final ComponentMapper<VelocityComponent> vm = ComponentMapper.getFor(VelocityComponent.class);

    private final Family fireballFamily;

    public BowserAISystem() {
        super(Family.all(BowserComponent.class, StateComponent.class).get());
        this.fireballFamily = Family.all(FireballComponent.class, VelocityComponent.class).get();
    }

    @Override
    protected void processEntity(Entity entity, float deltaTime) {
        BowserComponent bowser = bm.get(entity);
        StateComponent state = sm.get(entity);

        if (state.visualState == VisualState.IDLE) {
            bowser.skillCycleTimer -= deltaTime;
            if (bowser.skillCycleTimer <= 0) {
                // Start Skill
                bowser.skillActiveTimer = 0;
                state.visualState = VisualState.ATTACK;
            }
        } else {
            bowser.skillActiveTimer += deltaTime;

            float fireballVy = 0;
            if (bowser.skillActiveTimer <= 2.0f) {
                // Move Up
                fireballVy = FIREBALL_SPEED;
            } else if (bowser.skillActiveTimer <= 4.0f) {
                // Move Down
                fireballVy = -FIREBALL_SPEED;
            } else {
                // End Skill
                bowser.skillCycleTimer = 10f;
                state.visualState = VisualState.IDLE;
                fireballVy = 0;
            }

            // Update all fireballs
            for (Entity fireball : getEngine().getEntitiesFor(fireballFamily)) {
                VelocityComponent fvc = vm.get(fireball);
                fvc.vy = fireballVy;
            }
        }
    }
}
