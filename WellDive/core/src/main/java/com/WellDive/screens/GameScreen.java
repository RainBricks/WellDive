package com.WellDive.screens;

import com.WellDive.Main;
import com.WellDive.input.InputHandler;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.maps.MapLayer;
import com.badlogic.gdx.maps.tiled.objects.TiledMapTileMapObject;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.Array;

import com.WellDive.game.map.MapMetrics;
import com.WellDive.game.map.TileHit;
import com.WellDive.game.state.AntState;
import com.WellDive.game.state.GemState;
import com.WellDive.game.state.PlayerState;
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
import com.WellDive.systems.PlayerSystem;
import com.WellDive.systems.MapSystem;
import com.WellDive.systems.ObjectLoader;
import com.WellDive.systems.CameraSystem;
public class GameScreen extends BaseScreen {

    private final InputHandler inputHandler = new InputHandler();
    private final TouchControl touchControl = new TouchControl();
    private final Hud hud = new Hud();
    private final OrthographicCamera uiCamera = new OrthographicCamera();
    private final MinimapRenderer minimapRenderer = new MinimapRenderer();
    private final Array<Rectangle> minimapGemBounds = new Array<>();
    private final Array<Rectangle> minimapAntBounds = new Array<>();
    private final EnemySystem enemySystem;
    private final CollectibleSystem collectibleSystem;
    private final CollisionSystem collisionSystem;
    private final BulletSystem bulletSystem;
    private final BulletSystem.BulletImpactHandler bulletImpactHandler = new BulletSystem.BulletImpactHandler() {
        @Override
        public boolean handleAntHit(Rectangle bulletBounds) {
            boolean hit = enemySystem.handleBulletHit(bulletBounds);
            if (hit) {
                playerState.coins += 5;
            }
            return hit;
        }
        @Override
        public void handleBreakableTileHit(TileHit tileHit) {
            destroyBreakableTile(tileHit);
        }
    };
    private final ObjectLoader objectLoader = new ObjectLoader();
    private final CameraSystem cameraSystem;

    private final float jumpLaunchSpeed;
    private final PlayerState playerState = new PlayerState();
    private final PlayerSystem playerSystem;
    private final MapSystem mapSystem;

    public GameScreen(Main game) {
        super(game);

        mapSystem = new MapSystem();

        MapMetrics mapMetrics = mapSystem.getMapMetrics();
        float jumpMaxHeight = mapMetrics.jumpMaxHeight;
        float gravityAcceleration = mapMetrics.gravityAcceleration;
        jumpLaunchSpeed = mapMetrics.jumpLaunchSpeed;
        float jumpThrustAcceleration = mapMetrics.jumpThrustAcceleration;
        float maxFallSpeed = mapMetrics.maxFallSpeed;
        float antMoveSpeed = mapMetrics.antMoveSpeed;

        float resolvedBulletSpeed = mapMetrics.bulletSpeed;
        float resolvedBulletMaxDistance = mapMetrics.bulletMaxDistance;

        collisionSystem = new CollisionSystem(
            mapSystem.getMapMetrics().tileWidth,
            mapSystem.getMapMetrics().tileHeight,
            mapSystem.getMapMetrics().mapPixelWidth,
            mapSystem.getMapMetrics().mapPixelHeight,
            mapSystem.getBreakableLayer(),
            mapSystem.getUnbreakableLayer()
        );

        PlayerTemplates playerTemplates = objectLoader.loadPlayerTemplates(mapSystem.getPlayerLayer());
        TiledMapTileMapObject standRightTemplate = playerTemplates.standRightTemplate;
        TiledMapTileMapObject standLeftTemplate = playerTemplates.standLeftTemplate;
        TiledMapTileMapObject walkLeftTemplate = playerTemplates.walkLeftTemplate;
        TiledMapTileMapObject walkRightTemplate = playerTemplates.walkRightTemplate;
        TiledMapTileMapObject airTemplate = playerTemplates.airTemplate;

        float playerWidth = objectLoader.getObjectWidth(standRightTemplate);
        float playerHeight = objectLoader.getObjectHeight(standRightTemplate);
        Rectangle playerCollisionLocalBounds = BoundsUtils.getCombinedLocalBounds(
            standRightTemplate.getTile(),
            playerWidth,
            playerHeight
        );
        playerState.maxMp = objectLoader.initializePlayerState(standRightTemplate, playerState);

        BulletTemplates bulletTemplate = objectLoader.loadBulletTemplate(mapSystem.getPlayerLayer());
        bulletSystem = new BulletSystem(
            bulletTemplate.tile,
            bulletTemplate.width,
            bulletTemplate.height,
            bulletTemplate.localBounds,
            resolvedBulletSpeed,
            resolvedBulletMaxDistance,
            MAX_ACTIVE_BULLETS,
            mapSystem.getBreakableLayer(),
            mapSystem.getUnbreakableLayer(),
            collisionSystem
        );

        MapLayer objectsLayer = mapSystem.getObjectsLayer();
        MapLayer enemiesLayer = mapSystem.getEnemiesLayer();
        Array<GemState> loadedGems = objectLoader.loadGems(objectsLayer);
        Array<AntState> loadedAnts = objectLoader.loadAnts(enemiesLayer);
        collectibleSystem = new CollectibleSystem(loadedGems);
        enemySystem = new EnemySystem(loadedAnts, antMoveSpeed, collisionSystem);
        mapSystem.hideObjectLayers();

        playerSystem = new PlayerSystem(
            playerState,
            touchControl,
            collisionSystem,
            bulletSystem,
            standRightTemplate,
            standLeftTemplate,
            walkLeftTemplate,
            walkRightTemplate,
            airTemplate,
            playerWidth,
            playerHeight,
            playerCollisionLocalBounds,
            jumpMaxHeight,
            gravityAcceleration,
            jumpLaunchSpeed,
            jumpThrustAcceleration,
            maxFallSpeed
        );

        cameraSystem = new CameraSystem(
            mapSystem.getMapMetrics().mapPixelWidth,
            mapSystem.getMapMetrics().mapPixelHeight
        );
    }
    private boolean shouldRestart() {
        return playerState.hp <= 0;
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
        playerSystem.updateTimers(delta);
        playerSystem.update(delta);
        enemySystem.update(delta);
        bulletSystem.update(delta, MOTION_STEP, bulletImpactHandler);
        resolveAntInteractions();
        collectGems();
    }

