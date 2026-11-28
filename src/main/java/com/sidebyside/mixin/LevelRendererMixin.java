package com.sidebyside.mixin;

import com.sidebyside.view.SplitRenderDistance;
import com.sidebyside.view.SplitState;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.TickRateManager;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.gen.Invoker;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(LevelRenderer.class)
public abstract class LevelRendererMixin {
    @Shadow
    @Final
    private Minecraft minecraft;

    @Shadow
    private ClientLevel level;

    @Shadow
    @Final
    private EntityRenderDispatcher entityRenderDispatcher;

    @Shadow
    protected abstract boolean shouldShowEntityOutlines();

    @Shadow
    public abstract boolean isSectionCompiledAndVisible(BlockPos blockPos);

    @Invoker("extractEntity")
    public abstract EntityRenderState sidebyside$extract(Entity entity, float partialTick);

    /**
     * @author sidebyside
     * @reason Show the local player in other players halves. Vanilla only
     * draws the local player when it is the camera entity.
     */
    @Overwrite
    private void extractVisibleEntities(Camera camera, Frustum frustum, DeltaTracker deltaTracker, net.minecraft.client.renderer.state.LevelRenderState levelRenderState) {
        net.minecraft.world.phys.Vec3 vec3 = camera.position();
        double d = vec3.x();
        double e = vec3.y();
        double f = vec3.z();
        net.minecraft.client.multiplayer.ClientLevel world = this.level;
        TickRateManager tickRateManager = world.tickRateManager();
        boolean showOutlines = this.shouldShowEntityOutlines();
        Entity.setViewScale(
            Mth.clamp(SplitRenderDistance.effective(this.minecraft, this.minecraft.options.getEffectiveRenderDistance()) / 8.0, 1.0, 2.5) * this.minecraft.options.entityDistanceScaling().get()
        );

        for (Entity entity : world.entitiesForRendering()) {
            if (this.entityRenderDispatcher.shouldRender(entity, frustum, d, e, f) || entity.hasIndirectPassenger(this.minecraft.player)) {
                BlockPos blockPos = entity.blockPosition();
                if ((world.isOutsideBuildHeight(blockPos.getY()) || this.isSectionCompiledAndVisible(blockPos))
                    && (entity != camera.entity() || camera.isDetached() || camera.entity() instanceof LivingEntity && ((LivingEntity) camera.entity()).isSleeping())
                    && (!(entity instanceof LocalPlayer) || camera.entity() == entity || sidebyside$showLocalPlayer(entity))) {
                    if (entity.tickCount == 0) {
                        entity.xOld = entity.getX();
                        entity.yOld = entity.getY();
                        entity.zOld = entity.getZ();
                    }

                    float g = deltaTracker.getGameTimeDeltaPartialTick(!tickRateManager.isEntityFrozen(entity));
                    EntityRenderState entityRenderState = this.sidebyside$extract(entity, g);
                    levelRenderState.entityRenderStates.add(entityRenderState);
                    if (entityRenderState.appearsGlowing() && showOutlines) {
                        levelRenderState.haveGlowingEntities = true;
                    }
                }
            }
        }
    }

    private boolean sidebyside$showLocalPlayer(Entity entity) {
        return SplitState.inHalf()
            && SplitState.current() != 0
            && entity == this.minecraft.player;
    }

    @Redirect(
        method = "extractBlockOutline",
        at = @At(
            value = "FIELD",
            target = "Lnet/minecraft/client/Minecraft;hitResult:Lnet/minecraft/world/phys/HitResult;"
        )
    )
    private net.minecraft.world.phys.HitResult sidebyside$outlineHitResult(Minecraft minecraft) {
        if (SplitState.inHalf() && SplitState.current() == 1) {
            net.minecraft.world.phys.HitResult half = SplitState.halfHit(1);
            if (half != null) {
                return half;
            }
        }
        return minecraft.hitResult;
    }

    @Redirect(
        method = "renderLevel",
        at = @At(
            value = "FIELD",
            target = "Lnet/minecraft/client/Minecraft;crosshairPickEntity:Lnet/minecraft/world/entity/Entity;"
        )
    )
    private net.minecraft.world.entity.Entity sidebyside$pickEntity(Minecraft minecraft) {
        if (SplitState.inHalf() && SplitState.current() == 1) {
            net.minecraft.world.phys.HitResult half = SplitState.halfHit(1);
            if (half instanceof net.minecraft.world.phys.EntityHitResult entityHit) {
                return entityHit.getEntity();
            }
        }
        return minecraft.crosshairPickEntity;
    }

    @Redirect(
        method = {"allChanged", "cullTerrain", "renderLevel", "addWeatherPass"},
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/Options;getEffectiveRenderDistance()I"
        )
    )
    private int sidebyside$halfRenderDistance(net.minecraft.client.Options self) {
        return SplitRenderDistance.effective(this.minecraft, self.getEffectiveRenderDistance());
    }

    @Redirect(
        method = "cullTerrain",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/ViewArea;repositionCamera(Lnet/minecraft/core/SectionPos;)V"
        )
    )
    private void sidebyside$pinGridCenter(net.minecraft.client.renderer.ViewArea self, net.minecraft.core.SectionPos pos) {
        if (SplitState.inHalf() && SplitState.current() == 1) {
            return;
        }
        self.repositionCamera(pos);
    }
}
