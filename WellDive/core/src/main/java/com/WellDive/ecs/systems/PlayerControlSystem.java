package com.WellDive.ecs.systems;

import com.WellDive.ecs.components.*;
import com.WellDive.game.state.PlayerVisualState;
import com.WellDive.ui.TouchControl;
import com.WellDive.systems.CollisionSystem;
import com.WellDive.util.BoundsUtils;
import com.badlogic.ashley.core.ComponentMapper;
import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.Family;
import com.badlogic.ashley.systems.IteratingSystem;
import com.badlogic.gdx.math.Rectangle;

import static com.WellDive.game.GameConfig.*;

public class PlayerControlSystem extends IteratingSystem {
    private final ComponentMapper<TransformComponent> tm = ComponentMapper.getFor(TransformComponent.class);
    private final ComponentMapper<VelocityComponent> vm = ComponentMapper.getFor(VelocityComponent.class);
    private final ComponentMapper<JumpComponent> jm = ComponentMapper.getFor(JumpComponent.class);
    private final ComponentMapper<PlayerComponent> sm = ComponentMapper.getFor(PlayerComponent.class);
    private final ComponentMapper<CollisionComponent> cm = ComponentMapper.getFor(CollisionComponent.class);
    private final ComponentMapper<WeaponComponent> wm = ComponentMapper.getFor(WeaponComponent.class);

    private final TouchControl touchControl;
    private final CollisionSystem collisionSystem;

    public PlayerControlSystem(TouchControl touchControl, CollisionSystem collisionSystem) {
        super(Family.all(TransformComponent.class, VelocityComponent.class, JumpComponent.class, PlayerComponent.class, WeaponComponent.class).get());
        this.touchControl = touchControl;
        this.collisionSystem = collisionSystem;
    }

    @Override
    protected void processEntity(Entity entity, float deltaTime) {
        TransformComponent transform = tm.get(entity);
        VelocityComponent velocity = vm.get(entity);
        JumpComponent jump = jm.get(entity);
        PlayerComponent stats = sm.get(entity);
        CollisionComponent collision = cm.get(entity);
        WeaponComponent weapon = wm.get(entity);

        // Handle horizontal input
        float horizontalDirection = 0f;
        if (touchControl.isMoveLeftPressed()) horizontalDirection -= 1f;
        if (touchControl.isMoveRightPressed()) horizontalDirection += 1f;
        velocity.vx = horizontalDirection * PLAYER_MOVE_SPEED;

        // Only if there is input
        if (horizontalDirection != 0f) {
            transform.facingLeft = (horizontalDirection < 0);
        }

        boolean grounded = isGrounded(transform, collision);
        boolean jumpJustPressed = touchControl.isJumpJustPressed();
        boolean jumpPressed = touchControl.isJumpPressed();

        if (grounded) {
            // We are on the ground

            // Reset state
            jump.isJumping = false;
            jump.jumpHoldRemaining = 0f;
            stats.mp = stats.maxMp;
            stats.airAttackUnlocked = false;

            // Start a jump
            if (jumpJustPressed) {
                velocity.vy = jump.jumpLaunchSpeed;
                jump.isJumping = true;
            }
        } else {
            // We are on the sky

            // If we are in jumping state
            if (jump.isJumping) {
                if (velocity.vy <= 0f) {
                    jump.isJumping = false; // If we got the top or just started falling, quit jumping state
                } else if (!jumpPressed) {
                    velocity.vy = 0f; // If we released jump key, stop ascending, quit jumping state
                    jump.isJumping = false;
                }
            }

            // If we're not jumping and released jump key, unlock airAttack
            if (!jump.isJumping && !jumpPressed) {
                stats.airAttackUnlocked = true;
            }

            // If we "Clicked" the jump key, airAttack is unlocked, and we are not jumping, do a shot
            if (jumpJustPressed && stats.airAttackUnlocked && !jump.isJumping) {
                weapon.wantsToAttack = true;
                stats.airAttackUnlocked = false;
            }
        }

        // Update visual state
        if (!grounded) {
            stats.visualState = PlayerVisualState.AIR;
        } else if (horizontalDirection < 0) {
            stats.visualState = PlayerVisualState.WALK_LEFT;
        } else if (horizontalDirection > 0) {
            stats.visualState = PlayerVisualState.WALK_RIGHT;
        } else {
            stats.visualState = transform.facingLeft ? PlayerVisualState.STAND_LEFT : PlayerVisualState.STAND_RIGHT;
        }
    }

    private boolean isGrounded(TransformComponent transform, CollisionComponent collision) {
        Rectangle bounds = BoundsUtils.getWorldBounds(transform.x, transform.y, collision.localBounds);
        Rectangle sensor = new Rectangle(
            bounds.x + GROUND_SENSOR_INSET,
            bounds.y - GROUND_SENSOR_HEIGHT,
            Math.max(1f, bounds.width - GROUND_SENSOR_INSET * 2f),
            GROUND_SENSOR_HEIGHT
        );
        return collisionSystem.collidesWithTerrain(sensor);
    }
}
