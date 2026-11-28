package com.sidebyside.input;

import com.sidebyside.player.PlayerContext;
import com.sidebyside.player.PlayerInput;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ChatScreen;

public final class InputPoll {
    private InputPoll() {
    }

    public static void poll(Minecraft minecraft) {
        for (int i = 1; i < 4; i++) {
            PlayerContext context = PlayerContext.forIndex(i);
            if (minecraft.screen instanceof ChatScreen || context.serverPlayer() == null) {
                context.setSnapshot(PlayerInput.EMPTY);
                continue;
            }
            switch (context.input()) {
                case GAMEPAD -> context.setSnapshot(GamepadPoll.poll(context.deviceIndex()));
                case KEYS_ALT -> context.setSnapshot(AltKeysPoll.poll(minecraft.getWindow().handle()));
                default -> context.setSnapshot(PlayerInput.EMPTY);
            }
        }
    }
}
