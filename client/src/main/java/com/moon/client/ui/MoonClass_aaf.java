package com.moon.client.ui;

import com.moon.client.hud.MoonClass_pm;
import com.moon.client.profiler.MoonClass_pq;
import com.moon.client.profiler.MoonClass_pr;
import com.moon.client.render.MoonClass_ve;
import com.moon.client.via.MoonClass_qf;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.shader.Framebuffer;
import org.lwjgl.opengl.GL11;

public class MoonClass_aaf {
    private static final MoonClass_pm RA = MoonClass_pr.av("ClickGUI layer redraw");
    private static final MoonClass_pm RB = MoonClass_pr.av("ClickGUI layer composite");
    private static final MoonClass_pq RC = MoonClass_pr.aw("ClickGUI layer redraws");
    private static volatile boolean wj;
    private final Framebuffer RD = new Framebuffer(1, 1, true);
    private long vW;
    private boolean wm = true;

    public static boolean ti() {
        return wj;
    }

    public void pt() {
        this.wm = true;
    }

    public void b(Runnable drawTask) {
        if (com.moon.client.render.MoonClass_vi.isZink()) {
            drawTask.run();
            return;
        }

        Minecraft mc = Minecraft.getMinecraft();
        if (OpenGlHelper.useVbo() && !GlStateManager.Si()) {
            if (this.RD.aH(mc.displayWidth, mc.displayHeight)) {
                this.RD.setFramebufferColor(0.0F, 0.0F, 0.0F, 0.0F);
                this.RD.setFramebufferFilter(9728);
                this.wm = true;
            }

            if (this.RD.framebufferWidth == mc.displayWidth && this.RD.framebufferHeight == mc.displayHeight) {
                long nowNanos = System.nanoTime();
                long frameIntervalNanos = MoonClass_qf.tc();
                if (this.wm || nowNanos >= this.vW) {
                    if (nowNanos - this.vW > frameIntervalNanos) {
                        this.vW = nowNanos;
                    }

                    this.vW += frameIntervalNanos;
                    this.wm = false;
                    this.a(mc, drawTask);
                }

                this.oH();
            } else {
                drawTask.run();
            }
        } else {
            drawTask.run();
        }
    }

    private void a(Minecraft mc, Runnable drawTask) {
        try (MoonClass_pr.Inner_a profilerSection = RA.sr()) {
            RC.ss();
            Framebuffer previousFramebuffer = mc.getFramebuffer();
            boolean previousState = GlStateManager.RI();
            mc.c(this.RD);
            this.RD.bindFramebuffer(true);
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
            GlStateManager.bq(true);
            wj = true;

            try {
                GlStateManager.enableBlend();
                GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
                drawTask.run();
            } finally {
                wj = false;
                GlStateManager.bq(previousState);
                mc.c(previousFramebuffer);
                previousFramebuffer.bindFramebuffer(true);
            }
        }
    }

    private void oH() {
        try (MoonClass_pr.Inner_a profilerSection = RB.sr()) {
            GlStateManager.enableRescaleNormal();
            GlStateManager.disableAlpha();
            GlStateManager.disablePolygonOffset();
            GlStateManager.enableLighting();
            GlStateManager.enableBlend();
            GlStateManager.tryBlendFuncSeparate(1, 771, 1, 771);
            MoonClass_ve.a(this.RD.framebufferTexture, 1.0F, 1.0F, 1.0F, 1.0F);
            GlStateManager.bindTexture(0);
            GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
            GlStateManager.enableAlpha();
            GlStateManager.disableRescaleNormal();
        }
    }
}
