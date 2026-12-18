package com.moon.client.module.impl.visual;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import com.moon.client.account.MoonClass_ah;
import com.moon.client.event.impl.GuiIngameRenderGameOverlayEvent4;
import com.moon.client.hud.MoonClass_nm;
import com.moon.client.module.CombatEnum_gk;
import com.moon.client.module.Module;
import com.moon.client.render.MoonClass_sjImpl_sp;
import com.moon.client.render.MoonClass_sjImpl_sx;
import com.moon.client.render.MoonClass_un;
import com.moon.client.render.RectangleEnum_sk;
import com.moon.client.render.RobotoMediumEnum_uq;
import com.moon.client.setting.MoonClass_yk_yp;
import com.moon.client.setting.MoonClass_yk_yr;
import com.moon.client.setting.MoonClass_yk_yt;
import com.moon.client.setting.MoonClass_yk_yu;
import com.moon.client.setting.MoonClass_yk_yz;
import com.moon.client.setting.MoonClass_ym;
import com.moon.client.util.Color_acm;
import com.moon.client.util.MoonClass_acj;
import com.moon.client.util.MoonClass_acu;
import com.moon.client.util.MoonClass_acv;
import com.moon.client.via.MoonClass_qg;
import com.moon.events.subscription.Subscribe;
import java.awt.Color;
import java.time.Duration;
import lombok.Generated;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.passive.EntitySquid;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.MathHelper;
import org.lwjgl.opengl.Display;
import org.lwjgl.opengl.GL11;
import org.lwjgl.util.vector.Vector2f;
import org.lwjgl.util.vector.Vector3f;

public class PointersModule extends Module {
    private final MoonClass_yk_yz<PointersModule.PlayerType> tM = MoonClass_yk_yz.c("targets", PointersModule.PlayerType.class)
        .a("Targets", PointersModule.PlayerType.PLAYER)
        .zi();
    private final MoonClass_yk_yt tN = MoonClass_yk_yt.br("size").a("Size", 10.0F, 5.0F, 25.0F, 0.1F).yS();
    private final MoonClass_yk_yt tO = MoonClass_yk_yt.br("radius").a("Radius", 45.0F, 10.0F, 200.0F, 1.0F).yS();
    private final MoonClass_yk_yp tP = MoonClass_yk_yp.bj("stretch").b("Stretch", false).yK();
    private final MoonClass_yk_yp tQ = MoonClass_yk_yp.bj("distance-colored").b("Distance colored", true).yK();
    private final MoonClass_yk_yr tR = MoonClass_yk_yr.bo("color").c("Color", -1).g(() -> !this.tQ.value()).yM();
    private final MoonClass_yk_yt tS = MoonClass_yk_yt.br("opacity").a("Opacity", 0.5F, 0.0F, 1.0F, 0.05F).yS();
    private final MoonClass_yk_yu tT = MoonClass_yk_yu.yT().a("Arrow Settings", this.tN, this.tO, this.tP, this.tQ, this.tR, this.tS).yU();
    private final MoonClass_yk_yp tU = MoonClass_yk_yp.bj("box").b("Box", false).yK();
    private final MoonClass_yk_yp tV = MoonClass_yk_yp.bj("name").b("Name", true).yK();
    private final MoonClass_yk_yp tW = MoonClass_yk_yp.bj("distance").b("Distance", true).yK();
    private final MoonClass_yk_yp tX = MoonClass_yk_yp.bj("health").b("Health", true).yK();
    private final MoonClass_yk_yu tY = MoonClass_yk_yu.yT().a("Info Settings", this.tU, this.tV, this.tX, this.tW).yU();
    private final MoonClass_nm tZ = new MoonClass_nm();
    private boolean ua = true;
    private MoonClass_qg ub;
    private MoonClass_qg uc;
    private MoonClass_qg qA;
    private final Cache<EntityLivingBase, Double> ud = CacheBuilder.newBuilder().expireAfterWrite(Duration.ofMinutes(2L)).build();

    public PointersModule(String name, String displayName, String description, CombatEnum_gk category) {
        super(name, displayName, description, category);
        new Thread(() -> {
            while (true) {
                this.ua = true;
                this.tZ.C(this.oF());
            }
        }, "Moon Offscreen Ticking").start();
    }

