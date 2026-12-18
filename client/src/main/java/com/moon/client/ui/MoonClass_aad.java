package com.moon.client.ui;

import com.moon.client.render.MoonClass_sd;
import com.moon.client.render.BlurSupport;

import com.moon.client.render.MoonClass_th;
import com.moon.client.render.RectangleEnum_sk;
import com.moon.client.via.MoonClass_qg;
import com.moon.client.via.MoonClass_qj;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.shader.Framebuffer;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;

public class MoonClass_aad {
    private final Framebuffer Rs = new Framebuffer(1, 1, false);

    public MoonClass_aad() {
        Minecraft mc = Minecraft.getMinecraft();
        if (BlurSupport.enabled() && mc != null && mc.displayWidth > 1 && mc.displayHeight > 1) {
            MoonClass_sd.a(this.Rs, mc.displayWidth, mc.displayHeight);
        }
    }

    public void bx(float intensity) {
        if (BlurSupport.skipOnZink()) {
            return;
        }

        if (!(intensity <= 0.001F) && OpenGlHelper.useVbo()) {
            Minecraft mc = Minecraft.getMinecraft();
            Framebuffer mainFramebuffer = mc.getFramebuffer();
            this.Rs.aH(mc.displayWidth, mc.displayHeight);
            mainFramebuffer.bindFramebuffer(true);
            GlStateManager.bindTexture(this.Rs.framebufferTexture);
            GL11.glCopyTexSubImage2D(3553, 0, 0, 0, 0, 0, mc.displayWidth, mc.displayHeight);
            GlStateManager.bindTexture(0);
            boolean depthEnabled = GL11.glIsEnabled(2929);
            GlStateManager.enableRescaleNormal();
            GlStateManager.disableBlend();
            MoonClass_qg renderer = MoonClass_qg.tf().b(RectangleEnum_sk.GRAYSCALE).tm();
            if (renderer.Dr() instanceof MoonClass_th grayscaleShader) {
                grayscaleShader.getShader().xH();
                grayscaleShader.getHq().at(MoonClass_qj.qV());
                GL13.glActiveTexture(MoonClass_qj.tR());
                GlStateManager.bindTexture(this.Rs.framebufferTexture);
                grayscaleShader.getHt().bk(Math.min(1.0F, intensity));
                GL13.glActiveTexture(33984);
            }

            renderer.render();
            GL13.glActiveTexture(MoonClass_qj.tR());
            GlStateManager.bindTexture(0);
            GL13.glActiveTexture(33984);
            GlStateManager.enableBlend();
            if (depthEnabled) {
                GlStateManager.disableRescaleNormal();
            }
        }
    }
}
