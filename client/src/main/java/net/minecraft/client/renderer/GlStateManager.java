package net.minecraft.client.renderer;

import java.nio.ByteBuffer;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import net.minecraft.src.Config;
import net.optifine.SmartAnimations;
import net.optifine.render.GlAlphaState;
import net.optifine.render.GlBlendState;
import net.optifine.shaders.Shaders;
import net.optifine.util.LockCounter;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL14;

public class GlStateManager {
    private static final GlStateManager.AlphaState alphaState = new GlStateManager.AlphaState();
    private static final GlStateManager.BooleanState lightingState = new GlStateManager.BooleanState(2896);
    private static final GlStateManager.BooleanState[] lightState = new GlStateManager.BooleanState[8];
    private static final GlStateManager.ColorMaterialState colorMaterialState = new GlStateManager.ColorMaterialState();
    private static final GlStateManager.BlendState blendState = new GlStateManager.BlendState();
    private static final GlStateManager.DepthState depthState = new GlStateManager.DepthState();
    private static final GlStateManager.FogState fogState = new GlStateManager.FogState();
    private static final GlStateManager.CullState cullState = new GlStateManager.CullState();
    private static final GlStateManager.PolygonOffsetState polygonOffsetState = new GlStateManager.PolygonOffsetState();
    private static final GlStateManager.ColorLogicState colorLogicState = new GlStateManager.ColorLogicState();
    private static final GlStateManager.TexGenState texGenState = new GlStateManager.TexGenState();
    private static final GlStateManager.ClearState clearState = new GlStateManager.ClearState();
    private static final GlStateManager.StencilState stencilState = new GlStateManager.StencilState();
    private static final GlStateManager.BooleanState normalizeState = new GlStateManager.BooleanState(2977);
    private static int activeTextureUnit = 0;
    private static final GlStateManager.TextureState[] textureState = new GlStateManager.TextureState[32];
    private static int activeShadeModel = 7425;
    private static final GlStateManager.BooleanState rescaleNormalState = new GlStateManager.BooleanState(32826);
    private static final GlStateManager.ColorMask colorMaskState = new GlStateManager.ColorMask();
    private static final GlStateManager.Color colorState = new GlStateManager.Color();
    public static boolean akY = true;
    private static final LockCounter alphaLock = new LockCounter();
    private static final GlAlphaState alphaLockState = new GlAlphaState();
    private static final LockCounter blendLock = new LockCounter();
    private static final GlBlendState blendLockState = new GlBlendState();
    private static boolean ald;
    private static boolean ale = false;
    private static final int[] anM = new int[4];
    private static boolean anN;

    public static void pushAttrib() {
        GL11.glPushAttrib(8256);
    }

    public static void popAttrib() {
        GL11.glPopAttrib();
    }

    public static void disableAlpha() {
        if (alphaLock.isLocked()) {
            alphaLockState.setDisabled();
        } else {
            alphaState.alphaTest.setDisabled();
        }
    }

    public static void enableAlpha() {
        if (alphaLock.isLocked()) {
            alphaLockState.setEnabled();
        } else {
            alphaState.alphaTest.setEnabled();
        }
    }

    public static void alphaFunc(int func, float ref) {
        if (alphaLock.isLocked()) {
            alphaLockState.setFuncRef(func, ref);
        } else if (func != alphaState.func || ref != alphaState.ref) {
            alphaState.func = func;
            alphaState.ref = ref;
            GL11.glAlphaFunc(func, ref);
        }
    }

    public static void enablePolygonOffset() {
        lightingState.setEnabled();
    }

    public static void disablePolygonOffset() {
        lightingState.setDisabled();
    }

    public static void disableLight(int light) {
        lightState[light].setEnabled();
    }

    public static void colorLogicOp(int opcode) {
        lightState[opcode].setDisabled();
    }

    public static void enableNormalize() {
        colorMaterialState.colorMaterial.setEnabled();
    }

