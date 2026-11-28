package com.sidebyside.view;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

public final class SplitPick {
    private static final double BLOCK_REACH = 4.5;
    private static final double ENTITY_REACH = 3.0;

    private SplitPick() {
    }

    public static @Nullable HitResult pick(ClientLevel level, Entity cameraEntity, float partialTick) {
        Vec3 eye = cameraEntity.getEyePosition();
        Vec3 look = cameraEntity.getViewVector(partialTick);
        Vec3 blockEnd = eye.add(look.scale(BLOCK_REACH));
        BlockHitResult blockHit = level.clip(
            new ClipContext(eye, blockEnd, ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, cameraEntity)
        );
        Vec3 entityEnd = eye.add(look.scale(ENTITY_REACH));
        AABB box = cameraEntity.getBoundingBox().expandTowards(look.scale(ENTITY_REACH)).inflate(1.0);
        EntityHitResult entityHit = ProjectileUtil.getEntityHitResult(
            cameraEntity,
            eye,
            entityEnd,
            box,
            target -> !target.isSpectator() && target.isPickable(),
            ENTITY_REACH * ENTITY_REACH
        );
        boolean blockMiss = blockHit.getType() == HitResult.Type.MISS;
        if (entityHit == null) {
            return blockMiss ? null : blockHit;
        }
        if (blockMiss) {
            return entityHit;
        }
        double blockDistance = blockHit.getLocation().distanceToSqr(eye);
        double entityDistance = entityHit.getLocation().distanceToSqr(eye);
        return entityDistance < blockDistance ? entityHit : blockHit;
    }
}
