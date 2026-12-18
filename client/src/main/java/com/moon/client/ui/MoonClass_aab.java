package com.moon.client.ui;

import com.moon.client.render.BlurSupport;

import com.moon.client.render.MoonClass_sd;
import com.moon.client.render.MoonClass_vc;
import com.moon.client.render.MoonClass_ve;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.shader.Framebuffer;
import org.lwjgl.opengl.GL11;

public class MoonClass_aab {
    private static final int Qn = 3;
    private final MoonClass_vc Qo = new MoonClass_vc(0, 0);
    private final Framebuffer Qp = new Framebuffer(1, 1, false);

    public MoonClass_aab() {
        Minecraft mc = Minecraft.getMinecraft();
        if (BlurSupport.enabled() && mc != null && mc.displayWidth > 1 && mc.displayHeight > 1) {
            MoonClass_sd.a(this.Qp, mc.displayWidth, mc.displayHeight);
            this.Qo.prewarmLevels(mc.displayWidth, mc.displayHeight, 8);
        }
    }

    public void j(float alpha, float radius) {
        if (BlurSupport.skipOnZink()) {
            return;
        }

        if (!(alpha <= 0.001F) && OpenGlHelper.useVbo()) {
            Minecraft mc = Minecraft.getMinecraft();
            Framebuffer mainFramebuffer = mc.getFramebuffer();
            MoonClass_sd.a(this.Qp, mc.displayWidth, mc.displayHeight);
            boolean depthEnabled = GL11.glIsEnabled(2929);
            GlStateManager.enableRescaleNormal();
            float scaledRadius = Math.max(0.0F, radius * Math.min(1.0F, alpha));
            this.Qo.a(mainFramebuffer.framebufferTexture, mc.displayWidth, mc.displayHeight, this.Qp, 3, scaledRadius);
            mainFramebuffer.bindFramebuffer(true);
            GlStateManager.enableBlend();
            GlStateManager.enableLighting();
            GlStateManager.disableAlpha();
            GlStateManager.tryBlendFuncSeparate(770, 771, 0, 1);
            MoonClass_ve.a(this.Qp.framebufferTexture, 1.0F, 1.0F, 1.0F, Math.min(1.0F, alpha));
            GlStateManager.bindTexture(0);
            GlStateManager.enableAlpha();
            GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
            if (depthEnabled) {
                GlStateManager.disableRescaleNormal();
            }
        }
    }
}
