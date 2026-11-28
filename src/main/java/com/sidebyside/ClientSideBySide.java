package com.sidebyside;

import com.sidebyside.config.SideBySideConfig;
import com.sidebyside.gui.SetupScreen;
import com.sidebyside.input.InputPoll;
import com.sidebyside.input.Player2Keys;
import com.sidebyside.player.ClientPlayerSync;
import com.sidebyside.view.Monitors;
import com.sidebyside.view.SplitState;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ClientSideBySide implements ClientModInitializer {
    private static final Logger LOG = LoggerFactory.getLogger(ModInfo.MOD_ID);
    private static final KeyMapping.Category CATEGORY =
        KeyMapping.Category.register(Identifier.fromNamespaceAndPath("sidebyside", "main"));
    private static KeyMapping setupKey;
    private static KeyMapping debugKey;
    private static int ticks;

    @Override
    public void onInitializeClient() {
        Player2Keys.init();
        setupKey = KeyBindingHelper.registerKeyBinding(
            new KeyMapping("sidebyside.key.setup", GLFW.GLFW_KEY_F9, CATEGORY)
        );
        debugKey = KeyBindingHelper.registerKeyBinding(
            new KeyMapping("sidebyside.key.debug", GLFW.GLFW_KEY_F8, CATEGORY)
        );
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            InputPoll.poll(client);
            ClientPlayerSync.sync(client);
            ticks++;
            if (ticks % 200 == 0) {
                Monitors.refresh();
            }
            while (setupKey.consumeClick()) {
                client.setScreen(new SetupScreen());
            }
            while (debugKey.consumeClick()) {
                dumpDebug(client);
            }
        });
    }

    private static void dumpDebug(Minecraft minecraft) {
        String version = FabricLoader.getInstance()
            .getModContainer(ModInfo.MOD_ID)
            .map(container -> container.getMetadata().getVersion().getFriendlyString())
            .orElse("?");
        boolean split = minecraft.level != null && minecraft.player != null;
        LOG.info("[SBS debug] version={} layout={} split={} monitors={}", version, SideBySideConfig.get().layout(), split, Monitors.count());
        for (int i = 0; i < 2; i++) {
            Entity entity = SplitState.halfEntity(i);
            String camera = entity == null
                ? "null"
                : entity.getClass().getSimpleName() + "#" + entity.getId() + " @" + entity.position() + " yaw=" + entity.getYRot();
            LOG.info(
                "[SBS debug] half={} camera={} target={}x{}",
                i,
                camera,
                minecraft.getMainRenderTarget().width,
                minecraft.getMainRenderTarget().height
            );
        }
        if (minecraft.player != null) {
            LOG.info("[SBS debug] player1 @{} yaw={} water={} eyeWater={} air={} mode={}", minecraft.player.position(), minecraft.player.getYRot(), minecraft.player.isInWater(), minecraft.player.isEyeInFluid(net.minecraft.tags.FluidTags.WATER), minecraft.player.getAirSupply(), minecraft.player.gameMode());
        }
        net.minecraft.server.level.ServerPlayer second =
            com.sidebyside.player.PlayerContext.forIndex(1).serverPlayer();
        if (second != null) {
            LOG.info(
                "[SBS debug] player2 id={} @{} ground={} below={} vel={} nophysics={} ticks={} removed={} health={} water={} eyeWater={} air={} mode={} invuln={}",
                second.getId(),
                second.position(),
                second.onGround(),
                second.verticalCollisionBelow,
                second.getDeltaMovement(),
                second.noPhysics,
                second.tickCount,
                second.isRemoved(),
                second.getHealth(),
                second.isInWater(),
                second.isEyeInFluid(net.minecraft.tags.FluidTags.WATER),
                second.getAirSupply(),
                second.gameMode.getGameModeForPlayer(),
                second.getAbilities().invulnerable
            );
        } else {
            LOG.info("[SBS debug] player2 null");
        }
    }
}
