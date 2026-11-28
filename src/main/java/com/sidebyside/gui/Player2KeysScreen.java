package com.sidebyside.gui;

import com.mojang.blaze3d.platform.InputConstants;
import com.sidebyside.input.Player2Keys;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.ChatFormatting;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public class Player2KeysScreen extends Screen {
    private final Screen parent;
    private KeyMapping selected;
    private final Map<KeyMapping, Button> buttons = new HashMap<>();

    public Player2KeysScreen(Screen parent) {
        super(Component.translatable("sidebyside.keys.p2.title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        Player2Keys.init();
        this.buttons.clear();
        this.selected = null;
        int rowY = 40;
        for (int i = 0; i < Player2Keys.all.size(); i++) {
            KeyMapping mapping = Player2Keys.all.get(i);
            int col = i / 6;
            int row = i % 6;
            int baseX = col == 0 ? this.width / 2 - 155 : this.width / 2 + 5;
            int y = rowY + row * 24;
            Component name = Component.translatable(mapping.getName());
            this.addRenderableWidget(new StringWidget(baseX, y + 6, 72, 12, name, this.font));
            Button button = Button.builder(keyText(mapping), pressed -> {
                this.selected = mapping;
                refreshButtons();
            }).bounds(baseX + 75, y, 75, 20).build();
            this.buttons.put(mapping, button);
            this.addRenderableWidget(button);
        }
        this.addRenderableWidget(
            Button.builder(Component.translatable("sidebyside.setup.done"), pressed -> this.onClose())
                .bounds(this.width / 2 - 155, rowY + 6 * 24 + 12, 150, 20)
                .build()
        );
        this.addRenderableWidget(
            Button.builder(Component.translatable("sidebyside.keys.p2.reset"), pressed -> {
                Player2Keys.resetDefaults();
                this.selected = null;
                refreshButtons();
            }).bounds(this.width / 2 + 5, rowY + 6 * 24 + 12, 150, 20).build()
        );
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (this.selected != null) {
            if (event.isEscape()) {
                this.selected.setKey(InputConstants.UNKNOWN);
            } else {
                this.selected.setKey(InputConstants.getKey(event));
            }
            KeyMapping.resetMapping();
            Player2Keys.save();
            this.selected = null;
            refreshButtons();
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (this.selected != null) {
            this.selected.setKey(InputConstants.Type.MOUSE.getOrCreate(event.button()));
            KeyMapping.resetMapping();
            Player2Keys.save();
            this.selected = null;
            refreshButtons();
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public void onClose() {
        Player2Keys.save();
        if (this.minecraft != null) {
            this.minecraft.setScreen(this.parent);
        }
    }

    private void refreshButtons() {
        for (Map.Entry<KeyMapping, Button> entry : this.buttons.entrySet()) {
            entry.getValue().setMessage(keyText(entry.getKey()));
        }
    }

    private Component keyText(KeyMapping mapping) {
        if (mapping == this.selected) {
            return Component.literal("> ").append(mapping.getTranslatedKeyMessage()).append(" <").withStyle(ChatFormatting.YELLOW);
        }
        Component text = mapping.getTranslatedKeyMessage();
        if (Player2Keys.conflict(mapping)) {
            return text.copy().withStyle(ChatFormatting.RED);
        }
        return text;
    }
}
