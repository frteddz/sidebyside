package com.sidebyside.mixin;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.sidebyside.player.PlayerContext;
import com.sidebyside.view.SplitState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Overlay;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Minecraft.class)
public abstract class MinecraftMixin {
    @Inject(method = "getMainRenderTarget", at = @At("RETURN"), cancellable = true)
    private void sidebyside$halfTarget(CallbackInfoReturnable<RenderTarget> result) {
        RenderTarget half = SplitState.currentTarget();
        if (half != null) {
            result.setReturnValue(half);
        }
    }

    @Redirect(
        method = "runTick",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/Screen;isPauseScreen()Z")
    )
    private boolean sidebyside$noPauseScreen(Screen screen) {
        if (PlayerContext.forIndex(1).serverPlayer() != null) {
            return false;
        }
        return screen.isPauseScreen();
    }

    @Redirect(
        method = "runTick",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/Overlay;isPauseScreen()Z")
    )
    private boolean sidebyside$noPauseOverlay(Overlay overlay) {
        if (PlayerContext.forIndex(1).serverPlayer() != null) {
            return false;
        }
        return overlay.isPauseScreen();
    }
}
