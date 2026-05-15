package com.WellDive.ecs.systems;

import com.WellDive.ecs.components.*;
import com.WellDive.game.state.VisualState;
import com.WellDive.ui.TouchControl;
import com.WellDive.systems.CollisionSystem;
import com.WellDive.util.BoundsUtils;
import com.badlogic.ashley.core.ComponentMapper;
import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.Family;
import com.badlogic.ashley.systems.IteratingSystem;
import com.badlogic.gdx.math.Polygon;
import com.badlogic.gdx.math.Rectangle;

import static com.WellDive.game.GameConfig.*;

public class PlayerControlSystem extends IteratingSystem {
    private final ComponentMapper<TransformComponent> tm = ComponentMapper.getFor(TransformComponent.class);
    private final ComponentMapper<VelocityComponent> vm = ComponentMapper.getFor(VelocityComponent.class);
    private final ComponentMapper<JumpComponent> jm = ComponentMapper.getFor(JumpComponent.class);
    private final ComponentMapper<ManaComponent> mm = ComponentMapper.getFor(ManaComponent.class);
    private final ComponentMapper<PlayerComponent> pm = ComponentMapper.getFor(PlayerComponent.class);
    private final ComponentMapper<StateComponent> sm = ComponentMapper.getFor(StateComponent.class);
    private final ComponentMapper<CollisionComponent> cm = ComponentMapper.getFor(CollisionComponent.class);
    private final ComponentMapper<WeaponComponent> wm = ComponentMapper.getFor(WeaponComponent.class);

    private final TouchControl touchControl;
    private final CollisionSystem collisionSystem;

    public PlayerControlSystem(TouchControl touchControl, CollisionSystem collisionSystem) {
        super(Family.all(
            PlayerComponent.class,
            TransformComponent.class,
            VelocityComponent.class,
            JumpComponent.class,
            ManaComponent.class,
            PlayerComponent.class,
            StateComponent.class,
            WeaponComponent.class
        ).get());
        this.touchControl = touchControl;
        this.collisionSystem = collisionSystem;
    }

    @Override
    protected void processEntity(Entity entity, float deltaTime) {
        TransformComponent transform = tm.get(entity);
        VelocityComponent velocity = vm.get(entity);
        JumpComponent jump = jm.get(entity);
        ManaComponent mana = mm.get(entity);
        PlayerComponent stats = pm.get(entity);
        StateComponent state = sm.get(entity);
        CollisionComponent collision = cm.get(entity);
        WeaponComponent weapon = wm.get(entity);

        // Horizontal Input & Logical Direction
        float horizontalDirection = 0f;
        if (touchControl.isMoveLeftPressed()) horizontalDirection -= 1f;
        if (touchControl.isMoveRightPressed()) horizontalDirection += 1f;

        if (horizontalDirection != 0f) {
            //velocity.vx = horizontalDirection * PLAYER_MOVE_SPEED;
            velocity.vx = com.badlogic.gdx.math.MathUtils.lerp(velocity.vx,
                horizontalDirection * PLAYER_MOVE_SPEED,
                Math.abs(velocity.vx) > PLAYER_MOVE_SPEED? 0.01f : 0.2f);// If external force is applied, recover slower

            transform.setFacingLeft(horizontalDirection < 0);
        }
        else{
            // Speed attenuate
            velocity.vx = com.badlogic.gdx.math.MathUtils.lerp(velocity.vx,
                0,
                Math.abs(velocity.vx) > PLAYER_MOVE_SPEED? 0.01f : 0.2f);
        }

        // Grounded Check & Logical Action State
        boolean grounded = isGrounded(transform, collision) && velocity.vy <= 0;
        boolean groundedOnBarrier = isGroundedOnBarrier(transform, collision) && velocity.vy <= 0;
        boolean jumpJustPressed = touchControl.isJumpJustPressed();
        boolean jumpPressed = touchControl.isJumpPressed();

        // On the ground
        if (grounded) {
            if (stats.defyingGravityTrackingStarted && groundedOnBarrier) {
                stats.touchedBarrier = true;
            }
            stats.grounded = true;
            stats.airborneKillStreak = 0;
            stats.airborneTime = 0f;
            jump.isJumping = false;
            jump.jumpHoldRemaining = 0f;
            mana.mp = mana.maxMp;
            stats.airAttackUnlocked = false;

            // Pressed jump key
            if (jumpJustPressed) {
                velocity.vy = jump.jumpLaunchSpeed;
                jump.jumpHoldRemaining = jump.maxJumpHoldTime;
                jump.isJumping = true;
            }

            // Set WALK or IDLE action
            state.visualState = (horizontalDirection != 0f) ? VisualState.WALK : VisualState.IDLE;
        } else {// In the air
            stats.grounded = false;
            stats.defyingGravityTrackingStarted = true;
            stats.airborneTime += deltaTime;
            stats.maxAirborneTime = Math.max(stats.maxAirborneTime, stats.airborneTime);
            state.visualState = VisualState.AIR;

            // Jump maintain logic
            if (jump.isJumping) {
                if (jumpPressed && velocity.vy > 0 && jump.jumpHoldRemaining > 0) {
                    velocity.vy += jump.jumpThrustAcceleration * deltaTime;
                    jump.jumpHoldRemaining -= deltaTime;
                } else {
                    jump.isJumping = false;
                    jump.jumpHoldRemaining = 0;

                    if (!jumpPressed && velocity.vy > 0) {
                        velocity.vy = 0f;
                    }
                }
            }

            // Air attack logic
            if (!jump.isJumping && !jumpPressed) {
                stats.airAttackUnlocked = true;
            }

            // If ressed jump key in the air, perform an attack
            if (jumpJustPressed && stats.airAttackUnlocked && !jump.isJumping) {
                weapon.wantsToAttack = true;
                stats.airAttackUnlocked = false;
            }
        }
    }

    private boolean isGrounded(TransformComponent transform, CollisionComponent collision) {
        return collisionSystem.collidesWithTerrain(createGroundSensor(transform, collision));
    }

    private boolean isGroundedOnBarrier(TransformComponent transform, CollisionComponent collision) {
        return collisionSystem.findTerrainHit(createGroundSensor(transform, collision), collisionSystem.getBreakableLayer(), true) != null;
    }

    private Polygon createGroundSensor(TransformComponent transform, CollisionComponent collision) {
        Polygon playerPoly = BoundsUtils.getWorldPolygon(transform.x, transform.y, collision.localPolygon);
        Rectangle bounds = playerPoly.getBoundingRectangle();
        return BoundsUtils.createRectanglePolygon(
            bounds.x + GROUND_SENSOR_INSET,
            bounds.y - GROUND_SENSOR_HEIGHT,
            Math.max(1f, bounds.width - GROUND_SENSOR_INSET * 2f),
            GROUND_SENSOR_HEIGHT
        );
    }
}