    public static void disableNormalize() {
        colorMaterialState.colorMaterial.setDisabled();
    }

    public static void colorMaterial(int face, int mode) {
        if (face != colorMaterialState.face || mode != colorMaterialState.mode) {
            colorMaterialState.face = face;
            colorMaterialState.mode = mode;
            GL11.glColorMaterial(face, mode);
        }
    }

    public static void enableRescaleNormal() {
        depthState.depthTest.setDisabled();
    }

    public static void disableRescaleNormal() {
        depthState.depthTest.setEnabled();
    }

    public static void clear(int mask) {
        if (mask != depthState.depthFunc) {
            depthState.depthFunc = mask;
            GL11.glDepthFunc(mask);
        }
    }

    public static void depthMask(boolean flagIn) {
        if (flagIn != depthState.maskEnabled) {
            depthState.maskEnabled = flagIn;
            GL11.glDepthMask(flagIn);
        }
    }

    public static void disableBlend() {
        if (blendLock.isLocked()) {
            blendLockState.setDisabled();
        } else {
            blendState.blend.setDisabled();
        }
    }

    public static void enableBlend() {
        if (blendLock.isLocked()) {
            blendLockState.setEnabled();
        } else {
            blendState.blend.setEnabled();
        }
    }

    public static void bq(boolean enabled) {
        ald = enabled;
    }

    public static boolean RI() {
        return ald;
    }

    public static void blendFunc(int srcFactor, int dstFactor) {
        if (ald && srcFactor == 770 && dstFactor == 771) {
            tryBlendFuncSeparate(srcFactor, dstFactor, 1, 771);
        } else {
            if (blendLock.isLocked()) {
                blendLockState.setFactors(srcFactor, dstFactor);
            } else if (srcFactor != blendState.srcFactor || dstFactor != blendState.dstFactor || srcFactor != blendState.srcFactorAlpha || dstFactor != blendState.dstFactorAlpha) {
                blendState.srcFactor = srcFactor;
                blendState.dstFactor = dstFactor;
                blendState.srcFactorAlpha = srcFactor;
                blendState.dstFactorAlpha = dstFactor;
                if (Config.isShowGlErrors()) {
                    Shaders.uniform_blendFunc.setValue(srcFactor, dstFactor, srcFactor, dstFactor);
                }

                GL11.glBlendFunc(srcFactor, dstFactor);
            }
        }
    }

    public static void tryBlendFuncSeparate(int srcFactor, int dstFactor, int srcFactorAlpha, int dstFactorAlpha) {
        if (ald && srcFactor == 770 && dstFactor == 771) {
            srcFactorAlpha = 1;
            dstFactorAlpha = 771;
        }

        if (blendLock.isLocked()) {
            blendLockState.setFactors(srcFactor, dstFactor, srcFactorAlpha, dstFactorAlpha);
        } else if (srcFactor != blendState.srcFactor || dstFactor != blendState.dstFactor || srcFactorAlpha != blendState.srcFactorAlpha || dstFactorAlpha != blendState.dstFactorAlpha) {
            blendState.srcFactor = srcFactor;
            blendState.dstFactor = dstFactor;
            blendState.srcFactorAlpha = srcFactorAlpha;
            blendState.dstFactorAlpha = dstFactorAlpha;
            if (Config.isShowGlErrors()) {
                Shaders.uniform_blendFunc.setValue(srcFactor, dstFactor, srcFactorAlpha, dstFactorAlpha);
            }

            OpenGlHelper.glBlendFunc(srcFactor, dstFactor, srcFactorAlpha, dstFactorAlpha);
        }
    }

    public static void enableColorMaterial() {
        fogState.fog.setEnabled();
    }

    public static void disableColorMaterial() {
        fogState.fog.setDisabled();
    }

    public static void setFog(int param) {
        if (param != fogState.mode) {
            fogState.mode = param;
            GL11.glFogi(2917, param);
            if (Config.isShowGlErrors()) {
                Shaders.sglEnableT2D(param);
            }
        }
    }

