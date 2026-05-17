package com.WellDive.ecs.components.types;

public enum MapName {
    MARIO(2),
    DOWNWELL(1),
    KONOHA(4),
    MARIO2(3);

    private final int mapId;

    MapName(int mapId) {
        this.mapId = mapId;
    }

    public int getMapId() {
        return mapId;
    }
}
