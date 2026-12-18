package com.moon.client.hud;

import com.moon.client.render.BlurSupport;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import com.moon.client.account.MoonClass_ah;
import com.moon.client.event.impl.niRenderEvent;
import com.moon.client.event.impl.niRenderEvent2;
import com.moon.client.module.impl.visual.ESPModule;
import com.moon.client.profiler.MoonClass_pq;
import com.moon.client.profiler.MoonClass_pr;
import com.moon.client.render.MoonClass_tj;
import com.moon.client.render.MoonClass_vc;
import com.moon.client.render.MoonClass_sd;
import com.moon.client.render.MoonClass_ve;
import com.moon.client.render.MoonFramebuffer;
import com.moon.client.render.RectangleEnum_sk;
import com.moon.client.ui.GuiScreen_aac;
import com.moon.client.via.MoonClass_qg;
import com.moon.client.via.MoonClass_qj;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.shader.Framebuffer;
import org.lwjgl.opengl.Display;

public class MoonClass_ni extends MoonClass_nj {
    private static final MoonClass_pm vk = MoonClass_pr.av("Blur");
    private static final MoonClass_pm vl = MoonClass_pr.av("Blur depth copy");
    private static final MoonClass_pm vm = MoonClass_pr.av("Blur mask");
    private static final MoonClass_pm vn = MoonClass_pr.av("Fog blur");
    private static final MoonClass_pm vo = MoonClass_pr.av("ESP");
    private static final MoonClass_pm vp = MoonClass_pr.av("Blur composite");
    private static final MoonClass_pq vq = MoonClass_pr.aw("Blur redraws");
    private final Framebuffer vr = new Framebuffer(1, 1, false);
    private final MoonClass_vc vs = new MoonClass_vc(1, 33648);
    @Accessors(fluent = true)
    @Setter
    private int vt;
    @Accessors(fluent = true)
    @Setter
    private int vu;
    private final MoonClass_nm vv = new MoonClass_nm();
    private final Thread vw;
    @Accessors(fluent = true)
    @Setter
    private boolean ua;
    @Accessors(fluent = true)
    @Getter
    private final Framebuffer vx = new Framebuffer(1, 1, false);
    private final MoonFramebuffer vy = new MoonFramebuffer(1, 1, false);
    private int vz;
    @Accessors(fluent = true)
    @Getter
    private int vA;
    private long vB = System.currentTimeMillis();
    private ESPModule vC;
    private MoonClass_nl bg;

    public MoonClass_ni(int iterations, int offset) {
        this.vt = iterations;
        this.vu = offset;
        if (BlurSupport.enabled() && vD != null && vD.displayWidth > 1 && vD.displayHeight > 1) {
            MoonClass_sd.a(this.vr, vD.displayWidth, vD.displayHeight);
            MoonClass_sd.a(this.vx, vD.displayWidth, vD.displayHeight);
            this.vy.j(vD.displayWidth, vD.displayHeight);
            this.vs.prewarmVoidLevels(vD.displayWidth, vD.displayHeight, 8);
        }
        this.vw = new Thread(() -> {
            while (true) {
                this.ua = true;
                this.vv.C(this.pp());
            }
        }, "Moon Effect Ticking");
        this.vw.start();
    }

    @Override
    public void pl() {
        if (BlurSupport.skipOnZink()) {
            return;
        }

        try (MoonClass_pr.Inner_a section = vl.sr()) {
            this.pm();
        }

        super.pl();
    }

    private void pm() {
        if (this.vy.j(vD.displayWidth, vD.displayHeight)) {
            this.vy.uD();
            GlStateManager.glTexParameteri(3553, 10240, 9728);
            GlStateManager.glTexParameteri(3553, 10241, 9728);
        }

        GlStateManager.enableBlend();
        GlStateManager.enableAlpha();
        GlStateManager.enableLighting();
        this.vy.S(true);
        this.vy.clear();
        MoonClass_ve.a(vD.getFramebuffer().depthBuffer, 1.0F, 1.0F, 1.0F, 1.0F);
    }

    @Override
    public void pn() {
        if (BlurSupport.skipOnZink()) {
            return;
        }

        try (MoonClass_pr.Inner_a section = vk.sr()) {
            this.render();
        }
    }

    private void render() {
        if (this.vC == null) {
            this.vC = MoonClass_ah.aJ().ak().f(ESPModule.class);
        }

        if (Display.isFullscreen()) {
            if (this.vx.aH(vD.displayWidth, vD.displayHeight)) {
                this.vx.setFramebufferColor(0.0F, 0.0F, 0.0F, 0.0F);
            }

            if (System.currentTimeMillis() - this.vB >= 1000L) {
                this.vA = this.vz;
                this.vz = 0;
                this.vB = System.currentTimeMillis();
            }

            if (this.ua) {
                this.vz++;
                vq.ss();
                this.vx.framebufferClear();
                if (this.vr.aH(vD.displayWidth, vD.displayHeight)) {
                    this.vr.setFramebufferColor(0.0F, 0.0F, 0.0F, 0.0F);
                }

                try (MoonClass_pr.Inner_a maskSection = vm.sr()) {
                    this.vr.bindFramebuffer(false);
                    this.vr.Zi();
                    niRenderEvent renderEvent = new niRenderEvent(false);
                    MoonClass_ah.aJ().aj().publish(renderEvent);
                    if (vD.currentScreen instanceof GuiScreen_aac screen) {
                        screen.d(renderEvent);
                    }
                }

                this.vs.a(vD.getFramebuffer().framebufferTexture, vD.displayWidth, vD.displayHeight, this.vx, this.vt, this.vu);
                this.ua = false;
            }

            GlStateManager.enableBlend();
            GlStateManager.enableAlpha();
            GlStateManager.enableLighting();
            GlStateManager.alphaFunc(516, 0.0F);
            GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
            if (this.bg == null) {
                this.bg = MoonClass_ah.aJ().bg();
            }

            vD.getFramebuffer().bindFramebuffer(true);
            if (this.bg.getVQ().getFogBlur().value()) {
                this.po();
            }

            try (MoonClass_pr.Inner_a espSection = vo.sr()) {
                MoonClass_ah.aJ().aj().publish(new niRenderEvent2());
            }

            try (MoonClass_pr.Inner_a compositeSection = vp.sr()) {
                GlStateManager.enableBlend();
                MoonClass_vc.k(this.vx.framebufferTexture, this.vr.framebufferTexture);
            }
        }
    }

    private void po() {
        try (MoonClass_pr.Inner_a fogSection = vn.sr()) {
            MoonClass_qg renderer = MoonClass_qg.tf().b(RectangleEnum_sk.KAWASE_FOG).tm();
            if (renderer.Dr() instanceof MoonClass_tj shaderDrawer) {
                shaderDrawer.getShader().xH();
                shaderDrawer.getHl().bk(this.bg.getVQ().getFogBlurDistance().value());
                shaderDrawer.getHj().at(MoonClass_qj.tQ());
                GlStateManager.setActiveTexture(MoonClass_qj.tT());
                GlStateManager.bindTexture(this.vy.Eb);
                shaderDrawer.getHk().at(MoonClass_qj.qW());
                GlStateManager.setActiveTexture(MoonClass_qj.tS());
                GlStateManager.bindTexture(this.vx.framebufferTexture);
            }

            GlStateManager.setActiveTexture(33984);
            renderer.render();
        }
    }

    private int pp() {
        return this.vt >= 3 && this.vu > 3 ? 45 : 60;
    }
}
