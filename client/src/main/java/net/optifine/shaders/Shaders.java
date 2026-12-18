package net.optifine.shaders;

import com.google.common.base.Charsets;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.ByteBuffer;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ActiveRenderInfo;
import net.minecraft.client.renderer.EntityRenderer;
import net.minecraft.client.renderer.GLAllocation;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.texture.ITextureObject;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.resources.data.TextureMetadataSection;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.src.Config;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.BlockPos;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.EnumWorldBlockLayer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.optifine.CustomBlockLayers;
import net.optifine.CustomColors;
import net.optifine.GlErrors;
import net.optifine.Lang;
import net.optifine.config.ConnectedParser;
import net.optifine.expr.IExpressionBool;
import net.optifine.render.GlAlphaState;
import net.optifine.render.GlBlendState;
import net.optifine.shaders.config.EnumShaderOption;
import net.optifine.shaders.config.MacroProcessor;
import net.optifine.shaders.config.MacroState;
import net.optifine.shaders.config.PropertyDefaultFastFancyOff;
import net.optifine.shaders.config.PropertyDefaultTrueFalse;
import net.optifine.shaders.config.RenderScale;
import net.optifine.shaders.config.ScreenShaderOptions;
import net.optifine.shaders.config.ShaderLine;
import net.optifine.shaders.config.ShaderOption;
import net.optifine.shaders.config.ShaderOptionProfile;
import net.optifine.shaders.config.ShaderOptionRest;
import net.optifine.shaders.config.ShaderPackParser;
import net.optifine.shaders.config.ShaderParser;
import net.optifine.shaders.config.ShaderProfile;
import net.optifine.shaders.uniform.CustomUniforms;
import net.optifine.shaders.uniform.ShaderUniform1f;
import net.optifine.shaders.uniform.ShaderUniform1i;
import net.optifine.shaders.uniform.ShaderUniform2i;
import net.optifine.shaders.uniform.ShaderUniform3f;
import net.optifine.shaders.uniform.ShaderUniform4f;
import net.optifine.shaders.uniform.ShaderUniform4i;
import net.optifine.shaders.uniform.ShaderUniformM4;
import net.optifine.shaders.uniform.ShaderUniforms;
import net.optifine.shaders.uniform.Smoother;
import net.optifine.texture.InternalFormat;
import net.optifine.texture.PixelFormat;
import net.optifine.texture.PixelType;
import net.optifine.texture.TextureType;
import net.optifine.util.EntityUtils;
import net.optifine.util.PropertiesOrdered;
import net.optifine.util.StrUtils;
import net.optifine.util.TimedEvent;
import org.apache.commons.io.IOUtils;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.ARBGeometryShader4;
import org.lwjgl.opengl.ARBShaderObjects;
import org.lwjgl.opengl.ARBVertexShader;
import org.lwjgl.opengl.ContextCapabilities;
import org.lwjgl.opengl.EXTFramebufferObject;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL30;
import org.lwjgl.opengl.GLContext;
import org.lwjgl.util.glu.GLU;
import org.lwjgl.util.vector.Vector4f;

public class Shaders {
    static Minecraft mc;
    static EntityRenderer entityRenderer;
    public static boolean isInitializedOnce = false;
    public static boolean isShaderPackInitialized = false;
    public static ContextCapabilities capabilities;
    public static String glVersionString;
    public static String glVendorString;
    public static String glRendererString;
    public static boolean hasGlGenMipmap = false;
    public static int countResetDisplayLists = 0;
    private static int renderDisplayWidth = 0;
    private static int renderDisplayHeight = 0;
    public static int renderWidth = 0;
    public static int renderHeight = 0;
    public static boolean isRenderingWorld = false;
    public static boolean isRenderingSky = false;
    public static boolean isCompositeRendered = false;
    public static boolean isRenderingDfb = false;
    public static boolean isShadowPass = false;
    public static boolean isEntitiesGlowing = false;
    public static boolean isSleeping;
    private static boolean isRenderingFirstPersonHand;
    private static boolean isHandRenderedMain;
    private static boolean isHandRenderedOff;
    private static boolean skipRenderHandMain;
    private static boolean skipRenderHandOff;
    public static boolean renderItemKeepDepthMask = false;
    public static boolean itemToRenderMainTranslucent = false;
    public static boolean itemToRenderOffTranslucent = false;
    static float[] sunPosition = new float[4];
    static float[] moonPosition = new float[4];
    static float[] shadowLightPosition = new float[4];
    static float[] upPosition = new float[4];
    static float[] shadowLightPositionVector = new float[4];
    static float[] upPosModelView = new float[]{0.0F, 100.0F, 0.0F, 0.0F};
    static float[] sunPosModelView = new float[]{0.0F, 100.0F, 0.0F, 0.0F};
    static float[] moonPosModelView = new float[]{0.0F, -100.0F, 0.0F, 0.0F};
    private static final float[] tempMat = new float[16];
    static float clearColorR;
    static float clearColorG;
    static float clearColorB;
    static float skyColorR;
    static float skyColorG;
    static float skyColorB;
    static long worldTime = 0L;
    static long lastWorldTime = 0L;
    static long diffWorldTime = 0L;
    static float celestialAngle = 0.0F;
    static float sunAngle = 0.0F;
    static float shadowAngle = 0.0F;
    static int moonPhase = 0;
    static long systemTime = 0L;
    static long lastSystemTime = 0L;
    static long diffSystemTime = 0L;
    static int frameCounter = 0;
    static float frameTime = 0.0F;
    static float frameTimeCounter = 0.0F;
    static int systemTimeInt32 = 0;
    static float rainStrength = 0.0F;
    static float wetness = 0.0F;
    public static float wetnessHalfLife = 600.0F;
    public static float drynessHalfLife = 200.0F;
    public static float eyeBrightnessHalflife = 10.0F;
    static boolean usewetness = false;
    static int isEyeInWater = 0;
    static int eyeBrightness = 0;
    static float eyeBrightnessFadeX = 0.0F;
    static float eyeBrightnessFadeY = 0.0F;
    static float eyePosY = 0.0F;
    static float centerDepth = 0.0F;
    static float centerDepthSmooth = 0.0F;
    static float centerDepthSmoothHalflife = 1.0F;
    static boolean centerDepthSmoothEnabled = false;
    static int superSamplingLevel = 1;
    static float nightVision = 0.0F;
    static float blindness = 0.0F;
    static boolean lightmapEnabled = false;
    static boolean fogEnabled = true;
    public static int entityAttrib = 10;
    public static int midTexCoordAttrib = 11;
    public static int tangentAttrib = 12;
    public static boolean useEntityAttrib = false;
    public static boolean useMidTexCoordAttrib = false;
    public static boolean useTangentAttrib = false;
    public static boolean progUseEntityAttrib = false;
    public static boolean progUseMidTexCoordAttrib = false;
    public static boolean progUseTangentAttrib = false;
    private static boolean progArbGeometryShader4 = false;
    private static int progMaxVerticesOut = 3;
    private static boolean hasGeometryShaders = false;
    public static int atlasSizeX = 0;
    public static int atlasSizeY = 0;
    private static final ShaderUniforms shaderUniforms = new ShaderUniforms();
    public static ShaderUniform4f uniform_entityColor = shaderUniforms.make4f("entityColor");
    public static ShaderUniform1i uniform_entityId = shaderUniforms.make1i("entityId");
    public static ShaderUniform1i uniform_blockEntityId = shaderUniforms.make1i("blockEntityId");
    public static ShaderUniform1i uniform_texture = shaderUniforms.make1i("texture");
    public static ShaderUniform1i uniform_lightmap = shaderUniforms.make1i("lightmap");
    public static ShaderUniform1i uniform_normals = shaderUniforms.make1i("normals");
    public static ShaderUniform1i uniform_specular = shaderUniforms.make1i("specular");
    public static ShaderUniform1i uniform_shadow = shaderUniforms.make1i("shadow");
    public static ShaderUniform1i uniform_watershadow = shaderUniforms.make1i("watershadow");
    public static ShaderUniform1i uniform_shadowtex0 = shaderUniforms.make1i("shadowtex0");
    public static ShaderUniform1i uniform_shadowtex1 = shaderUniforms.make1i("shadowtex1");
    public static ShaderUniform1i uniform_depthtex0 = shaderUniforms.make1i("depthtex0");
    public static ShaderUniform1i uniform_depthtex1 = shaderUniforms.make1i("depthtex1");
    public static ShaderUniform1i uniform_shadowcolor = shaderUniforms.make1i("shadowcolor");
    public static ShaderUniform1i uniform_shadowcolor0 = shaderUniforms.make1i("shadowcolor0");
    public static ShaderUniform1i uniform_shadowcolor1 = shaderUniforms.make1i("shadowcolor1");
    public static ShaderUniform1i uniform_noisetex = shaderUniforms.make1i("noisetex");
    public static ShaderUniform1i uniform_gcolor = shaderUniforms.make1i("gcolor");
    public static ShaderUniform1i uniform_gdepth = shaderUniforms.make1i("gdepth");
    public static ShaderUniform1i uniform_gnormal = shaderUniforms.make1i("gnormal");
    public static ShaderUniform1i uniform_composite = shaderUniforms.make1i("composite");
    public static ShaderUniform1i uniform_gaux1 = shaderUniforms.make1i("gaux1");
    public static ShaderUniform1i uniform_gaux2 = shaderUniforms.make1i("gaux2");
    public static ShaderUniform1i uniform_gaux3 = shaderUniforms.make1i("gaux3");
    public static ShaderUniform1i uniform_gaux4 = shaderUniforms.make1i("gaux4");
    public static ShaderUniform1i uniform_colortex0 = shaderUniforms.make1i("colortex0");
    public static ShaderUniform1i uniform_colortex1 = shaderUniforms.make1i("colortex1");
    public static ShaderUniform1i uniform_colortex2 = shaderUniforms.make1i("colortex2");
    public static ShaderUniform1i uniform_colortex3 = shaderUniforms.make1i("colortex3");
    public static ShaderUniform1i uniform_colortex4 = shaderUniforms.make1i("colortex4");
    public static ShaderUniform1i uniform_colortex5 = shaderUniforms.make1i("colortex5");
    public static ShaderUniform1i uniform_colortex6 = shaderUniforms.make1i("colortex6");
    public static ShaderUniform1i uniform_colortex7 = shaderUniforms.make1i("colortex7");
    public static ShaderUniform1i uniform_gdepthtex = shaderUniforms.make1i("gdepthtex");
    public static ShaderUniform1i uniform_depthtex2 = shaderUniforms.make1i("depthtex2");
    public static ShaderUniform1i uniform_tex = shaderUniforms.make1i("tex");
    public static ShaderUniform1i uniform_heldItemId = shaderUniforms.make1i("heldItemId");
    public static ShaderUniform1i uniform_heldBlockLightValue = shaderUniforms.make1i("heldBlockLightValue");
    public static ShaderUniform1i uniform_heldItemId2 = shaderUniforms.make1i("heldItemId2");
    public static ShaderUniform1i uniform_heldBlockLightValue2 = shaderUniforms.make1i("heldBlockLightValue2");
    public static ShaderUniform1i uniform_fogMode = shaderUniforms.make1i("fogMode");
    public static ShaderUniform1f uniform_fogDensity = shaderUniforms.make1f("fogDensity");
    public static ShaderUniform3f uniform_fogColor = shaderUniforms.make3f("fogColor");
    public static ShaderUniform3f uniform_skyColor = shaderUniforms.make3f("skyColor");
    public static ShaderUniform1i uniform_worldTime = shaderUniforms.make1i("worldTime");
    public static ShaderUniform1i uniform_worldDay = shaderUniforms.make1i("worldDay");
    public static ShaderUniform1i uniform_moonPhase = shaderUniforms.make1i("moonPhase");
    public static ShaderUniform1i uniform_frameCounter = shaderUniforms.make1i("frameCounter");
    public static ShaderUniform1f uniform_frameTime = shaderUniforms.make1f("frameTime");
    public static ShaderUniform1f uniform_frameTimeCounter = shaderUniforms.make1f("frameTimeCounter");
    public static ShaderUniform1f uniform_sunAngle = shaderUniforms.make1f("sunAngle");
    public static ShaderUniform1f uniform_shadowAngle = shaderUniforms.make1f("shadowAngle");
    public static ShaderUniform1f uniform_rainStrength = shaderUniforms.make1f("rainStrength");
    public static ShaderUniform1f uniform_aspectRatio = shaderUniforms.make1f("aspectRatio");
    public static ShaderUniform1f uniform_viewWidth = shaderUniforms.make1f("viewWidth");
    public static ShaderUniform1f uniform_viewHeight = shaderUniforms.make1f("viewHeight");
    public static ShaderUniform1f uniform_near = shaderUniforms.make1f("near");
    public static ShaderUniform1f uniform_far = shaderUniforms.make1f("far");
    public static ShaderUniform3f uniform_sunPosition = shaderUniforms.make3f("sunPosition");
    public static ShaderUniform3f uniform_moonPosition = shaderUniforms.make3f("moonPosition");
    public static ShaderUniform3f uniform_shadowLightPosition = shaderUniforms.make3f("shadowLightPosition");
    public static ShaderUniform3f uniform_upPosition = shaderUniforms.make3f("upPosition");
    public static ShaderUniform3f uniform_previousCameraPosition = shaderUniforms.make3f("previousCameraPosition");
    public static ShaderUniform3f uniform_cameraPosition = shaderUniforms.make3f("cameraPosition");
    public static ShaderUniformM4 uniform_gbufferModelView = shaderUniforms.makeM4("gbufferModelView");
    public static ShaderUniformM4 uniform_gbufferModelViewInverse = shaderUniforms.makeM4("gbufferModelViewInverse");
    public static ShaderUniformM4 uniform_gbufferPreviousProjection = shaderUniforms.makeM4("gbufferPreviousProjection");
    public static ShaderUniformM4 uniform_gbufferProjection = shaderUniforms.makeM4("gbufferProjection");
    public static ShaderUniformM4 uniform_gbufferProjectionInverse = shaderUniforms.makeM4("gbufferProjectionInverse");
    public static ShaderUniformM4 uniform_gbufferPreviousModelView = shaderUniforms.makeM4("gbufferPreviousModelView");
    public static ShaderUniformM4 uniform_shadowProjection = shaderUniforms.makeM4("shadowProjection");
    public static ShaderUniformM4 uniform_shadowProjectionInverse = shaderUniforms.makeM4("shadowProjectionInverse");
    public static ShaderUniformM4 uniform_shadowModelView = shaderUniforms.makeM4("shadowModelView");
    public static ShaderUniformM4 uniform_shadowModelViewInverse = shaderUniforms.makeM4("shadowModelViewInverse");
    public static ShaderUniform1f uniform_wetness = shaderUniforms.make1f("wetness");
    public static ShaderUniform1f uniform_eyeAltitude = shaderUniforms.make1f("eyeAltitude");
    public static ShaderUniform2i uniform_eyeBrightness = shaderUniforms.make2i("eyeBrightness");
    public static ShaderUniform2i uniform_eyeBrightnessSmooth = shaderUniforms.make2i("eyeBrightnessSmooth");
    public static ShaderUniform2i uniform_terrainTextureSize = shaderUniforms.make2i("terrainTextureSize");
    public static ShaderUniform1i uniform_terrainIconSize = shaderUniforms.make1i("terrainIconSize");
    public static ShaderUniform1i uniform_isEyeInWater = shaderUniforms.make1i("isEyeInWater");
    public static ShaderUniform1f uniform_nightVision = shaderUniforms.make1f("nightVision");
    public static ShaderUniform1f uniform_blindness = shaderUniforms.make1f("blindness");
    public static ShaderUniform1f uniform_screenBrightness = shaderUniforms.make1f("screenBrightness");
    public static ShaderUniform1i uniform_hideGUI = shaderUniforms.make1i("hideGUI");
    public static ShaderUniform1f uniform_centerDepthSmooth = shaderUniforms.make1f("centerDepthSmooth");
    public static ShaderUniform2i uniform_atlasSize = shaderUniforms.make2i("atlasSize");
    public static ShaderUniform4i uniform_blendFunc = shaderUniforms.make4i("blendFunc");
    public static ShaderUniform1i uniform_instanceId = shaderUniforms.make1i("instanceId");
    static double previousCameraPositionX;
    static double previousCameraPositionY;
    static double previousCameraPositionZ;
    static double cameraPositionX;
    static double cameraPositionY;
    static double cameraPositionZ;
    static int cameraOffsetX;
    static int cameraOffsetZ;
    static int shadowPassInterval = 0;
    public static boolean needResizeShadow = false;
    static int shadowMapWidth = 1024;
    static int shadowMapHeight = 1024;
    static int spShadowMapWidth = 1024;
    static int spShadowMapHeight = 1024;
    static float shadowMapFOV = 90.0F;
    static float shadowMapHalfPlane = 160.0F;
    static boolean shadowMapIsOrtho = true;
    static float shadowDistanceRenderMul = -1.0F;
    static int shadowPassCounter = 0;
    static int preShadowPassThirdPersonView;
    public static boolean shouldSkipDefaultShadow = false;
    static boolean waterShadowEnabled = false;
    static final int MaxDrawBuffers = 8;
    static final int MaxColorBuffers = 8;
    static final int MaxDepthBuffers = 3;
    static final int MaxShadowColorBuffers = 8;
    static final int MaxShadowDepthBuffers = 2;
    static int usedColorBuffers = 0;
    static int usedDepthBuffers = 0;
    static int usedShadowColorBuffers = 0;
    static int usedShadowDepthBuffers = 0;
    static int usedColorAttachs = 0;
    static int usedDrawBuffers = 0;
    static int dfb = 0;
    static int sfb = 0;
    private static final int[] gbuffersFormat = new int[8];
    public static boolean[] gbuffersClear = new boolean[8];
    public static Vector4f[] gbuffersClearColor = new Vector4f[8];
    private static final Programs programs = new Programs();
    public static final Program ProgramNone = programs.getProgramNone();
    public static final Program ProgramShadow = programs.makeShadow("shadow", ProgramNone);
    public static final Program ProgramShadowSolid = programs.makeShadow("shadow_solid", ProgramShadow);
    public static final Program ProgramShadowCutout = programs.makeShadow("shadow_cutout", ProgramShadow);
    public static final Program ProgramBasic = programs.makeGbuffers("gbuffers_basic", ProgramNone);
    public static final Program ProgramTextured = programs.makeGbuffers("gbuffers_textured", ProgramBasic);
    public static final Program ProgramTexturedLit = programs.makeGbuffers("gbuffers_textured_lit", ProgramTextured);
    public static final Program ProgramSkyBasic = programs.makeGbuffers("gbuffers_skybasic", ProgramBasic);
    public static final Program ProgramSkyTextured = programs.makeGbuffers("gbuffers_skytextured", ProgramTextured);
    public static final Program ProgramClouds = programs.makeGbuffers("gbuffers_clouds", ProgramTextured);
    public static final Program ProgramTerrain = programs.makeGbuffers("gbuffers_terrain", ProgramTexturedLit);
    public static final Program ProgramTerrainSolid = programs.makeGbuffers("gbuffers_terrain_solid", ProgramTerrain);
    public static final Program ProgramTerrainCutoutMip = programs.makeGbuffers("gbuffers_terrain_cutout_mip", ProgramTerrain);
    public static final Program ProgramTerrainCutout = programs.makeGbuffers("gbuffers_terrain_cutout", ProgramTerrain);
    public static final Program ProgramDamagedBlock = programs.makeGbuffers("gbuffers_damagedblock", ProgramTerrain);
    public static final Program ProgramBlock = programs.makeGbuffers("gbuffers_block", ProgramTerrain);
    public static final Program ProgramBeaconBeam = programs.makeGbuffers("gbuffers_beaconbeam", ProgramTextured);
    public static final Program ProgramItem = programs.makeGbuffers("gbuffers_item", ProgramTexturedLit);
    public static final Program ProgramEntities = programs.makeGbuffers("gbuffers_entities", ProgramTexturedLit);
    public static final Program ProgramEntitiesGlowing = programs.makeGbuffers("gbuffers_entities_glowing", ProgramEntities);
    public static final Program ProgramArmorGlint = programs.makeGbuffers("gbuffers_armor_glint", ProgramTextured);
    public static final Program ProgramSpiderEyes = programs.makeGbuffers("gbuffers_spidereyes", ProgramTextured);
    public static final Program ProgramHand = programs.makeGbuffers("gbuffers_hand", ProgramTexturedLit);
    public static final Program ProgramWeather = programs.makeGbuffers("gbuffers_weather", ProgramTexturedLit);
    public static final Program ProgramDeferredPre = programs.makeDeferred("deferred_pre");
    public static final Program[] ProgramsDeferred = programs.makeDeferreds("deferred", 16);
    public static final Program ProgramDeferred = ProgramsDeferred[0];
    public static final Program ProgramWater = programs.makeGbuffers("gbuffers_water", ProgramTerrain);
    public static final Program ProgramHandWater = programs.makeGbuffers("gbuffers_hand_water", ProgramHand);
    public static final Program ProgramCompositePre = programs.makeDeferred("composite_pre");
    public static final Program[] ProgramsComposite = programs.makeComposites("composite", 16);
    public static final Program ProgramComposite = ProgramsComposite[0];
    public static final Program ProgramFinal = programs.makeVirtual("final");
    public static final int ProgramCount = programs.getCount();
    public static final Program[] ProgramsAll = programs.getPrograms();
    public static Program activeProgram = ProgramNone;
    public static int activeProgramID = 0;
    private static final ProgramStack programStack = new ProgramStack();
    private static boolean hasDeferredPrograms = false;
    static IntBuffer activeDrawBuffers = null;
    private static int activeCompositeMipmapSetting = 0;
    public static Properties loadedShaders = null;
    public static Properties shadersConfig = null;
    public static ITextureObject defaultTexture = null;
    public static boolean[] shadowHardwareFilteringEnabled = new boolean[2];
    public static boolean[] shadowMipmapEnabled = new boolean[2];
    public static boolean[] shadowFilterNearest = new boolean[2];
    public static boolean[] shadowColorMipmapEnabled = new boolean[8];
    public static boolean[] shadowColorFilterNearest = new boolean[8];
    public static boolean configTweakBlockDamage = false;
    public static boolean configCloudShadow = false;
    public static float configHandDepthMul = 0.125F;
    public static float configRenderResMul = 1.0F;
    public static float configShadowResMul = 1.0F;
    public static int configTexMinFilB = 0;
    public static int configTexMinFilN = 0;
    public static int configTexMinFilS = 0;
    public static int configTexMagFilB = 0;
    public static int configTexMagFilN = 0;
    public static int configTexMagFilS = 0;
    public static boolean configShadowClipFrustrum = true;
    public static boolean configNormalMap = true;
    public static boolean configSpecularMap = true;
    public static PropertyDefaultTrueFalse configOldLighting = new PropertyDefaultTrueFalse("oldLighting", "Classic Lighting", 0);
    public static PropertyDefaultTrueFalse configOldHandLight = new PropertyDefaultTrueFalse("oldHandLight", "Old Hand Light", 0);
    public static int configAntialiasingLevel = 0;
    public static final int texMinFilRange = 3;
    public static final int texMagFilRange = 2;
    public static final String[] texMinFilDesc = new String[]{"Nearest", "Nearest-Nearest", "Nearest-Linear"};
    public static final String[] texMagFilDesc = new String[]{"Nearest", "Linear"};
    public static final int[] texMinFilValue = new int[]{9728, 9984, 9986};
    public static final int[] texMagFilValue = new int[]{9728, 9729};
    private static IShaderPack shaderPack = null;
    public static boolean shaderPackLoaded = false;
    public static String currentShaderName;
    public static final String SHADER_PACK_NAME_NONE = "OFF";
    public static final String SHADER_PACK_NAME_DEFAULT = "(internal)";
    public static final String SHADER_PACKS_DIR_NAME = "shaderpacks";
    public static final String OPTIONS_FILE_NAME = "optionsshaders.txt";
    public static final File shaderPacksDir = new File(Minecraft.getMinecraft().mcDataDir, "shaderpacks");
    static File configFile = new File(Minecraft.getMinecraft().mcDataDir, "optionsshaders.txt");
    private static ShaderOption[] shaderPackOptions = null;
    private static Set<String> shaderPackOptionSliders = null;
    static ShaderProfile[] shaderPackProfiles = null;
    static Map<String, ScreenShaderOptions> shaderPackGuiScreens = null;
    static Map<String, IExpressionBool> shaderPackProgramConditions = new HashMap<>();
    public static final String PATH_SHADERS_PROPERTIES = "/shaders/shaders.properties";
    public static PropertyDefaultFastFancyOff shaderPackClouds = new PropertyDefaultFastFancyOff("clouds", "Clouds", 0);
    public static PropertyDefaultTrueFalse shaderPackOldLighting = new PropertyDefaultTrueFalse("oldLighting", "Classic Lighting", 0);
    public static PropertyDefaultTrueFalse shaderPackOldHandLight = new PropertyDefaultTrueFalse("oldHandLight", "Old Hand Light", 0);
    public static PropertyDefaultTrueFalse shaderPackDynamicHandLight = new PropertyDefaultTrueFalse("dynamicHandLight", "Dynamic Hand Light", 0);
    public static PropertyDefaultTrueFalse shaderPackShadowTranslucent = new PropertyDefaultTrueFalse("shadowTranslucent", "Shadow Translucent", 0);
    public static PropertyDefaultTrueFalse shaderPackUnderwaterOverlay = new PropertyDefaultTrueFalse("underwaterOverlay", "Underwater Overlay", 0);
    public static PropertyDefaultTrueFalse shaderPackSun = new PropertyDefaultTrueFalse("sun", "Sun", 0);
    public static PropertyDefaultTrueFalse shaderPackMoon = new PropertyDefaultTrueFalse("moon", "Moon", 0);
    public static PropertyDefaultTrueFalse shaderPackVignette = new PropertyDefaultTrueFalse("vignette", "Vignette", 0);
    public static PropertyDefaultTrueFalse shaderPackBackFaceSolid = new PropertyDefaultTrueFalse("backFace.solid", "Back-face Solid", 0);
    public static PropertyDefaultTrueFalse shaderPackBackFaceCutout = new PropertyDefaultTrueFalse("backFace.cutout", "Back-face Cutout", 0);
    public static PropertyDefaultTrueFalse shaderPackBackFaceCutoutMipped = new PropertyDefaultTrueFalse("backFace.cutoutMipped", "Back-face Cutout Mipped", 0);
    public static PropertyDefaultTrueFalse shaderPackBackFaceTranslucent = new PropertyDefaultTrueFalse("backFace.translucent", "Back-face Translucent", 0);
    public static PropertyDefaultTrueFalse shaderPackRainDepth = new PropertyDefaultTrueFalse("rain.depth", "Rain Depth", 0);
    public static PropertyDefaultTrueFalse shaderPackBeaconBeamDepth = new PropertyDefaultTrueFalse("beacon.beam.depth", "Rain Depth", 0);
    public static PropertyDefaultTrueFalse shaderPackSeparateAo = new PropertyDefaultTrueFalse("separateAo", "Separate AO", 0);
    public static PropertyDefaultTrueFalse shaderPackFrustumCulling = new PropertyDefaultTrueFalse("frustum.culling", "Frustum Culling", 0);
    private static Map<String, String> shaderPackResources = new HashMap<>();
    private static World currentWorld = null;
    private static final List<Integer> shaderPackDimensions = new ArrayList<>();
    private static ICustomTexture[] customTexturesGbuffers = null;
    private static ICustomTexture[] customTexturesComposite = null;
    private static ICustomTexture[] customTexturesDeferred = null;
    private static String noiseTexturePath = null;
    private static CustomUniforms customUniforms = null;
    private static final int STAGE_GBUFFERS = 0;
    private static final int STAGE_COMPOSITE = 1;
    private static final int STAGE_DEFERRED = 2;
    private static final String[] STAGE_NAMES = new String[]{"gbuffers", "composite", "deferred"};
    public static final boolean enableShadersOption = true;
    private static final boolean enableShadersDebug = true;
    public static final boolean saveFinalShaders = System.getProperty("shaders.debug.save", "false").equals("true");
    public static float blockLightLevel05 = 0.5F;
    public static float blockLightLevel06 = 0.6F;
    public static float blockLightLevel08 = 0.8F;
    public static float aoLevel = -1.0F;
    public static float sunPathRotation = 0.0F;
    public static float shadowAngleInterval = 0.0F;
    public static int fogMode = 0;
    public static float fogDensity = 0.0F;
    public static float fogColorR;
    public static float fogColorG;
    public static float fogColorB;
    public static float shadowIntervalSize = 2.0F;
    public static int terrainIconSize = 16;
    public static int[] terrainTextureSize = new int[2];
    private static ICustomTexture noiseTexture;
    private static boolean noiseTextureEnabled = false;
    private static int noiseTextureResolution = 256;
    static final int[] colorTextureImageUnit = new int[]{0, 1, 2, 3, 7, 8, 9, 10};
    private static final int bigBufferSize = (285 + 8 * ProgramCount) * 4;
    private static final ByteBuffer bigBuffer = BufferUtils.createByteBuffer(bigBufferSize).limit(0);
    static final float[] faProjection = new float[16];
    static final float[] faProjectionInverse = new float[16];
    static final float[] faModelView = new float[16];
    static final float[] faModelViewInverse = new float[16];
    static final float[] faShadowProjection = new float[16];
    static final float[] faShadowProjectionInverse = new float[16];
    static final float[] faShadowModelView = new float[16];
    static final float[] faShadowModelViewInverse = new float[16];
    static final FloatBuffer projection = nextFloatBuffer(16);
    static final FloatBuffer projectionInverse = nextFloatBuffer(16);
    static final FloatBuffer modelView = nextFloatBuffer(16);
    static final FloatBuffer modelViewInverse = nextFloatBuffer(16);
    static final FloatBuffer shadowProjection = nextFloatBuffer(16);
    static final FloatBuffer shadowProjectionInverse = nextFloatBuffer(16);
    static final FloatBuffer shadowModelView = nextFloatBuffer(16);
    static final FloatBuffer shadowModelViewInverse = nextFloatBuffer(16);
    static final FloatBuffer previousProjection = nextFloatBuffer(16);
    static final FloatBuffer previousModelView = nextFloatBuffer(16);
    static final FloatBuffer tempMatrixDirectBuffer = nextFloatBuffer(16);
    static final FloatBuffer tempDirectFloatBuffer = nextFloatBuffer(16);
    static final IntBuffer dfbColorTextures = nextIntBuffer(16);
    static final IntBuffer dfbDepthTextures = nextIntBuffer(3);
    static final IntBuffer sfbColorTextures = nextIntBuffer(8);
    static final IntBuffer sfbDepthTextures = nextIntBuffer(2);
    static final IntBuffer dfbDrawBuffers = nextIntBuffer(8);
    static final IntBuffer sfbDrawBuffers = nextIntBuffer(8);
    static final IntBuffer drawBuffersNone = nextIntBuffer(8).limit(0);
    static final IntBuffer drawBuffersColorAtt0 = nextIntBuffer(8).put(36064).position(0).limit(1);
    static final FlipTextures dfbColorTexturesFlip = new FlipTextures(dfbColorTextures, 8);
    static Map<Block, Integer> mapBlockToEntityData;
    private static final String[] formatNames = new String[]{
        "R8",
        "RG8",
        "RGB8",
        "RGBA8",
        "R8_SNORM",
        "RG8_SNORM",
        "RGB8_SNORM",
        "RGBA8_SNORM",
        "R16",
        "RG16",
        "RGB16",
        "RGBA16",
        "R16_SNORM",
        "RG16_SNORM",
        "RGB16_SNORM",
        "RGBA16_SNORM",
        "R16F",
        "RG16F",
        "RGB16F",
        "RGBA16F",
        "R32F",
        "RG32F",
        "RGB32F",
        "RGBA32F",
        "R32I",
        "RG32I",
        "RGB32I",
        "RGBA32I",
        "R32UI",
        "RG32UI",
        "RGB32UI",
        "RGBA32UI",
        "R3_G3_B2",
        "RGB5_A1",
        "RGB10_A2",
        "R11F_G11F_B10F",
        "RGB9_E5"
    };
    private static final int[] formatIds = new int[]{
        33321,
        33323,
        32849,
        32856,
        36756,
        36757,
        36758,
        36759,
        33322,
        33324,
        32852,
        32859,
        36760,
        36761,
        36762,
        36763,
        33325,
        33327,
        34843,
        34842,
        33326,
        33328,
        34837,
        34836,
        33333,
        33339,
        36227,
        36226,
        33334,
        33340,
        36209,
        36208,
        10768,
        32855,
        32857,
        35898,
        35901
    };
    private static final Pattern patternLoadEntityDataMap = Pattern.compile("\\s*([\\w:]+)\\s*=\\s*(-?\\d+)\\s*");
    public static int[] entityData = new int[32];
    public static int entityDataIndex = 0;

