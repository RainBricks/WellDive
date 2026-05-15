package com.WellDive.game;

import static com.WellDive.game.GameConfig.*;

import com.WellDive.ecs.components.*;
import com.WellDive.game.map.MapMetrics;
import com.WellDive.game.state.VisualState;
import com.WellDive.game.template.BowserTemplate;
import com.WellDive.game.template.EnemyTemplate;
import com.WellDive.game.template.PlayerTemplate;
import com.WellDive.systems.MapSystem;
import com.WellDive.util.BoundsUtils;
import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.Entity;
import com.badlogic.gdx.maps.tiled.objects.TiledMapTileMapObject;
import com.badlogic.gdx.math.Polygon;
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
        cc.localPolygon = BoundsUtils.getNamedLocalPolygon(playerTemplate.standRight.getTile(), playerTemplate.width, playerTemplate.height,"cb");
        player.add(cc);

        // Hitbox for hit detection
        HitboxComponent hitbox = new HitboxComponent();
        hitbox.hitLocalPolygon = cc.localPolygon;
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

    public void createAnt(EnemyTemplate enemyTemplate) {
        Entity ant = engine.createEntity();

        VisualComponent vc = new VisualComponent();
        vc.standRightTemplate = enemyTemplate.walkRight;
        vc.walkLeftTemplate = enemyTemplate.walkLeft;
        vc.walkRightTemplate = enemyTemplate.walkRight;
        ant.add(vc);

        StateComponent sc = new StateComponent();
        sc.visualState = VisualState.WALK;
        ant.add(sc);

        CollisionComponent cc = new CollisionComponent();
        cc.width = BoundsUtils.getObjectWidth(vc.walkLeftTemplate);
        cc.height = BoundsUtils.getObjectHeight(vc.walkLeftTemplate);

        Polygon top = BoundsUtils.getNamedLocalPolygon(vc.walkLeftTemplate.getTile(), cc.width, cc.height, "top");
        Polygon bottom = BoundsUtils.getNamedLocalPolygon(vc.walkLeftTemplate.getTile(), cc.width, cc.height, "bottom");

        if (bottom == null) {
            bottom = BoundsUtils.getCombinedLocalPolygon(vc.walkLeftTemplate.getTile(), cc.width, cc.height);
        }
        if (top == null) {
            top = BoundsUtils.createRectanglePolygon(0, cc.height * 0.55f, cc.width, cc.height * 0.45f);
        }

        cc.localPolygon = bottom;
        ant.add(cc);

        // CollisionComponent keeps the terrain/physics bounds, while HitboxComponent
        // stores gameplay areas for contact damage, stomps, and bullet hits.
        HitboxComponent hitbox = new HitboxComponent();
        hitbox.bodyLocalPolygon = bottom;
        hitbox.topLocalPolygon = top;
        hitbox.hitLocalPolygon = BoundsUtils.getBoundingBoxPolygon(top, bottom);
        ant.add(hitbox);

        EnemyComponent enemy = new EnemyComponent();
        enemy.moveSpeed = mapSystem.getMapMetrics().enemyMoveSpeed;
        ant.add(enemy);

        TransformComponent tc = new TransformComponent();
        tc.x = vc.walkLeftTemplate.getX();
        tc.y = vc.walkLeftTemplate.getY();
        tc.setFacingLeft(true);// Facing left by default
        ant.add(tc);

        HealthComponent hc = new HealthComponent();
        hc.hp = enemyTemplate.hp;
        hc.maxHp = hc.hp;
        ant.add(hc);

        CoinComponent coic = new CoinComponent();
        coic.value = enemyTemplate.coins;
        ant.add(coic);

        ant.add(new VelocityComponent());
        ant.add(new GravityComponent());
        ant.add(new RegularAIComponent());

        engine.addEntity(ant);
    }

    public void createBomb(EnemyTemplate enemyTemplate) {
        Entity bomb = engine.createEntity();

        VisualComponent vc = new VisualComponent();
        vc.standRightTemplate = enemyTemplate.walkRight;
        vc.walkLeftTemplate = enemyTemplate.walkLeft;
        vc.walkRightTemplate = enemyTemplate.walkRight;
        bomb.add(vc);

        StateComponent sc = new StateComponent();
        sc.visualState = VisualState.WALK;
        bomb.add(sc);

        CollisionComponent cc = new CollisionComponent();
        cc.width = BoundsUtils.getObjectWidth(vc.walkLeftTemplate);
        cc.height = BoundsUtils.getObjectHeight(vc.walkLeftTemplate);

        Polygon body1 = BoundsUtils.getNamedLocalPolygon(vc.walkLeftTemplate.getTile(), cc.width, cc.height, "body1");
        Polygon body2 = BoundsUtils.getNamedLocalPolygon(vc.walkLeftTemplate.getTile(), cc.width, cc.height, "body2");

        if (body1 == null) body1 = BoundsUtils.getCombinedLocalPolygon(vc.walkLeftTemplate.getTile(), cc.width, cc.height);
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
        enemy.moveSpeed = mapSystem.getMapMetrics().enemyMoveSpeed * (random.nextInt(10) + 10);// A random coefficient between 10 and 20
        bomb.add(enemy);

        TransformComponent tc = new TransformComponent();
        tc.x = vc.walkLeftTemplate.getX();
        tc.y = vc.walkLeftTemplate.getY();
        tc.setFacingLeft(true);// Facing left by default
        bomb.add(tc);

        bomb.add(new VelocityComponent());
        bomb.add(new RegularAIComponent());

        engine.addEntity(bomb);

    }

    public void createFireball(TiledMapTileMapObject enemyTemplate) {
        Entity fireball = engine.createEntity();

        VisualComponent vc = new VisualComponent();
        vc.standRightTemplate = enemyTemplate;
        fireball.add(vc);

        CollisionComponent cc = new CollisionComponent();
        cc.width = BoundsUtils.getObjectWidth(enemyTemplate);
        cc.height = BoundsUtils.getObjectHeight(enemyTemplate);
        cc.localPolygon = BoundsUtils.getCombinedLocalPolygon(enemyTemplate.getTile(), cc.width, cc.height);
        fireball.add(cc);

        HitboxComponent hitbox = new HitboxComponent();
        hitbox.hitLocalPolygon = cc.localPolygon;
        hitbox.bodyLocalPolygon = cc.localPolygon;
        fireball.add(hitbox);

        EnemyComponent enemy = new EnemyComponent();
        enemy.moveSpeed = 0;// It won't be affected by enemyAISystem
        fireball.add(enemy);

        TransformComponent tc = new TransformComponent();
        tc.x = enemyTemplate.getX();
        tc.y = enemyTemplate.getY();
        tc.setFacingLeft(true);
        fireball.add(tc);

        fireball.add(new VelocityComponent());
        fireball.add(new FireballComponent());
        fireball.add(new FloatingMovementComponent());

        engine.addEntity(fireball);
    }

    public void createBowser(BowserTemplate bowserTemplate,Runnable deathStrategy) {
        if (bowserTemplate == null) return;
        Entity bowser = engine.createEntity();

        VisualComponent vc = new VisualComponent();
        vc.standLeftTemplate = bowserTemplate.stand;
        vc.walkLeftTemplate = bowserTemplate.walkLeft;
        vc.walkRightTemplate = bowserTemplate.walkRight;
        vc.attackTemplate = bowserTemplate.attack;
        bowser.add(vc);

        CollisionComponent cc = new CollisionComponent();
        cc.width = BoundsUtils.getObjectWidth(bowserTemplate.stand);
        cc.height = BoundsUtils.getObjectHeight(bowserTemplate.stand);
        cc.localPolygon = BoundsUtils.getCombinedLocalPolygon(bowserTemplate.stand.getTile(), cc.width, cc.height);
        bowser.add(cc);

        HitboxComponent hitbox = new HitboxComponent();
        hitbox.bodyLocalPolygon = cc.localPolygon;
        hitbox.hitLocalPolygon = cc.localPolygon;
        bowser.add(hitbox);

        EnemyComponent enemy = new EnemyComponent();
        enemy.moveSpeed = mapSystem.getMapMetrics().enemyMoveSpeed;
        enemy.deathStrategy = deathStrategy;
        bowser.add(enemy);

        TransformComponent tc = new TransformComponent();
        tc.x = bowserTemplate.stand.getX();
        tc.y = bowserTemplate.stand.getY();
        tc.setFacingLeft(true);
        bowser.add(tc);

        HealthComponent hc = new HealthComponent();
        hc.hp = bowserTemplate.hp;
        hc.maxHp = bowserTemplate.hp;
        bowser.add(hc);

        CoinComponent coic = new CoinComponent();
        coic.value = bowserTemplate.coins;
        bowser.add(coic);

        bowser.add(new VelocityComponent());
        bowser.add(new GravityComponent());
        bowser.add(new BowserComponent());
        bowser.add(new HitBlinkComponent());

        StateComponent sc = new StateComponent();
        sc.visualState = VisualState.WALK;
        bowser.add(sc);

        engine.addEntity(bowser);
    }

    public void createGem(TiledMapTileMapObject gemTemplate) {
        Entity gem = engine.createEntity();

        CollisionComponent cc = new CollisionComponent();
        cc.width = BoundsUtils.getObjectWidth(gemTemplate);
        cc.height = BoundsUtils.getObjectHeight(gemTemplate);
        cc.localPolygon = BoundsUtils.getCombinedLocalPolygon(gemTemplate.getTile(), cc.width, cc.height);
        gem.add(cc);

        CollectibleComponent collectible = new CollectibleComponent();
        gem.add(collectible);

        CoinComponent coic = new CoinComponent();
        coic.value = BoundsUtils.getIntProperty(gemTemplate, "value", 1);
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
