package com.WellDive.screens;

import com.WellDive.Main;
import com.WellDive.input.InputHandler;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.maps.MapLayer;
import com.badlogic.gdx.maps.MapObject;
import com.badlogic.gdx.maps.MapProperties;
import com.badlogic.gdx.maps.objects.EllipseMapObject;
import com.badlogic.gdx.maps.objects.RectangleMapObject;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TiledMapTile;
import com.badlogic.gdx.maps.tiled.TiledMapTileLayer;
import com.badlogic.gdx.maps.tiled.TmjMapLoader;
import com.badlogic.gdx.maps.tiled.objects.TiledMapTileMapObject;
import com.badlogic.gdx.maps.tiled.renderers.OrthogonalTiledMapRenderer;
import com.badlogic.gdx.maps.tiled.tiles.AnimatedTiledMapTile;
import com.badlogic.gdx.maps.tiled.tiles.StaticTiledMapTile;
import com.badlogic.gdx.math.Ellipse;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.Array;

public class GameScreen extends BaseScreen {
    private static final String MAP_PATH = "maps/downwell/downwell.tmj";
    private static final String BREAKABLE_LAYER_NAME = "breakable";
    private static final String UNBREAKABLE_LAYER_NAME = "unbreakable";
    private static final String OBJECTS_LAYER_NAME = "objects";
    private static final String ENEMIES_LAYER_NAME = "enemies";
    private static final String PLAYER_LAYER_NAME = "player";
    private static final String FALLBACK_PLAYER_LAYER_NAME = "characters";

    private static final String PLAYER_STAND_RIGHT_OBJECT_NAME = "foxyStandRight";
    private static final String PLAYER_STAND_LEFT_OBJECT_NAME = "foxyStandLeft";
    private static final String PLAYER_WALK_LEFT_OBJECT_NAME = "foxyWalkLeft";
    private static final String PLAYER_WALK_RIGHT_OBJECT_NAME = "foxyWalkRight";
    private static final String PLAYER_IN_AIR_OBJECT_NAME = "foxyInAir";
    private static final String BULLET_TEMPLATE_NAME = "bullet_template";
    private static final String GEM_OBJECT_NAME = "gem";
    private static final String ANT_OBJECT_NAME = "ant";

    private static final String LEFT_HEART_PATH = "ui/HeartLeft.png";
    private static final String RIGHT_HEART_PATH = "ui/HeartRight.png";
    private static final String JUMP_HEART_PATH = "ui/HeartUp.png";

    private static final float PLAYER_MOVE_SPEED = 180f;
    private static final float ANT_MOVE_SPEED_TILES = 2f;
    private static final float JUMP_HEIGHT_TILES = 3f;
    private static final float GRAVITY_ACCELERATION_TILES = 24f;
    private static final float JUMP_LAUNCH_SPEED_TILES = 9f;
    private static final float JUMP_THRUST_ACCELERATION_TILES = 36f;
    private static final float MAX_FALL_SPEED_TILES = 9f;
    private static final float BULLET_SPEED_TILES = 12f;
    private static final float BULLET_MAX_DISTANCE_TILES = 5f;
    private static final float FIRE_INTERVAL_SECONDS = 0.12f;
    private static final float FIRE_RECOIL_DURATION = 0.5f;
    private static final float PLAYER_INVINCIBILITY_SECONDS = 3f;
    private static final float HUD_FONT_SCALE = 2.7f;
    private static final float MOTION_STEP = 1f;
    private static final float MOTION_EPSILON = 0.0001f;
    private static final float VISUAL_DIRECTION_THRESHOLD = 0.01f;
    private static final float GROUND_SENSOR_HEIGHT = 2f;
    private static final float GROUND_SENSOR_INSET = 2f;
    private static final float ANT_LEDGE_CHECK_DEPTH = 4f;
    private static final float ANT_LEDGE_CHECK_WIDTH = 3f;
    private static final float BULLET_SPAWN_OFFSET = 2f;
    private static final float PLAYER_STOMP_BOUNCE_FACTOR = 0.45f;
    private static final float INVINCIBILITY_BLINK_RATE = 12f;
    private static final float HUD_TEXT_SHADOW_OFFSET = 3f;
    private static final float HUD_MIN_MARGIN_X = 52f;
    private static final float HUD_MARGIN_X_RATIO = 0.055f;
    private static final float HUD_MIN_TOP_MARGIN = 44f;
    private static final float HUD_TOP_MARGIN_RATIO = 0.035f;
    private static final float HUD_HORIZONTAL_GAP = 42f;
    private static final float BUTTON_MAX_HEIGHT = 232f;
    private static final float BUTTON_HEIGHT_RATIO = 0.27f;
    private static final float BUTTON_MIN_SIDE_PADDING = 68f;
    private static final float BUTTON_SIDE_PADDING_RATIO = 0.085f;
    private static final float BUTTON_MIN_BOTTOM_PADDING = 54f;
    private static final float BUTTON_BOTTOM_PADDING_RATIO = 0.055f;
    private static final float BUTTON_GAP = 24f;
    private static final float WORLD_CAMERA_ZOOM = 0.45f;
    private static final float MINIMAP_MAX_WIDTH = 220f;
    private static final float MINIMAP_MAX_HEIGHT = 320f;
    private static final float MINIMAP_RIGHT_MARGIN = 28f;
    private static final float MINIMAP_TOP_MARGIN = 28f;
    private static final float MINIMAP_PADDING = 10f;
    private static final float MINIMAP_MIN_MARKER_RADIUS = 3f;
    private static final float MINIMAP_PLAYER_MARKER_RADIUS = 5f;
    private static final int MAX_TOUCH_POINTERS = 10;
    private static final int MAX_ACTIVE_BULLETS = 6;

