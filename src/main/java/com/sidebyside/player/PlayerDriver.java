package com.sidebyside.player;

import com.sidebyside.ModInfo;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class PlayerDriver {
    private static final Logger LOG = LoggerFactory.getLogger(ModInfo.MOD_ID);

    private PlayerDriver() {
    }

    public static void drive(MinecraftServer server) {
        int tick = server.getTickCount();
        for (int i = 1; i < 4; i++) {
            PlayerContext context = PlayerContext.forIndex(i);
            ServerPlayer player = context.serverPlayer();
            if (player == null || player.isRemoved() || player.isDeadOrDying()) {
                continue;
            }
            PlayerInput input = context.snapshot();
            if (input == null) {
                continue;
            }
            applyLook(player, input);
            player.setJumping(input.jump());
            player.setShiftKeyDown(input.sneak());
            applyMove(player, input);
            player.setShiftKeyDown(input.sneak());
            if (tick % 600 == 0) {
                LOG.info(
                    "[SBS drive] player{} @{} vel={} input={} wish={},{} below={} hurt={} air={}",
                    i,
                    player.position(),
                    player.getDeltaMovement(),
                    context.input(),
                    input.moveForward(),
                    input.moveStrafe(),
                    player.verticalCollisionBelow,
                    player.hurtTime,
                    player.getAirSupply()
                );
            }
            if (input.attack() && context.takeAttack(tick)) {
                applyAttack(player);
            }
            if (input.use() && context.takeUse(tick)) {
                applyUse(player);
            }
            if (input.slotCycle() != 0 && context.takeSlot(tick)) {
                int selected = (player.getInventory().getSelectedSlot() + input.slotCycle()) % 9;
                if (selected < 0) {
                    selected += 9;
                }
                player.getInventory().setSelectedSlot(selected);
            }
        }
    }

    private static void applyLook(ServerPlayer player, PlayerInput input) {
        float yaw = player.getYRot() - input.lookX();
        float pitch = Mth.clamp(player.getXRot() - input.lookY(), -90.0F, 90.0F);
        player.setYRot(yaw);
        player.setXRot(pitch);
        player.setYHeadRot(yaw);
    }

    private static void applyMove(ServerPlayer player, PlayerInput input) {
        float sneakScale = input.sneak() ? 0.3F : 1.0F;
        player.zza = input.moveForward() * sneakScale;
        player.xxa = input.moveStrafe() * sneakScale;
    }

    private static void applyAttack(ServerPlayer player) {
        ((AttackCharge) player).sidebyside$setAttackStrengthTicker(20);
        float strength = player.getAttackStrengthScale(0.5F);
        if (strength < 0.9F) {
            return;
        }
        double reach = player.isCreative() ? 5.0 : 3.0;
        Vec3 eye = player.getEyePosition();
        Vec3 look = player.getViewVector(1.0F);
        Vec3 end = eye.add(look.scale(reach));
        AABB box = player.getBoundingBox().expandTowards(look.scale(reach)).inflate(1.0);
        EntityHitResult hit = ProjectileUtil.getEntityHitResult(
            player, eye, end, box, target -> !target.isSpectator() && target.isPickable(), reach * reach
        );
        if (hit != null && hit.getEntity() instanceof LivingEntity target) {
            player.attack(target);
        }
    }

    private static void applyUse(ServerPlayer player) {
        ServerLevel level = player.level();
        ItemStack stack = player.getMainHandItem();
        HitResult hit = player.pick(5.0, 1.0F, false);
        if (hit instanceof BlockHitResult blockHit) {
            player.gameMode.useItemOn(player, level, stack, InteractionHand.MAIN_HAND, blockHit);
        } else {
            player.gameMode.useItem(player, level, stack, InteractionHand.MAIN_HAND);
        }
    }
}
