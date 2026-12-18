package com.moon.client.module.impl.player;

import com.moon.client.account.MoonClass_ah;
import com.moon.client.account.MoonClass_aj;
import com.moon.client.account.MoonClass_aq;
import com.moon.client.account.MoonClass_ar;
import com.moon.client.event.impl.GuiConnectingConnectEvent;
import com.moon.client.event.impl.MinecraftRunTickEvent4;
import com.moon.client.event.impl.NetHandlerPlayClientEvent;
import com.moon.client.event.impl.niRenderEvent;
import com.moon.client.event.impl.nnEvent;
import com.moon.client.hud.MoonClass_nl;
import com.moon.client.hud.MoonClass_nm;
import com.moon.client.hud.MoonClass_op;
import com.moon.client.hud.MoonClass_pa;
import com.moon.client.hud.MoonClass_pm;
import com.moon.client.hud.Notification;
import com.moon.client.hud.SuccessEnum_pc;
import com.moon.client.module.CombatEnum_gk;
import com.moon.client.module.Module;
import com.moon.client.module.MoonClass_mg;
import com.moon.client.module.MoonClass_mh;
import com.moon.client.module.WrappedSessionMeta;
import com.moon.client.module.impl.visual.ClickGUIModule;
import com.moon.client.module.impl.visual.HUDModule;
import com.moon.client.profiler.MoonClass_pr;
import com.moon.client.render.GlyphMetrics;
import com.moon.client.render.MoonClass_sjImpl_sq;
import com.moon.client.render.MoonClass_sjImpl_sv;
import com.moon.client.render.MoonClass_un;
import com.moon.client.render.RectangleEnum_sk;
import com.moon.client.render.RobotoMediumEnum_uq;
import com.moon.client.setting.MoonClass_yk_yp;
import com.moon.client.setting.MoonClass_yk_yq;
import com.moon.client.setting.MoonClass_yk_yr;
import com.moon.client.setting.MoonClass_yk_yt;
import com.moon.client.setting.MoonClass_yk_yy;
import com.moon.client.util.Color_acm;
import com.moon.client.util.MoonClass_acf;
import com.moon.client.util.MoonClass_ach;
import com.moon.client.util.MoonClass_acv;
import com.moon.client.via.MoonClass_qd;
import com.moon.client.via.MoonClass_qg;
import com.moon.events.priority.Priority;
import com.moon.events.subscription.Subscribe;
import java.awt.Color;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardOpenOption;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import net.minecraft.client.gui.GuiChat;
import net.minecraft.client.gui.ServerListEntryNormal;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.network.play.server.S02PacketChat;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Tuple;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.Display;

