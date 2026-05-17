package com.WellDive.game.factory.params;

import com.WellDive.game.template.BowserTemplate;

public record BowserParams(BowserTemplate template, Runnable deathStrategy) {
}