    public static void setFogDensity(float param) {
        if (param < 0.0F) {
            param = 0.0F;
        }

        if (param != fogState.density) {
            fogState.density = param;
            GL11.glFogf(2914, param);
            if (Config.isShowGlErrors()) {
                Shaders.setFogDensity(param);
            }
        }
    }

    public static void setFogStart(float param) {
        if (param != fogState.start) {
            fogState.start = param;
            GL11.glFogf(2915, param);
        }
    }

    public static void setFogEnd(float param) {
        if (param != fogState.end) {
            fogState.end = param;
            GL11.glFogf(2916, param);
        }
    }

    public static void glFog(int pname, FloatBuffer params) {
        GL11.glFog(pname, params);
    }

    public static void glFogi(int pname, int param) {
        GL11.glFogi(pname, param);
    }

    public static void disableDepth() {
        cullState.cullFace.setEnabled();
    }

    public static void enableDepth() {
        cullState.cullFace.setDisabled();
    }

    public static void shadeModel(int mode) {
        if (mode != cullState.mode) {
            cullState.mode = mode;
            GL11.glCullFace(mode);
        }
    }

    public static void enableFog() {
        polygonOffsetState.polygonOffsetFill.setEnabled();
    }

    public static void disableFog() {
        polygonOffsetState.polygonOffsetFill.setDisabled();
    }

    public static void doPolygonOffset(float factor, float units) {
        if (factor != polygonOffsetState.factor || units != polygonOffsetState.units) {
            polygonOffsetState.factor = factor;
            polygonOffsetState.units = units;
            GL11.glPolygonOffset(factor, units);
        }
    }

    public static void enableCull() {
        colorLogicState.colorLogicOp.setEnabled();
    }

    public static void disableCull() {
        colorLogicState.colorLogicOp.setDisabled();
    }

    public static void depthFunc(int depthFunc) {
        if (depthFunc != colorLogicState.opcode) {
            colorLogicState.opcode = depthFunc;
            GL11.glLogicOp(depthFunc);
        }
    }

    public static void enableTexGenCoord(GlStateManager.TexGen p_179087_0_) {
        texGenCoord(p_179087_0_).textureGen.setEnabled();
    }

    public static void disableTexGenCoord(GlStateManager.TexGen p_179100_0_) {
        texGenCoord(p_179100_0_).textureGen.setDisabled();
    }

    public static void texGen(GlStateManager.TexGen texGen, int param) {
        GlStateManager.TexGenCoord glstatemanager$texgencoord = texGenCoord(texGen);
        if (param != glstatemanager$texgencoord.param) {
            glstatemanager$texgencoord.param = param;
            GL11.glTexGeni(glstatemanager$texgencoord.coord, 9472, param);
        }
    }

    public static void texGen(GlStateManager.TexGen p_179105_0_, int pname, FloatBuffer params) {
        GL11.glTexGen(texGenCoord(p_179105_0_).coord, pname, params);
    }

    private static GlStateManager.TexGenCoord texGenCoord(GlStateManager.TexGen p_179125_0_) {
        switch (p_179125_0_) {
            case T:
                return texGenState.t;
            case R:
                return texGenState.r;
            case Q:
                return texGenState.q;
            default:
                return texGenState.s;
        }
    }

    public static void setActiveTexture(int texture) {
        if (activeTextureUnit != texture - OpenGlHelper.GL_FRAGMENT_SHADER) {
            activeTextureUnit = texture - OpenGlHelper.GL_FRAGMENT_SHADER;
            OpenGlHelper.setActiveTexture(texture);
        }
    }

    public static void enableLighting() {
        textureState[activeTextureUnit].texture2DState.setEnabled();
    }

    public static void disableLighting() {
        textureState[activeTextureUnit].texture2DState.setDisabled();
    }

