package org.lwjgl.opengl;

import java.nio.ByteBuffer;
import org.lwjgl.LWJGLException;
import org.lwjgl.LWJGLUtil;
import org.lwjgl.PointerBuffer;
import org.lwjgl.Sys;
import org.lwjgl.glfw.GLFW;

final class ContextGL implements Context {
    private static final ThreadLocal<ContextGL> current_context_local = new ThreadLocal<>();
    private final ByteBuffer handle;
    private final PeerInfo peer_info;
    private final ContextAttribs contextAttribs;
    private final boolean bxH;
    private boolean buV;
    private boolean bxI;
    private Thread thread;
    private boolean bxK;

    PeerInfo getPeerInfo() {
        return this.peer_info;
    }

    ContextAttribs getContextAttribs() {
        return this.contextAttribs;
    }

    static ContextGL getCurrentContext() {
        return current_context_local.get();
    }

    ContextGL(PeerInfo peerInfo, ContextAttribs attribs, ContextGL sharedContext) throws LWJGLException {
        synchronized (sharedContext != null ? sharedContext : this) {
            if (sharedContext != null && sharedContext.buV) {
                throw new IllegalArgumentException("Shared context is destroyed");
            }

            this.peer_info = peerInfo;
            this.contextAttribs = attribs;
            this.bxH = false;
            this.handle = null;
        }
    }

    @Override
    public void releaseCurrent() throws LWJGLException {
        ContextGL currentContext = getCurrentContext();
        if (currentContext != null) {
            GLFW.glfwMakeContextCurrent(0L);
            this.bxK = false;
            current_context_local.set(null);
            synchronized (currentContext) {
                currentContext.thread = null;
                currentContext.checkDestroy();
            }
        }
    }

    @Override
    public synchronized void releaseDrawable() throws LWJGLException {
        if (this.buV) {
            throw new IllegalStateException("Context is destroyed");
        }
    }

    public synchronized void update() {
        if (this.buV) {
            throw new IllegalStateException("Context is destroyed");
        }
    }

    public static void swapBuffers() throws LWJGLException {
        Display.releaseContext();
    }

    private boolean canAccess() {
        return this.thread == null || Thread.currentThread() == this.thread;
    }

    private void checkAccess() {
        if (!this.canAccess()) {
            throw new IllegalStateException("From thread " + Thread.currentThread() + ": " + this.thread + " already has the context current");
        }
    }

    @Override
    public synchronized void makeCurrent() throws LWJGLException {
        this.checkAccess();
        if (this.buV) {
            throw new IllegalStateException("Context is destroyed");
        }

        this.thread = Thread.currentThread();
        current_context_local.set(this);
        GLFW.glfwMakeContextCurrent(Display.ShimA.bym);
        this.bxK = true;
    }

    ByteBuffer getHandle() {
        return this.handle;
    }

    @Override
    public synchronized boolean isCurrent() throws LWJGLException {
        if (this.buV) {
            throw new IllegalStateException("Context is destroyed");
        } else {
            return this.bxK;
        }
    }

    private void checkDestroy() {
        if (!this.buV && this.bxI) {
            try {
                this.releaseDrawable();
                this.buV = true;
                this.thread = null;
                Display.destroy();
            } catch (LWJGLException exception) {
                LWJGLUtil.log("Exception occurred while destroying context: " + exception);
            }
        }
    }

    public static void setSwapInterval(int value) {
        GLFW.glfwSwapInterval(value);
    }

    public synchronized void forceDestroy() throws LWJGLException {
        this.checkAccess();
        this.destroy();
    }

    public synchronized void destroy() throws LWJGLException {
        if (!this.buV) {
            this.bxI = true;
            boolean wasCurrent = this.isCurrent();
            int error = 0;
            if (wasCurrent) {
                if (com.moon.client.render.DisplayCompat.getCapabilities() != null && com.moon.client.render.DisplayCompat.getCapabilities().OpenGL11) {
                    error = GL11.glGetError();
                }

                this.releaseCurrent();
            }

            this.checkDestroy();
            if (wasCurrent && error != 0) {
                throw new OpenGLException(error);
            }
        }
    }

    public synchronized void setCLSharingProperties(PointerBuffer properties) throws LWJGLException {
        ByteBuffer peerHandle = this.peer_info.lockAndGetHandle();
    }

    static {
        Sys.initialize();
    }
}