    private static ByteBuffer nextByteBuffer(int var0) {
        ByteBuffer var1 = bigBuffer;
        int var2 = var1.limit();
        var1.position(var2).limit(var2 + var0);
        return var1.slice();
    }

    public static IntBuffer nextIntBuffer(int var0) {
        ByteBuffer var1 = bigBuffer;
        int var2 = var1.limit();
        var1.position(var2).limit(var2 + var0 * 4);
        return var1.asIntBuffer();
    }

    private static FloatBuffer nextFloatBuffer(int var0) {
        ByteBuffer var1 = bigBuffer;
        int var2 = var1.limit();
        var1.position(var2).limit(var2 + var0 * 4);
        return var1.asFloatBuffer();
    }

    private static IntBuffer[] nextIntBufferArray(int var0, int var1) {
        IntBuffer[] var2 = new IntBuffer[var0];

        for (int var3 = 0; var3 < var0; var3++) {
            var2[var3] = nextIntBuffer(var1);
        }

        return var2;
    }

    public static void loadConfig() {
        SMCLog.info("Load shaders configuration.");

        try {
            if (!shaderPacksDir.exists()) {
                shaderPacksDir.mkdir();
            }
        } catch (Exception var10) {
            SMCLog.severe("Failed to open the shaderpacks directory: " + shaderPacksDir);
        }

        shadersConfig = new PropertiesOrdered();
        shadersConfig.setProperty(EnumShaderOption.SHADER_PACK.getPropertyKey(), "");
        if (configFile.exists()) {
            try {
                FileReader var0 = new FileReader(configFile);
                shadersConfig.load(var0);
                var0.close();
            } catch (Exception var9) {
            }
        }

        if (!configFile.exists()) {
            try {
                storeConfig();
            } catch (Exception var8) {
            }
        }

        EnumShaderOption[] var11 = EnumShaderOption.values();

        for (EnumShaderOption var4 : var11) {
            String var5 = var4.getPropertyKey();
            String var6 = var4.getValueDefault();
            String var7 = shadersConfig.getProperty(var5, var6);
            setEnumShaderOption(var4, var7);
        }

        loadShaderPack();
    }

    private static void setEnumShaderOption(EnumShaderOption var0, String var1) {
        if (var1 == null) {
            var1 = var0.getValueDefault();
        }

        switch (var0) {
            case ANTIALIASING:
                configAntialiasingLevel = Config.parseInt(var1, 0);
                break;
            case NORMAL_MAP:
                configNormalMap = Config.parseBoolean(var1, true);
                break;
            case SPECULAR_MAP:
                configSpecularMap = Config.parseBoolean(var1, true);
                break;
            case RENDER_RES_MUL:
                configRenderResMul = Config.parseFloat(var1, 1.0F);
                break;
            case SHADOW_RES_MUL:
                configShadowResMul = Config.parseFloat(var1, 1.0F);
                break;
            case HAND_DEPTH_MUL:
                configHandDepthMul = Config.parseFloat(var1, 0.125F);
                break;
            case CLOUD_SHADOW:
                configCloudShadow = Config.parseBoolean(var1, true);
                break;
            case OLD_HAND_LIGHT:
                configOldHandLight.setPropertyValue(var1);
                break;
            case OLD_LIGHTING:
                configOldLighting.setPropertyValue(var1);
                break;
            case SHADER_PACK:
                currentShaderName = var1;
                break;
            case TWEAK_BLOCK_DAMAGE:
                configTweakBlockDamage = Config.parseBoolean(var1, true);
                break;
            case SHADOW_CLIP_FRUSTRUM:
                configShadowClipFrustrum = Config.parseBoolean(var1, true);
                break;
            case TEX_MIN_FIL_B:
                configTexMinFilB = Config.parseInt(var1, 0);
                break;
            case TEX_MIN_FIL_N:
                configTexMinFilN = Config.parseInt(var1, 0);
                break;
            case TEX_MIN_FIL_S:
                configTexMinFilS = Config.parseInt(var1, 0);
                break;
            case TEX_MAG_FIL_B:
            case TEX_MAG_FIL_S:
            case TEX_MAG_FIL_N:
                configTexMagFilB = Config.parseInt(var1, 0);
                break;
            default:
                throw new IllegalArgumentException("Unknown option: " + var0);
        }
    }

    public static void storeConfig() {
        SMCLog.info("Save shaders configuration.");
        if (shadersConfig == null) {
            shadersConfig = new PropertiesOrdered();
        }

        EnumShaderOption[] var0 = EnumShaderOption.values();

        for (EnumShaderOption var4 : var0) {
            String var5 = var4.getPropertyKey();
            String var6 = getEnumShaderOption(var4);
            shadersConfig.setProperty(var5, var6);
        }

        try {
            FileWriter var8 = new FileWriter(configFile);
            shadersConfig.store(var8, null);
            var8.close();
        } catch (Exception var7) {
            SMCLog.severe("Error saving configuration: " + var7.getClass().getName() + ": " + var7.getMessage());
        }
    }

    public static String getEnumShaderOption(EnumShaderOption var0) {
        switch (var0) {
            case ANTIALIASING:
                return Integer.toString(configAntialiasingLevel);
            case NORMAL_MAP:
                return Boolean.toString(configNormalMap);
            case SPECULAR_MAP:
                return Boolean.toString(configSpecularMap);
            case RENDER_RES_MUL:
                return Float.toString(configRenderResMul);
            case SHADOW_RES_MUL:
                return Float.toString(configShadowResMul);
            case HAND_DEPTH_MUL:
                return Float.toString(configHandDepthMul);
            case CLOUD_SHADOW:
                return Boolean.toString(configCloudShadow);
            case OLD_HAND_LIGHT:
                return configOldHandLight.getPropertyName();
            case OLD_LIGHTING:
                return configOldLighting.getPropertyName();
            case SHADER_PACK:
                return currentShaderName;
            case TWEAK_BLOCK_DAMAGE:
                return Boolean.toString(configTweakBlockDamage);
            case SHADOW_CLIP_FRUSTRUM:
                return Boolean.toString(configShadowClipFrustrum);
            case TEX_MIN_FIL_B:
                return Integer.toString(configTexMinFilB);
            case TEX_MIN_FIL_N:
                return Integer.toString(configTexMinFilN);
            case TEX_MIN_FIL_S:
                return Integer.toString(configTexMinFilS);
            case TEX_MAG_FIL_B:
            case TEX_MAG_FIL_S:
            case TEX_MAG_FIL_N:
                return Integer.toString(configTexMagFilB);
            default:
                throw new IllegalArgumentException("Unknown option: " + var0);
        }
    }

    public static void setShaderPack(String var0) {
        currentShaderName = var0;
        shadersConfig.setProperty(EnumShaderOption.SHADER_PACK.getPropertyKey(), var0);
        loadShaderPack();
    }

    public static void loadShaderPack() {
        boolean var0 = shaderPackLoaded;
        boolean var1 = isOldLighting();
        if (mc.renderGlobal != null) {
            mc.renderGlobal.setDisplayListEntitiesDirty();
        }

        shaderPackLoaded = false;
        if (shaderPack != null) {
            shaderPack.close();
            shaderPack = null;
            shaderPackResources.clear();
            shaderPackDimensions.clear();
            shaderPackOptions = null;
            shaderPackOptionSliders = null;
            shaderPackProfiles = null;
            shaderPackGuiScreens = null;
            shaderPackProgramConditions.clear();
            shaderPackClouds.resetValue();
            shaderPackOldHandLight.resetValue();
            shaderPackDynamicHandLight.resetValue();
            shaderPackOldLighting.resetValue();
            popProgram();
            noiseTexturePath = null;
        }

        boolean var2 = false;
        if (Config.isCustomItems()) {
            SMCLog.info("Shaders can not be loaded, Antialiasing is enabled: " + Config.getAnisotropicFilterLevel() + "x");
            var2 = true;
        }

        if (Config.isSingleProcessor()) {
            SMCLog.info("Shaders can not be loaded, Anisotropic Filtering is enabled: " + Config.getMipmapLevels() + "x");
            var2 = true;
        }

        String var3 = shadersConfig.getProperty(EnumShaderOption.SHADER_PACK.getPropertyKey(), "(internal)");
        if (!var2) {
            shaderPack = getShaderPack(var3);
            shaderPackLoaded = shaderPack != null;
        }

        if (shaderPackLoaded) {
            SMCLog.info("Loaded shaderpack: " + getShaderPackName());
        } else {
            SMCLog.info("No shaderpack loaded.");
            shaderPack = new ShaderPackNone();
        }

        if (saveFinalShaders) {
            clearDirectory(new File(shaderPacksDir, "debug"));
        }

        loadShaderPackResources();
        loadShaderPackDimensions();
        shaderPackOptions = loadShaderPackOptions();
        loadShaderPackProperties();
        boolean var4 = shaderPackLoaded != var0;
        boolean var5 = isOldLighting() != var1;
        if (var4 || var5) {
            DefaultVertexFormats.updateVertexFormats();
            updateBlockLightLevel();
        }

        if (mc.getResourcePackRepository() != null) {
            CustomBlockLayers.update();
        }

        if (mc.renderGlobal != null) {
            mc.renderGlobal.resetClouds();
        }

        if ((var4 || var5) && mc.getResourceManager() != null) {
            mc.scheduleResourcesRefresh();
        }
    }

    public static IShaderPack getShaderPack(String var0) {
        if (var0 == null) {
            return null;
        }

        var0 = var0.trim();
        if (var0.isEmpty() || var0.equals("OFF")) {
            return null;
        }

        if (var0.equals("(internal)")) {
            return new ShaderPackDefault();
        }

        try {
            File var1 = new File(shaderPacksDir, var0);
            return var1.isDirectory()
                ? new ShaderPackFolder(var0, var1)
                : (var1.isFile() && var0.toLowerCase().endsWith(".zip") ? new ShaderPackZip(var0, var1) : null);
        } catch (Exception var2) {
            var2.printStackTrace();
            return null;
        }
    }

    public static IShaderPack getShaderPack() {
        return shaderPack;
    }

    private static void loadShaderPackDimensions() {
        shaderPackDimensions.clear();

        for (int var0 = -128; var0 <= 128; var0++) {
            String var1 = "/shaders/world" + var0;
            if (shaderPack.hasDirectory(var1)) {
                shaderPackDimensions.add(var0);
            }
        }

        if (shaderPackDimensions.size() > 0) {
            Integer[] var2 = shaderPackDimensions.toArray(new Integer[0]);
            Config.warn("[Shaders] Worlds: " + Config.arrayToString(var2));
        }
    }

    private static void loadShaderPackProperties() {
        shaderPackClouds.resetValue();
        shaderPackOldHandLight.resetValue();
        shaderPackDynamicHandLight.resetValue();
        shaderPackOldLighting.resetValue();
        shaderPackShadowTranslucent.resetValue();
        shaderPackUnderwaterOverlay.resetValue();
        shaderPackSun.resetValue();
        shaderPackMoon.resetValue();
        shaderPackVignette.resetValue();
        shaderPackBackFaceSolid.resetValue();
        shaderPackBackFaceCutout.resetValue();
        shaderPackBackFaceCutoutMipped.resetValue();
        shaderPackBackFaceTranslucent.resetValue();
        shaderPackRainDepth.resetValue();
        shaderPackBeaconBeamDepth.resetValue();
        shaderPackSeparateAo.resetValue();
        shaderPackFrustumCulling.resetValue();
        BlockAliases.reset();
        ItemAliases.reset();
        EntityAliases.reset();
        customUniforms = null;

        for (Program var3 : ProgramsAll) {
            var3.resetId();
        }

        if (shaderPack != null) {
            ItemAliases.update(shaderPack);
            EntityAliases.update(shaderPack);
            String var5 = "/shaders/shaders.properties";

            try {
                InputStream var6 = shaderPack.getResourceAsStream(var5);
                if (var6 == null) {
                    return;
                }

                var6 = MacroProcessor.process(var6, var5);
                PropertiesOrdered var8 = new PropertiesOrdered();
                var8.load(var6);
                var6.close();
                shaderPackClouds.loadFrom(var8);
                shaderPackOldHandLight.loadFrom(var8);
                shaderPackDynamicHandLight.loadFrom(var8);
                shaderPackOldLighting.loadFrom(var8);
                shaderPackShadowTranslucent.loadFrom(var8);
                shaderPackUnderwaterOverlay.loadFrom(var8);
                shaderPackSun.loadFrom(var8);
                shaderPackVignette.loadFrom(var8);
                shaderPackMoon.loadFrom(var8);
                shaderPackBackFaceSolid.loadFrom(var8);
                shaderPackBackFaceCutout.loadFrom(var8);
                shaderPackBackFaceCutoutMipped.loadFrom(var8);
                shaderPackBackFaceTranslucent.loadFrom(var8);
                shaderPackRainDepth.loadFrom(var8);
                shaderPackBeaconBeamDepth.loadFrom(var8);
                shaderPackSeparateAo.loadFrom(var8);
                shaderPackFrustumCulling.loadFrom(var8);
                shaderPackOptionSliders = ShaderPackParser.parseOptionSliders(var8, shaderPackOptions);
                shaderPackProfiles = ShaderPackParser.parseProfiles(var8, shaderPackOptions);
                shaderPackGuiScreens = ShaderPackParser.parseGuiScreens(var8, shaderPackProfiles, shaderPackOptions);
                shaderPackProgramConditions = ShaderPackParser.parseProgramConditions(var8, shaderPackOptions);
                customTexturesGbuffers = loadCustomTextures(var8, 0);
                customTexturesComposite = loadCustomTextures(var8, 1);
                customTexturesDeferred = loadCustomTextures(var8, 2);
                noiseTexturePath = var8.getProperty("texture.noise");
                if (noiseTexturePath != null) {
                    noiseTextureEnabled = true;
                }

                customUniforms = ShaderPackParser.parseCustomUniforms(var8);
                ShaderPackParser.parseAlphaStates(var8);
                ShaderPackParser.parseBlendStates(var8);
                ShaderPackParser.parseRenderScales(var8);
                ShaderPackParser.parseBuffersFlip(var8);
            } catch (IOException var4) {
                Config.error("[Shaders] Error reading: " + var5);
            }
        }
    }

