package com.WellDive.entities;

import com.WellDive.map.ObstacleData;
import com.WellDive.physics.BodyTag;
import com.WellDive.physics.ObstacleType;
import com.badlogic.gdx.physics.box2d.Body;
import com.badlogic.gdx.physics.box2d.BodyDef;
import com.badlogic.gdx.physics.box2d.FixtureDef;
import com.badlogic.gdx.physics.box2d.PolygonShape;
import com.badlogic.gdx.physics.box2d.World;

/** Shared obstacle wrapper used for both solid and breakable barriers. */
public class Obstacle {
    private final Body body;
    private final ObstacleType type;
    private final float width;
    private final float height;
    private boolean queuedForRemoval;

    public Obstacle(World world, ObstacleData data) {
        this.type = data.getType();
        this.width = data.getWidth();
        this.height = data.getHeight();

        BodyDef bodyDef = new BodyDef();
        bodyDef.type = BodyDef.BodyType.StaticBody;
        bodyDef.position.set(data.getX(), data.getY());

        body = world.createBody(bodyDef);

        PolygonShape shape = new PolygonShape();
        shape.setAsBox(data.getWidth() * 0.5f, data.getHeight() * 0.5f);

        FixtureDef fixtureDef = new FixtureDef();
        fixtureDef.shape = shape;
        fixtureDef.friction = 0.7f;
        body.createFixture(fixtureDef);
        body.setUserData(this);

        shape.dispose();
    }

    public Body getBody() {
        return body;
    }

    public ObstacleType getType() {
        return type;
    }

    public float getTopY() {
        return body.getPosition().y + height * 0.5f;
    }

    public float getWidth() {
        return width;
    }

    public float getHeight() {
        return height;
    }

    public BodyTag getBodyTag() {
        if (type == ObstacleType.BREAKABLE) {
            return BodyTag.BREAKABLE_OBSTACLE;
        }
        return BodyTag.SOLID_OBSTACLE;
    }

    public boolean isBreakable() {
        return type == ObstacleType.BREAKABLE;
    }

    public boolean isQueuedForRemoval() {
        return queuedForRemoval;
    }

    public void markQueuedForRemoval() {
        queuedForRemoval = true;
    }
}
