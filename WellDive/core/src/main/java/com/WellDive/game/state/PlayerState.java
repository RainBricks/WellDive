package com.WellDive.game.state;

public class PlayerState {
    public float x;
    public float y;
    public float jumpStartY;
    public float verticalVelocity;
    public float recoilTimeRemaining;
    public float fireCooldownRemaining;
    public float invincibilityRemaining;

    public boolean facingLeft;
    public boolean jumping;
    public boolean airShotUnlocked;

    public int hp;
    public int mp;
    public int maxMp;
    public int coins;

    public PlayerVisualState visualState = PlayerVisualState.STAND_RIGHT;
}
