package com.WellDive.game.factory.params;

import com.WellDive.game.template.PlayerTemplate;
import com.badlogic.gdx.math.Vector2;

public record PlayerParams(PlayerTemplate template, Vector2 position) {
}
