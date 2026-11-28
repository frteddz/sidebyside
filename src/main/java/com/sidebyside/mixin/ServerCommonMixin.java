package com.sidebyside.mixin;

import com.sidebyside.player.KeepAliveReset;
import net.minecraft.server.network.ServerCommonPacketListenerImpl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(ServerCommonPacketListenerImpl.class)
public abstract class ServerCommonMixin implements KeepAliveReset {
    @Shadow
    private boolean keepAlivePending;

    @Shadow
    private long keepAliveTime;

    @Override
    public void sidebyside$resetKeepAlive(long now) {
        this.keepAlivePending = false;
        this.keepAliveTime = now;
    }
}
