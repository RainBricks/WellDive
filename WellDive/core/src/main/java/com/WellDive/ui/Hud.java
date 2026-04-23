package com.WellDive.ui;

import static com.WellDive.util.Constants.*;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

public class Hud {
    private final BitmapFont hudFont = new BitmapFont();

    public Hud() {
        hudFont.getData().setScale(HUD_FONT_SCALE);
        hudFont.setUseIntegerPositions(false);
    }
    public void draw(
        SpriteBatch batch,
        float viewportWidth,
        float viewportHeight,
        int playerHp,
        int playerMp,
        int playerCoins
    ) {
        float hudMarginX = Math.max(HUD_MIN_MARGIN_X, viewportWidth * HUD_MARGIN_X_RATIO);
        float hudTopY = viewportHeight - Math.max(HUD_MIN_TOP_MARGIN, viewportHeight * HUD_TOP_MARGIN_RATIO);

        float cursorX = hudMarginX;
        cursorX += drawShadowedText(batch, "HP " + playerHp, cursorX, hudTopY, Color.SCARLET) + HUD_HORIZONTAL_GAP;
        cursorX += drawShadowedText(batch, "MP " + playerMp, cursorX, hudTopY, Color.CYAN) + HUD_HORIZONTAL_GAP;
        drawShadowedText(batch, "COINS " + playerCoins, cursorX, hudTopY, Color.GOLD);
    }
    private float drawShadowedText(SpriteBatch batch, String text, float x, float y, Color color) {
        hudFont.setColor(Color.BLACK);
        hudFont.draw(batch, text, x + HUD_TEXT_SHADOW_OFFSET, y - HUD_TEXT_SHADOW_OFFSET);

        hudFont.setColor(color);
        float width = hudFont.draw(batch, text, x, y).width;

        hudFont.setColor(Color.WHITE);
        return width;
    }

    public void dispose() {
        hudFont.dispose();
    }
}
