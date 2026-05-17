package com.WellDive.game.factory;

import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.Entity;
import com.WellDive.systems.MapSystem;

public abstract class AbstractEntityFactory<T> {
    protected final Engine engine;
    protected final MapSystem mapSystem;

    public AbstractEntityFactory(Engine engine, MapSystem mapSystem) {
        this.engine = engine;
        this.mapSystem = mapSystem;
    }

    public abstract Entity create(T params);
}
