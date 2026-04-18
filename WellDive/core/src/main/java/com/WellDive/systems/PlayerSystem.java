package com.WellDive.systems;

import static com.WellDive.game.GameConfig.*;

import com.WellDive.game.state.PlayerState;
import com.WellDive.game.state.PlayerVisualState;
import com.WellDive.util.BoundsUtils;
import com.WellDive.ui.TouchControl;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.maps.tiled.objects.TiledMapTileMapObject;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;

public class PlayerSystem {
    private final PlayerState playerState;
    private final TouchControl touchControl;
    private final CollisionSystem collisionSystem;
    private final BulletSystem bulletSystem;

    private final TiledMapTileMapObject standRightTemplate;
    private final TiledMapTileMapObject standLeftTemplate;
    private final TiledMapTileMapObject walkLeftTemplate;
    private final TiledMapTileMapObject walkRightTemplate;
    private final TiledMapTileMapObject airTemplate;

    private final float playerWidth;
    private final float playerHeight;
    private final Rectangle playerCollisionLocalBounds;

    private final float jumpMaxHeight;
    private final float gravityAcceleration;
    private final float jumpLaunchSpeed;
    private final float jumpThrustAcceleration;
    private final float maxFallSpeed;

    public PlayerSystem(
        PlayerState playerState,
        TouchControl touchControl,
        CollisionSystem collisionSystem,
        BulletSystem bulletSystem,
        TiledMapTileMapObject standRightTemplate,
        TiledMapTileMapObject standLeftTemplate,
        TiledMapTileMapObject walkLeftTemplate,
        TiledMapTileMapObject walkRightTemplate,
        TiledMapTileMapObject airTemplate,
        float playerWidth,
        float playerHeight,
        Rectangle playerCollisionLocalBounds,
        float jumpMaxHeight,
        float gravityAcceleration,
        float jumpLaunchSpeed,
        float jumpThrustAcceleration,
        float maxFallSpeed
    ) {
        this.playerState = playerState;
        this.touchControl = touchControl;
        this.collisionSystem = collisionSystem;
        this.bulletSystem = bulletSystem;
        this.standRightTemplate = standRightTemplate;
        this.standLeftTemplate = standLeftTemplate;
        this.walkLeftTemplate = walkLeftTemplate;
        this.walkRightTemplate = walkRightTemplate;
        this.airTemplate = airTemplate;
        this.playerWidth = playerWidth;
        this.playerHeight = playerHeight;
        this.playerCollisionLocalBounds = playerCollisionLocalBounds;
        this.jumpMaxHeight = jumpMaxHeight;
        this.gravityAcceleration = gravityAcceleration;
        this.jumpLaunchSpeed = jumpLaunchSpeed;
        this.jumpThrustAcceleration = jumpThrustAcceleration;
        this.maxFallSpeed = maxFallSpeed;
    }

    public void update(float delta) {
        boolean groundedBefore = isPlayerGrounded();
        float horizontalDirection = getHorizontalDirection();

        updateFacingDirection(horizontalDirection);
        movePlayerHorizontally(horizontalDirection * PLAYER_MOVE_SPEED * delta);
        handleJumpInput(groundedBefore);
        updateAirShotState(groundedBefore);
        updateVerticalVelocity(delta);

        float verticalDistance = getVerticalTravelDistance(delta);
        boolean blockedVertically = movePlayerVertically(verticalDistance);
        boolean groundedAfter = isPlayerGrounded();

        resolveVerticalCollisionState(blockedVertically);
        resolveGroundedState(groundedBefore, groundedAfter);
        updatePlayerVisualState(groundedAfter, horizontalDirection);
    }

    public void draw(SpriteBatch batch) {
        if (shouldHidePlayerForBlink()) {
            return;
        }

        float drawX = playerState.x;
        float drawWidth = playerWidth;

        if (getPlayerFlipHorizontally()) {
            drawX += playerWidth;
            drawWidth = -playerWidth;
        }

        batch.draw(
            getPlayerVisualTile().getTextureRegion(),
            drawX,
            playerState.y,
            drawWidth,
            playerHeight
        );
    }

    public Rectangle getPlayerBounds() {
        return BoundsUtils.getWorldBounds(
            playerState.x,
            playerState.y,
            playerWidth,
            playerCollisionLocalBounds,
            playerState.facingLeft
        );
    }

