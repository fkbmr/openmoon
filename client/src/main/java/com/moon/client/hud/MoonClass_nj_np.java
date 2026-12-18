package com.moon.client.hud;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import com.moon.client.account.MoonClass_ah;
import com.moon.client.event.impl.niRenderEvent;
import com.moon.client.profiler.MoonClass_pr;
import com.moon.client.render.MoonClass_sd;
import com.moon.client.render.MoonClass_ve;
import com.moon.client.render.MoonClass_vk;
import com.moon.client.ui.GuiScreen_aac;
import java.util.Locale;
import java.util.function.Consumer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.shader.Framebuffer;
import org.lwjgl.opengl.Display;
import org.lwjgl.opengl.GL11;

public class MoonClass_nj_np extends MoonClass_nj {
    private static Boolean zink;
    private static final MoonClass_pm wr = MoonClass_pr.av("Shadow");
    private static final MoonClass_pm ws = MoonClass_pr.av("Shadow composite");
    private final Framebuffer wt = new Framebuffer(1, 1, true);
    @Accessors(fluent = true)
    @Getter
    private float wu;
    @Accessors(fluent = true)
    @Getter
    private float strength = 1.0F;
    @Accessors(fluent = true)
    @Getter
    @Setter
    private Consumer<Boolean> wv;
    @Accessors(fluent = true)
    @Getter
    private boolean wm;
    @Accessors(fluent = true)
    @Getter
    private long ww;
    private int vz;
    @Accessors(fluent = true)
    @Getter
    private int vA;
    private long vB = System.currentTimeMillis();

    public MoonClass_nj_np(float radius) {
        this.wu = radius;
        if (Boolean.getBoolean("moon.zink.shadow") && vD != null && vD.displayWidth > 1 && vD.displayHeight > 1) {
            MoonClass_sd.a(this.wt, vD.displayWidth, vD.displayHeight);
        }
    }

    public void y(float radius) {
        if (this.wu != radius) {
            this.wu = radius;
            this.pJ();
        }
    }

    public void z(float strength) {
        if (this.strength != strength) {
            this.strength = strength;
            this.pJ();
        }
    }

    @Override
    public void pn() {
        try (MoonClass_pr.Inner_a section = wr.sr()) {
            this.render();
        }
    }

    private static boolean isZink() {
        if (zink == null) {
            try {
                String renderer = GL11.glGetString(GL11.GL_RENDERER);
                zink = renderer != null && renderer.toLowerCase(Locale.ROOT).contains("zink");
            } catch (Throwable throwable) {
                zink = false;
            }
        }

        return zink;
    }

    private void render() {
        if (isZink() && !Boolean.getBoolean("moon.zink.shadow")) {
            return;
        }

        if (Display.isFullscreen()) {
            if (this.wt.framebufferWidth != vD.displayWidth || this.wt.framebufferHeight != vD.displayHeight) {
                MoonClass_sd.a(this.wt, vD.displayWidth, vD.displayHeight);
                this.pJ();
            }

            if (System.currentTimeMillis() - this.vB >= 1000L) {
                this.vA = this.vz;
                this.vz = 0;
                this.vB = System.currentTimeMillis();
            }

            if (this.wm) {
                this.vz++;
                MoonClass_vk.a(this.wt, this.wu, this.strength, this::pK);
                this.wm = false;
            }

            try (MoonClass_pr.Inner_a section = ws.sr()) {
                vD.getFramebuffer().bindFramebuffer(true);
                MoonClass_vk.xO();
                MoonClass_ve.a(this.wt.framebufferTexture, 1.0F, 1.0F, 1.0F, 1.0F);
                GlStateManager.bindTexture(0);
                GlStateManager.enableAlpha();
                GlStateManager.alphaFunc(516, 0.1F);
            }
        }
    }

    public void pJ() {
        this.wm = true;
        this.ww++;
    }

    private void pK() {
        if (this.wv != null) {
            this.wv.accept(true);
        } else {
            niRenderEvent renderEvent = new niRenderEvent(true);
            if (vD.currentScreen instanceof GuiScreen_aac screen) {
                screen.d(renderEvent);
            }

            MoonClass_ah.aJ().aj().publish(renderEvent);
        }
    }
}
