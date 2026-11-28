package com.sidebyside.net;

import io.netty.channel.ChannelFutureListener;
import net.minecraft.network.Connection;
import net.minecraft.network.PacketListener;
import net.minecraft.network.ProtocolInfo;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.protocol.game.ClientboundAnimatePacket;
import net.minecraft.network.protocol.game.ClientboundBlockEventPacket;
import net.minecraft.network.protocol.game.ClientboundBlockUpdatePacket;
import net.minecraft.network.protocol.game.ClientboundEntityEventPacket;
import net.minecraft.network.protocol.game.ClientboundForgetLevelChunkPacket;
import net.minecraft.network.protocol.game.ClientboundLevelChunkWithLightPacket;
import net.minecraft.network.protocol.game.ClientboundRemoveEntitiesPacket;
import net.minecraft.network.protocol.game.ClientboundSectionBlocksUpdatePacket;
import net.minecraft.network.protocol.game.ClientboundSetEntityDataPacket;
import net.minecraft.network.protocol.game.ClientboundSetEquipmentPacket;
import net.minecraft.network.protocol.game.ClientboundTeleportEntityPacket;
import net.minecraft.network.protocol.game.ClientboundUpdateAttributesPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.ChunkPos;

public class SilentConnection extends Connection {
    private boolean disconnected;
    private final MinecraftServer server;

    public SilentConnection(MinecraftServer server) {
        super(PacketFlow.SERVERBOUND);
        this.server = server;
    }

    @Override
    public void send(Packet<?> packet) {
        forward(packet);
    }

    @Override
    public void send(Packet<?> packet, ChannelFutureListener listener) {
        forward(packet);
    }

    @Override
    public void send(Packet<?> packet, ChannelFutureListener listener, boolean flush) {
        forward(packet);
    }

    @Override
    public <T extends PacketListener> void setupInboundProtocol(ProtocolInfo<T> protocol, T listener) {
    }

    @Override
    public void flushChannel() {
    }

    @Override
    public void disconnect(Component reason) {
        this.disconnected = true;
    }

    @Override
    public void disconnect(net.minecraft.network.DisconnectionDetails details) {
        this.disconnected = true;
    }

    @Override
    public boolean isConnected() {
        return !this.disconnected;
    }

    private void forward(Packet<?> packet) {
        if (!wanted(packet)) {
            return;
        }
        if (packet instanceof ClientboundForgetLevelChunkPacket forget) {
            if (!farFromFirst(forget.pos())) {
                return;
            }
        }
        ServerPlayer first = firstRealPlayer();
        if (first == null || first.connection == null) {
            return;
        }
        first.connection.send(packet);
    }

    private boolean wanted(Packet<?> packet) {
        return packet instanceof ClientboundLevelChunkWithLightPacket
            || packet instanceof ClientboundForgetLevelChunkPacket
            || packet instanceof ClientboundSectionBlocksUpdatePacket
            || packet instanceof ClientboundBlockUpdatePacket
            || packet instanceof ClientboundBlockEventPacket
            || packet instanceof ClientboundAddEntityPacket
            || packet instanceof ClientboundRemoveEntitiesPacket
            || packet instanceof ClientboundTeleportEntityPacket
            || packet instanceof ClientboundSetEntityDataPacket
            || packet instanceof ClientboundSetEquipmentPacket
            || packet instanceof ClientboundUpdateAttributesPacket
            || packet instanceof ClientboundEntityEventPacket
            || packet instanceof ClientboundAnimatePacket;
    }

    private boolean farFromFirst(ChunkPos pos) {
        ServerPlayer first = firstRealPlayer();
        if (first == null) {
            return true;
        }
        int range = this.server.getPlayerList().getViewDistance() + 1;
        int dx = Math.abs(pos.x - (int) Math.floor(first.getX() / 16.0));
        int dz = Math.abs(pos.z - (int) Math.floor(first.getZ() / 16.0));
        return Math.max(dx, dz) > range;
    }

    private ServerPlayer firstRealPlayer() {
        for (ServerPlayer player : this.server.getPlayerList().getPlayers()) {
            if (player.getUUID().equals(com.sidebyside.player.SecondPlayer.fakeId())) {
                continue;
            }
            return player;
        }
        return null;
    }
}
