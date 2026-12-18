package com.moon.client.ui.imgui;

import com.moon.client.account.MoonClass_ah;
import com.moon.client.module.CombatEnum_gk;
import com.moon.client.render.MoonClass_rx;
import com.moon.client.ui.MoonClass_zn;
import imgui.ImGui;
import imgui.ImGuiIO;
import imgui.ImGuiStyle;
import imgui.gl3.ImGuiImplGl3;
import imgui.glfw.ImGuiImplGlfw;
import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.GlStateManager;
import org.lwjgl.opengl.Display;

public class GuiScreen_zo extends GuiScreen {
    private static boolean PJ;
    private final ImGuiImplGlfw PK = new ImGuiImplGlfw();
    private final ImGuiImplGl3 PL = new ImGuiImplGl3();
    private CombatEnum_gk PM = CombatEnum_gk.COMBAT;
    private final Map<CombatEnum_gk, List<MoonClass_zn>> PN = new HashMap<>();

    public void init() {
        if (!PJ) {
            this.zP();
            PJ = true;
        }

        ImGuiStyle style = ImGui.getStyle();
        style.setWindowMinSize(550.0F, 600.0F);
        style.setFrameRounding(2.0F);
        style.setWindowRounding(8.0F);
        style.setWindowBorderSize(0.0F);
        style.setPopupBorderSize(0.0F);
        style.setAntiAliasedFill(true);
        style.setAntiAliasedLines(true);
        this.PN.clear();

        for (CombatEnum_gk category : CombatEnum_gk.values()) {
            MoonClass_ah.aJ().ak().a(category).forEach(module -> {
                MoonClass_znImpl_zw moduleWidget = new MoonClass_znImpl_zw(module);
                moduleWidget.init();
                this.PN.computeIfAbsent(category, categoryKey -> new ArrayList<>()).add(moduleWidget);
            });
        }
    }

    private byte[] bN(String resourcePath) {
        try {
            return Files.readAllBytes(Paths.get(this.getClass().getResource(resourcePath).toURI()));
        } catch (IOException | URISyntaxException exception) {
            throw new RuntimeException(exception);
        }
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        GlStateManager.enableLighting();
        GlStateManager.enableBlend();
        GlStateManager.disableAlpha();
        this.PK.newFrame();
        ImGui.newFrame();
        ImGui.begin("Moon");
        ImGui.beginTabBar("categories");

        for (CombatEnum_gk category : CombatEnum_gk.values()) {
            ImGui.pushID(category.name());
            if (ImGui.beginTabItem(category.fancyName(), 32)) {
                if (ImGui.isItemActive()) {
                    this.PM = category;
                }

                ImGui.endTabItem();
            }

            ImGui.popID();
        }

        ImGui.endTabBar();
        List widgets = this.PN.get(this.PM);
        if (widgets != null) {
            for (MoonClass_zn widget : (Iterable<MoonClass_zn>)(Object)widgets) {
                widget.zO();
            }
        }

        ImGui.end();
        ImGui.render();
        this.PL.renderDrawData(ImGui.getDrawData());
        GlStateManager.enableAlpha();
    }

    private void zP() {
        ImGui.createContext();
        ImGuiIO io = ImGui.getIO();
        io.getFonts().addFontFromMemoryTTF(this.bN("/Tahoma.ttf"), 15.0F);
        io.getFonts().build();
        this.PK.init(com.moon.client.render.DisplayCompat.getWindow(), true);
        this.PL.init(MoonClass_rx.uy().ux());
    }
}