public class SessionInformationModule extends Module {
    private static final MoonClass_pm nq = MoonClass_pr.av("Session information");
    private final Map<String, MoonClass_mg> nr = new HashMap<>();
    private final MoonClass_yk_yy ns = MoonClass_yk_yy.bD("servers")
        .k("Detection types", "hypixel.net")
        .bE("Make sure this equals the server you are on!")
        .d(server -> this.iN())
        .zh();
    private final MoonClass_yk_yp nt = MoonClass_yk_yp.bj("auto-detect-server").b("Auto detect server", true).yK();
    private final MoonClass_yk_yt nu = MoonClass_yk_yt.br("render-scale").a("Render scale", 1.0F, 0.25F, 4.0F, 0.1F).yS();
    protected final MoonClass_yk_yp nv = MoonClass_yk_yp.bj("colorful").b("Colorful background", false).yK();
    protected final MoonClass_yk_yp nw = MoonClass_yk_yp.bj("low-alpha-text").b("Low alpha text", false).yK();
    private final MoonClass_yk_yp nx = MoonClass_yk_yp.bj("sync-with-module-list").b("Sync with module-list", true).yK();
    private final MoonClass_yk_yr ny = MoonClass_yk_yr.bo("color").c("Color", Color.RED.getRGB()).yM();
    private final MoonClass_yk_yq nz = MoonClass_yk_yq.bl("open-servers")
        .bm("Open server directory")
        .d(
            (oldValue, newValue) -> {
                File sessionDir = this.iN();

                try {
                    MoonClass_ach.n(sessionDir);
                } catch (IOException exception) {
                    MoonClass_ah.aJ()
                        .bc()
                        .a(Notification.builder().title("Session Information").message("Failed to open session information directory").type(SuccessEnum_pc.ERROR).duration(2000L).build());
                }
            }
        )
        .yL();
    private final MoonClass_yk_yq nA = MoonClass_yk_yq.bl("reload-detections").bm("Reload detections").d((oldValue, newValue) -> {
        this.nr.forEach((server, detectionEntry) -> detectionEntry.jL());
        MoonClass_ah.aJ().bc().a(Notification.builder().title("Session Information").message("Reloaded all detection entries").type(SuccessEnum_pc.SUCCESS).duration(2000L).build());
    }).yL();
    private final MoonClass_yk_yt nB = MoonClass_yk_yt.br("x").a("X", 0.0F, 0.0F, 100000.0F, 1.0F).i(() -> false).yS();
    private final MoonClass_yk_yt nC = MoonClass_yk_yt.br("y").a("Y", 0.0F, 0.0F, 100000.0F, 1.0F).i(() -> false).yS();
    private final ExecutorService nD = Executors.newSingleThreadExecutor();
    private final Map<ServerData, MoonClass_mh> nE = new HashMap<>();
    private MoonClass_qg nF;
    private MoonClass_qg nG;
    private MoonClass_qg nH;
    private MoonClass_qg nI;
    private MoonClass_qg nJ;
    private final MoonClass_nm nK = new MoonClass_nm();
    private static final float nL = 7.75F;
    private static final float nM = 6.25F;
    private static final float nN = 6.0F;
    private ClickGUIModule nO;
    private MoonClass_nl nP;
    private HUDModule moduleHud;
    private float nQ;
    private float nR;
    private boolean dragging;
    private int kills;
    private int deaths;
    private int nS;
    private int nT;
    private long nU;
    private long playTime;
    private long nV;
    private String nW = "0s";
    private boolean nX = true;
    private float width;
    private float height;
    private final List<WrappedSessionMeta> nY = List.of(
        WrappedSessionMeta.builder().icon("\uf889").message(() -> this.kills + " kills").offset(2.0F).build(),
        WrappedSessionMeta.builder().icon("\uf89a").message(() -> this.deaths + " deaths").offset(2.0F).build(),
        WrappedSessionMeta.builder().icon("\ue8b5").message(() -> this.nW).offset(2.0F).build()
    );

    public SessionInformationModule(String name, String displayName, String description, CombatEnum_gk category) {
        super(name, displayName, description, category);
        this.iN();
        Thread tickerThread = new Thread(() -> {
            while (true) {
                this.nK.C(com.moon.client.render.DisplayCompat.getEffectiveMode().getFrequency());
                this.nX = true;
            }
        }, "Moon Notification Ticker");
        tickerThread.start();
    }

