package com.sidebyside.player;

import com.mojang.authlib.GameProfile;
import com.sidebyside.config.SideBySideConfig;
import com.sidebyside.net.SilentConnection;
import java.util.EnumSet;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ClientInformation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.util.Util;
import net.minecraft.world.entity.Relative;
import net.minecraft.world.phys.Vec3;

public final class SecondPlayer {
    public static final UUID FAKE_ID = UUID.fromString("0dfdb4d9-31f4-3c87-9aa8-24ef2a541c9e");
    private static final String FAKE_NAME = "Player 2";
    private static volatile boolean respawnRequested;
    private static int deadTicks;

    private SecondPlayer() {
    }

    public static UUID fakeId() {
        return FAKE_ID;
    }

    public static void requestRespawn() {
        respawnRequested = true;
    }

    public static void ensureSpawned(MinecraftServer server) {
        if (!server.isSingleplayer()) {
            return;
        }
        if (server.getPlayerList().getPlayer(FAKE_ID) != null) {
            return;
        }
        ServerPlayer first = firstRealPlayer(server);
        if (first == null) {
            return;
        }
        ServerLevel level = first.level();
        GameProfile profile = new GameProfile(FAKE_ID, FAKE_NAME);
        ServerPlayer second = new ServerPlayer(server, level, profile, ClientInformation.createDefault());
        SilentConnection connection = new SilentConnection(server);
        server.getPlayerList().placeNewPlayer(connection, second, CommonListenerCookie.createInitial(profile, false));
        second.gameMode.changeGameModeForPlayer(first.gameMode.getGameModeForPlayer());
        second.noPhysics = false;
        second.setNoGravity(false);
        second.stopRiding();
        PlayerContext secondContext = PlayerContext.forIndex(1);
        if (InputSource.GAMEPAD.name().equals(SideBySideConfig.get().p2Input())) {
            secondContext.setInput(InputSource.GAMEPAD);
        } else {
            secondContext.setInput(InputSource.KEYS_ALT);
        }
        secondContext.setDeviceIndex(SideBySideConfig.get().p2Device());
        faceEachOther(first, second);
        PlayerContext.forIndex(0).setMonitorIndex(SideBySideConfig.get().playerMonitor(0));
        PlayerContext.forIndex(1).setMonitorIndex(SideBySideConfig.get().playerMonitor(1));
        PlayerContext.forIndex(1).setServerPlayer(second);
    }

    public static void remove(MinecraftServer server) {
        ServerPlayer existing = server.getPlayerList().getPlayer(FAKE_ID);
        if (existing != null) {
            server.getPlayerList().remove(existing);
        }
        PlayerContext.forIndex(1).setServerPlayer(null);
    }

    public static void keepAlive(MinecraftServer server) {
        ServerPlayer second = server.getPlayerList().getPlayer(FAKE_ID);
        if (respawnRequested) {
            respawnRequested = false;
            remove(server);
            ensureSpawned(server);
            deadTicks = 0;
            return;
        }
        if (second == null) {
            return;
        }
        if (second.isDeadOrDying()) {
            deadTicks++;
            if (deadTicks > 60) {
                deadTicks = 0;
                remove(server);
                ensureSpawned(server);
            }
            return;
        }
        deadTicks = 0;
        if (second.connection == null) {
            return;
        }
        ((KeepAliveReset) (Object) second.connection).sidebyside$resetKeepAlive(Util.getMillis());
        if (server.getTickCount() % 10 == 0) {
            second.connection.resetPosition();
            second.level().getChunkSource().move(second);
        }
    }

    private static ServerPlayer firstRealPlayer(MinecraftServer server) {
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            if (!player.getUUID().equals(FAKE_ID)) {
                return player;
            }
        }
        return null;
    }

    private static void faceEachOther(ServerPlayer first, ServerPlayer second) {
        Vec3 look = first.getLookAngle();
        double distance = 4.0;
        double x = first.getX() + look.x * distance;
        double z = first.getZ() + look.z * distance;
        double y = first.getY();
        ServerLevel level = first.level();
        int lifts = 0;
        while (lifts < 8 && suffocated(level, x, y, z)) {
            y += 1.0;
            lifts++;
        }
        float yaw = (float) Math.toDegrees(Math.atan2(-(first.getX() - x), first.getZ() - z));
        second.teleportTo(level, x, y, z, EnumSet.noneOf(Relative.class), yaw, 0.0F, true);
        second.setYHeadRot(yaw);
    }

    private static boolean suffocated(ServerLevel level, double x, double y, double z) {
        BlockPos feet = new BlockPos((int) Math.floor(x), (int) Math.floor(y), (int) Math.floor(z));
        BlockPos eye = new BlockPos((int) Math.floor(x), (int) Math.floor(y + 1.62), (int) Math.floor(z));
        return !level.getBlockState(feet).getCollisionShape(level, feet).isEmpty()
            || !level.getBlockState(eye).getCollisionShape(level, eye).isEmpty();
    }
}