    private static final Color MINIMAP_BACKGROUND_COLOR = new Color(0.07f, 0.09f, 0.12f, 1f);
    private static final Color MINIMAP_UNBREAKABLE_COLOR = new Color(0.88f, 0.9f, 0.95f, 1f);
    private static final Color MINIMAP_BREAKABLE_COLOR = new Color(0.55f, 0.6f, 0.68f, 1f);
    private static final Color MINIMAP_GEM_COLOR = new Color(0.86f, 0.49f, 0.95f, 1f);
    private static final Color MINIMAP_ANT_COLOR = new Color(0.96f, 0.35f, 0.22f, 1f);
    private static final Color MINIMAP_PLAYER_COLOR = new Color(0.28f, 0.9f, 1f, 1f);
    private static final Color MINIMAP_VIEWPORT_COLOR = new Color(1f, 0.92f, 0.42f, 1f);
    private static final Color MINIMAP_BORDER_COLOR = new Color(0.92f, 0.94f, 0.98f, 1f);

    private final InputHandler inputHandler = new InputHandler();

    private final TiledMap map;
    private final OrthogonalTiledMapRenderer mapRenderer;
    private final OrthographicCamera uiCamera = new OrthographicCamera();
    private final ShapeRenderer shapeRenderer = new ShapeRenderer();
    private final BitmapFont hudFont = new BitmapFont();
    private final Texture leftButtonTexture;
    private final Texture rightButtonTexture;
    private final Texture jumpButtonTexture;
    private final Rectangle leftButtonBounds = new Rectangle();
    private final Rectangle rightButtonBounds = new Rectangle();
    private final Rectangle jumpButtonBounds = new Rectangle();

    private final TiledMapTileLayer breakableLayer;
    private final TiledMapTileLayer unbreakableLayer;
    private final Array<GemState> gems = new Array<>();
    private final Array<AntState> ants = new Array<>();
    private final Array<BulletState> bullets = new Array<>();

    private final TiledMapTileMapObject standRightTemplate;
    private final TiledMapTileMapObject standLeftTemplate;
    private final TiledMapTileMapObject walkLeftTemplate;
    private final TiledMapTileMapObject walkRightTemplate;
    private final TiledMapTileMapObject airTemplate;
    private final Rectangle playerCollisionLocalBounds;

    private final TiledMapTile bulletTile;
    private final Rectangle bulletLocalBounds;

    private final float tileWidth;
    private final float tileHeight;
    private final float mapPixelWidth;
    private final float mapPixelHeight;
    private final float playerWidth;
    private final float playerHeight;
    private final float bulletWidth;
    private final float bulletHeight;
    private final float jumpMaxHeight;
    private final float gravityAcceleration;
    private final float jumpLaunchSpeed;
    private final float jumpThrustAcceleration;
    private final float maxFallSpeed;
    private final float bulletSpeed;
    private final float bulletMaxDistance;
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
    private boolean moveLeftPressed;
    private boolean moveRightPressed;
    private boolean jumpPressed;
    private boolean jumpPressedLastFrame;
    private boolean jumpJustPressed;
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
        leftButtonTexture = new Texture(Gdx.files.internal(LEFT_HEART_PATH));
        rightButtonTexture = new Texture(Gdx.files.internal(RIGHT_HEART_PATH));
        jumpButtonTexture = new Texture(Gdx.files.internal(JUMP_HEART_PATH));

        hudFont.getData().setScale(HUD_FONT_SCALE);
        hudFont.setUseIntegerPositions(false);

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
        bulletSpeed = mapMetrics.bulletSpeed;
        bulletMaxDistance = mapMetrics.bulletMaxDistance;
        antMoveSpeed = mapMetrics.antMoveSpeed;

        breakableLayer = requireTileLayer(BREAKABLE_LAYER_NAME);
        unbreakableLayer = requireTileLayer(UNBREAKABLE_LAYER_NAME);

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
        playerCollisionLocalBounds = getCombinedLocalBounds(standRightTemplate.getTile(), playerWidth, playerHeight);

        maxPlayerMp = initializePlayerState();

        BulletTemplate bulletTemplate = loadBulletTemplate(playerLayer);
        bulletTile = bulletTemplate.tile;
        bulletWidth = bulletTemplate.width;
        bulletHeight = bulletTemplate.height;
        bulletLocalBounds = bulletTemplate.localBounds;

        loadGems(objectsLayer);
        loadAnts(enemiesLayer);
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

