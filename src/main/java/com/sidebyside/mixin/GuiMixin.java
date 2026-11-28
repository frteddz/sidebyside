package com.sidebyside.mixin;

import com.sidebyside.config.SideBySideConfig;
import com.sidebyside.player.PlayerContext;
import com.sidebyside.view.SplitLayout;
import com.sidebyside.view.SplitState;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.LevelLoadingScreen;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Gui.class)
public abstract class GuiMixin {
    @Shadow
    @Final
    private Minecraft minecraft;

    @Shadow
    private void renderCrosshair(GuiGraphics guiGraphics, DeltaTracker deltaTracker) {
    }

    @Shadow
    private void renderCameraOverlays(GuiGraphics guiGraphics, DeltaTracker deltaTracker) {
    }

    @Shadow
    private void renderHotbarAndDecorations(GuiGraphics guiGraphics, DeltaTracker deltaTracker) {
    }

    @Shadow
    private void renderEffects(GuiGraphics guiGraphics, DeltaTracker deltaTracker) {
    }

    @Shadow
    private void renderBossOverlay(GuiGraphics guiGraphics, DeltaTracker deltaTracker) {
    }

    @Shadow
    private void renderSleepOverlay(GuiGraphics guiGraphics, DeltaTracker deltaTracker) {
    }

    @Shadow
    private void renderDemoOverlay(GuiGraphics guiGraphics, DeltaTracker deltaTracker) {
    }

    @Shadow
    private void renderScoreboardSidebar(GuiGraphics guiGraphics, DeltaTracker deltaTracker) {
    }

    @Shadow
    private void renderOverlayMessage(GuiGraphics guiGraphics, DeltaTracker deltaTracker) {
    }

    @Shadow
    private void renderTitle(GuiGraphics guiGraphics, DeltaTracker deltaTracker) {
    }

    @Shadow
    private void renderChat(GuiGraphics guiGraphics, DeltaTracker deltaTracker) {
    }

    @Shadow
    private void renderTabList(GuiGraphics guiGraphics, DeltaTracker deltaTracker) {
    }

    @Shadow
    private void renderSubtitleOverlay(GuiGraphics guiGraphics, boolean bl) {
    }

