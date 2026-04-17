package com.WellDive.screens;

import com.WellDive.Main;
import com.WellDive.input.InputHandler;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.maps.MapLayer;
import com.badlogic.gdx.maps.MapObject;
import com.badlogic.gdx.maps.MapProperties;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TiledMapTile;
import com.badlogic.gdx.maps.tiled.TiledMapTileLayer;
import com.badlogic.gdx.maps.tiled.TmjMapLoader;
import com.badlogic.gdx.maps.tiled.objects.TiledMapTileMapObject;
import com.badlogic.gdx.maps.tiled.renderers.OrthogonalTiledMapRenderer;
import com.badlogic.gdx.maps.tiled.tiles.AnimatedTiledMapTile;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.Array;

import com.WellDive.game.map.MapMetrics;
import com.WellDive.game.map.TileHit;
import com.WellDive.game.state.AntState;
import com.WellDive.game.state.GemState;
import com.WellDive.game.state.PlayerVisualState;
import com.WellDive.game.template.BulletTemplates;
import com.WellDive.game.template.PlayerTemplates;

import static com.WellDive.game.GameConfig.*;
import static com.WellDive.util.Constants.*;

import com.WellDive.ui.Hud;
import com.WellDive.ui.TouchControl;
import com.WellDive.ui.MinimapRenderer;
import com.WellDive.util.BoundsUtils;
import com.WellDive.systems.CollisionSystem;
import com.WellDive.systems.BulletSystem;
import com.WellDive.systems.EnemySystem;
import com.WellDive.systems.CollectibleSystem;
public class GameScreen extends BaseScreen {
    private final InputHandler inputHandler = new InputHandler();

    private final TiledMap map;
    private final OrthogonalTiledMapRenderer mapRenderer;
    private final TouchControl touchControl = new TouchControl();
    private final Hud hud = new Hud();
    private final OrthographicCamera uiCamera = new OrthographicCamera();
    private final MinimapRenderer minimapRenderer = new MinimapRenderer();
    private final Array<Rectangle> minimapGemBounds = new Array<>();
    private final Array<Rectangle> minimapAntBounds = new Array<>();
    private final TiledMapTileLayer breakableLayer;
    private final TiledMapTileLayer unbreakableLayer;
    private final EnemySystem enemySystem;
    private final CollectibleSystem collectibleSystem;
    private final CollisionSystem collisionSystem;

    private final BulletSystem bulletSystem;
    private final BulletSystem.BulletImpactHandler bulletImpactHandler = new BulletSystem.BulletImpactHandler() {
        @Override
        public boolean handleAntHit(Rectangle bulletBounds) {
            return enemySystem.handleBulletHit(bulletBounds);
        }
        @Override
        public void handleBreakableTileHit(TileHit tileHit) {
            destroyBreakableTile(tileHit);
        }
    };

    private final TiledMapTileMapObject standRightTemplate;
    private final TiledMapTileMapObject standLeftTemplate;
    private final TiledMapTileMapObject walkLeftTemplate;
    private final TiledMapTileMapObject walkRightTemplate;
    private final TiledMapTileMapObject airTemplate;
    private final Rectangle playerCollisionLocalBounds;
    private final float tileWidth;
    private final float tileHeight;
    private final float mapPixelWidth;
    private final float mapPixelHeight;
    private final float playerWidth;
    private final float playerHeight;
    private final float jumpMaxHeight;
    private final float gravityAcceleration;
    private final float jumpLaunchSpeed;
    private final float jumpThrustAcceleration;
    private final float maxFallSpeed;
    private final float antMoveSpeed;
    private final int maxPlayerMp;

    private float playerX;
    private float playerY;
    private float jumpStartY;
    private float verticalVelocity;
    private float recoilTimeRemaining;
    private float fireCooldownRemaining;
    private float invincibilityRemaining;
    private boolean facingLeft;
    private boolean jumping;
    private boolean airShotUnlocked;
    private int playerHp;
    private int playerMp;
    private int playerCoins;
    private PlayerVisualState playerVisualState = PlayerVisualState.STAND_RIGHT;

