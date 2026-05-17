package com.WellDive.ecs.systems;

import com.WellDive.ecs.components.*;
import com.WellDive.ecs.components.types.BulletOwner;
import com.WellDive.storage.UserDataManager;
import com.WellDive.util.BoundsUtils;
import com.badlogic.ashley.core.ComponentMapper;
import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.Family;
import com.badlogic.ashley.systems.IteratingSystem;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.math.Polygon;
import com.badlogic.gdx.math.Rectangle;

import static com.WellDive.game.GameConfig.BULLET_SPAWN_OFFSET;

/**
 * Enhanced system responsible for weapon firing logic, handling both ranged and shared properties.
 */
public class WeaponSystem extends IteratingSystem {
    private static final String TAG = "WeaponSystem";

    private final ComponentMapper<WeaponComponent> wm = ComponentMapper.getFor(WeaponComponent.class);
    private final ComponentMapper<FirearmComponent> fm = ComponentMapper.getFor(FirearmComponent.class);
    private final ComponentMapper<TransformComponent> tm = ComponentMapper.getFor(TransformComponent.class);
    private final ComponentMapper<VelocityComponent> vm = ComponentMapper.getFor(VelocityComponent.class);
    private final ComponentMapper<CollisionComponent> cm = ComponentMapper.getFor(CollisionComponent.class);
    private final ComponentMapper<PlayerComponent> pm = ComponentMapper.getFor(PlayerComponent.class);
    private final ComponentMapper<ManaComponent> mm = ComponentMapper.getFor(ManaComponent.class);

    public WeaponSystem() {
        super(Family.all(WeaponComponent.class, TransformComponent.class, VelocityComponent.class, CollisionComponent.class).get());
    }

    @Override
    protected void processEntity(Entity entity, float deltaTime) {
        WeaponComponent weapon = wm.get(entity);
        PlayerComponent player = pm.get(entity);
        ManaComponent playerMana = mm.get(entity);


        // Handle Attack Request
        if (weapon.wantsToAttack) {
            if (weapon.cooldownRemaining <= 0 && (playerMana == null || playerMana.mp > 0)) {

                // Route based on specific weapon components
                if (fm.has(entity)) {
                    if (player != null) {
                        player.stompKillStreak = 0;
                    }
                    fireGun(entity, weapon, fm.get(entity), player);

                    // Vibration
                    if(UserDataManager.getUserDataManager().isVibration()){
                        Gdx.input.vibrate(100);
                    }

                } else {
                    Gdx.app.log(TAG, "Entity wants to attack but has no specific weapon component!");
                }

                weapon.cooldownRemaining = weapon.attackInterval;
                if (playerMana != null) playerMana.mp--;
            }
            // Reset trigger
            weapon.wantsToAttack = false;
        }
    }

    private void fireGun(Entity shooter, WeaponComponent weapon, FirearmComponent firearm, PlayerComponent player) {
        TransformComponent st = tm.get(shooter);
        CollisionComponent sc = cm.get(shooter);
        VelocityComponent sv = vm.get(shooter);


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
        Entity bullet = getEngine().createEntity();

        BulletComponent bc = new BulletComponent();
        bc.maxDistance = firearm.bulletMaxDist;
        bc.owner = (player != null) ? BulletOwner.PLAYER : BulletOwner.NORMALENEMY;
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

        getEngine().addEntity(bullet);

        // Apply recoil force (upward)
        sv.vy = weapon.recoilForce;

        Gdx.app.log(TAG, (player != null ? "Player" : "Entity") + " fired a gun!");
    }
}