    public static int getBoundTexture() {
        return GL11.glGenTextures();
    }

    public static void deleteTexture(int texture) {
        if (texture != 0) {
            GL11.glDeleteTextures(texture);

            for (GlStateManager.TextureState glstatemanager$texturestate : textureState) {
                if (glstatemanager$texturestate.textureName == texture) {
                    glstatemanager$texturestate.textureName = 0;
                }
            }
        }
    }

    public static void bindTexture(int texture) {
        if (texture != textureState[activeTextureUnit].textureName) {
            textureState[activeTextureUnit].textureName = texture;
            GL11.glBindTexture(3553, texture);
            if (SmartAnimations.isActive()) {
                SmartAnimations.textureRendered(texture);
            }
        }
    }

    public static void enableColorLogic() {
        normalizeState.setEnabled();
    }

    public static void disableColorLogic() {
        normalizeState.setDisabled();
    }

    public static void enableLight(int light) {
        if (light != activeShadeModel) {
            activeShadeModel = light;
            GL11.glShadeModel(light);
        }
    }

    public static void enableTexture2D() {
        rescaleNormalState.setEnabled();
    }

    public static void disableTexture2D() {
        rescaleNormalState.setDisabled();
    }

    public static void glColorPointer(int x, int y, int width, int height) {
        anM[0] = x;
        anM[1] = y;
        anM[2] = width;
        anM[3] = height;
        anN = true;
        GL11.glViewport(x, y, width, height);
    }

    public static int RU() {
        return RY()[0];
    }

    public static int RV() {
        return RY()[1];
    }

    public static int RW() {
        return RY()[2];
    }

    public static int RX() {
        return RY()[3];
    }

    private static int[] RY() {
        if (!anN) {
            GL11.glGetIntegerv(2978, anM);
            anN = true;
        }

        return anM;
    }

    public static void colorMask(boolean red, boolean green, boolean blue, boolean alpha) {
        if (red != colorMaskState.red || green != colorMaskState.green || blue != colorMaskState.blue || alpha != colorMaskState.alpha) {
            colorMaskState.red = red;
            colorMaskState.green = green;
            colorMaskState.blue = blue;
            colorMaskState.alpha = alpha;
            GL11.glColorMask(red, green, blue, alpha);
        }
    }

    public static void clearDepth(double depth) {
        if (depth != clearState.depth) {
            clearState.depth = depth;
            GL11.glClearDepth(depth);
        }
    }

    public static void color(float colorRed, float colorGreen, float colorBlue, float colorAlpha) {
        if (colorRed != clearState.color.red || colorGreen != clearState.color.green || colorBlue != clearState.color.blue || colorAlpha != clearState.color.alpha) {
            clearState.color.red = colorRed;
            clearState.color.green = colorGreen;
            clearState.color.blue = colorBlue;
            clearState.color.alpha = colorAlpha;
            GL11.glClearColor(colorRed, colorGreen, colorBlue, colorAlpha);
        }
    }

    public static void matrixMode(int mode) {
        if (akY) {
            GL11.glClear(mode);
        }
    }

    public static void cullFace(int mode) {
        GL11.glMatrixMode(mode);
    }

    public static void loadIdentity() {
        GL11.glLoadIdentity();
    }

    public static void pushMatrix() {
        GL11.glPushMatrix();
    }

    public static void popMatrix() {
        GL11.glPopMatrix();
    }

    public static void getFloat(int pname, FloatBuffer params) {
        GL11.glGetFloat(pname, params);
    }

    public static void ortho(double left, double right, double bottom, double top, double zNear, double zFar) {
        GL11.glOrtho(left, right, bottom, top, zNear, zFar);
    }

    public static void rotate(float angle, float x, float y, float z) {
        if (angle != 0.0F) {
            GL11.glRotatef(angle, x, y, z);
        }
    }

