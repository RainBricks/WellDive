package com.WellDive.screens;

import com.WellDive.Main;
import com.WellDive.entities.Bonus;
import com.WellDive.game.GameConfig;
import com.WellDive.input.InputHandler;
import com.WellDive.ui.Hud;
import com.WellDive.world.GameWorld;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Vector2;

public class GameScreen extends BaseScreen {
    private final InputHandler inputHandler = new InputHandler();
    private final Hud hud = new Hud();
    private final GameWorld gameWorld;
    private final ShapeRenderer shapeRenderer = new ShapeRenderer();

    public GameScreen(Main game) {
        super(game);
        this.gameWorld = new GameWorld();
    }

    @Override
    public void render(float delta) {
        beginFrame();

        if (inputHandler.isBackJustPressed()) {
            game.setScreen(new MenuScreen(game));
            return;
        }

        hud.update(inputHandler, viewport);
        gameWorld.applyPlayerInput(hud.isLeftPressed(), hud.isRightPressed());
        gameWorld.update(delta);
        gameWorld.renderDebug(viewport.getCamera());
        renderBonuses();

        if (gameWorld.isLevelCompleted() && inputHandler.isConfirmJustPressed() && gameWorld.hasNextLevel()) {
            gameWorld.advanceToNextLevel();
        }

        Vector2 playerPosition = gameWorld.getPlayer() != null
            ? gameWorld.getPlayer().getPosition()
            : new Vector2();
        float topY = GameConfig.WORLD_HEIGHT - 80f;
        float lineGap = 60f;

        game.getBatch().begin();
        game.getFont().draw(game.getBatch(), "Level " + gameWorld.getCurrentLevelNumber(), 40f, topY);
        game.getFont().draw(
            game.getBatch(),
            "Player: (" + Math.round(playerPosition.x) + ", " + Math.round(playerPosition.y) + ")",
            40f,
            topY - lineGap
        );
        if (gameWorld.isLevelCompleted()) {
            String message = gameWorld.hasNextLevel()
                ? "Level complete. Press ENTER/SPACE/tap to load the next preset map."
                : "Final level complete. Add your win screen or restart flow here.";
            game.getFont().draw(game.getBatch(), message, 40f, topY - lineGap * 2f);
        }
        hud.render(game.getBatch(), game.getFont());
        game.getBatch().end();
    }

    @Override
    public void dispose() {
        gameWorld.dispose();
        shapeRenderer.dispose();
        super.dispose();
    }

    private void renderBonuses() {
        shapeRenderer.setProjectionMatrix(viewport.getCamera().combined);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(Color.YELLOW);

        for (Bonus bonus : gameWorld.getBonuses()) {
            drawStar(bonus.getPosition(), bonus.getRadius());
        }

        shapeRenderer.end();
    }

    private void drawStar(Vector2 center, float radius) {
        float innerRadius = radius * 0.45f;
        Vector2[] points = new Vector2[10];

        for (int i = 0; i < points.length; i++) {
            float angle = (float) Math.toRadians(-90f + i * 36f);
            float pointRadius = i % 2 == 0 ? radius : innerRadius;
            points[i] = new Vector2(
                center.x + pointRadius * (float) Math.cos(angle),
                center.y + pointRadius * (float) Math.sin(angle)
            );
        }

        for (int i = 0; i < points.length; i++) {
            Vector2 current = points[i];
            Vector2 next = points[(i + 1) % points.length];
            shapeRenderer.triangle(
                center.x, center.y,
                current.x, current.y,
                next.x, next.y
            );
        }
    }
}