    private static ICustomTexture[] loadCustomTextures(Properties var0, int var1) {
        String var2 = "texture." + STAGE_NAMES[var1] + ".";
        Set var3 = var0.keySet();
        ArrayList<ICustomTexture> var4 = new ArrayList<>();

        for (String var6 : (Iterable<String>)(Object)var3) {
            if (var6.startsWith(var2)) {
                String var7 = StrUtils.trimTrailing(var6, var2);
                var7 = StrUtils.removeSuffix(var7, new String[]{".0", ".1", ".2", ".3", ".4", ".5", ".6", ".7", ".8", ".9"});
                String var8 = var0.getProperty(var6).trim();
                int var9 = getTextureIndex(var1, var7);
                if (var9 < 0) {
                    SMCLog.warning("Invalid texture name: " + var6);
                } else {
                    ICustomTexture var10 = loadCustomTexture(var9, var8);
                    if (var10 != null) {
                        SMCLog.info("Custom texture: " + var6 + " = " + var8);
                        var4.add(var10);
                    }
                }
            }
        }

        return var4.size() == 0 ? null : var4.toArray(new ICustomTexture[0]);
    }

    private static ICustomTexture loadCustomTexture(int var0, String var1) {
        if (var1 == null) {
            return null;
        }

        var1 = var1.trim();
        return var1.indexOf(58) >= 0
            ? loadCustomTextureLocation(var0, var1)
            : (var1.indexOf(32) >= 0 ? loadCustomTextureRaw(var0, var1) : loadCustomTextureShaders(var0, var1));
    }

    private static ICustomTexture loadCustomTextureLocation(int var0, String var1) {
        String var2 = var1.trim();
        byte var3 = 0;
        if (var2.startsWith("minecraft:textures/")) {
            var2 = StrUtils.removePrefix(var2, ".png");
            if (var2.endsWith("_n.png")) {
                var2 = StrUtils.replaceSuffix(var2, "_n.png", ".png");
                var3 = 1;
            } else if (var2.endsWith("_s.png")) {
                var2 = StrUtils.replaceSuffix(var2, "_s.png", ".png");
                var3 = 2;
            }
        }

        ResourceLocation var4 = new ResourceLocation(var2);
        return new CustomTextureLocation(var0, var4, var3);
    }

    private static ICustomTexture loadCustomTextureRaw(int var0, String var1) {
        ConnectedParser var2 = new ConnectedParser("Shaders");
        String[] var3 = Config.tokenize(var1, " ");
        ArrayDeque var4 = new ArrayDeque<>(Arrays.asList(var3));
        String var5 = (String)var4.poll();
        TextureType var6 = (TextureType)var2.parseEnum((String)var4.poll(), TextureType.values(), "texture type");
        if (var6 == null) {
            SMCLog.warning("Invalid raw texture type: " + var1);
            return null;
        }

        InternalFormat var7 = (InternalFormat)var2.parseEnum((String)var4.poll(), InternalFormat.values(), "internal format");
        if (var7 == null) {
            SMCLog.warning("Invalid raw texture internal format: " + var1);
            return null;
        }

        int var8 = 0;
        int var9 = 0;
        int var10 = 0;
        switch (var6) {
            case TEXTURE_1D:
                var8 = var2.parseInt((String)var4.poll(), -1);
                break;
            case TEXTURE_2D:
            case TEXTURE_RECTANGLE:
                var8 = var2.parseInt((String)var4.poll(), -1);
                var9 = var2.parseInt((String)var4.poll(), -1);
                break;
            case TEXTURE_3D:
                var8 = var2.parseInt((String)var4.poll(), -1);
                var9 = var2.parseInt((String)var4.poll(), -1);
                var10 = var2.parseInt((String)var4.poll(), -1);
                break;
            default:
                SMCLog.warning("Invalid raw texture type: " + var6);
                return null;
        }

        if (var8 >= 0 && var9 >= 0 && var10 >= 0) {
            PixelFormat var11 = (PixelFormat)var2.parseEnum((String)var4.poll(), PixelFormat.values(), "pixel format");
            if (var11 == null) {
                SMCLog.warning("Invalid raw texture pixel format: " + var1);
                return null;
            } else {
                PixelType var12 = (PixelType)var2.parseEnum((String)var4.poll(), PixelType.values(), "pixel type");
                if (var12 == null) {
                    SMCLog.warning("Invalid raw texture pixel type: " + var1);
                    return null;
                } else if (!var4.isEmpty()) {
                    SMCLog.warning("Invalid raw texture, too many parameters: " + var1);
                    return null;
                } else {
                    return loadCustomTextureRaw(var0, var1, var5, var6, var7, var8, var9, var10, var11, var12);
                }
            }
        } else {
            SMCLog.warning("Invalid raw texture size: " + var1);
            return null;
        }
    }

    private static ICustomTexture loadCustomTextureRaw(
        int var0, String var1, String var2, TextureType var3, InternalFormat var4, int var5, int var6, int var7, PixelFormat var8, PixelType var9
    ) {
        try {
            String var10 = "shaders/" + StrUtils.trimTrailing(var2, "/");
            InputStream var11 = shaderPack.getResourceAsStream(var10);
            if (var11 == null) {
                SMCLog.warning("Raw texture not found: " + var2);
                return null;
            } else {
                byte[] var12 = Config.readAll(var11);
                IOUtils.closeQuietly(var11);
                ByteBuffer var13 = GLAllocation.createDirectByteBuffer(var12.length);
                var13.put(var12);
                var13.flip();
                TextureMetadataSection var14 = SimpleShaderTexture.loadTextureMetadataSection(var10, new TextureMetadataSection(true, true, new ArrayList<>()));
                return new CustomTextureRaw(var3, var4, var5, var6, var7, var8, var9, var13, var0, var14.getTextureBlur(), var14.getTextureClamp());
            }
        } catch (IOException var15) {
            SMCLog.warning("Error loading raw texture: " + var2);
            SMCLog.warning(var15.getClass().getName() + ": " + var15.getMessage());
            return null;
        }
    }

    private static ICustomTexture loadCustomTextureShaders(int var0, String var1) {
        var1 = var1.trim();
        if (var1.indexOf(46) < 0) {
            var1 = var1 + ".png";
        }

        try {
            String var2 = "shaders/" + StrUtils.trimTrailing(var1, "/");
            InputStream var3 = shaderPack.getResourceAsStream(var2);
            if (var3 == null) {
                SMCLog.warning("Texture not found: " + var1);
                return null;
            } else {
                IOUtils.closeQuietly(var3);
                SimpleShaderTexture var4 = new SimpleShaderTexture(var2);
                var4.loadTexture(mc.getResourceManager());
                return new CustomTexture(var0, var2, var4);
            }
        } catch (IOException var5) {
            SMCLog.warning("Error loading texture: " + var1);
            SMCLog.warning(var5.getClass().getName() + ": " + var5.getMessage());
            return null;
        }
    }

    private static int getTextureIndex(int var0, String var1) {
        if (var0 == 0) {
            if (var1.equals("texture")) {
                return 0;
            }

            if (var1.equals("lightmap")) {
                return 1;
            }

            if (var1.equals("normals")) {
                return 2;
            }

            if (var1.equals("specular")) {
                return 3;
            }

            if (var1.equals("shadowtex0") || var1.equals("watershadow")) {
                return 4;
            }

            if (var1.equals("shadow")) {
                return waterShadowEnabled ? 5 : 4;
            }

            if (var1.equals("shadowtex1")) {
                return 5;
            }

            if (var1.equals("depthtex0")) {
                return 6;
            }

            if (var1.equals("gaux1")) {
                return 7;
            }

            if (var1.equals("gaux2")) {
                return 8;
            }

            if (var1.equals("gaux3")) {
                return 9;
            }

            if (var1.equals("gaux4")) {
                return 10;
            }

            if (var1.equals("depthtex1")) {
                return 12;
            }

            if (var1.equals("shadowcolor0") || var1.equals("shadowcolor")) {
                return 13;
            }

            if (var1.equals("shadowcolor1")) {
                return 14;
            }

            if (var1.equals("noisetex")) {
                return 15;
            }
        }

        if (var0 == 1 || var0 == 2) {
            if (var1.equals("colortex0")) {
                return 0;
            }

            if (var1.equals("colortex1") || var1.equals("gdepth")) {
                return 1;
            }

            if (var1.equals("colortex2") || var1.equals("gnormal")) {
                return 2;
            }

            if (var1.equals("colortex3") || var1.equals("composite")) {
                return 3;
            }

            if (var1.equals("shadowtex0") || var1.equals("watershadow")) {
                return 4;
            }

            if (var1.equals("shadow")) {
                return waterShadowEnabled ? 5 : 4;
            }

            if (var1.equals("shadowtex1")) {
                return 5;
            }

            if (var1.equals("depthtex0") || var1.equals("gdepthtex")) {
                return 6;
            }

            if (var1.equals("colortex4") || var1.equals("gaux1")) {
                return 7;
            }

            if (var1.equals("colortex5") || var1.equals("gaux2")) {
                return 8;
            }

            if (var1.equals("colortex6") || var1.equals("gaux3")) {
                return 9;
            }

            if (var1.equals("colortex7") || var1.equals("gaux4")) {
                return 10;
            }

            if (var1.equals("depthtex1")) {
                return 11;
            }

            if (var1.equals("depthtex2")) {
                return 12;
            }

            if (var1.equals("shadowcolor0") || var1.equals("shadowcolor")) {
                return 13;
            }

            if (var1.equals("shadowcolor1")) {
                return 14;
            }

            if (var1.equals("noisetex")) {
                return 15;
            }
        }

        return -1;
    }

    private static void bindCustomTextures(ICustomTexture[] var0) {
        if (var0 != null) {
            for (ICustomTexture var4 : var0) {
                GlStateManager.setActiveTexture(33984 + var4.getTextureUnit());
                int var5 = var4.getTextureId();
                int var6 = var4.getTarget();
                if (var6 == 3553) {
                    GlStateManager.bindTexture(var5);
                } else {
                    GL11.glBindTexture(var6, var5);
                }
            }
        }
    }

    private static void popProgram() {
        deleteCustomTextures(customTexturesGbuffers);
        deleteCustomTextures(customTexturesComposite);
        deleteCustomTextures(customTexturesDeferred);
        customTexturesGbuffers = null;
        customTexturesComposite = null;
        customTexturesDeferred = null;
    }

    private static void deleteCustomTextures(ICustomTexture[] var0) {
        if (var0 != null) {
            for (ICustomTexture var4 : var0) {
                var4.deleteTexture();
            }
        }
    }

    public static ShaderOption[] getShaderPackOptions(String var0) {
        ShaderOption[] var1 = (ShaderOption[])shaderPackOptions.clone();
        if (shaderPackGuiScreens == null) {
            if (shaderPackProfiles != null) {
                ShaderOptionProfile var11 = new ShaderOptionProfile(shaderPackProfiles, var1);
                var1 = (ShaderOption[])Config.addObjectToArray(var1, var11, 0);
            }

            return getChangedOptions(var1);
        } else {
            String var2 = var0 != null ? "screen." + var0 : "screen";
            ScreenShaderOptions var3 = shaderPackGuiScreens.get(var2);
            if (var3 == null) {
                return new ShaderOption[0];
            }

            ShaderOption[] var4 = var3.getShaderOptions();
            ArrayList var5 = new ArrayList();

            for (ShaderOption var9 : var4) {
                if (var9 == null) {
                    var5.add(null);
                } else if (var9 instanceof ShaderOptionRest) {
                    ShaderOption[] var10 = getShaderOptionsRest(shaderPackGuiScreens, var1);
                    var5.addAll(Arrays.asList(var10));
                } else {
                    var5.add(var9);
                }
            }

            return (ShaderOption[])var5.toArray(new ShaderOption[0]);
        }
    }

    public static int getShaderPackColumns(String var0, int var1) {
        String var2 = var0 != null ? "screen." + var0 : "screen";
        if (shaderPackGuiScreens == null) {
            return var1;
        }

        ScreenShaderOptions var3 = shaderPackGuiScreens.get(var2);
        return var3 == null ? var1 : var3.getColumns();
    }

    private static ShaderOption[] getShaderOptionsRest(Map<String, ScreenShaderOptions> var0, ShaderOption[] var1) {
        HashSet var2 = new HashSet();

        for (String var4 : var0.keySet()) {
            ScreenShaderOptions var5 = (ScreenShaderOptions)var0.get(var4);
            ShaderOption[] var6 = var5.getShaderOptions();

            for (ShaderOption var10 : var6) {
                if (var10 != null) {
                    var2.add(var10.getName());
                }
            }
        }

        ArrayList var11 = new ArrayList();

        for (ShaderOption var15 : var1) {
            if (var15.isEnabled()) {
                String var16 = var15.getName();
                if (!var2.contains(var16)) {
                    var11.add(var15);
                }
            }
        }

        return (ShaderOption[])var11.toArray(new ShaderOption[0]);
    }

    public static ShaderOption getShaderOption(String var0) {
        return ShaderUtils.getShaderOption(var0, shaderPackOptions);
    }

    public static ShaderOption[] getShaderPackOptions() {
        return shaderPackOptions;
    }

    public static boolean isShaderPackOptionSlider(String var0) {
        return shaderPackOptionSliders != null && shaderPackOptionSliders.contains(var0);
    }

    private static ShaderOption[] getChangedOptions(ShaderOption[] var0) {
        ArrayList var1 = new ArrayList();

        for (ShaderOption var5 : var0) {
            if (var5.isEnabled()) {
                var1.add(var5);
            }
        }

        return (ShaderOption[])var1.toArray(new ShaderOption[0]);
    }

    public static void endWater() {
        saveShaderPackOptions(shaderPackOptions, shaderPack);
    }

    private static void saveShaderPackOptions(ShaderOption[] var0, IShaderPack var1) {
        PropertiesOrdered var2 = new PropertiesOrdered();
        if (shaderPackOptions != null) {
            for (ShaderOption var6 : var0) {
                if (var6.isChanged() && var6.checkUsed()) {
                    var2.setProperty(var6.getName(), var6.getDescription());
                }
            }
        }

        try {
            saveOptionProperties(var1, var2);
        } catch (IOException var7) {
            Config.error("[Shaders] Error saving configuration for " + shaderPack.getName());
            var7.printStackTrace();
        }
    }

    private static void saveOptionProperties(IShaderPack var0, Properties var1) throws IOException {
        String var2 = "shaderpacks/" + var0.getName() + ".txt";
        File var3 = new File(Minecraft.getMinecraft().mcDataDir, var2);
        if (var1.isEmpty()) {
            var3.delete();
        } else {
            FileOutputStream var4 = new FileOutputStream(var3);
            var1.store(var4, null);
            var4.flush();
            var4.close();
        }
    }

    private static ShaderOption[] loadShaderPackOptions() {
        try {
            String[] var0 = programs.getProgramNames();
            ShaderOption[] var1 = ShaderPackParser.parseShaderPackOptions(shaderPack, var0, shaderPackDimensions);
            Properties var2 = loadOptionProperties(shaderPack);

            for (ShaderOption var6 : var1) {
                String var7 = var2.getProperty(var6.getName());
                if (var7 != null) {
                    var6.resetValue();
                    if (!var6.isValidValue(var7)) {
                        Config.error("[Shaders] Invalid value, option: " + var6.getName() + ", value: " + var7);
                    }
                }
            }

            return var1;
        } catch (IOException var8) {
            Config.error("[Shaders] Error reading configuration for " + shaderPack.getName());
            var8.printStackTrace();
            return null;
        }
    }

    private static Properties loadOptionProperties(IShaderPack var0) throws IOException {
        PropertiesOrdered var1 = new PropertiesOrdered();
        String var2 = "shaderpacks/" + var0.getName() + ".txt";
        File var3 = new File(Minecraft.getMinecraft().mcDataDir, var2);
        if (var3.exists() && var3.isFile() && var3.canRead()) {
            FileInputStream var4 = new FileInputStream(var3);
            var1.load(var4);
            var4.close();
            return var1;
        } else {
            return var1;
        }
    }

    public static ShaderOption[] getVisibleOptions(ShaderOption[] var0) {
        ArrayList var1 = new ArrayList();

        for (ShaderOption var5 : var0) {
            if (var5.checkUsed() && var5.isChanged()) {
                var1.add(var5);
            }
        }

        return (ShaderOption[])var1.toArray(new ShaderOption[0]);
    }

    private static String applyOptions(String var0, ShaderOption[] var1) {
        if (var1 != null && var1.length > 0) {
            for (ShaderOption var5 : var1) {
                if (var5.matchesLine(var0)) {
                    var0 = var5.getValue();
                    break;
                }
            }
        }

        return var0;
    }

    public static ArrayList listOfShaders() {
        ArrayList var0 = new ArrayList();
        var0.add("OFF");
        var0.add("(internal)");
        int var1 = var0.size();

        try {
            if (!shaderPacksDir.exists()) {
                shaderPacksDir.mkdir();
            }

            File[] var2 = shaderPacksDir.listFiles();

            for (File var6 : var2) {
                String var7 = var6.getName();
                if (var6.isDirectory()) {
                    if (!var7.equals("debug")) {
                        File var8 = new File(var6, "shaders");
                        if (var8.exists() && var8.isDirectory()) {
                            var0.add(var7);
                        }
                    }
                } else if (var6.isFile() && var7.toLowerCase().endsWith(".zip")) {
                    var0.add(var7);
                }
            }
        } catch (Exception var9) {
        }

        List var10 = var0.subList(var1, var0.size());
        var10.sort(String.CASE_INSENSITIVE_ORDER);
        return var0;
    }

    public static int checkFramebufferStatus(String var0) {
        int var1 = EXTFramebufferObject.glCheckFramebufferStatusEXT(36160);
        if (var1 != 36053) {
            System.err.format("FramebufferStatus 0x%04X at %s\n", var1, var0);
        }

        return var1;
    }

    public static int checkGLError(String var0) {
        int var1 = GlStateManager.glGetError();
        if (var1 != 0 && GlErrors.isEnabled(var1)) {
            String var2 = Config.getGlErrorString(var1);
            String var3 = getErrorInfo(var1, var0);
            String var4 = String.format("OpenGL error: %s (%s)%s, at: %s", var1, var2, var3, var0);
            SMCLog.severe(var4);
            if (Config.isAlternateBlocks() && TimedEvent.isActive("ShowGlErrorShaders", 10000L)) {
                String var5 = I18n.format("of.message.openglError", var1, var2);
                printChat(var5);
            }
        }

        return var1;
    }

    private static String getErrorInfo(int var0, String var1) {
        StringBuilder var2 = new StringBuilder();
        if (var0 == 1286) {
            int var3 = EXTFramebufferObject.glCheckFramebufferStatusEXT(36160);
            String var4 = getFramebufferStatusText(var3);
            String var5 = ", fbStatus: " + var3 + " (" + var4 + ")";
            var2.append(var5);
        }

        String var6 = activeProgram.getName();
        if (var6.isEmpty()) {
            var6 = "none";
        }

        var2.append(", program: ").append(var6);
        Program var7 = getProgramById(activeProgramID);
        if (var7 != activeProgram) {
            String var8 = var7.getName();
            if (var8.isEmpty()) {
                var8 = "none";
            }

            var2.append(" (").append(var8).append(")");
        }

        if (var1.equals("setDrawBuffers")) {
            var2.append(", drawBuffers: ").append(activeProgram.getDrawBufSettings());
        }

        return var2.toString();
    }

    private static Program getProgramById(int var0) {
        for (Program var4 : ProgramsAll) {
            if (var4.getId() == var0) {
                return var4;
            }
        }

        return ProgramNone;
    }

    private static String getFramebufferStatusText(int var0) {
        switch (var0) {
            case 33305:
                return "Undefined";
            case 36053:
                return "Complete";
            case 36054:
                return "Incomplete attachment";
            case 36055:
                return "Incomplete missing attachment";
            case 36059:
                return "Incomplete draw buffer";
            case 36060:
                return "Incomplete read buffer";
            case 36061:
                return "Unsupported";
            case 36182:
                return "Incomplete multisample";
            case 36264:
                return "Incomplete layer targets";
            default:
                return "Unknown";
        }
    }

    private static void printChat(String var0) {
        mc.ingameGUI.getChatGUI().printChatMessage(new ChatComponentText(var0));
    }

    private static void printChatAndLogError(String var0) {
        SMCLog.severe(var0);
        mc.ingameGUI.getChatGUI().printChatMessage(new ChatComponentText(var0));
    }

    public static void printIntBuffer(String var0, IntBuffer var1) {
        StringBuilder var2 = new StringBuilder(128);
        var2.append(var0).append(" [pos ").append(var1.position()).append(" lim ").append(var1.limit()).append(" cap ").append(var1.capacity()).append(" :");
        int var3 = var1.limit();

        for (int var4 = 0; var4 < var3; var4++) {
            var2.append(" ").append(var1.get(var4));
        }

        var2.append("]");
        SMCLog.info(var2.toString());
    }