    public static void scale(float x, float y, float z) {
        if (x != 1.0F || y != 1.0F || z != 1.0F) {
            GL11.glScalef(x, y, z);
        }
    }

    public static void scale(double x, double y, double z) {
        GL11.glScaled(x, y, z);
    }

    public static void translate(float x, float y, float z) {
        if (x != 0.0F || y != 0.0F || z != 0.0F) {
            GL11.glTranslatef(x, y, z);
        }
    }

    public static void translate(double x, double y, double z) {
        if (x != 0.0 || y != 0.0 || z != 0.0) {
            GL11.glTranslated(x, y, z);
        }
    }

    public static void multMatrix(FloatBuffer matrix) {
        GL11.glMultMatrix(matrix);
    }

    public static void clearColor(float red, float green, float blue, float alpha) {
        if (red != colorState.red || green != colorState.green || blue != colorState.blue || alpha != colorState.alpha) {
            colorState.red = red;
            colorState.green = green;
            colorState.blue = blue;
            colorState.alpha = alpha;
            GL11.glColor4f(red, green, blue, alpha);
        }
    }

    public static void color(float colorRed, float colorGreen, float colorBlue) {
        clearColor(colorRed, colorGreen, colorBlue, 1.0F);
    }

    public static void resetColor() {
        colorState.red = colorState.green = colorState.blue = colorState.alpha = -1.0F;
    }

    public static void glNormalPointer(int type, int stride, ByteBuffer pointer) {
        GL11.glNormalPointer(type, stride, pointer);
    }

    public static void viewport(int x, int y, int width, int height) {
        GL11.glTexCoordPointer(x, y, width, height);
    }

    public static void glTexCoordPointer(int size, int type, int stride, ByteBuffer pointer) {
        GL11.glTexCoordPointer(size, type, stride, pointer);
    }

    public static void glTexCoordPointer(int size, int type, int stride, int pointerOffset) {
        GL11.glVertexPointer(size, type, stride, pointerOffset);
    }

    public static void glVertexPointer(int size, int type, int stride, ByteBuffer pointer) {
        GL11.glVertexPointer(size, type, stride, pointer);
    }

    public static void glVertexPointer(int size, int type, int stride, int pointerOffset) {
        GL11.glColorPointer(size, type, stride, pointerOffset);
    }

    public static void glColorPointer(int size, int type, int stride, ByteBuffer pointer) {
        GL11.glColorPointer(size, type, stride, pointer);
    }

    public static void glDisableClientState(int cap) {
        GL11.glDisableClientState(cap);
    }

    public static void glEnableClientState(int cap) {
        GL11.glEnableClientState(cap);
    }

    public static void glBegin(int mode) {
        GL11.glBegin(mode);
    }

    public static void glEnd() {
        GL11.glEnd();
    }

    public static void glDrawArrays(int mode, int first, int count) {
        GL11.glDrawArrays(mode, first, count);
        if (Config.isShowGlErrors() && !ale) {
            int instanceCount = Shaders.activeProgram.getCountInstances();
            if (instanceCount > 1) {
                for (int index = 1; index < instanceCount; index++) {
                    Shaders.uniform_instanceId.setValue(index);
                    GL11.glDrawArrays(mode, first, count);
                }

                Shaders.uniform_instanceId.setValue(0);
            }
        }
    }

    public static void callList(int list) {
        GL11.glCallList(list);
        if (Config.isShowGlErrors() && !ale) {
            int instanceCount = Shaders.activeProgram.getCountInstances();
            if (instanceCount > 1) {
                for (int index = 1; index < instanceCount; index++) {
                    Shaders.uniform_instanceId.setValue(index);
                    GL11.glCallList(list);
                }

                Shaders.uniform_instanceId.setValue(0);
            }
        }
    }