    public GameScreen(Main game) {
        super(game);

        map = new TmjMapLoader().load(MAP_PATH);
        mapRenderer = new OrthogonalTiledMapRenderer(map);

        MapMetrics mapMetrics = readMapMetrics();
        tileWidth = mapMetrics.tileWidth;
        tileHeight = mapMetrics.tileHeight;
        mapPixelWidth = mapMetrics.mapPixelWidth;
        mapPixelHeight = mapMetrics.mapPixelHeight;
        jumpMaxHeight = mapMetrics.jumpMaxHeight;
        gravityAcceleration = mapMetrics.gravityAcceleration;
        jumpLaunchSpeed = mapMetrics.jumpLaunchSpeed;
        jumpThrustAcceleration = mapMetrics.jumpThrustAcceleration;
        maxFallSpeed = mapMetrics.maxFallSpeed;
        antMoveSpeed = mapMetrics.antMoveSpeed;
        float resolvedBulletSpeed = mapMetrics.bulletSpeed;
        float resolvedBulletMaxDistance = mapMetrics.bulletMaxDistance;

        breakableLayer = requireTileLayer(BREAKABLE_LAYER_NAME);
        unbreakableLayer = requireTileLayer(UNBREAKABLE_LAYER_NAME);

        collisionSystem = new CollisionSystem(
            tileWidth,
            tileHeight,
            mapPixelWidth,
            mapPixelHeight,
            breakableLayer,
            unbreakableLayer
        );

        MapLayer objectsLayer = requireLayer(OBJECTS_LAYER_NAME);
        MapLayer enemiesLayer = requireLayer(ENEMIES_LAYER_NAME);
        MapLayer playerLayer = findPlayerLayer();

        PlayerTemplates playerTemplates = loadPlayerTemplates(playerLayer);
        standRightTemplate = playerTemplates.standRightTemplate;
        standLeftTemplate = playerTemplates.standLeftTemplate;
        walkLeftTemplate = playerTemplates.walkLeftTemplate;
        walkRightTemplate = playerTemplates.walkRightTemplate;
        airTemplate = playerTemplates.airTemplate;

        playerWidth = getObjectWidth(standRightTemplate);
        playerHeight = getObjectHeight(standRightTemplate);
        playerCollisionLocalBounds = BoundsUtils.getCombinedLocalBounds(
            standRightTemplate.getTile(),
            playerWidth,
            playerHeight
        );

        maxPlayerMp = initializePlayerState();

        BulletTemplates bulletTemplate = loadBulletTemplate(playerLayer);
        bulletSystem = new BulletSystem(
            bulletTemplate.tile,
            bulletTemplate.width,
            bulletTemplate.height,
            bulletTemplate.localBounds,
            resolvedBulletSpeed,
            resolvedBulletMaxDistance,
            MAX_ACTIVE_BULLETS,
            breakableLayer,
            unbreakableLayer,
            collisionSystem
        );

        Array<GemState> loadedGems = loadGems(objectsLayer);
        Array<AntState> loadedAnts = loadAnts(enemiesLayer);

        collectibleSystem = new CollectibleSystem(loadedGems);
        enemySystem = new EnemySystem(loadedAnts, antMoveSpeed, collisionSystem);
        hideObjectLayers(objectsLayer, enemiesLayer, playerLayer);
    }

    private MapMetrics readMapMetrics() {
        MapProperties mapProperties = map.getProperties();
        float resolvedTileWidth = getFloat(mapProperties, "tilewidth", 48f);
        float resolvedTileHeight = getFloat(mapProperties, "tileheight", 48f);
        float resolvedMapPixelWidth = getFloat(mapProperties, "width", 0f) * resolvedTileWidth;
        float resolvedMapPixelHeight = getFloat(mapProperties, "height", 0f) * resolvedTileHeight;
        return new MapMetrics(
            resolvedTileWidth,
            resolvedTileHeight,
            resolvedMapPixelWidth,
            resolvedMapPixelHeight,
            resolvedTileHeight * JUMP_HEIGHT_TILES,
            resolvedTileHeight * GRAVITY_ACCELERATION_TILES,
            resolvedTileHeight * JUMP_LAUNCH_SPEED_TILES,
            resolvedTileHeight * JUMP_THRUST_ACCELERATION_TILES,
            resolvedTileHeight * MAX_FALL_SPEED_TILES,
            resolvedTileHeight * BULLET_SPEED_TILES,
            resolvedTileHeight * BULLET_MAX_DISTANCE_TILES,
            resolvedTileWidth * ANT_MOVE_SPEED_TILES
        );
    }

