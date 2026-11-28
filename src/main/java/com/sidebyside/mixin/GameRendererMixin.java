package com.sidebyside.mixin;

import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.sidebyside.player.PlayerContext;
import com.sidebyside.view.SplitPick;
import com.sidebyside.view.SplitProjection;
import com.sidebyside.view.SplitState;
import com.sidebyside.view.SplitTargets;
import com.sidebyside.view.Viewport;
import java.util.List;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.CachedPerspectiveProjectionMatrixBuffer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.PerspectiveProjectionMatrixBuffer;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameRenderer.class)
public abstract class GameRendererMixin {
    @Shadow
    @Final
    private PerspectiveProjectionMatrixBuffer levelProjectionMatrixBuffer;

    @Shadow
    @Final
    private net.minecraft.client.renderer.GlobalSettingsUniform globalSettingsUniform;

    @Shadow
    private float fovModifier;

    @Shadow
    private float oldFovModifier;

    @Unique
    private SplitTargets sidebyside$targets = new SplitTargets();

    @Unique
    private net.minecraft.client.Camera sidebyside$halfCamera = new net.minecraft.client.Camera();

    @Redirect(
        method = "renderLevel",
        at = @At(
            value = "FIELD",
            target = "Lnet/minecraft/client/renderer/GameRenderer;mainCamera:Lnet/minecraft/client/Camera;"
        )
    )
    private net.minecraft.client.Camera sidebyside$halfCameraRender(net.minecraft.client.renderer.GameRenderer self) {
        if (SplitState.inHalf() && SplitState.current() == 1) {
            return this.sidebyside$halfCamera;
        }
        return self.getMainCamera();
    }

    @Redirect(
        method = "extractCamera",
        at = @At(
            value = "FIELD",
            target = "Lnet/minecraft/client/renderer/GameRenderer;mainCamera:Lnet/minecraft/client/Camera;"
        )
    )
    private net.minecraft.client.Camera sidebyside$halfCameraExtract(net.minecraft.client.renderer.GameRenderer self) {
        if (SplitState.inHalf() && SplitState.current() == 1) {
            return this.sidebyside$halfCamera;
        }
        return self.getMainCamera();
    }

