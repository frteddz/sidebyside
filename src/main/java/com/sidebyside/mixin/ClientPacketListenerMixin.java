package com.sidebyside.mixin;

import com.sidebyside.player.SecondPlayer;
import com.sidebyside.view.SplitState;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.network.protocol.game.ClientboundEntityEventPacket;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPacketListener.class)
public abstract class ClientPacketListenerMixin {
    @Shadow
    private ClientLevel level;

    @Unique
    private boolean sidebyside$p2TotemPending;

    @Unique
    private long sidebyside$p2TotemTime;

    @Inject(method = "handleEntityEvent", at = @At("HEAD"))
    private void sidebyside$watchTotem(ClientboundEntityEventPacket packet, CallbackInfo info) {
        this.sidebyside$p2TotemPending = false;
        if (packet.getEventId() != 35 || this.level == null) {
            return;
        }
        Entity entity = packet.getEntity(this.level);
        if (entity != null && entity.getUUID().equals(SecondPlayer.fakeId())) {
            this.sidebyside$p2TotemPending = true;
            this.sidebyside$p2TotemTime = this.level.getGameTime();
        }
    }

    @Redirect(
        method = "handleEntityEvent",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/GameRenderer;displayItemActivation(Lnet/minecraft/world/item/ItemStack;)V"
        )
    )
    private void sidebyside$splitTotem(GameRenderer self, ItemStack stack) {
        if (this.sidebyside$p2TotemPending) {
            this.sidebyside$p2TotemPending = false;
            SplitState.setP2Totem(new ItemStack(Items.TOTEM_OF_UNDYING), this.sidebyside$p2TotemTime);
            return;
        }
        self.displayItemActivation(stack);
    }
}
