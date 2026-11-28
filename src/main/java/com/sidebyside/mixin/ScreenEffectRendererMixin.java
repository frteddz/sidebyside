package com.sidebyside.mixin;

import com.sidebyside.view.SplitState;
import net.minecraft.client.renderer.ScreenEffectRenderer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(ScreenEffectRenderer.class)
public abstract class ScreenEffectRendererMixin {
    @Shadow
    private ItemStack itemActivationItem;

    @Shadow
    private int itemActivationTicks;

    @Shadow
    private static BlockState getViewBlockingState(Player player) {
        return null;
    }

    private Player sidebyside$halfPlayer(Player fallback) {
        if (SplitState.inHalf() && SplitState.current() == 1) {
            Entity half = SplitState.halfEntity(1);
            if (half instanceof Player player) {
                return player;
            }
        }
        return fallback;
    }

    @Redirect(
        method = "renderScreenEffect",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/ScreenEffectRenderer;getViewBlockingState(Lnet/minecraft/world/entity/player/Player;)Lnet/minecraft/world/level/block/state/BlockState;"
        )
    )
    private BlockState sidebyside$halfBlockingState(Player player) {
        return getViewBlockingState(sidebyside$halfPlayer(player));
    }

    @Redirect(
        method = "renderScreenEffect",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/player/LocalPlayer;isSpectator()Z"
        )
    )
    private boolean sidebyside$halfSpectator(net.minecraft.client.player.LocalPlayer self) {
        return sidebyside$halfPlayer(self).isSpectator();
    }

    @Redirect(
        method = "renderScreenEffect",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/player/LocalPlayer;isEyeInFluid(Lnet/minecraft/tags/TagKey;)Z"
        )
    )
    private boolean sidebyside$halfEyeFluid(net.minecraft.client.player.LocalPlayer self, net.minecraft.tags.TagKey<net.minecraft.world.level.material.Fluid> fluids) {
        return sidebyside$halfPlayer(self).isEyeInFluid(fluids);
    }

    @Redirect(
        method = "renderScreenEffect",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/player/LocalPlayer;isOnFire()Z"
        )
    )
    private boolean sidebyside$halfOnFire(net.minecraft.client.player.LocalPlayer self) {
        return sidebyside$halfPlayer(self).isOnFire();
    }

    @Redirect(
        method = "renderItemActivationAnimation",
        at = @At(
            value = "FIELD",
            target = "Lnet/minecraft/client/renderer/ScreenEffectRenderer;itemActivationItem:Lnet/minecraft/world/item/ItemStack;"
        )
    )
    private ItemStack sidebyside$halfActivationItem(ScreenEffectRenderer self) {
        if (SplitState.inHalf() && SplitState.current() == 1) {
            return sidebyside$p2ActivationItem();
        }
        return this.itemActivationItem;
    }

    @Redirect(
        method = "renderItemActivationAnimation",
        at = @At(
            value = "FIELD",
            target = "Lnet/minecraft/client/renderer/ScreenEffectRenderer;itemActivationTicks:I"
        )
    )
    private int sidebyside$halfActivationTicks(ScreenEffectRenderer self) {
        if (SplitState.inHalf() && SplitState.current() == 1) {
            return sidebyside$p2ActivationTicks();
        }
        return this.itemActivationTicks;
    }

    private ItemStack sidebyside$p2ActivationItem() {
        if (SplitState.p2TotemStart() < 0) {
            return ItemStack.EMPTY;
        }
        net.minecraft.client.Minecraft minecraft = net.minecraft.client.Minecraft.getInstance();
        if (minecraft.level == null) {
            return ItemStack.EMPTY;
        }
        long elapsed = minecraft.level.getGameTime() - SplitState.p2TotemStart();
        if (elapsed < 0 || elapsed > ScreenEffectRenderer.ITEM_ACTIVATION_ANIMATION_LENGTH) {
            return ItemStack.EMPTY;
        }
        return SplitState.p2Totem();
    }

    private int sidebyside$p2ActivationTicks() {
        if (SplitState.p2TotemStart() < 0) {
            return 0;
        }
        net.minecraft.client.Minecraft minecraft = net.minecraft.client.Minecraft.getInstance();
        if (minecraft.level == null) {
            return 0;
        }
        long elapsed = minecraft.level.getGameTime() - SplitState.p2TotemStart();
        long remaining = ScreenEffectRenderer.ITEM_ACTIVATION_ANIMATION_LENGTH - elapsed;
        return (int) Math.max(remaining, 0);
    }
}
