package com.moon.client.hud;

import com.moon.client.render.BlurSupport;

import com.moon.client.account.MoonClass_ah;
import com.moon.client.profiler.MoonClass_pr;
import com.moon.client.render.MoonClass_sd;
import com.moon.client.render.MoonClass_vc;
import com.moon.client.render.MoonClass_ve;
import com.moon.client.render.MoonClass_vk;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.shader.Framebuffer;

public final class MoonClass_nk {
    private static final Minecraft vE = Minecraft.getMinecraft();
    private static final MoonClass_pm vF = MoonClass_pr.av("Effect backdrop");
    private final Framebuffer vG = new Framebuffer(1, 1, false);
    private final Framebuffer vH = new Framebuffer(1, 1, false);

    public MoonClass_nk() {
        if (BlurSupport.enabled() && vE != null && vE.displayWidth > 1 && vE.displayHeight > 1) {
            MoonClass_sd.a(this.vG, vE.displayWidth, vE.displayHeight);
            MoonClass_sd.a(this.vH, vE.displayWidth, vE.displayHeight);
        }
    }
    private long vI = Long.MIN_VALUE;
    private long vJ = Long.MIN_VALUE;
    private float vK;
    private float vL;

    public void a(long cacheKey, Runnable drawTask) {
        if (BlurSupport.skipOnZink()) {
            drawTask.run();
            return;
        }

        try (MoonClass_pr.Inner_a section = vF.sr()) {
            MoonClass_nl hudManager = MoonClass_ah.aJ().bg();
            Framebuffer mainFramebuffer = vE.getFramebuffer();
            if (a(this.vG)) {
                this.vI = Long.MIN_VALUE;
            }

            if (a(this.vH)) {
                this.vJ = Long.MIN_VALUE;
            }

            GlStateManager.enableRescaleNormal();
            if (hudManager.pr()) {
                this.a(hudManager, mainFramebuffer, cacheKey, drawTask);
            }

            if (hudManager.ps()) {
                this.a(hudManager.getVS(), mainFramebuffer, cacheKey, drawTask);
            }

            mainFramebuffer.bindFramebuffer(true);
            GlStateManager.bindTexture(0);
            GlStateManager.enableAlpha();
            GlStateManager.enableBlend();
            GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
        }
    }

    private void a(MoonClass_nl hudManager, Framebuffer targetFramebuffer, long cacheKey, Runnable drawTask) {
        if (this.vI != cacheKey) {
            this.vG.bindFramebuffer(true);
            MoonClass_sd.clear();
            GlStateManager.enableBlend();
            GlStateManager.tryBlendFuncSeparate(770, 771, 1, 771);
            drawTask.run();
            this.vI = cacheKey;
        }

        targetFramebuffer.bindFramebuffer(true);
        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(770, 771, 1, 771);
        MoonClass_vc.k(hudManager.getVR().vx().framebufferTexture, this.vG.framebufferTexture);
    }

    private void a(MoonClass_nj_np shadowRenderer, Framebuffer targetFramebuffer, long cacheKey, Runnable drawTask) {
        if (this.vJ != cacheKey || this.vK != shadowRenderer.wu() || this.vL != shadowRenderer.strength()) {
            MoonClass_vk.a(this.vH, shadowRenderer.wu(), shadowRenderer.strength(), drawTask);
            this.vJ = cacheKey;
            this.vK = shadowRenderer.wu();
            this.vL = shadowRenderer.strength();
        }

        targetFramebuffer.bindFramebuffer(true);
        MoonClass_vk.xO();
        MoonClass_ve.a(this.vH.framebufferTexture, 1.0F, 1.0F, 1.0F, 1.0F);
    }

    private static boolean a(Framebuffer framebuffer) {
        if (framebuffer.framebufferWidth == vE.displayWidth && framebuffer.framebufferHeight == vE.displayHeight) {
            return false;
        }

        MoonClass_sd.a(framebuffer, vE.displayWidth, vE.displayHeight);
        return true;
    }
}