    @Subscribe(priority = Priority.LOWEST)
    public void a(nnEvent event) {
        try (MoonClass_pr.Inner_a profilerScope = nq.sr()) {
            String serverIp = "Singleplayer";
            boolean useUnknownIcon = true;
            ResourceLocation serverIcon = null;
            if (eb.getCurrentServerData() != null) {
                MoonClass_mh serverIconEntry = this.nE.computeIfAbsent(eb.getCurrentServerData(), MoonClass_mh::new);
                if (serverIconEntry.isPn()) {
                    serverIcon = serverIconEntry.getPk();
                    useUnknownIcon = false;
                }

                serverIp = eb.getCurrentServerData().serverIP;
            }

            if (useUnknownIcon) {
                serverIcon = ServerListEntryNormal.UNKNOWN_SERVER;
            }

            Tuple mousePos = this.iP();
            int mouseX = (Integer)mousePos.getFirst();
            int mouseY = (Integer)mousePos.getSecond();
            boolean hovered = this.a(mouseX, mouseY, this.nB.value(), this.nC.value(), this.width * this.nu.value(), this.height * this.nu.value());
            if (!Mouse.isButtonDown(0)) {
                this.dragging = false;
            }

            if ((hovered || this.dragging) && Mouse.isButtonDown(0) && eb.currentScreen instanceof GuiChat) {
                if (!this.dragging) {
                    this.nQ = this.nB.value() - mouseX;
                    this.nR = this.nC.value() - mouseY;
                    this.dragging = true;
                }

                this.nB.d(mouseX + this.nQ);
                this.nC.d(mouseY + this.nR);
                this.nP.getVR().ua(true);
                this.nP.getVS().pJ();
                this.nX = true;
            }

            if (this.nF != null && this.nG != null && this.nH != null && this.nI != null) {
                MoonClass_qd.e(this.nu.value(), this.nu.value(), 1.0F);
                GlStateManager.enableBlend();
                this.nF.render();
                this.nG.render();
                this.nH.render();
                eb.getTextureManager().bindTexture(serverIcon);
                this.nI.render();
                GlStateManager.bindTexture(0);
                MoonClass_qd.sI();
            }

            if (this.nX) {
                MoonClass_un iconFont = MoonClass_ah.aJ().aP().a(RobotoMediumEnum_uq.MATERIAL_SYMBOLS_OUTLINED_REGULAR);
                if (this.nO == null) {
                    this.nO = MoonClass_ah.aJ().ak().f(ClickGUIModule.class);
                }

                if (this.nP == null) {
                    this.nP = MoonClass_ah.aJ().bg();
                }

                float scale = this.nu.value();
                float scaledX = this.nB.value() * 1.0F / scale;
                float scaledY = this.nC.value() * 1.0F / scale;
                float iconX = scaledX + 6.0F;
                float iconY = scaledY + 6.0F;
                float iconSize = 16.566668F;
                float titleWidth = MoonClass_pa.AM.a("§lSession Information", 7.75F);
                this.width = titleWidth + 12.0F + 4.0F + iconSize;
                this.height = iconSize * 4.0F + 12.0F + 6.0F;
                if (this.nF != null) {
                    this.nF.Dq().rV();
                }

                if (this.nG != null) {
                    this.nG.Dq().rV();
                }

                if (this.nH != null) {
                    this.nH.Dq().rV();
                }

                if (this.nI != null) {
                    this.nI.Dq().rV();
                }

                if (this.nJ != null) {
                    this.nJ.Dq().rV();
                }

                this.nF = MoonClass_qg.tf().b(RectangleEnum_sk.ROUNDED_RECTANGLE).tj().tl().tm();
                this.nJ = MoonClass_qg.tf().b(RectangleEnum_sk.ROUNDED_RECTANGLE).tj().tl().tm();
                this.nH = MoonClass_qg.tf().b(RectangleEnum_sk.MSDF).b(iconFont).tj().tl().tm();
                this.nG = MoonClass_qg.tf().b(RectangleEnum_sk.MSDF).tj().tl().b(MoonClass_pa.AM).tm();
                this.nI = MoonClass_qg.tf().b(RectangleEnum_sk.TEXTURE_ROUND).tj().tl().tm();
                byte textColor = -1;
                this.nF
                    .a(
                        MoonClass_sjImpl_sq.a(
                            scaledX, scaledY, this.width, this.height, 8.0F, new Color_acm(Color.BLACK.getRGB()).cs(this.nP.pr() ? 0.275F : 0.4F).getRGB()
                        )
                    );
                this.nJ.a(MoonClass_sjImpl_sq.a(scaledX - 0.45F, scaledY - 0.45F, this.width + 0.9F, this.height + 0.9F, 8.5F, Color.BLACK.getRGB()));
                MoonClass_pa.AM
                    .a(
                        this.nG,
                        "Session Information",
                        7.75F,
                        scaledX + 6.0F + iconSize + 4.0F,
                        scaledY + 6.0F + iconSize / 2.0F - MoonClass_pa.AM.M(7.75F) / 2.0F + 0.5F,
                        textColor,
                        true,
                        false,
                        0.0F
                    );
                this.nI.a(MoonClass_sjImpl_sv.a(iconX, iconY, iconX + iconSize, iconY + iconSize, 0.0F, 0.0F, 1.0F, 1.0F, 4.5F, -1));
                float rowY = iconY + iconSize + 2.0F;

                for (WrappedSessionMeta entry : this.nY) {
                    String entryText = entry.message().get();
                    String entryIcon = entry.icon();
                    float iconOffset = entry.offset();
                    GlyphMetrics glyphMetrics = iconFont.aq(entryIcon.codePointAt(0));
                    float glyphWidth = glyphMetrics == null ? 0.0F : glyphMetrics.advance() * 9.0F;
                    float glyphHeight = glyphMetrics == null ? 0.0F : (glyphMetrics.height() + 0.64F) * 9.0F;
                    MoonClass_pa.AM.c(this.nG, entryText, 6.25F, scaledX + 6.0F + iconSize + 4.0F, rowY + 5.5F, textColor);
                    iconFont.c(this.nH, entryIcon, 9.0F, scaledX + 6.0F + iconSize / 2.0F - glyphWidth / 2.0F, rowY + iconSize / 2.0F - glyphHeight / 4.0F - iconOffset, -2236963);
                    this.nF.a(MoonClass_sjImpl_sq.a(scaledX + 6.0F, rowY, iconSize, iconSize, 4.5F, 1073741824));
                    rowY += iconSize + 2.0F;
                }

                this.nX = false;
            }
        }
    }

