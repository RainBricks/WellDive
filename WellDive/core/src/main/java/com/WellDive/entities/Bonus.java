package com.WellDive.entities;

import com.WellDive.physics.BodyTag;
import com.WellDive.util.Constants;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.Body;
import com.badlogic.gdx.physics.box2d.BodyDef;
import com.badlogic.gdx.physics.box2d.CircleShape;
import com.badlogic.gdx.physics.box2d.FixtureDef;
import com.badlogic.gdx.physics.box2d.World;

/** Collectible bonus spawned above platforms and removed after player contact. */
public class Bonus {
    private final Body body;
    private boolean queuedForRemoval;

    public Bonus(World world, Vector2 position) {
        BodyDef bodyDef = new BodyDef();
        bodyDef.type = BodyDef.BodyType.StaticBody;
        bodyDef.position.set(position);

        body = world.createBody(bodyDef);

        CircleShape shape = new CircleShape();
        shape.setRadius(Constants.BONUS_RADIUS);

        FixtureDef fixtureDef = new FixtureDef();
        fixtureDef.shape = shape;
        fixtureDef.isSensor = true;
        body.createFixture(fixtureDef);
        body.setUserData(this);

        shape.dispose();
    }

    public Body getBody() {
        return body;
    }

    public Vector2 getPosition() {
        return body.getPosition();
    }

    public float getRadius() {
        return Constants.BONUS_RADIUS;
    }

    public BodyTag getBodyTag() {
        return BodyTag.BONUS;
    }

    public boolean isQueuedForRemoval() {
        return queuedForRemoval;
    }

    public void markQueuedForRemoval() {
        queuedForRemoval = true;
    }
}
