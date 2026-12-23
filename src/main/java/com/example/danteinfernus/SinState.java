package com.example.danteinfernus;

/** Short-lived per-player data used by sin effects. Lives only in memory. */
public class SinState {
    /** Gluttony: exhaustion seen last tick, -1 when unknown. */
    public float lastExhaustion = -1f;
    /** Limbo: game time when the player last used a Totem of Undying. */
    public long lastTotemTick = -1000L;
    /** Gluttony: saturation of the food currently being eaten. */
    public float pendingSaturation = 0f;
    /** Gluttony: game time when the speed bonus from eating ends. */
    public long speedExpire = 0L;
}
