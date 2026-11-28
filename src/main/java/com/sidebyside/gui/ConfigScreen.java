package com.sidebyside.gui;

import com.sidebyside.config.SideBySideConfig;
import com.sidebyside.player.PlayerContext;
import com.sidebyside.view.Monitors;
import com.sidebyside.view.SplitLayout;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class ConfigScreen extends Screen {
    private final Screen parent;
    private Button layoutButton;

    public ConfigScreen(Screen parent) {
        super(Component.translatable("sidebyside.config.title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        Monitors.refresh();
        label(this.height / 2 - 60, this.title);
        this.layoutButton = Button.builder(layoutLabel(), pressed -> {
            SideBySideConfig config = SideBySideConfig.get();
            config.setLayout(config.layout().next());
            pressed.setMessage(layoutLabel());
        }).bounds(this.width / 2 - 100, this.height / 2 - 30, 200, 20).build();
        this.addRenderableWidget(this.layoutButton);
        this.addRenderableWidget(
            Button.builder(monitorLabel(), pressed -> {
                cycleMonitor();
                pressed.setMessage(monitorLabel());
            }).bounds(this.width / 2 - 100, this.height / 2, 200, 20).build()
        );
        this.addRenderableWidget(
            Button.builder(Component.translatable("sidebyside.keys.p2.open"), pressed -> {
                if (this.minecraft != null) {
                    this.minecraft.setScreen(new Player2KeysScreen(this));
                }
            }).bounds(this.width / 2 - 100, this.height / 2 + 30, 200, 20).build()
        );
        this.addRenderableWidget(
            Button.builder(Component.translatable("sidebyside.setup.done"), pressed -> this.onClose())
                .bounds(this.width / 2 - 100, this.height / 2 + 60, 200, 20)
                .build()
        );
    }

    @Override
    public void onClose() {
        if (this.minecraft != null) {
            this.minecraft.setScreen(this.parent);
        }
    }

    private void label(int y, Component text) {
        int textWidth = this.font.width(text);
        this.addRenderableWidget(new StringWidget(this.width / 2 - textWidth / 2, y, textWidth, 12, text, this.font));
    }

    private Component layoutLabel() {
        SplitLayout layout = SideBySideConfig.get().layout();
        String name = layout == SplitLayout.VERTICAL
            ? Component.translatable("sidebyside.layout.vertical").getString()
            : Component.translatable("sidebyside.layout.horizontal").getString();
        return Component.translatable("sidebyside.config.layout", name);
    }

    private Component monitorLabel() {
        PlayerContext second = PlayerContext.forIndex(1);
        return Component.translatable(
            "sidebyside.setup.monitor", second.monitorIndex() + 1, Math.max(Monitors.count(), 1)
        );
    }

    private void cycleMonitor() {
        int count = Monitors.count();
        if (count < 1) {
            return;
        }
        PlayerContext second = PlayerContext.forIndex(1);
        int next = (second.monitorIndex() + 1) % count;
        second.setMonitorIndex(next);
        SideBySideConfig.get().setPlayerMonitor(second.index(), next);
    }
}