    private BulletTemplate loadBulletTemplate(MapLayer playerLayer) {
        TiledMapTileMapObject bulletTemplateObject = findTileObject(playerLayer, BULLET_TEMPLATE_NAME);
        TiledMapTile tile = bulletTemplateObject.getTile();
        float width = getObjectWidth(bulletTemplateObject);
        float height = getObjectHeight(bulletTemplateObject);
        Rectangle localBounds = getCombinedLocalBounds(tile, width, height);
        return new BulletTemplate(tile, width, height, localBounds);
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
        jumpPressedLastFrame = jumpPressed;
    }

    private void updateGameState(float delta) {
        updateTouchControls();
        updateTimers(delta);
        updatePlayer(delta);
        updateAnts(delta);
        updateBullets(delta);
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
        drawGems();
        drawBullets();
        drawAnts();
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
        updateUiLayout(width, height);
        updateWorldCamera();
    }

    @Override
    public void dispose() {
        super.dispose();
        hudFont.dispose();
        shapeRenderer.dispose();
        leftButtonTexture.dispose();
        rightButtonTexture.dispose();
        jumpButtonTexture.dispose();
        mapRenderer.dispose();
        map.dispose();
    }

    private void updateTouchControls() {
        clearTouchState();

        float screenHeight = Gdx.graphics.getHeight();
        for (int pointer = 0; pointer < MAX_TOUCH_POINTERS; pointer++) {
            if (!Gdx.input.isTouched(pointer)) {
                continue;
            }

            float touchX = Gdx.input.getX(pointer);
            float touchY = screenHeight - Gdx.input.getY(pointer);

            if (leftButtonBounds.contains(touchX, touchY)) {
                moveLeftPressed = true;
            } else if (rightButtonBounds.contains(touchX, touchY)) {
                moveRightPressed = true;
            } else if (jumpButtonBounds.contains(touchX, touchY)) {
                jumpPressed = true;
            }
        }

        jumpJustPressed = jumpPressed && !jumpPressedLastFrame;
    }