    public static void callLists(IntBuffer lists) {
        GL11.glCallLists(lists);
        if (Config.isShowGlErrors() && !ale) {
            int instanceCount = Shaders.activeProgram.getCountInstances();
            if (instanceCount > 1) {
                for (int index = 1; index < instanceCount; index++) {
                    Shaders.uniform_instanceId.setValue(index);
                    GL11.glCallLists(lists);
                }

                Shaders.uniform_instanceId.setValue(0);
            }
        }
    }

    public static void glDeleteLists(int list, int range) {
        GL11.glDeleteLists(list, range);
    }

    public static void glNewList(int list, int mode) {
        GL11.glNewList(list, mode);
        ale = true;
    }

    public static void glEndList() {
        GL11.glEndList();
        ale = false;
    }

    public static int glGetError() {
        return GL11.glGetError();
    }

    public static void glTexImage2D(int target, int level, int internalFormat, int width, int height, int border, int format, int type, IntBuffer pixels) {
        GL11.glTexImage2D(target, level, internalFormat, width, height, border, format, type, pixels);
    }

    public static void glTexSubImage2D(int target, int level, int xOffset, int yOffset, int width, int height, int format, int type, IntBuffer pixels) {
        GL11.glTexSubImage2D(target, level, xOffset, yOffset, width, height, format, type, pixels);
    }

    public static void glCopyTexSubImage2D(int target, int level, int xOffset, int yOffset, int x, int y, int width, int height) {
        GL11.glCopyTexSubImage2D(target, level, xOffset, yOffset, x, y, width, height);
    }

    public static void glGetTexImage(int target, int level, int format, int type, IntBuffer pixels) {
        GL11.glGetTexImage(target, level, format, type, pixels);
    }

    public static void glTexParameterf(int target, int pname, float param) {
        GL11.glTexParameterf(target, pname, param);
    }

    public static void glTexParameteri(int target, int pname, int param) {
        GL11.glTexParameteri(target, pname, param);
    }

    public static int glGetTexLevelParameteri(int target, int level, int pname) {
        return GL11.glGetTexLevelParameteri(target, level, pname);
    }

    public static int generateTexture() {
        return OpenGlHelper.GL_FRAGMENT_SHADER + activeTextureUnit;
    }

    public static void bindCurrentTexture() {
        GL11.glBindTexture(3553, textureState[activeTextureUnit].textureName);
    }

    public static int getActiveTextureUnit() {
        return textureState[activeTextureUnit].textureName;
    }

    public static void checkBoundTexture() {
        if (Config.isMinecraftThread()) {
            int glActiveUnit = GL11.glGetInteger(34016);
            int glBoundTex = GL11.glGetInteger(32873);
            int trackedActiveUnit = generateTexture();
            int trackedBoundTex = getActiveTextureUnit();
            if (trackedBoundTex > 0 && (glActiveUnit != trackedActiveUnit || glBoundTex != trackedBoundTex)) {
                Config.warn("checkTexture: act: " + trackedActiveUnit + ", glAct: " + glActiveUnit + ", tex: " + trackedBoundTex + ", glTex: " + glBoundTex);
            }
        }
    }

    public static void deleteTextures(IntBuffer textures) {
        textures.rewind();

        while (textures.position() < textures.limit()) {
            int textureId = textures.get();
            deleteTexture(textureId);
        }

        textures.rewind();
    }

    public static boolean isFogEnabled() {
        return fogState.fog.currentState;
    }

    public static void setFogEnabled(boolean enabled) {
        fogState.fog.setState(enabled);
    }

    public static void lockAlpha(GlAlphaState state) {
        if (!alphaLock.isLocked()) {
            getAlphaState(alphaLockState);
            setAlphaState(state);
            alphaLock.unlock();
        }
    }

    public static void unlockAlpha() {
        if (alphaLock.lock()) {
            setAlphaState(alphaLockState);
        }
    }

    public static void getAlphaState(GlAlphaState state) {
        if (alphaLock.isLocked()) {
            state.setState(alphaLockState);
        } else {
            state.setState(alphaState.alphaTest.currentState, alphaState.func, alphaState.ref);
        }
    }