    public static void startup(Minecraft var0) {
        checkShadersModInstalled();
        mc = var0;
        capabilities = com.moon.client.render.DisplayCompat.getCapabilities();
        glVersionString = GL11.glGetString(7938);
        glVendorString = GL11.glGetString(7936);
        glRendererString = GL11.glGetString(7937);
        SMCLog.info("OpenGL Version: " + glVersionString);
        SMCLog.info("Vendor:  " + glVendorString);
        SMCLog.info("Renderer: " + glRendererString);
        SMCLog.info(
            "Capabilities: "
                + (capabilities.OpenGL20 ? " 2.0 " : " - ")
                + (capabilities.OpenGL21 ? " 2.1 " : " - ")
                + (capabilities.OpenGL30 ? " 3.0 " : " - ")
                + (capabilities.OpenGL32 ? " 3.2 " : " - ")
                + (capabilities.OpenGL40 ? " 4.0 " : " - ")
        );
        SMCLog.info("GL_MAX_DRAW_BUFFERS: " + GL11.glGetInteger(34852));
        SMCLog.info("GL_MAX_COLOR_ATTACHMENTS_EXT: " + GL11.glGetInteger(36063));
        SMCLog.info("GL_MAX_TEXTURE_IMAGE_UNITS: " + GL11.glGetInteger(34930));
        hasGlGenMipmap = capabilities.OpenGL30;
        loadConfig();
    }

    public static void updateBlockLightLevel() {
        if (isOldLighting()) {
            blockLightLevel05 = 0.5F;
            blockLightLevel06 = 0.6F;
            blockLightLevel08 = 0.8F;
        } else {
            blockLightLevel05 = 1.0F;
            blockLightLevel06 = 1.0F;
            blockLightLevel08 = 1.0F;
        }
    }

    public static boolean isOldHandLight() {
        return !configOldHandLight.isFalse() ? configOldHandLight.isDefault() : shaderPackOldHandLight.isFalse() || shaderPackOldHandLight.isDefault();
    }

    public static boolean isDynamicHandLight() {
        return shaderPackDynamicHandLight.isFalse() || shaderPackDynamicHandLight.isDefault();
    }

    public static boolean isOldLighting() {
        return !configOldLighting.isFalse() ? configOldLighting.isDefault() : shaderPackOldLighting.isFalse() || shaderPackOldLighting.isDefault();
    }

    public static boolean isFrustumCulling() {
        return !shaderPackShadowTranslucent.isTrue();
    }

    public static boolean isRenderShadowTranslucent() {
        return !shaderPackUnderwaterOverlay.isTrue();
    }

    public static boolean isUnderwaterOverlay() {
        return !shaderPackSun.isTrue();
    }

    public static boolean isSun() {
        return !shaderPackMoon.isTrue();
    }

    public static boolean isMoon() {
        return !shaderPackVignette.isTrue();
    }

    public static boolean isRenderBackFace(EnumWorldBlockLayer var0) {
        switch (var0) {
            case SOLID:
                return shaderPackBackFaceSolid.isDefault();
            case CUTOUT:
                return shaderPackBackFaceCutout.isDefault();
            case CUTOUT_MIPPED:
                return shaderPackBackFaceCutoutMipped.isDefault();
            case TRANSLUCENT:
                return shaderPackBackFaceTranslucent.isDefault();
            default:
                return false;
        }
    }

    public static boolean isRainDepth() {
        return shaderPackRainDepth.isDefault();
    }

    public static boolean isBeaconBeamDepth() {
        return shaderPackBeaconBeamDepth.isDefault();
    }

    public static boolean isSeparateAo() {
        return shaderPackSeparateAo.isDefault();
    }

    public static boolean isVignette() {
        return !shaderPackFrustumCulling.isTrue();
    }

    public static void init() {
        boolean var0;
        if (!isInitializedOnce) {
            isInitializedOnce = true;
            var0 = true;
        } else {
            var0 = false;
        }

        if (!isShaderPackInitialized) {
            checkGLError("Shaders.init pre");
            if (getShaderPackName() != null) {
            }

            if (!capabilities.OpenGL20) {
                printChatAndLogError("No OpenGL 2.0");
            }

            if (!capabilities.GL_EXT_framebuffer_object) {
                printChatAndLogError("No EXT_framebuffer_object");
            }

            dfbDrawBuffers.position(0).limit(8);
            dfbColorTextures.position(0).limit(16);
            dfbDepthTextures.position(0).limit(3);
            sfbDrawBuffers.position(0).limit(8);
            sfbDepthTextures.position(0).limit(2);
            sfbColorTextures.position(0).limit(8);
            usedColorBuffers = 4;
            usedDepthBuffers = 1;
            usedShadowColorBuffers = 0;
            usedShadowDepthBuffers = 0;
            usedColorAttachs = 1;
            usedDrawBuffers = 1;
            Arrays.fill(gbuffersFormat, 6408);
            Arrays.fill(gbuffersClear, true);
            Arrays.fill(gbuffersClearColor, null);
            Arrays.fill(shadowHardwareFilteringEnabled, false);
            Arrays.fill(shadowMipmapEnabled, false);
            Arrays.fill(shadowFilterNearest, false);
            Arrays.fill(shadowColorMipmapEnabled, false);
            Arrays.fill(shadowColorFilterNearest, false);
            centerDepthSmoothEnabled = false;
            noiseTextureEnabled = false;
            sunPathRotation = 0.0F;
            shadowIntervalSize = 2.0F;
            shadowMapWidth = 1024;
            shadowMapHeight = 1024;
            spShadowMapWidth = 1024;
            spShadowMapHeight = 1024;
            shadowMapFOV = 90.0F;
            shadowMapHalfPlane = 160.0F;
            shadowMapIsOrtho = true;
            shadowDistanceRenderMul = -1.0F;
            aoLevel = -1.0F;
            useEntityAttrib = false;
            useMidTexCoordAttrib = false;
            useTangentAttrib = false;
            waterShadowEnabled = false;
            hasGeometryShaders = false;
            updateBlockLightLevel();
            Smoother.resetValues();
            shaderUniforms.reset();
            if (customUniforms != null) {
                customUniforms.reset();
            }

            ShaderProfile var1 = ShaderUtils.detectProfile(shaderPackProfiles, shaderPackOptions, false);
            String var2 = "";
            if (currentWorld != null) {
                int var3 = currentWorld.provider.getDimensionId();
                if (shaderPackDimensions.contains(var3)) {
                    var2 = "world" + var3 + "/";
                }
            }

            for (Program var6 : ProgramsAll) {
                var6.resetProperties();
                var6.resetConfiguration();
                if (var6.getProgramStage() != ProgramStage.NONE) {
                    String var7 = var6.getName();
                    String var8 = var2 + var7;
                    boolean var9 = true;
                    if (shaderPackProgramConditions.containsKey(var8)) {
                        var9 = var9 && shaderPackProgramConditions.get(var8).eval();
                    }

                    if (var1 != null) {
                        var9 = var9 && !var1.isProgramDisabled(var8);
                    }

                    if (!var9) {
                        SMCLog.info("Program disabled: " + var8);
                        var7 = "<disabled>";
                        var8 = var2 + var7;
                    }

                    String var10 = "/shaders/" + var8;
                    String var11 = var10 + ".vsh";
                    String var12 = var10 + ".gsh";
                    String var13 = var10 + ".fsh";
                    setupProgram(var6, var11, var12, var13);
                    int var14 = var6.getId();
                    if (var14 > 0) {
                        SMCLog.info("Program loaded: " + var8);
                    }

                    initDrawBuffers(var6);
                    updateToggleBuffers(var6);
                }
            }

            hasDeferredPrograms = false;

            for (Program var24 : ProgramsDeferred) {
                if (var24.getId() != 0) {
                    hasDeferredPrograms = true;
                    break;
                }
            }

            usedColorAttachs = usedColorBuffers;
            shadowPassInterval = usedShadowDepthBuffers > 0 ? 1 : 0;
            shouldSkipDefaultShadow = usedShadowDepthBuffers > 0;
            SMCLog.info("usedColorBuffers: " + usedColorBuffers);
            SMCLog.info("usedDepthBuffers: " + usedDepthBuffers);
            SMCLog.info("usedShadowColorBuffers: " + usedShadowColorBuffers);
            SMCLog.info("usedShadowDepthBuffers: " + usedShadowDepthBuffers);
            SMCLog.info("usedColorAttachs: " + usedColorAttachs);
            SMCLog.info("usedDrawBuffers: " + usedDrawBuffers);
            dfbDrawBuffers.position(0).limit(usedDrawBuffers);
            dfbColorTextures.position(0).limit(usedColorBuffers * 2);
            dfbColorTexturesFlip.reset();

            for (int var17 = 0; var17 < usedDrawBuffers; var17++) {
                dfbDrawBuffers.put(var17, 36064 + var17);
            }

            int var18 = GL11.glGetInteger(34852);
            if (usedDrawBuffers > var18) {
                printChatAndLogError("[Shaders] Error: Not enough draw buffers, needed: " + usedDrawBuffers + ", available: " + var18);
            }

            sfbDrawBuffers.position(0).limit(usedShadowColorBuffers);

            for (int var20 = 0; var20 < usedShadowColorBuffers; var20++) {
                sfbDrawBuffers.put(var20, 36064 + var20);
            }

            for (Program var27 : ProgramsAll) {
                Program var28 = var27;

                while (var28.getId() == 0 && var28.getProgramBackup() != var28) {
                    var28 = var28.getProgramBackup();
                }

                if (var28 != var27 && var27 != ProgramShadow) {
                    var27.copyFrom(var28);
                }
            }

            resizeShadow();
            beginClouds();
            if (noiseTextureEnabled) {
                setupNoiseTexture();
            }

            if (defaultTexture == null) {
                defaultTexture = ShadersTex.createDefaultTexture();
            }

            GlStateManager.pushMatrix();
            GlStateManager.rotate(-90.0F, 0.0F, 1.0F, 0.0F);
            preCelestialRotate();
            postCelestialRotate();
            GlStateManager.popMatrix();
            isShaderPackInitialized = true;
            loadEntityDataMap();
            resetDisplayLists();
            if (!var0) {
            }

            checkGLError("Shaders.init");
        }
    }

    private static void initDrawBuffers(Program var0) {
        int var1 = GL11.glGetInteger(34852);
        Arrays.fill(var0.getToggleColorTextures(), false);
        if (var0 == ProgramFinal) {
            var0.setDrawBuffers(null);
        } else if (var0.getId() == 0) {
            if (var0 == ProgramShadow) {
                var0.setDrawBuffers(drawBuffersNone);
            } else {
                var0.setDrawBuffers(drawBuffersColorAtt0);
            }
        } else {
            String var2 = var0.getDrawBufSettings();
            if (var2 == null) {
                if (var0 != ProgramShadow && var0 != ProgramShadowSolid && var0 != ProgramShadowCutout) {
                    var0.setDrawBuffers(dfbDrawBuffers);
                    usedDrawBuffers = usedColorBuffers;
                    Arrays.fill(var0.getToggleColorTextures(), 0, usedColorBuffers, true);
                } else {
                    var0.setDrawBuffers(sfbDrawBuffers);
                }
            } else {
                IntBuffer var3 = var0.getDrawBuffersBuffer();
                int var4 = var2.length();
                usedDrawBuffers = Math.max(usedDrawBuffers, var4);
                var4 = Math.min(var4, var1);
                var0.setDrawBuffers(var3);
                var3.limit(var4);

                for (int var5 = 0; var5 < var4; var5++) {
                    int var6 = getDrawBuffer(var0, var2, var5);
                    var3.put(var5, var6);
                }
            }
        }
    }

    private static int getDrawBuffer(Program var0, String var1, int var2) {
        int var3 = 0;
        if (var2 < var1.length()) {
            int var4 = var1.charAt(var2) - '0';
            if (var0 == ProgramShadow) {
                if (var4 >= 0 && var4 <= 1) {
                    var3 = var4 + 36064;
                    usedShadowColorBuffers = Math.max(usedShadowColorBuffers, var4);
                }
            } else if (var4 >= 0 && var4 <= 7) {
                var0.getToggleColorTextures()[var4] = true;
                var3 = var4 + 36064;
                usedColorAttachs = Math.max(usedColorAttachs, var4);
                usedColorBuffers = Math.max(usedColorBuffers, var4);
            }
        }

        return var3;
    }

    private static void updateToggleBuffers(Program var0) {
        boolean[] var1 = var0.getToggleColorTextures();
        Boolean[] var2 = var0.getBuffersFlip();

        for (int var3 = 0; var3 < var2.length; var3++) {
            Boolean var4 = var2[var3];
            if (var4 != null) {
                var1[var3] = var4;
            }
        }
    }

    public static void resetDisplayLists() {
        SMCLog.info("Reset model renderers");
        countResetDisplayLists++;
        SMCLog.info("Reset world renderers");
        mc.renderGlobal.loadRenderers();
    }

    private static void setupProgram(Program var0, String var1, String var2, String var3) {
        checkGLError("pre setupProgram");
        int var4 = ARBShaderObjects.glCreateProgramObjectARB();
        checkGLError("create");
        if (var4 != 0) {
            progUseEntityAttrib = false;
            progUseMidTexCoordAttrib = false;
            progUseTangentAttrib = false;
            int var5 = createVertShader(var0, var1);
            int var6 = createGeomShader(var0, var2);
            int var7 = createFragShader(var0, var3);
            checkGLError("create");
            if (var5 == 0 && var6 == 0 && var7 == 0) {
                ARBShaderObjects.glDeleteObjectARB(var4);
                boolean var11 = false;
                var0.resetProperties();
            } else {
                if (var5 != 0) {
                    ARBShaderObjects.glAttachObjectARB(var4, var5);
                    checkGLError("attach");
                }

                if (var6 != 0) {
                    ARBShaderObjects.glAttachObjectARB(var4, var6);
                    checkGLError("attach");
                    if (progArbGeometryShader4) {
                        ARBGeometryShader4.glProgramParameteriARB(var4, 36315, 4);
                        ARBGeometryShader4.glProgramParameteriARB(var4, 36316, 5);
                        ARBGeometryShader4.glProgramParameteriARB(var4, 36314, progMaxVerticesOut);
                        checkGLError("arbGeometryShader4");
                    }

                    hasGeometryShaders = true;
                }

                if (var7 != 0) {
                    ARBShaderObjects.glAttachObjectARB(var4, var7);
                    checkGLError("attach");
                }

                if (progUseEntityAttrib) {
                    ARBVertexShader.glBindAttribLocationARB(var4, entityAttrib, "mc_Entity");
                    checkGLError("mc_Entity");
                }

                if (progUseMidTexCoordAttrib) {
                    ARBVertexShader.glBindAttribLocationARB(var4, midTexCoordAttrib, "mc_midTexCoord");
                    checkGLError("mc_midTexCoord");
                }

                if (progUseTangentAttrib) {
                    ARBVertexShader.glBindAttribLocationARB(var4, tangentAttrib, "at_tangent");
                    checkGLError("at_tangent");
                }

                ARBShaderObjects.glLinkProgramARB(var4);
                if (GL20.glGetProgrami(var4, 35714) != 1) {
                    SMCLog.severe("Error linking program: " + var4 + " (" + var0.getName() + ")");
                }

                printLogInfo(var4, var0.getName());
                if (var5 != 0) {
                    ARBShaderObjects.glDetachObjectARB(var4, var5);
                    ARBShaderObjects.glDeleteObjectARB(var5);
                }

                if (var6 != 0) {
                    ARBShaderObjects.glDetachObjectARB(var4, var6);
                    ARBShaderObjects.glDeleteObjectARB(var6);
                }

                if (var7 != 0) {
                    ARBShaderObjects.glDetachObjectARB(var4, var7);
                    ARBShaderObjects.glDeleteObjectARB(var7);
                }

                var0.setId(var4);
                var0.setRef(var4);
                useProgram(var0);
                ARBShaderObjects.glValidateProgramARB(var4);
                useProgram(ProgramNone);
                printLogInfo(var4, var0.getName());
                int var8 = GL20.glGetProgrami(var4, 35715);
                if (var8 != 1) {
                    String var9 = "\"";
                    printChatAndLogError("[Shaders] Error: Invalid program " + var9 + var0.getName() + var9);
                    ARBShaderObjects.glDeleteObjectARB(var4);
                    boolean var10 = false;
                    var0.resetProperties();
                }
            }
        }
    }

    private static int createVertShader(Program var0, String var1) {
        int var2 = ARBShaderObjects.glCreateShaderObjectARB(35633);
        if (var2 == 0) {
            return 0;
        }

        StringBuilder var3 = new StringBuilder(131072);
        BufferedReader var4 = null;

        try {
            var4 = new BufferedReader(getShaderReader(var1));
        } catch (Exception var10) {
            ARBShaderObjects.glDeleteObjectARB(var2);
            return 0;
        }

        ShaderOption[] var5 = getVisibleOptions(shaderPackOptions);
        ArrayList var6 = new ArrayList();
        if (var4 != null) {
            try {
                var4 = ShaderPackParser.resolveIncludes(var4, var1, shaderPack, 0, var6, 0);
                MacroState var7 = new MacroState();

                while (true) {
                    String var8 = var4.readLine();
                    if (var8 == null) {
                        var4.close();
                        break;
                    }

                    var8 = applyOptions(var8, var5);
                    var3.append(var8).append('\n');
                    if (var7.processLine(var8)) {
                        ShaderLine var9 = ShaderParser.parseLine(var8);
                        if (var9 != null) {
                            if (var9.isAttribute("mc_Entity")) {
                                useEntityAttrib = true;
                                progUseEntityAttrib = true;
                            } else if (var9.isAttribute("mc_midTexCoord")) {
                                useMidTexCoordAttrib = true;
                                progUseMidTexCoordAttrib = true;
                            } else if (var9.isAttribute("at_tangent")) {
                                useTangentAttrib = true;
                                progUseTangentAttrib = true;
                            }

                            if (var9.isConstInt("countInstances")) {
                                var0.setCountInstances(var9.getValueInt());
                                SMCLog.info("countInstances: " + var0.getCountInstances());
                            }
                        }
                    }
                }
            } catch (Exception var11) {
                SMCLog.severe("Couldn't read " + var1 + "!");
                var11.printStackTrace();
                ARBShaderObjects.glDeleteObjectARB(var2);
                return 0;
            }
        }

        if (saveFinalShaders) {
            saveShader(var1, var3.toString());
        }

        ARBShaderObjects.glShaderSourceARB(var2, var3);
        ARBShaderObjects.glCompileShaderARB(var2);
        if (GL20.glGetShaderi(var2, 35713) != 1) {
            SMCLog.severe("Error compiling vertex shader: " + var1);
        }

        printShaderLogInfo(var2, var1, var6);
        return var2;
    }

    private static int createGeomShader(Program var0, String var1) {
        int var2 = ARBShaderObjects.glCreateShaderObjectARB(36313);
        if (var2 == 0) {
            return 0;
        }

        StringBuilder var3 = new StringBuilder(131072);
        BufferedReader var4 = null;

        try {
            var4 = new BufferedReader(getShaderReader(var1));
        } catch (Exception var11) {
            ARBShaderObjects.glDeleteObjectARB(var2);
            return 0;
        }

        ShaderOption[] var5 = getVisibleOptions(shaderPackOptions);
        ArrayList var6 = new ArrayList();
        progArbGeometryShader4 = false;
        progMaxVerticesOut = 3;
        if (var4 != null) {
            try {
                var4 = ShaderPackParser.resolveIncludes(var4, var1, shaderPack, 0, var6, 0);
                MacroState var7 = new MacroState();

                while (true) {
                    String var8 = var4.readLine();
                    if (var8 == null) {
                        var4.close();
                        break;
                    }

                    var8 = applyOptions(var8, var5);
                    var3.append(var8).append('\n');
                    if (var7.processLine(var8)) {
                        ShaderLine var9 = ShaderParser.parseLine(var8);
                        if (var9 != null) {
                            if (var9.isExtension("GL_ARB_geometry_shader4")) {
                                String var10 = Config.normalize(var9.getValue());
                                if (var10.equals("enable") || var10.equals("require") || var10.equals("warn")) {
                                    progArbGeometryShader4 = true;
                                }
                            }

                            if (var9.isConstInt("maxVerticesOut")) {
                                progMaxVerticesOut = var9.getValueInt();
                            }
                        }
                    }
                }
            } catch (Exception var12) {
                SMCLog.severe("Couldn't read " + var1 + "!");
                var12.printStackTrace();
                ARBShaderObjects.glDeleteObjectARB(var2);
                return 0;
            }
        }

        if (saveFinalShaders) {
            saveShader(var1, var3.toString());
        }

        ARBShaderObjects.glShaderSourceARB(var2, var3);
        ARBShaderObjects.glCompileShaderARB(var2);
        if (GL20.glGetShaderi(var2, 35713) != 1) {
            SMCLog.severe("Error compiling geometry shader: " + var1);
        }

        printShaderLogInfo(var2, var1, var6);
        return var2;
    }

