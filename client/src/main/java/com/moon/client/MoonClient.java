package com.moon.client;

import com.google.common.base.Splitter;
import com.moon.client.account.GuiScreen_aw;
import com.moon.client.account.MoonClass_ah;
import com.moon.client.account.MoonClass_al;
import com.moon.client.account.MoonClass_am;
import com.moon.client.command.Command;
import com.moon.client.command.CommandManager;
import com.moon.client.command.KeyboardEnum_br;
import com.moon.client.command.MoonClass_adpImpl_de;
import com.moon.client.command.MoonClass_adpImpl_df;
import com.moon.client.command.MoonClass_bo;
import com.moon.client.command.MoonClass_co;
import com.moon.client.command.MoonClass_cp;
import com.moon.client.command.MoonClass_dc;
import com.moon.client.command.PressEnum_bs;
import com.moon.client.command.SupplierImpl_dd;
import com.moon.client.command.impl.ActionCommand;
import com.moon.client.command.impl.ActionCommand2;
import com.moon.client.command.impl.ActionCommand3;
import com.moon.client.command.impl.ActionCommand4;
import com.moon.client.command.impl.ActionCommand5;
import com.moon.client.command.impl.Command_cv;
import com.moon.client.command.impl.DistanceCommand;
import com.moon.client.command.impl.DistanceCommand2;
import com.moon.client.command.impl.ModuleCommand;
import com.moon.client.command.impl.ModuleCommand2;
import com.moon.client.command.impl.ModuleCommand3;
import com.moon.client.discord.MoonClass_adm;
import com.moon.client.friend.MoonClass_gh;
import com.moon.client.hud.MoonClass_nl;
import com.moon.client.hud.MoonClass_nu;
import com.moon.client.hud.MoonClass_ol;
import com.moon.client.hud.MoonClass_ol_oq;
import com.moon.client.hud.MoonClass_oo;
import com.moon.client.hud.MoonClass_ooImpl_or;
import com.moon.client.hud.MoonClass_ooImpl_os;
import com.moon.client.hud.MoonClass_ooImpl_ot;
import com.moon.client.hud.MoonClass_ooImpl_ou;
import com.moon.client.hud.MoonClass_ov;
import com.moon.client.hud.MoonClass_pa;
import com.moon.client.hud.MoonClass_pb;
import com.moon.client.hud.RunnableImpl_nh;
import com.moon.client.hud.RunnableImpl_pd;
import com.moon.client.module.CombatEnum_gk;
import com.moon.client.module.Module;
import com.moon.client.module.ModuleManager;
import com.moon.client.module.MoonClass_go;
import com.moon.client.module.MoonClass_mn;
import com.moon.client.module.SupplierImpl_mo;
import com.moon.client.module.impl.combat.AntiBotModule;
import com.moon.client.module.impl.combat.AutoClickerModule;
import com.moon.client.module.impl.combat.CriticalsModule;
import com.moon.client.module.impl.combat.HitBoxModule;
import com.moon.client.module.impl.combat.KillAuraModule;
import com.moon.client.module.impl.combat.ReachModule;
import com.moon.client.module.impl.combat.TeamsModule;
import com.moon.client.module.impl.combat.VelocityModule;
import com.moon.client.module.impl.combat.WTapModule;
import com.moon.client.module.impl.exploit.BacktrackModule;
import com.moon.client.module.impl.exploit.BlinkModule;
import com.moon.client.module.impl.exploit.DisablerModule;
import com.moon.client.module.impl.exploit.PacketSnifferModule;
import com.moon.client.module.impl.exploit.PingSpoofModule;
import com.moon.client.module.impl.exploit.TickbaseModule;
import com.moon.client.module.impl.movement.AntiPlateModule;
import com.moon.client.module.impl.movement.AntiVoidModule;
import com.moon.client.module.impl.movement.FlightModule;
import com.moon.client.module.impl.movement.LongJumpModule;
import com.moon.client.module.impl.movement.NoJumpDelayModule;
import com.moon.client.module.impl.movement.NoSlowDownModule;
import com.moon.client.module.impl.movement.SafeWalkModule;
import com.moon.client.module.impl.movement.SpeedModule;
import com.moon.client.module.impl.movement.SpiderModule;
import com.moon.client.module.impl.movement.SprintModule;
import com.moon.client.module.impl.movement.StepModule;
import com.moon.client.module.impl.movement.TargetStrafeModule;
import com.moon.client.module.impl.player.AntiBlindModule;
import com.moon.client.module.impl.player.AntiFireballModule;
import com.moon.client.module.impl.player.AntiResourceExploitModule;
import com.moon.client.module.impl.player.AutoPlayModule;
import com.moon.client.module.impl.player.AutoRespawnModule;
import com.moon.client.module.impl.player.AutoToolModule;
import com.moon.client.module.impl.player.BedBreakerModule;
import com.moon.client.module.impl.player.ChestStealerModule;
import com.moon.client.module.impl.player.FastPlaceModule;
import com.moon.client.module.impl.player.FastUseModule;
import com.moon.client.module.impl.player.GuiMoveModule;
import com.moon.client.module.impl.player.InventoryManagerModule;
import com.moon.client.module.impl.player.MiddleClickFriendsModule;
import com.moon.client.module.impl.player.NoFallModule;
import com.moon.client.module.impl.player.NoRotateModule;
import com.moon.client.module.impl.player.PhaseModule;
import com.moon.client.module.impl.player.ScaffoldWalkModule;
import com.moon.client.module.impl.player.SessionInformationModule;
import com.moon.client.module.impl.player.SpeedMineModule;
import com.moon.client.module.impl.player.ThePitModule;
import com.moon.client.module.impl.player.TimerModule;
import com.moon.client.module.impl.visual.AnimationsModule;
import com.moon.client.module.impl.visual.CameraModule;
import com.moon.client.module.impl.visual.CapesModule;
import com.moon.client.module.impl.visual.ClickGUIModule;
import com.moon.client.module.impl.visual.CustomMinecraftModule;
import com.moon.client.module.impl.visual.ESPModule;
import com.moon.client.module.impl.visual.FullBrightModule;
import com.moon.client.module.impl.visual.GlintModule;
import com.moon.client.module.impl.visual.HUDModule;
import com.moon.client.module.impl.visual.ModelModifierModule;
import com.moon.client.module.impl.visual.NametagsModule;
import com.moon.client.module.impl.visual.PointersModule;
import com.moon.client.module.impl.visual.RenderProfilerModule;
import com.moon.client.module.impl.visual.RichPresenceModule;
import com.moon.client.module.impl.visual.StorageEspModule;
import com.moon.client.module.impl.visual.TargetHudModule;
import com.moon.client.module.impl.visual.TimeChangerModule;
import com.moon.client.module.impl.visual.TrajectoriesModule;
import com.moon.client.profiler.MoonClass_pt;
import com.moon.client.render.MoonClass_bImpl_vn;
import com.moon.client.render.MoonClass_vq;
import com.moon.client.setting.MoonClass_yk_yr;
import com.moon.client.setting.MoonClass_zb;
import com.moon.client.target.MoonClass_zl;
import com.moon.client.ui.GuiScreen_aac;
import com.moon.client.util.DiscordRpcConfig;
import com.moon.client.util.MoonClass_acq;
import com.moon.client.util.MoonClass_acz;
import com.moon.client.util.MoonClass_ado;
import com.moon.client.via.MoonClass_adq;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Executors;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.PlayerControllerMP;
import net.minecraft.client.network.OldServerPinger;
import net.minecraft.client.particle.EffectRenderer;
import net.minecraft.client.renderer.RenderGlobal;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.network.play.client.C08PacketPlayerBlockPlacement;
import net.minecraft.util.BlockPos;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.Display;
import org.tinylog.Logger;
import org.tinylog.TaggedLogger;

