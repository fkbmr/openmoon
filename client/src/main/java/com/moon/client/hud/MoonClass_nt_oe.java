package com.moon.client.hud;

import com.moon.client.account.MoonClass_ah;
import com.moon.client.module.impl.visual.ESPModule;
import com.moon.client.module.impl.visual.StorageEspModule;
import com.moon.client.render.MoonClass_uc;
import com.moon.client.render.MoonClass_un;
import com.moon.client.render.RectangleEnum_sk;
import com.moon.client.render.RobotoMediumEnum_uq;
import com.moon.client.util.MoonClass_acj;
import com.moon.client.util.MoonClass_acu;
import com.moon.client.via.MoonClass_qg;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import org.lwjgl.opengl.Display;
import org.lwjgl.opengl.GL11C;
import org.lwjgl.util.vector.Vector4f;

public class MoonClass_nt_oe extends MoonClass_nt {
    private final List<MoonClass_od> yo = new ArrayList<>();
    private MoonClass_qg yp;
    private MoonClass_qg yq;
    private MoonClass_qg yr;
    private MoonClass_qg ys;
    private StorageEspModule xm;

    public MoonClass_nt_oe(ESPModule espModule, StorageEspModule storageEspModule) {
        super(espModule);
        this.xm = storageEspModule;
        this.qI();
    }

    @Override
    public void render() {
        if (this.getXa().cT() && this.getXa().getRi().value() && this.getXa().getRk().value()) {
            MoonClass_uc font = MoonClass_ah.aJ().aO().wi();
            Gui.drawRect(0, 0, 0, 0, 0);
            wZ.getTextureManager().bindTexture(TextureMap.locationBlocksTexture);
            wZ.getTextureManager().getTexture(TextureMap.locationBlocksTexture).setBlurMipmap(false, false);
            wZ.entityRenderer.setupOverlayRendering();
            RenderHelper.enableGUIStandardItemLighting();
            GlStateManager.disableRescaleNormal();
            GlStateManager.enableTexture2D();
            GlStateManager.enableAlpha();
            GlStateManager.alphaFunc(516, 0.1F);
            GlStateManager.enableBlend();
            GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
            GlStateManager.clearColor(1.0F, 1.0F, 1.0F, 1.0F);
            GlStateManager.scale(0.5F, 0.5F, 1.0F);

            for (Entity entity : wZ.theWorld.loadedEntityList) {
                Vector4f projected = entity.projected();
                if (projected != null && this.j(entity) && MoonClass_acj.q(entity)) {
                    float minX = projected.x;
                    float minY = projected.y;
                    float maxX = projected.z;
                    float maxY = projected.w;
                    float width = maxX - minX;
                    float height = maxY - minY;
                    if (entity instanceof EntityPlayer player && player.getHeldItem() != null) {
                        ItemStack heldItem = player.getHeldItem();
                        float itemX = (minX + width / 2.0F - 4.0F) * 2.0F;
                        float itemY = (minY + height + 2.0F + (this.getXa().getRj().value() ? font.height() + 2.0F : 0.0F)) * 2.0F + (this.getXa().getRd().value() ? 2.5F : 0.0F);
                        this.a(heldItem, itemX + 1.0F, itemY + 1.0F, Integer.MIN_VALUE);
                        this.a(heldItem, itemX, itemY, this.getXa().getRl().value());
                    }
                }
            }

            GlStateManager.clearColor(1.0F, 1.0F, 1.0F, 1.0F);
            GlStateManager.scale(2.0F, 2.0F, 1.0F);
            GlStateManager.disableAlpha();
            GlStateManager.disableTexture2D();
            GlStateManager.disablePolygonOffset();
            RenderHelper.disableStandardItemLighting();
            wZ.getTextureManager().getTexture(TextureMap.locationBlocksTexture).restoreLastBlurMipmap();
            GlStateManager.bindTexture(0);
        }

        GlStateManager.enableBlend();
        if (this.yp != null) {
            this.yp.render();
        }

        if (this.yq != null) {
            this.yq.render();
        }

        if (this.yr != null) {
            this.yr.render();
        }

        if (this.ys != null) {
            this.ys.render();
        }
    }

    @Override
    public void oC() {
        MoonClass_un msdfFont = MoonClass_ah.aJ().aP().a(RobotoMediumEnum_uq.VERDANA);
        MoonClass_uc font = MoonClass_ah.aJ().aO().wi();
        if (this.yp != null) {
            this.yp.Dq().rV();
        }

        if (this.yq != null) {
            this.yq.Dq().rV();
        }

        if (this.yr != null) {
            this.yr.Dq().rV();
        }

        if (this.ys != null) {
            this.ys.Dq().rV();
        }

        this.yp = MoonClass_qg.tf().b(RectangleEnum_sk.RECTANGLE).tj().tl().tm();
        this.yr = MoonClass_qg.tf().b(RectangleEnum_sk.GRADIENT).tj().tl().tm();
        this.yq = MoonClass_qg.tf().b(RectangleEnum_sk.MSDF).b(msdfFont).tj().tl().tm();
        this.ys = MoonClass_qg.tf().b(RectangleEnum_sk.TEXTURE).a(font).tj().tl().tm();
        if (this.getXa().cT() && this.getXa().getQL().value()) {
            for (Entity entity : wZ.theWorld.loadedEntityList) {
                if (this.j(entity) && MoonClass_acj.q(entity) && entity.projected() != null) {
                    for (MoonClass_od component : this.yo) {
                        if (component.p(entity)) {
                            component.yj(this.yp);
                            component.yk(this.yq);
                            component.yl(this.yr);
                            component.ym(this.ys);
                            component.o(entity);
                        }
                    }
                }
            }
        }

        if (this.xm.cT() && this.xm.getUB().value()) {
            for (TileEntity tileEntity : wZ.theWorld.loadedTileEntityList) {
                if (tileEntity.projected() != null && MoonClass_acj.a(tileEntity.ayB())) {
                    for (MoonClass_od storageComponent : this.yo) {
                        if (storageComponent instanceof MoonClass_od_og boxRenderer) {
                            storageComponent.yj(this.yp);
                            storageComponent.yk(this.yq);
                            storageComponent.yl(this.yr);
                            storageComponent.ym(this.ys);
                            boxRenderer.b(tileEntity);
                        }
                    }
                }
            }
        }
    }

    @Override
    public void pV() {
    }

    @Override
    public boolean pW() {
        return true;
    }

    private int oD() {
        return com.moon.client.render.DisplayCompat.getEffectiveMode().getFrequency();
    }

    private void a(ItemStack itemStack, float x, float y, int color) {
        GlStateManager.colorMask(false, false, false, true);
        wZ.getRenderItem().b(itemStack, x, y);
        GlStateManager.colorMask(true, true, true, true);
        GL11C.glDepthFunc(516);
        MoonClass_acu.c(x - 25.0F, y - 25.0F, 50.0F, 50.0F, color);
        GL11C.glDepthFunc(515);
    }

    private void qI() {
        this.yo.add(new MoonClass_od_og(this.getXa(), this.xm));
        this.yo.add(new MoonClass_od_oh(this.getXa()));
        this.yo.add(new MoonClass_od_of(this.getXa()));
        this.yo.add(new MoonClass_od_oi(this.getXa()));
        this.yo.add(new MoonClass_od_ok(this.getXa()));
        this.yo.add(new MoonClass_od_oj(this.getXa()));
    }
}