    private static int createFragShader(Program var0, String var1) {
        int var2 = ARBShaderObjects.glCreateShaderObjectARB(35632);
        if (var2 == 0) {
            return 0;
        }

        StringBuilder var3 = new StringBuilder(131072);
        BufferedReader var4 = null;

        try {
            var4 = new BufferedReader(getShaderReader(var1));
        } catch (Exception var14) {
            ARBShaderObjects.glDeleteObjectARB(var2);
            return 0;
        }

        ShaderOption[] var5 = getVisibleOptions(shaderPackOptions);
        ArrayList var6 = new ArrayList();
        if (var4 != null) {
            try {
                var4 = ShaderPackParser.resolveIncludes(var4, var1, shaderPack, 0, var6, 0);
                MacroState var7 = new MacroState();

                while (true) {
                    String var8 = var4.readLine();
                    if (var8 == null) {
                        var4.close();
                        break;
                    }

                    var8 = applyOptions(var8, var5);
                    var3.append(var8).append('\n');
                    if (var7.processLine(var8)) {
                        ShaderLine var9 = ShaderParser.parseLine(var8);
                        if (var9 != null) {
                            if (var9.isUniform()) {
                                String var10 = var9.getName();
                                int var11;
                                if ((var11 = ShaderParser.getShadowDepthIndex(var10)) >= 0) {
                                    usedShadowDepthBuffers = Math.max(usedShadowDepthBuffers, var11 + 1);
                                } else if ((var11 = ShaderParser.getShadowColorIndex(var10)) >= 0) {
                                    usedShadowColorBuffers = Math.max(usedShadowColorBuffers, var11 + 1);
                                } else if ((var11 = ShaderParser.getDepthIndex(var10)) >= 0) {
                                    usedDepthBuffers = Math.max(usedDepthBuffers, var11 + 1);
                                } else if (var10.equals("gdepth") && gbuffersFormat[1] == 6408) {
                                    gbuffersFormat[1] = 34836;
                                } else if ((var11 = ShaderParser.getColorIndex(var10)) >= 0) {
                                    usedColorBuffers = Math.max(usedColorBuffers, var11 + 1);
                                } else if (var10.equals("centerDepthSmooth")) {
                                    centerDepthSmoothEnabled = true;
                                }
                            } else if (var9.isConstInt("shadowMapResolution") || var9.isProperty("SHADOWRES")) {
                                spShadowMapWidth = spShadowMapHeight = var9.getValueInt();
                                shadowMapWidth = shadowMapHeight = Math.round(spShadowMapWidth * configShadowResMul);
                                SMCLog.info("Shadow map resolution: " + spShadowMapWidth);
                            } else if (var9.isConstFloat("shadowMapFov") || var9.isProperty("SHADOWFOV")) {
                                shadowMapFOV = var9.getValueFloat();
                                shadowMapIsOrtho = false;
                                SMCLog.info("Shadow map field of view: " + shadowMapFOV);
                            } else if (var9.isConstFloat("shadowDistance") || var9.isProperty("SHADOWHPL")) {
                                shadowMapHalfPlane = var9.getValueFloat();
                                shadowMapIsOrtho = true;
                                SMCLog.info("Shadow map distance: " + shadowMapHalfPlane);
                            } else if (var9.isConstFloat("shadowDistanceRenderMul")) {
                                shadowDistanceRenderMul = var9.getValueFloat();
                                SMCLog.info("Shadow distance render mul: " + shadowDistanceRenderMul);
                            } else if (var9.isConstFloat("shadowIntervalSize")) {
                                shadowIntervalSize = var9.getValueFloat();
                                SMCLog.info("Shadow map interval size: " + shadowIntervalSize);
                            } else if (var9.isConstBool("generateShadowMipmap", true)) {
                                Arrays.fill(shadowMipmapEnabled, true);
                                SMCLog.info("Generate shadow mipmap");
                            } else if (var9.isConstBool("generateShadowColorMipmap", true)) {
                                Arrays.fill(shadowColorMipmapEnabled, true);
                                SMCLog.info("Generate shadow color mipmap");
                            } else if (var9.isConstBool("shadowHardwareFiltering", true)) {
                                Arrays.fill(shadowHardwareFilteringEnabled, true);
                                SMCLog.info("Hardware shadow filtering enabled.");
                            } else if (var9.isConstBool("shadowHardwareFiltering0", true)) {
                                shadowHardwareFilteringEnabled[0] = true;
                                SMCLog.info("shadowHardwareFiltering0");
                            } else if (var9.isConstBool("shadowHardwareFiltering1", true)) {
                                shadowHardwareFilteringEnabled[1] = true;
                                SMCLog.info("shadowHardwareFiltering1");
                            } else if (var9.isConstBool("shadowtex0Mipmap", "shadowtexMipmap", true)) {
                                shadowMipmapEnabled[0] = true;
                                SMCLog.info("shadowtex0Mipmap");
                            } else if (var9.isConstBool("shadowtex1Mipmap", true)) {
                                shadowMipmapEnabled[1] = true;
                                SMCLog.info("shadowtex1Mipmap");
                            } else if (var9.isConstBool("shadowcolor0Mipmap", "shadowColor0Mipmap", true)) {
                                shadowColorMipmapEnabled[0] = true;
                                SMCLog.info("shadowcolor0Mipmap");
                            } else if (var9.isConstBool("shadowcolor1Mipmap", "shadowColor1Mipmap", true)) {
                                shadowColorMipmapEnabled[1] = true;
                                SMCLog.info("shadowcolor1Mipmap");
                            } else if (var9.isConstBool("shadowtex0Nearest", "shadowtexNearest", "shadow0MinMagNearest", true)) {
                                shadowFilterNearest[0] = true;
                                SMCLog.info("shadowtex0Nearest");
                            } else if (var9.isConstBool("shadowtex1Nearest", "shadow1MinMagNearest", true)) {
                                shadowFilterNearest[1] = true;
                                SMCLog.info("shadowtex1Nearest");
                            } else if (var9.isConstBool("shadowcolor0Nearest", "shadowColor0Nearest", "shadowColor0MinMagNearest", true)) {
                                shadowColorFilterNearest[0] = true;
                                SMCLog.info("shadowcolor0Nearest");
                            } else if (var9.isConstBool("shadowcolor1Nearest", "shadowColor1Nearest", "shadowColor1MinMagNearest", true)) {
                                shadowColorFilterNearest[1] = true;
                                SMCLog.info("shadowcolor1Nearest");
                            } else if (var9.isConstFloat("wetnessHalflife") || var9.isProperty("WETNESSHL")) {
                                wetnessHalfLife = var9.getValueFloat();
                                SMCLog.info("Wetness halflife: " + wetnessHalfLife);
                            } else if (var9.isConstFloat("drynessHalflife") || var9.isProperty("DRYNESSHL")) {
                                drynessHalfLife = var9.getValueFloat();
                                SMCLog.info("Dryness halflife: " + drynessHalfLife);
                            } else if (var9.isConstFloat("eyeBrightnessHalflife")) {
                                eyeBrightnessHalflife = var9.getValueFloat();
                                SMCLog.info("Eye brightness halflife: " + eyeBrightnessHalflife);
                            } else if (var9.isConstFloat("centerDepthHalflife")) {
                                centerDepthSmoothHalflife = var9.getValueFloat();
                                SMCLog.info("Center depth halflife: " + centerDepthSmoothHalflife);
                            } else if (var9.isConstFloat("sunPathRotation")) {
                                sunPathRotation = var9.getValueFloat();
                                SMCLog.info("Sun path rotation: " + sunPathRotation);
                            } else if (var9.isConstFloat("ambientOcclusionLevel")) {
                                aoLevel = Config.limit(var9.getValueFloat(), 0.0F, 1.0F);
                                SMCLog.info("AO Level: " + aoLevel);
                            } else if (var9.isConstInt("superSamplingLevel")) {
                                int var19 = var9.getValueInt();
                                if (var19 > 1) {
                                    SMCLog.info("Super sampling level: " + var19 + "x");
                                    superSamplingLevel = var19;
                                } else {
                                    superSamplingLevel = 1;
                                }
                            } else if (var9.isConstInt("noiseTextureResolution")) {
                                noiseTextureResolution = var9.getValueInt();
                                noiseTextureEnabled = true;
                                SMCLog.info("Noise texture enabled");
                                SMCLog.info("Noise texture resolution: " + noiseTextureResolution);
                            } else if (var9.isConstIntSuffix("Format")) {
                                String var20 = StrUtils.trimLeading(var9.getName(), "Format");
                                String var28 = var9.getValue();
                                int var12 = getBufferIndexFromString(var20);
                                int var13 = getTextureFormatFromString(var28);
                                if (var12 >= 0 && var13 != 0) {
                                    gbuffersFormat[var12] = var13;
                                    SMCLog.info("%s format: %s", var20, var28);
                                }
                            } else if (var9.isConstBoolSuffix("Clear", false)) {
                                if (ShaderParser.isComposite(var1) || ShaderParser.isDeferred(var1)) {
                                    String var21 = StrUtils.trimLeading(var9.getName(), "Clear");
                                    int var29 = getBufferIndexFromString(var21);
                                    if (var29 >= 0) {
                                        gbuffersClear[var29] = false;
                                        SMCLog.info("%s clear disabled", var21);
                                    }
                                }
                            } else if (var9.isConstVec4Suffix("ClearColor")) {
                                if (ShaderParser.isComposite(var1) || ShaderParser.isDeferred(var1)) {
                                    String var22 = StrUtils.trimLeading(var9.getName(), "ClearColor");
                                    int var30 = getBufferIndexFromString(var22);
                                    if (var30 >= 0) {
                                        Vector4f var32 = var9.getValueVec4();
                                        if (var32 != null) {
                                            gbuffersClearColor[var30] = var32;
                                            SMCLog.info("%s clear color: %s %s %s %s", var22, var32.getX(), var32.getY(), var32.getZ(), var32.getW());
                                        } else {
                                            SMCLog.warning("Invalid color value: " + var9.getValue());
                                        }
                                    }
                                }
                            } else if (var9.isProperty("GAUX4FORMAT", "RGBA32F")) {
                                gbuffersFormat[7] = 34836;
                                SMCLog.info("gaux4 format : RGB32AF");
                            } else if (var9.isProperty("GAUX4FORMAT", "RGB32F")) {
                                gbuffersFormat[7] = 34837;
                                SMCLog.info("gaux4 format : RGB32F");
                            } else if (var9.isProperty("GAUX4FORMAT", "RGB16")) {
                                gbuffersFormat[7] = 32852;
                                SMCLog.info("gaux4 format : RGB16");
                            } else if (var9.isConstBoolSuffix("MipmapEnabled", true)) {
                                if (ShaderParser.isComposite(var1) || ShaderParser.isDeferred(var1) || ShaderParser.isFinal(var1)) {
                                    String var23 = StrUtils.trimLeading(var9.getName(), "MipmapEnabled");
                                    int var31 = getBufferIndexFromString(var23);
                                    if (var31 >= 0) {
                                        int var33 = var0.getCompositeMipmapSetting();
                                        var33 |= 1 << var31;
                                        var0.setCompositeMipmapSetting(var33);
                                        SMCLog.info("%s mipmap enabled", var23);
                                    }
                                }
                            } else if (var9.isProperty("DRAWBUFFERS")) {
                                String var24 = var9.getValue();
                                if (ShaderParser.isValidDrawBuffers(var24)) {
                                    var0.setDrawBufSettings(var24);
                                } else {
                                    SMCLog.warning("Invalid draw buffers: " + var24);
                                }
                            }
                        }
                    }
                }
            } catch (Exception var15) {
                SMCLog.severe("Couldn't read " + var1 + "!");
                var15.printStackTrace();
                ARBShaderObjects.glDeleteObjectARB(var2);
                return 0;
            }
        }

        if (saveFinalShaders) {
            saveShader(var1, var3.toString());
        }

        ARBShaderObjects.glShaderSourceARB(var2, var3);
        ARBShaderObjects.glCompileShaderARB(var2);
        if (GL20.glGetShaderi(var2, 35713) != 1) {
            SMCLog.severe("Error compiling fragment shader: " + var1);
        }

        printShaderLogInfo(var2, var1, var6);
        return var2;
    }

    private static Reader getShaderReader(String var0) {
        return new InputStreamReader(shaderPack.getResourceAsStream(var0));
    }

    public static void saveShader(String var0, String var1) {
        try {
            File var2 = new File(shaderPacksDir, "debug/" + var0);
            var2.getParentFile().mkdirs();
            Config.writeFile(var2, var1);
        } catch (IOException var3) {
            Config.error("Error saving: " + var0);
            var3.printStackTrace();
        }
    }

    private static void clearDirectory(File var0) {
        if (var0.exists() && var0.isDirectory()) {
            File[] var1 = var0.listFiles();
            if (var1 != null) {
                for (File var5 : var1) {
                    if (var5.isDirectory()) {
                        clearDirectory(var5);
                    }

                    var5.delete();
                }
            }
        }
    }

    private static boolean printLogInfo(int var0, String var1) {
        IntBuffer var2 = BufferUtils.createIntBuffer(1);
        ARBShaderObjects.c(var0, 35716, var2);
        int var3 = var2.get();
        if (var3 > 1) {
            ByteBuffer var4 = BufferUtils.createByteBuffer(var3);
            var2.flip();
            ARBShaderObjects.glGetInfoLogARB(var0, var2, var4);
            byte[] var5 = new byte[var3];
            var4.get(var5);
            if (var5[var3 - 1] == 0) {
                var5[var3 - 1] = 10;
            }

            String var6 = new String(var5, Charsets.US_ASCII);
            var6 = StrUtils.trim(var6, " \n\r\t");
            SMCLog.info("Info log: " + var1 + "\n" + var6);
            return false;
        } else {
            return true;
        }
    }

    private static boolean printShaderLogInfo(int var0, String var1, List<String> var2) {
        IntBuffer var3 = BufferUtils.createIntBuffer(1);
        int var4 = GL20.glGetShaderi(var0, 35716);
        if (var4 <= 1) {
            return true;
        }

        for (int var5 = 0; var5 < var2.size(); var5++) {
            String var6 = (String)var2.get(var5);
            SMCLog.info("File: " + (var5 + 1) + " = " + var6);
        }

        String var7 = GL20.glGetShaderInfoLog(var0, var4);
        var7 = StrUtils.trim(var7, " \n\r\t");
        SMCLog.info("Shader info log: " + var1 + "\n" + var7);
        return false;
    }

    public static void setDrawBuffers(IntBuffer var0) {
        if (var0 == null) {
            var0 = drawBuffersNone;
        }

        if (activeDrawBuffers != var0) {
            activeDrawBuffers = var0;
            GL20.glDrawBuffers(var0);
            checkGLError("setDrawBuffers");
        }
    }

    public static void useProgram(Program var0) {
        checkGLError("pre-useProgram");
        if (isShadowPass) {
            var0 = ProgramShadow;
        } else if (isEntitiesGlowing) {
            var0 = ProgramEntitiesGlowing;
        }

        if (activeProgram != var0) {
            updateAlphaBlend(activeProgram, var0);
            activeProgram = var0;
            int var1 = var0.getId();
            activeProgramID = var1;
            ARBShaderObjects.glUseProgramObjectARB(var1);
            if (checkGLError("useProgram") != 0) {
                var0.setId(0);
                var1 = var0.getId();
                activeProgramID = var1;
                ARBShaderObjects.glUseProgramObjectARB(var1);
            }

            shaderUniforms.setProgram(var1);
            if (customUniforms != null) {
                customUniforms.setProgram(var1);
            }

            if (var1 != 0) {
                IntBuffer var2 = var0.getDrawBuffers();
                if (isRenderingDfb) {
                    setDrawBuffers(var2);
                }

                activeCompositeMipmapSetting = var0.getCompositeMipmapSetting();
                switch (var0.getProgramStage()) {
                    case GBUFFERS:
                        setProgramUniform1i(uniform_texture, 0);
                        setProgramUniform1i(uniform_lightmap, 1);
                        setProgramUniform1i(uniform_normals, 2);
                        setProgramUniform1i(uniform_specular, 3);
                        setProgramUniform1i(uniform_shadow, waterShadowEnabled ? 5 : 4);
                        setProgramUniform1i(uniform_watershadow, 4);
                        setProgramUniform1i(uniform_shadowtex0, 4);
                        setProgramUniform1i(uniform_shadowtex1, 5);
                        setProgramUniform1i(uniform_depthtex0, 6);
                        if (customTexturesGbuffers != null || hasDeferredPrograms) {
                            setProgramUniform1i(uniform_gaux1, 7);
                            setProgramUniform1i(uniform_gaux2, 8);
                            setProgramUniform1i(uniform_gaux3, 9);
                            setProgramUniform1i(uniform_gaux4, 10);
                        }

                        setProgramUniform1i(uniform_depthtex1, 11);
                        setProgramUniform1i(uniform_shadowcolor, 13);
                        setProgramUniform1i(uniform_shadowcolor0, 13);
                        setProgramUniform1i(uniform_shadowcolor1, 14);
                        setProgramUniform1i(uniform_noisetex, 15);
                        break;
                    case DEFERRED:
                    case COMPOSITE:
                        setProgramUniform1i(uniform_gcolor, 0);
                        setProgramUniform1i(uniform_gdepth, 1);
                        setProgramUniform1i(uniform_gnormal, 2);
                        setProgramUniform1i(uniform_composite, 3);
                        setProgramUniform1i(uniform_gaux1, 7);
                        setProgramUniform1i(uniform_gaux2, 8);
                        setProgramUniform1i(uniform_gaux3, 9);
                        setProgramUniform1i(uniform_gaux4, 10);
                        setProgramUniform1i(uniform_colortex0, 0);
                        setProgramUniform1i(uniform_colortex1, 1);
                        setProgramUniform1i(uniform_colortex2, 2);
                        setProgramUniform1i(uniform_colortex3, 3);
                        setProgramUniform1i(uniform_colortex4, 7);
                        setProgramUniform1i(uniform_colortex5, 8);
                        setProgramUniform1i(uniform_colortex6, 9);
                        setProgramUniform1i(uniform_colortex7, 10);
                        setProgramUniform1i(uniform_shadow, waterShadowEnabled ? 5 : 4);
                        setProgramUniform1i(uniform_watershadow, 4);
                        setProgramUniform1i(uniform_shadowtex0, 4);
                        setProgramUniform1i(uniform_shadowtex1, 5);
                        setProgramUniform1i(uniform_gdepthtex, 6);
                        setProgramUniform1i(uniform_depthtex0, 6);
                        setProgramUniform1i(uniform_depthtex1, 11);
                        setProgramUniform1i(uniform_depthtex2, 12);
                        setProgramUniform1i(uniform_shadowcolor, 13);
                        setProgramUniform1i(uniform_shadowcolor0, 13);
                        setProgramUniform1i(uniform_shadowcolor1, 14);
                        setProgramUniform1i(uniform_noisetex, 15);
                        break;
                    case SHADOW:
                        setProgramUniform1i(uniform_tex, 0);
                        setProgramUniform1i(uniform_texture, 0);
                        setProgramUniform1i(uniform_lightmap, 1);
                        setProgramUniform1i(uniform_normals, 2);
                        setProgramUniform1i(uniform_specular, 3);
                        setProgramUniform1i(uniform_shadow, waterShadowEnabled ? 5 : 4);
                        setProgramUniform1i(uniform_watershadow, 4);
                        setProgramUniform1i(uniform_shadowtex0, 4);
                        setProgramUniform1i(uniform_shadowtex1, 5);
                        if (customTexturesGbuffers != null) {
                            setProgramUniform1i(uniform_gaux1, 7);
                            setProgramUniform1i(uniform_gaux2, 8);
                            setProgramUniform1i(uniform_gaux3, 9);
                            setProgramUniform1i(uniform_gaux4, 10);
                        }

                        setProgramUniform1i(uniform_shadowcolor, 13);
                        setProgramUniform1i(uniform_shadowcolor0, 13);
                        setProgramUniform1i(uniform_shadowcolor1, 14);
                        setProgramUniform1i(uniform_noisetex, 15);
                }

                ItemStack var3 = mc.thePlayer != null ? mc.thePlayer.getHeldItem() : null;
                Item var4 = var3 != null ? var3.getItem() : null;
                int var5 = -1;
                Block var6 = null;
                if (var4 != null) {
                    var5 = Item.itemRegistry.getIDForObject(var4);
                    var6 = Block.blockRegistry.getObjectById(var5);
                    var5 = ItemAliases.getItemAliasId(var5);
                }

                int var7 = var6 != null ? var6.getLightOpacity() : 0;
                setProgramUniform1i(uniform_heldItemId, var5);
                setProgramUniform1i(uniform_heldBlockLightValue, var7);
                setProgramUniform1i(uniform_fogMode, fogEnabled ? fogMode : 0);
                setProgramUniform1f(uniform_fogDensity, fogEnabled ? fogDensity : 0.0F);
                setProgramUniform3f(uniform_fogColor, fogColorR, fogColorG, fogColorB);
                setProgramUniform3f(uniform_skyColor, skyColorR, skyColorG, skyColorB);
                setProgramUniform1i(uniform_worldTime, (int)(worldTime % 24000L));
                setProgramUniform1i(uniform_worldDay, (int)(worldTime / 24000L));
                setProgramUniform1i(uniform_moonPhase, moonPhase);
                setProgramUniform1i(uniform_frameCounter, frameCounter);
                setProgramUniform1f(uniform_frameTime, frameTime);
                setProgramUniform1f(uniform_frameTimeCounter, frameTimeCounter);
                setProgramUniform1f(uniform_sunAngle, sunAngle);
                setProgramUniform1f(uniform_shadowAngle, shadowAngle);
                setProgramUniform1f(uniform_rainStrength, rainStrength);
                setProgramUniform1f(uniform_aspectRatio, (float)renderWidth / renderHeight);
                setProgramUniform1f(uniform_viewWidth, renderWidth);
                setProgramUniform1f(uniform_viewHeight, renderHeight);
                setProgramUniform1f(uniform_near, 0.05F);
                setProgramUniform1f(uniform_far, mc.gameSettings.renderDistanceChunks * 16);
                setProgramUniform3f(uniform_sunPosition, sunPosition[0], sunPosition[1], sunPosition[2]);
                setProgramUniform3f(uniform_moonPosition, moonPosition[0], moonPosition[1], moonPosition[2]);
                setProgramUniform3f(uniform_shadowLightPosition, shadowLightPosition[0], shadowLightPosition[1], shadowLightPosition[2]);
                setProgramUniform3f(uniform_upPosition, upPosition[0], upPosition[1], upPosition[2]);
                setProgramUniform3f(
                    uniform_previousCameraPosition, (float)previousCameraPositionX, (float)previousCameraPositionY, (float)previousCameraPositionZ
                );
                setProgramUniform3f(uniform_cameraPosition, (float)cameraPositionX, (float)cameraPositionY, (float)cameraPositionZ);
                setProgramUniformMatrix4ARB(uniform_gbufferModelView, false, modelView);
                setProgramUniformMatrix4ARB(uniform_gbufferModelViewInverse, false, modelViewInverse);
                setProgramUniformMatrix4ARB(uniform_gbufferPreviousProjection, false, previousProjection);
                setProgramUniformMatrix4ARB(uniform_gbufferProjection, false, projection);
                setProgramUniformMatrix4ARB(uniform_gbufferProjectionInverse, false, projectionInverse);
                setProgramUniformMatrix4ARB(uniform_gbufferPreviousModelView, false, previousModelView);
                if (usedShadowDepthBuffers > 0) {
                    setProgramUniformMatrix4ARB(uniform_shadowProjection, false, shadowProjection);
                    setProgramUniformMatrix4ARB(uniform_shadowProjectionInverse, false, shadowProjectionInverse);
                    setProgramUniformMatrix4ARB(uniform_shadowModelView, false, shadowModelView);
                    setProgramUniformMatrix4ARB(uniform_shadowModelViewInverse, false, shadowModelViewInverse);
                }

                setProgramUniform1f(uniform_wetness, wetness);
                setProgramUniform1f(uniform_eyeAltitude, eyePosY);
                setProgramUniform2i(uniform_eyeBrightness, eyeBrightness & 65535, eyeBrightness >> 16);
                setProgramUniform2i(uniform_eyeBrightnessSmooth, Math.round(eyeBrightnessFadeX), Math.round(eyeBrightnessFadeY));
                setProgramUniform2i(uniform_terrainTextureSize, terrainTextureSize[0], terrainTextureSize[1]);
                setProgramUniform1i(uniform_terrainIconSize, terrainIconSize);
                setProgramUniform1i(uniform_isEyeInWater, isEyeInWater);
                setProgramUniform1f(uniform_nightVision, nightVision);
                setProgramUniform1f(uniform_blindness, blindness);
                setProgramUniform1f(uniform_screenBrightness, mc.gameSettings.gammaSetting);
                setProgramUniform1i(uniform_hideGUI, mc.gameSettings.hideGUI ? 1 : 0);
                setProgramUniform1f(uniform_centerDepthSmooth, centerDepthSmooth);
                setProgramUniform2i(uniform_atlasSize, atlasSizeX, atlasSizeY);
                if (customUniforms != null) {
                    customUniforms.update();
                }

                checkGLError("end useProgram");
            }
        }
    }

