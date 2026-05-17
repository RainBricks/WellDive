package com.WellDive.ecs.systems;

import com.WellDive.ecs.components.BowserComponent;
import com.WellDive.ecs.components.EnemyComponent;
import com.WellDive.ecs.components.FireballComponent;
import com.WellDive.ecs.components.FloatingMovementComponent;
import com.WellDive.ecs.components.StateComponent;
import com.WellDive.ecs.components.TransformComponent;
import com.WellDive.ecs.components.VelocityComponent;
import com.WellDive.ecs.components.types.Direction;
import com.WellDive.game.state.VisualState;
import com.badlogic.ashley.core.ComponentMapper;
import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.Family;
import com.badlogic.ashley.systems.IteratingSystem;
import com.badlogic.gdx.math.MathUtils;

public class BowserAISystem extends IteratingSystem {

    private final ComponentMapper<BowserComponent> bm = ComponentMapper.getFor(BowserComponent.class);
    private final ComponentMapper<StateComponent> sm = ComponentMapper.getFor(StateComponent.class);
    private final ComponentMapper<VelocityComponent> vm = ComponentMapper.getFor(VelocityComponent.class);
    private final ComponentMapper<EnemyComponent> em = ComponentMapper.getFor(EnemyComponent.class);
    private final ComponentMapper<TransformComponent> tm = ComponentMapper.getFor(TransformComponent.class);
    private final ComponentMapper<FloatingMovementComponent> fmm = ComponentMapper.getFor(FloatingMovementComponent.class);
    private final Family fireballFamily;

    public BowserAISystem() {
        super(Family.all(BowserComponent.class, StateComponent.class).get());
        this.fireballFamily = Family.all(
            FireballComponent.class,
            FloatingMovementComponent.class,
            VelocityComponent.class
        ).get();
    }

    @Override
    protected void processEntity(Entity entity, float deltaTime) {
        BowserComponent bowser = bm.get(entity);
        StateComponent state = sm.get(entity);
        VelocityComponent bowserVel = vm.get(entity);
        EnemyComponent enemy = em.get(entity);
        TransformComponent tc = tm.get(entity);

        if (state.visualState != VisualState.ATTACK) {

            // Wander logic
            if (bowser.wanderTimer <= 0) {
                float direction = MathUtils.randomBoolean() ? 1f : -1f;
                state.visualState = VisualState.WALK;
                tc.facing = direction > 0 ? Direction.RIGHT : Direction.LEFT;

                bowserVel.vx = direction * enemy.moveSpeed;

                bowser.wanderTimer = MathUtils.random(1.0f, 2.5f);
            }

            if (bowser.skillCycleTimer <= 0) {
                // Start Skill
                bowser.skillActiveTimer = 4;
                state.visualState = VisualState.ATTACK;

                bowserVel.vx = 0;
                activateFireballs();
            }
        } else {
            if (bowser.skillActiveTimer > 0f) {
                activateFireballs();
            } else {
                // End Skill
                bowser.skillCycleTimer = 10f;
                state.visualState = VisualState.IDLE;
                deactivateFireballs();

                bowser.wanderTimer = 0f;
            }
        }
    }

    private void activateFireballs() {
        for (Entity fireball : getEngine().getEntitiesFor(fireballFamily)) {
            FloatingMovementComponent movement = fmm.get(fireball);
            if (!movement.active) {
                movement.initialized = false;
            }
            movement.active = true;
            movement.homing = true;
        }
    }

    private void deactivateFireballs() {
        for (Entity fireball : getEngine().getEntitiesFor(fireballFamily)) {
            VelocityComponent fireballVelocity = vm.get(fireball);
            FloatingMovementComponent movement = fmm.get(fireball);
            fireballVelocity.vx = 0f;
            fireballVelocity.vy = 0f;
            movement.active = false;
            movement.homing = false;
            movement.initialized = false;
        }
    }
}
