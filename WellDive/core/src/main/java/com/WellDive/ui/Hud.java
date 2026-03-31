package com.WellDive.ui;

import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

public class Hud {
    public void render(SpriteBatch batch, BitmapFont font) {
        font.draw(batch, "HUD skeleton", 20f, 460f);
        font.draw(batch, "Add score, health, oxygen, coins, or timers here.", 20f, 435f);
    }
}
