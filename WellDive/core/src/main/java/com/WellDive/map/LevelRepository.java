package com.WellDive.map;

import com.WellDive.game.GameConfig;
import com.WellDive.physics.ObstacleType;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;

import java.util.Arrays;
import java.util.List;

/** Holds the finite list of preset maps used by the game. */
public class LevelRepository {
    private final List<LevelDefinition> levels;

    public LevelRepository() {
        this.levels = Arrays.asList(
            createLevelOne(),
            createLevelTwo()
        );
    }

    public LevelDefinition getLevel(int index) {
        int clampedIndex = Math.max(0, Math.min(index, levels.size() - 1));
        return levels.get(clampedIndex);
    }

    public int getLevelCount() {
        return levels.size();
    }

    private LevelDefinition createLevelOne() {
        return new LevelDefinition(
            new Vector2(GameConfig.WORLD_WIDTH * 0.5f, GameConfig.WORLD_HEIGHT - 60f),
            new Rectangle(GameConfig.WORLD_WIDTH * 0.5f - 50f, 20f, 100f, 18f),
            Arrays.asList(
                new ObstacleData(140f, 300f, 110f, 18f, ObstacleType.SOLID),
                new ObstacleData(430f, 240f, 120f, 18f, ObstacleType.BREAKABLE),
                new ObstacleData(110f, 140f, 90f, 18f, ObstacleType.SOLID)
            )
        );
    }

    private LevelDefinition createLevelTwo() {
        return new LevelDefinition(
            new Vector2(GameConfig.WORLD_WIDTH * 0.35f, GameConfig.WORLD_HEIGHT - 60f),
            new Rectangle(GameConfig.WORLD_WIDTH * 0.75f - 40f, 30f, 80f, 18f),
            Arrays.asList(
                new ObstacleData(260f, 340f, 120f, 18f, ObstacleType.SOLID),
                new ObstacleData(390f, 245f, 90f, 18f, ObstacleType.BREAKABLE),
                new ObstacleData(170f, 180f, 110f, 18f, ObstacleType.SOLID),
                new ObstacleData(310f, 100f, 160f, 18f, ObstacleType.BREAKABLE)
            )
        );
    }
}
