package com.WellDive.screens;

import com.WellDive.Main;
import com.WellDive.input.InputHandler;
import com.WellDive.systems.SpawnSystem;
import com.WellDive.ui.Hud;

public class GameScreen extends BaseScreen {
    private final InputHandler inputHandler = new InputHandler();
    private final Hud hud = new Hud();
    private final SpawnSystem spawnSystem = new SpawnSystem();

    public GameScreen(Main game) {
        super(game);
    }

    @Override
    public void render(float delta) {
        beginFrame();

        if (inputHandler.isBackJustPressed()) {
            game.setScreen(new MenuScreen(game));
            return;
        }

        game.getBatch().begin();
        game.getFont().draw(game.getBatch(), "GameScreen skeleton", 220f, 320f);
        game.getFont().draw(game.getBatch(), "Replace this with your game world update and render loop.", 110f, 285f);
        game.getFont().draw(game.getBatch(), "Add your player, map, camera, and systems here.", 130f, 250f);
        game.getFont().draw(game.getBatch(), spawnSystem.getDebugSpawnMessage(), 70f, 225f);
        game.getFont().draw(game.getBatch(), "Press ESC/BACK to return to the menu.", 165f, 215f);
        hud.render(game.getBatch(), game.getFont());
        game.getBatch().end();
    }
}
