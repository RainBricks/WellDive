package com.WellDive.screens;

import com.WellDive.Main;
import com.WellDive.game.GameConfig;
import com.WellDive.input.InputHandler;

public class MenuScreen extends BaseScreen {
    private final InputHandler inputHandler = new InputHandler();

    public MenuScreen(Main game) {
        super(game);
    }

    @Override
    public void render(float delta) {
        beginFrame();

        game.getBatch().begin();
        game.getFont().draw(game.getBatch(), GameConfig.TITLE, 240f, 320f);
        game.getFont().draw(game.getBatch(), "MenuScreen skeleton", 220f, 280f);
        game.getFont().draw(game.getBatch(), "Press ENTER, SPACE, or tap to start.", 160f, 240f);
        game.getFont().draw(game.getBatch(), "Add your menu buttons and navigation here.", 145f, 210f);
        game.getBatch().end();

        if (inputHandler.isConfirmJustPressed()) {
            game.setScreen(new GameScreen(game));
        }
    }
}
