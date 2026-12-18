package com.moon.client.via;

import org.lwjgl.PointerBuffer;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.glfw.GLFWVidMode;
import org.lwjgl.opengl.Display;

public final class MoonClass_qf {
    private static final long Dl = 1000000000L;
    private static final int Dm = 60;
    private static volatile int xd = 60;
    private static long Dn;
    private static boolean Do;

    private MoonClass_qf() {
    }

    public static int ta() {
        long now = System.nanoTime();
        if (!Do || now - Dn >= 1000000000L) {
            Do = true;
            Dn = now;
            xd = td();
        }

        return xd;
    }

    public static int tb() {
        return xd;
    }

    public static long tc() {
        return 1000000000L / Math.max(1, ta());
    }

    private static int td() {
        long window = com.moon.client.render.DisplayCompat.getWindow();
        if (window == 0L) {
            return xd;
        }

        long monitor = GLFW.glfwGetWindowMonitor(window);
        if (monitor == 0L) {
            monitor = p(window);
        }

        if (monitor == 0L) {
            monitor = GLFW.glfwGetPrimaryMonitor();
        }

        if (monitor == 0L) {
            return xd;
        }

        GLFWVidMode videoMode = GLFW.glfwGetVideoMode(monitor);
        return videoMode != null && videoMode.refreshRate() > 0 ? videoMode.refreshRate() : xd;
    }

    private static long p(long window) {
        PointerBuffer monitors = GLFW.glfwGetMonitors();
        if (monitors == null) {
            return 0L;
        }

        int[] windowX = new int[1];
        int[] windowY = new int[1];
        int[] windowWidth = new int[1];
        int[] windowHeight = new int[1];
        GLFW.glfwGetWindowPos(window, windowX, windowY);
        GLFW.glfwGetWindowSize(window, windowWidth, windowHeight);
        int centerX = windowX[0] + windowWidth[0] / 2;
        int centerY = windowY[0] + windowHeight[0] / 2;
        int[] monitorX = new int[1];
        int[] monitorY = new int[1];

        for (int i = 0; i < monitors.limit(); i++) {
            long monitor = monitors.get(i);
            GLFWVidMode videoMode = GLFW.glfwGetVideoMode(monitor);
            if (videoMode != null) {
                GLFW.glfwGetMonitorPos(monitor, monitorX, monitorY);
                if (centerX >= monitorX[0] && centerX < monitorX[0] + videoMode.width() && centerY >= monitorY[0] && centerY < monitorY[0] + videoMode.height()) {
                    return monitor;
                }
            }
        }

        return 0L;
    }
}
