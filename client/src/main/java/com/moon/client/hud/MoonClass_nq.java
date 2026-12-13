package com.moon.client.hud;

import com.moon.client.account.MoonClass_ah;
import com.moon.client.profiler.MoonClass_pq;
import com.moon.client.profiler.MoonClass_pr;
import com.moon.client.render.MoonClass_sd;
import com.moon.client.render.MoonClass_ve;
import com.moon.client.render.MoonClass_vk;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.shader.Framebuffer;
import net.optifine.render.GlBlendState;

public final class MoonClass_nq {
    public static final long wx = 320L;
    private static final Minecraft wy = Minecraft.getMinecraft();
    private static final float wz = 0.15F;
    private static final float wA = 0.001F;
    private static final float wB = 0.999F;
    private static final int wC = 8;
    private static final int wD = 128;
    private static final int wE = 32;
    private static final float wF = 2.5F;
    private static final GlBlendState wG = new GlBlendState(true, 770, 771, 1, 771);
    private static final MoonClass_pm wH = MoonClass_pr.av("Blur transition");
    private static final MoonClass_pm wI = MoonClass_pr.av("Transition capture");
    private static final MoonClass_pm wJ = MoonClass_pr.av("Transition composite");
    private static final MoonClass_pq wK = MoonClass_pr.aw("Transition captures");
    private static final MoonClass_pq wL = MoonClass_pr.aw("Transition cache hits");
    private static boolean wM;

    public static float A(float progress) {
        float clamped = Math.clamp(progress, 0.0F, 1.0F);
        float inverse = 1.0F - clamped;
        return 1.0F - inverse * inverse * inverse;
    }

    public static boolean pO() {
        return OpenGlHelper.useVbo() && !GlStateManager.Si();
    }

    public static boolean B(float progress) {
        return progress < 0.999F && pO();
    }

    public static void a(MoonClass_nq.Inner_a state, float x, float y, float width, float height, Consumer<Boolean> backdropRenderer, Runnable contentRenderer) {
        if (com.moon.client.render.MoonClass_vi.isZink()) {
            contentRenderer.run();
            return;
        }

        a(state.wN, -1L, state.pP(), x, y, width, height, backdropRenderer, contentRenderer);
    }

    public static void a(MoonClass_ns cache, long cacheKey, float progress, float x, float y, float width, float height, Consumer<Boolean> backdropRenderer, Runnable contentRenderer) {
        if (com.moon.client.render.MoonClass_vi.isZink()) {
            contentRenderer.run();
            return;
        }

        try (MoonClass_pr.Inner_a transitionScope = wH.sr()) {
            if (wM) {
                contentRenderer.run();
                return;
            }

            if (progress <= 0.001F) {
                cache.pU();
                return;
            }

            if (!(progress >= 0.999F) && pO()) {
                ScaledResolution scaledResolution = new ScaledResolution(wy);
                int scaleFactor = scaledResolution.getScaleFactor();
                MoonClass_nl hudEffects = MoonClass_ah.aJ().bg();
                boolean shadowEnabled = hudEffects != null && hudEffects.ps() && backdropRenderer != null;
                float shadowRadius = shadowEnabled ? hudEffects.getVQ().getShadowRadius().value() : 0.0F;
                int padding = 128 + (shadowEnabled ? (int)Math.ceil(MoonClass_vk.bm(shadowRadius) * scaleFactor) : 0);
                int centerPixelX = Math.round((x + width / 2.0F) * scaleFactor);
                int centerPixelY = Math.round((y + height / 2.0F) * scaleFactor);
                int regionWidth = D(Math.round(width * scaleFactor) + padding * 2);
                int regionHeight = D(Math.round(height * scaleFactor) + padding * 2);
                int minPixelX = Math.max(0, centerPixelX - regionWidth / 2);
                int minPixelY = Math.max(0, centerPixelY - regionHeight / 2);
                int maxPixelX = Math.min(wy.displayWidth, centerPixelX + regionWidth / 2);
                int maxPixelY = Math.min(wy.displayHeight, centerPixelY + regionHeight / 2);
                regionWidth = maxPixelX - minPixelX;
                regionHeight = maxPixelY - minPixelY;
                if (regionWidth > 1 && regionHeight > 1) {
                    LeftRecord_nr bounds = new LeftRecord_nr(
                        (float)minPixelX / scaleFactor, (float)minPixelY / scaleFactor, (float)maxPixelX / scaleFactor, (float)maxPixelY / scaleFactor, regionWidth, regionHeight, minPixelX, wy.displayHeight - maxPixelY
                    );
                    Framebuffer mainFramebuffer = wy.getFramebuffer();
                    if (cache.a(cacheKey, bounds)) {
                        wL.ss();
                        a(mainFramebuffer, cache.wV, cache.wW, cache.progress, cache.wX, cache.wY);
                        return;
                    }

                    cache.pS();
                    MoonClass_sd.a(cache.wR, regionWidth, regionHeight);
                    cache.wR.a(bounds.offsetX(), bounds.offsetY(), wy.displayWidth, wy.displayHeight);
                    wK.ss();
                    wM = true;
                    wy.c(cache.wR);

                    try (MoonClass_pr.Inner_a captureScope = wI.sr()) {
                        cache.wR.bindFramebuffer(true);
                        GlStateManager.depthMask(true);
                        GlStateManager.clearDepth(1.0);
                        GlStateManager.matrixMode(256);
                        MoonClass_sd.clear();
                        if (backdropRenderer != null && hudEffects != null) {
                            MoonClass_ns.RegionWidthData_a shadowRegion = shadowEnabled
                                ? new MoonClass_ns.RegionWidthData_a(
                                    regionWidth, regionHeight, x * scaleFactor - minPixelX, y * scaleFactor - minPixelY, width, height, shadowRadius, hudEffects.getVS().strength()
                                )
                                : null;
                            a(hudEffects, cache, bounds, shadowRegion, backdropRenderer);
                        }

                        cache.wR.bindFramebuffer(true);
                        GlStateManager.lockBlend(wG);

                        try {
                            contentRenderer.run();
                        } finally {
                            GlStateManager.unlockBlend();
                        }
                    } finally {
                        wy.c(mainFramebuffer);
                        wM = false;
                    }

                    float remaining = 1.0F - progress;
                    cache.wV = cache.vs.a(cache.wR.framebufferTexture, bounds.width(), bounds.height(), 8.0F * (float)Math.sqrt(remaining), 2.5F);
                    cache.wU = cacheKey;
                    cache.wW = bounds;
                    cache.progress = progress;
                    cache.wX = x + width / 2.0F;
                    cache.wY = y + height / 2.0F;
                    a(mainFramebuffer, cache.wV, bounds, progress, cache.wX, cache.wY);
                    return;
                }

                return;
            }

            cache.pU();
            contentRenderer.run();
        }
    }