    @Redirect(
        method = "render",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/GameRenderer;renderLevel(Lnet/minecraft/client/DeltaTracker;)V"
        )
    )
    private void sidebyside$splitRender(GameRenderer self, DeltaTracker deltaTracker) {
        Minecraft minecraft = Minecraft.getInstance();
        if (!SplitState.wantSplit(minecraft) || !SplitState.beginFrame()) {
            self.renderLevel(deltaTracker);
            return;
        }
        net.minecraft.world.entity.Entity previous = minecraft.getCameraEntity();
        try {
            List<Viewport> halves = SplitState.halves(minecraft);
            for (int i = 0; i < halves.size(); i++) {
                SplitState.setCurrent(i);
                SplitState.setTarget(this.sidebyside$targets.targetFor(i, halves.get(i)));
                sidebyside$setupCamera(minecraft, deltaTracker, i);
                net.minecraft.world.entity.Entity halfEntity = SplitState.halfEntity(i);
                if (halfEntity != null) {
                    minecraft.setCameraEntity(halfEntity);
                }
                sidebyside$pickHalf(minecraft, deltaTracker, i);
                sidebyside$updateGlobals(minecraft, deltaTracker, i);
                try {
                    self.renderLevel(deltaTracker);
                } finally {
                    SplitState.setTarget(null);
                    SplitState.setCurrent(-1);
                }
                org.lwjgl.opengl.GL11.glFlush();
            }
            this.sidebyside$targets.composite(minecraft, halves);
        } finally {
            minecraft.setCameraEntity(previous);
            SplitState.endFrame();
        }
    }

    @Inject(method = "getProjectionMatrix(F)Lorg/joml/Matrix4f;", at = @At("RETURN"), cancellable = true)
    private void sidebyside$halfProjection(float fov, CallbackInfoReturnable<Matrix4f> result) {
        if (!SplitState.inHalf()) {
            return;
        }
        Viewport viewport = SplitState.half(SplitState.current());
        GameRenderer self = (GameRenderer) (Object) this;
        result.setReturnValue(SplitProjection.forHalf(fov, viewport.aspect(), 0.05F, self.getDepthFar()));
    }

    @Redirect(
        method = "getFov",
        at = @At(
            value = "FIELD",
            target = "Lnet/minecraft/client/renderer/GameRenderer;fovModifier:F"
        )
    )
    private float sidebyside$fovModifier(GameRenderer self) {
        if (SplitState.inHalf() && SplitState.current() == 1) {
            return 1.0F;
        }
        return this.fovModifier;
    }

    @Redirect(
        method = "getFov",
        at = @At(
            value = "FIELD",
            target = "Lnet/minecraft/client/renderer/GameRenderer;oldFovModifier:F"
        )
    )
    private float sidebyside$oldFovModifier(GameRenderer self) {
        if (SplitState.inHalf() && SplitState.current() == 1) {
            return 1.0F;
        }
        return this.oldFovModifier;
    }

    @Redirect(
        method = "bobHurt",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Minecraft;getCameraEntity()Lnet/minecraft/world/entity/Entity;")
    )
    private net.minecraft.world.entity.Entity sidebyside$bobHurtEntity(Minecraft minecraft) {
        net.minecraft.world.entity.Entity half = SplitState.inHalf() ? SplitState.halfEntity(SplitState.current()) : null;
        return half != null ? half : minecraft.getCameraEntity();
    }

    @Redirect(
        method = "bobView",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Minecraft;getCameraEntity()Lnet/minecraft/world/entity/Entity;")
    )
    private net.minecraft.world.entity.Entity sidebyside$bobViewEntity(Minecraft minecraft) {
        net.minecraft.world.entity.Entity half = SplitState.inHalf() ? SplitState.halfEntity(SplitState.current()) : null;
        return half != null ? half : minecraft.getCameraEntity();
    }

    @Redirect(
        method = "renderItemInHand",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/ItemInHandRenderer;renderHandsWithItems(FLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/player/LocalPlayer;I)V"
        )
    )
    private void sidebyside$splitHands(
        net.minecraft.client.renderer.ItemInHandRenderer self,
        float partialTick,
        com.mojang.blaze3d.vertex.PoseStack poseStack,
        net.minecraft.client.renderer.SubmitNodeCollector submit,
        net.minecraft.client.player.LocalPlayer player,
        int light
    ) {
        if (SplitState.inHalf() && SplitState.current() == 1) {
            net.minecraft.world.entity.Entity cameraEntity = SplitState.halfEntity(1);
            if (cameraEntity instanceof net.minecraft.client.player.AbstractClientPlayer hands) {
                Minecraft minecraft = Minecraft.getInstance();
                int handLight = minecraft.getEntityRenderDispatcher().getPackedLightCoords(hands, partialTick);
                float swing = hands.getAttackAnim(partialTick);
                net.minecraft.world.InteractionHand swinging = hands.swingingArm != null
                    ? hands.swingingArm
                    : net.minecraft.world.InteractionHand.MAIN_HAND;
                float mainSwing = swinging == net.minecraft.world.InteractionHand.MAIN_HAND ? swing : 0.0F;
                float offSwing = swinging == net.minecraft.world.InteractionHand.OFF_HAND ? swing : 0.0F;
                ItemInHandInvoker arms = (ItemInHandInvoker) (Object) self;
                arms.sidebyside$renderArm(
                    hands, partialTick, hands.getXRot(partialTick), net.minecraft.world.InteractionHand.MAIN_HAND,
                    mainSwing, hands.getMainHandItem(), 0.0F, poseStack, submit, handLight
                );
                if (!hands.getOffhandItem().isEmpty()) {
                    arms.sidebyside$renderArm(
                        hands, partialTick, hands.getXRot(partialTick), net.minecraft.world.InteractionHand.OFF_HAND,
                        offSwing, hands.getOffhandItem(), 0.0F, poseStack, submit, handLight
                    );
                }
                return;
            }
            return;
        }
        self.renderHandsWithItems(partialTick, poseStack, submit, player, light);
    }

    private void sidebyside$updateGlobals(Minecraft minecraft, DeltaTracker deltaTracker, int half) {        net.minecraft.client.Camera camera = half == 1 ? this.sidebyside$halfCamera : ((GameRenderer) (Object) this).getMainCamera();
        this.globalSettingsUniform.update(
            minecraft.getWindow().getWidth(),
            minecraft.getWindow().getHeight(),
            minecraft.options.glintStrength().get(),
            minecraft.level == null ? 0L : minecraft.level.getGameTime(),
            deltaTracker,
            minecraft.options.getMenuBackgroundBlurriness(),
            camera,
            minecraft.options.textureFiltering().get() == net.minecraft.client.TextureFilteringMethod.RGSS
        );
    }

    private void sidebyside$pickHalf(Minecraft minecraft, DeltaTracker deltaTracker, int half) {
        if (half == 0 || minecraft.level == null) {
            return;
        }
        net.minecraft.world.entity.Entity cameraEntity = SplitState.halfEntity(half);
        if (cameraEntity == null) {
            return;
        }
        SplitState.setHalfHit(
            half,
            SplitPick.pick(
                minecraft.level, cameraEntity, deltaTracker.getGameTimeDeltaPartialTick(true)
            )
        );
    }

    @Redirect(
        method = "shouldRenderBlockOutline",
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
            value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/CachedPerspectiveProjectionMatrixBuffer;getBuffer(IIF)Lcom/mojang/blaze3d/buffers/GpuBufferSlice;"
        )
    )
    private GpuBufferSlice sidebyside$halfHandProjection(CachedPerspectiveProjectionMatrixBuffer self, int width, int height, float fov) {
        if (!SplitState.inHalf()) {
            return self.getBuffer(width, height, fov);
        }
        Viewport viewport = SplitState.half(SplitState.current());
        Matrix4f projection = SplitProjection.forHalf(fov, viewport.aspect(), 0.05F, 100.0F);
        return this.levelProjectionMatrixBuffer.getBuffer(projection);
    }

    private void sidebyside$setupCamera(Minecraft minecraft, DeltaTracker deltaTracker, int half) {
        if (half == 0 || minecraft.level == null) {
            SplitState.setHalfEntity(half, minecraft.getCameraEntity());
            return;
        }
        net.minecraft.world.entity.Entity cameraEntity = PlayerContext.forIndex(half).cameraEntity(minecraft.getCameraEntity());
        if (cameraEntity instanceof net.minecraft.server.level.ServerPlayer) {
            net.minecraft.world.entity.player.Player found = com.sidebyside.player.ClientPlayerSync.replica(minecraft);
            if (found != null) {
                cameraEntity = found;
            }
        }
        if (cameraEntity == null) {
            return;
        }
        SplitState.setHalfEntity(half, cameraEntity);
        this.sidebyside$halfCamera.tick();
        this.sidebyside$halfCamera.setup(
            minecraft.level,
            cameraEntity,
            !minecraft.options.getCameraType().isFirstPerson(),
            minecraft.options.getCameraType().isMirrored(),
            deltaTracker.getGameTimeDeltaPartialTick(true)
        );
    }
}
