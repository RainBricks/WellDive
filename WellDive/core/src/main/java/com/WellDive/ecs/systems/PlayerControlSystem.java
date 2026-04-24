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

        // Horizontal Input
        float horizontalDirection = 0f;
        if (touchControl.isMoveLeftPressed()) horizontalDirection -= 1f;
        if (touchControl.isMoveRightPressed()) horizontalDirection += 1f;
        velocity.vx = horizontalDirection * PLAYER_MOVE_SPEED;

        if (horizontalDirection < 0) {
            transform.facingLeft = true;
            stats.visualState = PlayerVisualState.WALK_LEFT;
        } else if (horizontalDirection > 0) {
            transform.facingLeft = false;
            stats.visualState = PlayerVisualState.WALK_RIGHT;
        } else {
            stats.visualState = transform.facingLeft ? PlayerVisualState.STAND_LEFT : PlayerVisualState.STAND_RIGHT;
        }

        // Grounded Check
        boolean grounded = isGrounded(transform, collision);
        if (!grounded) {
            stats.visualState = PlayerVisualState.AIR;
        }

        if (grounded) {
            jump.isJumping = false;
            jump.jumpHoldRemaining = 0f;
            stats.mp = stats.maxMp;
            stats.airShotUnlocked = false;
        }

        if (grounded && touchControl.isJumpJustPressed()) {
            velocity.vy = jump.jumpLaunchSpeed;
            jump.isJumping = true;
            stats.airShotUnlocked = false;
        } else if (!grounded && touchControl.isJumpJustPressed() && stats.airShotUnlocked && !jump.isJumping) {
            // Signal WeaponSystem to attack
            weapon.wantsToAttack = true;
            stats.airShotUnlocked = false;
        }

        if (jump.isJumping && !touchControl.isJumpPressed() && velocity.vy > 0f) {
            velocity.vy = 0f; // 松手就立刻结束上升
            jump.isJumping = false;
        }

        if (velocity.vy <= 0f) {
            jump.isJumping = false; // 已经到顶或开始下落
        }

        if (!grounded && !touchControl.isJumpPressed() && !jump.isJumping) {
            stats.airShotUnlocked = true;
        }


        // Redundant timer logic was removed from here. Handled by TimerSystem.
    }

    private boolean isGrounded(TransformComponent transform, CollisionComponent collision) {
        Rectangle bounds = BoundsUtils.getWorldBounds(transform.x, transform.y, collision.width, collision.localBounds, transform.facingLeft);
        Rectangle sensor = new Rectangle(
            bounds.x + GROUND_SENSOR_INSET,
            bounds.y - GROUND_SENSOR_HEIGHT,
            Math.max(1f, bounds.width - GROUND_SENSOR_INSET * 2f),
            GROUND_SENSOR_HEIGHT
        );
        return collisionSystem.collidesWithTerrain(sensor);
    }
}
