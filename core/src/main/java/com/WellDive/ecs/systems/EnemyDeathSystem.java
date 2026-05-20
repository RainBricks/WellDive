package com.WellDive.ecs.systems;

import com.WellDive.ecs.components.CoinComponent;
import com.WellDive.ecs.components.EnemyComponent;
import com.WellDive.ecs.components.HealthComponent;
import com.WellDive.ecs.components.PlayerComponent;
import com.badlogic.ashley.core.ComponentMapper;
import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.Family;
import com.badlogic.ashley.systems.IteratingSystem;
import com.badlogic.ashley.utils.ImmutableArray;

public class EnemyDeathSystem extends IteratingSystem {
    private final ComponentMapper<HealthComponent> hm = ComponentMapper.getFor(HealthComponent.class);
    private final ComponentMapper<EnemyComponent> em = ComponentMapper.getFor(EnemyComponent.class);
    private final ComponentMapper<PlayerComponent> pm = ComponentMapper.getFor(PlayerComponent.class);
    private final ComponentMapper<CoinComponent> coim = ComponentMapper.getFor(CoinComponent.class);
    private final Family playerFamily = Family.all(PlayerComponent.class).get();
    public EnemyDeathSystem() {
        super(Family.all(HealthComponent.class, EnemyComponent.class).get());
    }

    @Override
    protected void processEntity(Entity enemyEntity, float deltaTime) {
        HealthComponent health = hm.get(enemyEntity);
        EnemyComponent enemy = em.get(enemyEntity);
        CoinComponent coin = coim.get(enemyEntity);

        // Clamp HP
        if (health.hp < 0) {
            health.hp = 0;
        }
        if (health.hp > health.maxHp) {
            health.hp = health.maxHp;
        }

        if (enemy.alive && health.hp <= 0) {
            enemy.alive = false;
            awardKill(enemy, coin);
            if (enemy.deathStrategy != null) {
                enemy.deathStrategy.run();
            }
            getEngine().removeEntity(enemyEntity);
        }
    }

    private void awardKill(EnemyComponent enemy, CoinComponent coin) {
        ImmutableArray<Entity> players = getEngine().getEntitiesFor(playerFamily);
        if (players.size() > 0) {
            PlayerComponent player = pm.get(players.first());
            player.coins += coin.value;
            player.kills++;
            updateAirborneKillStreak(player);
            if (enemy.lastDamageSource == EnemyComponent.DamageSource.STOMP) {
                player.stompKills++;
                updateStompKillStreak(player);
            } else if (enemy.lastDamageSource == EnemyComponent.DamageSource.ATTACK) {
                player.shotKills++;
                player.stompKillStreak = 0;
            } else {
                player.stompKillStreak = 0;
            }
        }
    }

    private void updateStompKillStreak(PlayerComponent player) {
        player.stompKillStreak++;
        player.maxStompKillStreak = Math.max(player.maxStompKillStreak, player.stompKillStreak);
    }

    private void updateAirborneKillStreak(PlayerComponent player) {
        if (player.grounded) {
            player.airborneKillStreak = 0;
            return;
        }

        player.airborneKillStreak++;
        player.maxAirborneKillStreak = Math.max(player.maxAirborneKillStreak, player.airborneKillStreak);
    }

}
