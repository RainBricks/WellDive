package com.WellDive.game;

import static com.WellDive.game.GameConfig.*;

import com.WellDive.assets.GameAssets;
import com.WellDive.ecs.components.*;
import com.WellDive.game.map.MapMetrics;
import com.WellDive.game.state.VisualState;
import com.WellDive.game.template.PlayerTemplate;
import com.WellDive.systems.MapSystem;
import com.WellDive.systems.ObjectLoader;
import com.WellDive.util.BoundsUtils;
import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.Entity;
import com.badlogic.gdx.maps.tiled.objects.TiledMapTileMapObject;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;

import java.util.Random;

public class EntityFactory {

    private final Engine engine;
    private final MapSystem mapSystem;

    public EntityFactory(Engine engine, MapSystem mapSystem) {
        this.engine = engine;
        this.mapSystem = mapSystem;
    }

    public Entity createPlayer(PlayerTemplate playerTemplate, Vector2 playerPosition) {
        Entity player = engine.createEntity();
        MapMetrics mapMetrics = mapSystem.getMapMetrics();


        VisualComponent vc = new VisualComponent();
        vc.standRightTemplate = playerTemplate.standRight;
        vc.standLeftTemplate = playerTemplate.standLeft;
        vc.walkRightTemplate = playerTemplate.walkRight;
        vc.walkLeftTemplate = playerTemplate.walkLeft;
        vc.airTemplate = playerTemplate.inAir;
        player.add(vc);

        HealthComponent hc = new HealthComponent();
        hc.maxHp = hc.hp = playerTemplate.hp;
        player.add(hc);

        ManaComponent mc = new ManaComponent();
        mc.maxMp = mc.mp = playerTemplate.mp;
        player.add(mc);

        PlayerComponent pc = new PlayerComponent();
        pc.coins = playerTemplate.coins;
        pc.airAttackUnlocked = false;
        player.add(pc);

        StateComponent sc = new StateComponent();
        sc.visualState = VisualState.IDLE;
        player.add(sc);

        // Physical
        TransformComponent tc = new TransformComponent();
        tc.x = playerPosition.x;
        tc.y = playerPosition.y;
        tc.setFacingLeft(false);
        player.add(tc);

        player.add(new VelocityComponent());
        player.add(new GravityComponent());

        JumpComponent jc = new JumpComponent();
        jc.jumpMaxHeight = mapMetrics.jumpMaxHeight;
        jc.jumpLaunchSpeed = mapMetrics.jumpLaunchSpeed;
        jc.jumpThrustAcceleration = mapMetrics.jumpThrustAcceleration;
        jc.maxJumpHoldTime = MAX_JUMP_HOLD_SECONDS;
        jc.jumpHoldSpeed = mapMetrics.tileHeight * JUMP_HOLD_SPEED_TILES;
        player.add(jc);

        // CollisionComponent for collision control
        CollisionComponent cc = new CollisionComponent();
        cc.width = playerTemplate.width;
        cc.height = playerTemplate.height;
        cc.localBounds = BoundsUtils.getCombinedLocalBounds(playerTemplate.standRight.getTile(), playerTemplate.width, playerTemplate.height);
        player.add(cc);

        // Hitbox for hit detection
        HitboxComponent hitbox = new HitboxComponent();
        hitbox.hitLocalBounds = cc.localBounds;
        player.add(hitbox);

        // Weapon
        WeaponComponent wc = new WeaponComponent();
        wc.attackInterval = FIRE_INTERVAL_SECONDS;
        wc.recoilForce = PLAYER_RECOIL_UPWARD_FORCE;
        player.add(wc);

        FirearmComponent fc = new FirearmComponent();
        fc.bulletTemplate = playerTemplate.bullet;
        fc.bulletSpeed = mapMetrics.bulletSpeed;
        fc.bulletMaxDist = mapMetrics.bulletMaxDistance;
        player.add(fc);

        engine.addEntity(player);
        return player;
    }

