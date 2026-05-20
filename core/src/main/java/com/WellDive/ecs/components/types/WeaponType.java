package com.WellDive.ecs.components.types;

public enum WeaponType {
    FIREARM,
    MELEE;

    public static WeaponType next(WeaponType weaponType){
        return values()[(weaponType.ordinal() + 1) % values().length];
    }
}
