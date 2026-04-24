package com.WellDive.ecs.systems;

import com.WellDive.ecs.components.*;
import com.WellDive.game.state.PlayerVisualState;
import com.badlogic.ashley.core.ComponentMapper;
import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.Family;
import com.badlogic.ashley.systems.IteratingSystem;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.maps.tiled.objects.TiledMapTileMapObject;

import static com.WellDive.game.GameConfig.INVINCIBILITY_BLINK_RATE;

/**
 * System responsible for rendering all entities with a VisualComponent.
 */
public class RenderSystem extends IteratingSystem {
    private final ComponentMapper<TransformComponent> tm = ComponentMapper.getFor(TransformComponent.class);
    private final ComponentMapper<VisualComponent> vm = ComponentMapper.getFor(VisualComponent.class);
    private final ComponentMapper<PlayerStatsComponent> sm = ComponentMapper.getFor(PlayerStatsComponent.class);
    private final ComponentMapper<CollisionComponent> cm = ComponentMapper.getFor(CollisionComponent.class);

    private final SpriteBatch batch;

    public RenderSystem(SpriteBatch batch) {
        super(Family.all(TransformComponent.class, VisualComponent.class).get());
        this.batch = batch;
        // Disable automatic processing by engine.update(delta)
        // as rendering must happen in the render phase with a camera.
        setProcessing(false);
    }

    /**
     * Manually trigger rendering with a camera.
     */
    public void render(OrthographicCamera camera) {
        batch.setProjectionMatrix(camera.combined);
        batch.begin();
        // Since processing is disabled, we manually call forceUpdate to trigger processEntity for all matches
        forceUpdate();
        batch.end();
    }

    private void forceUpdate() {
        for (Entity entity : getEntities()) {
            processEntity(entity, 0);
        }
    }

    @Override
    protected void processEntity(Entity entity, float deltaTime) {
        TransformComponent transform = tm.get(entity);
        VisualComponent visual = vm.get(entity);
        PlayerStatsComponent stats = sm.get(entity);
        CollisionComponent collision = cm.get(entity);

        if (stats != null && shouldHidePlayerForBlink(stats.invincibilityRemaining)) {
            return;
        }

        TiledMapTileMapObject template = getTemplate(visual, stats);
        if (template == null) return;

        float drawX = transform.x;
        float drawWidth = collision.width;
        float drawHeight = collision.height;

        boolean flip = getFlip(template, stats, transform.facingLeft);
        if (flip) {
            drawX += drawWidth;
            drawWidth = -drawWidth;
        }

        batch.draw(
            template.getTile().getTextureRegion(),
            drawX,
            transform.y,
            drawWidth,
            drawHeight
        );
    }

    private boolean shouldHidePlayerForBlink(float invincibilityRemaining) {
        return invincibilityRemaining > 0f
            && ((int) (invincibilityRemaining * INVINCIBILITY_BLINK_RATE) % 2 == 0);
    }

    private TiledMapTileMapObject getTemplate(VisualComponent visual, PlayerStatsComponent stats) {
        if (stats == null) return visual.standRightTemplate;

        switch (stats.visualState) {
            case WALK_LEFT: return visual.walkLeftTemplate;
            case WALK_RIGHT: return visual.walkRightTemplate;
            case STAND_LEFT: return visual.standLeftTemplate;
            case AIR: return visual.airTemplate;
            default: return visual.standRightTemplate;
        }
    }

    private boolean getFlip(TiledMapTileMapObject template, PlayerStatsComponent stats, boolean facingLeft) {
        if (stats == null) return false;
        if (stats.visualState == PlayerVisualState.AIR) return facingLeft;
        return template.isFlipHorizontally();
    }
}
