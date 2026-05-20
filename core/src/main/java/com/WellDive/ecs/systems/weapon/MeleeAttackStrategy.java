package com.WellDive.ecs.systems.weapon;

import com.WellDive.ecs.components.*;
import com.WellDive.ecs.components.types.Attacker;
import com.WellDive.util.BoundsUtils;
import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.ComponentMapper;
import com.badlogic.gdx.Gdx;


public class MeleeAttackStrategy implements AttackStrategy {
    private final String TAG = "MeleeAttackStrategy";
    private final ComponentMapper<TransformComponent> tm = ComponentMapper.getFor(TransformComponent.class);
    private final ComponentMapper<CollisionComponent> cm = ComponentMapper.getFor(CollisionComponent.class);
    private final ComponentMapper<WeaponComponent> wm = ComponentMapper.getFor(WeaponComponent.class);
    private final ComponentMapper<MeleeWeaponComponent> mm = ComponentMapper.getFor(MeleeWeaponComponent.class);
    private final ComponentMapper<VelocityComponent> vm = ComponentMapper.getFor(VelocityComponent.class);
    private final ComponentMapper<ManaComponent> mam = ComponentMapper.getFor(ManaComponent.class);

    @Override
    public void execute(Entity shooter, Engine engine) {
        TransformComponent shooterTrans = tm.get(shooter);
        CollisionComponent shooterCol = cm.get(shooter);
        WeaponComponent weapon = wm.get(shooter);
        MeleeWeaponComponent melee = mm.get(shooter);
        VelocityComponent sv = vm.get(shooter);
        ManaComponent mana = mam.get(shooter);

        if(melee == null){
            Gdx.app.error(TAG, "No MeleeWeaponComponent");
            return;
        }
        if (mana != null) {
            mana.mp-=2;
            if(mana.mp < 0){
                mana.mp = 0;
                return;
            }
        }

        Entity slashEntity = engine.createEntity();

        float slashWidth = 60f;
        float slashHeight = 20f;

        TransformComponent tc = new TransformComponent();
        tc.x = shooterTrans.x + (shooterCol.width / 2) - (slashWidth / 2);
        tc.y = shooterTrans.y - slashHeight;
        slashEntity.add(tc);

        CollisionComponent cc = new CollisionComponent();
        cc.width = slashWidth;
        cc.height = slashHeight;
        cc.localPolygon = BoundsUtils.getNamedLocalPolygon(melee.swordKeeTemplate.getTile(), slashWidth, slashHeight, "cb");
        slashEntity.add(cc);
        if(cc.localPolygon == null){
            Gdx.app.error(TAG, "No local polygon");
        }

        VisualComponent vc = new VisualComponent();
        vc.standRightTemplate = melee.swordKeeTemplate;
        slashEntity.add(vc);

        AttackComponent ac = new AttackComponent();
        ac.owner = weapon.attacker;
        ac.maxDistance = melee.swordKeeMaxDist;
        ac.ignoreTerrain = true;
        ac.destroyOnHit = false;
        ac.damage = 2;
        slashEntity.add(ac);

        VelocityComponent vc2 = new VelocityComponent();
        vc2.vx = melee.swordKeeSpeedX;
        vc2.vy = melee.swordKeeSpeedY;
        slashEntity.add(vc2);

        engine.addEntity(slashEntity);


        // Apply recoil force (upward)
        sv.vy = weapon.recoilForce;

        // Cool down timer
        weapon.cooldownRemaining = weapon.attackInterval * 4;

        Gdx.app.log(TAG, weapon.attacker.name() + " swung the sword!");

    }
}
