package com.moon.client.module.impl.visual;

import com.moon.client.account.MoonClass_ah;
import com.moon.client.event.impl.RenderRenderNameEvent;
import com.moon.client.event.impl.niRenderEvent2;
import com.moon.client.friend.MoonClass_gg;
import com.moon.client.hud.MoonClass_nm;
import com.moon.client.module.CombatEnum_gk;
import com.moon.client.module.Module;
import com.moon.client.module.impl.combat.TeamsModule;
import com.moon.client.module.impl.player.ThePitModule;
import com.moon.client.render.MoonClass_sjImpl_sq;
import com.moon.client.render.MoonClass_un;
import com.moon.client.render.RectangleEnum_sk;
import com.moon.client.render.RobotoMediumEnum_uq;
import com.moon.client.setting.MoonClass_yk_yp;
import com.moon.client.setting.MoonClass_yk_yu;
import com.moon.client.setting.MoonClass_yk_yz;
import com.moon.client.setting.MoonClass_ym;
import com.moon.client.target.MoonClass_zk;
import com.moon.client.util.MoonClass_acj;
import com.moon.client.via.MoonClass_qg;
import com.moon.events.subscription.Subscribe;
import lombok.Generated;
import net.minecraft.client.Minecraft;
import net.minecraft.client.network.NetworkPlayerInfo;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.passive.EntitySquid;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.IChatComponent;
import org.lwjgl.opengl.Display;
import org.lwjgl.util.vector.Vector4f;

public class NametagsModule extends Module {
    private final MoonClass_yk_yz<NametagsModule.PlayerType> tD = MoonClass_yk_yz.c("targets", NametagsModule.PlayerType.class)
        .a("Targets", NametagsModule.PlayerType.PLAYER, NametagsModule.PlayerType.SELF)
        .zi();
    private final MoonClass_yk_yp tE = MoonClass_yk_yp.bj("health").b("Show health", true).yK();
    private final MoonClass_yk_yp tF = MoonClass_yk_yp.bj("distance").b("Show distance", true).yK();
    private final MoonClass_yk_yu tG = MoonClass_yk_yu.yT().a("Information Settings", this.tE, this.tF).yU();
    private final MoonClass_yk_yp tH = MoonClass_yk_yp.bj("separate-information").b("Separate information", true).yK();
    private final MoonClass_yk_yp tI = MoonClass_yk_yp.bj("round").b("Round background", true).yK();
    private final MoonClass_yk_yu tJ = MoonClass_yk_yu.yT().a("Appearance Settings", this.tH, this.tI).yU();
    private TeamsModule tK;
    private MoonClass_qg qB;
    private MoonClass_qg qA;
    private final MoonClass_nm tL = new MoonClass_nm();
    private boolean qz = true;
    private ThePitModule sb;

    public NametagsModule(String name, String displayName, String description, CombatEnum_gk category) {
        super(name, displayName, description, category);
        new Thread(() -> {
            while (true) {
                this.tL.C(this.oD());
                this.qz = true;
            }
        }, "Moon Nametag Ticking").start();
    }

    @Subscribe
    public void a(niRenderEvent2 event) {
        if (this.qz || eb.gameSettings.enableVsync || eb.gameSettings.limitFramerate < 260) {
            this.oC();
        }

        GlStateManager.enableBlend();
        this.qB.render();
        this.qA.render();
        this.qz = false;
    }

    @Subscribe
    public void c(RenderRenderNameEvent event) {
        if (this.j(event.getDU())) {
            event.cP(true);
        }
    }

