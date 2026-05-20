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

public class AntFactory extends AbstractEntityFactory<EnemyTemplate> {

    public AntFactory(Engine engine, MapSystem mapSystem) {
        super(engine, mapSystem);
    }

    @Override
    public Entity create(EnemyTemplate template) {
        Entity ant = engine.createEntity();

        VisualComponent vc = new VisualComponent();
        vc.standRightTemplate = template.walkRight;
        vc.walkLeftTemplate = template.walkLeft;
        vc.walkRightTemplate = template.walkRight;
        ant.add(vc);

        StateComponent sc = new StateComponent();
        sc.visualState = VisualState.WALK;
        ant.add(sc);

        CollisionComponent cc = new CollisionComponent();
        cc.width = BoundsUtils.getObjectWidth(vc.walkLeftTemplate);
        cc.height = BoundsUtils.getObjectHeight(vc.walkLeftTemplate);

        Polygon top = BoundsUtils.getNamedLocalPolygon(vc.walkLeftTemplate.getTile(), cc.width, cc.height, "top");
        Polygon bottom = BoundsUtils.getNamedLocalPolygon(vc.walkLeftTemplate.getTile(), cc.width, cc.height, "bottom");

        if (bottom == null) bottom = BoundsUtils.createRectanglePolygon(0, 0,cc.width, cc.height);
        if (top == null) top = BoundsUtils.createRectanglePolygon(0, cc.height * 0.55f, cc.width, cc.height * 0.45f);

        cc.localPolygon = bottom;
        ant.add(cc);

        HitboxComponent hitbox = new HitboxComponent();
        hitbox.bodyLocalPolygon = bottom;
        hitbox.topLocalPolygon = top;
        hitbox.hitLocalPolygon = BoundsUtils.getBoundingBoxPolygon(top, bottom);
        ant.add(hitbox);

        EnemyComponent enemy = new EnemyComponent();
        enemy.moveSpeed = mapSystem.getMapMetrics().tileHeight()*ENEMY_MOVE_SPEED_TILES;
        ant.add(enemy);

        TransformComponent tc = new TransformComponent();
        tc.x = vc.walkLeftTemplate.getX();
        tc.y = vc.walkLeftTemplate.getY();
        tc.setFacingLeft(true);
        ant.add(tc);

        HealthComponent hc = new HealthComponent();
        hc.hp = hc.maxHp = template.hp;
        ant.add(hc);

        CoinComponent coic = new CoinComponent();
        coic.value = template.coins;
        ant.add(coic);

        ant.add(new VelocityComponent());
        ant.add(new GravityComponent());
        ant.add(new RegularAIComponent());

        engine.addEntity(ant);
        return ant;
    }
}
