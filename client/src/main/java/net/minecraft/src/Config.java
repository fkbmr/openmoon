package net.minecraft.src;

import com.moon.client.util.Shell32UrlOpener;
import java.awt.Dimension;
import java.awt.image.BufferedImage;
import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.reflect.Array;
import java.net.URI;
import java.nio.ByteBuffer;
import java.nio.IntBuffer;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.StringTokenizer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.imageio.ImageIO;
import net.minecraft.client.LoadingScreenRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GLAllocation;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderGlobal;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.resources.DefaultResourcePack;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.resources.IResource;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.client.resources.IResourcePack;
import net.minecraft.client.resources.ResourcePackRepository;
import net.minecraft.client.resources.model.ModelManager;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.util.BlockPos;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.FrameTimer;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.optifine.DynamicLights;
import net.optifine.GlErrors;
import net.optifine.VersionCheckThread;
import net.optifine.config.GlVersion;
import net.optifine.gui.GuiMessage;
import net.optifine.shaders.Shaders;
import net.optifine.util.DisplayModeComparator;
import net.optifine.util.PropertiesOrdered;
import net.optifine.util.TimedEvent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.LWJGLException;
import org.lwjgl.Sys;
import org.lwjgl.opengl.Display;
import org.lwjgl.opengl.DisplayMode;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL30;
import org.lwjgl.opengl.GLContext;

public class Config {
    public static final String OF_NAME = "OptiFine";
    public static final String MC_VERSION = "1.8.9";
    public static final String OF_EDITION = "HD_U";
    public static final String OF_RELEASE = "M5";
    public static final String VERSION = "OptiFine_1.8.9_HD_U_M5";
    private static String build = null;
    private static String newRelease = null;
    private static boolean notify64BitJava = false;
    public static String openGlVersion = null;
    public static String openGlRenderer = null;
    public static String openGlVendor = null;
    public static String[] openGlExtensions = null;
    public static GlVersion glVersion = null;
    public static GlVersion glslVersion = null;
    public static int minecraftVersionInt = -1;
    public static boolean fancyFogAvailable = false;
    public static boolean occlusionAvailable = false;
    private static GameSettings gameSettings = null;
    private static final Minecraft minecraft = Minecraft.getMinecraft();
    private static boolean initialized = false;
    private static Thread minecraftThread = null;
    private static DisplayMode desktopDisplayMode = null;
    private static DisplayMode[] displayModes = null;
    private static int antialiasingLevel = 0;
    private static int availableProcessors = 0;
    public static boolean zoomMode = false;
    public static boolean zoomSmoothCamera = false;
    private static int texturePackClouds = 0;
    public static boolean waterOpacityChanged = false;
    private static boolean fullscreenModeChecked = false;
    private static boolean desktopModeChecked = false;
    private static DefaultResourcePack defaultResourcePackLazy = null;
    public static final Float DEF_ALPHA_FUNC_LEVEL = 0.1F;
    private static final Logger LOGGER = LogManager.getLogger();
    public static final boolean logDetail = System.getProperty("log.detail", "false").equals("true");
    private static String mcDebugLast = null;
    private static int fpsMinLast = 0;
    public static float renderPartialTicks;

    public static String getVersion() {
        return "OptiFine_1.8.9_HD_U_M5";
    }

    public static String getVersionDebug() {
        StringBuilder var0 = new StringBuilder(32);
        if (isConnectedTexturesFancy()) {
            var0.append("DL: ");
            var0.append(DynamicLights.getCount());
            var0.append(", ");
        }

        var0.append("OptiFine_1.8.9_HD_U_M5");
        String var1 = Shaders.getShaderPackName();
        if (var1 != null) {
            var0.append(", ");
            var0.append(var1);
        }

        return var0.toString();
    }

    public static void initGameSettings(GameSettings var0) {
        if (gameSettings == null) {
            gameSettings = var0;
            desktopDisplayMode = com.moon.client.render.DisplayCompat.getEffectiveMode();
            startVersionCheckThread();
        }
    }

    public static void initDisplay() {
        checkInitialized();
        checkDisplayMode();
        minecraftThread = Thread.currentThread();
        updateThreadPriorities();
        Shaders.startup(Minecraft.getMinecraft());
    }

    public static void checkInitialized() {
        if (!initialized && Display.isCreated()) {
            initialized = true;
            checkOpenGlCaps();
            updateAvailableProcessors();
        }
    }

    private static void checkOpenGlCaps() {
        log("");
        log(getVersion());
        log("Build: " + getBuild());
        log("OS: " + System.getProperty("os.name") + " (" + System.getProperty("os.arch") + ") version " + System.getProperty("os.version"));
        log("Java: " + System.getProperty("java.version") + ", " + System.getProperty("java.vendor"));
        log("VM: " + System.getProperty("java.vm.name") + " (" + System.getProperty("java.vm.info") + "), " + System.getProperty("java.vm.vendor"));
        log("LWJGL: " + Sys.getVersion());
        openGlVersion = GL11.glGetString(7938);
        openGlRenderer = GL11.glGetString(7937);
        openGlVendor = GL11.glGetString(7936);
        log("OpenGL: " + openGlRenderer + ", version " + openGlVersion + ", " + openGlVendor);
        log("OpenGL Version: " + getOpenGlVersionString());
        if (!com.moon.client.render.DisplayCompat.getCapabilities().OpenGL12) {
            log("OpenGL Mipmap levels: Not available (GL12.GL_TEXTURE_MAX_LEVEL)");
        }

        fancyFogAvailable = com.moon.client.render.DisplayCompat.getCapabilities().GL_NV_fog_distance;
        if (!fancyFogAvailable) {
            log("OpenGL Fancy fog: Not available (GL_NV_fog_distance)");
        }

        occlusionAvailable = com.moon.client.render.DisplayCompat.getCapabilities().GL_ARB_occlusion_query;
        if (!occlusionAvailable) {
            log("OpenGL Occlussion culling: Not available (GL_ARB_occlusion_query)");
        }
    }

    public static String getBuild() {
        if (build == null) {
            try {
                InputStream var0 = Config.class.getResourceAsStream("/buildof.txt");
                if (var0 == null) {
                    return null;
                }

                build = readLines(var0)[0];
            } catch (Exception var1) {
                error(var1.getClass().getName() + ": " + var1.getMessage());
                build = "";
            }
        }

        return build;
    }

    public static boolean isRenderRegions() {
        return fancyFogAvailable;
    }

    public static boolean isSmoothFps() {
        return occlusionAvailable;
    }

    public static int getMinecraftVersionInt() {
        if (minecraftVersionInt < 0) {
            String[] var0 = tokenize("1.8.9", ".");
            int var1 = 0;
            if (var0.length > 0) {
                var1 += 10000 * parseInt(var0[0], 0);
            }

            if (var0.length > 1) {
                var1 += 100 * parseInt(var0[1], 0);
            }

            if (var0.length > 2) {
                var1 += parseInt(var0[2], 0);
            }

            minecraftVersionInt = var1;
        }

        return minecraftVersionInt;
    }