    private PlayerTemplates loadPlayerTemplates(MapLayer playerLayer) {
        TiledMapTileMapObject standRight = findTileObject(playerLayer, PLAYER_STAND_RIGHT_OBJECT_NAME);
        TiledMapTileMapObject standLeft = findOptionalTileObject(playerLayer, PLAYER_STAND_LEFT_OBJECT_NAME, standRight);
        TiledMapTileMapObject walkLeft = findOptionalTileObject(playerLayer, PLAYER_WALK_LEFT_OBJECT_NAME, standLeft);
        TiledMapTileMapObject walkRight = findOptionalTileObject(playerLayer, PLAYER_WALK_RIGHT_OBJECT_NAME, standRight);
        TiledMapTileMapObject inAir = findOptionalTileObject(playerLayer, PLAYER_IN_AIR_OBJECT_NAME, standRight);
        return new PlayerTemplates(standRight, standLeft, walkLeft, walkRight, inAir);
    }

    private int initializePlayerState() {
        playerX = standRightTemplate.getX();
        playerY = standRightTemplate.getY();
        playerHp = getIntProperty(standRightTemplate, "HP", 0);
        playerMp = getIntProperty(standRightTemplate, "MP", 0);
        playerCoins = getIntProperty(standRightTemplate, "coins", 0);
        return playerMp;
    }

    private BulletTemplates loadBulletTemplate(MapLayer playerLayer) {
        TiledMapTileMapObject bulletTemplateObject = findTileObject(playerLayer, BULLET_TEMPLATE_NAME);
        TiledMapTile tile = bulletTemplateObject.getTile();
        float width = getObjectWidth(bulletTemplateObject);
        float height = getObjectHeight(bulletTemplateObject);
        Rectangle localBounds = BoundsUtils.getCombinedLocalBounds(tile, width, height);
        return new BulletTemplates(tile, width, height, localBounds);
    }

    private void hideObjectLayers(MapLayer objectsLayer, MapLayer enemiesLayer, MapLayer playerLayer) {
        objectsLayer.setVisible(false);
        enemiesLayer.setVisible(false);
        playerLayer.setVisible(false);
    }


    private boolean shouldRestart() {
        return playerHp <= 0;
    }


    @Override
    public void render(float delta) {
        updateGameState(delta);

        if (shouldRestart()) {
            game.setScreen(new GameScreen(game)); //change to menu
            return;
        }

        renderWorld();

        if (inputHandler.isBackJustPressed()) {
            game.setScreen(new MenuScreen(game));
            return;
        }

        drawWorldEntities();
        drawUi();
    }

    private void updateGameState(float delta) {
        touchControl.update();
        updateTimers(delta);
        updatePlayer(delta);
        enemySystem.update(delta);
        bulletSystem.update(delta, MOTION_STEP, bulletImpactHandler);
        resolveAntInteractions();
        collectGems();
    }

    private void updateTimers(float delta) {
        fireCooldownRemaining = Math.max(0f, fireCooldownRemaining - delta);
        invincibilityRemaining = Math.max(0f, invincibilityRemaining - delta);
    }

    private void renderWorld() {
        beginFrame();
        updateWorldCamera();
        AnimatedTiledMapTile.updateAnimationBaseTime();
        mapRenderer.setView((OrthographicCamera)viewport.getCamera());
        mapRenderer.render();
    }

