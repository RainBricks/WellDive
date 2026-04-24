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
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.maps.tiled.objects.TiledMapTileMapObject;
import com.badlogic.gdx.math.Rectangle;

import static com.WellDive.game.GameConfig.*;

public class PlayerControlSystem extends IteratingSystem {
    private final ComponentMapper<TransformComponent> tm = ComponentMapper.getFor(TransformComponent.class);
    private final ComponentMapper<VelocityComponent> vm = ComponentMapper.getFor(VelocityComponent.class);
    private final ComponentMapper<JumpComponent> jm = ComponentMapper.getFor(JumpComponent.class);
    private final ComponentMapper<PlayerComponent> sm = ComponentMapper.getFor(PlayerComponent.class);
    private final ComponentMapper<CollisionComponent> cm = ComponentMapper.getFor(CollisionComponent.class);

    private final TouchControl touchControl;
    private final CollisionSystem collisionSystem;

    private final TiledMapTileMapObject bulletTemplate;
    private final float bulletSpeed;
    private final float bulletMaxDist;

    public PlayerControlSystem(TouchControl touchControl, CollisionSystem collisionSystem,
                               TiledMapTileMapObject bulletTemplate, float bulletSpeed, float bulletMaxDist) {
        super(Family.all(TransformComponent.class, VelocityComponent.class, JumpComponent.class, PlayerComponent.class).get());
        this.touchControl = touchControl;
        this.collisionSystem = collisionSystem;
        this.bulletTemplate = bulletTemplate;
        this.bulletSpeed = bulletSpeed;
        this.bulletMaxDist = bulletMaxDist;
    }

    @Override
    protected void processEntity(Entity entity, float deltaTime) {
        TransformComponent transform = tm.get(entity);
        VelocityComponent velocity = vm.get(entity);
        JumpComponent jump = jm.get(entity);
        PlayerComponent stats = sm.get(entity);
        CollisionComponent collision = cm.get(entity);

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
            if (tryFireBullet(transform, collision, velocity, stats)) {
                stats.airShotUnlocked = false;
            }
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

    private boolean tryFireBullet(TransformComponent transform, CollisionComponent collision, VelocityComponent playerVelocity, PlayerComponent stats) {
        if (stats.mp <= 0 || stats.fireCooldownRemaining > 0f) return false;

        // Create Bullet Entity
        Entity bullet = getEngine().createEntity();
        BulletComponent bc = new BulletComponent();
        bc.maxDistance = bulletMaxDist;
        bc.fromPlayer = true;
        bullet.add(bc);

        TransformComponent btc = new TransformComponent();
        Rectangle pBounds = BoundsUtils.getWorldBounds(transform.x, transform.y, collision.width, collision.localBounds, transform.facingLeft);

        btc.x = pBounds.x + pBounds.width * 0.5f - bulletTemplate.getTile().getTextureRegion().getRegionWidth() * 0.5f;
        btc.y = pBounds.y - bulletTemplate.getTile().getTextureRegion().getRegionHeight() - BULLET_SPAWN_OFFSET;
        bullet.add(btc);

        VelocityComponent bvc = new VelocityComponent();
        bvc.vy = -bulletSpeed;
        bullet.add(bvc);

        CollisionComponent bcc = new CollisionComponent();
        bcc.width = bulletTemplate.getTile().getTextureRegion().getRegionWidth();
        bcc.height = bulletTemplate.getTile().getTextureRegion().getRegionHeight();
        bcc.localBounds = BoundsUtils.getCombinedLocalBounds(bulletTemplate.getTile(), bcc.width, bcc.height);
        bullet.add(bcc);

        VisualComponent bvic = new VisualComponent();
        bvic.standRightTemplate = bulletTemplate;
        bullet.add(bvic);

        getEngine().addEntity(bullet);

        // ADD UPWARD RECOIL TO PLAYER
        playerVelocity.vy = PLAYER_RECOIL_UPWARD_FORCE;

        // Update stats
        stats.mp--;
        stats.fireCooldownRemaining = FIRE_INTERVAL_SECONDS;

        Gdx.app.log("PlayerControlSystem", "Bullet fired! Recoil applied.");
        return true;
    }
}
