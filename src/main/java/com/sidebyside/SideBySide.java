package com.sidebyside;

import com.sidebyside.player.PlayerContext;
import com.sidebyside.player.PlayerDriver;
import com.sidebyside.player.SecondPlayer;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class SideBySide implements ModInitializer {
    private static final Logger LOG = LoggerFactory.getLogger(ModInfo.MOD_ID);
    private static boolean spawnRequested;

    @Override
    public void onInitialize() {
        LOG.info("[{}] init", ModInfo.DISPLAY_NAME);
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            if (!handler.player.getUUID().equals(SecondPlayer.fakeId())) {
                spawnRequested = true;
            }
        });
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            if (spawnRequested) {
                spawnRequested = false;
                try {
                    SecondPlayer.ensureSpawned(server);
                } catch (Exception exception) {
                    LOG.warn("second player spawn failed, cleaned up", exception);
                    SecondPlayer.remove(server);
                }
            }
            SecondPlayer.keepAlive(server);
            PlayerDriver.drive(server);
        });
        ServerLifecycleEvents.SERVER_STOPPING.register(server -> {
            spawnRequested = false;
            PlayerContext.clear();
        });
    }
}