    public static String getOpenGlVersionString() {
        GlVersion var0 = getGlVersion();
        return var0.getMajor() + "." + var0.getMinor() + "." + var0.getRelease();
    }

    private static GlVersion getGlVersionLwjgl() {
        return com.moon.client.render.DisplayCompat.getCapabilities().OpenGL44
            ? new GlVersion(4, 4)
            : (
                com.moon.client.render.DisplayCompat.getCapabilities().OpenGL43
                    ? new GlVersion(4, 3)
                    : (
                        com.moon.client.render.DisplayCompat.getCapabilities().OpenGL42
                            ? new GlVersion(4, 2)
                            : (
                                com.moon.client.render.DisplayCompat.getCapabilities().OpenGL41
                                    ? new GlVersion(4, 1)
                                    : (
                                        com.moon.client.render.DisplayCompat.getCapabilities().OpenGL40
                                            ? new GlVersion(4, 0)
                                            : (
                                                com.moon.client.render.DisplayCompat.getCapabilities().OpenGL33
                                                    ? new GlVersion(3, 3)
                                                    : (
                                                        com.moon.client.render.DisplayCompat.getCapabilities().OpenGL32
                                                            ? new GlVersion(3, 2)
                                                            : (
                                                                com.moon.client.render.DisplayCompat.getCapabilities().OpenGL31
                                                                    ? new GlVersion(3, 1)
                                                                    : (
                                                                        com.moon.client.render.DisplayCompat.getCapabilities().OpenGL30
                                                                            ? new GlVersion(3, 0)
                                                                            : (
                                                                                com.moon.client.render.DisplayCompat.getCapabilities().OpenGL21
                                                                                    ? new GlVersion(2, 1)
                                                                                    : (
                                                                                        com.moon.client.render.DisplayCompat.getCapabilities().OpenGL20
                                                                                            ? new GlVersion(2, 0)
                                                                                            : (
                                                                                                com.moon.client.render.DisplayCompat.getCapabilities().OpenGL15
                                                                                                    ? new GlVersion(1, 5)
                                                                                                    : (
                                                                                                        com.moon.client.render.DisplayCompat.getCapabilities().OpenGL14
                                                                                                            ? new GlVersion(1, 4)
                                                                                                            : (
                                                                                                                com.moon.client.render.DisplayCompat.getCapabilities().OpenGL13
                                                                                                                    ? new GlVersion(1, 3)
                                                                                                                    : (
                                                                                                                        com.moon.client.render.DisplayCompat.getCapabilities().OpenGL12
                                                                                                                            ? new GlVersion(1, 2)
                                                                                                                            : (
                                                                                                                                com.moon.client.render.DisplayCompat.getCapabilities().OpenGL11
                                                                                                                                    ? new GlVersion(1, 1)
                                                                                                                                    : new GlVersion(1, 0)
                                                                                                                            )
                                                                                                                    )
                                                                                                            )
                                                                                                    )
                                                                                            )
                                                                                    )
                                                                            )
                                                                    )
                                                            )
                                                    )
                                            )
                                    )
                            )
                    )
            );
    }

    public static GlVersion getGlVersion() {
        if (glVersion == null) {
            String var0 = GL11.glGetString(7938);
            glVersion = parseGlVersion(var0, null);
            if (glVersion == null) {
                glVersion = getGlVersionLwjgl();
            }

            if (glVersion == null) {
                glVersion = new GlVersion(1, 0);
            }
        }

        return glVersion;
    }

    public static GlVersion getGlslVersion() {
        if (glslVersion == null) {
            String var0 = GL11.glGetString(35724);
            glslVersion = parseGlVersion(var0, null);
            if (glslVersion == null) {
                glslVersion = new GlVersion(1, 10);
            }
        }

        return glslVersion;
    }

    public static GlVersion parseGlVersion(String var0, GlVersion var1) {
        try {
            if (var0 == null) {
                return var1;
            }

            Pattern var2 = Pattern.compile("([0-9]+)\\.([0-9]+)(\\.([0-9]+))?(.+)?");
            Matcher var3 = var2.matcher(var0);
            if (!var3.matches()) {
                return var1;
            }

            int var4 = Integer.parseInt(var3.group(1));
            int var5 = Integer.parseInt(var3.group(2));
            int var6 = var3.group(4) != null ? Integer.parseInt(var3.group(4)) : 0;
            String var7 = var3.group(5);
            return new GlVersion(var4, var5, var6, var7);
        } catch (Exception var8) {
            var8.printStackTrace();
            return var1;
        }
    }

    public static String[] getOpenGlExtensions() {
        if (openGlExtensions == null) {
            openGlExtensions = detectOpenGlExtensions();
        }

        return openGlExtensions;
    }

    private static String[] detectOpenGlExtensions() {
        try {
            GlVersion var0 = getGlVersion();
            if (var0.getMajor() >= 3) {
                int var1 = GL11.glGetInteger(33309);
                if (var1 > 0) {
                    String[] var2 = new String[var1];

                    for (int var3 = 0; var3 < var1; var3++) {
                        var2[var3] = GL30.glGetStringi(7939, var3);
                    }

                    return var2;
                }
            }
        } catch (Exception var5) {
            var5.printStackTrace();
        }

        try {
            String var6 = GL11.glGetString(7939);
            return var6.split(" ");
        } catch (Exception var4) {
            var4.printStackTrace();
            return new String[0];
        }
    }

    public static void updateThreadPriorities() {
        startVersionCheckThread();
        byte var0 = 8;
        if (isCustomGuis()) {
            if (isCustomSky()) {
                minecraftThread.setPriority(10);
                setThreadPriority("Server thread", 1);
            } else {
                minecraftThread.setPriority(5);
                setThreadPriority("Server thread", 5);
            }
        } else {
            minecraftThread.setPriority(10);
            setThreadPriority("Server thread", 5);
        }
    }

    private static void setThreadPriority(String var0, int var1) {
        try {
            ThreadGroup var2 = Thread.currentThread().getThreadGroup();
            if (var2 == null) {
                return;
            }

            int var3 = (var2.activeCount() + 10) * 2;
            Thread[] var4 = new Thread[var3];
            var2.enumerate(var4, false);

            for (Thread var8 : var4) {
                if (var8 != null && var8.getName().startsWith(var0)) {
                    var8.setPriority(var1);
                }
            }
        } catch (Throwable var9) {
            error(var9.getClass().getName() + ": " + var9.getMessage());
        }
    }

    public static boolean isMinecraftThread() {
        return Thread.currentThread() == minecraftThread;
    }