    @Subscribe
    public void c(GuiIngameRenderGameOverlayEvent4 event) {
        if (event.getDH() == GuiIngameRenderGameOverlayEvent4.PreType.PRE) {
            MoonClass_un font = MoonClass_ah.aJ().aP().a(RobotoMediumEnum_uq.VERDANA);
            GlStateManager.enableBlend();
            if (this.ua || eb.gameSettings.limitFramerate != 260.0F || eb.gameSettings.enableVsync || Minecraft.getDebugFPS() < this.oF()) {
                if (this.ub != null) {
                    this.ub.Dq().rV();
                }

                if (this.uc != null) {
                    this.uc.Dq().rV();
                }

                if (this.qA != null) {
                    this.qA.Dq().rV();
                }

                float size = this.tN.value();
                this.uc = MoonClass_qg.tf().b(RectangleEnum_sk.TRIANGLE).tj().tl().tm();
                this.ub = MoonClass_qg.tf().b(RectangleEnum_sk.RECTANGLE).tj().tl().tm();
                this.qA = MoonClass_qg.tf().b(RectangleEnum_sk.MSDF).tj().b(font).tl().tm();

                for (Entity entity : eb.theWorld.loadedEntityList) {
                    if (entity instanceof EntityLivingBase livingEntity && this.j(entity) && !MoonClass_acj.q(entity)) {
                        int arrowColor = new Color_acm(this.tQ.value() ? this.f(livingEntity) : this.tR.value()).cs(this.tS.value()).getRGB();
                        double entityX = MoonClass_acu.c(livingEntity.posX, livingEntity.lastTickPosX, eb.timer.renderPartialTicks);
                        double entityY = MoonClass_acu.c(livingEntity.posY, livingEntity.lastTickPosY, eb.timer.renderPartialTicks);
                        double entityZ = MoonClass_acu.c(livingEntity.posZ, livingEntity.lastTickPosZ, eb.timer.renderPartialTicks);
                        double playerX = MoonClass_acu.c(eb.thePlayer.posX, eb.thePlayer.lastTickPosX, eb.timer.renderPartialTicks);
                        double playerY = MoonClass_acu.c(eb.thePlayer.posY, eb.thePlayer.lastTickPosY, eb.timer.renderPartialTicks);
                        double playerZ = MoonClass_acu.c(eb.thePlayer.posZ, eb.thePlayer.lastTickPosZ, eb.timer.renderPartialTicks);
                        Vector3f direction = new Vector3f((float)(entityZ - playerZ), (float)(entityX - playerX), (float)(entityY - playerY));
                        direction = this.c(direction);
                        Vector3f screenPos = this.a(direction);
                        Vector2f center = new Vector2f(screenPos.x, screenPos.y);
                        Vector2f rightCorner = new Vector2f(screenPos.x + size / 2.0F, screenPos.y + size / 2.0F);
                        Vector2f leftCorner = new Vector2f(screenPos.x - size / 2.0F, screenPos.y + size / 2.0F);
                        Vector2f tipPoint = new Vector2f(screenPos.x, screenPos.y - size / 2.0F);
                        Vector2f edgeDelta = new Vector2f(tipPoint.x - leftCorner.x, tipPoint.y - leftCorner.y);
                        float sideLength = (float)Math.sqrt(edgeDelta.x * edgeDelta.x + edgeDelta.y * edgeDelta.y);
                        double baseAngle = Math.asin(size / sideLength);
                        float circumradius = (float)(sideLength / (2.0 * Math.sin(baseAngle)));
                        float angle = screenPos.z;
                        Vector2f rotatedTip = this.a(center, tipPoint, angle);
                        Vector2f rotatedLeft = this.a(center, leftCorner, angle);
                        Vector2f rotatedRight = this.a(center, rightCorner, angle);
                        this.uc.a(MoonClass_sjImpl_sx.b(rotatedTip.x, rotatedTip.y, rotatedLeft.x, rotatedLeft.y, rotatedRight.x, rotatedRight.y, arrowColor));
                        float leftX = rotatedLeft.x;
                        float leftY = rotatedLeft.y;
                        float rightX = rotatedRight.x;
                        float rightY = rotatedRight.y;
                        float tipX = rotatedTip.x;
                        float tipY = rotatedTip.y;
                        double midBaseX = (leftX + rightX) / 2.0F;
                        double midBaseY = (leftY + rightY) / 2.0F;
                        double midEdgeX = (rightX + tipX) / 2.0F;
                        double midEdgeY = (rightY + tipY) / 2.0F;
                        double perpBaseSlope = -(rightX - leftX) / (rightY - leftY);
                        double perpEdgeSlope = -(tipX - rightX) / (tipY - rightY);
                        float centerX = (float)((midEdgeY - midBaseY - perpEdgeSlope * midEdgeX + perpBaseSlope * midBaseX) / (perpBaseSlope - perpEdgeSlope));
                        float centerY = (float)(midBaseY + perpBaseSlope * (centerX - midBaseX));
                        float boxSize = circumradius * 2.0F + 4.0F;
                        float boxMinX = centerX - circumradius - 2.0F;
                        float boxMinY = centerY - circumradius - 2.0F;
                        float boxMaxX = boxMinX + boxSize;
                        float boxMaxY = boxMinY + boxSize;
                        if (this.tU.value()) {
                            int outlineBlack = Color.BLACK.getRGB();
                            int outlineWhite = Color.WHITE.getRGB();
                            this.ub.a(MoonClass_sjImpl_sp.b(boxMinX, boxMinY, boxSize, 1.5F, outlineBlack));
                            this.ub.a(MoonClass_sjImpl_sp.b(boxMinX, boxMinY, 1.5F, boxSize, outlineBlack));
                            this.ub.a(MoonClass_sjImpl_sp.b(boxMaxX - boxSize, boxMinY, boxSize, 1.5F, outlineBlack));
                            this.ub.a(MoonClass_sjImpl_sp.b(boxMaxX - 1.5F, boxMinY, 1.5F, boxSize, outlineBlack));
                            this.ub.a(MoonClass_sjImpl_sp.b(boxMinX, boxMaxY - 1.5F, boxSize, 1.5F, outlineBlack));
                            this.ub.a(MoonClass_sjImpl_sp.b(boxMinX, boxMaxY - boxSize, 1.5F, boxSize, outlineBlack));
                            this.ub.a(MoonClass_sjImpl_sp.b(boxMaxX - boxSize, boxMaxY - 1.5F, boxSize, 1.5F, outlineBlack));
                            this.ub.a(MoonClass_sjImpl_sp.b(boxMaxX - 1.5F, boxMaxY - boxSize, 1.5F, boxSize, outlineBlack));
                            this.ub.a(MoonClass_sjImpl_sp.b(boxMinX + 0.5F, boxMinY + 0.5F, boxSize - 1.0F, 0.5F, outlineWhite));
                            this.ub.a(MoonClass_sjImpl_sp.b(boxMinX + 0.5F, boxMinY + 0.5F, 0.5F, boxSize - 1.0F, outlineWhite));
                            this.ub.a(MoonClass_sjImpl_sp.b(boxMaxX - boxSize + 0.5F, boxMinY + 0.5F, boxSize - 1.0F, 0.5F, outlineWhite));
                            this.ub.a(MoonClass_sjImpl_sp.b(boxMaxX - 1.0F, boxMinY + 0.5F, 0.5F, boxSize - 1.0F, outlineWhite));
                            this.ub.a(MoonClass_sjImpl_sp.b(boxMinX + 0.5F, boxMaxY - 1.0F, boxSize - 1.0F, 0.5F, outlineWhite));
                            this.ub.a(MoonClass_sjImpl_sp.b(boxMinX + 0.5F, boxMaxY - boxSize + 0.5F, 0.5F, boxSize - 1.0F, outlineWhite));
                            this.ub.a(MoonClass_sjImpl_sp.b(boxMaxX - boxSize + 0.5F, boxMaxY - 1.0F, boxSize - 1.0F, 0.5F, outlineWhite));
                            this.ub.a(MoonClass_sjImpl_sp.b(boxMaxX - 1.0F, boxMaxY - boxSize + 0.5F, 0.5F, boxSize - 1.0F, outlineWhite));
                        }

                        if (this.tX.value()) {
                            float borderThickness = 0.5F;
                            float healthRatio = this.e(livingEntity);
                            int healthColor = this.d(livingEntity);
                            float barWidth = 2.0F;
                            float barX = boxMinX - barWidth - borderThickness;
                            float barHeight = healthRatio * boxSize;
                            this.ub.a(MoonClass_sjImpl_sp.b(barX, boxMinY, 0.5F, boxSize, Integer.MIN_VALUE));
                            this.ub.a(MoonClass_sjImpl_sp.b(barX, boxMinY, barWidth, 0.5F, Integer.MIN_VALUE));
                            this.ub.a(MoonClass_sjImpl_sp.b(barX + barWidth - borderThickness, boxMinY, 0.5F, boxSize, Integer.MIN_VALUE));
                            this.ub.a(MoonClass_sjImpl_sp.b(barX, boxMinY + boxSize - borderThickness, barWidth, 0.5F, Integer.MIN_VALUE));
                            this.ub.a(MoonClass_sjImpl_sp.b(barX, boxMinY, barWidth, boxSize, Integer.MIN_VALUE));
                            this.ub.a(MoonClass_sjImpl_sp.b(barX + borderThickness, boxMinY + borderThickness + (boxSize - barHeight), barWidth - borderThickness * 2.0F, barHeight - borderThickness * 2.0F, healthColor));
                        }

                        if (this.tV.value()) {
                            font.b(this.qA, entity.getName(), 6.0F, boxMinX + boxSize / 2.0F - font.a(entity.getName(), 6.0F) / 2.0F, boxMinY - font.M(6.0F), -1);
                        }

                        if (this.tW.value()) {
                            String distanceText = Math.round(eb.thePlayer.getDistanceToEntity(entity)) + "m";
                            font.b(this.qA, distanceText, 6.0F, boxMinX + boxSize / 2.0F - font.a(distanceText, 6.0F) / 2.0F, boxMinY + boxSize, -1);
                        }
                    }
                }
            }

            if (this.uc != null) {
                GL11.glEnable(2881);
                this.uc.render();
                GL11.glDisable(2881);
            }

            if (this.ub != null) {
                this.ub.render();
            }

            if (this.qA != null) {
                this.qA.render();
            }

            this.ua = false;
        }
    }

