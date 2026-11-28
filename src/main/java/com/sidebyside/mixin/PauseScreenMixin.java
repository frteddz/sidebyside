package com.sidebyside.mixin;

import com.sidebyside.gui.SetupScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PauseScreen.class)
public abstract class PauseScreenMixin extends Screen {
    protected PauseScreenMixin(Component title) {
        super(title);
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void sidebyside$setupButton(CallbackInfo info) {
        this.addRenderableWidget(
            Button.builder(Component.translatable("sidebyside.setup.open"), pressed -> {
                Minecraft.getInstance().setScreen(new SetupScreen());
            }).bounds(this.width - 110, 10, 100, 20).build()
        );
    }
}