    private static void updateAlphaBlend(Program var0, Program var1) {
        if (var0.getAlphaState() != null) {
            GlStateManager.unlockAlpha();
        }

        if (var0.getBlendState() != null) {
            GlStateManager.unlockBlend();
        }

        GlAlphaState var2 = var1.getAlphaState();
        if (var2 != null) {
            GlStateManager.lockAlpha(var2);
        }

        GlBlendState var3 = var1.getBlendState();
        if (var3 != null) {
            GlStateManager.lockBlend(var3);
        }
    }

    private static void setProgramUniform1i(ShaderUniform1i var0, int var1) {
        var0.setValue(var1);
    }

    private static void setProgramUniform2i(ShaderUniform2i var0, int var1, int var2) {
        var0.setValue(var1, var2);
    }

    private static void setProgramUniform1f(ShaderUniform1f var0, float var1) {
        var0.setValue(var1);
    }

    private static void setProgramUniform3f(ShaderUniform3f var0, float var1, float var2, float var3) {
        var0.setValue(var1, var2, var3);
    }

    private static void setProgramUniformMatrix4ARB(ShaderUniformM4 var0, boolean var1, FloatBuffer var2) {
        var0.setValue(var1, var2);
    }

    public static int getBufferIndexFromString(String var0) {
        return var0.equals("colortex0") || var0.equals("gcolor")
            ? 0
            : (
                var0.equals("colortex1") || var0.equals("gdepth")
                    ? 1
                    : (
                        var0.equals("colortex2") || var0.equals("gnormal")
                            ? 2
                            : (
                                var0.equals("colortex3") || var0.equals("composite")
                                    ? 3
                                    : (
                                        var0.equals("colortex4") || var0.equals("gaux1")
                                            ? 4
                                            : (
                                                var0.equals("colortex5") || var0.equals("gaux2")
                                                    ? 5
                                                    : (
                                                        !var0.equals("colortex6") && !var0.equals("gaux3")
                                                            ? (!var0.equals("colortex7") && !var0.equals("gaux4") ? -1 : 7)
                                                            : 6
                                                    )
                                            )
                                    )
                            )
                    )
            );
    }

    private static int getTextureFormatFromString(String var0) {
        var0 = var0.trim();

        for (int var1 = 0; var1 < formatNames.length; var1++) {
            String var2 = formatNames[var1];
            if (var0.equals(var2)) {
                return formatIds[var1];
            }
        }

        return 0;
    }

    private static void setupNoiseTexture() {
        if (noiseTexture == null && noiseTexturePath != null) {
            noiseTexture = loadCustomTexture(15, noiseTexturePath);
        }

        if (noiseTexture == null) {
            noiseTexture = new HFNoiseTexture(noiseTextureResolution, noiseTextureResolution);
        }
    }

    private static void loadEntityDataMap() {
        mapBlockToEntityData = new IdentityHashMap<>(300);
        if (mapBlockToEntityData.isEmpty()) {
            for (ResourceLocation var1 : Block.blockRegistry.getKeys()) {
                Block var2 = Block.blockRegistry.getObject(var1);
                int var3 = Block.blockRegistry.getIDForObject(var2);
                mapBlockToEntityData.put(var2, var3);
            }
        }

        BufferedReader var10 = null;

        try {
            var10 = new BufferedReader(new InputStreamReader(shaderPack.getResourceAsStream("/mc_Entity_x.txt")));
        } catch (Exception var8) {
        }

        if (var10 != null) {
            String var11;
            try {
                while ((var11 = var10.readLine()) != null) {
                    Matcher var12 = patternLoadEntityDataMap.matcher(var11);
                    if (var12.matches()) {
                        String var13 = var12.group(1);
                        String var4 = var12.group(2);
                        int var5 = Integer.parseInt(var4);
                        Block var6 = Block.getBlockFromName(var13);
                        if (var6 != null) {
                            mapBlockToEntityData.put(var6, var5);
                        } else {
                            SMCLog.warning("Unknown block name %s", var13);
                        }
                    } else {
                        SMCLog.warning("unmatched %s\n", var11);
                    }
                }
            } catch (Exception var9) {
                SMCLog.warning("Error parsing mc_Entity_x.txt");
            }
        }

        if (var10 != null) {
            try {
                var10.close();
            } catch (Exception var7) {
            }
        }
    }

    private static IntBuffer fillIntBufferZero(IntBuffer var0) {
        int var1 = var0.limit();

        for (int var2 = var0.position(); var2 < var1; var2++) {
            var0.put(var2, 0);
        }

        return var0;
    }

    public static void uninit() {
        if (isShaderPackInitialized) {
            checkGLError("Shaders.uninit pre");

            for (Program var3 : ProgramsAll) {
                if (var3.getRef() != 0) {
                    ARBShaderObjects.glDeleteObjectARB(var3.getRef());
                    checkGLError("del programRef");
                }

                var3.setRef(0);
                var3.setId(0);
                var3.setDrawBufSettings(null);
                var3.setDrawBuffers(null);
                var3.setCompositeMipmapSetting(0);
            }

            hasDeferredPrograms = false;
            if (dfb != 0) {
                EXTFramebufferObject.glDeleteFramebuffersEXT(dfb);
                dfb = 0;
                checkGLError("del dfb");
            }

            if (sfb != 0) {
                EXTFramebufferObject.glDeleteFramebuffersEXT(sfb);
                sfb = 0;
                checkGLError("del sfb");
            }

            if (dfbDepthTextures != null) {
                GlStateManager.deleteTextures(dfbDepthTextures);
                fillIntBufferZero(dfbDepthTextures);
                checkGLError("del dfbDepthTextures");
            }

            if (dfbColorTextures != null) {
                GlStateManager.deleteTextures(dfbColorTextures);
                fillIntBufferZero(dfbColorTextures);
                checkGLError("del dfbTextures");
            }

            if (sfbDepthTextures != null) {
                GlStateManager.deleteTextures(sfbDepthTextures);
                fillIntBufferZero(sfbDepthTextures);
                checkGLError("del shadow depth");
            }

            if (sfbColorTextures != null) {
                GlStateManager.deleteTextures(sfbColorTextures);
                fillIntBufferZero(sfbColorTextures);
                checkGLError("del shadow color");
            }

            if (dfbDrawBuffers != null) {
                fillIntBufferZero(dfbDrawBuffers);
            }

            if (noiseTexture != null) {
                noiseTexture.deleteTexture();
                noiseTexture = null;
            }

            SMCLog.info("Uninit");
            shadowPassInterval = 0;
            shouldSkipDefaultShadow = false;
            isShaderPackInitialized = false;
            checkGLError("Shaders.uninit");
        }
    }

    public static void endFPOverlay() {
        renderDisplayHeight = 0;
    }

    public static void beginEntitiesGlowing() {
        needResizeShadow = true;
    }

    private static void resizeShadow() {
        renderDisplayWidth = mc.displayWidth;
        renderDisplayHeight = mc.displayHeight;
        renderWidth = Math.round(renderDisplayWidth * configRenderResMul);
        renderHeight = Math.round(renderDisplayHeight * configRenderResMul);
        setupFrameBuffer();
    }

    private static void beginClouds() {
        needResizeShadow = false;
        shadowMapWidth = Math.round(spShadowMapWidth * configShadowResMul);
        shadowMapHeight = Math.round(spShadowMapHeight * configShadowResMul);
        setupShadowFrameBuffer();
    }

    private static void setupFrameBuffer() {
        if (dfb != 0) {
            EXTFramebufferObject.glDeleteFramebuffersEXT(dfb);
            GlStateManager.deleteTextures(dfbDepthTextures);
            GlStateManager.deleteTextures(dfbColorTextures);
        }

        dfb = EXTFramebufferObject.glGenFramebuffersEXT();
        GL11.glGenTextures(dfbDepthTextures.clear().limit(usedDepthBuffers));
        GL11.glGenTextures(dfbColorTextures.clear().limit(16));
        dfbDepthTextures.position(0);
        dfbColorTextures.position(0);
        EXTFramebufferObject.glBindFramebufferEXT(36160, dfb);
        GL20.glDrawBuffers(0);
        GL11.glReadBuffer(0);

        for (int var0 = 0; var0 < usedDepthBuffers; var0++) {
            GlStateManager.bindTexture(dfbDepthTextures.get(var0));
            GL11.glTexParameteri(3553, 10242, 33071);
            GL11.glTexParameteri(3553, 10243, 33071);
            GL11.glTexParameteri(3553, 10241, 9728);
            GL11.glTexParameteri(3553, 10240, 9728);
            GL11.glTexParameteri(3553, 34891, 6409);
            GL11.glTexImage2D(3553, 0, 6402, renderWidth, renderHeight, 0, 6402, 5126, (ByteBuffer)null);
        }

        EXTFramebufferObject.glFramebufferTexture2DEXT(36160, 36096, 3553, dfbDepthTextures.get(0), 0);
        GL20.glDrawBuffers(dfbDrawBuffers);
        GL11.glReadBuffer(0);
        checkGLError("FT d");

        for (int var2 = 0; var2 < usedColorBuffers; var2++) {
            GlStateManager.bindTexture(dfbColorTexturesFlip.getA(var2));
            GL11.glTexParameteri(3553, 10242, 33071);
            GL11.glTexParameteri(3553, 10243, 33071);
            GL11.glTexParameteri(3553, 10241, 9729);
            GL11.glTexParameteri(3553, 10240, 9729);
            GL11.glTexImage2D(3553, 0, gbuffersFormat[var2], renderWidth, renderHeight, 0, getPixelFormat(gbuffersFormat[var2]), 33639, (ByteBuffer)null);
            EXTFramebufferObject.glFramebufferTexture2DEXT(36160, 36064 + var2, 3553, dfbColorTexturesFlip.getA(var2), 0);
            checkGLError("FT c");
        }

        for (int var3 = 0; var3 < usedColorBuffers; var3++) {
            GlStateManager.bindTexture(dfbColorTexturesFlip.getB(var3));
            GL11.glTexParameteri(3553, 10242, 33071);
            GL11.glTexParameteri(3553, 10243, 33071);
            GL11.glTexParameteri(3553, 10241, 9729);
            GL11.glTexParameteri(3553, 10240, 9729);
            GL11.glTexImage2D(3553, 0, gbuffersFormat[var3], renderWidth, renderHeight, 0, getPixelFormat(gbuffersFormat[var3]), 33639, (ByteBuffer)null);
            checkGLError("FT ca");
        }

        int var4 = EXTFramebufferObject.glCheckFramebufferStatusEXT(36160);
        if (var4 == 36058) {
            printChatAndLogError("[Shaders] Error: Failed framebuffer incomplete formats");

            for (int var1 = 0; var1 < usedColorBuffers; var1++) {
                GlStateManager.bindTexture(dfbColorTexturesFlip.getA(var1));
                GL11.glTexImage2D(3553, 0, 6408, renderWidth, renderHeight, 0, 32993, 33639, (ByteBuffer)null);
                EXTFramebufferObject.glFramebufferTexture2DEXT(36160, 36064 + var1, 3553, dfbColorTexturesFlip.getA(var1), 0);
                checkGLError("FT c");
            }

            var4 = EXTFramebufferObject.glCheckFramebufferStatusEXT(36160);
            if (var4 == 36053) {
                SMCLog.info("complete");
            }
        }

        GlStateManager.bindTexture(0);
        if (var4 != 36053) {
            printChatAndLogError("[Shaders] Error: Failed creating framebuffer! (Status " + var4 + ")");
        } else {
            SMCLog.info("Framebuffer created.");
        }
    }

    private static int getPixelFormat(int var0) {
        switch (var0) {
            case 33333:
            case 33334:
            case 33339:
            case 33340:
            case 36208:
            case 36209:
            case 36226:
            case 36227:
                return 36251;
            default:
                return 32993;
        }
    }

    private static void setupShadowFrameBuffer() {
        if (usedShadowDepthBuffers != 0) {
            if (sfb != 0) {
                EXTFramebufferObject.glDeleteFramebuffersEXT(sfb);
                GlStateManager.deleteTextures(sfbDepthTextures);
                GlStateManager.deleteTextures(sfbColorTextures);
            }

            sfb = EXTFramebufferObject.glGenFramebuffersEXT();
            EXTFramebufferObject.glBindFramebufferEXT(36160, sfb);
            GL11.glDrawBuffer(0);
            GL11.glReadBuffer(0);
            GL11.glGenTextures(sfbDepthTextures.clear().limit(usedShadowDepthBuffers));
            GL11.glGenTextures(sfbColorTextures.clear().limit(usedShadowColorBuffers));
            sfbDepthTextures.position(0);
            sfbColorTextures.position(0);

            for (int var0 = 0; var0 < usedShadowDepthBuffers; var0++) {
                GlStateManager.bindTexture(sfbDepthTextures.get(var0));
                GL11.glTexParameterf(3553, 10242, 33071.0F);
                GL11.glTexParameterf(3553, 10243, 33071.0F);
                int var1 = shadowFilterNearest[var0] ? 9728 : 9729;
                GL11.glTexParameteri(3553, 10241, var1);
                GL11.glTexParameteri(3553, 10240, var1);
                if (shadowHardwareFilteringEnabled[var0]) {
                    GL11.glTexParameteri(3553, 34892, 34894);
                }

                GL11.glTexImage2D(3553, 0, 6402, shadowMapWidth, shadowMapHeight, 0, 6402, 5126, (ByteBuffer)null);
            }

            EXTFramebufferObject.glFramebufferTexture2DEXT(36160, 36096, 3553, sfbDepthTextures.get(0), 0);
            checkGLError("FT sd");

            for (int var2 = 0; var2 < usedShadowColorBuffers; var2++) {
                GlStateManager.bindTexture(sfbColorTextures.get(var2));
                GL11.glTexParameterf(3553, 10242, 33071.0F);
                GL11.glTexParameterf(3553, 10243, 33071.0F);
                int var4 = shadowColorFilterNearest[var2] ? 9728 : 9729;
                GL11.glTexParameteri(3553, 10241, var4);
                GL11.glTexParameteri(3553, 10240, var4);
                GL11.glTexImage2D(3553, 0, 6408, shadowMapWidth, shadowMapHeight, 0, 32993, 33639, (ByteBuffer)null);
                EXTFramebufferObject.glFramebufferTexture2DEXT(36160, 36064 + var2, 3553, sfbColorTextures.get(var2), 0);
                checkGLError("FT sc");
            }

            GlStateManager.bindTexture(0);
            if (usedShadowColorBuffers > 0) {
                GL20.glDrawBuffers(sfbDrawBuffers);
            }

            int var3 = EXTFramebufferObject.glCheckFramebufferStatusEXT(36160);
            if (var3 != 36053) {
                printChatAndLogError("[Shaders] Error: Failed creating shadow framebuffer! (Status " + var3 + ")");
            } else {
                SMCLog.info("Shadow framebuffer created.");
            }
        }
    }

    public static void beginRender(Minecraft var0, float var1, long var2) {
        checkGLError("pre beginRender");
        checkWorldChanged(mc.theWorld);
        mc = var0;
        mc.mcProfiler.startSection("init");
        entityRenderer = mc.entityRenderer;
        if (!isShaderPackInitialized) {
            try {
                init();
            } catch (IllegalStateException var11) {
                if (Config.normalize(var11.getMessage()).equals("Function is not supported")) {
                    printChatAndLogError("[Shaders] Error: " + var11.getMessage());
                    var11.printStackTrace();
                    setShaderPack("OFF");
                    return;
                }
            }
        }

        if (mc.displayWidth != renderDisplayWidth || mc.displayHeight != renderDisplayHeight) {
            resizeShadow();
        }

        if (needResizeShadow) {
            beginClouds();
        }

        worldTime = mc.theWorld.getWorldTime();
        diffWorldTime = (worldTime - lastWorldTime) % 24000L;
        if (diffWorldTime < 0L) {
            diffWorldTime += 24000L;
        }

        lastWorldTime = worldTime;
        moonPhase = mc.theWorld.getMoonPhase();
        frameCounter++;
        if (frameCounter >= 720720) {
            frameCounter = 0;
        }

        systemTime = System.currentTimeMillis();
        if (lastSystemTime == 0L) {
            lastSystemTime = systemTime;
        }

        diffSystemTime = systemTime - lastSystemTime;
        lastSystemTime = systemTime;
        frameTime = (float)diffSystemTime / 1000.0F;
        frameTimeCounter = frameTimeCounter + frameTime;
        frameTimeCounter %= 3600.0F;
        rainStrength = var0.theWorld.getRainStrength(var1);
        float var4 = (float)diffSystemTime * 0.01F;
        float var5 = (float)Math.exp(Math.log(0.5) * var4 / (wetness < rainStrength ? drynessHalfLife : wetnessHalfLife));
        wetness = wetness * var5 + rainStrength * (1.0F - var5);
        Entity var6 = mc.getRenderViewEntity();
        if (var6 != null) {
            isSleeping = var6 instanceof EntityLivingBase && ((EntityLivingBase)var6).isPlayerSleeping();
            eyePosY = (float)var6.posY * var1 + (float)var6.lastTickPosY * (1.0F - var1);
            eyeBrightness = var6.getBrightnessForRender(var1);
            var5 = (float)diffSystemTime * 0.01F;
            float var7 = (float)Math.exp(Math.log(0.5) * var5 / eyeBrightnessHalflife);
            eyeBrightnessFadeX = eyeBrightnessFadeX * var7 + (eyeBrightness & 65535) * (1.0F - var7);
            eyeBrightnessFadeY = eyeBrightnessFadeY * var7 + (eyeBrightness >> 16) * (1.0F - var7);
            Block var8 = ActiveRenderInfo.getBlockAtEntityViewpoint(mc.theWorld, var6, var1);
            Material var9 = var8.getMaterial();
            if (var9 == Material.water) {
                isEyeInWater = 1;
            } else if (var9 == Material.lava) {
                isEyeInWater = 2;
            } else {
                isEyeInWater = 0;
            }

            if (mc.thePlayer != null) {
                nightVision = 0.0F;
                if (mc.thePlayer.isPotionActive(Potion.nightVision)) {
                    nightVision = Config.getMinecraft().entityRenderer.getNightVisionBrightness(mc.thePlayer, var1);
                }

                blindness = 0.0F;
                if (mc.thePlayer.isPotionActive(Potion.blindness)) {
                    int var10 = mc.thePlayer.getActivePotionEffect(Potion.blindness).getDuration();
                    blindness = Config.limit(var10 / 20.0F, 0.0F, 1.0F);
                }
            }

            Vec3 var14 = mc.theWorld.getSkyColor(var6, var1);
            var14 = CustomColors.getWorldFogColor(var14, currentWorld, var6, var1);
            skyColorR = (float)var14.xCoord;
            skyColorG = (float)var14.yCoord;
            skyColorB = (float)var14.zCoord;
        }

        isRenderingWorld = true;
        isCompositeRendered = false;
        isShadowPass = false;
        isHandRenderedMain = false;
        isHandRenderedOff = false;
        skipRenderHandMain = false;
        skipRenderHandOff = false;
        bindGbuffersTextures();
        previousCameraPositionX = cameraPositionX;
        previousCameraPositionY = cameraPositionY;
        previousCameraPositionZ = cameraPositionZ;
        previousProjection.position(0);
        projection.position(0);
        previousProjection.put(projection);
        previousProjection.position(0);
        projection.position(0);
        previousModelView.position(0);
        modelView.position(0);
        previousModelView.put(modelView);
        previousModelView.position(0);
        modelView.position(0);
        checkGLError("beginRender");
        ShadersRender.renderShadowMap(entityRenderer, 0, var1, var2);
        mc.mcProfiler.endSection();
        EXTFramebufferObject.glBindFramebufferEXT(36160, dfb);

        for (int var13 = 0; var13 < usedColorBuffers; var13++) {
            EXTFramebufferObject.glFramebufferTexture2DEXT(36160, 36064 + var13, 3553, dfbColorTexturesFlip.getA(var13), 0);
        }

        checkGLError("end beginRender");
    }

    private static void bindGbuffersTextures() {
        if (usedShadowDepthBuffers >= 1) {
            GlStateManager.setActiveTexture(33988);
            GlStateManager.bindTexture(sfbDepthTextures.get(0));
            if (usedShadowDepthBuffers >= 2) {
                GlStateManager.setActiveTexture(33989);
                GlStateManager.bindTexture(sfbDepthTextures.get(1));
            }
        }

        GlStateManager.setActiveTexture(33984);

        for (int var0 = 0; var0 < usedColorBuffers; var0++) {
            GlStateManager.bindTexture(dfbColorTexturesFlip.getA(var0));
            GL11.glTexParameteri(3553, 10240, 9729);
            GL11.glTexParameteri(3553, 10241, 9729);
            GlStateManager.bindTexture(dfbColorTexturesFlip.getB(var0));
            GL11.glTexParameteri(3553, 10240, 9729);
            GL11.glTexParameteri(3553, 10241, 9729);
        }

        GlStateManager.bindTexture(0);

        for (int var1 = 0; var1 < 4 && 4 + var1 < usedColorBuffers; var1++) {
            GlStateManager.setActiveTexture(33991 + var1);
            GlStateManager.bindTexture(dfbColorTexturesFlip.getA(4 + var1));
        }

        GlStateManager.setActiveTexture(33990);
        GlStateManager.bindTexture(dfbDepthTextures.get(0));
        if (usedDepthBuffers >= 2) {
            GlStateManager.setActiveTexture(33995);
            GlStateManager.bindTexture(dfbDepthTextures.get(1));
            if (usedDepthBuffers >= 3) {
                GlStateManager.setActiveTexture(33996);
                GlStateManager.bindTexture(dfbDepthTextures.get(2));
            }
        }

        for (int var2 = 0; var2 < usedShadowColorBuffers; var2++) {
            GlStateManager.setActiveTexture(33997 + var2);
            GlStateManager.bindTexture(sfbColorTextures.get(var2));
        }

        if (noiseTextureEnabled) {
            GlStateManager.setActiveTexture(33984 + noiseTexture.getTextureUnit());
            GlStateManager.bindTexture(noiseTexture.getTextureId());
        }

        bindCustomTextures(customTexturesGbuffers);
        GlStateManager.setActiveTexture(33984);
    }

    public static void checkWorldChanged(World var0) {
        if (currentWorld != var0) {
            World var1 = currentWorld;
            currentWorld = var0;
            setCameraOffset(mc.getRenderViewEntity());
            int var2 = getDimensionId(var1);
            int var3 = getDimensionId(var0);
            if (var3 != var2) {
                boolean var4 = shaderPackDimensions.contains(var2);
                boolean var5 = shaderPackDimensions.contains(var3);
                if (var4 || var5) {
                    uninit();
                }
            }

            Smoother.resetValues();
        }
    }

    private static int getDimensionId(World var0) {
        return var0 == null ? Integer.MIN_VALUE : var0.provider.getDimensionId();
    }