    private Vector3f a(Vector3f targetDir) {
        ScaledResolution scaledResolution = MoonClass_acv.getAaf();
        float screenWidth = scaledResolution.getScaledWidth();
        float screenHeight = scaledResolution.getScaledHeight();
        float radius = this.tO.value() * (screenHeight / 480.0F);
        Vector3f yawAngles = new Vector3f(0.0F, 360.0F - MathHelper.wrapAngleTo180_float(eb.thePlayer.rotationYaw), 0.0F);
        Vector3f upAxis = new Vector3f(0.0F, 0.0F, 1.0F);
        Vector3f forwardVec = this.b(yawAngles);
        forwardVec.setZ(0.0F);
        forwardVec = this.c(forwardVec);
        Vector3f rightVec = this.b(upAxis, forwardVec);
        float forwardDot = this.a(targetDir, forwardVec);
        float rightDot = this.a(targetDir, rightVec);
        Vector2f screenOffset = new Vector2f(radius * -rightDot, radius * -forwardDot);
        float angleDegrees = (float)Math.toDegrees(Math.atan2(screenOffset.x, screenOffset.y) + Math.PI);
        float angleRadians = (float)(-Math.toRadians(angleDegrees));
        float sinOffset = (float)Math.sin(angleRadians) * (this.tP.value() ? 2 : 1);
        float cosOffset = (float)Math.cos(angleRadians);
        screenOffset.setX(screenWidth / 2.0F + radius * sinOffset);
        screenOffset.setY(screenHeight / 2.0F - radius * cosOffset);
        return new Vector3f(screenOffset.x, screenOffset.y, -angleDegrees);
    }

