package com.sidebyside.player;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import org.jspecify.annotations.Nullable;

public final class PlayerContext {
    private static final PlayerContext[] ALL = {
        new PlayerContext(0),
        new PlayerContext(1),
        new PlayerContext(2),
        new PlayerContext(3)
    };

    private final int index;
    private volatile ServerPlayer serverPlayer;
    private volatile InputSource input = InputSource.NONE;
    private volatile PlayerInput snapshot = PlayerInput.EMPTY;
    private int deviceIndex;
    private int monitorIndex;
    private int useCooldown;
    private int attackCooldown;
    private int slotCooldown;

    private PlayerContext(int index) {
        this.index = index;
    }

    public static PlayerContext forIndex(int index) {
        return ALL[index];
    }

    public static void clear() {
        for (PlayerContext context : ALL) {
            context.serverPlayer = null;
            context.input = InputSource.NONE;
            context.snapshot = PlayerInput.EMPTY;
            context.deviceIndex = 0;
            context.monitorIndex = 0;
            context.useCooldown = 0;
            context.attackCooldown = 0;
            context.slotCooldown = 0;
        }
    }

    public int index() {
        return this.index;
    }

    public void setServerPlayer(@Nullable ServerPlayer player) {
        this.serverPlayer = player;
    }

    public @Nullable ServerPlayer serverPlayer() {
        return this.serverPlayer;
    }

    public void setInput(InputSource input) {
        this.input = input;
    }

    public InputSource input() {
        return this.input;
    }

    public void setDeviceIndex(int deviceIndex) {
        this.deviceIndex = deviceIndex;
    }

    public int deviceIndex() {
        return this.deviceIndex;
    }

    public void setMonitorIndex(int monitorIndex) {
        this.monitorIndex = monitorIndex;
    }

    public int monitorIndex() {
        return this.monitorIndex;
    }

    public void setSnapshot(PlayerInput snapshot) {
        this.snapshot = snapshot;
    }

    public PlayerInput snapshot() {
        return this.snapshot;
    }

    public boolean takeUse(int now) {
        if (now - this.useCooldown < 4) {
            return false;
        }
        this.useCooldown = now;
        return true;
    }

    public boolean takeAttack(int now) {
        if (now - this.attackCooldown < 5) {
            return false;
        }
        this.attackCooldown = now;
        return true;
    }

    public boolean takeSlot(int now) {
        if (now - this.slotCooldown < 8) {
            return false;
        }
        this.slotCooldown = now;
        return true;
    }

    public @Nullable Entity cameraEntity(Entity fallback) {
        return this.serverPlayer != null ? this.serverPlayer : fallback;
    }
}
