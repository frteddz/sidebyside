package com.sidebyside.player;

public record PlayerInput(
    float moveForward,
    float moveStrafe,
    float lookX,
    float lookY,
    boolean jump,
    boolean sneak,
    boolean attack,
    boolean use,
    int slotCycle
) {
    public static final PlayerInput EMPTY = new PlayerInput(0.0F, 0.0F, 0.0F, 0.0F, false, false, false, false, 0);
}