    public static void setAlphaState(GlAlphaState state) {
        if (alphaLock.isLocked()) {
            alphaLockState.setState(state);
        } else {
            alphaState.alphaTest.setState(state.isEnabled());
            alphaFunc(state.getFunc(), state.getRef());
        }
    }

    public static void lockBlend(GlBlendState state) {
        if (!blendLock.isLocked()) {
            getBlendState(blendLockState);
            setBlendState(state);
            blendLock.unlock();
        }
    }

    public static boolean Si() {
        return blendLock.isLocked();
    }

    public static void unlockBlend() {
        if (blendLock.lock()) {
            setBlendState(blendLockState);
        }
    }

    public static GlBlendState Sk() {
        if (!blendLock.isLocked()) {
            return null;
        }

        GlBlendState state = new GlBlendState(
            blendState.blend.currentState, blendState.srcFactor, blendState.dstFactor, blendState.srcFactorAlpha, blendState.dstFactorAlpha
        );
        unlockBlend();
        return state;
    }

    public static void b(GlBlendState state) {
        if (state != null) {
            lockBlend(state);
        }
    }

    public static void getBlendState(GlBlendState state) {
        if (blendLock.isLocked()) {
            state.setState(blendLockState);
        } else {
            state.setState(blendState.blend.currentState, blendState.srcFactor, blendState.dstFactor, blendState.srcFactorAlpha, blendState.dstFactorAlpha);
        }
    }

    public static void setBlendState(GlBlendState state) {
        if (blendLock.isLocked()) {
            blendLockState.setState(state);
        } else {
            blendState.blend.setState(state.isEnabled());
            if (!state.isSeparate()) {
                blendFunc(state.getSrcFactor(), state.getDstFactor());
            } else {
                tryBlendFuncSeparate(state.getSrcFactor(), state.getDstFactor(), state.getSrcFactorAlpha(), state.getDstFactorAlpha());
            }
        }
    }

    public static void glMultiDrawArrays(int mode, IntBuffer first, IntBuffer count) {
        GL14.glMultiDrawArrays(mode, first, count);
        if (Config.isShowGlErrors() && !ale) {
            int instanceCount = Shaders.activeProgram.getCountInstances();
            if (instanceCount > 1) {
                for (int index = 1; index < instanceCount; index++) {
                    Shaders.uniform_instanceId.setValue(index);
                    GL14.glMultiDrawArrays(mode, first, count);
                }

                Shaders.uniform_instanceId.setValue(0);
            }
        }
    }

    static {
        for (int lightIndex = 0; lightIndex < 8; lightIndex++) {
            lightState[lightIndex] = new GlStateManager.BooleanState(16384 + lightIndex);
        }

        for (int texUnitIndex = 0; texUnitIndex < textureState.length; texUnitIndex++) {
            textureState[texUnitIndex] = new GlStateManager.TextureState();
        }
    }

    static class AlphaState {
        public GlStateManager.BooleanState alphaTest = new GlStateManager.BooleanState(3008);
        public int func = 519;
        public float ref = -1.0F;

        private AlphaState() {
        }
    }

    static class BlendState {
        public GlStateManager.BooleanState blend = new GlStateManager.BooleanState(3042);
        public int srcFactor = 1;
        public int dstFactor = 0;
        public int srcFactorAlpha = 1;
        public int dstFactorAlpha = 0;

        private BlendState() {
        }
    }

    static class BooleanState {
        private final int capability;
        private boolean currentState = false;

        public BooleanState(int capabilityIn) {
            this.capability = capabilityIn;
        }

        public void setDisabled() {
            this.setState(false);
        }

        public void setEnabled() {
            this.setState(true);
        }

        public void setState(boolean state) {
            if (state != this.currentState) {
                this.currentState = state;
                if (state) {
                    GL11.glEnable(this.capability);
                } else {
                    GL11.glDisable(this.capability);
                }
            }
        }
    }