    private static void updateAvailableProcessors() {
        VersionCheckThread var0 = new VersionCheckThread();
        var0.start();
    }

    public static boolean isDynamicLightsFast() {
        return gameSettings.mipmapLevels > 0;
    }

    public static int getAntialiasingLevel() {
        return gameSettings.mipmapLevels;
    }

    public static int getMipmapType() {
        switch (gameSettings.ofMipmapType) {
            case 2:
                if (isAntialiasingConfigured()) {
                    return 9985;
                }

                return 9986;
            case 3:
                if (isAntialiasingConfigured()) {
                    return 9987;
                }

                return 9986;
            default:
                return 9986;
        }
    }

    public static boolean isUseAlphaFunc() {
        float var0 = getAlphaFuncLevel();
        return var0 > DEF_ALPHA_FUNC_LEVEL + 1.0E-5F;
    }

    public static float getAlphaFuncLevel() {
        return DEF_ALPHA_FUNC_LEVEL;
    }

    public static boolean isAnisotropicFiltering() {
        return isRenderRegions() && gameSettings.ofFogType == 2;
    }

    public static boolean isMipmaps() {
        return gameSettings.ofFogType == 1;
    }

    public static boolean isTimeDefault() {
        return gameSettings.ofFogType == 3;
    }

    public static boolean isFogOff() {
        return gameSettings.ofFogType != 3;
    }

    public static float getFogStart() {
        return gameSettings.ofFogStart;
    }

    public static void dbg(String var0) {
        if (logDetail) {
            LOGGER.info("[OptiFine] " + var0);
        }
    }

    public static void warn(String var0) {
        LOGGER.info("[OptiFine] " + var0);
    }

    public static void error(String var0) {
        LOGGER.warn("[OptiFine] " + var0);
    }

    public static void detail(String var0) {
        LOGGER.error("[OptiFine] " + var0);
    }

    public static void log(String var0) {
        warn(var0);
    }

    public static int getAvailableProcessors() {
        return gameSettings.ofChunkUpdates;
    }

    public static boolean isFancyFogAvailable() {
        return gameSettings.ofChunkUpdatesDynamic;
    }

    public static boolean isFogFancy() {
        return gameSettings.ofRain == 0 ? gameSettings.fancyGraphics : gameSettings.ofRain == 2;
    }

    public static boolean isFogOn() {
        return gameSettings.ofRain == 3;
    }

    public static boolean isCloudsOff() {
        return gameSettings.ofClouds != 0
            ? gameSettings.ofClouds == 2
            : (
                isShowGlErrors() && !Shaders.shaderPackClouds.isOff()
                    ? Shaders.shaderPackClouds.isFast()
                    : (texturePackClouds != 0 ? texturePackClouds == 2 : gameSettings.fancyGraphics)
            );
    }

    public static boolean isCloudsFancy() {
        return gameSettings.ofClouds != 0
            ? gameSettings.ofClouds == 3
            : (isShowGlErrors() && !Shaders.shaderPackClouds.isOff() ? Shaders.shaderPackClouds.isFancy() : texturePackClouds == 3);
    }

    public static void updateTexturePackClouds() {
        texturePackClouds = 0;
        IResourceManager var0 = getResourceManager();
        if (var0 != null) {
            try {
                InputStream var1 = var0.getResource(new ResourceLocation("mcpatcher/color.properties")).getInputStream();
                if (var1 == null) {
                    return;
                }

                PropertiesOrdered var2 = new PropertiesOrdered();
                var2.load(var1);
                var1.close();
                String var3 = var2.getProperty("clouds");
                if (var3 == null) {
                    return;
                }

                warn("Texture pack clouds: " + var3);
                var3 = var3.toLowerCase();
                if (var3.equals("fast")) {
                    texturePackClouds = 1;
                }

                if (var3.equals("fancy")) {
                    texturePackClouds = 2;
                }

                if (var3.equals("off")) {
                    texturePackClouds = 3;
                }
            } catch (Exception var4) {
            }
        }
    }

    public static ModelManager getModelManager() {
        return minecraft.getRenderItem().modelManager;
    }

    public static boolean isMultiTexture() {
        return gameSettings.ofTrees == 0 ? gameSettings.fancyGraphics : gameSettings.ofTrees != 1;
    }

    public static boolean isRainOff() {
        return gameSettings.ofTrees == 4;
    }

    public static boolean isRainFancy() {
        return gameSettings.ofTrees == 0 ? !gameSettings.fancyGraphics : gameSettings.ofTrees == 4;
    }

    public static boolean isIntegratedServerRunning() {
        return gameSettings.ofDroppedItems == 0 ? gameSettings.fancyGraphics : gameSettings.ofDroppedItems == 2;
    }

    public static int limit(int var0, int var1, int var2) {
        return var0 < var1 ? var1 : Math.min(var0, var2);
    }

    public static float limit(float var0, float var1, float var2) {
        return var0 < var1 ? var1 : Math.min(var0, var2);
    }

    public static double limit(double var0, double var2, double var4) {
        return var0 < var2 ? var2 : Math.min(var0, var4);
    }

    public static float limitTo1(float var0) {
        return var0 < 0.0F ? 0.0F : Math.min(var0, 1.0F);
    }

    public static boolean isTreesSmart() {
        return gameSettings.ofAnimatedWater != 2;
    }

    public static boolean isAnimatedWater() {
        return gameSettings.ofAnimatedWater == 1;
    }

    public static boolean isOcclusionAvailable() {
        return gameSettings.ofAnimatedPortal;
    }

    public static boolean isGeneratedWater() {
        return gameSettings.ofAnimatedLava != 2;
    }

    public static boolean isAnimatedLava() {
        return gameSettings.ofAnimatedLava == 1;
    }

    public static boolean isShaders() {
        return gameSettings.ofAnimatedFire;
    }

    public static boolean isNotify64BitJava() {
        return gameSettings.ofAnimatedRedstone;
    }

    public static boolean isConnectedModels() {
        return gameSettings.ofAnimatedExplosion;
    }

    public static boolean isDynamicUpdates() {
        return gameSettings.ofAnimatedFlame;
    }

    public static boolean isAnimatedPortal() {
        return gameSettings.ofAnimatedSmoke;
    }

    public static boolean isAnimatedFire() {
        return gameSettings.ofVoidParticles;
    }

    public static boolean isAnimatedRedstone() {
        return gameSettings.ofWaterParticles;
    }

    public static boolean isAnimatedExplosion() {
        return gameSettings.ofRainSplash;
    }

    public static boolean isAnimatedFlame() {
        return gameSettings.ofPortalParticles;
    }

    public static boolean isAnimatedSmoke() {
        return gameSettings.ofPotionParticles;
    }

    public static boolean isVoidParticles() {
        return gameSettings.ofFireworkParticles;
    }

