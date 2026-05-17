package com.WellDive.ecs.systems;

import com.WellDive.ecs.components.*;
import com.WellDive.game.state.VisualState;
import com.badlogic.ashley.core.ComponentMapper;
import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.Family;
import com.badlogic.ashley.systems.IteratingSystem;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.maps.tiled.objects.TiledMapTileMapObject;

import static com.WellDive.game.GameConfig.INVINCIBILITY_BLINK_RATE;

/**
 * System responsible for rendering all entities with a VisualComponent.
 */
public class RenderSystem extends IteratingSystem {
    private final ComponentMapper<TransformComponent> tm = ComponentMapper.getFor(TransformComponent.class);
    private final ComponentMapper<VisualComponent> vm = ComponentMapper.getFor(VisualComponent.class);
    private final ComponentMapper<StateComponent> sm = ComponentMapper.getFor(StateComponent.class);
    private final ComponentMapper<CollisionComponent> cm = ComponentMapper.getFor(CollisionComponent.class);
    private final ComponentMapper<HealthComponent> hm = ComponentMapper.getFor(HealthComponent.class);
    private final ComponentMapper<HitBlinkComponent> hbm = ComponentMapper.getFor(HitBlinkComponent.class);
    private final SpriteBatch batch;
    private final Texture whitePixel;

    public RenderSystem(SpriteBatch batch) {
        super(Family.all(TransformComponent.class, VisualComponent.class).get());
        this.batch = batch;

        // Disable automatic processing by engine.update(delta)
        // as rendering must happen in the render phase with a camera.
        setProcessing(false);

        // Init health bar background
        Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap.setColor(Color.WHITE);
        pixmap.fill();
        whitePixel = new Texture(pixmap);
        pixmap.dispose();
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
        StateComponent state = sm.get(entity);
        CollisionComponent collision = cm.get(entity);
        HealthComponent health = hm.get(entity);
        HitBlinkComponent blink = hbm.get(entity);

        // Handle Invincibility Blinking
        if (health != null && shouldHideForBlink(health.invincibilityRemaining)) {
            return;
        }

        // Select Template based on action state and direction
        TiledMapTileMapObject template = getActiveTemplate(visual, state, transform.isFacingLeft());
        if (template == null) return;

        float drawX = transform.x;
        float drawWidth = collision.width;
        float drawHeight = collision.height;

        if(blink != null && blink.blinkTimer > 0) {
            batch.setColor(1f, 0.3f, 0.3f, 1f);
        }

        batch.draw(
            template.getTile().getTextureRegion(),
            drawX,
            transform.y,
            drawWidth,
            drawHeight
        );
        batch.setColor(Color.WHITE);

        if (health != null && health.isHealthVisible && health.maxHp > 0) {
            drawHealthBar(drawX, transform.y, drawWidth, drawHeight, health);
        }
    }

    private void drawHealthBar(float x, float y, float width, float height, HealthComponent health) {
        // Y coordinate is calculated from the bottom of the world
        float barHeight = height * 0.12f;// Height of the bar is 12% of the original entity
        float barYOffset = height * 0.05f;// Offset is 5% of the original entity height
        float barY = y + height + barYOffset;// Y coordinate of entity plus height of entity plus offset

        // Ratio of health
        float hpRatio = Math.max(0, (float)health.hp / health.maxHp);

        batch.setColor(Color.DARK_GRAY);// Default color
        batch.draw(whitePixel, x, barY, width, barHeight);

        // Current health
        if (hpRatio < 0.3f) {
            batch.setColor(Color.RED);
        } else {
            batch.setColor(Color.GREEN);
        }

        float currentHpWidth = width * hpRatio;// Assume full health width equals to the entity width
        if (currentHpWidth > 0) {
            batch.draw(whitePixel, x, barY, currentHpWidth, barHeight);// Draw health
        }

        batch.setColor(Color.BLACK);
        float borderThickness = Math.max(width * 0.02f, 0.5f);

        // Draw edges
        batch.draw(whitePixel, x, barY, width, borderThickness);
        batch.draw(whitePixel, x, barY + barHeight - borderThickness, width, borderThickness);
        batch.draw(whitePixel, x, barY, borderThickness, barHeight);
        batch.draw(whitePixel, x + width - borderThickness, barY, borderThickness, barHeight);

        // Color reset
        batch.setColor(Color.WHITE);
    }

    private boolean shouldHideForBlink(float invincibilityRemaining) {
        return invincibilityRemaining > 0f
            && ((int) (invincibilityRemaining * INVINCIBILITY_BLINK_RATE) % 2 == 0);
    }

    private TiledMapTileMapObject getActiveTemplate(VisualComponent visual, StateComponent state, boolean facingLeft) {
        if (state == null) return visual.standRightTemplate;

        VisualState action = state.visualState;

        return switch (action) {
            case WALK -> facingLeft ? visual.walkLeftTemplate : visual.walkRightTemplate;
            case AIR -> visual.airTemplate;
            case ATTACK -> visual.attackTemplate;
            default -> facingLeft ? visual.standLeftTemplate : visual.standRightTemplate;
        };
    }

    public void dispose() {
        if (whitePixel != null) {
            whitePixel.dispose();
        }
    }
}
