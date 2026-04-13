package com.WellDive.entities;

import com.WellDive.physics.BodyTag;
import com.WellDive.util.Constants;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.Body;
import com.badlogic.gdx.physics.box2d.BodyDef;
import com.badlogic.gdx.physics.box2d.FixtureDef;
import com.badlogic.gdx.physics.box2d.PolygonShape;
import com.badlogic.gdx.physics.box2d.World;

/** Runtime wrapper for the player's Box2D body and movement API. */
public class Player {
    private final Body body;

    public Player(World world, Vector2 spawnPosition) {
        BodyDef bodyDef = new BodyDef();
        bodyDef.type = BodyDef.BodyType.DynamicBody;
        bodyDef.position.set(spawnPosition);
        bodyDef.fixedRotation = true;

        body = world.createBody(bodyDef);

        PolygonShape shape = new PolygonShape();
        shape.setAsBox(Constants.PLAYER_WIDTH * 0.5f, Constants.PLAYER_HEIGHT * 0.5f);

        FixtureDef fixtureDef = new FixtureDef();
        fixtureDef.shape = shape;
        fixtureDef.density = 1f;
        fixtureDef.friction = 0.2f;
        fixtureDef.restitution = 0f;
        body.createFixture(fixtureDef);
        body.setUserData(this);

        shape.dispose();
    }

    public Body getBody() {
        return body;
    }

    public BodyTag getBodyTag() {
        return BodyTag.PLAYER;
    }

    public Vector2 getPosition() {
        return body.getPosition();
    }

    public Vector2 getVelocity() {
        return body.getLinearVelocity();
    }

    public float getBottomY() {
        return body.getPosition().y - Constants.PLAYER_HEIGHT * 0.5f;
    }

    public void moveLeft() {
        body.setLinearVelocity(-Constants.PLAYER_MOVE_SPEED, body.getLinearVelocity().y);
    }

    public void moveRight() {
        body.setLinearVelocity(Constants.PLAYER_MOVE_SPEED, body.getLinearVelocity().y);
    }

    public void stopHorizontal() {
        body.setLinearVelocity(0f, body.getLinearVelocity().y);
    }
}