    private void clearTouchState() {
        moveLeftPressed = false;
        moveRightPressed = false;
        jumpPressed = false;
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
        if (moveLeftPressed) {
            direction -= 1f;
        }
        if (moveRightPressed) {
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
        if (groundedBefore && jumpJustPressed) {
            startJump();
            return;
        }

        if (!groundedBefore && jumpJustPressed && airShotUnlocked) {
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
        if (!groundedBefore && !jumpPressed) {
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
        if (!jumping || !jumpPressed) {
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

    private void updateAnts(float delta) {
        for (AntState ant : ants) {
            if (!ant.alive) {
                continue;
            }

            float direction = ant.facingLeft ? -1f : 1f;
            float proposedX = ant.x + direction * antMoveSpeed * delta;

            if (collidesWithTerrain(getAntBodyBounds(ant, proposedX, ant.y)) || !hasGroundAhead(ant, proposedX)) {
                ant.facingLeft = !ant.facingLeft;
                continue;
            }

            ant.x = proposedX;
        }
    }

    private void updateBullets(float delta) {
        for (int i = bullets.size - 1; i >= 0; i--) {
            BulletState bullet = bullets.get(i);
            if (!updateBullet(bullet, delta)) {
                bullets.removeIndex(i);
            }
        }
    }

    private boolean updateBullet(BulletState bullet, float delta) {
        float remainingDistance = bulletSpeed * delta;
        while (remainingDistance > 0f) {
            float step = Math.min(MOTION_STEP, remainingDistance);
            bullet.y -= step;
            bullet.distanceTravelled += step;
            remainingDistance -= step;

            if (shouldRemoveBullet(bullet)) {
                return false;
            }

            if (!resolveBulletHit(getBulletBounds(bullet))) {
                return false;
            }
        }
        return true;
    }

    private boolean shouldRemoveBullet(BulletState bullet) {
        Rectangle bulletBounds = getBulletBounds(bullet);
        return bullet.distanceTravelled >= bulletMaxDistance || bulletBounds.y + bulletBounds.height < 0f;
    }

    private boolean resolveBulletHit(Rectangle bulletBounds) {
        AntState antHit = findAntHit(bulletBounds);
        if (antHit != null) {
            antHit.alive = false;
            return false;
        }

        TileHit breakableHit = findTerrainHit(bulletBounds, breakableLayer, false);
        if (breakableHit != null) {
            destroyBreakableTile(breakableHit);
            return false;
        }

        return findTerrainHit(bulletBounds, unbreakableLayer, false) == null;
    }

    private void destroyBreakableTile(TileHit breakableHit) {
        if (breakableHit.cellX >= 0 && breakableHit.cellY >= 0) {
            breakableLayer.setCell(breakableHit.cellX, breakableHit.cellY, null);
        }
    }

    private void resolveAntInteractions() {
        Rectangle playerBounds = getPlayerBounds(playerX, playerY);
        Rectangle stompBounds = createPlayerStompBounds(playerBounds);

        for (AntState ant : ants) {
            if (!ant.alive) {
                continue;
            }

            if (tryStompAnt(ant, stompBounds)) {
                continue;
            }

            if (invincibilityRemaining > 0f) {
                continue;
            }

            Rectangle antBodyBounds = getAntBodyBounds(ant, ant.x, ant.y);
            if (playerBounds.overlaps(antBodyBounds)) {
                playerHp = Math.max(0, playerHp - 1);
                invincibilityRemaining = PLAYER_INVINCIBILITY_SECONDS;
            }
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

    private boolean tryStompAnt(AntState ant, Rectangle stompBounds) {
        Rectangle antTopBounds = getAntTopBounds(ant, ant.x, ant.y);
        if (verticalVelocity > 0f || !stompBounds.overlaps(antTopBounds)) {
            return false;
        }

        ant.alive = false;
        verticalVelocity = jumpLaunchSpeed * PLAYER_STOMP_BOUNCE_FACTOR;
        jumping = false;
        recoilTimeRemaining = 0f;
        return true;
    }

    private void collectGems() {
        Rectangle playerBounds = getPlayerBounds(playerX, playerY);
        for (GemState gem : gems) {
            if (gem.collected) {
                continue;
            }

            if (playerBounds.overlaps(getGemBounds(gem))) {
                gem.collected = true;
                playerCoins += gem.value;
            }
        }
    }

    private void drawGems() {
        for (GemState gem : gems) {
            if (!gem.collected) {
                drawTile(gem.tile, gem.x, gem.y, gem.width, gem.height, gem.flipHorizontally, gem.flipVertically);
            }
        }
    }

    private void drawBullets() {
        for (BulletState bullet : bullets) {
            drawTile(bullet.tile, bullet.x, bullet.y, bullet.width, bullet.height, false, false);
        }
    }

    private void drawAnts() {
        for (AntState ant : ants) {
            if (ant.alive) {
                drawTile(ant.tile, ant.x, ant.y, ant.width, ant.height, ant.facingLeft, false);
            }
        }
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
        drawMinimap();
    }

    private void drawHudAndControls() {
        game.getBatch().setProjectionMatrix(uiCamera.combined);
        game.getBatch().begin();

        float hudMarginX = Math.max(HUD_MIN_MARGIN_X, uiCamera.viewportWidth * HUD_MARGIN_X_RATIO);
        float hudTopY = uiCamera.viewportHeight - Math.max(HUD_MIN_TOP_MARGIN, uiCamera.viewportHeight * HUD_TOP_MARGIN_RATIO);

        float cursorX = hudMarginX;
        cursorX += drawShadowedText("HP " + playerHp, cursorX, hudTopY, Color.SCARLET) + HUD_HORIZONTAL_GAP;
        cursorX += drawShadowedText("MP " + playerMp, cursorX, hudTopY, Color.CYAN) + HUD_HORIZONTAL_GAP;
        drawShadowedText("COINS " + playerCoins, cursorX, hudTopY, Color.GOLD);

        game.getBatch().draw(leftButtonTexture, leftButtonBounds.x, leftButtonBounds.y, leftButtonBounds.width, leftButtonBounds.height);
        game.getBatch().draw(rightButtonTexture, rightButtonBounds.x, rightButtonBounds.y, rightButtonBounds.width, rightButtonBounds.height);
        game.getBatch().draw(jumpButtonTexture, jumpButtonBounds.x, jumpButtonBounds.y, jumpButtonBounds.width, jumpButtonBounds.height);

        game.getBatch().end();
    }

    private void drawMinimap() {
        Rectangle minimapBounds = calculateMinimapBounds();
        Rectangle contentBounds = getMinimapContentBounds(minimapBounds);

        shapeRenderer.setProjectionMatrix(uiCamera.combined);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(MINIMAP_BACKGROUND_COLOR);
        shapeRenderer.rect(minimapBounds.x, minimapBounds.y, minimapBounds.width, minimapBounds.height);
        drawMinimapLayer(unbreakableLayer, contentBounds, MINIMAP_UNBREAKABLE_COLOR);
        drawMinimapLayer(breakableLayer, contentBounds, MINIMAP_BREAKABLE_COLOR);
        drawMinimapMarkers(contentBounds);
        shapeRenderer.end();

        shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
        shapeRenderer.setColor(MINIMAP_BORDER_COLOR);
        shapeRenderer.rect(minimapBounds.x, minimapBounds.y, minimapBounds.width, minimapBounds.height);
        drawMinimapViewport(contentBounds);
        shapeRenderer.end();
    }

    private Rectangle calculateMinimapBounds() {
        float mapAspect = mapPixelWidth / mapPixelHeight;
        float width = Math.min(MINIMAP_MAX_WIDTH, uiCamera.viewportWidth * 0.23f);
        float height = width / mapAspect;
        if (height > MINIMAP_MAX_HEIGHT) {
            height = MINIMAP_MAX_HEIGHT;
            width = height * mapAspect;
        }

        float x = uiCamera.viewportWidth - width - MINIMAP_RIGHT_MARGIN;
        float y = uiCamera.viewportHeight - height - MINIMAP_TOP_MARGIN;
        return new Rectangle(x, y, width, height);
    }

    private Rectangle getMinimapContentBounds(Rectangle minimapBounds) {
        float usableWidth = minimapBounds.width - MINIMAP_PADDING * 2f;
        float usableHeight = minimapBounds.height - MINIMAP_PADDING * 2f;
        float scale = Math.min(usableWidth / mapPixelWidth, usableHeight / mapPixelHeight);
        float contentWidth = mapPixelWidth * scale;
        float contentHeight = mapPixelHeight * scale;
        float contentX = minimapBounds.x + (minimapBounds.width - contentWidth) * 0.5f;
        float contentY = minimapBounds.y + (minimapBounds.height - contentHeight) * 0.5f;
        return new Rectangle(contentX, contentY, contentWidth, contentHeight);
    }

    private void drawMinimapLayer(TiledMapTileLayer layer, Rectangle contentBounds, Color color) {
        shapeRenderer.setColor(color);
        float cellWidth = contentBounds.width / layer.getWidth();
        float cellHeight = contentBounds.height / layer.getHeight();

        for (int cellY = 0; cellY < layer.getHeight(); cellY++) {
            for (int cellX = 0; cellX < layer.getWidth(); cellX++) {
                TiledMapTileLayer.Cell cell = layer.getCell(cellX, cellY);
                if (cell == null || cell.getTile() == null) {
                    continue;
                }
                shapeRenderer.rect(
                    contentBounds.x + cellX * cellWidth,
                    contentBounds.y + cellY * cellHeight,
                    cellWidth,
                    cellHeight
                );
            }
        }
    }

    private void drawMinimapMarkers(Rectangle contentBounds) {
        drawMinimapGems(contentBounds);
        drawMinimapAnts(contentBounds);
        drawMinimapPlayer(contentBounds);
    }

    private void drawMinimapGems(Rectangle contentBounds) {
        shapeRenderer.setColor(MINIMAP_GEM_COLOR);
        for (GemState gem : gems) {
            if (gem.collected) {
                continue;
            }
            Rectangle gemBounds = getGemBounds(gem);
            drawMinimapCircle(contentBounds, getBoundsCenterX(gemBounds), getBoundsCenterY(gemBounds), MINIMAP_MIN_MARKER_RADIUS);
        }
    }

    private void drawMinimapAnts(Rectangle contentBounds) {
        shapeRenderer.setColor(MINIMAP_ANT_COLOR);
        for (AntState ant : ants) {
            if (!ant.alive) {
                continue;
            }
            Rectangle antBounds = getAntBodyBounds(ant, ant.x, ant.y);
            drawMinimapCircle(contentBounds, getBoundsCenterX(antBounds), getBoundsCenterY(antBounds), MINIMAP_MIN_MARKER_RADIUS);
        }
    }

    private void drawMinimapPlayer(Rectangle contentBounds) {
        shapeRenderer.setColor(MINIMAP_PLAYER_COLOR);
        Rectangle playerBounds = getPlayerBounds(playerX, playerY);
        drawMinimapCircle(contentBounds, getBoundsCenterX(playerBounds), getBoundsCenterY(playerBounds), MINIMAP_PLAYER_MARKER_RADIUS);
    }

    private void drawMinimapViewport(Rectangle contentBounds) {
        OrthographicCamera camera = (OrthographicCamera)viewport.getCamera();
        float viewWidth = camera.viewportWidth * camera.zoom;
        float viewHeight = camera.viewportHeight * camera.zoom;
        float viewX = camera.position.x - viewWidth * 0.5f;
        float viewY = camera.position.y - viewHeight * 0.5f;

        Rectangle viewportRect = worldToMinimapRect(contentBounds, viewX, viewY, viewWidth, viewHeight);
        shapeRenderer.setColor(MINIMAP_VIEWPORT_COLOR);
        shapeRenderer.rect(viewportRect.x, viewportRect.y, viewportRect.width, viewportRect.height);
    }

    private Rectangle worldToMinimapRect(Rectangle contentBounds, float worldX, float worldY, float worldWidth, float worldHeight) {
        float scaleX = contentBounds.width / mapPixelWidth;
        float scaleY = contentBounds.height / mapPixelHeight;
        return new Rectangle(
            contentBounds.x + worldX * scaleX,
            contentBounds.y + worldY * scaleY,
            worldWidth * scaleX,
            worldHeight * scaleY
        );
    }

    private void drawMinimapCircle(Rectangle contentBounds, float worldX, float worldY, float radius) {
        float minimapX = contentBounds.x + worldX * (contentBounds.width / mapPixelWidth);
        float minimapY = contentBounds.y + worldY * (contentBounds.height / mapPixelHeight);
        shapeRenderer.circle(minimapX, minimapY, radius, 10);
    }

    private float getBoundsCenterX(Rectangle bounds) {
        return bounds.x + bounds.width * 0.5f;
    }

    private float getBoundsCenterY(Rectangle bounds) {
        return bounds.y + bounds.height * 0.5f;
    }

    private float drawShadowedText(String text, float x, float y, Color color) {
        hudFont.setColor(Color.BLACK);
        hudFont.draw(game.getBatch(), text, x + HUD_TEXT_SHADOW_OFFSET, y - HUD_TEXT_SHADOW_OFFSET);
        hudFont.setColor(color);
        float width = hudFont.draw(game.getBatch(), text, x, y).width;
        hudFont.setColor(Color.WHITE);
        return width;
    }

    private void updateUiLayout(int screenWidth, int screenHeight) {
        float buttonHeight = Math.min(BUTTON_MAX_HEIGHT, screenHeight * BUTTON_HEIGHT_RATIO);
        float leftWidth = scaleWidth(leftButtonTexture, buttonHeight);
        float rightWidth = scaleWidth(rightButtonTexture, buttonHeight);
        float jumpWidth = scaleWidth(jumpButtonTexture, buttonHeight);
        float sidePadding = Math.max(BUTTON_MIN_SIDE_PADDING, screenWidth * BUTTON_SIDE_PADDING_RATIO);
        float bottomPadding = Math.max(BUTTON_MIN_BOTTOM_PADDING, screenHeight * BUTTON_BOTTOM_PADDING_RATIO);

        leftButtonBounds.set(sidePadding, bottomPadding, leftWidth, buttonHeight);
        rightButtonBounds.set(leftButtonBounds.x + leftWidth + BUTTON_GAP, bottomPadding, rightWidth, buttonHeight);
        jumpButtonBounds.set(screenWidth - jumpWidth - sidePadding, bottomPadding, jumpWidth, buttonHeight);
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
            if (collidesWithTerrain(nextBounds)) {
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
            if (collidesWithTerrain(nextBounds)) {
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
        return collidesWithTerrain(sensor);
    }

    private boolean hasGroundAhead(AntState ant, float proposedX) {
        Rectangle body = getAntBodyBounds(ant, proposedX, ant.y);
        float probeX = ant.facingLeft ? body.x - ANT_LEDGE_CHECK_WIDTH : body.x + body.width;
        Rectangle probe = new Rectangle(probeX, body.y - ANT_LEDGE_CHECK_DEPTH, ANT_LEDGE_CHECK_WIDTH, ANT_LEDGE_CHECK_DEPTH);
        return collidesWithTerrain(probe);
    }

    private boolean fireBullet() {
        if (playerMp <= 0 || fireCooldownRemaining > 0f || bullets.size >= MAX_ACTIVE_BULLETS) {
            return false;
        }

        Rectangle playerBounds = getPlayerBounds(playerX, playerY);
        float bulletBoundsX = playerBounds.x + playerBounds.width * 0.5f - bulletLocalBounds.width * 0.5f;
        float bulletBoundsY = playerBounds.y - bulletLocalBounds.height - BULLET_SPAWN_OFFSET;

        BulletState bullet = new BulletState();
        bullet.tile = bulletTile;
        bullet.width = bulletWidth;
        bullet.height = bulletHeight;
        bullet.x = bulletBoundsX - bulletLocalBounds.x;
        bullet.y = bulletBoundsY - bulletLocalBounds.y;
        bullet.distanceTravelled = 0f;
        bullets.add(bullet);

        playerMp--;
        fireCooldownRemaining = FIRE_INTERVAL_SECONDS;
        recoilTimeRemaining = FIRE_RECOIL_DURATION;
        return true;
    }

    private Rectangle getPlayerBounds(float x, float y) {
        return getWorldBounds(x, y, playerWidth, playerCollisionLocalBounds, facingLeft);
    }

    private Rectangle getBulletBounds(BulletState bullet) {
        return getWorldBounds(bullet.x, bullet.y, bullet.width, bulletLocalBounds, false);
    }

    private Rectangle getGemBounds(GemState gem) {
        return getWorldBounds(gem.x, gem.y, gem.width, gem.localBounds, gem.flipHorizontally);
    }

    private Rectangle getAntBodyBounds(AntState ant, float x, float y) {
        return getWorldBounds(x, y, ant.width, ant.bodyLocalBounds, ant.facingLeft);
    }

    private Rectangle getAntTopBounds(AntState ant, float x, float y) {
        return getWorldBounds(x, y, ant.width, ant.topLocalBounds, ant.facingLeft);
    }

    private Rectangle getAntHitBounds(AntState ant) {
        return getWorldBounds(ant.x, ant.y, ant.width, ant.hitLocalBounds, ant.facingLeft);
    }

    private Rectangle getWorldBounds(float objectX, float objectY, float objectWidth, Rectangle localBounds, boolean flipHorizontally) {
        float worldX = objectX + localBounds.x;
        if (flipHorizontally) {
            worldX = objectX + objectWidth - localBounds.x - localBounds.width;
        }
        return new Rectangle(worldX, objectY + localBounds.y, localBounds.width, localBounds.height);
    }

    private boolean collidesWithTerrain(Rectangle bounds) {
        if (bounds.x < 0f || bounds.y < 0f || bounds.x + bounds.width > mapPixelWidth || bounds.y + bounds.height > mapPixelHeight) {
            return true;
        }
        return findTerrainHit(bounds, breakableLayer, false) != null || findTerrainHit(bounds, unbreakableLayer, false) != null;
    }

    private TileHit findTerrainHit(Rectangle bounds, TiledMapTileLayer layer, boolean ignoreOutside) {
        if (!ignoreOutside && (bounds.x < 0f || bounds.y < 0f || bounds.x + bounds.width > mapPixelWidth || bounds.y + bounds.height > mapPixelHeight)) {
            return new TileHit(-1, -1);
        }

        int minCellX = Math.max(0, (int)Math.floor(bounds.x / tileWidth));
        int maxCellX = Math.min(layer.getWidth() - 1, (int)Math.floor((bounds.x + bounds.width - 0.001f) / tileWidth));
        int minCellY = Math.max(0, (int)Math.floor(bounds.y / tileHeight));
        int maxCellY = Math.min(layer.getHeight() - 1, (int)Math.floor((bounds.y + bounds.height - 0.001f) / tileHeight));

        for (int cellY = minCellY; cellY <= maxCellY; cellY++) {
            for (int cellX = minCellX; cellX <= maxCellX; cellX++) {
                TiledMapTileLayer.Cell cell = layer.getCell(cellX, cellY);
                if (cell == null || cell.getTile() == null) {
                    continue;
                }

                Rectangle tileBounds = getCombinedLocalBounds(cell.getTile(), tileWidth, tileHeight);
                Rectangle worldBounds = new Rectangle(
                    cellX * tileWidth + tileBounds.x,
                    cellY * tileHeight + tileBounds.y,
                    tileBounds.width,
                    tileBounds.height
                );

                if (worldBounds.overlaps(bounds)) {
                    return new TileHit(cellX, cellY);
                }
            }
        }

        return null;
    }

    private AntState findAntHit(Rectangle bulletBounds) {
        for (AntState ant : ants) {
            if (ant.alive && getAntHitBounds(ant).overlaps(bulletBounds)) {
                return ant;
            }
        }
        return null;
    }

    private void loadGems(MapLayer objectsLayer) {
        for (MapObject mapObject : objectsLayer.getObjects()) {
            if (!(mapObject instanceof TiledMapTileMapObject)) {
                continue;
            }

            TiledMapTileMapObject object = (TiledMapTileMapObject)mapObject;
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
            gem.localBounds = getCombinedLocalBounds(gem.tile, gem.width, gem.height);
            gem.flipHorizontally = object.isFlipHorizontally();
            gem.flipVertically = object.isFlipVertically();
            gem.value = getIntProperty(object, "value", 1);
            gems.add(gem);
        }
    }

    private void loadAnts(MapLayer enemiesLayer) {
        for (MapObject mapObject : enemiesLayer.getObjects()) {
            if (!(mapObject instanceof TiledMapTileMapObject)) {
                continue;
            }

            TiledMapTileMapObject object = (TiledMapTileMapObject)mapObject;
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
            ant.bodyLocalBounds = getNamedLocalBounds(ant.tile, ant.width, ant.height, "bottom");
            if (ant.bodyLocalBounds == null) {
                ant.bodyLocalBounds = getCombinedLocalBounds(ant.tile, ant.width, ant.height);
            }
            ant.topLocalBounds = getNamedLocalBounds(ant.tile, ant.width, ant.height, "top");
            if (ant.topLocalBounds == null) {
                ant.topLocalBounds = new Rectangle(
                    ant.bodyLocalBounds.x,
                    ant.bodyLocalBounds.y + ant.bodyLocalBounds.height * 0.55f,
                    ant.bodyLocalBounds.width,
                    ant.bodyLocalBounds.height * 0.45f
                );
            }
            ant.hitLocalBounds = union(ant.bodyLocalBounds, ant.topLocalBounds);
            ant.facingLeft = object.isFlipHorizontally();
            ants.add(ant);
        }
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

    private Rectangle getCombinedLocalBounds(TiledMapTile tile, float objectWidth, float objectHeight) {
        Array<Rectangle> localBounds = new Array<>();
        collectLocalBounds(tile, objectWidth, objectHeight, null, localBounds);
        if (localBounds.size == 0) {
            return new Rectangle(0f, 0f, objectWidth, objectHeight);
        }
        return combine(localBounds);
    }

    private Rectangle getNamedLocalBounds(TiledMapTile tile, float objectWidth, float objectHeight, String objectName) {
        Array<Rectangle> localBounds = new Array<>();
        collectLocalBounds(tile, objectWidth, objectHeight, objectName, localBounds);
        if (localBounds.size == 0) {
            return null;
        }
        return combine(localBounds);
    }

    private void collectLocalBounds(TiledMapTile tile, float objectWidth, float objectHeight, String objectName, Array<Rectangle> out) {
        if (tile instanceof AnimatedTiledMapTile) {
            StaticTiledMapTile[] frameTiles = ((AnimatedTiledMapTile)tile).getFrameTiles();
            for (StaticTiledMapTile frameTile : frameTiles) {
                collectLocalBounds(frameTile, objectWidth, objectHeight, objectName, out);
            }
            return;
        }

        if (tile.getTextureRegion() == null) {
            return;
        }

        float regionWidth = tile.getTextureRegion().getRegionWidth();
        float regionHeight = tile.getTextureRegion().getRegionHeight();
        float scaleX = regionWidth == 0f ? 1f : objectWidth / regionWidth;
        float scaleY = regionHeight == 0f ? 1f : objectHeight / regionHeight;

        for (MapObject collisionObject : tile.getObjects()) {
            if (objectName != null && !objectName.equalsIgnoreCase(collisionObject.getName())) {
                continue;
            }

            Rectangle scaledBounds = toScaledLocalBounds(collisionObject, scaleX, scaleY);
            if (scaledBounds != null) {
                out.add(scaledBounds);
            }
        }
    }

    private Rectangle toScaledLocalBounds(MapObject collisionObject, float scaleX, float scaleY) {
        if (collisionObject instanceof RectangleMapObject) {
            Rectangle rectangle = ((RectangleMapObject)collisionObject).getRectangle();
            return new Rectangle(
                rectangle.x * scaleX,
                rectangle.y * scaleY,
                rectangle.width * scaleX,
                rectangle.height * scaleY
            );
        }

        if (collisionObject instanceof EllipseMapObject) {
            Ellipse ellipse = ((EllipseMapObject)collisionObject).getEllipse();
            return new Rectangle(
                ellipse.x * scaleX,
                ellipse.y * scaleY,
                ellipse.width * scaleX,
                ellipse.height * scaleY
            );
        }

        return null;
    }

    private Rectangle combine(Array<Rectangle> bounds) {
        Rectangle combined = copy(bounds.first());
        for (int i = 1; i < bounds.size; i++) {
            combined = union(combined, bounds.get(i));
        }
        return combined;
    }

    private Rectangle union(Rectangle first, Rectangle second) {
        float minX = Math.min(first.x, second.x);
        float minY = Math.min(first.y, second.y);
        float maxX = Math.max(first.x + first.width, second.x + second.width);
        float maxY = Math.max(first.y + first.height, second.y + second.height);
        return new Rectangle(minX, minY, maxX - minX, maxY - minY);
    }

    private Rectangle copy(Rectangle rectangle) {
        return new Rectangle(rectangle.x, rectangle.y, rectangle.width, rectangle.height);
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

    private float scaleWidth(Texture texture, float targetHeight) {
        return texture.getWidth() * (targetHeight / texture.getHeight());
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

    private static final class MapMetrics {
        private final float tileWidth;
        private final float tileHeight;
        private final float mapPixelWidth;
        private final float mapPixelHeight;
        private final float jumpMaxHeight;
        private final float gravityAcceleration;
        private final float jumpLaunchSpeed;
        private final float jumpThrustAcceleration;
        private final float maxFallSpeed;
        private final float bulletSpeed;
        private final float bulletMaxDistance;
        private final float antMoveSpeed;

        private MapMetrics(
            float tileWidth,
            float tileHeight,
            float mapPixelWidth,
            float mapPixelHeight,
            float jumpMaxHeight,
            float gravityAcceleration,
            float jumpLaunchSpeed,
            float jumpThrustAcceleration,
            float maxFallSpeed,
            float bulletSpeed,
            float bulletMaxDistance,
            float antMoveSpeed
        ) {
            this.tileWidth = tileWidth;
            this.tileHeight = tileHeight;
            this.mapPixelWidth = mapPixelWidth;
            this.mapPixelHeight = mapPixelHeight;
            this.jumpMaxHeight = jumpMaxHeight;
            this.gravityAcceleration = gravityAcceleration;
            this.jumpLaunchSpeed = jumpLaunchSpeed;
            this.jumpThrustAcceleration = jumpThrustAcceleration;
            this.maxFallSpeed = maxFallSpeed;
            this.bulletSpeed = bulletSpeed;
            this.bulletMaxDistance = bulletMaxDistance;
            this.antMoveSpeed = antMoveSpeed;
        }
    }

    private static final class PlayerTemplates {
        private final TiledMapTileMapObject standRightTemplate;
        private final TiledMapTileMapObject standLeftTemplate;
        private final TiledMapTileMapObject walkLeftTemplate;
        private final TiledMapTileMapObject walkRightTemplate;
        private final TiledMapTileMapObject airTemplate;

        private PlayerTemplates(
            TiledMapTileMapObject standRightTemplate,
            TiledMapTileMapObject standLeftTemplate,
            TiledMapTileMapObject walkLeftTemplate,
            TiledMapTileMapObject walkRightTemplate,
            TiledMapTileMapObject airTemplate
        ) {
            this.standRightTemplate = standRightTemplate;
            this.standLeftTemplate = standLeftTemplate;
            this.walkLeftTemplate = walkLeftTemplate;
            this.walkRightTemplate = walkRightTemplate;
            this.airTemplate = airTemplate;
        }
    }

    private static final class BulletTemplate {
        private final TiledMapTile tile;
        private final float width;
        private final float height;
        private final Rectangle localBounds;

        private BulletTemplate(TiledMapTile tile, float width, float height, Rectangle localBounds) {
            this.tile = tile;
            this.width = width;
            this.height = height;
            this.localBounds = localBounds;
        }
    }

    private static final class GemState {
        private TiledMapTile tile;
        private Rectangle localBounds;
        private float x;
        private float y;
        private float width;
        private float height;
        private int value;
        private boolean flipHorizontally;
        private boolean flipVertically;
        private boolean collected;
    }

    private static final class BulletState {
        private TiledMapTile tile;
        private float x;
        private float y;
        private float width;
        private float height;
        private float distanceTravelled;
    }

    private static final class AntState {
        private TiledMapTile tile;
        private Rectangle bodyLocalBounds;
        private Rectangle topLocalBounds;
        private Rectangle hitLocalBounds;
        private float x;
        private float y;
        private float width;
        private float height;
        private boolean facingLeft;
        private boolean alive = true;
    }

    private static final class TileHit {
        private final int cellX;
        private final int cellY;

        private TileHit(int cellX, int cellY) {
            this.cellX = cellX;
            this.cellY = cellY;
        }
    }

    private enum PlayerVisualState {
        STAND_RIGHT,
        STAND_LEFT,
        WALK_RIGHT,
        WALK_LEFT,
        AIR
    }
}
