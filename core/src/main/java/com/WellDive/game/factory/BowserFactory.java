package com.WellDive.game.factory;

import com.WellDive.ecs.components.*;
import com.WellDive.game.GameConfig;
import com.WellDive.game.factory.params.BowserParams;
import com.WellDive.game.state.VisualState;
import com.WellDive.systems.MapSystem;
import com.WellDive.util.BoundsUtils;
import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.Entity;

public class BowserFactory extends AbstractEntityFactory<BowserParams> {

    public BowserFactory(Engine engine, MapSystem mapSystem) {
        super(engine, mapSystem);
    }

    @Override
    public Entity create(BowserParams params) {
        if (params.template() == null) return null;

        Entity bowser = engine.createEntity();

        VisualComponent vc = new VisualComponent();
        vc.standLeftTemplate = params.template().stand;
        vc.walkLeftTemplate = params.template().walkLeft;
        vc.walkRightTemplate = params.template().walkRight;
        vc.attackTemplate = params.template().attack;
        bowser.add(vc);

        CollisionComponent cc = new CollisionComponent();
        cc.width = BoundsUtils.getObjectWidth(params.template().stand);
        cc.height = BoundsUtils.getObjectHeight(params.template().stand);
        cc.localPolygon = BoundsUtils.getNamedLocalPolygon(params.template().stand.getTile(), cc.width, cc.height,"cb");
        bowser.add(cc);

        HitboxComponent hitbox = new HitboxComponent();
        hitbox.bodyLocalPolygon = cc.localPolygon;
        hitbox.hitLocalPolygon = cc.localPolygon;
        bowser.add(hitbox);

        EnemyComponent enemy = new EnemyComponent();
        enemy.moveSpeed = mapSystem.getMapMetrics().tileHeight() * GameConfig.ENEMY_MOVE_SPEED_TILES;
        enemy.deathStrategy = params.deathStrategy();
        bowser.add(enemy);

        TransformComponent tc = new TransformComponent();
        tc.x = params.template().stand.getX();
        tc.y = params.template().stand.getY();
        tc.setFacingLeft(true);
        bowser.add(tc);

        HealthComponent hc = new HealthComponent();
        hc.hp = hc.maxHp = params.template().hp;
        hc.isHealthVisible = true;
        bowser.add(hc);

        CoinComponent coic = new CoinComponent();
        coic.value = params.template().coins;
        bowser.add(coic);

        bowser.add(new VelocityComponent());
        bowser.add(new GravityComponent());
        bowser.add(new BowserComponent());
        bowser.add(new HitBlinkComponent());

        StateComponent sc = new StateComponent();
        sc.visualState = VisualState.WALK;
        bowser.add(sc);

        engine.addEntity(bowser);
        return bowser;
    }
}