    public static float getAmbientOcclusionLevel() {
        return isShowGlErrors() && Shaders.aoLevel >= 0.0F ? Shaders.aoLevel : gameSettings.ofAoLevel;
    }

    public static String listToString(List var0) {
        return listToString(var0, ", ");
    }

    public static String listToString(List var0, String var1) {
        if (var0 == null) {
            return "";
        }

        StringBuilder var2 = new StringBuilder(var0.size() * 5);

        for (int var3 = 0; var3 < var0.size(); var3++) {
            Object var4 = var0.get(var3);
            if (var3 > 0) {
                var2.append(var1);
            }

            var2.append(var4);
        }

        return var2.toString();
    }

    public static String arrayToString(Object[] var0) {
        return arrayToString(var0, ", ");
    }

    public static String arrayToString(Object[] var0, String var1) {
        if (var0 == null) {
            return "";
        }

        StringBuilder var2 = new StringBuilder(var0.length * 5);

        for (int var3 = 0; var3 < var0.length; var3++) {
            Object var4 = var0[var3];
            if (var3 > 0) {
                var2.append(var1);
            }

            var2.append(var4);
        }

        return var2.toString();
    }

    public static String arrayToString(int[] var0) {
        return arrayToString(var0, ", ");
    }

    public static String arrayToString(int[] var0, String var1) {
        if (var0 == null) {
            return "";
        }

        StringBuilder var2 = new StringBuilder(var0.length * 5);

        for (int var3 = 0; var3 < var0.length; var3++) {
            int var4 = var0[var3];
            if (var3 > 0) {
                var2.append(var1);
            }

            var2.append(var4);
        }

        return var2.toString();
    }

    public static String arrayToString(float[] var0) {
        return arrayToString(var0, ", ");
    }

    public static String arrayToString(float[] var0, String var1) {
        if (var0 == null) {
            return "";
        }

        StringBuilder var2 = new StringBuilder(var0.length * 5);

        for (int var3 = 0; var3 < var0.length; var3++) {
            float var4 = var0[var3];
            if (var3 > 0) {
                var2.append(var1);
            }

            var2.append(var4);
        }

        return var2.toString();
    }

    public static Minecraft getMinecraft() {
        return minecraft;
    }

    public static TextureManager getTextureManager() {
        return minecraft.getTextureManager();
    }

    public static IResourceManager getResourceManager() {
        return minecraft.getResourceManager();
    }

    public static InputStream getResourceStream(ResourceLocation var0) throws IOException {
        return getResourceStream(minecraft.getResourceManager(), var0);
    }

    public static InputStream getResourceStream(IResourceManager var0, ResourceLocation location) throws IOException {
        IResource var2 = var0.getResource(location);
        return var2 == null ? null : var2.getInputStream();
    }

    public static IResource getResource(ResourceLocation var0) throws IOException {
        return minecraft.getResourceManager().getResource(var0);
    }

    public static boolean isFromDefaultResourcePack(ResourceLocation var0) {
        if (var0 == null) {
            return false;
        }

        IResourcePack var1 = getDefiningResourcePack(var0);
        return var1 != null;
    }

    public static boolean hasResource(IResourceManager var0, ResourceLocation var1) {
        try {
            IResource var2 = var0.getResource(var1);
            return var2 != null;
        } catch (IOException var3) {
            return false;
        }
    }

    public static IResourcePack[] getResourcePacks() {
        ResourcePackRepository var0 = minecraft.getResourcePackRepository();
        List var1 = var0.getRepositoryEntries();
        ArrayList var2 = new ArrayList();

        for (ResourcePackRepository.Entry var4 : (Iterable<ResourcePackRepository.Entry>)(Object)var1) {
            var2.add(var4.getResourcePack());
        }

        if (var0.getResourcePackInstance() != null) {
            var2.add(var0.getResourcePackInstance());
        }

        return (IResourcePack[])var2.toArray(new IResourcePack[0]);
    }

    public static String getResourcePackNames() {
        if (minecraft.getResourcePackRepository() == null) {
            return "";
        }

        IResourcePack[] var0 = getResourcePacks();
        if (var0.length == 0) {
            return getDefaultResourcePack().getPackName();
        }

        String[] var1 = new String[var0.length];

        for (int var2 = 0; var2 < var0.length; var2++) {
            var1[var2] = var0[var2].getPackName();
        }

        return arrayToString(var1);
    }

    public static DefaultResourcePack getDefaultResourcePack() {
        if (defaultResourcePackLazy == null) {
            Minecraft var0 = Minecraft.getMinecraft();
            defaultResourcePackLazy = var0.mcDefaultResourcePack;
            if (defaultResourcePackLazy == null) {
                ResourcePackRepository var1 = var0.getResourcePackRepository();
                if (var1 != null) {
                    defaultResourcePackLazy = (DefaultResourcePack)var1.rprDefaultResourcePack;
                }
            }
        }

        return defaultResourcePackLazy;
    }

    public static boolean hasResource(ResourceLocation var0) {
        IResourcePack var1 = getDefiningResourcePack(var0);
        return var1 == getDefaultResourcePack();
    }

    public static IResourcePack getDefiningResourcePack(ResourceLocation var0) {
        ResourcePackRepository var1 = minecraft.getResourcePackRepository();
        IResourcePack var2 = var1.getResourcePackInstance();
        if (var2 != null && var2.resourceExists(var0)) {
            return var2;
        }

        List var3 = var1.repositoryEntries;

        for (int var4 = var3.size() - 1; var4 >= 0; var4--) {
            ResourcePackRepository.Entry var5 = (ResourcePackRepository.Entry)var3.get(var4);
            IResourcePack var6 = var5.getResourcePack();
            if (var6.resourceExists(var0)) {
                return var6;
            }
        }

        return getDefaultResourcePack().resourceExists(var0) ? getDefaultResourcePack() : null;
    }

    public static RenderGlobal getRenderGlobal() {
        return minecraft.renderGlobal;
    }

    public static boolean isGeneratedLava() {
        return gameSettings.ofBetterGrass != 3;
    }

    public static boolean isBetterGrass() {
        return gameSettings.ofBetterGrass == 2;
    }

    public static boolean isWaterParticles() {
        return gameSettings.ofWeather;
    }

    public static boolean isRainSplash() {
        return gameSettings.ofSky;
    }

    public static boolean isPortalParticles() {
        return gameSettings.ofSunMoon;
    }

    public static boolean isQuadsToTriangles() {
        return isPortalParticles() && (!isShowGlErrors() || Shaders.isUnderwaterOverlay());
    }

    public static boolean isDynamicHandLight() {
        return isPortalParticles() && (!isShowGlErrors() || Shaders.isSun());
    }