    static class ClearState {
        public double depth = 1.0;
        public GlStateManager.Color color = new GlStateManager.Color(0.0F, 0.0F, 0.0F, 0.0F);
        public int field_179204_c = 0;

        private ClearState() {
        }
    }

    static class Color {
        public float red = 1.0F;
        public float green = 1.0F;
        public float blue = 1.0F;
        public float alpha = 1.0F;

        public Color() {
        }

        public Color(float redIn, float greenIn, float blueIn, float alphaIn) {
            this.red = redIn;
            this.green = greenIn;
            this.blue = blueIn;
            this.alpha = alphaIn;
        }
    }

    static class ColorLogicState {
        public GlStateManager.BooleanState colorLogicOp = new GlStateManager.BooleanState(3058);
        public int opcode = 5379;

        private ColorLogicState() {
        }
    }

    static class ColorMask {
        public boolean red = true;
        public boolean green = true;
        public boolean blue = true;
        public boolean alpha = true;

        private ColorMask() {
        }
    }

    static class ColorMaterialState {
        public GlStateManager.BooleanState colorMaterial = new GlStateManager.BooleanState(2903);
        public int face = 1032;
        public int mode = 5634;

        private ColorMaterialState() {
        }
    }

    static class CullState {
        public GlStateManager.BooleanState cullFace = new GlStateManager.BooleanState(2884);
        public int mode = 1029;

        private CullState() {
        }
    }

    static class DepthState {
        public GlStateManager.BooleanState depthTest = new GlStateManager.BooleanState(2929);
        public boolean maskEnabled = true;
        public int depthFunc = 513;

        private DepthState() {
        }
    }

    static class FogState {
        public GlStateManager.BooleanState fog = new GlStateManager.BooleanState(2912);
        public int mode = 2048;
        public float density = 1.0F;
        public float start = 0.0F;
        public float end = 1.0F;

        private FogState() {
        }
    }

    static class PolygonOffsetState {
        public GlStateManager.BooleanState polygonOffsetFill = new GlStateManager.BooleanState(32823);
        public GlStateManager.BooleanState polygonOffsetLine = new GlStateManager.BooleanState(10754);
        public float factor = 0.0F;
        public float units = 0.0F;

        private PolygonOffsetState() {
        }
    }

    static class StencilFunc {
        public int field_179081_a = 519;
        public int field_179079_b = 0;
        public int field_179080_c = -1;

        private StencilFunc() {
        }
    }

    static class StencilState {
        public GlStateManager.StencilFunc field_179078_a = new GlStateManager.StencilFunc();
        public int field_179076_b = -1;
        public int field_179077_c = 7680;
        public int field_179074_d = 7680;
        public int field_179075_e = 7680;

        private StencilState() {
        }
    }

    public enum TexGen {
        S,
        T,
        R,
        Q;
    }

    static class TexGenCoord {
        public GlStateManager.BooleanState textureGen;
        public int coord;
        public int param = -1;

        public TexGenCoord(int p_i46254_1_, int p_i46254_2_) {
            this.coord = p_i46254_1_;
            this.textureGen = new GlStateManager.BooleanState(p_i46254_2_);
        }
    }

    static class TexGenState {
        public GlStateManager.TexGenCoord s = new GlStateManager.TexGenCoord(8192, 3168);
        public GlStateManager.TexGenCoord t = new GlStateManager.TexGenCoord(8193, 3169);
        public GlStateManager.TexGenCoord r = new GlStateManager.TexGenCoord(8194, 3170);
        public GlStateManager.TexGenCoord q = new GlStateManager.TexGenCoord(8195, 3171);

        private TexGenState() {
        }
    }

    static class TextureState {
        public GlStateManager.BooleanState texture2DState = new GlStateManager.BooleanState(3553);
        public int textureName = 0;

        private TextureState() {
        }
    }
}
