package com.WellDive.ecs.systems;

import com.WellDive.ecs.components.GameOverComponent;
import com.WellDive.ecs.components.HealthComponent;
import com.WellDive.ecs.components.PlayerComponent;
import com.WellDive.game.ScoreCalculator;
import com.badlogic.ashley.core.ComponentMapper;
import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.Family;
import com.badlogic.ashley.systems.IteratingSystem;

/** Detects when the player has no HP left and freezes the final run score. */
public class GameOverSystem extends IteratingSystem {
    private final ComponentMapper<HealthComponent> hm = ComponentMapper.getFor(HealthComponent.class);
    private final ComponentMapper<PlayerComponent> pm = ComponentMapper.getFor(PlayerComponent.class);
    private final ComponentMapper<GameOverComponent> gom = ComponentMapper.getFor(GameOverComponent.class);
    private double runTimeSeconds;

    public GameOverSystem() {
        super(Family.all(PlayerComponent.class, HealthComponent.class).get());
    }

    @Override
    protected void processEntity(Entity playerEntity, float deltaTime) {
        runTimeSeconds += deltaTime;

        HealthComponent health = hm.get(playerEntity);
        if (health.hp > 0 || gom.has(playerEntity)) {
            return;
        }

        GameOverComponent gameOver = new GameOverComponent();
        PlayerComponent player = pm.get(playerEntity);
        gameOver.finalScore = ScoreCalculator.calculateFinalScore(player, runTimeSeconds);
        gameOver.finalKills = player.kills;
        playerEntity.add(gameOver);
    }
}