    private void drawWorldEntities() {
        game.getBatch().begin();
        collectibleSystem.draw(game.getBatch());
        bulletSystem.draw(game.getBatch());
        enemySystem.draw(game.getBatch());
        drawPlayer();
        game.getBatch().end();
    }

    @Override
    public void show() {
        resize(Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
    }

    @Override
    public void resize(int width, int height) {
        super.resize(width, height);
        uiCamera.setToOrtho(false, width, height);
        uiCamera.update();
        touchControl.resize(width, height);
        updateWorldCamera();
    }

    @Override
    public void dispose() {
        super.dispose();
        hud.dispose();
        minimapRenderer.dispose();
        touchControl.dispose();
        mapRenderer.dispose();
        map.dispose();
    }

    private Array<Rectangle> collectMinimapGemBounds() {
        collectibleSystem.collectMinimapBounds(minimapGemBounds);
        return minimapGemBounds;
    }

    private Array<Rectangle> collectMinimapAntBounds() {
        enemySystem.collectMinimapBounds(minimapAntBounds);
        return minimapAntBounds;
    }

    private void updatePlayer(float delta) {
        boolean groundedBefore = isPlayerGrounded();
        float horizontalDirection = getHorizontalDirection();
        updateFacingDirection(horizontalDirection);
        movePlayerHorizontally(horizontalDirection * PLAYER_MOVE_SPEED * delta);
        handleJumpInput(groundedBefore);
        updateAirShotState(groundedBefore);
        updateVerticalVelocity(delta);

        float verticalDistance = getVerticalTravelDistance(delta);
        boolean blockedVertically = movePlayerVertically(verticalDistance);
        boolean groundedAfter = isPlayerGrounded();
        resolveVerticalCollisionState(blockedVertically);
        resolveGroundedState(groundedBefore, groundedAfter);
        updatePlayerVisualState(groundedAfter, horizontalDirection);
    }

    private float getHorizontalDirection() {
        float direction = 0f;
        if (touchControl.isMoveLeftPressed()) {
            direction -= 1f;
        }
        if (touchControl.isMoveRightPressed()) {
            direction += 1f;
        }
        return direction;
    }

    private void updateFacingDirection(float horizontalDirection) {
        if (horizontalDirection < 0f) {
            facingLeft = true;
        } else if (horizontalDirection > 0f) {
            facingLeft = false;
        }
    }

    private void handleJumpInput(boolean groundedBefore) {
        if (groundedBefore && touchControl.isJumpJustPressed()) {
            startJump();
            return;
        }

        if (!groundedBefore && touchControl.isJumpJustPressed() && airShotUnlocked) {
            fireBullet();
            airShotUnlocked = false;
        }
    }

    private void startJump() {
        jumping = true;
        jumpStartY = playerY;
        verticalVelocity = jumpLaunchSpeed;
        airShotUnlocked = false;
    }

    private void updateAirShotState(boolean groundedBefore) {
        if (!groundedBefore && !touchControl.isJumpPressed()) {
            airShotUnlocked = true;
        }
    }

    private void updateVerticalVelocity(float delta) {
        applyJumpThrust(delta);
        applyRecoil(delta);
        verticalVelocity -= gravityAcceleration * delta;
        verticalVelocity = Math.max(verticalVelocity, -maxFallSpeed);
    }

    private void applyJumpThrust(float delta) {
        if (!jumping || !touchControl.isJumpPressed()) {
            jumping = false;
            return;
        }

        float travelled = playerY - jumpStartY;
        if (travelled < jumpMaxHeight) {
            verticalVelocity += jumpThrustAcceleration * delta;
            return;
        }

        jumping = false;
    }

    private void applyRecoil(float delta) {
        if (recoilTimeRemaining <= 0f) {
            return;
        }

        float recoilStep = Math.min(delta, recoilTimeRemaining);
        verticalVelocity += jumpThrustAcceleration * recoilStep;
        recoilTimeRemaining -= recoilStep;
    }

    private float getVerticalTravelDistance(float delta) {
        float verticalDistance = verticalVelocity * delta;
        if (!jumping || verticalDistance <= 0f) {
            return verticalDistance;
        }

        float remaining = jumpMaxHeight - (playerY - jumpStartY);
        return Math.min(verticalDistance, Math.max(0f, remaining));
    }

    private void resolveVerticalCollisionState(boolean blockedVertically) {
        if (!blockedVertically) {
            return;
        }

        if (verticalVelocity > 0f) {
            jumping = false;
            recoilTimeRemaining = 0f;
        }
        verticalVelocity = 0f;
    }

    private void resolveGroundedState(boolean groundedBefore, boolean groundedAfter) {
        if (!groundedAfter) {
            return;
        }

        if (!groundedBefore || verticalVelocity < 0f) {
            verticalVelocity = 0f;
        }
        jumping = false;
        recoilTimeRemaining = 0f;
        airShotUnlocked = false;
        playerMp = maxPlayerMp;
    }

    private void updatePlayerVisualState(boolean grounded, float horizontalDirection) {
        if (!grounded) {
            playerVisualState = PlayerVisualState.AIR;
            return;
        }

        if (horizontalDirection < -VISUAL_DIRECTION_THRESHOLD) {
            playerVisualState = PlayerVisualState.WALK_LEFT;
        } else if (horizontalDirection > VISUAL_DIRECTION_THRESHOLD) {
            playerVisualState = PlayerVisualState.WALK_RIGHT;
        } else {
            playerVisualState = facingLeft ? PlayerVisualState.STAND_LEFT : PlayerVisualState.STAND_RIGHT;
        }
    }

    private void destroyBreakableTile(TileHit breakableHit) {
        if (breakableHit.cellX >= 0 && breakableHit.cellY >= 0) {
            breakableLayer.setCell(breakableHit.cellX, breakableHit.cellY, null);
        }
    }

    private void resolveAntInteractions() {
        Rectangle playerBounds = getPlayerBounds(playerX, playerY);
        Rectangle stompBounds = createPlayerStompBounds(playerBounds);

        EnemySystem.InteractionResult result = enemySystem.resolvePlayerInteractions(
            playerBounds,
            stompBounds,
            verticalVelocity,
            jumpLaunchSpeed,
            PLAYER_STOMP_BOUNCE_FACTOR,
            invincibilityRemaining > 0f
        );

        if (result.stompedEnemy) {
            verticalVelocity = result.bounceVelocity;
            jumping = false;
            recoilTimeRemaining = 0f;
        }

        if (result.damageTaken > 0) {
            playerHp = Math.max(0, playerHp - result.damageTaken);
            invincibilityRemaining = PLAYER_INVINCIBILITY_SECONDS;
        }
    }

    private Rectangle createPlayerStompBounds(Rectangle playerBounds) {
        return new Rectangle(
            playerBounds.x + GROUND_SENSOR_INSET,
            playerBounds.y - GROUND_SENSOR_HEIGHT,
            Math.max(1f, playerBounds.width - GROUND_SENSOR_INSET * 2f),
            GROUND_SENSOR_HEIGHT * 2f
        );
    }

    private void collectGems() {
        Rectangle playerBounds = getPlayerBounds(playerX, playerY);
        playerCoins += collectibleSystem.collectCoins(playerBounds);
    }
    private void drawPlayer() {
        if (shouldHidePlayerForBlink()) {
            return;
        }

        drawTile(getPlayerVisualTile(), playerX, playerY, playerWidth, playerHeight, getPlayerFlipHorizontally(), false);
    }

    private boolean shouldHidePlayerForBlink() {
        return invincibilityRemaining > 0f && ((int)(invincibilityRemaining * INVINCIBILITY_BLINK_RATE) % 2 == 0);
    }
    private void drawUi() {
        drawHudAndControls();

        minimapRenderer.draw(
            uiCamera,
            (OrthographicCamera) viewport.getCamera(),
            mapPixelWidth,
            mapPixelHeight,
            unbreakableLayer,
            breakableLayer,
            getPlayerBounds(playerX, playerY),
            collectMinimapGemBounds(),
            collectMinimapAntBounds()
        );
    }


    private void drawHudAndControls() {
        game.getBatch().setProjectionMatrix(uiCamera.combined);
        game.getBatch().begin();

        hud.draw(
            game.getBatch(),
            uiCamera.viewportWidth,
            uiCamera.viewportHeight,
            playerHp,
            playerMp,
            playerCoins
        );

        touchControl.draw(game.getBatch());

        game.getBatch().end();
    }
    private void updateWorldCamera() {
        OrthographicCamera camera = (OrthographicCamera)viewport.getCamera();
        camera.zoom = WORLD_CAMERA_ZOOM;
        Rectangle playerBounds = getPlayerBounds(playerX, playerY);
        float targetX = playerBounds.x + playerBounds.width * 0.5f;
        float targetY = playerBounds.y + playerBounds.height * 0.5f;

        float halfWidth = camera.viewportWidth * camera.zoom * 0.5f;
        float halfHeight = camera.viewportHeight * camera.zoom * 0.5f;
        float clampedX = clampToWorld(targetX, halfWidth, mapPixelWidth - halfWidth);
        float clampedY = clampToWorld(targetY, halfHeight, mapPixelHeight - halfHeight);

        camera.position.set(clampedX, clampedY, 0f);
        camera.update();
    }

    private void movePlayerHorizontally(float distance) {
        float remaining = distance;
        while (!MathUtils.isZero(remaining, MOTION_EPSILON)) {
            float step = MathUtils.clamp(remaining, -MOTION_STEP, MOTION_STEP);
            Rectangle nextBounds = getPlayerBounds(playerX + step, playerY);
            if (collisionSystem.collidesWithTerrain(nextBounds)) {
                break;
            }
            playerX += step;
            remaining -= step;
        }
    }

    private boolean movePlayerVertically(float distance) {
        boolean blocked = false;
        float remaining = distance;
        while (!MathUtils.isZero(remaining, MOTION_EPSILON)) {
            float step = MathUtils.clamp(remaining, -MOTION_STEP, MOTION_STEP);
            Rectangle nextBounds = getPlayerBounds(playerX, playerY + step);
            if (collisionSystem.collidesWithTerrain(nextBounds)) {
                blocked = true;
                break;
            }
            playerY += step;
            remaining -= step;
        }
        return blocked;
    }

    private boolean isPlayerGrounded() {
        Rectangle playerBounds = getPlayerBounds(playerX, playerY);
        Rectangle sensor = new Rectangle(
            playerBounds.x + GROUND_SENSOR_INSET,
            playerBounds.y - GROUND_SENSOR_HEIGHT,
            Math.max(1f, playerBounds.width - GROUND_SENSOR_INSET * 2f),
            GROUND_SENSOR_HEIGHT
        );
        return collisionSystem.collidesWithTerrain(sensor);
    }
    private boolean fireBullet() {
        if (playerMp <= 0 || fireCooldownRemaining > 0f) {
            return false;
        }

        if (!bulletSystem.spawnFromPlayer(getPlayerBounds(playerX, playerY), BULLET_SPAWN_OFFSET)) {
            return false;
        }

        playerMp--;
        fireCooldownRemaining = FIRE_INTERVAL_SECONDS;
        recoilTimeRemaining = FIRE_RECOIL_DURATION;
        return true;
    }

    private Rectangle getPlayerBounds(float x, float y) {
        return BoundsUtils.getWorldBounds(x, y, playerWidth, playerCollisionLocalBounds, facingLeft);
    }
    private Array<GemState> loadGems(MapLayer objectsLayer) {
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

    private Array<AntState> loadAnts(MapLayer enemiesLayer) {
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

    private MapLayer findPlayerLayer() {
        MapLayer layer = map.getLayers().get(PLAYER_LAYER_NAME);
        if (layer != null) {
            return layer;
        }
        layer = map.getLayers().get(FALLBACK_PLAYER_LAYER_NAME);
        if (layer != null) {
            return layer;
        }
        throw new IllegalStateException("Missing player layer: " + PLAYER_LAYER_NAME);
    }

    private TiledMapTileMapObject findTileObject(MapLayer layer, String name) {
        for (MapObject mapObject : layer.getObjects()) {
            if (mapObject instanceof TiledMapTileMapObject && name.equals(mapObject.getName())) {
                return (TiledMapTileMapObject)mapObject;
            }
        }
        throw new IllegalStateException("Missing map object: " + name);
    }

    private TiledMapTileMapObject findOptionalTileObject(MapLayer layer, String name, TiledMapTileMapObject fallback) {
        for (MapObject mapObject : layer.getObjects()) {
            if (mapObject instanceof TiledMapTileMapObject && name.equals(mapObject.getName())) {
                return (TiledMapTileMapObject)mapObject;
            }
        }
        return fallback;
    }

    private TiledMapTileLayer requireTileLayer(String layerName) {
        MapLayer layer = requireLayer(layerName);
        if (!(layer instanceof TiledMapTileLayer)) {
            throw new IllegalStateException("Layer is not a tile layer: " + layerName);
        }
        return (TiledMapTileLayer)layer;
    }

    private MapLayer requireLayer(String layerName) {
        MapLayer layer = map.getLayers().get(layerName);
        if (layer == null) {
            throw new IllegalStateException("Missing layer: " + layerName);
        }
        return layer;
    }
    private void drawTile(TiledMapTile tile, float x, float y, float width, float height, boolean flipHorizontally, boolean flipVertically) {
        TextureRegion region = tile.getTextureRegion();
        float drawX = x;
        float drawY = y;
        float drawWidth = width;
        float drawHeight = height;

        if (flipHorizontally) {
            drawX += width;
            drawWidth = -width;
        }
        if (flipVertically) {
            drawY += height;
            drawHeight = -height;
        }

        game.getBatch().draw(region, drawX, drawY, drawWidth, drawHeight);
    }

    private TiledMapTile getPlayerVisualTile() {
        switch (playerVisualState) {
        case WALK_LEFT:
            return walkLeftTemplate.getTile();
        case WALK_RIGHT:
            return walkRightTemplate.getTile();
        case STAND_LEFT:
            return standLeftTemplate.getTile();
        case AIR:
            return airTemplate.getTile();
        case STAND_RIGHT:
        default:
            return standRightTemplate.getTile();
        }
    }

    private boolean getPlayerFlipHorizontally() {
        switch (playerVisualState) {
        case WALK_LEFT:
            return walkLeftTemplate.isFlipHorizontally();
        case WALK_RIGHT:
            return walkRightTemplate.isFlipHorizontally();
        case STAND_LEFT:
            return standLeftTemplate.isFlipHorizontally();
        case AIR:
            return facingLeft;
        case STAND_RIGHT:
        default:
            return standRightTemplate.isFlipHorizontally();
        }
    }

    private float clampToWorld(float value, float min, float max) {
        if (max < min) {
            return (min + max) * 0.5f;
        }
        return MathUtils.clamp(value, min, max);
    }

    private boolean matchesObject(TiledMapTileMapObject object, String expectedName, String expectedType) {
        String name = object.getName();
        String type = object.getProperties().get("type", String.class);
        return expectedName.equals(name) || expectedType.equals(type);
    }

    private float getObjectWidth(TiledMapTileMapObject object) {
        return getFloat(object.getProperties(), "width", object.getTile().getTextureRegion().getRegionWidth());
    }

    private float getObjectHeight(TiledMapTileMapObject object) {
        return getFloat(object.getProperties(), "height", object.getTile().getTextureRegion().getRegionHeight());
    }

    private int getIntProperty(MapObject object, String propertyName, int fallback) {
        Object value = object.getProperties().get(propertyName);
        return value instanceof Number ? ((Number)value).intValue() : fallback;
    }

    private float getFloat(MapProperties properties, String key, float fallback) {
        Object value = properties.get(key);
        return value instanceof Number ? ((Number)value).floatValue() : fallback;
    }
}