    private float a(Vector3f first, Vector3f second) {
        return first.x * second.x + first.y * second.y + first.z * second.z;
    }

    private Vector3f b(Vector3f first, Vector3f second) {
        return new Vector3f(first.y * second.z - first.z * second.y, first.z * second.x - first.x * second.z, first.x * second.y - first.y * second.x);
    }

    private Vector3f b(Vector3f angles) {
        float pitchRad = (float)Math.toRadians(angles.getX());
        float yawRad = (float)Math.toRadians(angles.getY());
        float cosPitch = (float)Math.cos(pitchRad);
        float sinPitch = (float)Math.sin(pitchRad);
        float cosYaw = (float)Math.cos(yawRad);
        float sinYaw = (float)Math.sin(yawRad);
        return new Vector3f(cosPitch * cosYaw, cosPitch * sinYaw, -sinPitch);
    }

    private Vector3f c(Vector3f vector) {
        float length = this.d(vector);
        return new Vector3f(vector.x / length, vector.y / length, vector.z / length);
    }

    private float d(Vector3f vector) {
        return (float)Math.sqrt(vector.x * vector.x + vector.y * vector.y + vector.z * vector.z);
    }

    private int d(EntityLivingBase entity) {
        return Color.HSBtoRGB(Math.max(0.0F, Math.min(entity.getHealth(), entity.getMaxHealth()) / entity.getMaxHealth()) / 3.0F, 1.0F, 1.0F) | 0xFF000000;
    }

