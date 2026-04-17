package com.WellDive.systems;

import static com.WellDive.game.GameConfig.ANT_LEDGE_CHECK_DEPTH;
import static com.WellDive.game.GameConfig.ANT_LEDGE_CHECK_WIDTH;

import com.WellDive.game.state.AntState;
import com.WellDive.util.BoundsUtils;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.Array;

public class EnemySystem {

    public static final class InteractionResult {
        public int damageTaken;
        public boolean stompedEnemy;
        public float bounceVelocity;
    }

    private final Array<AntState> ants;
    private final float antMoveSpeed;
    private final CollisionSystem collisionSystem;

    public EnemySystem(Array<AntState> ants, float antMoveSpeed, CollisionSystem collisionSystem) {
        this.ants = ants;
        this.antMoveSpeed = antMoveSpeed;
        this.collisionSystem = collisionSystem;
    }

    public void update(float delta) {
        for (AntState ant : ants) {
            if (!ant.alive) {
                continue;
            }

            float direction = ant.facingLeft ? -1f : 1f;
            float proposedX = ant.x + direction * antMoveSpeed * delta;

            if (collisionSystem.collidesWithTerrain(getAntBodyBounds(ant, proposedX, ant.y))
                || !hasGroundAhead(ant, proposedX)) {
                ant.facingLeft = !ant.facingLeft;
                continue;
            }

            ant.x = proposedX;
        }
    }

    public boolean handleBulletHit(Rectangle bulletBounds) {
        for (AntState ant : ants) {
            if (ant.alive && getAntHitBounds(ant).overlaps(bulletBounds)) {
                ant.alive = false;
                return true;
            }
        }
        return false;
    }

    public InteractionResult resolvePlayerInteractions(
        Rectangle playerBounds,
        Rectangle stompBounds,
        float playerVerticalVelocity,
        float jumpLaunchSpeed,
        float stompBounceFactor,
        boolean playerInvincible
    ) {
        InteractionResult result = new InteractionResult();

        for (AntState ant : ants) {
            if (!ant.alive) {
                continue;
            }

            if (tryStompAnt(ant, stompBounds, playerVerticalVelocity)) {
                result.stompedEnemy = true;
                result.bounceVelocity = jumpLaunchSpeed * stompBounceFactor;
                return result;
            }

            if (playerInvincible) {
                continue;
            }

            Rectangle antBodyBounds = getAntBodyBounds(ant, ant.x, ant.y);
            if (playerBounds.overlaps(antBodyBounds)) {
                result.damageTaken = 1;
                return result;
            }
        }

        return result;
    }

    public void draw(SpriteBatch batch) {
        for (AntState ant : ants) {
            if (!ant.alive) {
                continue;
            }

            float drawX = ant.x;
            float drawWidth = ant.width;
            if (ant.facingLeft) {
                drawX += ant.width;
                drawWidth = -ant.width;
            }

            batch.draw(
                ant.tile.getTextureRegion(),
                drawX,
                ant.y,
                drawWidth,
                ant.height
            );
        }
    }

    public void collectMinimapBounds(Array<Rectangle> out) {
        out.clear();

        for (AntState ant : ants) {
            if (ant.alive) {
                out.add(getAntBodyBounds(ant, ant.x, ant.y));
            }
        }
    }

    private boolean tryStompAnt(AntState ant, Rectangle stompBounds, float playerVerticalVelocity) {
        Rectangle antTopBounds = getAntTopBounds(ant, ant.x, ant.y);
        if (playerVerticalVelocity > 0f || !stompBounds.overlaps(antTopBounds)) {
            return false;
        }

        ant.alive = false;
        return true;
    }

    private boolean hasGroundAhead(AntState ant, float proposedX) {
        Rectangle body = getAntBodyBounds(ant, proposedX, ant.y);
        float probeX = ant.facingLeft ? body.x - ANT_LEDGE_CHECK_WIDTH : body.x + body.width;
        Rectangle probe = new Rectangle(
            probeX,
            body.y - ANT_LEDGE_CHECK_DEPTH,
            ANT_LEDGE_CHECK_WIDTH,
            ANT_LEDGE_CHECK_DEPTH
        );
        return collisionSystem.collidesWithTerrain(probe);
    }

    private Rectangle getAntBodyBounds(AntState ant, float x, float y) {
        return BoundsUtils.getWorldBounds(x, y, ant.width, ant.bodyLocalBounds, ant.facingLeft);
    }

    private Rectangle getAntTopBounds(AntState ant, float x, float y) {
        return BoundsUtils.getWorldBounds(x, y, ant.width, ant.topLocalBounds, ant.facingLeft);
    }

    private Rectangle getAntHitBounds(AntState ant) {
        return BoundsUtils.getWorldBounds(ant.x, ant.y, ant.width, ant.hitLocalBounds, ant.facingLeft);
    }
}
