package com.WellDive.assets;

import static com.WellDive.game.GameConfig.BULLET_TEMPLATE_NAME;
import static com.WellDive.game.GameConfig.PLAYER_IN_AIR_OBJECT_NAME;
import static com.WellDive.game.GameConfig.PLAYER_STAND_RIGHT_OBJECT_NAME;
import static com.WellDive.game.GameConfig.PLAYER_WALK_RIGHT_OBJECT_NAME;
import static com.WellDive.game.GameConfig.SWORD_KEE_TEMPLATE_NAME;

import com.WellDive.ecs.components.types.PlayerName;
import com.WellDive.game.GameConfig;
import com.WellDive.ecs.components.types.MapName;
import com.WellDive.game.template.BowserTemplate;
import com.WellDive.game.template.EnemyTemplate;
import com.WellDive.game.template.PlayerTemplate;
import com.WellDive.systems.MapSystem;
import com.WellDive.systems.ObjectLoader;
import com.WellDive.util.BoundsUtils;
import com.WellDive.util.Constants;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.maps.MapLayer;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TmjMapLoader;
import com.badlogic.gdx.maps.tiled.objects.TiledMapTileMapObject;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.utils.Array;

/** Central place for registering and loading shared game assets. */
public class GameAssets {
    private static GameAssets gameAssets;
    private final AssetManager assetManager = new AssetManager();
    private final ObjectLoader objectLoader = new ObjectLoader();
    private MapSystem mapSystem;
    private final Array<PlayerTemplate> playerTemplates = new Array<>();
    private Array<EnemyTemplate> loadedAnts;
    private Array<EnemyTemplate> loadedBombs;
    private Array<TiledMapTileMapObject> loadedFireballs;
    private BowserTemplate loadedBowser;
    private Array<TiledMapTileMapObject> loadedGems;
    private Music gameBackgroundMusic;

    private GameAssets() {
        loadTemplates();
        queueCommonAssets();
        finishLoading();
    }

    public static GameAssets getGameAssets(){
        if(gameAssets == null){
            gameAssets = new GameAssets();
        }
        return gameAssets;
    }


    // Load assets
    private void queueCommonAssets() {
        assetManager.load(Constants.LOGIN_UI_SKIN_PATH, Skin.class);
        assetManager.load(Constants.SETTINGS_ICON_PATH, Texture.class);
        assetManager.load(Constants.LEFT_HEART_PATH, Texture.class);
        assetManager.load(Constants.RIGHT_HEART_PATH, Texture.class);
        assetManager.load(Constants.JUMP_HEART_PATH, Texture.class);
        assetManager.load(Constants.WEAPON_SWITCH_PATH, Texture.class);

        assetManager.load(Constants.FOXY_PREVIEW_PATH, Texture.class);
        assetManager.load(Constants.NARUTO_PREVIEW_PATH, Texture.class);
        assetManager.load(Constants.MARIO_PLAYER_PREVIEW_PATH, Texture.class);

        assetManager.load(Constants.DOWNWELL_MAP_PREVIEW_PATH, Texture.class);
        assetManager.load(Constants.MARIO_MAP_PREVIEW_PATH, Texture.class);
        assetManager.load(Constants.MARIO_MAP2_PREVIEW_PATH, Texture.class);
        assetManager.load(Constants.KONOHA_MAP_PREVIEW_PATH, Texture.class);
    }

    private void finishLoading() {
        assetManager.finishLoading();
    }

