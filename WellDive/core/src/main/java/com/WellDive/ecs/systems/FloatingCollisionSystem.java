package com.WellDive.ecs.systems;

import com.WellDive.ecs.components.CollisionComponent;
import com.WellDive.ecs.components.FloatingMovementComponent;
import com.WellDive.ecs.components.TransformComponent;
import com.WellDive.ecs.components.VelocityComponent;
import com.WellDive.util.BoundsUtils;
import com.badlogic.ashley.core.ComponentMapper;
import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.EntitySystem;
import com.badlogic.ashley.core.Family;
import com.badlogic.ashley.utils.ImmutableArray;
import com.badlogic.gdx.math.Intersector;
import com.badlogic.gdx.math.Polygon;
import com.badlogic.gdx.math.Rectangle;

public class FloatingCollisionSystem extends EntitySystem {
    private final ComponentMapper<FloatingMovementComponent> fm = ComponentMapper.getFor(FloatingMovementComponent.class);
    private final ComponentMapper<TransformComponent> tm = ComponentMapper.getFor(TransformComponent.class);
    private final ComponentMapper<CollisionComponent> cm = ComponentMapper.getFor(CollisionComponent.class);
    private final ComponentMapper<VelocityComponent> vm = ComponentMapper.getFor(VelocityComponent.class);
    private final Family floatingFamily;

    public FloatingCollisionSystem() {
        this.floatingFamily = Family.all(
            FloatingMovementComponent.class,
            TransformComponent.class,
            CollisionComponent.class,
            VelocityComponent.class
        ).get();
    }

    @Override
    public void update(float deltaTime) {
        ImmutableArray<Entity> floatingEntities = getEngine().getEntitiesFor(floatingFamily);
        for (int i = 0; i < floatingEntities.size(); i++) {
            for (int j = i + 1; j < floatingEntities.size(); j++) {
                resolveFloatingCollision(floatingEntities.get(i), floatingEntities.get(j));
            }
        }
    }

    private void resolveFloatingCollision(Entity first, Entity second) {
        FloatingMovementComponent firstMovement = fm.get(first);
        FloatingMovementComponent secondMovement = fm.get(second);
        VelocityComponent firstVelocity = vm.get(first);
        VelocityComponent secondVelocity = vm.get(second);

        if (!firstMovement.active || !secondMovement.active) {
            return;
        }

        TransformComponent firstTransform = tm.get(first);
        TransformComponent secondTransform = tm.get(second);
        CollisionComponent firstCollision = cm.get(first);
        CollisionComponent secondCollision = cm.get(second);

        Polygon firstPolygon = BoundsUtils.getWorldPolygon(
            firstTransform.x,
            firstTransform.y,
            firstCollision.localPolygon
        );
        Polygon secondPolygon = BoundsUtils.getWorldPolygon(
            secondTransform.x,
            secondTransform.y,
            secondCollision.localPolygon
        );

        if (!Intersector.overlapConvexPolygons(firstPolygon, secondPolygon)) {
            return;
        }

        CollisionNormal normal = separateFloatingEntities(
            firstMovement,
            firstTransform,
            firstPolygon.getBoundingRectangle(),
            secondMovement,
            secondTransform,
            secondPolygon.getBoundingRectangle()
        );
        bounceFloatingEntitiesAway(
            firstVelocity,
            firstMovement,
            secondVelocity,
            secondMovement,
            normal.x,
            normal.y
        );
    }

    private CollisionNormal separateFloatingEntities(
        FloatingMovementComponent firstMovement,
        TransformComponent firstTransform,
        Rectangle firstBounds,
        FloatingMovementComponent secondMovement,
        TransformComponent secondTransform,
        Rectangle secondBounds
    ) {
        float firstCenterX = firstBounds.x + firstBounds.width * 0.5f;
        float firstCenterY = firstBounds.y + firstBounds.height * 0.5f;
        float secondCenterX = secondBounds.x + secondBounds.width * 0.5f;
        float secondCenterY = secondBounds.y + secondBounds.height * 0.5f;
        float separation = Math.max(firstMovement.collisionSeparation, secondMovement.collisionSeparation);

        float overlapX = Math.min(
            firstBounds.x + firstBounds.width - secondBounds.x,
            secondBounds.x + secondBounds.width - firstBounds.x
        );
        float overlapY = Math.min(
            firstBounds.y + firstBounds.height - secondBounds.y,
            secondBounds.y + secondBounds.height - firstBounds.y
        );

        if (overlapX <= overlapY) {
            float normalX = secondCenterX >= firstCenterX ? 1f : -1f;
            float push = overlapX * 0.5f + separation;
            firstTransform.x -= normalX * push;
            secondTransform.x += normalX * push;
            return new CollisionNormal(normalX, 0f);
        }

        float normalY = secondCenterY >= firstCenterY ? 1f : -1f;
        float push = overlapY * 0.5f + separation;
        firstTransform.y -= normalY * push;
        secondTransform.y += normalY * push;
        return new CollisionNormal(0f, normalY);
    }

    private void bounceFloatingEntitiesAway(
        VelocityComponent firstVelocity,
        FloatingMovementComponent firstMovement,
        VelocityComponent secondVelocity,
        FloatingMovementComponent secondMovement,
        float normalX,
        float normalY
    ) {
        float firstSpeed = FloatingMotion.strengthenedSpeed(firstVelocity, firstMovement);
        float secondSpeed = FloatingMotion.strengthenedSpeed(secondVelocity, secondMovement);

        firstVelocity.vx = -normalX * firstSpeed;
        firstVelocity.vy = -normalY * firstSpeed;
        secondVelocity.vx = normalX * secondSpeed;
        secondVelocity.vy = normalY * secondSpeed;

        FloatingMotion.syncFromVelocity(firstMovement, firstVelocity, firstSpeed);
        FloatingMotion.syncFromVelocity(secondMovement, secondVelocity, secondSpeed);
    }

    private static class CollisionNormal {
        private final float x;
        private final float y;

        private CollisionNormal(float x, float y) {
            this.x = x;
            this.y = y;
        }
    }
}