    @Redirect(
        method = "render",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/Gui;renderCrosshair(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/client/DeltaTracker;)V"
        )
    )
    private void sidebyside$splitCrosshair(Gui self, GuiGraphics graphics, DeltaTracker deltaTracker) {
        if (!SplitState.wantSplit(this.minecraft)) {
            this.renderCrosshair(graphics, deltaTracker);
            return;
        }
        int width = this.minecraft.getWindow().getGuiScaledWidth();
        int height = this.minecraft.getWindow().getGuiScaledHeight();
        if (SideBySideConfig.get().layout() == SplitLayout.VERTICAL) {
            int middle = height / 2;
            int topCenter = middle / 2;
            int bottomCenter = middle + (height - middle) / 2;
            sidebyside$drawHalfCrosshair(graphics, deltaTracker, 0, 0, width, middle, 0.0F, topCenter - height / 2.0F);
            sidebyside$drawHalfCrosshair(graphics, deltaTracker, 0, middle, width, height, 0.0F, bottomCenter - height / 2.0F);
            return;
        }
        int middle = width / 2;
        int leftCenter = middle / 2;
        int rightCenter = middle + (width - middle) / 2;
        sidebyside$drawHalfCrosshair(graphics, deltaTracker, 0, 0, middle, height, leftCenter - width / 2.0F, 0.0F);
        sidebyside$drawHalfCrosshair(graphics, deltaTracker, middle, 0, width, height, rightCenter - width / 2.0F, 0.0F);
    }

    private void sidebyside$drawHalfCrosshair(GuiGraphics graphics, DeltaTracker deltaTracker, int minX, int minY, int maxX, int maxY, float shiftX, float shiftY) {
        graphics.pose().pushMatrix();
        graphics.enableScissor(minX, minY, maxX, maxY);
        graphics.pose().translate(shiftX, shiftY);
        this.renderCrosshair(graphics, deltaTracker);
        graphics.disableScissor();
        graphics.pose().popMatrix();
    }

    @Redirect(
        method = "renderCrosshair",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/player/LocalPlayer;getAttackStrengthScale(F)F"
        )
    )
    private float sidebyside$halfAttackStrength(net.minecraft.client.player.LocalPlayer self, float adjust) {
        if (SplitState.guiHalf() == 1) {
            Entity half = SplitState.halfEntity(1);
            if (half instanceof net.minecraft.world.entity.player.Player player) {
                return player.getAttackStrengthScale(adjust);
            }
        }
        return self.getAttackStrengthScale(adjust);
    }

    @Redirect(
        method = "renderCrosshair",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/player/LocalPlayer;getCurrentItemAttackStrengthDelay()F"
        )
    )
    private float sidebyside$halfAttackDelay(net.minecraft.client.player.LocalPlayer self) {
        if (SplitState.guiHalf() == 1) {
            Entity half = SplitState.halfEntity(1);
            if (half instanceof net.minecraft.world.entity.player.Player player) {
                return player.getCurrentItemAttackStrengthDelay();
            }
        }
        return self.getCurrentItemAttackStrengthDelay();
    }

    @Redirect(
        method = "renderCrosshair",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/player/LocalPlayer;getActiveItem()Lnet/minecraft/world/item/ItemStack;"
        )
    )
    private net.minecraft.world.item.ItemStack sidebyside$halfActiveItem(net.minecraft.client.player.LocalPlayer self) {
        if (SplitState.guiHalf() == 1) {
            Entity half = SplitState.halfEntity(1);
            if (half instanceof net.minecraft.world.entity.LivingEntity living) {
                return living.getActiveItem();
            }
        }
        return self.getActiveItem();
    }

    @Redirect(
        method = "renderCrosshair",
        at = @At(
            value = "FIELD",
            target = "Lnet/minecraft/client/Minecraft;crosshairPickEntity:Lnet/minecraft/world/entity/Entity;"
        )
    )
    private net.minecraft.world.entity.Entity sidebyside$halfPickEntity(Minecraft minecraft) {
        if (SplitState.guiHalf() == 1) {
            net.minecraft.world.phys.HitResult half = SplitState.halfHit(1);
            if (half instanceof net.minecraft.world.phys.EntityHitResult entityHit) {
                return entityHit.getEntity();
            }
        }
        return minecraft.crosshairPickEntity;
    }

    @Redirect(
        method = "renderCrosshair",
        at = @At(
            value = "FIELD",
            target = "Lnet/minecraft/client/Minecraft;hitResult:Lnet/minecraft/world/phys/HitResult;"
        )
    )
    private net.minecraft.world.phys.HitResult sidebyside$halfHitResult(Minecraft minecraft) {
        if (SplitState.guiHalf() == 1) {
            net.minecraft.world.phys.HitResult half = SplitState.halfHit(1);
            if (half != null) {
                return half;
            }
        }
        return minecraft.hitResult;
    }

    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    private void sidebyside$splitHud(GuiGraphics graphics, DeltaTracker deltaTracker, CallbackInfo info) {
        Minecraft minecraft = this.minecraft;
        if (minecraft.screen instanceof LevelLoadingScreen) {
            return;
        }
        if (minecraft.options.hideGui) {
            return;
        }
        if (!SplitState.wantSplit(minecraft) || PlayerContext.forIndex(1).serverPlayer() == null) {
            return;
        }
        Entity first = minecraft.player;
        Entity second = SplitState.halfEntity(1);
        if (first == null || second == null) {
            return;
        }
        info.cancel();
        Entity previous = minecraft.getCameraEntity();
        try {
            sidebyside$drawHalfHud(graphics, deltaTracker, first, 0);
            sidebyside$drawHalfHud(graphics, deltaTracker, second, 1);
        } finally {
            minecraft.setCameraEntity(previous);
            SplitState.setGuiHalf(-1);
        }
        this.renderEffects(graphics, deltaTracker);
        this.renderBossOverlay(graphics, deltaTracker);
        this.renderSleepOverlay(graphics, deltaTracker);
        this.renderDemoOverlay(graphics, deltaTracker);
        this.renderScoreboardSidebar(graphics, deltaTracker);
        this.renderOverlayMessage(graphics, deltaTracker);
        this.renderTitle(graphics, deltaTracker);
        this.renderTabList(graphics, deltaTracker);
        boolean inGameUi = minecraft.screen == null || minecraft.screen.isInGameUi();
        this.renderSubtitleOverlay(graphics, inGameUi);
        sidebyside$splitChrome(graphics);
    }

    private void sidebyside$drawHalfHud(GuiGraphics graphics, DeltaTracker deltaTracker, Entity cameraEntity, int half) {
        Minecraft minecraft = this.minecraft;
        minecraft.setCameraEntity(cameraEntity);
        SplitState.setGuiHalf(half);
        try {
            sidebyside$drawHalfHudInner(graphics, deltaTracker, half);
        } finally {
            SplitState.setGuiHalf(-1);
        }
    }

    private void sidebyside$drawHalfHudInner(GuiGraphics graphics, DeltaTracker deltaTracker, int half) {
        Minecraft minecraft = this.minecraft;
        int width = minecraft.getWindow().getGuiScaledWidth();
        int height = minecraft.getWindow().getGuiScaledHeight();
        boolean vertical = SideBySideConfig.get().layout() == SplitLayout.VERTICAL;
        int middleX = width / 2;
        int middleY = height / 2;
        int minX;
        int minY;
        int maxX;
        int maxY;
        float centerX;
        float centerY;
        float bottomX;
        float bottomY;
        if (vertical) {
            if (half == 0) {
                minX = 0;
                minY = 0;
                maxX = width;
                maxY = middleY;
                centerX = 0.0F;
                centerY = middleY / 2.0F - height / 2.0F;
                bottomX = 0.0F;
                bottomY = middleY - height;
            } else {
                minX = 0;
                minY = middleY;
                maxX = width;
                maxY = height;
                centerX = 0.0F;
                centerY = middleY + (height - middleY) / 2.0F - height / 2.0F;
                bottomX = 0.0F;
                bottomY = 0.0F;
            }
        } else {
            if (half == 0) {
                minX = 0;
                minY = 0;
                maxX = middleX;
                maxY = height;
                centerX = middleX / 2.0F - width / 2.0F;
                centerY = 0.0F;
                bottomX = centerX;
                bottomY = 0.0F;
            } else {
                minX = middleX;
                minY = 0;
                maxX = width;
                maxY = height;
                centerX = middleX + (width - middleX) / 2.0F - width / 2.0F;
                centerY = 0.0F;
                bottomX = centerX;
                bottomY = 0.0F;
            }
        }
        graphics.pose().pushMatrix();
        graphics.enableScissor(minX, minY, maxX, maxY);
        this.renderCameraOverlays(graphics, deltaTracker);
        graphics.disableScissor();
        graphics.pose().popMatrix();
        graphics.pose().pushMatrix();
        graphics.enableScissor(minX, minY, maxX, maxY);
        graphics.pose().translate(centerX, centerY);
        this.renderCrosshair(graphics, deltaTracker);
        graphics.disableScissor();
        graphics.pose().popMatrix();
        graphics.nextStratum();
        graphics.pose().pushMatrix();
        graphics.enableScissor(minX, minY, maxX, maxY);
        graphics.pose().translate(bottomX, bottomY);
        this.renderHotbarAndDecorations(graphics, deltaTracker);
        graphics.disableScissor();
        graphics.pose().popMatrix();
        graphics.nextStratum();
        graphics.pose().pushMatrix();
        graphics.enableScissor(minX, minY, maxX, maxY);
        graphics.pose().translate(bottomX, bottomY);
        this.renderChat(graphics, deltaTracker);
        graphics.disableScissor();
        graphics.pose().popMatrix();
    }

    private void sidebyside$splitChrome(GuiGraphics graphics) {
        int width = this.minecraft.getWindow().getGuiScaledWidth();
        int height = this.minecraft.getWindow().getGuiScaledHeight();
        if (SideBySideConfig.get().layout() == SplitLayout.VERTICAL) {
            int middle = height / 2;
            graphics.fill(0, middle - 1, width, middle + 1, 0xFF000000);
            sidebyside$halfName(graphics, this.minecraft.player.getName().getString(), 6, 6);
            sidebyside$secondName(graphics, 6, middle + 6);
            return;
        }
        int middle = width / 2;
        graphics.fill(middle - 1, 0, middle + 1, height, 0xFF000000);
        sidebyside$halfName(graphics, this.minecraft.player.getName().getString(), 6, 6);
        sidebyside$secondName(graphics, middle + 6, 6);
    }

    private void sidebyside$halfName(GuiGraphics graphics, String name, int x, int y) {
        graphics.drawString(this.minecraft.font, name, x, y, 0xFFFFFFFF, true);
    }

    private void sidebyside$secondName(GuiGraphics graphics, int x, int y) {
        net.minecraft.server.level.ServerPlayer second = PlayerContext.forIndex(1).serverPlayer();
        if (second == null) {
            return;
        }
        sidebyside$halfName(graphics, second.getName().getString(), x, y);
    }

    private net.minecraft.world.level.GameType sidebyside$halfMode() {
        if (SplitState.guiHalf() == 1) {
            net.minecraft.server.level.ServerPlayer second = PlayerContext.forIndex(1).serverPlayer();
            if (second != null) {
                return second.gameMode.getGameModeForPlayer();
            }
        }
        return null;
    }

    @Redirect(
        method = "renderHotbarAndDecorations",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/multiplayer/MultiPlayerGameMode;getPlayerMode()Lnet/minecraft/world/level/GameType;"
        )
    )
    private net.minecraft.world.level.GameType sidebyside$halfPlayerMode(net.minecraft.client.multiplayer.MultiPlayerGameMode self) {
        net.minecraft.world.level.GameType half = sidebyside$halfMode();
        return half != null ? half : self.getPlayerMode();
    }

    @Redirect(
        method = "renderHotbarAndDecorations",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/multiplayer/MultiPlayerGameMode;canHurtPlayer()Z"
        )
    )
    private boolean sidebyside$halfCanHurt(net.minecraft.client.multiplayer.MultiPlayerGameMode self) {
        net.minecraft.world.level.GameType half = sidebyside$halfMode();
        if (half != null) {
            return half.isSurvival();
        }
        return self.canHurtPlayer();
    }

    @Redirect(
        method = "renderHotbarAndDecorations",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/multiplayer/MultiPlayerGameMode;hasExperience()Z"
        )
    )
    private boolean sidebyside$halfHasExperience(net.minecraft.client.multiplayer.MultiPlayerGameMode self) {
        net.minecraft.world.level.GameType half = sidebyside$halfMode();
        if (half != null) {
            return half.isSurvival();
        }
        return self.hasExperience();
    }

    @Redirect(
        method = "renderHotbarAndDecorations",
        at = @At(
            value = "FIELD",
            target = "Lnet/minecraft/client/player/LocalPlayer;experienceLevel:I"
        )
    )
    private int sidebyside$halfExperienceLevel(net.minecraft.client.player.LocalPlayer self) {
        if (SplitState.guiHalf() == 1) {
            Entity half = SplitState.halfEntity(1);
            if (half instanceof net.minecraft.world.entity.player.Player player) {
                return player.experienceLevel;
            }
        }
        return self.experienceLevel;
    }

    @Redirect(
        method = "renderHotbarAndDecorations",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/Gui;renderSelectedItemName(Lnet/minecraft/client/gui/GuiGraphics;)V"
        )
    )
    private void sidebyside$halfSelectedName(Gui self, GuiGraphics graphics) {
        if (SplitState.guiHalf() == 1) {
            return;
        }
        this.renderSelectedItemName(graphics);
    }

    @Shadow
    private void renderSelectedItemName(GuiGraphics guiGraphics) {
    }
}