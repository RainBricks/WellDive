package com.WellDive.game.factory;

import com.WellDive.ecs.components.*;
import com.WellDive.systems.MapSystem;
import com.WellDive.util.BoundsUtils;
import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.Entity;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.maps.tiled.objects.TiledMapTileMapObject;

public class FireballFactory extends AbstractEntityFactory<TiledMapTileMapObject> {

    public FireballFactory(Engine engine, MapSystem mapSystem) {
        super(engine, mapSystem);
    }

    @Override
    public Entity create(TiledMapTileMapObject template) {
        Entity fireball = engine.createEntity();

        VisualComponent vc = new VisualComponent();
        vc.standRightTemplate = template;
        fireball.add(vc);

        CollisionComponent cc = new CollisionComponent();
        cc.width = BoundsUtils.getObjectWidth(template);
        cc.height = BoundsUtils.getObjectHeight(template);
        cc.localPolygon = BoundsUtils.getNamedLocalPolygon(template.getTile(), cc.width, cc.height, null);
        fireball.add(cc);

        HitboxComponent hitbox = new HitboxComponent();
        hitbox.hitLocalPolygon = cc.localPolygon;
        hitbox.bodyLocalPolygon = cc.localPolygon;
        fireball.add(hitbox);

        EnemyComponent enemy = new EnemyComponent();
        enemy.moveSpeed = 0; // It won't be affected by enemyAISystem
        enemy.disposeAfterDamage = true;
        fireball.add(enemy);

        TransformComponent tc = new TransformComponent();
        tc.x = template.getX();
        tc.y = template.getY();
        tc.setFacingLeft(true);
        fireball.add(tc);

        fireball.add(new VelocityComponent());
        fireball.add(new FireballComponent());
        fireball.add(new FloatingMovementComponent());

        engine.addEntity(fireball);
        return fireball;
    }
}