    @Subscribe(priority = Priority.LOWEST)
    public void a(niRenderEvent event) {
        if (this.nJ != null) {
            MoonClass_qd.e(this.nu.value(), this.nu.value(), 1.0F);
            this.nJ.render();
            MoonClass_qd.sI();
        }
    }

    @Subscribe
    public void a(GuiConnectingConnectEvent event) {
        this.kills = 0;
        this.deaths = 0;
        this.nV = 0L;
        this.playTime = 0L;
    }

    @Subscribe
    public void b(MinecraftRunTickEvent4 event) {
        ServerData serverData = eb.getCurrentServerData();
        if (this.nt.value()) {
            for (String configuredServer : this.ns.getPr()) {
                if (serverData != null && serverData.serverIP.contains(configuredServer)) {
                    this.ns.d(configuredServer);
                    break;
                }
            }
        }

        if (System.currentTimeMillis() - this.nU >= 1000L && eb.thePlayer != null) {
            this.nV += 1000L;
            MoonClass_aj sessionManager = MoonClass_ah.aJ().bd();
            if (sessionManager != null && serverData != null) {
                MoonClass_aq accountData = sessionManager.data();
                Map<String, MoonClass_ar> sessionsMap = accountData.sessions();
                MoonClass_ar serverSession = sessionsMap.computeIfAbsent(serverData.serverIP, serverKey -> new MoonClass_ar());
                this.kills = serverSession.kills();
                this.deaths = serverSession.deaths();
                this.playTime = serverSession.playTime();
                String selectedServer = this.ns.value();
                if (serverData.serverIP.contains(selectedServer)) {
                    this.kills = this.kills + this.nS;
                    this.deaths = this.deaths + this.nT;
                    this.playTime = this.playTime + this.nV;
                }

                serverSession.kills(this.kills);
                serverSession.deaths(this.deaths);
                serverSession.playTime(this.playTime);
                this.nS = 0;
                this.nT = 0;
                this.nV = 0L;
                this.nD.submit(() -> MoonClass_ah.aJ().aY().a(MoonClass_ah.aJ().aX().getAccounts()));
            } else if (serverData != null) {
                this.kills = this.kills + this.nS;
                this.deaths = this.deaths + this.nT;
                this.playTime = this.playTime + this.nV;
                this.nS = 0;
                this.nT = 0;
                this.nV = 0L;
            }

            LocalDateTime endTime = LocalDateTime.ofInstant(Instant.ofEpochMilli(this.playTime), ZoneId.systemDefault());
            LocalDateTime epochTime = LocalDateTime.ofInstant(Instant.ofEpochMilli(0L), ZoneId.systemDefault());
            String formattedPlayTime = "";
            long years = ChronoUnit.YEARS.between(epochTime, endTime);
            long months = ChronoUnit.MONTHS.between(epochTime, endTime) - years * 12L;
            long days = ChronoUnit.DAYS.between(epochTime, endTime) - years * 365L - months * 30L;
            long hours = ChronoUnit.HOURS.between(epochTime, endTime) - days * 24L - months * 720L - years * 8760L;
            long minutes = ChronoUnit.MINUTES.between(epochTime, endTime) - hours * 60L - days * 1440L - months * 43200L - years * 525600L;
            long seconds = ChronoUnit.SECONDS.between(epochTime, endTime) - minutes * 60L - hours * 3600L - days * 86400L - months * 2592000L - years * 31536000L;
            if (years > 0L) {
                formattedPlayTime = formattedPlayTime + years + "y ";
            }

            if (months > 0L) {
                formattedPlayTime = formattedPlayTime + months + "mo ";
            }

            if (days > 0L) {
                formattedPlayTime = formattedPlayTime + days + "d ";
            }

            if (hours > 0L) {
                formattedPlayTime = formattedPlayTime + hours + "h ";
            }

            if (minutes > 0L) {
                formattedPlayTime = formattedPlayTime + minutes + "m ";
            }

            if (seconds > 0L) {
                formattedPlayTime = formattedPlayTime + seconds + "s";
            }

            if (formattedPlayTime.isEmpty()) {
                formattedPlayTime = "0s";
            }

            this.nW = formattedPlayTime;
            this.nU = System.currentTimeMillis();
        }
    }

