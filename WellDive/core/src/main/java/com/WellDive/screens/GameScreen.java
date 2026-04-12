package com.WellDive.screens;

import com.WellDive.Main;
import com.WellDive.input.InputHandler;
import com.WellDive.ui.Hud;
import com.WellDive.world.GameWorld;
import com.badlogic.gdx.math.Vector2;

public class GameScreen extends BaseScreen {
    private final InputHandler inputHandler = new InputHandler();
    private final Hud hud = new Hud();
    private final GameWorld gameWorld;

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

        if (gameWorld.isLevelCompleted() && inputHandler.isConfirmJustPressed() && gameWorld.hasNextLevel()) {
            gameWorld.advanceToNextLevel();
        }

        Vector2 playerPosition = gameWorld.getPlayer() != null
            ? gameWorld.getPlayer().getPosition()
            : new Vector2();

        game.getBatch().begin();
        game.getFont().draw(game.getBatch(), "Level " + gameWorld.getCurrentLevelNumber(), 20f, 420f);
        game.getFont().draw(
            game.getBatch(),
            "Player: (" + Math.round(playerPosition.x) + ", " + Math.round(playerPosition.y) + ")",
            20f,
            395f
        );
        game.getFont().draw(game.getBatch(), "Reach the finish sensor near the bottom of the map.", 20f, 370f);
        game.getFont().draw(game.getBatch(), "Breakable obstacles are removed through GameContactListener.", 20f, 345f);
        game.getFont().draw(game.getBatch(), "Press ESC/BACK to return to the menu.", 20f, 320f);
        if (gameWorld.isLevelCompleted()) {
            String message = gameWorld.hasNextLevel()
                ? "Level complete. Press ENTER/SPACE/tap to load the next preset map."
                : "Final level complete. Add your win screen or restart flow here.";
            game.getFont().draw(game.getBatch(), message, 20f, 295f);
        }
        hud.render(game.getBatch(), game.getFont());
        game.getBatch().end();
    }

    @Override
    public void dispose() {
        gameWorld.dispose();
        super.dispose();
    }
}
