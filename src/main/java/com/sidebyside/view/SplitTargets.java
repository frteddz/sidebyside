package com.sidebyside.view;

import com.mojang.blaze3d.opengl.GlTexture;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import java.util.List;
import net.minecraft.client.Minecraft;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL30;

public final class SplitTargets implements AutoCloseable {
    private RenderTarget left;
    private RenderTarget right;
    private int readFbo = -1;
    private int drawFbo = -1;

    public RenderTarget targetFor(int half, Viewport viewport) {
        if (half == 0) {
            this.left = sized(this.left, "sidebyside-left", viewport);
            return this.left;
        }
        this.right = sized(this.right, "sidebyside-right", viewport);
        return this.right;
    }

    public void composite(Minecraft minecraft, List<Viewport> halves) {
        RenderTarget main = minecraft.getMainRenderTarget();
        RenderTarget[] pair = {this.left, this.right};
        if (this.readFbo < 0) {
            this.readFbo = GL30.glGenFramebuffers();
            this.drawFbo = GL30.glGenFramebuffers();
        }
        int readBinding = GL11.glGetInteger(GL30.GL_READ_FRAMEBUFFER_BINDING);
        int drawBinding = GL11.glGetInteger(GL30.GL_DRAW_FRAMEBUFFER_BINDING);
        boolean scissorWasEnabled = GL11.glIsEnabled(GL11.GL_SCISSOR_TEST);
        GL11.glDisable(GL11.GL_SCISSOR_TEST);
        try {
            int mainId = ((GlTexture) main.getColorTexture()).glId();
            for (int i = 0; i < halves.size(); i++) {
                Viewport viewport = halves.get(i);
                int halfId = ((GlTexture) pair[i].getColorTexture()).glId();
                GL30.glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER, this.readFbo);
                GL30.glFramebufferTexture2D(
                    GL30.GL_READ_FRAMEBUFFER, GL30.GL_COLOR_ATTACHMENT0, GL11.GL_TEXTURE_2D, halfId, 0
                );
                GL30.glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER, this.drawFbo);
                GL30.glFramebufferTexture2D(
                    GL30.GL_DRAW_FRAMEBUFFER, GL30.GL_COLOR_ATTACHMENT0, GL11.GL_TEXTURE_2D, mainId, 0
                );
                GL30.glBlitFramebuffer(
                    0,
                    0,
                    viewport.width(),
                    viewport.height(),
                    viewport.x(),
                    viewport.y(),
                    viewport.x() + viewport.width(),
                    viewport.y() + viewport.height(),
                    GL11.GL_COLOR_BUFFER_BIT,
                    GL11.GL_NEAREST
                );
            }
        } finally {
            GL30.glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER, readBinding);
            GL30.glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER, drawBinding);
            if (scissorWasEnabled) {
                GL11.glEnable(GL11.GL_SCISSOR_TEST);
            }
        }
    }

    private RenderTarget sized(RenderTarget current, String name, Viewport viewport) {
        if (current != null && current.width == viewport.width() && current.height == viewport.height()) {
            return current;
        }
        if (current != null) {
            current.destroyBuffers();
        }
        return new TextureTarget(name, viewport.width(), viewport.height(), true);
    }

    @Override
    public void close() {
        if (this.readFbo >= 0) {
            GL30.glDeleteFramebuffers(this.readFbo);
            GL30.glDeleteFramebuffers(this.drawFbo);
            this.readFbo = -1;
            this.drawFbo = -1;
        }
        if (this.left != null) {
            this.left.destroyBuffers();
            this.left = null;
        }
        if (this.right != null) {
            this.right.destroyBuffers();
            this.right = null;
        }
    }
}