    private void oC() {
        MoonClass_un font = MoonClass_ah.aJ().aP().a(RobotoMediumEnum_uq.INTER_MEDIUM);
        float fontSize = 6.0F;
        float padding = this.tI.value() ? 2.5F : 2.0F;
        float gap = 2.0F;
        if (this.tK == null) {
            this.tK = MoonClass_ah.aJ().ak().f(TeamsModule.class);
        }

        if (this.qB != null) {
            this.qB.Dq().rV();
        }

        if (this.qA != null) {
            this.qA.Dq().rV();
        }

        this.qA = MoonClass_qg.tf().b(RectangleEnum_sk.MSDF).b(font).tl().tj().tm();
        this.qB = MoonClass_qg.tf().b(RectangleEnum_sk.ROUNDED_RECTANGLE).tl().tj().tm();

        for (Entity entity : eb.theWorld.loadedEntityList) {
            Vector4f projected = entity.projected();
            if (this.j(entity) && MoonClass_acj.q(entity) && projected != null) {
                float leftX = projected.x;
                float topY = projected.y;
                float boxWidth = projected.z - leftX;
                String label = entity.getName();
                if (entity instanceof EntityPlayer player) {
                    MoonClass_gg friend = MoonClass_ah.aJ().aS().b(player);
                    MoonClass_zk targetEntry = MoonClass_ah.aJ().aT().h(player);
                    boolean teammate = this.tK != null && this.tK.d(player);
                    if (friend != null) {
                        label = friend.alias().isEmpty() ? "§d§l" + friend.name() : "§d§l" + friend.alias();
                    }

                    if (targetEntry != null) {
                        label = label + " §c§l[Target]";
                    }

                    if (teammate && this.tK.cT()) {
                        label = label + " §a§l[Team]";
                    }
                }

                if (!this.tH.value() && entity instanceof EntityLivingBase livingEntity) {
                    String inlineHealthText = this.tE.value() ? "§c" + Math.round(livingEntity.getHealth()) + "♥ §r" : "";
                    String inlineDistanceText = this.tF.value() ? " §7" + Math.round(eb.thePlayer.getDistanceToEntity(livingEntity)) + "m" : "";
                    label = inlineHealthText + label + inlineDistanceText;
                }

                float labelWidth = font.a(label, fontSize);
                float labelHeight = font.b(label, fontSize);
                MoonClass_sjImpl_sq labelBackground = MoonClass_sjImpl_sq.a(
                    leftX + boxWidth / 2.0F - labelWidth / 2.0F - padding,
                    topY - (labelHeight + padding * 2.0F) - 1.0F,
                    labelWidth + padding * 2.0F,
                    labelHeight + padding * 2.0F,
                    this.tI.value() ? 3.0F : 0.0F,
                    Integer.MIN_VALUE
                );
                if (!this.tI.value()) {
                    labelBackground.Fr(false);
                }

                font.c(this.qA, label, fontSize, leftX + boxWidth / 2.0F - labelWidth / 2.0F, topY - labelHeight - padding - 0.5F, -1);
                this.qB.a(labelBackground);
                if (this.tH.value()) {
                    if (this.tE.value()) {
                        String healthText = "§c" + Math.round(((EntityLivingBase)entity).getHealth()) + "♥";
                        float healthWidth = font.a(healthText, fontSize);
                        MoonClass_sjImpl_sq healthBackground = MoonClass_sjImpl_sq.a(
                            leftX + boxWidth / 2.0F - labelWidth / 2.0F - healthWidth - gap - padding * 2.0F,
                            topY - (labelHeight + padding * 2.0F) - 1.0F,
                            healthWidth + padding * 2.0F,
                            labelHeight + padding * 2.0F,
                            this.tI.value() ? 3.0F : 0.0F,
                            Integer.MIN_VALUE
                        );
                        if (!this.tI.value()) {
                            healthBackground.Fr(false);
                        }

                        font.c(this.qA, healthText, fontSize, leftX + boxWidth / 2.0F - labelWidth / 2.0F - healthWidth - gap - padding, topY - labelHeight - padding - 0.5F, -1);
                        this.qB.a(healthBackground);
                    }

                    if (this.tF.value()) {
                        String distanceText = "§7" + Math.round(eb.thePlayer.getDistanceToEntity(entity)) + "m";
                        float distanceWidth = font.a(distanceText, fontSize);
                        MoonClass_sjImpl_sq distanceBackground = MoonClass_sjImpl_sq.a(
                            leftX + boxWidth / 2.0F + labelWidth / 2.0F + gap,
                            topY - (labelHeight + padding * 2.0F) - 1.0F,
                            distanceWidth + padding * 2.0F,
                            labelHeight + padding * 2.0F,
                            this.tI.value() ? 3.0F : 0.0F,
                            Integer.MIN_VALUE
                        );
                        if (!this.tI.value()) {
                            distanceBackground.Fr(false);
                        }

                        font.c(this.qA, distanceText, fontSize, leftX + boxWidth / 2.0F + labelWidth / 2.0F + gap + padding, topY - labelHeight - padding - 0.5F, -1);
                        this.qB.a(distanceBackground);
                    }
                }
            }
        }
    }

    public boolean j(Entity entity) {
        this.eo();
        if (entity == eb.thePlayer) {
            return this.tD.b(NametagsModule.PlayerType.SELF) && eb.gameSettings.thirdPersonView != 0;
        }

        if (entity.getMaxFallHeight() == -84 || entity.getMaxFallHeight() == -42) {
            return false;
        }

        if (entity.isSneaking() && !this.tD.b(NametagsModule.PlayerType.INVISIBLE)) {
            return false;
        }

        if (entity instanceof EntityMob && this.tD.b(NametagsModule.PlayerType.MOB)) {
            return true;
        }

        if ((entity instanceof EntityAnimal || entity instanceof EntityVillager || entity instanceof EntitySquid) && this.tD.b(NametagsModule.PlayerType.ANIMAL)) {
            return true;
        }

        if (entity instanceof EntityPlayer player && this.tD.b(NametagsModule.PlayerType.PLAYER)) {
            boolean pitFilterActive = this.sb.cT() && this.sb.getOe().value();
            NetworkPlayerInfo playerInfo = eb.getNetHandler().getPlayerInfo(player.getUniqueID());
            if (playerInfo == null) {
                return true;
            }

            IChatComponent displayName = playerInfo.getDisplayName();
            if (displayName == null) {
                return true;
            }

            boolean noAsteriskPrefix = !playerInfo.Ql().startsWith("*");
            return !pitFilterActive || !noAsteriskPrefix;
        } else {
            return false;
        }
    }

    private void eo() {
        if (this.sb == null) {
            this.sb = MoonClass_ah.aJ().ak().f(ThePitModule.class);
        }
    }

    public int oD() {
        return Math.max(Minecraft.getDebugFPS() / 5, com.moon.client.render.DisplayCompat.getEffectiveMode().getFrequency());
    }

    public enum PlayerType implements MoonClass_ym {
        PLAYER("Players"),
        SELF("Self"),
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
