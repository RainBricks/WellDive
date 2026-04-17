package com.WellDive.systems;

import com.WellDive.game.state.GemState;
import com.WellDive.util.BoundsUtils;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.Array;

public class CollectibleSystem {
    private final Array<GemState> gems;

    public CollectibleSystem(Array<GemState> gems) {
        this.gems = gems;
    }

    public int collectCoins(Rectangle playerBounds) {
        int collectedValue = 0;

        for (GemState gem : gems) {
            if (gem.collected) {
                continue;
            }

            if (playerBounds.overlaps(getGemBounds(gem))) {
                gem.collected = true;
                collectedValue += gem.value;
            }
        }

        return collectedValue;
    }

    public void draw(SpriteBatch batch) {
        for (GemState gem : gems) {
            if (gem.collected) {
                continue;
            }

            float drawX = gem.x;
            float drawY = gem.y;
            float drawWidth = gem.width;
            float drawHeight = gem.height;

            if (gem.flipHorizontally) {
                drawX += gem.width;
                drawWidth = -gem.width;
            }

            if (gem.flipVertically) {
                drawY += gem.height;
                drawHeight = -gem.height;
            }

            batch.draw(
                gem.tile.getTextureRegion(),
                drawX,
                drawY,
                drawWidth,
                drawHeight
            );
        }
    }

    public void collectMinimapBounds(Array<Rectangle> out) {
        out.clear();

        for (GemState gem : gems) {
            if (!gem.collected) {
                out.add(getGemBounds(gem));
            }
        }
    }

    private Rectangle getGemBounds(GemState gem) {
        return BoundsUtils.getWorldBounds(
            gem.x,
            gem.y,
            gem.width,
            gem.localBounds,
            gem.flipHorizontally
        );
    }
}