    private static void a(MoonClass_nl hudEffects, MoonClass_ns cache, LeftRecord_nr bounds, MoonClass_ns.RegionWidthData_a shadowRegion, Consumer<Boolean> backdropRenderer) {
        GlStateManager.enableRescaleNormal();
        GlStateManager.disableAlpha();
        if (hudEffects.pr()) {
            GlStateManager.enableBlend();
            GlStateManager.tryBlendFuncSeparate(770, 771, 1, 771);
            backdropRenderer.accept(false);
            cache.wR.bindFramebuffer(true);
            GlStateManager.enableBlend();
            GlStateManager.enableLighting();
            GlStateManager.tryBlendFuncSeparate(772, 0, 0, 1);
            ScaledResolution scaledResolution = new ScaledResolution(wy);
            float screenWidth = (float)scaledResolution.getScaledWidth_double();
            float screenHeight = (float)scaledResolution.getScaledHeight_double();
            MoonClass_ve.a(
                hudEffects.getVR().vx().framebufferTexture,
                bounds.left(),
                bounds.top(),
                bounds.right(),
                bounds.bottom(),
                bounds.left() / screenWidth,
                1.0F - bounds.bottom() / screenHeight,
                bounds.right() / screenWidth,
                1.0F - bounds.top() / screenHeight,
                1.0F,
                1.0F,
                1.0F,
                1.0F
            );
        }

        if (shadowRegion != null) {
            if (!shadowRegion.equals(cache.wT)) {
                MoonClass_sd.a(cache.wS, bounds.width(), bounds.height());
                cache.wS.a(bounds.offsetX(), bounds.offsetY(), wy.displayWidth, wy.displayHeight);
                MoonClass_vk.a(cache.wS, shadowRegion.radius(), shadowRegion.strength(), () -> backdropRenderer.accept(true));
                cache.wT = shadowRegion;
            }

            cache.wR.bindFramebuffer(true);
            MoonClass_vk.xO();
            MoonClass_ve.a(cache.wS.framebufferTexture, bounds.left(), bounds.top(), bounds.right(), bounds.bottom(), 1.0F, 1.0F, 1.0F, 1.0F);
        }

        GlStateManager.bindTexture(0);
        GlStateManager.enableAlpha();
        GlStateManager.disableRescaleNormal();
        GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
    }

    private static void a(Framebuffer targetFramebuffer, int textureId, LeftRecord_nr bounds, float progress, float centerX, float centerY) {
        try (MoonClass_pr.Inner_a compositeScope = wJ.sr()) {
            float remaining = 1.0F - progress;
            float alpha = Math.min(1.0F, progress * 1.5F);
            float scale = 1.0F + 0.15F * remaining;
            targetFramebuffer.bindFramebuffer(true);
            GlStateManager.enableBlend();
            GlStateManager.enableLighting();
            GlStateManager.disableAlpha();
            GlStateManager.enableRescaleNormal();
            GlStateManager.tryBlendFuncSeparate(1, 771, 1, 771);
            MoonClass_ve.a(
                textureId,
                centerX + (bounds.left() - centerX) * scale,
                centerY + (bounds.top() - centerY) * scale,
                centerX + (bounds.right() - centerX) * scale,
                centerY + (bounds.bottom() - centerY) * scale,
                alpha,
                alpha,
                alpha,
                alpha
            );
            GlStateManager.bindTexture(0);
            GlStateManager.disableRescaleNormal();
            GlStateManager.enableAlpha();
            GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
        }
    }

    private static int D(int size) {
        return (size + 32 - 1) / 32 * 32;
    }

    public static final class Inner_a {
        private final MoonClass_ns wN = new MoonClass_ns();
        private float wO;
        private long wP = -1L;
        private boolean oC;
        private boolean wQ;

        public float A(boolean visible) {
            long now = System.currentTimeMillis();
            if (this.wP < 0L) {
                this.wP = now;
            }

            float delta = (float)(now - this.wP) / 320.0F;
            this.wP = now;
            this.wO = visible ? Math.min(1.0F, this.wO + delta) : Math.max(0.0F, this.wO - delta);
            boolean transitioning = MoonClass_nq.B(this.pP());
            this.wQ = transitioning != this.oC;
            this.oC = transitioning;
            return this.pP();
        }

        public float pP() {
            return MoonClass_nq.A(this.wO);
        }

        public boolean pQ() {
            return this.oC;
        }

        public boolean pR() {
            return this.wQ;
        }
    }
}
