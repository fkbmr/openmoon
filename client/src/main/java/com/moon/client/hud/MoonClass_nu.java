package com.moon.client.hud;
import lombok.Getter;

import com.moon.client.event.impl.EntityRendererRenderWorldPassEvent;
import com.moon.client.event.impl.niRenderEvent2;
import com.moon.client.module.impl.visual.ESPModule;
import com.moon.client.module.impl.visual.StorageEspModule;
import com.moon.client.render.MoonFramebuffer;
import com.moon.events.priority.Priority;
import com.moon.events.subscription.Subscribe;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import org.lwjgl.opengl.Display;

public class MoonClass_nu {
    private static final Minecraft xb = Minecraft.getMinecraft();
    private final MoonClass_nm xc = new MoonClass_nm();
    private volatile boolean qz = true;
    private volatile int xd = 60;
    private long xe;
    private final MoonClass_nt_nw xf;
    private final MoonClass_nt_nz xg;
    private final MoonClass_nt_ob xh;
    private final MoonClass_nt_oe xi;
    private final MoonClass_nt_nv xj;
    @Getter
    private final MoonFramebuffer xk = new MoonFramebuffer(1, 1, false);
    private final ESPModule xl;
    private final StorageEspModule xm;

    public MoonClass_nu(ESPModule espModule, StorageEspModule storageEspModule) {
        this.xl = espModule;
        this.xm = storageEspModule;
        this.xf = new MoonClass_nt_nw(espModule, storageEspModule, espModule::j);
        this.xg = new MoonClass_nt_nz(espModule, this.xf);
        this.xh = new MoonClass_nt_ob(espModule, this.xf);
        this.xi = new MoonClass_nt_oe(espModule, storageEspModule);
        this.xj = new MoonClass_nt_nv(espModule, storageEspModule);
        Thread tickThread = new Thread(() -> {
            while (true) {
                if (!this.xl.cT() && !this.xm.cT()) {
                    try {
                        Thread.sleep(100L);
                    } catch (InterruptedException interrupted) {
                        return;
                    }

                    this.qz = true;
                } else {
                    this.xc.C(this.oD());
                    this.qz = true;
                }
            }
        }, "Moon Entity Ticking");
        tickThread.setDaemon(true);
        tickThread.start();
    }

    @Subscribe
    public void a(EntityRendererRenderWorldPassEvent event) {
        if (event.getDX() == EntityRendererRenderWorldPassEvent.PreType.POST
            && this.xf.pW()
            && (this.qz || xb.gameSettings.enableVsync || xb.gameSettings.limitFramerate < 260)
            && (this.pZ() || this.pY())) {
            this.xf.pV();
        }
    }

    @Subscribe(priority = Priority.HIGHEST)
    public void b(niRenderEvent2 event) {
        this.qc();
        GlStateManager.enableRescaleNormal();
        if (this.qz || xb.gameSettings.enableVsync || xb.gameSettings.limitFramerate < 260) {
            if (this.xg.pW() && this.pY()) {
                this.xg.oC();
            }

            if (this.xh.pW() && this.pZ()) {
                this.xh.oC();
            }

            if (this.xj.pW() && this.qb()) {
                this.xj.oC();
            }

            if (this.xi.pW() && this.qa()) {
                this.xi.oC();
            }
        }

        xb.getFramebuffer().bindFramebuffer(false);
        GlStateManager.disablePolygonOffset();
        GlStateManager.enableBlend();
        GlStateManager.enableRescaleNormal();
        if (this.xg.pW() && this.pY()) {
            this.xg.render();
        }

        if (this.xh.pW() && this.pZ()) {
            this.xh.render();
        }

        if (this.xj.pW() && this.qb()) {
            this.xj.render();
        }

        if (this.xi.pW() && this.qa()) {
            this.xi.render();
        }

        this.qz = false;
        GlStateManager.disableRescaleNormal();
    }

    private boolean pY() {
        return this.xl.cT() && this.xl.getRq().value() || this.xm.cT() && this.xm.getUL().value();
    }

    private boolean pZ() {
        return this.xl.cT() && this.xl.getRG_2().value() || this.xm.cT() && this.xm.getUP().value();
    }

    private boolean qa() {
        return this.xl.cT() && this.xl.getQL().value() || this.xm.cT() && this.xm.getUB().value();
    }

    private boolean qb() {
        return this.xl.cT() && this.xl.getRS_2().value() || this.xm.cT() && this.xm.getUR().value();
    }

    public int oD() {
        return Math.max(Minecraft.getDebugFPS() / 5, this.xd);
    }

    private void qc() {
        long currentTime = System.currentTimeMillis();
        if (currentTime - this.xe > 5000L) {
            this.xe = currentTime;
            this.xd = com.moon.client.render.DisplayCompat.getEffectiveMode().getFrequency();
        }
    }
}
