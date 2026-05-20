package com.WellDive.game.factory;

import static com.WellDive.game.GameConfig.ENEMY_MOVE_SPEED_TILES;

import com.WellDive.ecs.components.*;
import com.WellDive.game.state.VisualState;
import com.WellDive.game.template.EnemyTemplate;
import com.WellDive.systems.MapSystem;
import com.WellDive.util.BoundsUtils;
import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.Entity;
import com.badlogic.gdx.math.Polygon;

import java.util.Random;

public class BombFactory extends AbstractEntityFactory<EnemyTemplate> {

    public BombFactory(Engine engine, MapSystem mapSystem) {
        super(engine, mapSystem);
    }

    @Override
    public Entity create(EnemyTemplate template) {
        Entity bomb = engine.createEntity();

        VisualComponent vc = new VisualComponent();
        vc.standRightTemplate = template.walkRight;
        vc.walkLeftTemplate = template.walkLeft;
        vc.walkRightTemplate = template.walkRight;
        bomb.add(vc);

        StateComponent sc = new StateComponent();
        sc.visualState = VisualState.WALK;
        bomb.add(sc);

        CollisionComponent cc = new CollisionComponent();
        cc.width = BoundsUtils.getObjectWidth(vc.walkLeftTemplate);
        cc.height = BoundsUtils.getObjectHeight(vc.walkLeftTemplate);

        Polygon body1 = BoundsUtils.getNamedLocalPolygon(vc.walkLeftTemplate.getTile(), cc.width, cc.height, "body1");
        Polygon body2 = BoundsUtils.getNamedLocalPolygon(vc.walkLeftTemplate.getTile(), cc.width, cc.height, "body2");

        if (body1 == null) body1 = BoundsUtils.createRectanglePolygon(0,0, cc.width, cc.height);
        if (body2 == null) body2 = BoundsUtils.createRectanglePolygon(0, cc.height * 0.55f, cc.width, cc.height * 0.45f);

        cc.localPolygon = BoundsUtils.getBoundingBoxPolygon(body1, body2);
        bomb.add(cc);

        HitboxComponent hitbox = new HitboxComponent();
        hitbox.bodyLocalPolygon = body1;
        hitbox.topLocalPolygon = body2;
        hitbox.hitLocalPolygon = cc.localPolygon;
        bomb.add(hitbox);

        Random random = new Random();
        EnemyComponent enemy = new EnemyComponent();
        // A random coefficient between 10 and 20
        enemy.moveSpeed = mapSystem.getMapMetrics().tileHeight() * ENEMY_MOVE_SPEED_TILES * (random.nextInt(10) + 10);
        bomb.add(enemy);

        TransformComponent tc = new TransformComponent();
        tc.x = vc.walkLeftTemplate.getX();
        tc.y = vc.walkLeftTemplate.getY();
        tc.setFacingLeft(true); // Facing left by default
        bomb.add(tc);

        bomb.add(new VelocityComponent());
        bomb.add(new RegularAIComponent());

        engine.addEntity(bomb);
        return bomb;
    }
}