    private void loadTemplates() {
        // This map is a special map that only contains the player templates
        TiledMap player = new TmjMapLoader().load(GameConfig.PLAYER_PATH);
        MapLayer playerLayer = player.getLayers().get(GameConfig.PLAYER_LAYER_NAME);

        // Using the feature of Enum to load all the player templates
        for(PlayerName playerName : PlayerName.values()){
            PlayerTemplate playerTemplate = new PlayerTemplate();
            playerTemplate.bullet = objectLoader.getMapObject(playerLayer, BULLET_TEMPLATE_NAME);
            playerTemplate.swordKee = objectLoader.getMapObject(playerLayer, SWORD_KEE_TEMPLATE_NAME);

            playerTemplate.standRight = objectLoader.getMapObject(playerLayer, playerName.name().toLowerCase() + PLAYER_STAND_RIGHT_OBJECT_NAME);
            // Because of some inconsistencies between MapRenderer and our Renderer, we have to flip all left templates manually
            playerTemplate.standLeft = objectLoader.createFlippedTemplate(playerTemplate.standRight);
            playerTemplate.walkRight = objectLoader.getMapObject(playerLayer, playerName.name().toLowerCase() + PLAYER_WALK_RIGHT_OBJECT_NAME);
            // Same as above
            playerTemplate.walkLeft = objectLoader.createFlippedTemplate(playerTemplate.walkRight );
            playerTemplate.inAir = objectLoader.getMapObject(playerLayer, playerName.name().toLowerCase() + PLAYER_IN_AIR_OBJECT_NAME);

            playerTemplate.hp = BoundsUtils.getIntProperty(playerTemplate.standRight, "HP", 10);
            playerTemplate.mp = BoundsUtils.getIntProperty(playerTemplate.standRight, "MP", 10);
            playerTemplate.coins = BoundsUtils.getIntProperty(playerTemplate.standRight, "coins", 0);
            playerTemplate.width = BoundsUtils.getObjectWidth(playerTemplate.standRight);
            playerTemplate.height = BoundsUtils.getObjectHeight(playerTemplate.standRight);

            playerTemplates.add(playerTemplate);
        }


    }

    public MapSystem loadMap(MapName mapName) {
        switch (mapName){
            case DOWNWELL -> mapSystem = new MapSystem(new TmjMapLoader().load(GameConfig.MAP1_PATH));
            case MARIO -> mapSystem = new MapSystem(new TmjMapLoader().load(GameConfig.MAP2_PATH));
            case MARIO2 -> mapSystem = new MapSystem(new TmjMapLoader().load(GameConfig.MAP3_PATH));
            case KONOHA -> mapSystem = new MapSystem(new TmjMapLoader().load(GameConfig.MAP4_PATH));
        }

        String bgmPath = "sounds/" + mapName.name().toLowerCase() + ".mp3";

        loadMapMusic(bgmPath);

        // Load enemies
        // Ant
        loadedAnts = new Array<>();
        objectLoader.getObjects(mapSystem.getEnemiesLayer(), "ant", "enemy").forEach(enemyObject -> {
            EnemyTemplate template = new EnemyTemplate();
            template.walkLeft = enemyObject;
            template.walkRight = objectLoader.createFlippedTemplate(template.walkLeft);
            template.hp = BoundsUtils.getIntProperty(template.walkLeft, "HP", 1);
            template.coins = BoundsUtils.getIntProperty(template.walkLeft, "coins", 1);
            loadedAnts.add(template);
        });

        // Bomb
        loadedBombs = new Array<>();
        objectLoader.getObjects(mapSystem.getEnemiesLayer(), "bomb", "enemy").forEach(enemyObject -> {
            EnemyTemplate template = new EnemyTemplate();
            template.walkLeft = enemyObject;
            template.walkRight = objectLoader.createFlippedTemplate(template.walkLeft);
            loadedBombs.add(template);
        });

        // Fireball
        loadedFireballs = objectLoader.getObjects(mapSystem.getEnemiesLayer(), "fireball", "enemy");

        // Bowser
        try{
            BowserTemplate bowserTemplate = new BowserTemplate();
            bowserTemplate.stand = objectLoader.getMapObject(mapSystem.getEnemiesLayer(), "bowserwalk");
            bowserTemplate.walkLeft = objectLoader.getMapObject(mapSystem.getEnemiesLayer(), "bowserwalk");
            bowserTemplate.walkRight = objectLoader.createFlippedTemplate(bowserTemplate.walkLeft);
            bowserTemplate.attack = objectLoader.getMapObject(mapSystem.getEnemiesLayer(), "bowserattack");
            bowserTemplate.hp = BoundsUtils.getIntProperty(bowserTemplate.stand, "HP", 10);
            bowserTemplate.coins = BoundsUtils.getIntProperty(bowserTemplate.stand, "coins", 10);

            loadedBowser = bowserTemplate;
        }catch (Exception e)
        {
            Gdx.app.error("GameAssets", "Bowser template not found");
            loadedBowser = null;
        }

        // Create gems
        loadedGems = objectLoader.getObjects(mapSystem.getObjectsLayer(), "gem", "gem");
        if(loadedGems.size == 0) loadedGems = objectLoader.getObjects(mapSystem.getObjectsLayer(), "gem", "");

        // Create Ramens
        loadedGems.addAll(objectLoader.getObjects(mapSystem.getObjectsLayer(), "ramen", "gem"));
        if(loadedGems.size == 0) loadedGems.addAll(objectLoader.getObjects(mapSystem.getObjectsLayer(), "ramen", ""));

        loadedGems.addAll(objectLoader.getObjects(mapSystem.getObjectsLayer(), "mushroom", "gem"));
        if(loadedGems.size == 0) loadedGems.addAll(objectLoader.getObjects(mapSystem.getObjectsLayer(), "mushroom", ""));

        return mapSystem;
    }

