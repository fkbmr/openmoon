package com.moon.client.render;

import com.moon.client.hud.MoonClass_pm;
import com.moon.client.profiler.MoonClass_pr;
import com.moon.client.via.MoonClass_qg;
import com.moon.client.via.MoonClass_qj;
import java.util.Arrays;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.shader.Framebuffer;

public final class MoonClass_vc {
    private static final MoonClass_pm JB = MoonClass_pr.av("Kawase blur");
    private static final MoonClass_pm JC = MoonClass_pr.av("Kawase pyramid");
    private static final MoonClass_pm JD = MoonClass_pr.av("Masked blur composite");
    private static final int JE = 4;
    private static final float JF = 0.001F;
    private final int JG;
    private final int JH;
    private Framebuffer[] JI = new Framebuffer[0];
    private Framebuffer JJ;

    public MoonClass_vc(int levelOffset, int textureFormat) {
        this.JG = levelOffset;
        this.JH = textureFormat;
    }

    public void a(int sourceTexture, int width, int height, Framebuffer outputFramebuffer, int iterations, float offset) {
        try (MoonClass_pr.Inner_a section = JB.sr()) {
            for (int prepLevel = 1; prepLevel <= iterations; prepLevel++) {
                this.j(prepLevel, width, height);
            }

            xv();

            for (int downLevel = 0; downLevel < iterations; downLevel++) {
                MoonClass_vd.d(RectangleEnum_sk.KAWASE_DOWN).as(downLevel == 0 ? sourceTexture : this.JI[downLevel].framebufferTexture).b(this.JI[downLevel + 1]).bi(offset).render();
            }

            for (int upLevel = iterations; upLevel > 0; upLevel--) {
                MoonClass_vd.d(RectangleEnum_sk.KAWASE_UP).as(this.JI[upLevel].framebufferTexture).b(upLevel == 1 ? outputFramebuffer : this.JI[upLevel - 1]).bi(offset).render();
            }
        }
    }

    public int a(int sourceTexture, int width, int height, float blurLevel, float offset) {
        try (MoonClass_pr.Inner_a section = JC.sr()) {
            int maxLevel = 0;

            while (Math.min(width, height) >> maxLevel + 1 >= 4) {
                maxLevel++;
            }

            blurLevel = Math.clamp(blurLevel, 0.0F, maxLevel);
            int floorLevel = (int)Math.floor(blurLevel);
            float fraction = blurLevel - floorLevel;
            int targetLevel = fraction > 0.001F ? floorLevel + 1 : floorLevel;
            xv();

            for (int level = 1; level <= targetLevel; level++) {
                MoonClass_vd.d(RectangleEnum_sk.KAWASE_DOWN).as(this.l(level - 1, sourceTexture)).b(this.j(level - this.JG, width, height)).bi(offset).bj(0.0F).render();
            }

            if (targetLevel == floorLevel) {
                return this.l(floorLevel, sourceTexture);
            }

            if (this.JJ == null) {
                this.JJ = new Framebuffer(1, 1, false);
            }

            MoonClass_sd.a(this.JJ, width, height);
            this.JJ.bindFramebuffer(true);
            MoonClass_sd.clear();
            GlStateManager.enableBlend();
            GlStateManager.enableLighting();
            GlStateManager.tryBlendFuncSeparate(1, 1, 1, 1);
            float invFraction = 1.0F - fraction;
            MoonClass_ve.b(this.l(floorLevel, sourceTexture), invFraction, invFraction, invFraction, invFraction);
            MoonClass_ve.b(this.l(targetLevel, sourceTexture), fraction, fraction, fraction, fraction);
            GlStateManager.bindTexture(0);
            return this.JJ.framebufferTexture;
        }
    }

    public void rV() {
        for (Framebuffer framebuffer : this.JI) {
            if (framebuffer != null) {
                framebuffer.deleteFramebuffer();
            }
        }

        this.JI = new Framebuffer[0];
        if (this.JJ != null) {
            this.JJ.deleteFramebuffer();
            this.JJ = null;
        }
    }

    public static void k(int blurTexture, int maskTexture) {
        try (MoonClass_pr.Inner_a section = JD.sr()) {
            MoonClass_qg renderer = MoonClass_vd.e(RectangleEnum_sk.KAWASE_STENCIL);
            renderer.Dq().Dv().oq(0);
            if (renderer.Dr() instanceof MoonClass_tk shaderDrawer) {
                shaderDrawer.getShader().xH();
                shaderDrawer.getHn().at(MoonClass_qj.tQ());
                GlStateManager.setActiveTexture(MoonClass_qj.tT());
                GlStateManager.bindTexture(maskTexture);
                shaderDrawer.getHo().at(MoonClass_qj.qW());
                GlStateManager.setActiveTexture(MoonClass_qj.tS());
                GlStateManager.bindTexture(blurTexture);
                GlStateManager.setActiveTexture(33984);
            }

            renderer.render();
            GlStateManager.setActiveTexture(MoonClass_qj.tT());
            GlStateManager.bindTexture(0);
            GlStateManager.setActiveTexture(MoonClass_qj.tS());
            GlStateManager.bindTexture(0);
            GlStateManager.setActiveTexture(33984);
        }
    }

    private int l(int level, int sourceTexture) {
        return level == 0 ? sourceTexture : this.JI[level - this.JG].framebufferTexture;
    }

    private Framebuffer j(int level, int width, int height) {
        if (level >= this.JI.length) {
            this.JI = Arrays.copyOf(this.JI, level + 1);
        }

        if (this.JI[level] == null) {
            this.JI[level] = new Framebuffer(1, 1, false);
        }

        Framebuffer framebuffer = this.JI[level];
        MoonClass_sd.a(framebuffer, Math.max(2, width >> level + this.JG), Math.max(2, height >> level + this.JG), this.JH);
        return framebuffer;
    }

    public void prewarmLevels(int width, int height, int iterations) {
        int maxLevel = 0;
        while (Math.min(width, height) >> maxLevel + 1 >= 4) {
            maxLevel++;
        }

        int target = Math.min(iterations, maxLevel);
        for (int level = 1; level <= target; level++) {
            this.j(level - this.JG, width, height);
        }

        if (this.JJ == null) {
            this.JJ = new Framebuffer(1, 1, false);
        }

        MoonClass_sd.a(this.JJ, width, height);
    }

    public void prewarmVoidLevels(int width, int height, int iterations) {
        for (int level = 1; level <= iterations; level++) {
            this.j(level, width, height);
        }
    }

    private static void xv() {
        GlStateManager.enableBlend();
        GlStateManager.disableBlend();
        GlStateManager.enableAlpha();
        GlStateManager.disableAlpha();
    }
}
