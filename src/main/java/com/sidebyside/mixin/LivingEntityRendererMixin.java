package com.sidebyside.mixin;

import com.sidebyside.view.SplitState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(LivingEntityRenderer.class)
public abstract class LivingEntityRendererMixin {
    @Redirect(
        method = "shouldShowName(Lnet/minecraft/world/entity/LivingEntity;D)Z",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/Minecraft;getCameraEntity()Lnet/minecraft/world/entity/Entity;"
        )
    )
    private Entity sidebyside$nameCameraEntity(Minecraft minecraft) {
        if (SplitState.inHalf() && SplitState.current() == 1) {
            Entity half = SplitState.halfEntity(1);
            if (half != null) {
                return half;
            }
        }
        return minecraft.getCameraEntity();
    }
}
