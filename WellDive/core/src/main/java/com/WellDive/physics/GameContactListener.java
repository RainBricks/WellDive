package com.WellDive.physics;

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

        BodyTag otherTag = resolveTag(secondBodyUserData);
        if (otherTag == BodyTag.FINISH) {
            gameWorld.markLevelCompleted();
        }

        if (otherTag == BodyTag.BREAKABLE_OBSTACLE && secondBodyUserData instanceof Obstacle) {
            gameWorld.queueObstacleRemoval((Obstacle) secondBodyUserData);
        }
    }

    private BodyTag resolveTag(Object userData) {
        if (userData instanceof Player) {
            return ((Player) userData).getBodyTag();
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
