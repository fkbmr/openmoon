package com.moon.client.render;

import java.lang.reflect.Method;
import org.lwjgl.opengl.ContextCapabilities;
import org.lwjgl.opengl.Display;
import org.lwjgl.opengl.GLContext;
import org.lwjgl.opengl.DisplayMode;

public final class DisplayCompat {
    private DisplayCompat() {
    }

    public static DisplayMode getEffectiveMode() {
        try {
            Method method = Display.class.getMethod("getDisplayMode");
            DisplayMode mode = (DisplayMode) method.invoke(null);
            if (mode != null && mode.getWidth() > 0 && mode.getHeight() > 0) {
                return mode;
            }
        } catch (Throwable ignored) {
        }

        try {
            DisplayMode mode = Display.getDesktopDisplayMode();
            if (mode != null && mode.getWidth() > 0 && mode.getHeight() > 0) {
                return mode;
            }
        } catch (Throwable ignored) {
        }

        return new DisplayMode(1920, 1080);
    }

    public static long getWindow() {
        for (String methodName : new String[]{"getWindow", "aSy"}) {
            try {
                Method method = Display.class.getMethod(methodName);
                Object value = method.invoke(null);
                if (value instanceof Number number) {
                    return number.longValue();
                }
            } catch (Throwable ignored) {
            }
        }

        return 0L;
    }

    private static boolean loggedReshapeError;

    public static void reshape() {
        try {
            Display.class.getMethod("reshape").invoke(null);
            return;
        } catch (NoSuchMethodException ignored) {
        } catch (Throwable throwable) {
            if (!loggedReshapeError) {
                loggedReshapeError = true;
                System.out.println("[Moon] reshape failed: " + throwable);
            }
            return;
        }

        try {
            Display.update(true);
        } catch (Throwable throwable) {
            if (!loggedReshapeError) {
                loggedReshapeError = true;
                System.out.println("[Moon] Display.update failed: " + throwable);
            }
        }
    }

    public static ContextCapabilities getCapabilities() {
        for (String methodName : new String[]{"getCapabilities", "aTf"}) {
            try {
                Object value = GLContext.class.getMethod(methodName).invoke(null);
                if (value instanceof ContextCapabilities capabilities) {
                    return capabilities;
                }
            } catch (Throwable ignored) {
            }
        }

        return null;
    }

    public static void mouseEv(boolean flag) {
        try {
            Class<?> mouse = Class.forName("org.lwjgl.input.Mouse");
            mouse.getMethod("ev", boolean.class).invoke(null, flag);
        } catch (Throwable ignored) {
        }
    }
}
