package com.WellDive.ecs.systems.weapon;

import static com.WellDive.game.GameConfig.BULLET_SPAWN_OFFSET;

import com.WellDive.ecs.components.*;
import com.WellDive.ecs.components.types.Attacker;
import com.WellDive.util.BoundsUtils;
import com.badlogic.ashley.core.ComponentMapper;
import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.Entity;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.math.Polygon;
import com.badlogic.gdx.math.Rectangle;

public class FirearmAttackStrategy implements AttackStrategy {
    private static final String TAG = "FirearmAttackStrategy";

    private final ComponentMapper<WeaponComponent> wm = ComponentMapper.getFor(WeaponComponent.class);
    private final ComponentMapper<FirearmComponent> fm = ComponentMapper.getFor(FirearmComponent.class);
    private final ComponentMapper<TransformComponent> tm = ComponentMapper.getFor(TransformComponent.class);
    private final ComponentMapper<VelocityComponent> vm = ComponentMapper.getFor(VelocityComponent.class);
    private final ComponentMapper<CollisionComponent> cm = ComponentMapper.getFor(CollisionComponent.class);
    private final ComponentMapper<ManaComponent> mam = ComponentMapper.getFor(ManaComponent.class);

    @Override
    public void execute(Entity shooter, Engine engine) {
        WeaponComponent weapon = wm.get(shooter);
        FirearmComponent firearm = fm.get(shooter);
        TransformComponent st = tm.get(shooter);
        CollisionComponent sc = cm.get(shooter);
        VelocityComponent sv = vm.get(shooter);
        ManaComponent mana = mam.get(shooter);

        if(firearm == null) {
            Gdx.app.error(TAG, "No FirearmComponent");
            return;
        }
        if (mana != null) {
            mana.mp--;
            if(mana.mp < 0){
                mana.mp = 0;
                return;
            }
        }


        Polygon pPoly = BoundsUtils.getWorldPolygon(st.x, st.y, sc.localPolygon);
        Rectangle pBounds = pPoly.getBoundingRectangle();


        float bulletTextureWidth = firearm.bulletTemplate.getTile().getTextureRegion().getRegionWidth();
        float bulletTextureHeight = firearm.bulletTemplate.getTile().getTextureRegion().getRegionHeight();


        Polygon bulletLocalPoly = BoundsUtils.getNamedLocalPolygon(firearm.bulletTemplate.getTile(), bulletTextureWidth, bulletTextureHeight, "cb");
        Rectangle bulletPolyBounds = bulletLocalPoly.getBoundingRectangle();


        float playerCenterX = pBounds.x + pBounds.width * 0.5f;


        float spawnX = playerCenterX - (bulletPolyBounds.x + bulletPolyBounds.width * 0.5f);


        float spawnY = pBounds.y - bulletTextureHeight - BULLET_SPAWN_OFFSET;

        // Create Bullet Entity
        Entity bullet = engine.createEntity();

        AttackComponent bc = new AttackComponent();
        bc.maxDistance = firearm.bulletMaxDist;
        bc.owner = weapon.attacker;
        bullet.add(bc);

        TransformComponent btc = new TransformComponent();
        btc.x = spawnX;
        btc.y = spawnY;
        bullet.add(btc);

        VelocityComponent bvc = new VelocityComponent();
        bvc.vy = -firearm.bulletSpeed;
        bullet.add(bvc);

        CollisionComponent bcc = new CollisionComponent();

        bcc.width = bulletTextureWidth;
        bcc.height = bulletTextureHeight;

        bcc.localPolygon = bulletLocalPoly;
        bullet.add(bcc);

        VisualComponent bvic = new VisualComponent();
        bvic.standRightTemplate = firearm.bulletTemplate;
        bullet.add(bvic);

        engine.addEntity(bullet);

        // Apply recoil force (upward)
        sv.vy = weapon.recoilForce;

        // Cool down timer
        weapon.cooldownRemaining = weapon.attackInterval;

        Gdx.app.log(TAG, weapon.attacker.name() + " fired a gun!");

    }
}