    public static boolean isSunTexture() {
        return (!isShowGlErrors() || Shaders.isMoon()) && (gameSettings.ofVignette == 0 ? gameSettings.fancyGraphics : gameSettings.ofVignette == 2);
    }

    public static boolean isPotionParticles() {
        return gameSettings.ofStars;
    }

    public static void sleep(long var0) {
        try {
            Thread.sleep(var0);
        } catch (InterruptedException var3) {
            var3.printStackTrace();
        }
    }

    public static boolean isBetterGrassFancy() {
        return gameSettings.ofTime == 1;
    }

    public static boolean isCustomEntityModels() {
        return gameSettings.ofTime == 0;
    }

    public static boolean isTimeDayOnly() {
        return gameSettings.ofTime == 2;
    }

    public static boolean isFireworkParticles() {
        return gameSettings.ofClearWater;
    }

    public static int getMipmapLevels() {
        return gameSettings.ofAfLevel;
    }

    public static boolean isSingleProcessor() {
        return getMipmapLevels() > 1;
    }

    public static int getAnisotropicFilterLevel() {
        return antialiasingLevel;
    }

    public static boolean isCustomItems() {
        return getAnisotropicFilterLevel() > 0;
    }

    public static boolean isVignetteEnabled() {
        return getGameSettings().ofAaLevel > 0;
    }

    public static boolean isAntialiasingConfigured() {
        return getMipmapLevels() > 1 || getAnisotropicFilterLevel() > 0;
    }

    public static boolean between(int var0, int var1, int var2) {
        return var0 >= var1 && var0 <= var2;
    }

    public static boolean between(float var0, float var1, float var2) {
        return var0 >= var1 && var0 <= var2;
    }

    public static boolean isWeatherEnabled() {
        return gameSettings.ofDrippingWaterLava;
    }

    public static boolean isSkyEnabled() {
        return gameSettings.ofBetterSnow;
    }

    public static Dimension getFullscreenDimension() {
        if (desktopDisplayMode == null) {
            return null;
        }

        if (gameSettings == null) {
            return new Dimension(desktopDisplayMode.getWidth(), desktopDisplayMode.getHeight());
        }

        String var0 = gameSettings.ofFullscreenMode;
        if (var0.equals("Default")) {
            return new Dimension(desktopDisplayMode.getWidth(), desktopDisplayMode.getHeight());
        }

        String[] var1 = tokenize(var0, " x");
        return var1.length < 2
            ? new Dimension(desktopDisplayMode.getWidth(), desktopDisplayMode.getHeight())
            : new Dimension(parseInt(var1[0], -1), parseInt(var1[1], -1));
    }

    public static int parseInt(String input, int min) {
        try {
            if (input == null) {
                return min;
            }

            input = input.trim();
            return Integer.parseInt(input);
        } catch (NumberFormatException var3) {
            return min;
        }
    }

    public static float parseFloat(String var0, float str) {
        try {
            if (var0 == null) {
                return str;
            }

            var0 = var0.trim();
            return Float.parseFloat(var0);
        } catch (NumberFormatException var3) {
            return str;
        }
    }

    public static boolean parseBoolean(String input, boolean var1) {
        try {
            if (input == null) {
                return var1;
            }

            input = input.trim();
            return Boolean.parseBoolean(input);
        } catch (NumberFormatException var3) {
            return var1;
        }
    }

    public static Boolean parseBoolean(String input, Boolean var1) {
        try {
            if (input == null) {
                return var1;
            }

            input = input.trim().toLowerCase();
            return input.equals("true") ? Boolean.TRUE : (input.equals("false") ? Boolean.FALSE : var1);
        } catch (NumberFormatException var3) {
            return var1;
        }
    }

    public static String[] tokenize(String var0, String var1) {
        StringTokenizer var2 = new StringTokenizer(var0, var1);
        ArrayList var3 = new ArrayList();

        while (var2.hasMoreTokens()) {
            String var4 = var2.nextToken();
            var3.add(var4);
        }

        return (String[])var3.toArray(new String[0]);
    }

    public static DisplayMode getDesktopDisplayMode() {
        return desktopDisplayMode;
    }

    public static DisplayMode[] getDisplayModes() {
        if (displayModes == null) {
            try {
                DisplayMode[] var0 = Display.getAvailableDisplayModes();
                Set var1 = getDisplayModeDimensions(var0);
                ArrayList var2 = new ArrayList();

                for (Dimension var4 : (Iterable<Dimension>)(Object)var1) {
                    DisplayMode[] var5 = getDisplayModes(var0, var4);
                    DisplayMode var6 = getDisplayMode(var5, desktopDisplayMode);
                    if (var6 != null) {
                        var2.add(var6);
                    }
                }

                DisplayMode[] var8 = (DisplayMode[])var2.toArray(new DisplayMode[0]);
                Arrays.sort(var8, new DisplayModeComparator());
                return var8;
            } catch (Exception var7) {
                var7.printStackTrace();
                displayModes = new DisplayMode[]{desktopDisplayMode};
            }
        }

        return displayModes;
    }

    public static DisplayMode getLargestDisplayMode() {
        DisplayMode[] var0 = getDisplayModes();
        if (var0 != null && var0.length >= 1) {
            DisplayMode var1 = var0[var0.length - 1];
            return desktopDisplayMode.getWidth() > var1.getWidth()
                ? desktopDisplayMode
                : (desktopDisplayMode.getWidth() == var1.getWidth() && desktopDisplayMode.getHeight() > var1.getHeight() ? desktopDisplayMode : var1);
        } else {
            return desktopDisplayMode;
        }
    }

    private static Set<Dimension> getDisplayModeDimensions(DisplayMode[] var0) {
        HashSet var1 = new HashSet();

        for (DisplayMode var5 : var0) {
            Dimension var6 = new Dimension(var5.getWidth(), var5.getHeight());
            var1.add(var6);
        }

        return var1;
    }

    private static DisplayMode[] getDisplayModes(DisplayMode[] var0, Dimension var1) {
        ArrayList var2 = new ArrayList();

        for (DisplayMode var6 : var0) {
            if (var6.getWidth() == var1.getWidth() && var6.getHeight() == var1.getHeight()) {
                var2.add(var6);
            }
        }

        return (DisplayMode[])var2.toArray(new DisplayMode[0]);
    }

    private static DisplayMode getDisplayMode(DisplayMode[] var0, DisplayMode var1) {
        if (var1 != null) {
            for (DisplayMode var5 : var0) {
                if (var5.getBitsPerPixel() == var1.getBitsPerPixel() && var5.getFrequency() == var1.getFrequency()) {
                    return var5;
                }
            }
        }

        if (var0.length == 0) {
            return null;
        }

        Arrays.sort(var0, new DisplayModeComparator());
        return var0[var0.length - 1];
    }

