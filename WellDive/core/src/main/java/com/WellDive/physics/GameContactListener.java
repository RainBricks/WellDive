package com.WellDive.physics;

import com.WellDive.entities.Bonus;
import com.WellDive.entities.FinishZone;
import com.WellDive.entities.Obstacle;
import com.WellDive.entities.Player;
import com.WellDive.world.GameWorld;
import com.badlogic.gdx.physics.box2d.Contact;
import com.badlogic.gdx.physics.box2d.ContactImpulse;
import com.badlogic.gdx.physics.box2d.ContactListener;
import com.badlogic.gdx.physics.box2d.Fixture;
import com.badlogic.gdx.physics.box2d.Manifold;

/** Centralizes Box2D collision callbacks and forwards gameplay events. */
public class GameContactListener implements ContactListener {
    private final GameWorld gameWorld;

    public GameContactListener(GameWorld gameWorld) {
        this.gameWorld = gameWorld;
    }

    @Override
    public void beginContact(Contact contact) {
        handlePair(contact.getFixtureA(), contact.getFixtureB());
        handlePair(contact.getFixtureB(), contact.getFixtureA());
    }

    private void handlePair(Fixture firstFixture, Fixture secondFixture) {
        Object firstBodyUserData = firstFixture.getBody().getUserData();
        Object secondBodyUserData = secondFixture.getBody().getUserData();

        if (resolveTag(firstBodyUserData) != BodyTag.PLAYER) {
            return;
        }

        Player player = firstBodyUserData instanceof Player ? (Player) firstBodyUserData : null;

        BodyTag otherTag = resolveTag(secondBodyUserData);
        if (otherTag == BodyTag.FINISH) {
            gameWorld.markLevelCompleted();
        }

        if (otherTag == BodyTag.BONUS && secondBodyUserData instanceof Bonus) {
            gameWorld.queueBonusCollection((Bonus) secondBodyUserData);
        }

        if (otherTag == BodyTag.BREAKABLE_OBSTACLE && player != null && secondBodyUserData instanceof Obstacle) {
            Obstacle obstacle = (Obstacle) secondBodyUserData;
            if (shouldBreakObstacle(player, obstacle)) {
                gameWorld.queueObstacleRemoval(obstacle);
            }
        }
    }

    private boolean shouldBreakObstacle(Player player, Obstacle obstacle) {
        boolean fallingFastEnough = player.getVelocity().y <= -com.WellDive.util.Constants.BREAKABLE_MIN_IMPACT_SPEED;
        boolean hitFromAbove = player.getBottomY() >= obstacle.getTopY() - com.WellDive.util.Constants.BREAKABLE_TOP_IMPACT_TOLERANCE;
        return fallingFastEnough && hitFromAbove;
    }

    private BodyTag resolveTag(Object userData) {
        if (userData instanceof Player) {
            return ((Player) userData).getBodyTag();
        }
        if (userData instanceof Bonus) {
            return ((Bonus) userData).getBodyTag();
        }
        if (userData instanceof Obstacle) {
            return ((Obstacle) userData).getBodyTag();
        }
        if (userData instanceof FinishZone) {
            return ((FinishZone) userData).getBodyTag();
        }
        return null;
    }

    @Override
    public void endContact(Contact contact) {
    }

    @Override
    public void preSolve(Contact contact, Manifold oldManifold) {
    }

    @Override
    public void postSolve(Contact contact, ContactImpulse impulse) {
    }
}