    @Subscribe
    public void a(NetHandlerPlayClientEvent event) {
        if (event.dD() instanceof S02PacketChat chatPacket && (chatPacket.getType() == 0 || chatPacket.getType() == 1)) {
            this.ai(chatPacket.getChatComponent().getUnformattedText());
        }
    }

    private void ai(String chatText) {
        String serverName = this.ns.value();
        MoonClass_mg detectionRules = this.nr.get(serverName);
        if (detectionRules != null && eb.thePlayer != null) {
            String playerName = eb.thePlayer.getName();
            boolean matchedKill = detectionRules.getPf().stream().filter(rawPattern -> !rawPattern.isEmpty()).map(pattern -> pattern.replaceAll("%p", playerName)).anyMatch(chatText::contains);
            boolean matchedDeath = detectionRules.getPg().stream().filter(rawPattern2 -> !rawPattern2.isEmpty()).map(pattern2 -> pattern2.replaceAll("%p", playerName)).anyMatch(chatText::contains);
            if (matchedKill) {
                this.nS++;
            }

            if (matchedDeath) {
                this.nT++;
            }
        }
    }

    private File iN() {
        File baseDir = MoonClass_ah.aJ().aU();
        File sessionDir = new File(baseDir, "session");
        if (!sessionDir.exists()) {
            sessionDir.mkdirs();
        }

        for (String server : this.ns.getPr()) {
            File serverDir = new File(sessionDir, server);
            if (!serverDir.exists()) {
                serverDir.mkdirs();
            }

            File killsFile = new File(serverDir, "kills.txt");
            File deathsFile = new File(serverDir, "deaths.txt");
            boolean isHypixel = server.contains("hypixel.net");
            if (isHypixel) {
                try {
                    List deathTemplates = List.of(
                        "%p was", "%p fell into", "%p lost a", "%p drank", "%p be shot", "%p be snowballed", "%p be sent to", "%p be killed", "%p be shot"
                    );
                    List killTemplates = List.of("by %p.", "by %p. FINAL KILL!");
                    if (!killsFile.exists()) {
                        Files.write(
                            killsFile.toPath(),
                            String.join(System.lineSeparator(), killTemplates).getBytes(),
                            StandardOpenOption.CREATE,
                            StandardOpenOption.WRITE,
                            StandardOpenOption.TRUNCATE_EXISTING
                        );
                    }

                    if (!deathsFile.exists()) {
                        Files.write(
                            deathsFile.toPath(),
                            String.join(System.lineSeparator(), deathTemplates).getBytes(),
                            StandardOpenOption.CREATE,
                            StandardOpenOption.WRITE,
                            StandardOpenOption.TRUNCATE_EXISTING
                        );
                    }
                } catch (IOException hypixelException) {
                    MoonClass_ah.aJ()
                        .bc()
                        .a(
                            Notification.builder()
                                .title("Session Information")
                                .message("Failed to create kills and deaths templates for " + server)
                                .type(SuccessEnum_pc.ERROR)
                                .duration(2000L)
                                .build()
                        );
                }
            } else {
                try {
                    if (!killsFile.exists()) {
                        killsFile.createNewFile();
                    }

                    if (!deathsFile.exists()) {
                        deathsFile.createNewFile();
                    }
                } catch (IOException createException) {
                    MoonClass_ah.aJ()
                        .bc()
                        .a(
                            Notification.builder()
                                .title("Session Information")
                                .message("Failed to create kills and deaths templates for " + server)
                                .type(SuccessEnum_pc.ERROR)
                                .duration(2000L)
                                .build()
                        );
                }
            }

            MoonClass_mg detectionEntry = this.nr.computeIfAbsent(server, serverKey -> new MoonClass_mg());
            detectionEntry.h(killsFile);
            detectionEntry.i(deathsFile);
        }

        return sessionDir;
    }