    public static void beginRenderPass(int var0, float var1, long var2) {
        if (!isShadowPass) {
            EXTFramebufferObject.glBindFramebufferEXT(36160, dfb);
            GlStateManager.glColorPointer(0, 0, renderWidth, renderHeight);
            activeDrawBuffers = null;
            ShadersTex.bindNSTextures(defaultTexture.getMultiTexID());
            useProgram(ProgramTextured);
            checkGLError("end beginRenderPass");
        }
    }

    public static void setViewport(int var0, int var1, int var2, int var3) {
        GlStateManager.colorMask(true, true, true, true);
        if (isShadowPass) {
            GlStateManager.glColorPointer(0, 0, shadowMapWidth, shadowMapHeight);
        } else {
            GlStateManager.glColorPointer(0, 0, renderWidth, renderHeight);
            EXTFramebufferObject.glBindFramebufferEXT(36160, dfb);
            isRenderingDfb = true;
            GlStateManager.disableDepth();
            GlStateManager.disableRescaleNormal();
            setDrawBuffers(drawBuffersNone);
            useProgram(ProgramTextured);
            checkGLError("beginRenderPass");
        }
    }

    public static void sglEnableT2D(int var0) {
        fogMode = var0;
        if (fogEnabled) {
            setProgramUniform1i(uniform_fogMode, var0);
        }
    }

    public static void setFogColor(float var0, float var1, float var2) {
        fogColorR = var0;
        fogColorG = var1;
        fogColorB = var2;
        setProgramUniform3f(uniform_fogColor, fogColorR, fogColorG, fogColorB);
    }

    public static void setClearColor(float var0, float var1, float var2, float var3) {
        GlStateManager.color(var0, var1, var2, var3);
        clearColorR = var0;
        clearColorG = var1;
        clearColorB = var2;
    }

    public static void clearRenderBuffer() {
        if (isShadowPass) {
            checkGLError("shadow clear pre");
            EXTFramebufferObject.glFramebufferTexture2DEXT(36160, 36096, 3553, sfbDepthTextures.get(0), 0);
            GL11.glClearColor(1.0F, 1.0F, 1.0F, 1.0F);
            GL20.glDrawBuffers(ProgramShadow.getDrawBuffers());
            checkFramebufferStatus("shadow clear");
            GL11.glClear(16640);
            checkGLError("shadow clear");
        } else {
            checkGLError("clear pre");
            if (gbuffersClear[0]) {
                Vector4f var0 = gbuffersClearColor[0];
                if (var0 != null) {
                    GL11.glClearColor(var0.getX(), var0.getY(), var0.getZ(), var0.getW());
                }

                if (dfbColorTexturesFlip.isChanged(0)) {
                    EXTFramebufferObject.glFramebufferTexture2DEXT(36160, 36064, 3553, dfbColorTexturesFlip.getB(0), 0);
                    GL20.glDrawBuffers(36064);
                    GL11.glClear(16384);
                    EXTFramebufferObject.glFramebufferTexture2DEXT(36160, 36064, 3553, dfbColorTexturesFlip.getA(0), 0);
                }

                GL20.glDrawBuffers(36064);
                GL11.glClear(16384);
            }

            if (gbuffersClear[1]) {
                GL11.glClearColor(1.0F, 1.0F, 1.0F, 1.0F);
                Vector4f var2 = gbuffersClearColor[1];
                if (var2 != null) {
                    GL11.glClearColor(var2.getX(), var2.getY(), var2.getZ(), var2.getW());
                }

                if (dfbColorTexturesFlip.isChanged(1)) {
                    EXTFramebufferObject.glFramebufferTexture2DEXT(36160, 36065, 3553, dfbColorTexturesFlip.getB(1), 0);
                    GL20.glDrawBuffers(36065);
                    GL11.glClear(16384);
                    EXTFramebufferObject.glFramebufferTexture2DEXT(36160, 36065, 3553, dfbColorTexturesFlip.getA(1), 0);
                }

                GL20.glDrawBuffers(36065);
                GL11.glClear(16384);
            }

            for (int var3 = 2; var3 < usedColorBuffers; var3++) {
                if (gbuffersClear[var3]) {
                    GL11.glClearColor(0.0F, 0.0F, 0.0F, 0.0F);
                    Vector4f var1 = gbuffersClearColor[var3];
                    if (var1 != null) {
                        GL11.glClearColor(var1.getX(), var1.getY(), var1.getZ(), var1.getW());
                    }

                    if (dfbColorTexturesFlip.isChanged(var3)) {
                        EXTFramebufferObject.glFramebufferTexture2DEXT(36160, 36064 + var3, 3553, dfbColorTexturesFlip.getB(var3), 0);
                        GL20.glDrawBuffers(36064 + var3);
                        GL11.glClear(16384);
                        EXTFramebufferObject.glFramebufferTexture2DEXT(36160, 36064 + var3, 3553, dfbColorTexturesFlip.getA(var3), 0);
                    }

                    GL20.glDrawBuffers(36064 + var3);
                    GL11.glClear(16384);
                }
            }

            setDrawBuffers(dfbDrawBuffers);
            checkFramebufferStatus("clear");
            checkGLError("clear");
        }
    }

    public static void setCamera(float var0) {
        Entity var1 = mc.getRenderViewEntity();
        double var2 = var1.lastTickPosX + (var1.posX - var1.lastTickPosX) * var0;
        double var4 = var1.lastTickPosY + (var1.posY - var1.lastTickPosY) * var0;
        double var6 = var1.lastTickPosZ + (var1.posZ - var1.lastTickPosZ) * var0;
        updateCameraOffset(var1);
        cameraPositionX = var2 - cameraOffsetX;
        cameraPositionY = var4;
        cameraPositionZ = var6 - cameraOffsetZ;
        GL11.glGetFloat(2983, projection.position(0));
        SMath.invertMat4FBFA(projectionInverse.position(0), projection.position(0), faProjectionInverse, faProjection);
        projection.position(0);
        projectionInverse.position(0);
        GL11.glGetFloat(2982, modelView.position(0));
        SMath.invertMat4FBFA(modelViewInverse.position(0), modelView.position(0), faModelViewInverse, faModelView);
        modelView.position(0);
        modelViewInverse.position(0);
        checkGLError("setCamera");
    }

    private static void updateCameraOffset(Entity var0) {
        double var1 = Math.abs(cameraPositionX - previousCameraPositionX);
        double var3 = Math.abs(cameraPositionZ - previousCameraPositionZ);
        double var5 = Math.abs(cameraPositionX);
        double var7 = Math.abs(cameraPositionZ);
        if (var1 > 1000.0 || var3 > 1000.0 || var5 > 1000000.0 || var7 > 1000000.0) {
            setCameraOffset(var0);
        }
    }

    private static void setCameraOffset(Entity var0) {
        if (var0 == null) {
            cameraOffsetX = 0;
            cameraOffsetZ = 0;
        } else {
            cameraOffsetX = (int)var0.posX / 1000 * 1000;
            cameraOffsetZ = (int)var0.posZ / 1000 * 1000;
        }
    }

    public static void setCameraShadow(float var0) {
        Entity var1 = mc.getRenderViewEntity();
        double var2 = var1.lastTickPosX + (var1.posX - var1.lastTickPosX) * var0;
        double var4 = var1.lastTickPosY + (var1.posY - var1.lastTickPosY) * var0;
        double var6 = var1.lastTickPosZ + (var1.posZ - var1.lastTickPosZ) * var0;
        updateCameraOffset(var1);
        cameraPositionX = var2 - cameraOffsetX;
        cameraPositionY = var4;
        cameraPositionZ = var6 - cameraOffsetZ;
        GL11.glGetFloat(2983, projection.position(0));
        SMath.invertMat4FBFA(projectionInverse.position(0), projection.position(0), faProjectionInverse, faProjection);
        projection.position(0);
        projectionInverse.position(0);
        GL11.glGetFloat(2982, modelView.position(0));
        SMath.invertMat4FBFA(modelViewInverse.position(0), modelView.position(0), faModelViewInverse, faModelView);
        modelView.position(0);
        modelViewInverse.position(0);
        GlStateManager.glColorPointer(0, 0, shadowMapWidth, shadowMapHeight);
        GL11.glMatrixMode(5889);
        GL11.glLoadIdentity();
        if (shadowMapIsOrtho) {
            GL11.glOrtho(-shadowMapHalfPlane, shadowMapHalfPlane, -shadowMapHalfPlane, shadowMapHalfPlane, 0.05F, 256.0);
        } else {
            GLU.gluPerspective(shadowMapFOV, (float)shadowMapWidth / shadowMapHeight, 0.05F, 256.0F);
        }

        GL11.glMatrixMode(5888);
        GL11.glLoadIdentity();
        GL11.glTranslatef(0.0F, 0.0F, -100.0F);
        GL11.glRotatef(90.0F, 1.0F, 0.0F, 0.0F);
        celestialAngle = mc.theWorld.getCelestialAngle(var0);
        sunAngle = celestialAngle < 0.75F ? celestialAngle + 0.25F : celestialAngle - 0.75F;
        float var8 = celestialAngle * -360.0F;
        float var9 = shadowAngleInterval > 0.0F ? var8 % shadowAngleInterval - shadowAngleInterval * 0.5F : 0.0F;
        if (sunAngle <= 0.5) {
            GL11.glRotatef(var8 - var9, 0.0F, 0.0F, 1.0F);
            GL11.glRotatef(sunPathRotation, 1.0F, 0.0F, 0.0F);
            shadowAngle = sunAngle;
        } else {
            GL11.glRotatef(var8 + 180.0F - var9, 0.0F, 0.0F, 1.0F);
            GL11.glRotatef(sunPathRotation, 1.0F, 0.0F, 0.0F);
            shadowAngle = sunAngle - 0.5F;
        }

        if (shadowMapIsOrtho) {
            float var10 = shadowIntervalSize;
            float var11 = var10 / 2.0F;
            GL11.glTranslatef((float)var2 % var10 - var11, (float)var4 % var10 - var11, (float)var6 % var10 - var11);
        }

        float var17 = sunAngle * (float) (Math.PI * 2);
        float var18 = (float)Math.cos(var17);
        float var12 = (float)Math.sin(var17);
        float var13 = sunPathRotation * (float) (Math.PI * 2);
        float var14 = var18;
        float var15 = var12 * (float)Math.cos(var13);
        float var16 = var12 * (float)Math.sin(var13);
        if (sunAngle > 0.5) {
            var14 = -var18;
            var15 = -var15;
            var16 = -var16;
        }

        shadowLightPositionVector[0] = var14;
        shadowLightPositionVector[1] = var15;
        shadowLightPositionVector[2] = var16;
        shadowLightPositionVector[3] = 0.0F;
        GL11.glGetFloat(2983, shadowProjection.position(0));
        SMath.invertMat4FBFA(shadowProjectionInverse.position(0), shadowProjection.position(0), faShadowProjectionInverse, faShadowProjection);
        shadowProjection.position(0);
        shadowProjectionInverse.position(0);
        GL11.glGetFloat(2982, shadowModelView.position(0));
        SMath.invertMat4FBFA(shadowModelViewInverse.position(0), shadowModelView.position(0), faShadowModelViewInverse, faShadowModelView);
        shadowModelView.position(0);
        shadowModelViewInverse.position(0);
        setProgramUniformMatrix4ARB(uniform_gbufferProjection, false, projection);
        setProgramUniformMatrix4ARB(uniform_gbufferProjectionInverse, false, projectionInverse);
        setProgramUniformMatrix4ARB(uniform_gbufferPreviousProjection, false, previousProjection);
        setProgramUniformMatrix4ARB(uniform_gbufferModelView, false, modelView);
        setProgramUniformMatrix4ARB(uniform_gbufferModelViewInverse, false, modelViewInverse);
        setProgramUniformMatrix4ARB(uniform_gbufferPreviousModelView, false, previousModelView);
        setProgramUniformMatrix4ARB(uniform_shadowProjection, false, shadowProjection);
        setProgramUniformMatrix4ARB(uniform_shadowProjectionInverse, false, shadowProjectionInverse);
        setProgramUniformMatrix4ARB(uniform_shadowModelView, false, shadowModelView);
        setProgramUniformMatrix4ARB(uniform_shadowModelViewInverse, false, shadowModelViewInverse);
        mc.gameSettings.thirdPersonView = 1;
        checkGLError("setCamera");
    }

    public static void preCelestialRotate() {
        GL11.glRotatef(sunPathRotation, 0.0F, 0.0F, 1.0F);
        checkGLError("preCelestialRotate");
    }

    public static void postCelestialRotate() {
        FloatBuffer var0 = tempMatrixDirectBuffer;
        var0.clear();
        GL11.glGetFloat(2982, var0);
        var0.get(tempMat, 0, 16);
        SMath.multiplyMat4xVec4(sunPosition, tempMat, sunPosModelView);
        SMath.multiplyMat4xVec4(moonPosition, tempMat, moonPosModelView);
        System.arraycopy(shadowAngle == sunAngle ? sunPosition : moonPosition, 0, shadowLightPosition, 0, 3);
        setProgramUniform3f(uniform_sunPosition, sunPosition[0], sunPosition[1], sunPosition[2]);
        setProgramUniform3f(uniform_moonPosition, moonPosition[0], moonPosition[1], moonPosition[2]);
        setProgramUniform3f(uniform_shadowLightPosition, shadowLightPosition[0], shadowLightPosition[1], shadowLightPosition[2]);
        if (customUniforms != null) {
            customUniforms.update();
        }

        checkGLError("postCelestialRotate");
    }

    public static void setUpPosition() {
        FloatBuffer var0 = tempMatrixDirectBuffer;
        var0.clear();
        GL11.glGetFloat(2982, var0);
        var0.get(tempMat, 0, 16);
        SMath.multiplyMat4xVec4(upPosition, tempMat, upPosModelView);
        setProgramUniform3f(uniform_upPosition, upPosition[0], upPosition[1], upPosition[2]);
        if (customUniforms != null) {
            customUniforms.update();
        }
    }

    public static void genCompositeMipmap() {
        if (hasGlGenMipmap) {
            for (int var0 = 0; var0 < usedColorBuffers; var0++) {
                if ((activeCompositeMipmapSetting & 1 << var0) != 0) {
                    GlStateManager.setActiveTexture(33984 + colorTextureImageUnit[var0]);
                    GL11.glTexParameteri(3553, 10241, 9987);
                    GL30.glGenerateMipmap(3553);
                }
            }

            GlStateManager.setActiveTexture(33984);
        }
    }

    public static void drawComposite() {
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        drawCompositeQuad();
        int var0 = activeProgram.getCountInstances();
        if (var0 > 1) {
            for (int var1 = 1; var1 < var0; var1++) {
                uniform_instanceId.setValue(var1);
                drawCompositeQuad();
            }

            uniform_instanceId.setValue(0);
        }
    }

    private static void drawCompositeQuad() {
        if (!isBothHandsRendered()) {
            GL11.glBegin(5);
            GL11.glTexCoord2f(0.0F, 0.0F);
            GL11.glVertex3f(0.0F, 0.0F, 0.0F);
            GL11.glTexCoord2f(1.0F, 0.0F);
            GL11.glVertex3f(1.0F, 0.0F, 0.0F);
            GL11.glTexCoord2f(0.0F, 1.0F);
            GL11.glVertex3f(0.0F, 1.0F, 0.0F);
            GL11.glTexCoord2f(1.0F, 1.0F);
            GL11.glVertex3f(1.0F, 1.0F, 0.0F);
            GL11.glEnd();
        } else {
            GL11.glBegin(7);
            GL11.glTexCoord2f(0.0F, 0.0F);
            GL11.glVertex3f(0.0F, 0.0F, 0.0F);
            GL11.glTexCoord2f(1.0F, 0.0F);
            GL11.glVertex3f(1.0F, 0.0F, 0.0F);
            GL11.glTexCoord2f(1.0F, 1.0F);
            GL11.glVertex3f(1.0F, 1.0F, 0.0F);
            GL11.glTexCoord2f(0.0F, 1.0F);
            GL11.glVertex3f(0.0F, 1.0F, 0.0F);
            GL11.glEnd();
        }
    }

    public static void renderDeferred() {
        if (!isShadowPass) {
            boolean var0 = checkBufferFlip(ProgramDeferredPre);
            if (hasDeferredPrograms) {
                checkGLError("pre-render Deferred");
                renderComposites(ProgramsDeferred, false);
                var0 = true;
            }

            if (var0) {
                bindGbuffersTextures();

                for (int var1 = 0; var1 < usedColorBuffers; var1++) {
                    EXTFramebufferObject.glFramebufferTexture2DEXT(36160, 36064 + var1, 3553, dfbColorTexturesFlip.getA(var1), 0);
                }

                if (ProgramWater.getDrawBuffers() != null) {
                    setDrawBuffers(ProgramWater.getDrawBuffers());
                } else {
                    setDrawBuffers(dfbDrawBuffers);
                }

                GlStateManager.setActiveTexture(33984);
                mc.getTextureManager().bindTexture(TextureMap.locationBlocksTexture);
            }
        }
    }

    public static void renderCompositeFinal() {
        if (!isShadowPass) {
            checkBufferFlip(ProgramCompositePre);
            checkGLError("pre-render CompositeFinal");
            renderComposites(ProgramsComposite, true);
        }
    }

    private static boolean checkBufferFlip(Program var0) {
        boolean var1 = false;
        Boolean[] var2 = var0.getBuffersFlip();

        for (int var3 = 0; var3 < usedColorBuffers; var3++) {
            if (Config.isTrue(var2[var3])) {
                dfbColorTexturesFlip.flip(var3);
                var1 = true;
            }
        }

        return var1;
    }

    private static void renderComposites(Program[] var0, boolean var1) {
        if (!isShadowPass) {
            GL11.glPushMatrix();
            GL11.glLoadIdentity();
            GL11.glMatrixMode(5889);
            GL11.glPushMatrix();
            GL11.glLoadIdentity();
            GL11.glOrtho(0.0, 1.0, 0.0, 1.0, 0.0, 1.0);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            GlStateManager.enableLighting();
            GlStateManager.disableAlpha();
            GlStateManager.disableBlend();
            GlStateManager.disableRescaleNormal();
            GlStateManager.clear(519);
            GlStateManager.depthMask(false);
            GlStateManager.disablePolygonOffset();
            if (usedShadowDepthBuffers >= 1) {
                GlStateManager.setActiveTexture(33988);
                GlStateManager.bindTexture(sfbDepthTextures.get(0));
                if (usedShadowDepthBuffers >= 2) {
                    GlStateManager.setActiveTexture(33989);
                    GlStateManager.bindTexture(sfbDepthTextures.get(1));
                }
            }

            for (int var2 = 0; var2 < usedColorBuffers; var2++) {
                GlStateManager.setActiveTexture(33984 + colorTextureImageUnit[var2]);
                GlStateManager.bindTexture(dfbColorTexturesFlip.getA(var2));
            }

            GlStateManager.setActiveTexture(33990);
            GlStateManager.bindTexture(dfbDepthTextures.get(0));
            if (usedDepthBuffers >= 2) {
                GlStateManager.setActiveTexture(33995);
                GlStateManager.bindTexture(dfbDepthTextures.get(1));
                if (usedDepthBuffers >= 3) {
                    GlStateManager.setActiveTexture(33996);
                    GlStateManager.bindTexture(dfbDepthTextures.get(2));
                }
            }

            for (int var7 = 0; var7 < usedShadowColorBuffers; var7++) {
                GlStateManager.setActiveTexture(33997 + var7);
                GlStateManager.bindTexture(sfbColorTextures.get(var7));
            }

            if (noiseTextureEnabled) {
                GlStateManager.setActiveTexture(33984 + noiseTexture.getTextureUnit());
                GlStateManager.bindTexture(noiseTexture.getTextureId());
            }

            if (var1) {
                bindCustomTextures(customTexturesComposite);
            } else {
                bindCustomTextures(customTexturesDeferred);
            }

            GlStateManager.setActiveTexture(33984);

            for (int var8 = 0; var8 < usedColorBuffers; var8++) {
                EXTFramebufferObject.glFramebufferTexture2DEXT(36160, 36064 + var8, 3553, dfbColorTexturesFlip.getB(var8), 0);
            }

            EXTFramebufferObject.glFramebufferTexture2DEXT(36160, 36096, 3553, dfbDepthTextures.get(0), 0);
            GL20.glDrawBuffers(dfbDrawBuffers);
            checkGLError("pre-composite");

            for (Program var5 : var0) {
                if (var5.getId() != 0) {
                    useProgram(var5);
                    checkGLError(var5.getName());
                    if (activeCompositeMipmapSetting != 0) {
                        genCompositeMipmap();
                    }

                    preDrawComposite();
                    drawComposite();
                    postDrawComposite();

                    for (int var6 = 0; var6 < usedColorBuffers; var6++) {
                        if (var5.getToggleColorTextures()[var6]) {
                            dfbColorTexturesFlip.flip(var6);
                            GlStateManager.setActiveTexture(33984 + colorTextureImageUnit[var6]);
                            GlStateManager.bindTexture(dfbColorTexturesFlip.getA(var6));
                            EXTFramebufferObject.glFramebufferTexture2DEXT(36160, 36064 + var6, 3553, dfbColorTexturesFlip.getB(var6), 0);
                        }
                    }

                    GlStateManager.setActiveTexture(33984);
                }
            }

            checkGLError("composite");
            if (var1) {
                renderFinal();
                isCompositeRendered = true;
            }

            GlStateManager.enablePolygonOffset();
            GlStateManager.enableLighting();
            GlStateManager.enableAlpha();
            GlStateManager.enableBlend();
            GlStateManager.clear(515);
            GlStateManager.depthMask(true);
            GL11.glPopMatrix();
            GL11.glMatrixMode(5888);
            GL11.glPopMatrix();
            useProgram(ProgramNone);
        }
    }

    private static void preDrawComposite() {
        RenderScale var0 = activeProgram.getRenderScale();
        if (var0 != null) {
            int var1 = (int)(renderWidth * var0.getOffsetX());
            int var2 = (int)(renderHeight * var0.getOffsetY());
            int var3 = (int)(renderWidth * var0.getScale());
            int var4 = (int)(renderHeight * var0.getScale());
            GlStateManager.glColorPointer(var1, var2, var3, var4);
        }
    }

    private static void postDrawComposite() {
        RenderScale var0 = activeProgram.getRenderScale();
        if (var0 != null) {
            GlStateManager.glColorPointer(0, 0, renderWidth, renderHeight);
        }
    }

