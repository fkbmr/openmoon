package com.moon.client.hud;
import lombok.Getter;

import com.moon.client.account.MoonClass_ah;
import com.moon.client.event.impl.nnEvent;
import com.moon.client.profiler.MoonClass_pq;
import com.moon.client.profiler.MoonClass_pr;
import com.moon.client.render.MoonClass_ve;
import com.moon.client.target.MoonClass_zf;
import com.moon.client.ui.MoonClass_aaf;
import com.moon.client.via.MoonClass_qf;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.shader.Framebuffer;
import org.lwjgl.opengl.Display;

public class MoonClass_nn {
    private static final MoonClass_pm wd = MoonClass_pr.av("HUD layer");
    private static final MoonClass_pm we = MoonClass_pr.av("HUD layer redraw");
    private static final MoonClass_pm wf = MoonClass_pr.av("HUD layer composite");
    private static final MoonClass_pm wg = MoonClass_pr.av("HUD direct draw");
    private static final MoonClass_pq wh = MoonClass_pr.aw("HUD layer redraws");
    private static final Minecraft wi = Minecraft.getMinecraft();
    private static volatile boolean wj;
    private final MoonClass_zf wk;
    private final Framebuffer wl = new Framebuffer(1, 1, true);
    private long vW;
    private boolean wm = true;
    private int vz;
    @Getter
    private int vA;
    private long vB = System.currentTimeMillis();

    public MoonClass_nn(MoonClass_zf settings) {
        this.wk = settings;
    }

    public static int pF() {
        int fps = Minecraft.getDebugFPS();
        return !wj && !MoonClass_aaf.ti() ? fps : Math.min(fps, MoonClass_qf.tb());
    }

    public boolean pG() {
        return this.wk.getHudLayer().value() && OpenGlHelper.useVbo();
    }

    public void pt() {
        this.wm = true;
    }

    public void render() {
        if (com.moon.client.render.MoonClass_vi.isZink()) {
            this.pH();
            return;
        }

        try (MoonClass_pr.Inner_a layerScope = wd.sr()) {
            if (!this.pG()) {
                this.pH();
                return;
            }

            if (!Display.isFullscreen()) {
                return;
            }

            if (this.wl.aH(wi.displayWidth, wi.displayHeight)) {
                this.wl.setFramebufferColor(0.0F, 0.0F, 0.0F, 0.0F);
                this.wl.setFramebufferFilter(9728);
                this.wm = true;
            }

            if (this.wl.framebufferWidth == wi.displayWidth && this.wl.framebufferHeight == wi.displayHeight) {
                if (System.currentTimeMillis() - this.vB >= 1000L) {
                    this.vA = this.vz;
                    this.vz = 0;
                    this.vB = System.currentTimeMillis();
                }

                long now = System.nanoTime();
                long frameInterval = MoonClass_qf.tc();
                if (this.wm || now >= this.vW) {
                    if (now - this.vW > frameInterval) {
                        this.vW = now;
                    }

                    this.vW += frameInterval;
                    this.wm = false;
                    this.vz++;
                    this.pI();
                }

                this.oH();
                return;
            }

            this.pH();
        }
    }

    private void pH() {
        try (MoonClass_pr.Inner_a directDrawScope = wg.sr()) {
            wi.getFramebuffer().bindFramebuffer(true);
            MoonClass_ah.aJ().aj().publish(new nnEvent());
        }
    }

    private void pI() {
        try (MoonClass_pr.Inner_a redrawScope = we.sr()) {
            wh.ss();
            Framebuffer mainFramebuffer = wi.getFramebuffer();
            this.wl.bindFramebuffer(true);
            GlStateManager.depthMask(true);
            this.wl.Zi();
            wj = true;
            wi.c(this.wl);
            GlStateManager.bq(true);

            try {
                GlStateManager.enableBlend();
                GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
                MoonClass_ah.aJ().aj().publish(new nnEvent());
            } finally {
                GlStateManager.bq(false);
                wi.c(mainFramebuffer);
                wj = false;
                mainFramebuffer.bindFramebuffer(true);
            }
        }
    }

    private void oH() {
        try (MoonClass_pr.Inner_a compositeScope = wf.sr()) {
            GlStateManager.enableRescaleNormal();
            GlStateManager.disableAlpha();
            GlStateManager.disablePolygonOffset();
            GlStateManager.enableLighting();
            GlStateManager.enableBlend();
            GlStateManager.tryBlendFuncSeparate(1, 771, 1, 771);
            MoonClass_ve.a(this.wl.framebufferTexture, 1.0F, 1.0F, 1.0F, 1.0F);
            GlStateManager.bindTexture(0);
            GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
            GlStateManager.enableAlpha();
            GlStateManager.disableRescaleNormal();
        }
    }
}
