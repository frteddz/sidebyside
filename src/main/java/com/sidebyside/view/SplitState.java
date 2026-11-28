package com.sidebyside.view;

import com.mojang.blaze3d.pipeline.RenderTarget;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.HitResult;
import org.jspecify.annotations.Nullable;

public final class SplitState {
    private static int current = -1;
    private static int guiHalf = -1;
    private static boolean rendering;
    private static RenderTarget target;
    private static List<Viewport> halves;
    private static final Entity[] halfEntities = new Entity[4];
    private static final HitResult[] halfHits = new HitResult[4];
    private static net.minecraft.world.item.ItemStack p2Totem = net.minecraft.world.item.ItemStack.EMPTY;
    private static long p2TotemStart = -1L;

    private SplitState() {
    }

    public static boolean wantSplit(Minecraft minecraft) {
        return minecraft.level != null && minecraft.player != null;
    }

    public static List<Viewport> halves(Minecraft minecraft) {
        int width = minecraft.getMainRenderTarget().width;
        int height = minecraft.getMainRenderTarget().height;
        halves = List.of(Viewport.first(width, height), Viewport.second(width, height));
        return halves;
    }

    public static Viewport half(int index) {
        return halves.get(index);
    }

    public static boolean beginFrame() {
        if (rendering) {
            return false;
        }
        rendering = true;
        return true;
    }

    public static void endFrame() {
        rendering = false;
        current = -1;
        guiHalf = -1;
        target = null;
    }

    public static void setHalfEntity(int half, @Nullable Entity entity) {
        halfEntities[half] = entity;
    }

    public static @Nullable Entity halfEntity(int half) {
        return halfEntities[half];
    }

    public static void setHalfHit(int half, @Nullable HitResult hit) {
        halfHits[half] = hit;
    }

    public static @Nullable HitResult halfHit(int half) {
        return halfHits[half];
    }

    public static void setP2Totem(net.minecraft.world.item.ItemStack item, long gameTime) {
        p2Totem = item.copy();
        p2TotemStart = gameTime;
    }

    public static net.minecraft.world.item.ItemStack p2Totem() {
        return p2Totem;
    }

    public static long p2TotemStart() {
        return p2TotemStart;
    }

    public static void setCurrent(int half) {
        current = half;
    }

    public static int current() {
        return current;
    }

    public static void setGuiHalf(int half) {
        guiHalf = half;
    }

    public static int guiHalf() {
        return guiHalf;
    }

    public static boolean inHalf() {
        return current >= 0;
    }

    public static void setTarget(RenderTarget halfTarget) {
        target = halfTarget;
    }

    public static RenderTarget currentTarget() {
        return target;
    }
}