    private static void renderFinal() {
        isRenderingDfb = false;
        mc.getFramebuffer().bindFramebuffer(true);
        OpenGlHelper.glFramebufferTexture2D(OpenGlHelper.GL_FRAMEBUFFER, OpenGlHelper.GL_COLOR_ATTACHMENT0, 3553, mc.getFramebuffer().framebufferTexture, 0);
        GlStateManager.glColorPointer(0, 0, mc.displayWidth, mc.displayHeight);
        if (EntityRenderer.anaglyphEnable) {
            boolean var0 = EntityRenderer.shaderCount != 0;
            GlStateManager.colorMask(var0, !var0, !var0, true);
        }

        GlStateManager.depthMask(true);
        GL11.glClearColor(clearColorR, clearColorG, clearColorB, 1.0F);
        GL11.glClear(16640);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.enableLighting();
        GlStateManager.disableAlpha();
        GlStateManager.disableBlend();
        GlStateManager.disableRescaleNormal();
        GlStateManager.clear(519);
        GlStateManager.depthMask(false);
        checkGLError("pre-final");
        useProgram(ProgramFinal);
        checkGLError("final");
        if (activeCompositeMipmapSetting != 0) {
            genCompositeMipmap();
        }

        drawComposite();
        checkGLError("renderCompositeFinal");
    }

    public static void endRender() {
        if (isShadowPass) {
            checkGLError("shadow endRender");
        } else {
            if (!isCompositeRendered) {
                renderCompositeFinal();
            }

            isRenderingWorld = false;
            GlStateManager.colorMask(true, true, true, true);
            useProgram(ProgramNone);
            RenderHelper.disableStandardItemLighting();
            checkGLError("endRender end");
        }
    }

    public static void beginSky() {
        isRenderingSky = true;
        fogEnabled = true;
        setDrawBuffers(dfbDrawBuffers);
        useProgram(ProgramSkyTextured);
        pushEntity(-2, 0);
    }

    public static void setSkyColor(Vec3 var0) {
        skyColorR = (float)var0.xCoord;
        skyColorG = (float)var0.yCoord;
        skyColorB = (float)var0.zCoord;
        setProgramUniform3f(uniform_skyColor, skyColorR, skyColorG, skyColorB);
    }

    public static void drawHorizon() {
        WorldRenderer var0 = Tessellator.getInstance().getWorldRenderer();
        float var1 = mc.gameSettings.renderDistanceChunks * 16;
        double var2 = var1 * 0.9238;
        double var4 = var1 * 0.3826;
        double var6 = -var4;
        double var8 = -var2;
        double var10 = 16.0;
        double var12 = -cameraPositionY;
        var0.begin(7, DefaultVertexFormats.aqD);
        var0.pos(var6, var12, var8).endVertex();
        var0.pos(var6, var10, var8).endVertex();
        var0.pos(var8, var10, var6).endVertex();
        var0.pos(var8, var12, var6).endVertex();
        var0.pos(var8, var12, var6).endVertex();
        var0.pos(var8, var10, var6).endVertex();
        var0.pos(var8, var10, var4).endVertex();
        var0.pos(var8, var12, var4).endVertex();
        var0.pos(var8, var12, var4).endVertex();
        var0.pos(var8, var10, var4).endVertex();
        var0.pos(var6, var10, var2).endVertex();
        var0.pos(var6, var12, var2).endVertex();
        var0.pos(var6, var12, var2).endVertex();
        var0.pos(var6, var10, var2).endVertex();
        var0.pos(var4, var10, var2).endVertex();
        var0.pos(var4, var12, var2).endVertex();
        var0.pos(var4, var12, var2).endVertex();
        var0.pos(var4, var10, var2).endVertex();
        var0.pos(var2, var10, var4).endVertex();
        var0.pos(var2, var12, var4).endVertex();
        var0.pos(var2, var12, var4).endVertex();
        var0.pos(var2, var10, var4).endVertex();
        var0.pos(var2, var10, var6).endVertex();
        var0.pos(var2, var12, var6).endVertex();
        var0.pos(var2, var12, var6).endVertex();
        var0.pos(var2, var10, var6).endVertex();
        var0.pos(var4, var10, var8).endVertex();
        var0.pos(var4, var12, var8).endVertex();
        var0.pos(var4, var12, var8).endVertex();
        var0.pos(var4, var10, var8).endVertex();
        var0.pos(var6, var10, var8).endVertex();
        var0.pos(var6, var12, var8).endVertex();
        var0.pos(var8, var12, var8).endVertex();
        var0.pos(var8, var12, var2).endVertex();
        var0.pos(var2, var12, var2).endVertex();
        var0.pos(var2, var12, var8).endVertex();
        Tessellator.getInstance().draw();
    }

    public static void disableFog() {
        setUpPosition();
        GL11.glColor3f(fogColorR, fogColorG, fogColorB);
        drawHorizon();
        GL11.glColor3f(skyColorR, skyColorG, skyColorB);
    }

    public static void enableLightmap() {
        isRenderingSky = false;
        setDrawBuffers(dfbDrawBuffers);
        useProgram(lightmapEnabled ? ProgramTexturedLit : ProgramTextured);
        endClouds();
    }

    public static void beginUpdateChunks() {
        checkGLError("beginUpdateChunks1");
        checkFramebufferStatus("beginUpdateChunks1");
        if (!isShadowPass) {
            useProgram(ProgramTerrain);
        }

        checkGLError("beginUpdateChunks2");
        checkFramebufferStatus("beginUpdateChunks2");
    }

    public static void endUpdateChunks() {
        checkGLError("endUpdateChunks1");
        checkFramebufferStatus("endUpdateChunks1");
        if (!isShadowPass) {
            useProgram(ProgramTerrain);
        }

        checkGLError("endUpdateChunks2");
        checkFramebufferStatus("endUpdateChunks2");
    }

    public static boolean shouldRenderClouds(GameSettings var0) {
        if (!shaderPackLoaded) {
            return true;
        }

        checkGLError("shouldRenderClouds");
        return isShadowPass ? configCloudShadow : var0.clouds > 0;
    }

    public static void saveShaderPackOptions() {
        fogEnabled = true;
        pushEntity(-3, 0);
        useProgram(ProgramClouds);
    }

    public static void beginEntities() {
        disableLightmap();
        endClouds();
        useProgram(lightmapEnabled ? ProgramTexturedLit : ProgramTextured);
    }

    public static void beginLitParticles() {
        if (isRenderingWorld) {
            useProgram(ProgramEntities);
        }
    }

    public static void nextEntity(Entity var0) {
        if (isRenderingWorld) {
            useProgram(ProgramEntities);
            setEntityId(var0);
        }
    }

    public static void setEntityId(Entity var0) {
        if (uniform_entityId.isDefined()) {
            int var1 = EntityUtils.getEntityIdByClass(var0);
            int var2 = EntityAliases.getEntityAliasId(var1);
            if (var2 >= 0) {
                var1 = var2;
            }

            uniform_entityId.setValue(var1);
        }
    }

    public static void beginSpiderEyes() {
        if (isRenderingWorld && ProgramSpiderEyes.getId() != ProgramNone.getId()) {
            useProgram(ProgramSpiderEyes);
            GlStateManager.enableAlpha();
            GlStateManager.alphaFunc(516, 0.0F);
            GlStateManager.blendFunc(770, 771);
        }
    }

    public static void endSpiderEyes() {
        if (isRenderingWorld && ProgramSpiderEyes.getId() != ProgramNone.getId()) {
            useProgram(ProgramEntities);
            GlStateManager.disableAlpha();
        }
    }

    public static void endLivingDamage() {
        if (isRenderingWorld) {
            setEntityId(null);
            useProgram(lightmapEnabled ? ProgramTexturedLit : ProgramTextured);
        }
    }

    public static void scheduleResize() {
        if (isRenderingWorld) {
            isEntitiesGlowing = true;
        }
    }

    public static void scheduleResizeShadow() {
        if (isRenderingWorld) {
            isEntitiesGlowing = false;
        }
    }

    public static void setEntityColor(float var0, float var1, float var2, float var3) {
        if (isRenderingWorld && !isShadowPass) {
            uniform_entityColor.setValue(var0, var1, var2, var3);
        }
    }

    public static void beginBeacon() {
        if (isRenderingWorld) {
            ShadersTex.bindTexture(defaultTexture);
            if (!isShadowPass) {
                setDrawBuffers(drawBuffersColorAtt0);
            }
        }
    }

    public static void endWeather() {
        if (isRenderingWorld && !isShadowPass) {
            setDrawBuffers(ProgramEntities.getDrawBuffers());
        }
    }

    public static void beginBlockEntities() {
        if (isRenderingWorld) {
            checkGLError("beginBlockEntities");
            useProgram(ProgramBlock);
        }
    }

    public static void nextBlockEntity(TileEntity var0) {
        if (isRenderingWorld) {
            checkGLError("nextBlockEntity");
            useProgram(ProgramBlock);
            setBlockEntityId(var0);
        }
    }

    public static void setBlockEntityId(TileEntity var0) {
        if (uniform_blockEntityId.isDefined()) {
            int var1 = getBlockEntityId(var0);
            uniform_blockEntityId.setValue(var1);
        }
    }

    private static int getBlockEntityId(TileEntity var0) {
        if (var0 == null) {
            return -1;
        }

        Block var1 = var0.getBlockType();
        if (var1 == null) {
            return 0;
        }

        int var2 = Block.getIdFromBlock(var1);
        int var3 = var0.getBlockMetadata();
        int var4 = BlockAliases.getBlockAliasId(var2, var3);
        if (var4 >= 0) {
            var2 = var4;
        }

        return var2;
    }

    public static void endBlockEntities() {
        if (isRenderingWorld) {
            checkGLError("endBlockEntities");
            setBlockEntityId(null);
            useProgram(lightmapEnabled ? ProgramTexturedLit : ProgramTextured);
            ShadersTex.bindNSTextures(defaultTexture.getMultiTexID());
        }
    }

    public static void resetCustomTextures() {
        useProgram(ProgramTexturedLit);
    }

    public static void disableTexture2D() {
        useProgram(ProgramTextured);
    }

    public static void enableTexture2D() {
        useProgram(ProgramTexturedLit);
    }

    public static void readCenterDepth() {
        if (!isShadowPass && centerDepthSmoothEnabled) {
            tempDirectFloatBuffer.clear();
            GL11.glReadPixels(renderWidth / 2, renderHeight / 2, 1, 1, 6402, 5126, tempDirectFloatBuffer);
            centerDepth = tempDirectFloatBuffer.get(0);
            float var0 = (float)diffSystemTime * 0.01F;
            float var1 = (float)Math.exp(Math.log(0.5) * var0 / centerDepthSmoothHalflife);
            centerDepthSmooth = centerDepthSmooth * var1 + centerDepth * (1.0F - var1);
        }
    }

    public static void beginWeather() {
        if (!isShadowPass) {
            if (usedDepthBuffers >= 3) {
                GlStateManager.setActiveTexture(33996);
                GL11.glCopyTexSubImage2D(3553, 0, 0, 0, 0, 0, renderWidth, renderHeight);
                GlStateManager.setActiveTexture(33984);
            }

            GlStateManager.disableRescaleNormal();
            GlStateManager.enableBlend();
            GlStateManager.blendFunc(770, 771);
            GlStateManager.enableAlpha();
            useProgram(ProgramWeather);
        }
    }

    public static void beginWater() {
        GlStateManager.disableBlend();
        useProgram(ProgramTexturedLit);
    }

    public static void preWater() {
        if (usedDepthBuffers >= 2) {
            GlStateManager.setActiveTexture(33995);
            checkGLError("pre copy depth");
            GL11.glCopyTexSubImage2D(3553, 0, 0, 0, 0, 0, renderWidth, renderHeight);
            checkGLError("copy depth");
            GlStateManager.setActiveTexture(33984);
        }

        ShadersTex.bindNSTextures(defaultTexture.getMultiTexID());
    }

    public static void enableFog() {
        if (isRenderingWorld) {
            if (!isShadowPass) {
                renderDeferred();
                useProgram(ProgramWater);
                GlStateManager.enableBlend();
                GlStateManager.depthMask(true);
            } else {
                GlStateManager.depthMask(true);
            }
        }
    }

    public static void preSkyList() {
        if (isRenderingWorld) {
            if (isShadowPass) {
            }

            useProgram(lightmapEnabled ? ProgramTexturedLit : ProgramTextured);
        }
    }

    public static void applyHandDepth() {
        if (configHandDepthMul != 1.0) {
            GL11.glScaled(1.0, 1.0, configHandDepthMul);
        }
    }

    public static void beginHand(boolean var0) {
        GL11.glMatrixMode(5888);
        GL11.glPushMatrix();
        GL11.glMatrixMode(5889);
        GL11.glPushMatrix();
        GL11.glMatrixMode(5888);
        if (var0) {
            useProgram(ProgramHandWater);
        } else {
            useProgram(ProgramHand);
        }

        checkGLError("beginHand");
        checkFramebufferStatus("beginHand");
    }

    public static void endHand() {
        checkGLError("pre endHand");
        checkFramebufferStatus("pre endHand");
        GL11.glMatrixMode(5889);
        GL11.glPopMatrix();
        GL11.glMatrixMode(5888);
        GL11.glPopMatrix();
        GlStateManager.blendFunc(770, 771);
        checkGLError("endHand");
    }

    public static void endEntitiesGlowing() {
        GlStateManager.disablePolygonOffset();
        GlStateManager.disableBlend();
    }

    public static void popEntity() {
    }

    public static void glEnableWrapper(int var0) {
        GL11.glEnable(var0);
        if (var0 == 3553) {
            endEntities();
        } else if (var0 == 2912) {
            beginFPOverlay();
        }
    }

    public static void glDisableWrapper(int var0) {
        GL11.glDisable(var0);
        if (var0 == 3553) {
            beginLivingDamage();
        } else if (var0 == 2912) {
            disableLightmap();
        }
    }

    public static void sglDisableT2D(int var0) {
        GL11.glEnable(var0);
        endEntities();
    }

    public static void sglEnableFog(int var0) {
        GL11.glDisable(var0);
        beginLivingDamage();
    }

    public static void sglDisableFog(int var0) {
        GL11.glEnable(var0);
        beginFPOverlay();
    }

    public static void setFogMode(int var0) {
        GL11.glDisable(var0);
        disableLightmap();
    }

    public static void endEntities() {
        if (isRenderingSky) {
            useProgram(ProgramSkyTextured);
        } else if (activeProgram == ProgramBasic) {
            useProgram(lightmapEnabled ? ProgramTexturedLit : ProgramTextured);
        }
    }

    public static void beginLivingDamage() {
        if (isRenderingSky) {
            useProgram(ProgramSkyBasic);
        } else if (activeProgram == ProgramTextured || activeProgram == ProgramTexturedLit) {
            useProgram(ProgramBasic);
        }
    }

    public static void pushProgram() {
        programStack.push(activeProgram);
    }

    public static void endLeash() {
        Program var0 = programStack.pop();
        useProgram(var0);
    }

    public static void endSky() {
        pushProgram();
        useProgram(ProgramBasic);
    }

    public static void resize() {
        endLeash();
    }

    public static void beginFPOverlay() {
        fogEnabled = true;
        setProgramUniform1i(uniform_fogMode, fogMode);
        setProgramUniform1f(uniform_fogDensity, fogDensity);
    }

    public static void disableLightmap() {
        fogEnabled = false;
        setProgramUniform1i(uniform_fogMode, 0);
    }

    public static void setFogDensity(float param) {
        fogDensity = param;
        if (fogEnabled) {
            setProgramUniform1f(uniform_fogDensity, param);
        }
    }

    public static void sglFogi(int var0, int var1) {
        GL11.glFogi(var0, var1);
        if (var0 == 2917) {
            fogMode = var1;
            if (fogEnabled) {
                setProgramUniform1i(uniform_fogMode, fogMode);
            }
        }
    }

    public static void beginLeash() {
        lightmapEnabled = true;
        if (activeProgram == ProgramTextured) {
            useProgram(ProgramTexturedLit);
        }
    }

    public static void endBeacon() {
        lightmapEnabled = false;
        if (activeProgram == ProgramTexturedLit) {
            useProgram(ProgramTextured);
        }
    }

    public static int getEntityData2() {
        return entityData[entityDataIndex * 2];
    }

    public static int getEntityData() {
        return entityData[entityDataIndex * 2 + 1];
    }

    public static int setEntityData1(int var0) {
        entityData[entityDataIndex * 2] = entityData[entityDataIndex * 2] & 65535 | var0 << 16;
        return var0;
    }

    public static int setEntityData2(int var0) {
        entityData[entityDataIndex * 2 + 1] = entityData[entityDataIndex * 2 + 1] & -65536 | var0 & 65535;
        return var0;
    }

    public static void pushEntity(int var0, int var1) {
        entityDataIndex++;
        entityData[entityDataIndex * 2] = var0 & 65535 | var1 << 16;
        entityData[entityDataIndex * 2 + 1] = 0;
    }

    public static void pushEntity(int var0) {
        entityDataIndex++;
        entityData[entityDataIndex * 2] = var0 & 65535;
        entityData[entityDataIndex * 2 + 1] = 0;
    }

    public static void pushEntity(Block var0) {
        entityDataIndex++;
        int var1 = var0.getLightValue();
        entityData[entityDataIndex * 2] = Block.blockRegistry.getIDForObject(var0) & 65535 | var1 << 16;
        entityData[entityDataIndex * 2 + 1] = 0;
    }

    public static void endClouds() {
        entityData[entityDataIndex * 2] = 0;
        entityData[entityDataIndex * 2 + 1] = 0;
        entityDataIndex--;
    }

    public static void mcProfilerEndSection() {
        mc.mcProfiler.endSection();
    }

    public static String getShaderPackName() {
        return shaderPack == null ? null : (shaderPack instanceof ShaderPackNone ? null : shaderPack.getName());
    }

    public static InputStream getShaderPackResourceStream(String var0) {
        return shaderPack == null ? null : shaderPack.getResourceAsStream(var0);
    }

    public static void nextAntialiasingLevel(boolean var0) {
        if (var0) {
            configAntialiasingLevel += 2;
            if (configAntialiasingLevel > 4) {
                configAntialiasingLevel = 0;
            }
        } else {
            configAntialiasingLevel -= 2;
            if (configAntialiasingLevel < 0) {
                configAntialiasingLevel = 4;
            }
        }

        configAntialiasingLevel = configAntialiasingLevel / 2 * 2;
        configAntialiasingLevel = Config.limit(configAntialiasingLevel, 0, 4);
    }

    public static void checkShadersModInstalled() {
        try {
            Class var0 = Class.forName("shadersmod.transform.SMCClassTransformer");
        } catch (Throwable var1) {
            return;
        }

        throw new RuntimeException("Shaders Mod detected. Please remove it, OptiFine has built-in support for shaders.");
    }

    public static void resourcesReloaded() {
        loadShaderPackResources();
        if (shaderPackLoaded) {
            BlockAliases.resourcesReloaded();
            ItemAliases.resourcesReloaded();
            EntityAliases.resourcesReloaded();
        }
    }

    private static void loadShaderPackResources() {
        shaderPackResources = new HashMap<>();
        if (shaderPackLoaded) {
            ArrayList var0 = new ArrayList();
            String var1 = "/shaders/lang/";
            String var2 = "en_US";
            String var3 = ".lang";
            var0.add(var1 + var2 + var3);
            if (!Config.getGameSettings().language.equals(var2)) {
                var0.add(var1 + Config.getGameSettings().language + var3);
            }

            try {
                for (String var5 : (Iterable<String>)(Object)var0) {
                    InputStream var6 = shaderPack.getResourceAsStream(var5);
                    if (var6 != null) {
                        PropertiesOrdered var7 = new PropertiesOrdered();
                        Lang.loadLocaleData(var6, var7);
                        var6.close();

                        for (String var9 : (Iterable<String>)(Object)var7.keySet()) {
                            String var10 = var7.getProperty(var9);
                            shaderPackResources.put(var9, var10);
                        }
                    }
                }
            } catch (IOException var11) {
                var11.printStackTrace();
            }
        }
    }

    public static String translate(String x, String y) {
        String var2 = shaderPackResources.get(x);
        return var2 == null ? y : var2;
    }

    public static boolean isProgramPath(String var0) {
        if (var0 == null) {
            return false;
        }

        if (var0.length() == 0) {
            return false;
        }

        int var1 = var0.lastIndexOf("/");
        if (var1 >= 0) {
            var0 = var0.substring(var1 + 1);
        }

        Program var2 = getProgram(var0);
        return var2 != null;
    }

    public static Program getProgram(String var0) {
        return programs.getProgram(var0);
    }

    public static void setItemToRenderMain(ItemStack var0) {
        itemToRenderMainTranslucent = isTranslucentBlock(var0);
    }

    public static void setItemToRenderOff(ItemStack var0) {
        itemToRenderOffTranslucent = isTranslucentBlock(var0);
    }

    public static boolean isItemToRenderMainTranslucent() {
        return itemToRenderMainTranslucent;
    }

    public static boolean isItemToRenderOffTranslucent() {
        return itemToRenderOffTranslucent;
    }

    public static boolean isCustomUniforms() {
        return isHandRenderedMain && isHandRenderedOff;
    }

    private static boolean isTranslucentBlock(ItemStack var0) {
        if (var0 == null) {
            return false;
        }

        Item var1 = var0.getItem();
        if (var1 == null) {
            return false;
        }

        if (var1 instanceof ItemBlock var2) {
            Block var3 = var2.getBlock();
            if (var3 == null) {
                return false;
            }

            EnumWorldBlockLayer var4 = var3.getBlockLayer();
            return var4 == EnumWorldBlockLayer.TRANSLUCENT;
        } else {
            return false;
        }
    }

    public static boolean isSkipRenderHand() {
        return skipRenderHandMain;
    }

    public static boolean isRenderBothHands() {
        return !skipRenderHandMain && !skipRenderHandOff;
    }

    public static void setSkipRenderHands(boolean var0, boolean var1) {
        skipRenderHandMain = var0;
        skipRenderHandOff = var1;
    }

    public static void setHandsRendered(boolean var0, boolean var1) {
        isHandRenderedMain = var0;
        isHandRenderedOff = var1;
    }

    public static boolean isHandRenderedMain() {
        return isHandRenderedMain;
    }

    public static boolean isHandRenderedOff() {
        return isHandRenderedOff;
    }

    public static float getShadowRenderDistance() {
        return shadowDistanceRenderMul < 0.0F ? -1.0F : shadowMapHalfPlane * shadowDistanceRenderMul;
    }

    public static void setRenderingFirstPersonHand(boolean var0) {
        isRenderingFirstPersonHand = var0;
    }

    public static boolean isRenderingFirstPersonHand() {
        return isRenderingFirstPersonHand;
    }

    public static void beginParticles() {
        if (isRenderingWorld) {
            useProgram(ProgramBeaconBeam);
        }
    }

    public static void endParticles() {
        if (isRenderingWorld) {
            useProgram(ProgramBlock);
        }
    }

    public static World getCurrentWorld() {
        return currentWorld;
    }

    public static BlockPos getCameraPosition() {
        return new BlockPos(cameraPositionX, cameraPositionY, cameraPositionZ);
    }

    public static boolean canRenderQuads() {
        return customUniforms != null;
    }

    public static boolean isBothHandsRendered() {
        return !hasGeometryShaders || capabilities.GL_NV_geometry_shader4;
    }
}
