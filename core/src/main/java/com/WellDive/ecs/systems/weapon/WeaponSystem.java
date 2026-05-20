package com.WellDive.ecs.systems.weapon;

import com.WellDive.ecs.components.*;

import com.WellDive.ecs.components.types.WeaponType;
import com.WellDive.storage.UserDataManager;
import com.WellDive.ui.PlayerUI;
import com.badlogic.ashley.core.ComponentMapper;
import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.Family;
import com.badlogic.ashley.systems.IteratingSystem;
import com.badlogic.gdx.Gdx;

import java.util.EnumMap;
import java.util.Map;

public class WeaponSystem extends IteratingSystem {
    private static final String TAG = "WeaponSystem";

    private final ComponentMapper<WeaponComponent> wm = ComponentMapper.getFor(WeaponComponent.class);
    private final ComponentMapper<PlayerComponent> pm = ComponentMapper.getFor(PlayerComponent.class);
    private final ComponentMapper<ManaComponent> mm = ComponentMapper.getFor(ManaComponent.class);

    private final Map<WeaponType, AttackStrategy> strategyMap;
    private final PlayerUI touchControl;

    public WeaponSystem(PlayerUI touchControl) {
        super(Family.all(WeaponComponent.class, TransformComponent.class, VelocityComponent.class, CollisionComponent.class).get());
        this.touchControl = touchControl;

        strategyMap = new EnumMap<>(WeaponType.class);
        strategyMap.put(WeaponType.FIREARM, new FirearmAttackStrategy());
        strategyMap.put(WeaponType.MELEE, new MeleeAttackStrategy());
    }

    @Override
    protected void processEntity(Entity entity, float deltaTime) {
        WeaponComponent weapon = wm.get(entity);
        PlayerComponent player = pm.get(entity);
        ManaComponent mana = mm.get(entity);

        if(weapon.currentWeaponType != touchControl.getWeaponType()){
            weapon.currentWeaponType = touchControl.getWeaponType();
        }

        if (weapon.wantsToAttack) {
            if (weapon.cooldownRemaining <= 0 && (mana == null || mana.mp > 0)) {

                AttackStrategy strategy = strategyMap.get(weapon.currentWeaponType);

                if (strategy != null) {
                    if (player != null) {
                        player.stompKillStreak = 0;
                    }

                    strategy.execute(entity, getEngine());

                    if(UserDataManager.getUserDataManager().isVibration()){
                        Gdx.input.vibrate(100);
                    }

                } else {
                    Gdx.app.log(TAG, "No attack strategy found for weapon type: " + weapon.currentWeaponType);
                }
            }
            weapon.wantsToAttack = false;
        }
    }
}