    public PlayerState getState() {
        return playerState;
    }

    public float getPlayerWidth() {
        return playerWidth;
    }

    public float getPlayerHeight() {
        return playerHeight;
    }

    public void applyEnemyBounce(float bounceVelocity) {
        playerState.verticalVelocity = bounceVelocity;
        playerState.jumping = false;
        playerState.recoilTimeRemaining = 0f;
    }

    private float getHorizontalDirection() {
        float direction = 0f;
        if (touchControl.isMoveLeftPressed()) {
            direction -= 1f;
        }
        if (touchControl.isMoveRightPressed()) {
            direction += 1f;
        }
        return direction;
    }

    private void updateFacingDirection(float horizontalDirection) {
        if (horizontalDirection < 0f) {
            playerState.facingLeft = true;
        } else if (horizontalDirection > 0f) {
            playerState.facingLeft = false;
        }
    }

    private void handleJumpInput(boolean groundedBefore) {
        if (groundedBefore && touchControl.isJumpJustPressed()) {
            startJump();
            return;
        }

        if (!groundedBefore && touchControl.isJumpJustPressed() && playerState.airShotUnlocked) {
            fireBullet();
            playerState.airShotUnlocked = false;
        }
    }

    private void startJump() {
        playerState.jumping = true;
        playerState.jumpStartY = playerState.y;
        playerState.verticalVelocity = jumpLaunchSpeed;
        playerState.airShotUnlocked = false;
    }

    private void updateAirShotState(boolean groundedBefore) {
        if (!groundedBefore && !touchControl.isJumpPressed()) {
            playerState.airShotUnlocked = true;
        }
    }

    private void updateVerticalVelocity(float delta) {
        applyJumpThrust(delta);
        applyRecoil(delta);
        playerState.verticalVelocity -= gravityAcceleration * delta;
        playerState.verticalVelocity = Math.max(playerState.verticalVelocity, -maxFallSpeed);
    }

    private void applyJumpThrust(float delta) {
        if (!playerState.jumping || !touchControl.isJumpPressed()) {
            playerState.jumping = false;
            return;
        }

        float travelled = playerState.y - playerState.jumpStartY;
        if (travelled < jumpMaxHeight) {
            playerState.verticalVelocity += jumpThrustAcceleration * delta;
            return;
        }

        playerState.jumping = false;
    }

    private void applyRecoil(float delta) {
        if (playerState.recoilTimeRemaining <= 0f) {
            return;
        }

        float recoilStep = Math.min(delta, playerState.recoilTimeRemaining);
        playerState.verticalVelocity += jumpThrustAcceleration * recoilStep;
        playerState.recoilTimeRemaining -= recoilStep;
    }

    private float getVerticalTravelDistance(float delta) {
        float verticalDistance = playerState.verticalVelocity * delta;
        if (!playerState.jumping || verticalDistance <= 0f) {
            return verticalDistance;
        }

        float remaining = jumpMaxHeight - (playerState.y - playerState.jumpStartY);
        return Math.min(verticalDistance, Math.max(0f, remaining));
    }

    private void resolveVerticalCollisionState(boolean blockedVertically) {
        if (!blockedVertically) {
            return;
        }

        if (playerState.verticalVelocity > 0f) {
            playerState.jumping = false;
            playerState.recoilTimeRemaining = 0f;
        }
        playerState.verticalVelocity = 0f;
    }

    private void resolveGroundedState(boolean groundedBefore, boolean groundedAfter) {
        if (!groundedAfter) {
            return;
        }

        if (!groundedBefore || playerState.verticalVelocity < 0f) {
            playerState.verticalVelocity = 0f;
        }

        playerState.jumping = false;
        playerState.recoilTimeRemaining = 0f;
        playerState.airShotUnlocked = false;
        playerState.mp = playerState.maxMp;
    }

