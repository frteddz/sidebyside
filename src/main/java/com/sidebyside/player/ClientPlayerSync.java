package com.sidebyside.player;

import com.sidebyside.ModInfo;
import com.sidebyside.player.AttackCharge;
import net.minecraft.client.Minecraft;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class ClientPlayerSync {
    private static final Logger LOG = LoggerFactory.getLogger(ModInfo.MOD_ID);
    private static int ticks;
    private static boolean hadReplica;
    private static int lastBuiltRadius = -1;

    private ClientPlayerSync() {
    }

    public static Player replica(Minecraft minecraft) {
        if (minecraft.level == null) {
            return null;
        }
        for (Player player : minecraft.level.players()) {
            if (player.getUUID().equals(SecondPlayer.fakeId())) {
                return player;
            }
        }
        return null;
    }

    public static void sync(Minecraft minecraft) {
        if (minecraft.getSingleplayerServer() == null || minecraft.level == null) {
            return;
        }
        ServerPlayer server = minecraft.getSingleplayerServer().getPlayerList().getPlayer(SecondPlayer.fakeId());
        Player client = replica(minecraft);
        ticks++;
        if (ticks % 600 == 0) {
            LOG.info(
                "[SBS sync] server={} replica={}",
                server == null ? "null" : server.getId() + " @" + server.position(),
                client == null ? "null" : client.getId() + " @" + client.position()
            );
        }
        boolean hasReplica = server != null && client != null;
        if (!hasReplica) {
            hadReplica = false;
            lastBuiltRadius = -1;
        } else if (!hadReplica) {
            hadReplica = true;
            int vanilla = minecraft.options.getEffectiveRenderDistance();
            double dist = minecraft.player == null ? 0.0 : minecraft.player.position().distanceTo(client.position());
            int need = Math.min(vanilla + (int) Math.ceil(dist / 16.0) + 1, 12);
            if ((lastBuiltRadius < 0 || need - lastBuiltRadius >= 4) && minecraft.levelRenderer != null) {
                lastBuiltRadius = need;
                minecraft.levelRenderer.allChanged();
            }
        }
        if (server == null) {
            return;
        }
        if (client == null) {
            return;
        }
        Inventory from = server.getInventory();
        Inventory to = client.getInventory();
        int size = Math.min(from.getContainerSize(), to.getContainerSize());
        for (int i = 0; i < size; i++) {
            ItemStack stack = from.getItem(i);
            if (!ItemStack.matches(to.getItem(i), stack)) {
                to.setItem(i, stack.copy());
            }
        }
        if (to.getSelectedSlot() != from.getSelectedSlot()) {
            to.setSelectedSlot(from.getSelectedSlot());
        }
        to.setChanged();
        client.getFoodData().setFoodLevel(server.getFoodData().getFoodLevel());
        client.getFoodData().setSaturation(server.getFoodData().getSaturationLevel());
        client.setAirSupply(server.getAirSupply());
        client.setHealth(server.getHealth());
        ((AttackCharge) client).sidebyside$setAttackStrengthTicker(
            ((AttackCharge) server).sidebyside$getAttackStrengthTicker()
        );
    }
}