    private float e(EntityLivingBase entity) {
        Double cachedHealth = this.ud.getIfPresent(entity);
        double targetHealth = Math.min(entity.getHealth() / entity.getMaxHealth(), 1.0F);
        if (cachedHealth == null) {
            cachedHealth = targetHealth;
        }

        double smoothedHealth = MoonClass_acu.c(targetHealth, cachedHealth, 0.1F);
        this.ud.put(entity, smoothedHealth);
        return (float)smoothedHealth;
    }

    private int f(EntityLivingBase entity) {
        float distance = eb.thePlayer.getDistanceToEntity(entity);
        float maxDistance = 40.0F;
        float ratio = Math.max(0.0F, Math.min(distance, maxDistance) / maxDistance);
        Color color = new Color(Color.HSBtoRGB(ratio / 3.0F, 1.0F, 1.0F) | 0xFF000000);
        return color.getRGB();
    }

    private float g(EntityLivingBase entity) {
        double deltaX = MoonClass_acu.c(entity.posX, entity.lastTickPosX, eb.timer.renderPartialTicks)
            - MoonClass_acu.c(eb.thePlayer.posX, eb.thePlayer.lastTickPosX, eb.timer.renderPartialTicks);
        double deltaZ = MoonClass_acu.c(entity.posZ, entity.lastTickPosZ, eb.timer.renderPartialTicks)
            - MoonClass_acu.c(eb.thePlayer.posZ, eb.thePlayer.lastTickPosZ, eb.timer.renderPartialTicks);
        return (float)(-(Math.atan2(deltaX, deltaZ) * 180.0 / Math.PI));
    }

    public boolean j(Entity entity) {
        if (entity == eb.thePlayer) {
            return false;
        } else if (entity.getMaxFallHeight() == -84 || entity.getMaxFallHeight() == -42) {
            return false;
        } else if (entity.isSneaking() && !this.tM.b(PointersModule.PlayerType.INVISIBLE)) {
            return false;
        } else if (entity instanceof EntityMob && this.tM.b(PointersModule.PlayerType.MOB)) {
            return true;
        } else {
            return (entity instanceof EntityAnimal || entity instanceof EntityVillager || entity instanceof EntitySquid)
                    && this.tM.b(PointersModule.PlayerType.ANIMAL)
                ? true
                : entity instanceof EntityPlayer && this.tM.b(PointersModule.PlayerType.PLAYER);
        }
    }

    private int oF() {
        return Math.min(Math.max(Minecraft.getDebugFPS() / 3, com.moon.client.render.DisplayCompat.getEffectiveMode().getFrequency()), 240);
    }

    private Vector2f a(Vector2f pivot, Vector2f point, float angleDegrees) {
        double angleRadians = Math.toRadians(angleDegrees);
        float cos = (float)Math.cos(angleRadians);
        float sin = (float)Math.sin(angleRadians);
        return new Vector2f(pivot.x + (point.x - pivot.x) * cos - (point.y - pivot.y) * sin, pivot.y + (point.x - pivot.x) * sin + (point.y - pivot.y) * cos);
    }

    public enum PlayerType implements MoonClass_ym {
        PLAYER("Players"),
        ANIMAL("Animals"),
        MOB("Mobs"),
        INVISIBLE("Invisibles");

        private final String displayName;

        @Override
        public String displayName() {
            return this.displayName;
        }

        @Generated
        PlayerType(String displayName) {
            this.displayName = displayName;
        }
    }
}