    // Get the position of the player placeholder
    public Vector2 loadPlayerPosition(MapSystem mapSystem) {
        TiledMapTileMapObject playerTemplate = objectLoader.getMapObject(mapSystem.getPlayerLayer(), "player");
        return new Vector2(playerTemplate.getX(), playerTemplate.getY());
    }

    private void loadMapMusic(String bgmPath) {
        if (gameBackgroundMusic != null) {
            gameBackgroundMusic.stop();
            gameBackgroundMusic.dispose();
            gameBackgroundMusic = null;
        }

        if (bgmPath != null && !bgmPath.isEmpty()) {
            try {
                gameBackgroundMusic = Gdx.audio.newMusic(Gdx.files.internal(bgmPath));
                gameBackgroundMusic.setLooping(true);
            } catch (Exception e) {
                Gdx.app.error("GameAssets", "BGM file not found at: " + bgmPath);
            }
        }
    }

    // Getters
    public Skin getUiSkin() {
        return assetManager.get(Constants.LOGIN_UI_SKIN_PATH, Skin.class);
    }

    public Texture getSettingsIcon() {
        return assetManager.get(Constants.SETTINGS_ICON_PATH, Texture.class);
    }

    public Texture getLeftHeartTexture() {
        return assetManager.get(Constants.LEFT_HEART_PATH, Texture.class);
    }

    public Texture getRightHeartTexture() {
        return assetManager.get(Constants.RIGHT_HEART_PATH, Texture.class);
    }

    public Texture getJumpHeartTexture() {
        return assetManager.get(Constants.JUMP_HEART_PATH, Texture.class);
    }

    public Texture getWeaponSwitchTexture() {
        return assetManager.get(Constants.WEAPON_SWITCH_PATH, Texture.class);
    }

    public Array<EnemyTemplate> getLoadedAnts() {
        return loadedAnts;
    }
    public Array<EnemyTemplate> getLoadedBombs() {
        return loadedBombs;
    }
    public Array<TiledMapTileMapObject> getLoadedFireballs() {
        return loadedFireballs;
    }
    public BowserTemplate getLoadedBowser() {
        return loadedBowser;
    }

    public Array<TiledMapTileMapObject> getLoadedGems() {
        return loadedGems;
    }

    public PlayerTemplate getPlayerTemplate(PlayerName playerName){
        return playerTemplates.get(playerName.ordinal());
    }

    public Texture getPlayerPreview(PlayerName playerName) {
        return switch (playerName) {
            case FOXY -> assetManager.get(Constants.FOXY_PREVIEW_PATH, Texture.class);
            case NARUTO -> assetManager.get(Constants.NARUTO_PREVIEW_PATH, Texture.class);
            case MARIO -> assetManager.get(Constants.MARIO_PLAYER_PREVIEW_PATH, Texture.class);
        };
    }

    public Texture getMapPreview(MapName mapName) {
        return switch (mapName) {
            case DOWNWELL -> assetManager.get(Constants.DOWNWELL_MAP_PREVIEW_PATH, Texture.class);
            case MARIO -> assetManager.get(Constants.MARIO_MAP_PREVIEW_PATH, Texture.class);
            case MARIO2 -> assetManager.get(Constants.MARIO_MAP2_PREVIEW_PATH, Texture.class);
            case KONOHA -> assetManager.get(Constants.KONOHA_MAP_PREVIEW_PATH, Texture.class);
        };
    }

    public Music getGameBackgroundMusic() {
        return gameBackgroundMusic;
    }


    public void dispose() {
        assetManager.dispose();
        if (gameBackgroundMusic != null) {
            gameBackgroundMusic.dispose();
            gameBackgroundMusic = null;
        }
        if(mapSystem != null){
            mapSystem.dispose();
            mapSystem = null;
        }
    }
}
