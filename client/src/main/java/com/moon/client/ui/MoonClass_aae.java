package com.moon.client.ui;

import com.moon.client.render.BlurSupport;

import com.moon.client.render.MoonClass_sd;
import com.moon.client.render.MoonClass_vc;
import com.moon.client.render.MoonClass_ve;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.shader.Framebuffer;
import net.optifine.render.GlBlendState;
import org.lwjgl.opengl.GL11;

public class MoonClass_aae {
    public static final int Rt = 8;
    private static final GlBlendState Ru = new GlBlendState(true, 770, 771, 1, 771);
    private static final float Rv = 2.5F;
    private final Framebuffer Rw = new Framebuffer(1, 1, true);
    private final Framebuffer Rx = new Framebuffer(1, 1, false);
    private final MoonClass_vc Ry = new MoonClass_vc(1, 0);
    private Framebuffer Rz;

    public MoonClass_aae() {
        Minecraft mc = Minecraft.getMinecraft();
        if (BlurSupport.enabled() && mc != null && mc.displayWidth > 1 && mc.displayHeight > 1) {
            MoonClass_sd.a(this.Rw, mc.displayWidth, mc.displayHeight);
            MoonClass_sd.a(this.Rx, mc.displayWidth, mc.displayHeight);
            this.Ry.prewarmLevels(mc.displayWidth, mc.displayHeight, 8);
        }
    }

    public static boolean pO() {
        return OpenGlHelper.useVbo() && !GlStateManager.Si();
    }

    public boolean Ay() {
        if (BlurSupport.skipOnZink()) {
            return false;
        }

        Minecraft mc = Minecraft.getMinecraft();
        if (pO() && this.Rz == null) {
            MoonClass_sd.a(this.Rw, mc.displayWidth, mc.displayHeight);
            this.Rz = mc.getFramebuffer();
            mc.c(this.Rw);
            this.Rw.bindFramebuffer(true);
            GL11.glColorMask(true, true, true, true);
            GlStateManager.colorMask(true, true, true, true);
            GL11.glDepthMask(true);
            GlStateManager.depthMask(true);
            GL11.glClearColor(0.0F, 0.0F, 0.0F, 0.0F);
            GL11.glClearDepth(1.0);
            GL11.glClearStencil(0);
            GL11.glClear(17664);
            GlStateManager.color(0.0F, 0.0F, 0.0F, 0.0F);
            GlStateManager.clearDepth(1.0);
            GlStateManager.lockBlend(Ru);
            return true;
        } else {
            return false;
        }
    }

    public void by(float blurRadius) {
        if (BlurSupport.skipOnZink()) {
            return;
        }

        Minecraft mc = Minecraft.getMinecraft();
        GlStateManager.unlockBlend();
        mc.c(this.Rz);
        Framebuffer targetFramebuffer = this.Rz;
        this.Rz = null;
        blurRadius = Math.max(0.0F, Math.min(8.0F, blurRadius));
        int blurredTextureId = this.Ry.a(this.Rw.framebufferTexture, mc.displayWidth, mc.displayHeight, blurRadius, 2.5F);
        targetFramebuffer.bindFramebuffer(true);
        GlStateManager.enableBlend();
        GlStateManager.enableLighting();
        GlStateManager.disableAlpha();
        GlStateManager.enableRescaleNormal();
        GlStateManager.tryBlendFuncSeparate(1, 771, 1, 771);
        MoonClass_ve.a(blurredTextureId, 1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.bindTexture(0);
        GlStateManager.disableRescaleNormal();
        GlStateManager.enableAlpha();
        GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
    }

    public void a(int textureId, Runnable drawTask) {
        if (BlurSupport.skipOnZink()) {
            drawTask.run();
            return;
        }

        Minecraft mc = Minecraft.getMinecraft();
        Framebuffer mainFramebuffer = mc.getFramebuffer();
        MoonClass_sd.a(this.Rx, mc.displayWidth, mc.displayHeight);
        this.Rx.framebufferClear();
        this.Rx.bindFramebuffer(true);
        drawTask.run();
        mainFramebuffer.bindFramebuffer(true);
        MoonClass_vc.k(textureId, this.Rx.framebufferTexture);
    }
}
