package com.WellDive.systems;

import static com.WellDive.game.GameConfig.*;

import com.WellDive.game.state.AntState;
import com.WellDive.game.state.GemState;
import com.WellDive.game.state.PlayerState;
import com.WellDive.game.state.PlayerVisualState;
import com.WellDive.game.template.BulletTemplates;
import com.WellDive.game.template.PlayerTemplates;
import com.WellDive.util.BoundsUtils;
import com.badlogic.gdx.maps.MapLayer;
import com.badlogic.gdx.maps.MapObject;
import com.badlogic.gdx.maps.tiled.TiledMapTile;
import com.badlogic.gdx.maps.tiled.objects.TiledMapTileMapObject;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.Array;

public class ObjectLoader {

    public PlayerTemplates loadPlayerTemplates(MapLayer playerLayer) {
        TiledMapTileMapObject standRight = findTileObject(playerLayer, PLAYER_STAND_RIGHT_OBJECT_NAME);
        TiledMapTileMapObject standLeft = findOptionalTileObject(playerLayer, PLAYER_STAND_LEFT_OBJECT_NAME, standRight);
        TiledMapTileMapObject walkLeft = findOptionalTileObject(playerLayer, PLAYER_WALK_LEFT_OBJECT_NAME, standLeft);
        TiledMapTileMapObject walkRight = findOptionalTileObject(playerLayer, PLAYER_WALK_RIGHT_OBJECT_NAME, standRight);
        TiledMapTileMapObject inAir = findOptionalTileObject(playerLayer, PLAYER_IN_AIR_OBJECT_NAME, standRight);

        return new PlayerTemplates(standRight, standLeft, walkLeft, walkRight, inAir);
    }

    public int initializePlayerState(TiledMapTileMapObject standRightTemplate, PlayerState playerState) {
        playerState.x = standRightTemplate.getX();
        playerState.y = standRightTemplate.getY();
        playerState.hp = getIntProperty(standRightTemplate, "HP", 0);
        playerState.mp = getIntProperty(standRightTemplate, "MP", 0);
        playerState.coins = getIntProperty(standRightTemplate, "coins", 0);
        playerState.visualState = PlayerVisualState.STAND_RIGHT;
        return playerState.mp;
    }

    public BulletTemplates loadBulletTemplate(MapLayer playerLayer) {
        TiledMapTileMapObject bulletTemplateObject = findTileObject(playerLayer, BULLET_TEMPLATE_NAME);
        TiledMapTile tile = bulletTemplateObject.getTile();
        float width = getObjectWidth(bulletTemplateObject);
        float height = getObjectHeight(bulletTemplateObject);
        Rectangle localBounds = BoundsUtils.getCombinedLocalBounds(tile, width, height);

        return new BulletTemplates(tile, width, height, localBounds);
    }

    public Array<GemState> loadGems(MapLayer objectsLayer) {
        Array<GemState> loadedGems = new Array<>();

        for (MapObject mapObject : objectsLayer.getObjects()) {
            if (!(mapObject instanceof TiledMapTileMapObject)) {
                continue;
            }

            TiledMapTileMapObject object = (TiledMapTileMapObject) mapObject;
            if (!object.isVisible() || object.getTile() == null) {
                continue;
            }

            if (!matchesObject(object, GEM_OBJECT_NAME, "gem")) {
                continue;
            }

            GemState gem = new GemState();
            gem.tile = object.getTile();
            gem.x = object.getX();
            gem.y = object.getY();
            gem.width = getObjectWidth(object);
            gem.height = getObjectHeight(object);
            gem.localBounds = BoundsUtils.getCombinedLocalBounds(gem.tile, gem.width, gem.height);
            gem.flipHorizontally = object.isFlipHorizontally();
            gem.flipVertically = object.isFlipVertically();
            gem.value = getIntProperty(object, "value", 1);

            loadedGems.add(gem);
        }

        return loadedGems;
    }

    public Array<AntState> loadAnts(MapLayer enemiesLayer) {
        Array<AntState> loadedAnts = new Array<>();

        for (MapObject mapObject : enemiesLayer.getObjects()) {
            if (!(mapObject instanceof TiledMapTileMapObject)) {
                continue;
            }

            TiledMapTileMapObject object = (TiledMapTileMapObject) mapObject;
            if (!object.isVisible() || object.getTile() == null) {
                continue;
            }

            if (!matchesObject(object, ANT_OBJECT_NAME, "enemy")) {
                continue;
            }

            AntState ant = new AntState();
            ant.tile = object.getTile();
            ant.x = object.getX();
            ant.y = object.getY();
            ant.width = getObjectWidth(object);
            ant.height = getObjectHeight(object);

            ant.bodyLocalBounds = BoundsUtils.getNamedLocalBounds(ant.tile, ant.width, ant.height, "bottom");
            if (ant.bodyLocalBounds == null) {
                ant.bodyLocalBounds = BoundsUtils.getCombinedLocalBounds(ant.tile, ant.width, ant.height);
            }

            ant.topLocalBounds = BoundsUtils.getNamedLocalBounds(ant.tile, ant.width, ant.height, "top");
            if (ant.topLocalBounds == null) {
                ant.topLocalBounds = new Rectangle(
                    ant.bodyLocalBounds.x,
                    ant.bodyLocalBounds.y + ant.bodyLocalBounds.height * 0.55f,
                    ant.bodyLocalBounds.width,
                    ant.bodyLocalBounds.height * 0.45f
                );
            }

            ant.hitLocalBounds = BoundsUtils.union(ant.bodyLocalBounds, ant.topLocalBounds);
            ant.facingLeft = object.isFlipHorizontally();

            loadedAnts.add(ant);
        }

        return loadedAnts;
    }

    private TiledMapTileMapObject findTileObject(MapLayer layer, String name) {
        for (MapObject mapObject : layer.getObjects()) {
            if (mapObject instanceof TiledMapTileMapObject && name.equals(mapObject.getName())) {
                return (TiledMapTileMapObject) mapObject;
            }
        }
        throw new IllegalStateException("Missing map object: " + name);
    }

    private TiledMapTileMapObject findOptionalTileObject(MapLayer layer, String name, TiledMapTileMapObject fallback) {
        for (MapObject mapObject : layer.getObjects()) {
            if (mapObject instanceof TiledMapTileMapObject && name.equals(mapObject.getName())) {
                return (TiledMapTileMapObject) mapObject;
            }
        }
        return fallback;
    }

    private boolean matchesObject(TiledMapTileMapObject object, String expectedName, String expectedType) {
        String name = object.getName();
        String type = object.getProperties().get("type", String.class);
        return expectedName.equals(name) || expectedType.equals(type);
    }

    public float getObjectWidth(TiledMapTileMapObject object) {
        return getFloat(object, "width", object.getTile().getTextureRegion().getRegionWidth());
    }

    public float getObjectHeight(TiledMapTileMapObject object) {
        return getFloat(object, "height", object.getTile().getTextureRegion().getRegionHeight());
    }

    private int getIntProperty(MapObject object, String propertyName, int fallback) {
        Object value = object.getProperties().get(propertyName);
        return value instanceof Number ? ((Number) value).intValue() : fallback;
    }

    private float getFloat(MapObject object, String key, float fallback) {
        Object value = object.getProperties().get(key);
        return value instanceof Number ? ((Number) value).floatValue() : fallback;
    }
}