    public static String[] getDisplayModeNames() {
        DisplayMode[] var0 = getDisplayModes();
        String[] var1 = new String[var0.length];

        for (int var2 = 0; var2 < var0.length; var2++) {
            DisplayMode var3 = var0[var2];
            String var4 = var3.getWidth() + "x" + var3.getHeight();
            var1[var2] = var4;
        }

        return var1;
    }

    public static DisplayMode getDisplayMode(Dimension var0) throws LWJGLException {
        DisplayMode[] var1 = getDisplayModes();

        for (DisplayMode var5 : var1) {
            if (var5.getWidth() == var0.width && var5.getHeight() == var0.height) {
                return var5;
            }
        }

        return desktopDisplayMode;
    }

    public static boolean isSunMoonEnabled() {
        return gameSettings.ofAnimatedTerrain;
    }

    public static boolean isStarsEnabled() {
        return gameSettings.ofAnimatedTextures;
    }

    public static boolean isClearWater() {
        return gameSettings.ofSwampColors;
    }

    public static boolean isDrippingWaterLava() {
        return gameSettings.ofRandomEntities;
    }

    public static void checkGlError(String var0) {
        int var1 = GlStateManager.glGetError();
        if (var1 != 0 && GlErrors.isEnabled(var1)) {
            String var2 = getGlErrorString(var1);
            String var3 = String.format("OpenGL error: %s (%s), at: %s", var1, var2, var0);
            detail(var3);
            if (isAlternateBlocks() && TimedEvent.isActive("ShowGlError", 10000L)) {
                String var4 = I18n.format("of.message.openglError", var1, var2);
                minecraft.ingameGUI.getChatGUI().printChatMessage(new ChatComponentText(var4));
            }
        }
    }

    public static boolean isBetterSnow() {
        return gameSettings.ofSmoothBiomes;
    }

    public static boolean isAnimatedTerrain() {
        return gameSettings.ofCustomColors;
    }

    public static boolean isAnimatedTextures() {
        return gameSettings.ofCustomSky;
    }

    public static boolean isSwampColors() {
        return gameSettings.ofCustomFonts;
    }

    public static boolean isRandomEntities() {
        return gameSettings.ofShowCapes;
    }

    public static boolean isTimeNightOnly() {
        return gameSettings.ofConnectedTextures != 3;
    }

    public static boolean isSmoothBiomes() {
        return gameSettings.ofNaturalTextures;
    }

    public static boolean isCustomColors() {
        return gameSettings.ofEmissiveTextures;
    }

    public static boolean isConnectedTextures() {
        return gameSettings.ofConnectedTextures == 2;
    }

    public static boolean isTreesFancy() {
        return gameSettings.ofTranslucentBlocks == 0 ? gameSettings.fancyGraphics : gameSettings.ofTranslucentBlocks == 2;
    }

    public static boolean isShowGlErrors() {
        return Shaders.shaderPackLoaded;
    }

    public static String[] readLines(File var0) throws IOException {
        FileInputStream var1 = new FileInputStream(var0);
        return readLines(var1);
    }

    public static String[] readLines(InputStream var0) throws IOException {
        ArrayList var1 = new ArrayList();
        InputStreamReader var2 = new InputStreamReader(var0, StandardCharsets.US_ASCII);
        BufferedReader var3 = new BufferedReader(var2);

        while (true) {
            String var4 = var3.readLine();
            if (var4 == null) {
                return (String[])var1.toArray(new String[0]);
            }

            var1.add(var4);
        }
    }

    public static String readFile(File inFile) throws IOException {
        FileInputStream var1 = new FileInputStream(inFile);
        return readInputStream(var1, "ASCII");
    }

    public static String readInputStream(InputStream var0) throws IOException {
        return readInputStream(var0, "ASCII");
    }

    public static String readInputStream(InputStream var0, String var1) throws IOException {
        InputStreamReader var2 = new InputStreamReader(var0, var1);
        BufferedReader var3 = new BufferedReader(var2);
        StringBuilder var4 = new StringBuilder();

        while (true) {
            String var5 = var3.readLine();
            if (var5 == null) {
                return var4.toString();
            }

            var4.append(var5);
            var4.append("\n");
        }
    }

    public static byte[] readAll(InputStream var0) throws IOException {
        ByteArrayOutputStream var1 = new ByteArrayOutputStream();
        byte[] var2 = new byte[1024];

        while (true) {
            int var3 = var0.read(var2);
            if (var3 < 0) {
                var0.close();
                return var1.toByteArray();
            }

            var1.write(var2, 0, var3);
        }
    }

    public static GameSettings getGameSettings() {
        return gameSettings;
    }

    public static String getNewRelease() {
        return newRelease;
    }

    public static void setNewRelease(String var0) {
        newRelease = var0;
    }

    public static int compareRelease(String var0, String var1) {
        String[] var2 = splitRelease(var0);
        String[] var3 = splitRelease(var1);
        String var4 = var2[0];
        String var5 = var3[0];
        if (!var4.equals(var5)) {
            return var4.compareTo(var5);
        }

        int var6 = parseInt(var2[1], -1);
        int var7 = parseInt(var3[1], -1);
        if (var6 != var7) {
            return var6 - var7;
        }

        String var8 = var2[2];
        String var9 = var3[2];
        if (!var8.equals(var9)) {
            if (var8.isEmpty()) {
                return 1;
            }

            if (var9.isEmpty()) {
                return -1;
            }
        }

        return var8.compareTo(var9);
    }

    private static String[] splitRelease(String var0) {
        if (var0 != null && var0.length() > 0) {
            Pattern var1 = Pattern.compile("([A-Z])([0-9]+)(.*)");
            Matcher var2 = var1.matcher(var0);
            if (!var2.matches()) {
                return new String[]{"", "", ""};
            }

            String var3 = normalize(var2.group(1));
            String var4 = normalize(var2.group(2));
            String var5 = normalize(var2.group(3));
            return new String[]{var3, var4, var5};
        } else {
            return new String[]{"", "", ""};
        }
    }

    public static int intHash(int var0) {
        var0 = var0 ^ 61 ^ var0 >> 16;
        var0 += var0 << 3;
        var0 ^= var0 >> 4;
        var0 *= 668265261;
        return var0 ^ var0 >> 15;
    }

    public static int getRandom(BlockPos var0, int rand) {
        int var2 = intHash(rand + 37);
        var2 = intHash(var2 + var0.getX());
        var2 = intHash(var2 + var0.getZ());
        return intHash(var2 + var0.getY());
    }

    public static int getScreenshotSize() {
        return availableProcessors;
    }

    public static void startVersionCheckThread() {
        availableProcessors = Runtime.getRuntime().availableProcessors();
    }

    public static boolean isCustomGuis() {
        return getScreenshotSize() <= 1;
    }

    public static boolean isCustomSky() {
        return gameSettings.ofSmoothWorld;
    }

