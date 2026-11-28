package com.sidebyside.view;

import com.sidebyside.player.PlayerContext;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;

public final class SplitRenderDistance {
    private SplitRenderDistance() {
    }

    public static int effective(Minecraft minecraft, int vanilla) {
        if (minecraft == null || minecraft.level == null || minecraft.player == null) {
            return vanilla;
        }
        if (PlayerContext.forIndex(1).serverPlayer() == null) {
            return vanilla;
        }
        Entity second = SplitState.halfEntity(1);
        if (second == null) {
            return vanilla;
        }
        double dist = minecraft.player.position().distanceTo(second.position());
        int need = vanilla + (int) Math.ceil(dist / 16.0) + 1;
        int cap = Math.max(12, vanilla);
        if (minecraft.getSingleplayerServer() != null) {
            cap = Math.min(Math.max(12, vanilla), minecraft.getSingleplayerServer().getPlayerList().getViewDistance() + 2);
            cap = Math.max(cap, vanilla);
        }
        return Math.min(Math.max(need, vanilla), cap);
    }
}
