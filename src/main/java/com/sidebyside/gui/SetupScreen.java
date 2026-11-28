package com.sidebyside.gui;

import com.sidebyside.ModInfo;
import com.sidebyside.config.SideBySideConfig;
import com.sidebyside.input.GamepadPoll;
import com.sidebyside.player.InputSource;
import com.sidebyside.player.PlayerContext;
import com.sidebyside.player.SecondPlayer;
import com.sidebyside.view.Monitors;
import com.sidebyside.view.SplitLayout;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class SetupScreen extends Screen {
    private Button deviceButton;

    public SetupScreen() {
        super(Component.translatable("sidebyside.setup.title"));
    }
    @Override
    protected void init() {
        Monitors.refresh();
        PlayerContext second = PlayerContext.forIndex(1);
        label(this.height / 2 - 90, this.title);
        label(
            this.height / 2 - 72,
            Component.translatable(
                "sidebyside.setup.player1", deviceName(InputSource.KEYBOARD_MOUSE, 0).getString()
            )
        );
        this.deviceButton = Button.builder(deviceLabel(second), pressed -> {
            cycle(second);
            pressed.setMessage(deviceLabel(second));
        }).bounds(this.width / 2 - 100, this.height / 2 - 50, 200, 20).build();
        this.addRenderableWidget(this.deviceButton);
        this.addRenderableWidget(
            Button.builder(layoutLabel(), pressed -> {
                SideBySideConfig config = SideBySideConfig.get();
                config.setLayout(config.layout().next());
                pressed.setMessage(layoutLabel());
            }).bounds(this.width / 2 - 100, this.height / 2 - 20, 98, 20).build()
        );
        this.addRenderableWidget(
            Button.builder(monitorLabel(second), pressed -> {
                cycleMonitor(second);
                pressed.setMessage(monitorLabel(second));
            }).bounds(this.width / 2 + 2, this.height / 2 - 20, 98, 20).build()
        );
        this.addRenderableWidget(
            Button.builder(Component.translatable("sidebyside.setup.respawn"), pressed -> SecondPlayer.requestRespawn())
                .bounds(this.width / 2 - 100, this.height / 2 + 10, 200, 20)
                .build()
        );
        this.addRenderableWidget(
            Button.builder(Component.translatable("sidebyside.keys.p2.open"), pressed -> {
                if (this.minecraft != null) {
                    this.minecraft.setScreen(new Player2KeysScreen(this));
                }
            }).bounds(this.width / 2 - 100, this.height / 2 + 40, 200, 20).build()
        );
        this.addRenderableWidget(
            Button.builder(Component.translatable("sidebyside.setup.done"), pressed -> this.onClose())
                .bounds(this.width / 2 - 100, this.height / 2 + 70, 200, 20)
                .build()
        );
        label(this.height / 2 + 95, statusLine(second));
        String version = FabricLoader.getInstance()
            .getModContainer(ModInfo.MOD_ID)
            .map(container -> container.getMetadata().getVersion().getFriendlyString())
            .orElse("?");
        Component versionText = Component.literal("v" + version);
        int versionWidth = this.font.width(versionText);
        this.addRenderableWidget(new StringWidget(this.width - versionWidth - 10, this.height - 20, versionWidth, 12, versionText, this.font));
    }

    private Component statusLine(PlayerContext context) {
        if (context.serverPlayer() == null) {
            return Component.translatable("sidebyside.setup.status.waiting");
        }
        if (context.serverPlayer().isDeadOrDying()) {
            return Component.translatable("sidebyside.setup.status.dead");
        }
        return Component.translatable(
            "sidebyside.setup.status.playing", deviceName(context.input(), context.deviceIndex()).getString()
        );
    }

    private void label(int y, Component text) {
        int textWidth = this.font.width(text);
        this.addRenderableWidget(new StringWidget(this.width / 2 - textWidth / 2, y, textWidth, 12, text, this.font));
    }

    private void cycle(PlayerContext context) {
        int pads = GamepadPoll.padCount();
        switch (context.input()) {
            case NONE -> {
                context.setInput(InputSource.KEYS_ALT);
                context.setDeviceIndex(0);
            }
            case KEYS_ALT -> {
                if (pads > 0) {
                    context.setInput(InputSource.GAMEPAD);
                    context.setDeviceIndex(0);
                } else {
                    context.setInput(InputSource.NONE);
                }
            }
            case GAMEPAD -> {
                if (context.deviceIndex() + 1 < pads) {
                    context.setDeviceIndex(context.deviceIndex() + 1);
                } else {
                    context.setInput(InputSource.NONE);
                }
            }
            default -> context.setInput(InputSource.NONE);
        }
        SideBySideConfig.get().setP2Input(context.input().name());
        SideBySideConfig.get().setP2Device(context.deviceIndex());
    }

    private Component monitorLabel(PlayerContext context) {
        return Component.translatable("sidebyside.setup.monitor", context.monitorIndex() + 1, Math.max(Monitors.count(), 1));
    }

    private void cycleMonitor(PlayerContext context) {
        int count = Monitors.count();
        if (count < 1) {
            return;
        }
        int next = (context.monitorIndex() + 1) % count;
        context.setMonitorIndex(next);
        SideBySideConfig.get().setPlayerMonitor(context.index(), next);
    }

    private Component deviceLabel(PlayerContext context) {
        return Component.translatable(
            "sidebyside.setup.player2", deviceName(context.input(), context.deviceIndex())
        );
    }

    private Component layoutLabel() {
        SplitLayout layout = SideBySideConfig.get().layout();
        String name = layout == SplitLayout.VERTICAL
            ? Component.translatable("sidebyside.layout.vertical").getString()
            : Component.translatable("sidebyside.layout.horizontal").getString();
        return Component.translatable("sidebyside.config.layout", name);
    }

    private Component deviceName(InputSource input, int device) {
        return switch (input) {
            case KEYBOARD_MOUSE -> Component.translatable("sidebyside.device.keyboard");
            case KEYS_ALT -> Component.translatable("sidebyside.device.altkeys");
            case GAMEPAD -> Component.translatable("sidebyside.device.pad", device + 1);
            default -> Component.translatable("sidebyside.device.unassigned");
        };
    }
}
