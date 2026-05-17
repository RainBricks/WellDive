package com.WellDive.game.factory;

import com.WellDive.ecs.components.*;
import com.WellDive.game.factory.AbstractEntityFactory;
import com.WellDive.systems.MapSystem;
import com.WellDive.util.BoundsUtils;
import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.Entity;
import com.badlogic.gdx.maps.tiled.objects.TiledMapTileMapObject;

public class GemFactory extends AbstractEntityFactory<TiledMapTileMapObject> {

    public GemFactory(Engine engine, MapSystem mapSystem) {
        super(engine, mapSystem);
    }

    @Override
    public Entity create(TiledMapTileMapObject template) {
        Entity gem = engine.createEntity();

        CollisionComponent cc = new CollisionComponent();
        cc.width = BoundsUtils.getObjectWidth(template);
        cc.height = BoundsUtils.getObjectHeight(template);
        cc.localPolygon = BoundsUtils.getCombinedLocalPolygon(template.getTile(), cc.width, cc.height);
        gem.add(cc);

        CollectibleComponent collectible = new CollectibleComponent();
        gem.add(collectible);

        CoinComponent coic = new CoinComponent();
        coic.value = BoundsUtils.getIntProperty(template, "value", 1);
        gem.add(coic);

        TransformComponent tc = new TransformComponent();
        tc.x = template.getX();
        tc.y = template.getY();
        tc.setFacingLeft(template.isFlipHorizontally());
        gem.add(tc);

        VisualComponent vc = new VisualComponent();
        vc.standRightTemplate = template;
        gem.add(vc);

        engine.addEntity(gem);
        return gem;
    }
}
