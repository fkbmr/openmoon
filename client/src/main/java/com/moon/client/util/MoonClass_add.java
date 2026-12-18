package com.moon.client.util;

import com.moon.client.account.MoonClass_ah;
import com.moon.client.event.impl.MinecraftRunGameLoopEvent2;
import com.moon.client.event.impl.MinecraftRunTickEvent4;
import com.moon.client.event.impl.puEvent;
import com.moon.client.module.impl.visual.CameraModule;
import com.moon.events.subscription.Subscribe;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.AxisAlignedBB;
import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GLContext;

public class MoonClass_add {
    private static final Minecraft aaw = Minecraft.getMinecraft();
    private static final RenderManager renderManager = aaw.getRenderManager();
    private static final ConcurrentHashMap<UUID, MoonClass_ade> aax = new ConcurrentHashMap<>();
    private static final boolean aay = com.moon.client.render.DisplayCompat.getCapabilities().OpenGL33;
    public static boolean aaz = false;
    private int aaA;
    private static CameraModule camera;

    public MoonClass_add() {
        camera = MoonClass_ah.aJ().ak().f(CameraModule.class);
    }

    public static void b(AxisAlignedBB boundingBox) {
        GlStateManager.disableAlpha();
        GlStateManager.enableDepth();
        GlStateManager.depthMask(false);
        GlStateManager.colorMask(false, false, false, false);
        Tessellator tessellator = Tessellator.getInstance();
        WorldRenderer worldRenderer = tessellator.getWorldRenderer();
        worldRenderer.begin(8, DefaultVertexFormats.aqD);
        worldRenderer.pos(boundingBox.maxX, boundingBox.maxY, boundingBox.maxZ).endVertex();
        worldRenderer.pos(boundingBox.maxX, boundingBox.maxY, boundingBox.minZ).endVertex();
        worldRenderer.pos(boundingBox.minX, boundingBox.maxY, boundingBox.maxZ).endVertex();
        worldRenderer.pos(boundingBox.minX, boundingBox.maxY, boundingBox.minZ).endVertex();
        worldRenderer.pos(boundingBox.minX, boundingBox.minY, boundingBox.maxZ).endVertex();
        worldRenderer.pos(boundingBox.minX, boundingBox.minY, boundingBox.minZ).endVertex();
        worldRenderer.pos(boundingBox.minX, boundingBox.maxY, boundingBox.minZ).endVertex();
        worldRenderer.pos(boundingBox.minX, boundingBox.minY, boundingBox.minZ).endVertex();
        worldRenderer.pos(boundingBox.maxX, boundingBox.maxY, boundingBox.minZ).endVertex();
        worldRenderer.pos(boundingBox.maxX, boundingBox.minY, boundingBox.minZ).endVertex();
        worldRenderer.pos(boundingBox.maxX, boundingBox.maxY, boundingBox.maxZ).endVertex();
        worldRenderer.pos(boundingBox.maxX, boundingBox.minY, boundingBox.maxZ).endVertex();
        worldRenderer.pos(boundingBox.minX, boundingBox.maxY, boundingBox.maxZ).endVertex();
        worldRenderer.pos(boundingBox.minX, boundingBox.minY, boundingBox.maxZ).endVertex();
        worldRenderer.pos(boundingBox.minX, boundingBox.minY, boundingBox.maxZ).endVertex();
        worldRenderer.pos(boundingBox.maxX, boundingBox.minY, boundingBox.maxZ).endVertex();
        worldRenderer.pos(boundingBox.minX, boundingBox.minY, boundingBox.minZ).endVertex();
        worldRenderer.pos(boundingBox.maxX, boundingBox.minY, boundingBox.minZ).endVertex();
        tessellator.draw();
        GlStateManager.depthMask(true);
        GlStateManager.colorMask(true, true, true, true);
        GlStateManager.enableAlpha();
    }

    public static boolean r(Entity entity) {
        return aaz && camera.pN.value() && entity.worldObj == aaw.thePlayer.worldObj && s(entity);
    }

    private static boolean s(Entity entity) {
        MoonClass_ade queryState = aax.computeIfAbsent(entity.getUniqueID(), MoonClass_ade::new);
        if (queryState.aaD()) {
            queryState.aaC(GL15.glGenQueries());
            queryState.aaD(false);
            int queryTarget = aay ? 35887 : 35092;
            GL15.glBeginQuery(queryTarget, queryState.aaC());
            b(entity.getCollisionBoundingBox().expand(0.2, 0.2, 0.2).offset(-renderManager.renderPosX(), -renderManager.renderPosY(), -renderManager.renderPosZ()));
            GL15.glEndQuery(queryTarget);
        }

        return queryState.occluded();
    }

    @Subscribe
    public void b(puEvent event) {
        if (camera.pN.value() && aaz) {
            EntityLivingBase entity = (EntityLivingBase)event.dR();
            if (s(entity)) {
                event.cP(true);
            }
        }
    }

    private void EJ() {
        long refreshDelayMs = 50L;
        long nowMs = TimeUnit.NANOSECONDS.toMillis(System.nanoTime());

        for (MoonClass_ade queryState : aax.values()) {
            if (queryState.aaC() != 0) {
                long available = GL15.glGetQueryObjecti(queryState.aaC(), 34919);
                if (available != 0L) {
                    queryState.occluded(GL15.glGetQueryObjecti(queryState.aaC(), 34918) == 0);
                    GL15.glDeleteQueries(queryState.aaC());
                    queryState.aaC(0);
                }
            }

            if (queryState.aaC() == 0 && nowMs - queryState.aaE() > refreshDelayMs) {
                queryState.aaE(nowMs);
                queryState.aaD(true);
            }
        }
    }

    @Subscribe
    public void a(MinecraftRunGameLoopEvent2 event) {
        if (event.getDW() == MinecraftRunGameLoopEvent2.PreType.POST && camera.pN.value()) {
            Minecraft.getMinecraft().addScheduledTask(this::EJ);
        }
    }

    @Subscribe
    public void b(MinecraftRunTickEvent4 event) {
        if (event.dn() == MinecraftRunTickEvent4.PreType.POST && camera.pN.value() && this.aaA++ >= 120) {
            this.aaA = 0;
            WorldClient world = aaw.theWorld;
            if (world != null) {
                ArrayList toRemove = new ArrayList();
                HashSet loadedIds = new HashSet();

                for (Entity entity : world.loadedEntityList) {
                    loadedIds.add(entity.getUniqueID());
                }

                for (MoonClass_ade queryState : aax.values()) {
                    if (!loadedIds.contains(queryState.aaB())) {
                        toRemove.add(queryState.aaB());
                        if (queryState.aaC() != 0) {
                            GL15.glDeleteQueries(queryState.aaC());
                        }
                    }
                }

                for (UUID uuid : (Iterable<UUID>)(Object)toRemove) {
                    aax.remove(uuid);
                }
            }
        }
    }
}