    private boolean a(int mouseX, int mouseY, float rectX, float rectY, float rectWidth, float rectHeight) {
        return mouseX >= rectX && mouseX <= rectX + rectWidth && mouseY >= rectY && mouseY <= rectY + rectHeight;
    }

    private int color() {
        this.iO();
        return this.nx.value() ? this.a(0.0F, this.moduleHud, HUDModule.SyncType.SYNC, MoonClass_op.qV(), MoonClass_op.qW()) : this.ny.value();
    }

    private void iO() {
        if (this.moduleHud == null || this.nP == null) {
            this.moduleHud = MoonClass_ah.aJ().ak().f(HUDModule.class);
            this.nP = MoonClass_ah.aJ().bg();
        }
    }

    private Tuple<Integer, Integer> iP() {
        int mouseX = Mouse.getY();
        int mouseY = Display.getHeight() - Mouse.getButtonCount();
        float scaleFactor = MoonClass_acv.getAaf().getScaleFactor();
        mouseX = (int)(mouseX / scaleFactor);
        mouseY = (int)(mouseY / scaleFactor);
        return new Tuple<>(mouseX, mouseY);
    }

    private int a(float offset, HUDModule hudModule, HUDModule.SyncType syncType, int primaryColor, int secondaryColor) {
        return this.a(offset, 4500.0, hudModule, syncType, primaryColor, secondaryColor);
    }

    private int a(float offset, double duration, HUDModule hudModule, HUDModule.SyncType syncType, int primaryColor, int secondaryColor) {
        int modeOrdinal = syncType.ordinal();
        if (syncType == HUDModule.SyncType.SYNC) {
            primaryColor = MoonClass_op.qV();
            secondaryColor = MoonClass_op.qW();
            modeOrdinal = MoonClass_op.qX().ordinal() + 1;
        }

        int resultColor = -1;
        long currentTime = System.currentTimeMillis();
        switch (modeOrdinal) {
            case 2:
                long twoColorPeriod = (long)(1.5 * duration);
                int[] twoColorPalette = new int[]{primaryColor, secondaryColor, primaryColor, secondaryColor, primaryColor, secondaryColor, primaryColor};
                resultColor = MoonClass_acf.a(twoColorPalette, (float)((currentTime + (int)offset * -100L) % twoColorPeriod) / ((float)twoColorPeriod / 2.0F));
                break;
            case 3:
                long fadePeriod = (long)(1.5 * duration);
                int darkerColor = new Color(primaryColor).darker().darker().getRGB();
                int[] fadePalette = new int[]{primaryColor, darkerColor, primaryColor, darkerColor, primaryColor, darkerColor, primaryColor};
                resultColor = MoonClass_acf.a(fadePalette, (float)((currentTime + (int)offset * -100L) % fadePeriod) / ((float)fadePeriod / 2.0F));
                break;
            default:
                return primaryColor;
        }

        return resultColor;
    }
}