    public static boolean isCustomFonts() {
        return gameSettings.ofLazyChunkLoading;
    }

    public static boolean isShowCapes() {
        return gameSettings.ofDynamicFov;
    }

    public static boolean isNaturalTextures() {
        return gameSettings.ofAlternateBlocks;
    }

    public static int getChunkViewDistance() {
        return gameSettings == null ? 10 : gameSettings.renderDistanceChunks;
    }

    public static boolean equals(Object var0, Object var1) {
        return Objects.equals(var0, var1);
    }

    public static boolean equalsOne(Object var0, Object[] var1) {
        if (var1 != null) {
            for (Object var5 : var1) {
                if (equals(var0, var5)) {
                    return true;
                }
            }
        }

        return false;
    }

    public static boolean equalsOne(int var0, int[] var1) {
        for (int var5 : var1) {
            if (var5 == var0) {
                return true;
            }
        }

        return false;
    }

    public static boolean isSameOne(Object var0, Object[] var1) {
        if (var1 != null) {
            for (Object var5 : var1) {
                if (var0 == var5) {
                    return true;
                }
            }
        }

        return false;
    }

    public static String normalize(String var0) {
        return var0 == null ? "" : var0;
    }

    private static ByteBuffer readIconImage(InputStream var0) throws IOException {
        BufferedImage var1 = ImageIO.read(var0);
        int[] var2 = var1.getRGB(0, 0, var1.getWidth(), var1.getHeight(), null, 0, var1.getWidth());
        ByteBuffer var3 = ByteBuffer.allocate(4 * var2.length);

        for (int var7 : var2) {
            var3.putInt(var7 << 8 | var7 >> 24 & 0xFF);
        }

        var3.flip();
        return var3;
    }

    public static void checkDisplayMode() {
        try {
            if (minecraft.isJava64bit()) {
                if (fullscreenModeChecked) {
                    return;
                }

                fullscreenModeChecked = true;
                desktopModeChecked = false;
                DisplayMode var0 = Display.getDesktopDisplayMode();
                Dimension var1 = getFullscreenDimension();
                if (var1 == null) {
                    return;
                }

                if (var0.getWidth() == var1.width && var0.getHeight() == var1.height) {
                    return;
                }

                DisplayMode var2 = getDisplayMode(var1);
                if (var2 == null) {
                    return;
                }

                Display.setDisplayMode(var2);
                minecraft.displayWidth = Display.getDesktopDisplayMode().getWidth();
                minecraft.displayHeight = Display.getDesktopDisplayMode().getHeight();
                if (minecraft.displayWidth <= 0) {
                    minecraft.displayWidth = 1;
                }

                if (minecraft.displayHeight <= 0) {
                    minecraft.displayHeight = 1;
                }

                if (minecraft.currentScreen != null) {
                    ScaledResolution var3 = new ScaledResolution(minecraft);
                    int var4 = var3.getScaledWidth();
                    int var5 = var3.getScaledHeight();
                    minecraft.currentScreen.setWorldAndResolution(minecraft, var4, var5);
                }

                updateFramebufferSize();
                Display.update(true);
                minecraft.gameSettings.updateVSync();
                GlStateManager.enableLighting();
            } else {
                if (desktopModeChecked) {
                    return;
                }

                desktopModeChecked = true;
                fullscreenModeChecked = false;
                minecraft.gameSettings.updateVSync();
                com.moon.client.render.DisplayCompat.reshape();
                GlStateManager.enableLighting();
                Display.setVSyncEnabled(false);
                Display.setVSyncEnabled(true);
            }
        } catch (Exception var6) {
            var6.printStackTrace();
            gameSettings.ofFullscreenMode = "Default";
            gameSettings.saveOfOptions();
        }
    }

    public static void updateFramebufferSize() {
        minecraft.getFramebuffer().createBindFramebuffer(minecraft.displayWidth, minecraft.displayHeight);
        if (minecraft.entityRenderer != null) {
            minecraft.entityRenderer.updateShaderGroupSize(minecraft.displayWidth, minecraft.displayHeight);
        }

        minecraft.loadingScreen = new LoadingScreenRenderer(minecraft);
    }

    public static Object[] addObjectToArray(Object[] var0, Object var1) {
        if (var0 == null) {
            throw new NullPointerException("The given array is NULL");
        }

        int var2 = var0.length;
        int var3 = var2 + 1;
        Object[] var4 = (Object[])Array.newInstance(var0.getClass().getComponentType(), var3);
        System.arraycopy(var0, 0, var4, 0, var2);
        var4[var2] = var1;
        return var4;
    }

    public static Object[] addObjectToArray(Object[] var0, Object var1, int var2) {
        ArrayList var3 = new ArrayList<>(Arrays.asList(var0));
        var3.add(var2, var1);
        Object[] var4 = (Object[])Array.newInstance(var0.getClass().getComponentType(), var3.size());
        return var3.toArray(var4);
    }

    public static Object[] addObjectsToArray(Object[] var0, Object[] var1) {
        if (var0 == null) {
            throw new NullPointerException("The given array is NULL");
        }

        if (var1.length == 0) {
            return var0;
        }

        int var2 = var0.length;
        int var3 = var2 + var1.length;
        Object[] var4 = (Object[])Array.newInstance(var0.getClass().getComponentType(), var3);
        System.arraycopy(var0, 0, var4, 0, var2);
        System.arraycopy(var1, 0, var4, var2, var1.length);
        return var4;
    }

    public static Object[] removeObjectFromArray(Object[] var0, Object var1) {
        ArrayList var2 = new ArrayList<>(Arrays.asList(var0));
        var2.remove(var1);
        return collectionToArray(var2, var0.getClass().getComponentType());
    }

    public static Object[] collectionToArray(Collection var0, Class var1) {
        if (var0 == null) {
            return null;
        }

        if (var1 == null) {
            return null;
        }

        if (var1.isPrimitive()) {
            throw new IllegalArgumentException("Can not make arrays with primitive elements (int, double), element class: " + var1);
        }

        Object[] var2 = (Object[])Array.newInstance(var1, var0.size());
        return var0.toArray(var2);
    }

    public static boolean isEmissiveTextures() {
        return gameSettings.ofCustomItems;
    }

    public static void drawFps() {
        int var0 = Minecraft.getDebugFPS();
        String var1 = getUpdates(minecraft.debug);
        int var2 = minecraft.renderGlobal.getCountActiveRenderers();
        int var3 = minecraft.renderGlobal.getCountTileEntitiesRendered();
        int var4 = minecraft.renderGlobal.getCountRenderers();
        String var5 = var0 + "/" + getFpsMin() + " fps, C: " + var2 + ", E: " + var3 + "+" + var4 + ", U: " + var1;
        minecraft.fontRendererObj.b(var5, 2.0F, 2.0F, -2039584);
    }