    public void createAnt(TiledMapTileMapObject enemyTemplate) {
        Entity ant = engine.createEntity();

        VisualComponent vc = new VisualComponent();
        vc.standRightTemplate = enemyTemplate;
        ant.add(vc);

        CollisionComponent cc = new CollisionComponent();
        cc.width = BoundsUtils.getObjectWidth(enemyTemplate);
        cc.height = BoundsUtils.getObjectHeight(enemyTemplate);

        Rectangle top = BoundsUtils.getNamedLocalBounds(enemyTemplate.getTile(), cc.width, cc.height, "top");
        Rectangle bottom = BoundsUtils.getNamedLocalBounds(enemyTemplate.getTile(), cc.width, cc.height, "bottom");

        cc.localBounds = bottom;
        ant.add(cc);

        // CollisionComponent keeps the terrain/physics bounds, while HitboxComponent
        // stores gameplay areas for contact damage, stomps, and bullet hits.
        HitboxComponent hitbox = new HitboxComponent();
        hitbox.bodyLocalBounds = bottom;
        hitbox.topLocalBounds = top;
        hitbox.hitLocalBounds = BoundsUtils.union(top, bottom);
        ant.add(hitbox);

        EnemyComponent enemy = new EnemyComponent();
        enemy.moveSpeed = mapSystem.getMapMetrics().enemyMoveSpeed;
        ant.add(enemy);

        TransformComponent tc = new TransformComponent();
        tc.x = enemyTemplate.getX();
        tc.y = enemyTemplate.getY();
        tc.setFacingLeft(enemyTemplate.isFlipHorizontally());
        ant.add(tc);

        HealthComponent hc = new HealthComponent();
        hc.hp = 1;
        hc.maxHp = 1;
        ant.add(hc);

        CoinComponent coic = new CoinComponent();
        coic.value = 5;
        ant.add(coic);

        ant.add(new VelocityComponent());
        ant.add(new GravityComponent());

        engine.addEntity(ant);
    }

    public void createBomb(TiledMapTileMapObject enemyTemplate) {
        Entity bomb = engine.createEntity();

        VisualComponent vc = new VisualComponent();
        vc.standRightTemplate = enemyTemplate;
        bomb.add(vc);

        CollisionComponent cc = new CollisionComponent();
        cc.width = BoundsUtils.getObjectWidth(enemyTemplate);
        cc.height = BoundsUtils.getObjectHeight(enemyTemplate);

        Rectangle body1 = BoundsUtils.getNamedLocalBounds(enemyTemplate.getTile(), cc.width, cc.height, "body1");
        Rectangle body2 = BoundsUtils.getNamedLocalBounds(enemyTemplate.getTile(), cc.width, cc.height, "body2");

        cc.localBounds = BoundsUtils.union(body1,body2);
        bomb.add(cc);

        HitboxComponent hitbox = new HitboxComponent();
        hitbox.bodyLocalBounds = body1;
        hitbox.topLocalBounds = body2;
        hitbox.hitLocalBounds = cc.localBounds;
        bomb.add(hitbox);

        Random random = new Random();
        EnemyComponent enemy = new EnemyComponent();
        enemy.moveSpeed = mapSystem.getMapMetrics().enemyMoveSpeed * (random.nextInt(10) + 10);// A random coefficient between 10 and 20
        bomb.add(enemy);

        TransformComponent tc = new TransformComponent();
        tc.x = enemyTemplate.getX();
        tc.y = enemyTemplate.getY();
        tc.setFacingLeft(true);// Facing left by default
        bomb.add(tc);

        bomb.add(new VelocityComponent());

        engine.addEntity(bomb);

    }

    public void createFireball(TiledMapTileMapObject enemyTemplate) {
        Entity fireball = engine.createEntity();

        VisualComponent vc = new VisualComponent();
        vc.standRightTemplate = enemyTemplate;
        fireball.add(vc);

        engine.addEntity(fireball);
    }

    public void createGem(TiledMapTileMapObject gemTemplate) {
        Entity gem = engine.createEntity();

        CollisionComponent cc = new CollisionComponent();
        cc.width = BoundsUtils.getObjectWidth(gemTemplate);
        cc.height = BoundsUtils.getObjectHeight(gemTemplate);
        cc.localBounds = BoundsUtils.getCombinedLocalBounds(gemTemplate.getTile(), cc.width, cc.height);
        gem.add(cc);

        CollectibleComponent collectible = new CollectibleComponent();
        gem.add(collectible);

        CoinComponent coic = new CoinComponent();
        coic.value = 1;
        gem.add(coic);

        TransformComponent tc = new TransformComponent();
        tc.x = gemTemplate.getX();
        tc.y = gemTemplate.getY();
        tc.setFacingLeft(gemTemplate.isFlipHorizontally());
        gem.add(tc);

        VisualComponent vc = new VisualComponent();
        vc.standRightTemplate = gemTemplate;
        gem.add(vc);

        engine.addEntity(gem);
    }
}
