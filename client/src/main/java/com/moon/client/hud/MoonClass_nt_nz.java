package com.moon.client.hud;

import com.moon.client.module.impl.visual.ESPModule;
import com.moon.client.render.MoonFramebuffer;
import com.moon.client.util.MoonClass_acv;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import org.lwjgl.opengl.Display;

public class MoonClass_nt_nz extends MoonClass_nt {
    private final MoonClass_nt_nw xR;
    private final MoonClass_oa xS;
    private final MoonClass_ny xT;
    private final MoonClass_nx xU;

    public MoonClass_nt_nz(ESPModule espModule, MoonClass_nt_nw maskPass) {
        super(espModule);
        this.xR = maskPass;
        this.xS = new MoonClass_oa(espModule);
        this.xT = new MoonClass_ny(espModule);
        this.xU = new MoonClass_nx(espModule);
    }

    @Override
    public void render() {
        boolean bloom = this.qu();
        MoonFramebuffer framebuffer = bloom ? this.xU.getXC() : this.xT.getXK();
        ScaledResolution scaledResolution = MoonClass_acv.getAaf();
        double width = scaledResolution.getScaledWidth_double();
        double height = scaledResolution.getScaledHeight_double();
        double x = 0.0;
        double y = 0.0;
        double minU = 0.0;
        double maxU = 1.0;
        double maxV = 1.0;
        double minV = 0.0;
        GlStateManager.resetColor();
        GlStateManager.clearColor(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.enableBlend();
        GlStateManager.enableAlpha();
        GlStateManager.enableLighting();
        GlStateManager.alphaFunc(516, 0.0F);
        if (bloom) {
            GlStateManager.disableAlpha();
            GlStateManager.tryBlendFuncSeparate(1, 771, 1, 771);
        } else {
            GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
        }

        Tessellator tessellator = Tessellator.getInstance();
        WorldRenderer worldRenderer = tessellator.getWorldRenderer();
        worldRenderer.begin(7, DefaultVertexFormats.aqF);
        worldRenderer.pos(x, y + height, 0.0).tex(minU, minV).endVertex();
        worldRenderer.pos(x + width, y + height, 0.0).tex(maxU, minV).endVertex();
        worldRenderer.pos(x + width, y, 0.0).tex(maxU, maxV).endVertex();
        worldRenderer.pos(x, y, 0.0).tex(minU, maxV).endVertex();
        framebuffer.uD();
        tessellator.draw();
        GlStateManager.bindTexture(0);
        if (bloom) {
            GlStateManager.enableAlpha();
            GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
        }

        GlStateManager.alphaFunc(516, 0.1F);
    }

    @Override
    public void oC() {
        this.xS.a(this.xR.getXr(), this.xR.getXs());
        if (this.qu()) {
            this.xU.a(this.xR.getXr(), this.xS.getXX());
        } else {
            this.xT.b(this.xR.getXr(), this.xS.getXX());
        }
    }

    private boolean qu() {
        return this.getXa().getRt().value() == ESPModule.KawaseType.BLOOM;
    }

    @Override
    public void pV() {
    }

    @Override
    public boolean pW() {
        return true;
    }

    public int oD() {
        return Math.max(Minecraft.getDebugFPS() / 5, com.moon.client.render.DisplayCompat.getEffectiveMode().getFrequency());
    }
}
