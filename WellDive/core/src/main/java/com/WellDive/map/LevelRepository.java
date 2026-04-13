package com.WellDive.map;

import com.WellDive.game.GameConfig;
import com.WellDive.physics.ObstacleType;
import com.WellDive.util.Constants;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Json;
import com.badlogic.gdx.utils.JsonWriter;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Loads the finite list of preset maps from a JSON file in assets. */
public class LevelRepository {
    private final List<LevelDefinition> levels;

    public LevelRepository() {
        this(Constants.MAP_JSON_PATH);
    }

    public LevelRepository(String assetPath) {
        this.levels = Collections.unmodifiableList(loadLevels(assetPath));
    }

    public int getLevelCount() {
        return levels.size();
    }

    public LevelDefinition getLevel(int index) {
        int clampedIndex = Math.max(0, Math.min(index, levels.size() - 1));
        return levels.get(clampedIndex);
    }

    public String toJson() {
        Json json = new Json();
        json.setOutputType(JsonWriter.OutputType.json);
        return json.prettyPrint(toJsonFile(levels));
    }

    /**
     * Android assets are read-only at runtime, so export to a writable local or external FileHandle.
     */
    public void saveToFile(FileHandle fileHandle) {
        fileHandle.writeString(toJson(), false, "UTF-8");
    }

    private List<LevelDefinition> loadLevels(String assetPath) {
        FileHandle fileHandle = Gdx.files.internal(assetPath);
        Json json = new Json();
        LevelFile levelFile = json.fromJson(LevelFile.class, fileHandle);

        if (levelFile == null || levelFile.levels == null || levelFile.levels.isEmpty()) {
            throw new IllegalStateException("No levels found in " + assetPath);
        }

        List<LevelDefinition> loadedLevels = new ArrayList<>();
        for (LevelJson levelJson : levelFile.levels) {
            loadedLevels.add(toLevelDefinition(levelJson));
        }
        return loadedLevels;
    }

    private LevelDefinition toLevelDefinition(LevelJson levelJson) {
        List<ObstacleData> obstacleData = new ArrayList<>();
        if (levelJson.obstacles != null) {
            for (ObstacleJson obstacleJson : levelJson.obstacles) {
                obstacleData.add(new ObstacleData(
                    obstacleJson.x,
                    obstacleJson.y,
                    obstacleJson.width,
                    obstacleJson.height,
                    obstacleJson.type
                ));
            }
        }

        return new LevelDefinition(
            levelJson.mapHeight <= 0f ? GameConfig.WORLD_HEIGHT : levelJson.mapHeight,
            new Vector2(levelJson.playerSpawn.x, levelJson.playerSpawn.y),
            new Rectangle(
                levelJson.finishBounds.x,
                levelJson.finishBounds.y,
                levelJson.finishBounds.width,
                levelJson.finishBounds.height
            ),
            obstacleData
        );
    }

    private LevelFile toJsonFile(List<LevelDefinition> sourceLevels) {
        LevelFile levelFile = new LevelFile();
        levelFile.levels = new ArrayList<>();

        for (LevelDefinition levelDefinition : sourceLevels) {
            LevelJson levelJson = new LevelJson();
            levelJson.mapHeight = levelDefinition.getMapHeight();
            levelJson.playerSpawn = new VectorJson(levelDefinition.getPlayerSpawn().x, levelDefinition.getPlayerSpawn().y);

            Rectangle finishBounds = levelDefinition.getFinishBounds();
            levelJson.finishBounds = new RectangleJson(
                finishBounds.x,
                finishBounds.y,
                finishBounds.width,
                finishBounds.height
            );

            levelJson.obstacles = new ArrayList<>();
            for (ObstacleData obstacleData : levelDefinition.getObstacles()) {
                levelJson.obstacles.add(new ObstacleJson(
                    obstacleData.getX(),
                    obstacleData.getY(),
                    obstacleData.getWidth(),
                    obstacleData.getHeight(),
                    obstacleData.getType()
                ));
            }

            levelFile.levels.add(levelJson);
        }

        return levelFile;
    }

    private static class LevelFile {
        public List<LevelJson> levels;
    }

    private static class LevelJson {
        public float mapHeight;
        public VectorJson playerSpawn;
        public RectangleJson finishBounds;
        public List<ObstacleJson> obstacles;
    }

    private static class VectorJson {
        public float x;
        public float y;

        public VectorJson() {
        }

        public VectorJson(float x, float y) {
            this.x = x;
            this.y = y;
        }
    }

    private static class RectangleJson {
        public float x;
        public float y;
        public float width;
        public float height;

        public RectangleJson() {
        }

        public RectangleJson(float x, float y, float width, float height) {
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
        }
    }

    private static class ObstacleJson {
        public float x;
        public float y;
        public float width;
        public float height;
        public ObstacleType type;

        public ObstacleJson() {
        }

        public ObstacleJson(float x, float y, float width, float height, ObstacleType type) {
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
            this.type = type;
        }
    }
}
