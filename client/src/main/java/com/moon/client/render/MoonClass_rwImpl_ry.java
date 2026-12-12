package com.moon.client.render;

import net.minecraft.client.renderer.OpenGlHelper;
import org.lwjgl.opengl.GL30;
import org.lwjgl.opengl.GL32;

public class MoonClass_rwImpl_ry implements MoonClass_rw {
    @Override
    public String name() {
        return "core (OpenGL 3.3)";
    }

    @Override
    public String a(int type, String source) {
        return source;
    }

    @Override
    public void a(int programId, boolean hasOptionalColor) {
        if (MoonClass_vi.ES_FALLBACK) {
            return;
        }

        GL30.glBindFragDataLocation(programId, 0, "fragColor");
        if (hasOptionalColor) {
            GL30.glBindFragDataLocation(programId, 1, "optionalColor");
        }
    }

    @Override
    public MoonClass_vl ut() {
        return new MoonClass_rz();
    }

    @Override
    public void uu() {
        GL30.glBindVertexArray(0);
    }

    @Override
    public boolean uv() {
        return true;
    }

    @Override
    public void g(int attachment, int textureId) {
        if (MoonClass_vi.ES_FALLBACK) {
            OpenGlHelper.glFramebufferTexture2D(OpenGlHelper.GL_FRAMEBUFFER, attachment, 3553, textureId, 0);
        } else {
            GL32.glFramebufferTexture(OpenGlHelper.GL_FRAMEBUFFER, attachment, textureId, 0);
        }
    }

    @Override
    public int uw() {
        return 21;
    }

    @Override
    public String ux() {
        return "#version 130";
    }
}