    public static int getFpsMin() {
        if (minecraft.debug != mcDebugLast) {
            mcDebugLast = minecraft.debug;
            FrameTimer var0 = minecraft.getFrameTimer();
            long[] var1 = var0.getFrames();
            int var2 = var0.getIndex();
            int var3 = var0.getLastIndex();
            if (var2 != var3) {
                int var4 = Minecraft.getDebugFPS();
                if (var4 <= 0) {
                    var4 = 1;
                }

                long var5 = (long)(1.0 / var4 * 1.0E9);
                long var7 = 0L;

                for (int var9 = MathHelper.normalizeAngle(var2 - 1, var1.length);
                    var9 != var3 && var7 < 1.0E9;
                    var9 = MathHelper.normalizeAngle(var9 - 1, var1.length)
                ) {
                    long var10 = var1[var9];
                    if (var10 > var5) {
                        var5 = var10;
                    }

                    var7 += var10;
                }

                double var12 = var5 / 1.0E9;
                fpsMinLast = (int)(1.0 / var12);
            }
        }

        return fpsMinLast;
    }

    private static String getUpdates(String var0) {
        int var1 = var0.indexOf(40);
        if (var1 < 0) {
            return "";
        }

        int var2 = var0.indexOf(32, var1);
        return var2 < 0 ? "" : var0.substring(var1 + 1, var2);
    }

    public static int getBitsOs() {
        String var0 = System.getenv("ProgramFiles(X86)");
        return var0 != null ? 64 : 32;
    }

    public static int getBitsJre() {
        String[] var0 = new String[]{"sun.arch.data.model", "com.ibm.vm.bitmode", "os.arch"};

        for (String var4 : var0) {
            String var5 = System.getProperty(var4);
            if (var5 != null && var5.contains("64")) {
                return 64;
            }
        }

        return 32;
    }

    public static boolean isDroppedItemsFancy() {
        return notify64BitJava;
    }

    public static void setNotify64BitJava(boolean var0) {
        notify64BitJava = var0;
    }

    public static boolean isTranslucentBlocksFancy() {
        return false;
    }

    public static void showGuiMessage(String var0, String var1) {
        GuiMessage var2 = new GuiMessage(minecraft.currentScreen, var0, var1);
        minecraft.displayGuiScreen(var2);
    }

    public static int[] addIntToArray(int[] var0, int var1) {
        return addIntsToArray(var0, new int[]{var1});
    }

    public static int[] addIntsToArray(int[] var0, int[] var1) {
        if (var0 != null && var1 != null) {
            int var2 = var0.length;
            int var3 = var2 + var1.length;
            int[] var4 = new int[var3];
            System.arraycopy(var0, 0, var4, 0, var2);
            System.arraycopy(var1, 0, var4, var2, var1.length);
            return var4;
        } else {
            throw new NullPointerException("The given array is NULL");
        }
    }

    public static DynamicTexture getMojangLogoTexture(DynamicTexture var0) {
        try {
            ResourceLocation var1 = new ResourceLocation("textures/gui/title/mojang.png");
            InputStream var2 = getResourceStream(var1);
            if (var2 == null) {
                return var0;
            }

            BufferedImage var3 = ImageIO.read(var2);
            return var3 == null ? var0 : new DynamicTexture(var3);
        } catch (Exception var4) {
            error(var4.getClass().getName() + ": " + var4.getMessage());
            return var0;
        }
    }

    public static void writeFile(File var0, String var1) throws IOException {
        FileOutputStream var2 = new FileOutputStream(var0);
        byte[] var3 = var1.getBytes(StandardCharsets.US_ASCII);
        var2.write(var3);
        var2.close();
    }

    public static TextureMap getTextureMap() {
        return getMinecraft().getTextureMapBlocks();
    }

    public static boolean isConnectedTexturesFancy() {
        return gameSettings.ofDynamicLights != 3;
    }

    public static boolean isDynamicLights() {
        return gameSettings.ofDynamicLights == 1;
    }

    public static boolean isMoonTexture() {
        return isConnectedTexturesFancy() && (!isShowGlErrors() || Shaders.isDynamicHandLight());
    }

    public static boolean isFastRender() {
        return gameSettings.ofCustomEntityModels;
    }

    public static boolean isSmoothWorld() {
        return gameSettings.ofCustomGuis;
    }

    public static int getUpdatesPerFrame() {
        return gameSettings.ofScreenshotSize;
    }

    public static int[] toPrimitive(Integer[] var0) {
        if (var0 == null) {
            return null;
        }

        if (var0.length == 0) {
            return new int[0];
        }

        int[] var1 = new int[var0.length];

        for (int var2 = 0; var2 < var1.length; var2++) {
            var1[var2] = var0[var2];
        }

        return var1;
    }

    public static boolean isLazyChunkLoading() {
        return gameSettings.ofRenderRegions;
    }

    public static boolean isVbo() {
        return OpenGlHelper.isFramebufferEnabled();
    }

    public static boolean isDynamicFov() {
        return gameSettings.ofSmoothFps;
    }

    public static boolean openWebLink(URI var0) {
        if (Shell32UrlOpener.cd(var0.toString())) {
            return true;
        }

        error("Error opening link: " + var0);
        return false;
    }

    public static boolean isAlternateBlocks() {
        return gameSettings.ofShowGlErrors;
    }

    public static String arrayToString(boolean[] var0, String var1) {
        if (var0 == null) {
            return "";
        }

        StringBuilder var2 = new StringBuilder(var0.length * 5);

        for (int var3 = 0; var3 < var0.length; var3++) {
            boolean var4 = var0[var3];
            if (var3 > 0) {
                var2.append(var1);
            }

            var2.append(var4);
        }

        return var2.toString();
    }

    public static boolean isFogFast() {
        return minecraft.getIntegratedServer() != null && minecraft.isFullScreen();
    }

    public static IntBuffer createDirectIntBuffer(int capacity) {
        return GLAllocation.createDirectByteBuffer(capacity << 2).asIntBuffer();
    }

    public static String getGlErrorString(int var0) {
        switch (var0) {
            case 0:
                return "No error";
            case 1280:
                return "Invalid enum";
            case 1281:
                return "Invalid value";
            case 1282:
                return "Invalid operation";
            case 1283:
                return "Stack overflow";
            case 1284:
                return "Stack underflow";
            case 1285:
                return "Out of memory";
            case 1286:
                return "Invalid framebuffer operation";
            default:
                return "Unknown";
        }
    }

    public static boolean isTrue(Boolean var0) {
        return var0 != null && var0;
    }

    public static boolean isAntialiasing() {
        return isShowGlErrors() && !Shaders.isBothHandsRendered();
    }

    public static void checkNull(Object var0, String var1) throws NullPointerException {
        if (var0 == null) {
            throw new NullPointerException(var1);
        }
    }
}
