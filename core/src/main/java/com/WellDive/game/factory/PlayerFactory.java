package com.WellDive.game.factory;

import static com.WellDive.game.GameConfig.*;
import com.WellDive.ecs.components.*;
import com.WellDive.ecs.components.types.Attacker;
import com.WellDive.game.GameConfig;
import com.WellDive.game.factory.params.PlayerParams;
import com.WellDive.game.map.MapMetrics;
import com.WellDive.game.state.VisualState;
import com.WellDive.systems.MapSystem;
import com.WellDive.util.BoundsUtils;
import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.Entity;

public class PlayerFactory extends AbstractEntityFactory<PlayerParams> {

    public PlayerFactory(Engine engine, MapSystem mapSystem) {
        super(engine, mapSystem);
    }

    @Override
    public Entity create(PlayerParams params) {
        Entity player = engine.createEntity();
        MapMetrics mapMetrics = mapSystem.getMapMetrics();

        VisualComponent vc = new VisualComponent();
        vc.standRightTemplate = params.template().standRight;
        vc.standLeftTemplate = params.template().standLeft;
        vc.walkRightTemplate = params.template().walkRight;
        vc.walkLeftTemplate = params.template().walkLeft;
        vc.airTemplate = params.template().inAir;
        player.add(vc);

        HealthComponent hc = new HealthComponent();
        hc.maxHp = hc.hp = params.template().hp;
        player.add(hc);

        ManaComponent mc = new ManaComponent();
        mc.maxMp = mc.mp = params.template().mp;
        player.add(mc);

        PlayerComponent pc = new PlayerComponent();
        pc.coins = params.template().coins;
        pc.airAttackUnlocked = false;
        player.add(pc);

        StateComponent sc = new StateComponent();
        sc.visualState = VisualState.IDLE;
        player.add(sc);

        TransformComponent tc = new TransformComponent();
        tc.x = params.position().x;
        tc.y = params.position().y;
        tc.setFacingLeft(false);
        player.add(tc);

        player.add(new VelocityComponent());
        player.add(new GravityComponent());

        JumpComponent jc = new JumpComponent();
        jc.jumpMaxHeight = mapMetrics.tileHeight() * JUMP_HEIGHT_TILES;
        jc.jumpLaunchSpeed = mapMetrics.tileHeight() * GameConfig.JUMP_LAUNCH_SPEED_TILES;
        jc.jumpThrustAcceleration = mapMetrics.tileHeight() * GameConfig.JUMP_THRUST_ACCELERATION_TILES;
        jc.maxJumpHoldTime = MAX_JUMP_HOLD_SECONDS;
        jc.jumpHoldSpeed = mapMetrics.tileHeight() * JUMP_HOLD_SPEED_TILES;
        player.add(jc);

        CollisionComponent cc = new CollisionComponent();
        cc.width = params.template().width;
        cc.height = params.template().height;
        cc.localPolygon = BoundsUtils.getNamedLocalPolygon(params.template().standRight.getTile(), params.template().width, params.template().height,"cb");
        player.add(cc);

        HitboxComponent hitbox = new HitboxComponent();
        hitbox.hitLocalPolygon = cc.localPolygon;
        player.add(hitbox);

        WeaponComponent wc = new WeaponComponent();
        wc.attackInterval = FIRE_INTERVAL_SECONDS;
        wc.recoilForce = PLAYER_RECOIL_UPWARD_FORCE;
        wc.attacker = Attacker.PLAYER;
        player.add(wc);

        FirearmComponent fc = new FirearmComponent();
        fc.bulletTemplate = params.template().bullet;
        fc.bulletSpeed = mapMetrics.tileHeight() * BULLET_SPEED_TILES;
        fc.bulletMaxDist = mapMetrics.tileHeight() * BULLET_MAX_DISTANCE_TILES;
        player.add(fc);

        MeleeWeaponComponent mw = new MeleeWeaponComponent();
        mw.swordKeeTemplate = params.template().swordKee;
        mw.swordKeeSpeedY = -mapMetrics.tileHeight() * SWORD_KEE_SPEED_TILES;
        mw.swordKeeMaxDist = mapMetrics.tileHeight() * SWORD_KEE_MAX_DISTANCE_TILES;
        player.add(mw);

        engine.addEntity(player);
        return player;
    }
}