    private void updatePlayerVisualState(boolean grounded, float horizontalDirection) {
        if (!grounded) {
            playerState.visualState = PlayerVisualState.AIR;
            return;
        }

        if (horizontalDirection < -VISUAL_DIRECTION_THRESHOLD) {
            playerState.visualState = PlayerVisualState.WALK_LEFT;
        } else if (horizontalDirection > VISUAL_DIRECTION_THRESHOLD) {
            playerState.visualState = PlayerVisualState.WALK_RIGHT;
        } else {
            playerState.visualState = playerState.facingLeft
                ? PlayerVisualState.STAND_LEFT
                : PlayerVisualState.STAND_RIGHT;
        }
    }

    private void movePlayerHorizontally(float distance) {
        float remaining = distance;
        while (!MathUtils.isZero(remaining, MOTION_EPSILON)) {
            float step = MathUtils.clamp(remaining, -MOTION_STEP, MOTION_STEP);
            Rectangle nextBounds = BoundsUtils.getWorldBounds(
                playerState.x + step,
                playerState.y,
                playerWidth,
                playerCollisionLocalBounds,
                playerState.facingLeft
            );

            if (collisionSystem.collidesWithTerrain(nextBounds)) {
                break;
            }

            playerState.x += step;
            remaining -= step;
        }
    }

    private boolean movePlayerVertically(float distance) {
        boolean blocked = false;
        float remaining = distance;

        while (!MathUtils.isZero(remaining, MOTION_EPSILON)) {
            float step = MathUtils.clamp(remaining, -MOTION_STEP, MOTION_STEP);
            Rectangle nextBounds = BoundsUtils.getWorldBounds(
                playerState.x,
                playerState.y + step,
                playerWidth,
                playerCollisionLocalBounds,
                playerState.facingLeft
            );

            if (collisionSystem.collidesWithTerrain(nextBounds)) {
                blocked = true;
                break;
            }

            playerState.y += step;
            remaining -= step;
        }

        return blocked;
    }

    private boolean isPlayerGrounded() {
        Rectangle playerBounds = getPlayerBounds();
        Rectangle sensor = new Rectangle(
            playerBounds.x + GROUND_SENSOR_INSET,
            playerBounds.y - GROUND_SENSOR_HEIGHT,
            Math.max(1f, playerBounds.width - GROUND_SENSOR_INSET * 2f),
            GROUND_SENSOR_HEIGHT
        );

        return collisionSystem.collidesWithTerrain(sensor);
    }

    private boolean fireBullet() {
        if (playerState.mp <= 0 || playerState.fireCooldownRemaining > 0f) {
            return false;
        }

        if (!bulletSystem.spawnFromPlayer(getPlayerBounds(), BULLET_SPAWN_OFFSET)) {
            return false;
        }

        playerState.mp--;
        playerState.fireCooldownRemaining = FIRE_INTERVAL_SECONDS;
        playerState.recoilTimeRemaining = FIRE_RECOIL_DURATION;
        return true;
    }

    private boolean shouldHidePlayerForBlink() {
        return playerState.invincibilityRemaining > 0f
            && ((int) (playerState.invincibilityRemaining * INVINCIBILITY_BLINK_RATE) % 2 == 0);
    }

    private TiledMapTileMapObject getCurrentTemplate() {
        switch (playerState.visualState) {
            case WALK_LEFT:
                return walkLeftTemplate;
            case WALK_RIGHT:
                return walkRightTemplate;
            case STAND_LEFT:
                return standLeftTemplate;
            case AIR:
                return airTemplate;
            case STAND_RIGHT:
            default:
                return standRightTemplate;
        }
    }

    private com.badlogic.gdx.maps.tiled.TiledMapTile getPlayerVisualTile() {
        return getCurrentTemplate().getTile();
    }

    private boolean getPlayerFlipHorizontally() {
        switch (playerState.visualState) {
            case WALK_LEFT:
                return walkLeftTemplate.isFlipHorizontally();
            case WALK_RIGHT:
                return walkRightTemplate.isFlipHorizontally();
            case STAND_LEFT:
                return standLeftTemplate.isFlipHorizontally();
            case AIR:
                return playerState.facingLeft;
            case STAND_RIGHT:
            default:
                return standRightTemplate.isFlipHorizontally();
        }
    }

    public void updateTimers(float delta) {
        playerState.fireCooldownRemaining = Math.max(0f, playerState.fireCooldownRemaining - delta);
        playerState.invincibilityRemaining = Math.max(0f, playerState.invincibilityRemaining - delta);
    }

}