    private void renderWorld() {
        beginFrame();
        cameraSystem.update(
            (OrthographicCamera) viewport.getCamera(),
            playerSystem.getPlayerBounds(),
            WORLD_CAMERA_ZOOM
        );
        mapSystem.render((OrthographicCamera) viewport.getCamera());
    }

    private void drawWorldEntities() {
        game.getBatch().begin();
        collectibleSystem.draw(game.getBatch());
        bulletSystem.draw(game.getBatch());
        enemySystem.draw(game.getBatch());
        playerSystem.draw(game.getBatch());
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
        cameraSystem.update(
            (OrthographicCamera) viewport.getCamera(),
            playerSystem.getPlayerBounds(),
            WORLD_CAMERA_ZOOM
        );
    }

    @Override
    public void dispose() {
        super.dispose();
        hud.dispose();
        minimapRenderer.dispose();
        touchControl.dispose();
        mapSystem.dispose();
    }

    private Array<Rectangle> collectMinimapGemBounds() {
        collectibleSystem.collectMinimapBounds(minimapGemBounds);
        return minimapGemBounds;
    }

    private Array<Rectangle> collectMinimapAntBounds() {
        enemySystem.collectMinimapBounds(minimapAntBounds);
        return minimapAntBounds;
    }

    private void destroyBreakableTile(TileHit breakableHit) {
        if (breakableHit.cellX >= 0 && breakableHit.cellY >= 0) {
            mapSystem.getBreakableLayer().setCell(breakableHit.cellX, breakableHit.cellY, null);
        }
    }

    private void resolveAntInteractions() {
        Rectangle playerBounds = playerSystem.getPlayerBounds();
        Rectangle stompBounds = createPlayerStompBounds(playerBounds);

        EnemySystem.InteractionResult result = enemySystem.resolvePlayerInteractions(
            playerBounds,
            stompBounds,
            playerState.verticalVelocity,
            jumpLaunchSpeed,
            PLAYER_STOMP_BOUNCE_FACTOR,
            playerState.invincibilityRemaining > 0f
        );

        if (result.stompedEnemy) {
            playerState.coins += 5;
            playerSystem.applyEnemyBounce(result.bounceVelocity);
        }

        if (result.damageTaken > 0) {
            playerState.hp = Math.max(0, playerState.hp - result.damageTaken);
            playerState.invincibilityRemaining = PLAYER_INVINCIBILITY_SECONDS;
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
        Rectangle playerBounds = playerSystem.getPlayerBounds();
        playerState.coins += collectibleSystem.collectCoins(playerBounds);
    }
    private void drawUi() {
        drawHudAndControls();

        minimapRenderer.draw(
            uiCamera,
            (OrthographicCamera) viewport.getCamera(),
            mapSystem.getMapMetrics().mapPixelWidth,
            mapSystem.getMapMetrics().mapPixelHeight,
            mapSystem.getUnbreakableLayer(),
            mapSystem.getBreakableLayer(),
            playerSystem.getPlayerBounds(),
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
            playerState.hp,
            playerState.mp,
            playerState.coins
        );

        touchControl.draw(game.getBatch());

        game.getBatch().end();
    }
}
