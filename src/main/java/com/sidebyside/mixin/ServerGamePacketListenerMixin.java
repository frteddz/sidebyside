package com.sidebyside.mixin;

import com.sidebyside.player.SecondPlayer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(ServerGamePacketListenerImpl.class)
public abstract class ServerGamePacketListenerMixin {
    @Redirect(
        method = "tickPlayer",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/server/level/ServerPlayer;absSnapTo(DDDFF)V"
        )
    )
    private void sidebyside$keepP2Position(ServerPlayer self, double x, double y, double z, float yRot, float xRot) {
        if (self.getUUID().equals(SecondPlayer.fakeId())) {
            return;
        }
        self.absSnapTo(x, y, z, yRot, xRot);
    }
}