public class MoonClient {
    private final TaggedLogger aG = Logger.tag("client/init");

    public void ae() {
        try {
            Minecraft.getMinecraft()
                .h(
                    () -> {
                        MoonClass_ah client = MoonClass_ah.aJ();
                        try {
                            TextureManager textureManager = Minecraft.getMinecraft().getTextureManager();
                            textureManager.bindTexture(Gui.icons);
                            textureManager.bindTexture(new ResourceLocation("textures/gui/widgets.png"));
                            textureManager.bindTexture(new ResourceLocation("textures/gui/container/stats_icons.png"));
                            textureManager.bindTexture(new ResourceLocation("textures/gui/options_background.png"));
                        } catch (Throwable throwable) {
                            this.aG.error(throwable, "Failed to preload HUD textures");
                        }

                        String username = "usagi";
                        float defaultReach = 4.5F;
                        float creativeReach = 5.0F;
                        float jumpMotion = 0.42F;
                        BlockPos invalidBlockPos = new BlockPos(-1, -1, -1);
                        client.ai().info("Welcome back, " + username);
                        MoonClass_ah.aJ().username(username);

                        try {
                            client.aU(new File("Moon 4.0"));
                            client.aK(new ModuleManager());
                            client.aM(new CommandManager());
                            client.aN(new MoonClass_bo());
                            client.aQ(new MoonClass_pt());
                            client.aX(new MoonClass_al());
                            client.aX(new MoonClass_al());
                            MoonClass_am accountConfig = new MoonClass_am(client.aU().toPath());
                            client.aY(accountConfig);
                            accountConfig.load();
                            MoonClass_zb effectManager = new MoonClass_zb();
                            client.bf(effectManager);
                            effectManager.a(client.aU().toPath());
                            MoonClass_nl hudEffectHandler = new MoonClass_nl(effectManager.effects());
                            client.bg(hudEffectHandler);
                            client.aj().subscribe(hudEffectHandler);
                            ModuleManager moduleManager = client.ak();
                            moduleManager.a(new SprintModule("Sprint", "Sprint", "Description", CombatEnum_gk.MOVEMENT));
                            HUDModule hudModule = new HUDModule("HUD", "HUD", "Draws a heads up display", CombatEnum_gk.VISUAL);
                            moduleManager.a(hudModule);
                            moduleManager.a(
                                new ClickGUIModule(
                                    "ClickGUI", "Click Gui", "Displays an interface where you can change the modules settings", CombatEnum_gk.VISUAL
                                )
                            );
                            moduleManager.a(
                                new CameraModule(
                                    "Camera", "Camera", "Applies multiple changes to your game visually and performance wise", CombatEnum_gk.VISUAL
                                )
                            );
                            ESPModule espModule = new ESPModule("ESP", "ESP", "Draws an indicator to selected entity types", CombatEnum_gk.VISUAL);
                            moduleManager.a(espModule);
                            moduleManager.a(new KillAuraModule("KillAura", "Kill Aura", "Attacks entities near you", CombatEnum_gk.COMBAT));
                            moduleManager.a(
                                new BacktrackModule(
                                    "Backtrack", "Backtrack", "Abuses minecraft networking to give you a reach advantage", CombatEnum_gk.EXPLOIT
                                )
                            );
                            moduleManager.a(new BlinkModule("Blink", "Blink", "Abuses minecraft networking to give you a positioning advantage", CombatEnum_gk.EXPLOIT));
                            moduleManager.a(
                                new TickbaseModule("Tickbase", "Tickbase", "Abuses Timer balance checks to give you a reach advantage", CombatEnum_gk.EXPLOIT)
                            );
                            moduleManager.a(
                                new InventoryManagerModule(
                                    "InventoryManager", "Inventory Manager", "Manages your inventory, keeping in clean and organized", CombatEnum_gk.PLAYER
                                )
                            );
                            moduleManager.a(new ChestStealerModule("ChestStealer", "Chest Stealer", "Steals all important chest content for you", CombatEnum_gk.PLAYER));
                            moduleManager.a(new FlightModule("Flight", "Flight", "Lets you fly", CombatEnum_gk.MOVEMENT));
                            moduleManager.a(new SpeedModule("Speed", "Speed", "Make you walk faster", CombatEnum_gk.MOVEMENT));
                            moduleManager.a(new VelocityModule("Velocity", "Velocity", "Prevents you from receiving Knockback", CombatEnum_gk.COMBAT));
                            moduleManager.a(new DisablerModule("Disabler", "Disabler", "Used to disable parts of servers anti-cheats", CombatEnum_gk.EXPLOIT));
                            moduleManager.a(new ScaffoldWalkModule("ScaffoldWalk", "Scaffold Walk", "Automatically places blocks below you", CombatEnum_gk.PLAYER));
                            moduleManager.a(new NoRotateModule("NoRotate", "No Rotate", "Prevents rotation sets on setback", CombatEnum_gk.PLAYER));
                            moduleManager.a(new PingSpoofModule("PingSpoof", "Ping Spoof", "Spoofs your ping by delaying packets", CombatEnum_gk.EXPLOIT));
                            moduleManager.a(
                                new PacketSnifferModule(
                                    "PacketSniffer", "Packet Sniffer", "Allow you to print out packets sent by the server", CombatEnum_gk.EXPLOIT
                                )
                            );
                            moduleManager.a(new CustomMinecraftModule("CustomMinecraft", "Custom Minecraft", "Customizes the minecraft hud", CombatEnum_gk.VISUAL));
                            moduleManager.a(new NoSlowDownModule("NoSlowDown", "No Slowdown", "Disables slowdown from items and blocks", CombatEnum_gk.MOVEMENT));
                            moduleManager.a(new GuiMoveModule("GuiMove", "Gui Move", "Allows you to move in guis and inventories", CombatEnum_gk.PLAYER));
                            moduleManager.a(new NoFallModule("NoFall", "No Fall", "Reduces or prevents fall damage", CombatEnum_gk.PLAYER));
                            moduleManager.a(
                                new MiddleClickFriendsModule(
                                    "MiddleClickFriends",
                                    "Middle Click Friends",
                                    "Allows you to add friends by clicking the middle mouse button",
                                    CombatEnum_gk.PLAYER
                                )
                            );
                            moduleManager.a(new FastPlaceModule("FastPlace", "Fast Place", "Places blocks faster", CombatEnum_gk.PLAYER));
                            moduleManager.a(new AutoClickerModule("AutoClicker", "Auto Clicker", "Automatically clicks for you", CombatEnum_gk.COMBAT));
                            moduleManager.a(new ThePitModule("ThePit", "The Pit", "Automatically use pit-items for you", CombatEnum_gk.PLAYER));
                            moduleManager.a(new AnimationsModule("Animations", "Animations", "Changes the minecraft item animation", CombatEnum_gk.VISUAL));
                            moduleManager.a(new TimeChangerModule("TimeChanger", "Time Changer", "Changes your local world time", CombatEnum_gk.VISUAL));
                            moduleManager.a(new AutoToolModule("AutoTool", "Auto Tool", "Automatically switch tools for you", CombatEnum_gk.PLAYER));
                            moduleManager.a(new AntiBotModule("AntiBot", "Anti Bot", "Automatically detect and ignore bots", CombatEnum_gk.COMBAT));
                            moduleManager.a(new RichPresenceModule("RichPresence", "Rich Presence", "Displays a rich presence in discord", CombatEnum_gk.VISUAL));
                            moduleManager.a(new TargetHudModule("TargetHud", "Target HUD", "Displays a target hud for killaura targets", CombatEnum_gk.VISUAL));
                            moduleManager.a(
                                new RenderProfilerModule(
                                    "RenderProfiler", "Render Profiler", "Profiles the custom rendering pipeline on the CPU and GPU", CombatEnum_gk.VISUAL
                                )
                            );
                            moduleManager.a(new ReachModule("Reach", "Reach", "Modifies the client attacking reach", CombatEnum_gk.COMBAT));
                            moduleManager.a(new HitBoxModule("HitBox", "Hit Box", "Modifies the client hit-box expansion", CombatEnum_gk.COMBAT));
                            moduleManager.a(new TimerModule("Timer", "Timer", "Speeds up your game", CombatEnum_gk.PLAYER));
                            moduleManager.a(
                                new TargetStrafeModule("TargetStrafe", "Target Strafe", "Strafes around the current kill aura target", CombatEnum_gk.MOVEMENT)
                            );
                            moduleManager.a(new AntiVoidModule("AntiVoid", "Anti Void", "Prevents you from falling into the void", CombatEnum_gk.MOVEMENT));
                            moduleManager.a(new AntiPlateModule("AntiPlate", "Anti Plate", "Fly Variant", CombatEnum_gk.MOVEMENT));
                            moduleManager.a(new PointersModule("Pointers", "Pointers", "Draws out of fov pointers towards entities", CombatEnum_gk.VISUAL));
                            moduleManager.a(new LongJumpModule("LongJump", "Long Jump", "Lets you jump further", CombatEnum_gk.MOVEMENT));
                            moduleManager.a(new SpiderModule("Spider", "Spider", "Lets you climb walls", CombatEnum_gk.MOVEMENT));
                            moduleManager.a(new CriticalsModule("Criticals", "Criticals", "Allows you to do critical hits on ground", CombatEnum_gk.COMBAT));
                            moduleManager.a(
                                new AntiResourceExploitModule(
                                    "AntiResourceExploit", "Anti Resource Exploit", "Prevents the resource exploit fix from working", CombatEnum_gk.PLAYER
                                )
                            );
                            moduleManager.a(
                                new SessionInformationModule(
                                    "SessionInformation", "Session Information", "Displays information about your current session", CombatEnum_gk.PLAYER
                                )
                            );
                            moduleManager.a(
                                new WTapModule("WTap", "WTap", "Automatically sprints and un-sprints to give your target more knock-back", CombatEnum_gk.COMBAT)
                            );
                            moduleManager.a(new FullBrightModule("FullBright", "Full Bright", "Adds a night vision effect to your player", CombatEnum_gk.VISUAL));
                            moduleManager.a(new TeamsModule("Teams", "Teams", "Excludes team-mates from the KillAura", CombatEnum_gk.COMBAT));
                            moduleManager.a(new CapesModule("Capes", "Capes", "Allows you to have an own cape and one on other users", CombatEnum_gk.VISUAL));
                            moduleManager.a(new NoJumpDelayModule("NoJumpDelay", "No Jump Delay", "Removes the jump delay when holding space", CombatEnum_gk.MOVEMENT));
                            moduleManager.a(new SafeWalkModule("SafeWalk", "Safe Walk", "Makes sure you don't fall off while walking", CombatEnum_gk.MOVEMENT));
                            moduleManager.a(new AutoRespawnModule("AutoRespawn", "Auto Respawn", "Respawns you automatically", CombatEnum_gk.PLAYER));
                            moduleManager.a(new AntiBlindModule("AntiBlind", "Anti Blind", "Removes any blindness-effects", CombatEnum_gk.PLAYER));
                            moduleManager.a(new AutoPlayModule("AutoPlay", "Auto Play", "Automatically rejoins the gamemode you won/died in", CombatEnum_gk.PLAYER));
                            moduleManager.a(new FastUseModule("FastUse", "Fast Use", "Attempts to speed up eating/drinking", CombatEnum_gk.PLAYER));
                            moduleManager.a(new NametagsModule("Nametags", "Nametags", "Renders information about an entity over the entity", CombatEnum_gk.VISUAL));
                            moduleManager.a(new GlintModule("Glint", "Glint", "Allows you to customize the glint colors", CombatEnum_gk.VISUAL));
                            moduleManager.a(
                                new ModelModifierModule(
                                    "ModelModifier", "Model Modifier", "Allows you to customize your player model and others", CombatEnum_gk.VISUAL
                                )
                            );
                            moduleManager.a(
                                new TrajectoriesModule("Trajectories", "Trajectories", "Draws a path to where your projectile will go at", CombatEnum_gk.VISUAL)
                            );
                            moduleManager.a(new SpeedMineModule("SpeedMine", "Speed Mine", "Allows you to mine blocks faster", CombatEnum_gk.PLAYER));
                            moduleManager.a(new AntiFireballModule("AntiFireball", "Anti Fireball", "Automatically attacks nearby fireballs", CombatEnum_gk.PLAYER));
                            StorageEspModule storageEspModule = new StorageEspModule(
                                "StorageEsp", "Storage ESP", "Displays storage blocks through walls", CombatEnum_gk.VISUAL
                            );
                            moduleManager.a(storageEspModule);
                            moduleManager.a(new StepModule("Step", "Step", "Allows you to move up blocks faster", CombatEnum_gk.MOVEMENT));
                            moduleManager.a(
                                new BedBreakerModule(
                                    "BedBreaker",
                                    "Bed Breaker",
                                    "Breaks beds for you. Only for Watchdog and other bad anticheats right now!",
                                    CombatEnum_gk.PLAYER
                                )
                            );
                            moduleManager.a(new PhaseModule("Phase", "Phase", "Allows you to phase through blocks", CombatEnum_gk.PLAYER));
                            MoonClass_nu espCoordinator = new MoonClass_nu(espModule, storageEspModule);
                            MoonClass_ah.aJ().aj().subscribe(espCoordinator);
                            MoonClass_ah.aJ().be(espCoordinator);
                            List hudOverlays = hudModule.tA_2;
                            MoonClass_ooImpl_or arraylistElement = new MoonClass_ooImpl_or();
                            hudModule.pA(arraylistElement);
                            hudOverlays.add(arraylistElement);
                            hudOverlays.add(new MoonClass_ooImpl_ou());
                            hudOverlays.add(new MoonClass_ooImpl_ot());
                            hudOverlays.add(new MoonClass_ooImpl_os());

                            for (MoonClass_oo overlay : (Iterable<MoonClass_oo>)(Object)hudOverlays) {
                                client.aj().subscribe(overlay);
                            }

                            File hudDir = new File(client.aU(), "hud");
                            if (!hudDir.exists()) {
                                hudDir.mkdirs();
                            }

                            List hudWidgets = hudModule.tz;
                            hudWidgets.add(new MoonClass_ol_oq("pit-event-tracker", hudModule));

                            for (MoonClass_ol widget : (Iterable<MoonClass_ol>)(Object)hudWidgets) {
                                widget.f(hudDir);
                                client.aj().subscribe(widget);
                            }

                            client.aj().subscribe(new MoonClass_ov(hudWidgets, hudModule));

                            for (Module module : moduleManager.ee().values()) {
                                module.yA();
                                MoonClass_ah.aJ().aN().a(module);
                            }

                            for (Module settingModule : moduleManager.ee().values()) {
                                List settings = settingModule.getSettings();
                                MoonClass_yk_yr arraylistColorSetting = MoonClass_yk_yr.bo("individual-module-color")
                                    .c("Arraylist Color", -1)
                                    .g(new SupplierImpl_mo(hudModule))
                                    .e(new MoonClass_mn(hudModule, arraylistElement))
                                    .yM();
                                settings.add(arraylistColorSetting);
                            }

                            client.ba(
                                MoonClass_adm.a(
                                    DiscordRpcConfig.builder()
                                        .state(new MoonClass_adpImpl_df())
                                        .description(new MoonClass_adpImpl_de())
                                        .bigImage(MoonClass_ado.a("backdrop", new SupplierImpl_dd()))
                                        .applicationId(1148897201188249600L)
                                        .autoRefresh(true)
                                        .refreshInterval(2000)
                                        .build()
                                )
                            );
                            MoonClass_vq renderManager = new MoonClass_vq();
                            client.aZ(renderManager);
                            renderManager.a(client.aU(), true);
                            client.aL(new MoonClass_go(client.aU().toPath()));
                            ClickGUIModule clickGuiModule = moduleManager.f(ClickGUIModule.class);
                            if (!client.aL().a(moduleManager.ee())) {
                                MoonClass_ah.aJ().ai().info("Applying default settings on first launch!");
                                clickGuiModule.key(54);
                                clickGuiModule.ei(KeyboardEnum_br.KEYBOARD);
                                clickGuiModule.ej(PressEnum_bs.PRESS);
                                Module defaultHudModule = moduleManager.f(HUDModule.class);
                                defaultHudModule.r(true);
                            }

                            if (clickGuiModule.qn() == null) {
                                clickGuiModule.qn(new GuiScreen_aac());
                                clickGuiModule.qn().init();
                            }

                            Map commandMap = client.aM().cd();
                            client.aj().subscribe(new MoonClass_co(commandMap));
                            client.aj().subscribe(new MoonClass_cp(commandMap));
                            client.aM().a(new ModuleCommand("bind", "Used to bind modules to a key on your keyboard or mouse.", new String[]{"b"}));
                            client.aM().a(new ModuleCommand3("toggle", "Used to toggle a given module", new String[]{"t"}));
                            client.aM().a(new ActionCommand("config", "Used to create and load configs.", new String[]{"c", "conf"}));
                            client.aM().a(new ActionCommand2("friend", "Used to add and remove friends.", new String[]{"f"}));
                            client.aM().a(new ActionCommand5("target", "Used to add and remove targets.", new String[0]));
                            client.aM().a(new ModuleCommand2("hide", "Used to hide and un-hide modules", new String[0]));
                            client.aM().a(new DistanceCommand2("vclip", "Vertically teleports you", new String[0]));
                            client.aM().a(new DistanceCommand("hclip", "Horizontally teleports you", new String[0]));
                            client.aM().a(new ActionCommand4("script", "Used to load and enable scripts.", new String[]{"s"}));
                            client.aM().a(new Command_cv("ign", "Copies the current ign to your clipboard", new String[0]));
                            client.aM().a(new ActionCommand3("profiler", "Dumps or resets the render profiler", new String[]{"prof"}));

                            for (Command command : (Iterable<Command>)(Object)commandMap.values()) {
                                command.bT();
                            }

                            for (Command registeredCommand : (Iterable<Command>)(Object)new ArrayList(commandMap.values())) {
                                for (String alias : registeredCommand.getBY()) {
                                    commandMap.put(alias, registeredCommand);
                                }
                            }

                            MoonClass_dc commandStore = new MoonClass_dc();
                            client.aR(commandStore);
                            commandStore.f(client.aU());
                            RenderGlobal.locationMoonPhasesPng = new ResourceLocation("textures/environment/moon_phases.png");
                            MoonClass_gh friendManager = new MoonClass_gh();
                            client.aS(friendManager);
                            client.aj().subscribe(friendManager);
                            friendManager.f(client.aU());
                            RenderGlobal.locationCloudsPng = new ResourceLocation("textures/environment/clouds.png");
                            MoonClass_zl targetManager = new MoonClass_zl();
                            client.aT(targetManager);
                            targetManager.f(client.aU());
                            RenderGlobal.locationEndSkyPng = new ResourceLocation("textures/environment/end_sky.png");
                            client.bc(new MoonClass_pb());
                            client.aj().subscribe(new MoonClass_pa());
                            MoonClass_bImpl_vn renderPipeline = new MoonClass_bImpl_vn();
                            renderPipeline.init();
                            client.bh(renderPipeline);
                            client.aj().subscribe(renderPipeline);
                            client.aV(Executors.newFixedThreadPool(4));
                            EffectRenderer.particleTextures = new ResourceLocation("textures/particle/particles.png");
                            client.aQ().init();
                            client.aj().subscribe(client.aQ());
                            client.aj().subscribe(new MoonClass_acz());
                            client.aW(new MoonClass_acq());
                            client.aj().subscribe(client.aW());
                            MoonClass_adq.getAbp().init(Minecraft.getMinecraft().mcDataDir);
                            client.ai().info("Finished initialization");
                            Display.setTitle("Moon Client");
                            client.bb(new GuiScreen_aw());
                            client.aj().subscribe(client.bb());
                            OldServerPinger.PING_RESPONSE_SPLITTER = Splitter.on('\u0000').limit(6);
                            RunnableImpl_nh occlusionCuller = new RunnableImpl_nh();
                            new Thread(new RunnableImpl_pd(occlusionCuller), "Occlusion Culler").start();
                            EntityLivingBase.atP = jumpMotion;
                            PlayerControllerMP.ajA = defaultReach;
                            PlayerControllerMP.ajB = creativeReach;
                            C08PacketPlayerBlockPlacement.field_179726_a = invalidBlockPos;
                        } catch (Throwable initError) {
                            this.aG.error(initError);
                        }
                    }
                );
        } catch (Throwable startupError) {
            this.aG.error(startupError);
        }
    }
}
