package com.moon.client.hud;

import com.moon.client.account.MoonClass_ah;
import com.moon.client.event.impl.EntityRendererUpdateCameraAndRenderEvent;
import com.moon.client.event.impl.EntityRendererUpdateCameraAndRenderEvent2;
import com.moon.client.event.impl.niRenderEvent;
import com.moon.client.profiler.MoonClass_pr;
import com.moon.client.render.MoonClass_un;
import com.moon.client.render.RectangleEnum_sk;
import com.moon.client.render.RobotoMediumEnum_uq;
import com.moon.client.setting.MoonClass_zc;
import com.moon.client.util.MoonClass_adc;
import com.moon.client.via.MoonClass_qg;
import com.moon.events.subscription.Subscribe;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.renderer.GlStateManager;
import org.lwjgl.opengl.Display;
import org.lwjgl.opengl.GL11;

public class MoonClass_pa {
    private static final MoonClass_pm AK = MoonClass_pr.au("Notification upload");
    private static final MoonClass_pm AL = MoonClass_pr.av("Notifications");
    public static final MoonClass_un AM = MoonClass_ah.aJ().aP().a(RobotoMediumEnum_uq.INTER_MEDIUM);
    public static final MoonClass_un AN = MoonClass_ah.aJ().aP().a(RobotoMediumEnum_uq.INTER_SEMI_BOLD);
    public static final MoonClass_un AO = MoonClass_ah.aJ().aP().a(RobotoMediumEnum_uq.MATERIAL_ICONS);
    private final MoonClass_pb AP = MoonClass_ah.aJ().bc();
    private final MoonClass_nl AQ = MoonClass_ah.aJ().bg();
    private final MoonClass_nm AR = new MoonClass_nm();
    private boolean nX = true;
    private MoonClass_pa.Inner_a AS;
    private final List<MoonClass_pa.Inner_a> AT = new ArrayList<>();
    private long AU;
    private long zF;

    public MoonClass_pa() {
        Thread tickerThread = new Thread(() -> {
            while (true) {
                this.AR.C(com.moon.client.render.DisplayCompat.getEffectiveMode().getFrequency());
                this.nX = true;
            }
        }, "Moon Notification Ticker");
        tickerThread.start();
    }

    @Subscribe
    public void a(niRenderEvent event) {
        if (this.AS != null) {
            this.AS.Bd.render();
        }
    }

    @Subscribe
    public void b(EntityRendererUpdateCameraAndRenderEvent2 event) {
        try (MoonClass_pr.Inner_a profileSection = AK.sr()) {
            if (this.nX) {
                if (this.AS != null) {
                    this.AS.rV();
                }

                for (MoonClass_pa.Inner_a entry : this.AT) {
                    entry.rV();
                }

                this.AT.clear();
                this.AU++;
                this.AS = new MoonClass_pa.Inner_a(null, this.AU);
                boolean blurAnimation = MoonClass_zc.zn().getNotificationBlurAnimation().value();
                List notifications = this.AP.getBe();
                ArrayList expired = new ArrayList();
                float offsetY = 0.0F;

                for (Notification notification : (Iterable<Notification>)(Object)notifications) {
                    if (notification.AG() < System.currentTimeMillis()) {
                        if (!notification.AH()) {
                            MoonClass_adc animation = notification.AI();
                            animation.cw(animation.EE());
                        }

                        notification.AH(true);
                    }

                    if (notification.finished()) {
                        expired.add(notification);
                    }

                    MoonClass_pa.Inner_a renderEntry = this.AS;
                    if (blurAnimation && MoonClass_nq.B(notification.AI().EE())) {
                        renderEntry = new MoonClass_pa.Inner_a(notification, this.AU);
                        this.AT.add(renderEntry);
                    } else {
                        notification.AJ().pU();
                    }

                    notification.a(renderEntry.AY, renderEntry.AZ, renderEntry.Ba, renderEntry.Bb, renderEntry.Bc, renderEntry.Bd, offsetY, blurAnimation);
                    if (!notification.AI().EB()) {
                        this.zF = System.currentTimeMillis();
                    }

                    offsetY -= notification.jX() + 4.0F;
                }

                for (Notification expiredNotification : (Iterable<Notification>)(Object)expired) {
                    expiredNotification.AJ().pU();
                    this.AP.b(expiredNotification);
                }

                if (System.currentTimeMillis() - this.zF < 250L) {
                    this.AQ.getVS().pJ();
                    this.AQ.getVR().ua(true);
                }

                this.nX = false;
            }
        }
    }

    @Subscribe
    public void a(EntityRendererUpdateCameraAndRenderEvent event) {
        try (MoonClass_pr.Inner_a profileSection = AL.sr()) {
            if (this.AS == null) {
                return;
            }

            boolean blendEnabled = GL11.glIsEnabled(3042);
            if (!blendEnabled) {
                GlStateManager.enableBlend();
            }

            this.AS.rU();

            for (MoonClass_pa.Inner_a entry : this.AT) {
                Notification notification = entry.AV;
                MoonClass_nq.a(notification.AJ(), entry.AX, entry.AW, notification.x(), notification.y(), notification.width(), notification.height(), flag -> entry.Bd.render(), entry::rU);
            }

            if (!blendEnabled) {
                GlStateManager.disableBlend();
            }
        }
    }

    private static final class Inner_a {
        private final Notification AV;
        private final float AW;
        private final long AX;
        private final MoonClass_qg AY = MoonClass_qg.tf().b(RectangleEnum_sk.ROUNDED_RECTANGLE).tj().tl().tm();
        private final MoonClass_qg AZ = MoonClass_qg.tf().b(RectangleEnum_sk.OUTLINE_ROUNDED_RECTANGLE).tj().tl().tm();
        private final MoonClass_qg Ba = MoonClass_qg.tf().b(RectangleEnum_sk.MSDF).b(MoonClass_pa.AO).tj().tl().tm();
        private final MoonClass_qg Bb = MoonClass_qg.tf().b(RectangleEnum_sk.MSDF).b(MoonClass_pa.AN).tj().tl().tm();
        private final MoonClass_qg Bc = MoonClass_qg.tf().b(RectangleEnum_sk.MSDF).b(MoonClass_pa.AM).tj().tl().tm();
        private final MoonClass_qg Bd = MoonClass_qg.tf().b(RectangleEnum_sk.ROUNDED_RECTANGLE).tj().tl().tm();

        private Inner_a(Notification notification, long frameId) {
            this.AV = notification;
            this.AX = frameId;
            this.AW = notification == null ? 1.0F : notification.AI().EE();
        }

        private void rU() {
            this.AY.render();
            this.AZ.render();
            this.Ba.render();
            this.Bb.render();
            this.Bc.render();
        }

        private void rV() {
            this.AY.Dq().rV();
            this.AZ.Dq().rV();
            this.Ba.Dq().rV();
            this.Bb.Dq().rV();
            this.Bc.Dq().rV();
            this.Bd.Dq().rV();
        }
    }
}
